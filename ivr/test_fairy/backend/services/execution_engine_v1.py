# 文件名: backend/services/execution_engine.py

"""
IVR用例执行引擎
负责管理用例执行队列和执行过程
"""
import pjsua2 as pj
import threading
import time
import json
import logging
import os
from typing import Dict, List, Optional
from datetime import datetime
from queue import Queue, Empty
from concurrent.futures import ThreadPoolExecutor
from decimal import Decimal
import uuid  # 引入uuid以生成唯一文件名

from sqlalchemy.engine import Engine
from sqlalchemy.orm import sessionmaker, Session
from sqlalchemy import text

# 从项目根路径导入模块
from config.settings import settings
from models.execution import ExecutionStatus, ExecutionResult, StepResult
from models.caller_number import CallerNumber, CallerNumberStatus

# 导入重构后需要直接使用的服务
from services.ivr_test_by_pjsip_v2 import IVRTestController  # 导入IVR核心
from services.oss_file_service import oss_file_service  # 使用全局的OSS服务实例
from services.aliyun_asr_client import AliyunASRClient, ASRError  # 导入ASR客户端

# 定义一个可以携带额外上下文信息的自定义异常类
class StepExecutionError(Exception):
    def __init__(self, message, oss_path=None):
        super().__init__(message)
        self.oss_path = oss_path

# ==============================================================================
# 0. 日志与序列化配置
# ==============================================================================
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(levelname)s - %(message)s',
    datefmt='%Y-%m-%d %H:%M:%S'
)
logger = logging.getLogger(__name__)


def json_serializer(obj):
    if isinstance(obj, datetime):
        return obj.isoformat()
    if isinstance(obj, Decimal):
        return float(obj)
    raise TypeError(f"Object of type {obj.__class__.__name__} is not JSON serializable")


def safe_json_dumps(data, **kwargs):
    return json.dumps(data, default=json_serializer, ensure_ascii=False, **kwargs)


class ExecutionEngine:
    """执行引擎类，负责用例的调度、执行和结果上报"""
    def __init__(self, db_engine: Engine, ivr_config: dict):
        self.db_engine = db_engine
        # 【最终修复】将 ivr_config 存储为实例变量，以便全局访问
        self.ivr_config = ivr_config
        self.SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=self.db_engine)
        self.task_queue = Queue()
        self.stop_events: Dict[int, threading.Event] = {}
        self.worker_threads: List[threading.Thread] = []
        self.is_running = False
        self._lock = threading.Lock()
        self.finalize_executor = ThreadPoolExecutor(max_workers=2, thread_name_prefix="FinalizeWorker")
        self._case_ivr_testers: Dict[int, Optional[IVRTestController]] = {}

        self.ep = None
        try:
            logger.info("正在初始化全局 PJSIP Endpoint...")
            with self._lock:
                if not self.ep:
                    self.ep = pj.Endpoint()
                    self.ep.libCreate()

                    ep_cfg = pj.EpConfig()
                    ep_cfg.logConfig.level = 5
                    ep_cfg.logConfig.consoleLevel = 4

                    # 【最终修复】从 self.ivr_config 获取 clockRate
                    # 提供一个默认值以防万一
                    clock_rate = self.ivr_config.get("CLOCK_RATE", 8000)
                    ep_cfg.medConfig.clockRate = clock_rate
                    logger.info(f"PJSIP Endpoint媒体时钟频率设置为: {clock_rate}Hz")

                    self.ep.libInit(ep_cfg)
                    self.ep.audDevManager().setNullDev()
                    self.ep.transportCreate(pj.PJSIP_TRANSPORT_UDP, pj.TransportConfig())
                    self.ep.libStart()

                    self.pjsip_thread = threading.Thread(target=self._pjsip_worker)
                    self.pjsip_thread.daemon = True
                    self.pjsip_thread.start()
                    logger.info(f"全局 PJSIP Endpoint 初始化成功 (版本: {self.ep.libVersion().full})。")
        except pj.Error as e:
            logger.critical(f"PJSIP Endpoint 初始化失败，引擎无法启动: {e}")
            self.ep = None

        # --- 依赖注入：在初始化时创建客户端实例 ---
        logger.info("正在初始化 ASR 客户端...")
        self.asr_client = AliyunASRClient(
            appkey=settings.APPKEY,
            access_key_id=settings.ACCESS_KEY_ID,
            access_key_secret=settings.ACCESS_KEY_SECRET
        )
        logger.info("ASR 客户端初始化完成。")

        # OSS服务已经是全局单例，直接使用
        self.oss_service = oss_file_service
        logger.info("OSS 文件服务已准备就绪。")

    # ... start, stop, start_execution, stop_execution 等方法保持不变 ...
    def start(self):
        """启动执行引擎，创建工作线程"""
        if self.is_running:
            return

        self.is_running = True
        num_workers = self.ivr_config.get("WORKER_COUNT", 1)  # IVR测试通常是单线程的

        for i in range(num_workers):
            worker = threading.Thread(target=self._worker_loop, name=f"ExecutionWorker-{i}")
            worker.daemon = True
            worker.start()
            self.worker_threads.append(worker)

        logger.info(f"执行引擎已启动，包含 {num_workers} 个工作线程。")

    def _pjsip_worker(self):
        """PJSIP 事件处理的专用线程。"""
        if not self.ep: return
        try:
            # 为这个新线程注册
            self.ep.libRegisterThread(f"pjsip_worker_{threading.get_ident()}")
        except Exception as e:
            logger.warning(f"注册PJSIP工作线程失败: {e}")
        while self.ep:
            try:
                if self.ep:
                    self.ep.libHandleEvents(20)
                else:
                    break
            except (pj.Error, AttributeError):
                logger.info("PJSIP 事件处理线程正常退出。")
                break

    def stop(self):
        """平滑地停止执行引擎，并销毁PJSIP Endpoint"""
        if not self.is_running: return
        logger.info("正在停止执行引擎...")
        self.is_running = False
        for event in self.stop_events.values(): event.set()
        for _ in self.worker_threads: self.task_queue.put(None)
        for worker in self.worker_threads: worker.join(timeout=5)
        self.finalize_executor.shutdown(wait=True)
        with self._lock:
            for tester in self._case_ivr_testers.values():
                if tester: tester.teardown()
            self._case_ivr_testers.clear()
        self.worker_threads.clear()
        self.stop_events.clear()

        if self.ep:
            logger.info("正在销毁全局 PJSIP Endpoint...")
            try:
                temp_ep = self.ep
                self.ep = None
                # # 在另一个线程中销毁，以避免死锁
                # destroy_thread = threading.Thread(target=temp_ep.libDestroy, args=(pj.PJSIP_destroy_NO_RX_MSG,))
                # destroy_thread.start()
                # destroy_thread.join(timeout=5)
                # 等待pjsip事件处理线程自然结束
                if self.pjsip_thread.is_alive():
                    self.pjsip_thread.join(timeout=2)
                logger.info("全局 PJSIP Endpoint 已成功销毁。")
            except Exception as e:
                logger.error(f"销毁 PJSIP Endpoint 时发生错误: {e}")
        logger.info("执行引擎已成功停止。")

    def start_execution(self, set_id: int, case_ids: List[int], executor: str)  -> tuple[bool, Optional[str]]:
        """开始执行一个用例集"""
        try:
            with self.SessionLocal() as session:
                # 1. 更新执行集状态为“执行中”
                update_result = session.execute(
                    text("UPDATE execution_sets SET status = :status WHERE id = :set_id AND status = 0"),
                    {"set_id": set_id, "status": ExecutionStatus.RUNNING}
                )

                if update_result.rowcount == 0:
                    # 检查执行集是否存在以及当前状态
                    check_result = session.execute(
                        text("SELECT status FROM execution_sets WHERE id = :set_id"),
                        {"set_id": set_id}
                    ).fetchone()

                    if not check_result:
                        logger.error(f"启动失败：执行集 {set_id} 不存在。")
                        return False, "启动执行失败：执行集已不存在。"
                    else:
                        logger.error(f"启动失败：执行集 {set_id} 状态不允许执行（当前状态: {check_result[0]}）。")
                        return False, "启动执行失败：执行集正处于“执行中”或“停止中”状态，请稍后再试！"

                tasks_to_queue = []
                # 3. 为每个用例创建快照和历史记录
                for case_id in case_ids:
                    case_row = session.execute(
                        text("SELECT * FROM ivr_test_cases WHERE id = :case_id"), {"case_id": case_id}
                    ).fetchone()
                    if not case_row:
                        logger.warning(f"用例 {case_id} 不存在，已跳过。")
                        continue

                    steps_rows = session.execute(
                        text("SELECT * FROM ivr_test_steps WHERE case_id = :case_id ORDER BY step_order"),
                        {"case_id": case_id}
                    ).fetchall()

                    case_snapshot = {
                        **dict(case_row._mapping),  # 将Row对象转为字典
                        "test_steps": [dict(step._mapping) for step in steps_rows]
                    }

                    history_result = session.execute(
                        text("""
                             INSERT INTO case_execution_history
                             (set_id, case_id, execution_result, executor, case_snapshot, created_by, updated_by)
                             VALUES (:set_id, :case_id, 1, :executor, :case_snapshot, :executor, :executor)
                             """),
                        {
                            "set_id": set_id, "case_id": case_id, "executor": executor,
                            "case_snapshot": safe_json_dumps(case_snapshot)
                        }
                    )
                    history_id = history_result.lastrowid

                    # 更新execution_set_cases的history_id为最新执行历史ID
                    session.execute(
                        text(
                            "UPDATE execution_set_cases SET history_id = :history_id WHERE set_id = :set_id AND case_id = :case_id"),
                        {"set_id": set_id, "case_id": case_id, "history_id": history_id}
                    )
                    tasks_to_queue.append({"history_id": history_id, "set_id": set_id})

                # 4. 创建停止事件并提交事务
                with self._lock:
                    self.stop_events[set_id] = threading.Event()
                session.commit()

            # 5. 事务成功后，将任务安全地加入队列
            for task in tasks_to_queue:
                self.task_queue.put(task)

            logger.info(f"执行集 {set_id} 已启动，{len(tasks_to_queue)} 个用例已入队。")
            return True, "启动执行成功！"

        except Exception as e:
            logger.exception(f"启动执行集 {set_id} 时发生严重错误。")
            return False, f"启动执行集时发生内部错误: {e}"

    def stop_execution(self, set_id: int) -> bool:
        """请求停止一个正在执行的用例集"""
        try:
            with self.SessionLocal() as session:
                # 原子性地检查并更新执行集状态（避免FOR UPDATE锁，提高并发性能）
                update_result = session.execute(
                    text("UPDATE execution_sets SET status = :status WHERE id = :set_id AND status IN (1, 2)"),
                    {"set_id": set_id, "status": ExecutionStatus.STOPPING}
                )

                if update_result.rowcount == 0:
                    # 检查执行集是否存在以及当前状态
                    check_result = session.execute(
                        text("SELECT status FROM execution_sets WHERE id = :set_id"),
                        {"set_id": set_id}
                    ).fetchone()

                    if not check_result:
                        logger.error(f"停止失败：执行集 {set_id} 不存在。")
                        return False
                    else:
                        logger.warning(f"执行集 {set_id} 已是完成或停止状态，无需操作。")
                        return True

                # 处理排队中的用例：删除临时执行结果，恢复执行前状态
                # 首先获取排队中的用例，需要恢复其在execution_set_cases中的history_id
                queued_cases = session.execute(
                    text("""
                         SELECT esc.case_id, ceh.id as history_id
                         FROM execution_set_cases esc
                                  JOIN case_execution_history ceh ON esc.history_id = ceh.id
                         WHERE esc.set_id = :set_id
                           AND ceh.execution_result = :execution_result
                         """),
                    {"set_id": set_id, "execution_result": ExecutionResult.QUEUED}
                ).fetchall()

                # 删除排队中用例的临时执行历史记录
                if queued_cases:
                    queued_history_ids = [case.history_id for case in queued_cases]

                    # 先获取每个用例删除临时记录前的最新执行历史ID
                    case_previous_history = {}
                    for case in queued_cases:
                        # 查找该用例除了当前临时记录外的最新执行历史
                        previous_result = session.execute(
                            text("""
                                 SELECT id
                                 FROM case_execution_history
                                 WHERE set_id = :set_id
                                   AND case_id = :case_id
                                   AND id != :current_history_id
                                 ORDER BY created_at DESC LIMIT 1
                                 """),
                            {"set_id": set_id, "case_id": case.case_id, "current_history_id": case.history_id}
                        ).fetchone()

                        case_previous_history[case.case_id] = previous_result[0] if previous_result else None

                    # 删除临时执行历史记录
                    session.execute(
                        text("DELETE FROM case_execution_history WHERE id IN :history_ids"),
                        {"history_ids": tuple(queued_history_ids)}
                    )

                    # 恢复execution_set_cases中的history_id到之前的最新执行历史ID
                    for case in queued_cases:
                        previous_history_id = case_previous_history[case.case_id]
                        session.execute(
                            text(
                                "UPDATE execution_set_cases SET history_id = :history_id WHERE set_id = :set_id AND case_id = :case_id"),
                            {"set_id": set_id, "case_id": case.case_id, "history_id": previous_history_id}
                        )

                    logger.info(f"已删除 {len(queued_cases)} 个排队中用例的临时执行记录，并恢复history_id")

                # 处理执行中的用例：不直接更新，而是让执行线程通过停止信号自己处理
                # 查询执行中的用例数量（不加锁，避免死锁）
                executing_result = session.execute(
                    text(
                        "SELECT COUNT(*) FROM case_execution_history WHERE set_id = :set_id AND execution_result = :execution_result"),
                    {"set_id": set_id, "execution_result": ExecutionResult.EXECUTING}
                )
                executing_count = executing_result.scalar()

                if executing_count > 0:
                    logger.info(f"发现 {executing_count} 个执行中的用例，已发送停止信号，等待执行线程自行停止")
                else:
                    logger.info("没有找到执行中的用例")

                session.commit()

            # 设置停止事件
            with self._lock:
                if set_id in self.stop_events:
                    self.stop_events[set_id].set()

            logger.info(f"执行集 {set_id} 的停止请求已发送，排队中的用例已取消。")

            # 立即触发最终化任务检查
            self._schedule_finalize_task(set_id)

            return True

        except Exception:
            logger.exception(f"请求停止执行集 {set_id} 时失败。")
            return False

    def _worker_loop(self):
        """工作线程主循环，每个工作线程都需要注册到PJSIP"""
        logger.info(f"工作线程 {threading.current_thread().name} 已启动。")

        # 【关键修复】为每个工作线程注册到PJSIP
        is_thread_registered = False
        if self.ep:
            try:
                self.ep.libRegisterThread(f"worker_{threading.get_ident()}")
                is_thread_registered = True
                logger.info(f"工作线程 {threading.current_thread().name} 已成功注册到 PJSIP。")
            except pj.Error as e:
                logger.error(
                    f"工作线程 {threading.current_thread().name} 注册 PJSIP 失败: {e}。此线程将无法执行PJSIP操作。")

        while self.is_running:
            task = None
            try:
                task = self.task_queue.get(timeout=1)
                if task is None:
                    self.task_queue.task_done()
                    break

                if is_thread_registered:
                    self._execute_task_sync(task)
                else:
                    logger.error(f"跳过任务 {task.get('history_id')} 因为工作线程未成功注册到PJSIP。")
                    # 这里可以添加任务失败的处理逻辑

                self.task_queue.task_done()
            except Empty:
                continue
            except Exception:
                logger.exception(f"工作线程 {threading.current_thread().name} 发生未捕获的异常。")
                if task is not None:
                    self.task_queue.task_done()
        logger.info(f"工作线程 {threading.current_thread().name} 已停止。")

    def _execute_task_sync(self, task: dict):
        # 此方法的主体逻辑（数据库操作）保持不变...
        history_id = task["history_id"]
        set_id = task["set_id"]

        stop_event = self.stop_events.get(set_id)
        if stop_event and stop_event.is_set():
            logger.info(f"用例 {history_id} 在执行前被取消。")
            # 可在此处更新状态为“已取消”，为简化，让finalize任务处理
            return

        logger.info(f"开始执行用例: history_id={history_id}")

        start_time = datetime.now()  # 将start_time移到session外部，确保在异常处理中也能访问

        with self.SessionLocal() as session:
            try:
                session.execute(
                    text(
                        "UPDATE case_execution_history SET execution_result = :execution_result, start_time = :start_time WHERE id = :history_id"),
                    {"history_id": history_id, "execution_result": ExecutionResult.EXECUTING, "start_time": start_time}
                )
                session.commit()

                result = session.execute(
                    text("SELECT case_snapshot FROM case_execution_history WHERE id = :history_id"),
                    {"history_id": history_id}
                ).fetchone()
                case_snapshot = json.loads(result[0]) if result else {}

                success, failure_reason = self._execute_test_steps_sync(
                    session, history_id, case_snapshot.get("test_steps", []), stop_event
                )

                result_code = ExecutionResult.SUCCESS if success else ExecutionResult.FAILED

                # 在更新前最后一次检查停止状态
                if stop_event and stop_event.is_set():
                    logger.info(f"用例 {history_id} 在完成前被停止，标记为失败")
                    result_code = ExecutionResult.FAILED
                    failure_reason = "执行被用户停止"

                # 添加死锁重试机制，并检查记录是否已被停止操作更新
                max_retries = 3
                for retry in range(max_retries):
                    try:
                        # 先检查当前记录状态，避免覆盖停止操作的结果
                        current_state = session.execute(
                            text("SELECT execution_result, failure_reason FROM case_execution_history WHERE id = :id"),
                            {"id": history_id}
                        ).fetchone()

                        if current_state and current_state[0] == 4 and "停止" in str(current_state[1]):
                            logger.info(f"用例 {history_id} 已被停止操作标记为失败，跳过更新")
                            break

                        # 只更新仍在执行中的记录
                        result = session.execute(
                            text("""
                                 UPDATE case_execution_history
                                 SET execution_result   = :result,
                                     end_time           = NOW(),
                                     execution_duration = :duration,
                                     failure_reason     = :reason
                                 WHERE id = :id
                                   AND execution_result = :execution_result
                                 """),
                            {
                                "id": history_id,
                                "result": result_code,
                                "execution_result": ExecutionResult.EXECUTING,
                                "duration": int((datetime.now() - start_time).total_seconds()),
                                "reason": failure_reason
                            }
                        )

                        if result.rowcount > 0:
                            logger.info(f"用例 {history_id} 执行结果已更新: {result_code}")
                        else:
                            logger.info(f"用例 {history_id} 状态已被其他操作更新，跳过")

                        session.commit()
                        break  # 成功则跳出重试循环
                    except Exception as update_error:
                        if "Deadlock" in str(update_error) and retry < max_retries - 1:
                            logger.warning(f"更新执行结果时遇到死锁，重试 {retry + 1}/{max_retries}")
                            session.rollback()
                            time.sleep(0.1 * (retry + 1))  # 递增等待时间
                        else:
                            # 非死锁错误或重试次数用完，抛出异常让外层处理
                            raise update_error
                logger.info(f"用例执行完成: history_id={history_id}, 结果={ExecutionResult.get_name(result_code)}")

            except Exception as e:
                logger.exception(f"执行用例 {history_id} 时发生严重错误。")
                if session.is_active:
                    session.rollback()

                # 区分不同类型的失败原因
                if "Deadlock" in str(e):
                    failure_reason = "执行过程中遇到数据库并发冲突，执行失败"
                elif "timeout" in str(e).lower():
                    failure_reason = "执行超时，执行失败"
                else:
                    failure_reason = f"执行引擎异常: {str(e)[:200]}..."  # 限制错误信息长度

                # 更新失败记录，添加死锁重试机制
                max_retries = 5  # 增加重试次数
                for retry in range(max_retries):
                    try:
                        # 重新开始事务
                        if not session.is_active:
                            session.begin()

                        # 计算执行耗时
                        execution_duration = int((datetime.now() - start_time).total_seconds())

                        session.execute(
                            text("""
                                 UPDATE case_execution_history
                                 SET execution_result   = :execution_result,
                                     end_time           = NOW(),
                                     execution_duration = :duration,
                                     failure_reason     = :reason
                                 WHERE id = :id
                                 """),
                            {"id": history_id, "execution_result": ExecutionResult.FAILED,
                             "duration": execution_duration, "reason": failure_reason}
                        )
                        session.commit()
                        logger.info(f"失败记录更新成功: history_id={history_id}")
                        break
                    except Exception as update_error:
                        if "Deadlock" in str(update_error) and retry < max_retries - 1:
                            logger.warning(f"更新失败记录时遇到死锁，重试 {retry + 1}/{max_retries}")
                            session.rollback()
                            time.sleep(0.2 * (retry + 1))  # 增加等待时间
                        else:
                            logger.error(f"无法更新失败记录，已重试{retry + 1}次: {update_error}")
                            # 最后一次尝试，使用简化的失败原因
                            try:
                                session.rollback()
                                session.begin()
                                # 即使是简化更新，也要包含执行耗时
                                execution_duration = int((datetime.now() - start_time).total_seconds())
                                session.execute(
                                    text("""UPDATE case_execution_history
                                            SET execution_result   = :execution_result,
                                                end_time           = NOW(),
                                                execution_duration = :duration,
                                                failure_reason     = '执行失败'
                                            WHERE id = :id"""),
                                    {"id": history_id, "execution_result": ExecutionResult.FAILED,
                                     "duration": execution_duration}
                                )
                                session.commit()
                                logger.info(f"使用简化失败原因更新成功: history_id={history_id}")
                            except:
                                logger.error(f"完全无法更新失败记录: history_id={history_id}")
                            break
            finally:
                self._schedule_finalize_task(set_id)

    def _execute_test_steps_sync(self, session: Session, history_id: int, test_steps: list,
                                 stop_event: threading.Event) -> tuple[bool, Optional[str]]:
        """
        [最终修正版] 按顺序执行用例的所有步骤，并正确管理IVR控制器生命周期。
        """
        if not test_steps:
            return True, None

        try:
            for step in test_steps:
                if stop_event and stop_event.is_set():
                    return False, "执行被用户主动停止"

                action_raw = str(step.get("action"))
                # 判断首个步骤必须是拨号，如果不是则报错
                if action_raw != "0" and step.get("step_order", 0) == 1:
                    return False, "用例格式错误：第一个步骤动作必须是“拨号”。"
                # 【修改】每次拨号都创建一个新的IVR Tester实例
                if action_raw == "0":  # "0" 代表 "拨号"
                    # 如果之前有实例（例如，前一个用例步骤异常退出未挂断），先清理
                    self._cleanup_case_ivr_tester(history_id)
                    # 创建全新的实例用于本次通话
                    self._create_case_ivr_tester(history_id)

                step_success, failure_reason = self._execute_single_step_sync(session, history_id, step)

                if not step_success:
                    action_map = {"0": "拨号", "1": "按键", "2": "挂断"}
                    action = action_map.get(action_raw, "未知动作")
                    detailed_failure = f"步骤 {step.get('step_order')} 失败，{failure_reason}"
                    return False, detailed_failure

                # 【修改】每次挂断后，都清理掉当前的IVR Tester实例
                if action_raw == "2":  # "2" 代表 "挂断"
                    self._cleanup_case_ivr_tester(history_id)

            return True, None
        finally:
            # 【修改】确保测试流程结束后，最终清理所有残留的IVR Tester实例
            self._cleanup_case_ivr_tester(history_id)

    def _create_case_ivr_tester(self, history_id: int):
        """
        [最终修正版] 为用例创建IVRTestController实例，并直接注入配置值。
        """
        with self._lock:
            if self.ep is None:
                logger.error(f"无法为用例 {history_id} 创建IVR测试器：PJSIP引擎未初始化。")
                return

            if history_id not in self._case_ivr_testers:
                logger.info(f"为用例 {history_id} 创建IVR测试器实例。")
                base_config = {
                    "LOG_DIR": self.ivr_config.get("LOG_DIR", "./logs"),
                    "RECORDINGS_DIR": self.ivr_config.get("RECORDINGS_DIR", "./recordings")
                }

                # 【最终修复】直接将 clock_rate 值作为参数传递给 IVRTestController
                clock_rate = self.ivr_config.get("CLOCK_RATE", 8000)

                tester = IVRTestController(base_config, self.ep, clock_rate)
                self._case_ivr_testers[history_id] = tester
                logger.info(f"用例 {history_id} IVR测试器实例创建成功。")

    def _cleanup_case_ivr_tester(self, history_id: int):
        """清理指定用例的IVR测试器实例（只清理账户，不销毁Endpoint）"""
        with self._lock:
            if history_id in self._case_ivr_testers:
                tester = self._case_ivr_testers.pop(history_id, None)
                if tester:
                    logger.info(f"正在清理用例 {history_id} 的IVR测试器实例资源。")
                    tester.teardown()
                    logger.info(f"用例 {history_id} IVR测试器实例资源清理完成。")

    def _get_case_ivr_tester(self, history_id: int) -> Optional[IVRTestController]:
        """获取指定用例的IVR测试器实例"""
        with self._lock:
            return self._case_ivr_testers.get(history_id)

    def _execute_single_step_sync(self, session: Session, history_id: int, step: dict) -> tuple[bool, Optional[str]]:
        """
        [最终修正版] 统一捕获并处理所有异常，并能从自定义异常中提取oss_path。
        """
        step_order = step.get("step_order")
        oss_path = None

        try:
            success, final_message, oss_path = self._execute_real_ivr_step_refactored(session, history_id, step)
            self._record_step_result(session, history_id, step_order, StepResult.SUCCESS, final_message, oss_path)
            return True, None

        # 【关键修复】优先捕获我们自己的、信息更丰富的异常
        except StepExecutionError as e:
            failure_reason = str(e)
            # 直接从自定义异常对象中获取 oss_path
            oss_path = e.oss_path
            logger.error(f"步骤 {step_order} 执行失败: {failure_reason} (OSS Path: {oss_path})")
            self._record_step_result(session, history_id, step_order, StepResult.FAILED, failure_reason, oss_path)
            return False, failure_reason

        # 捕获其他所有未预料到的异常
        except Exception as e:
            failure_reason = str(e)
            logger.error(f"步骤 {step_order} 发生未预料的执行失败: {failure_reason}")
            # 对于未知异常，oss_path 只能是 None
            self._record_step_result(session, history_id, step_order, StepResult.FAILED, failure_reason, None)
            return False, failure_reason

    def _execute_real_ivr_step_refactored(self, session: Session, history_id: int, step: dict) -> tuple[
        bool, str, Optional[str]]:
        """
        [重构后] 执行真实的IVR交互步骤，将OSS上传移至ASR识别之前。
        成功时返回 (True, final_message, oss_path)。
        """
        step_order = step.get("step_order")
        action_raw = str(step.get("action"))
        value = step.get("value", "")
        wait_duration = step.get("wait_duration", 0)
        expected_value = step.get("expected_value", "")
        action_map = {"0": "拨号", "1": "按键", "2": "挂断"}
        action = action_map.get(action_raw, "未知动作")

        oss_path = None

        ivr_tester = self._get_case_ivr_tester(history_id)
        if not ivr_tester:
            raise RuntimeError(f"{action}：{value}，IVR测试器实例不可用或初始化失败")

        logger.info(f"步骤 {step_order}: 开始执行动作 '{action}' (值: '{value}')")

        # --- 1. 执行核心SIP动作 ---
        step_desc = action
        if action == "拨号":
            step_desc = f"{action}：{value}"
            is_valid, caller, callee, err = self._parse_dial_numbers(value)
            if not is_valid: raise RuntimeError(f"{step_desc}，{err}")
            step_desc = f"{action}：{caller}->{callee}"
            is_valid, sip_config, err = self._get_caller_number_info(session, caller)
            if not is_valid: raise RuntimeError(f"{step_desc}，{err}")
            try:
                ivr_tester.dial(sip_config, callee)
            except Exception as err:
                raise RuntimeError(f"{step_desc}，{err}")

        elif action == "按键":
            step_desc = f"{action}：{value}"
            time.sleep(1)
            try:
                ivr_tester.send_dtmf(value)
            except Exception as err:
                raise RuntimeError(f"{step_desc}，{err}")

        elif action == "挂断":
            ivr_tester.hangup()
            # self._record_step_result(session, history_id, step_order, StepResult.SUCCESS, final_message, None)
            return True, "挂断", None

        else:
            raise NotImplementedError(f"不支持的IVR动作: {action}")

        logger.info(f"步骤 {step_order}: 核心动作 '{action}' 执行成功。")
        final_message = f"动作 '{action}' 执行成功"

        # --- 2. 如果需要，执行录音、上传和验证 ---
        if wait_duration > 0:
            # --- 2.1. 录音 ---
            temp_filename = f"h{history_id}_s{step_order}_{uuid.uuid4()}.wav"
            recordings_dir = self.ivr_config.get("RECORDINGS_DIR", "./recordings")
            recording_path = os.path.join(recordings_dir, temp_filename)
            logger.info(f"步骤 {step_order}: 开始录音 {wait_duration} 秒至 '{recording_path}'...")
            try:
                ivr_tester.record_audio(recording_path, wait_duration)
            except Exception as err:
                raise RuntimeError(f"{step_desc}，{err}")

            # --- 2.2. 上传录音文件到OSS (移至识别前) ---
            if not os.path.exists(recording_path):
                raise RuntimeError(f"{step_desc}，录音文件不存在: {recording_path}")
            try:
                date_path = datetime.now().strftime("%Y/%m/%d")
                file_name = os.path.basename(recording_path)
                oss_path = f"{settings.OSS_BASE_PATH}/recordings/{date_path}/{file_name}"

                logger.info(f"步骤 {step_order}: 开始上传录音文件至OSS: {oss_path}...")
                self.oss_service.upload_file(
                    bucket_name=settings.OSS_BUCKET_NAME,
                    local_file_path=recording_path,
                    oss_file_path=oss_path
                )
                logger.info(f"步骤 {step_order}: 录音文件上传成功。")
            except Exception as e:
                # 如果上传失败，这是一个严重问题，应中断步骤
                raise RuntimeError(f"{step_desc}，录音文件上传OSS失败: {e}")

            # --- 2.3. ASR语音识别 ---
            logger.info(f"步骤 {step_order}: 开始ASR语音识别...")
            try:
                asr_result = self.asr_client.recognize(audio_filepath=recording_path)
                logger.info(f"步骤 {step_order}: ASR识别结果: '{asr_result}'")
            except ASRError as asr_err:
                logger.error(f"步骤 {step_order}: {asr_err}")
                # raise RuntimeError(f"{step_desc}，{asr_err}")
                # 【关键修复】在ASR识别失败时，也要把已经上传的 oss_path 传递出去
                raise StepExecutionError(f"{step_desc}，{asr_err}", oss_path=oss_path)
            except Exception as err:
                logger.error(f"步骤 {step_order}: ASR识别异常: {e}")
                # raise RuntimeError(f"{step_desc}，{err}")
                # 【关键修复】在ASR识别失败时，也要把已经上传的 oss_path 传递出去
                raise StepExecutionError(f"{step_desc}，{err}", oss_path=oss_path)

            # --- 2.4. 清理本地临时文件 ---
            try:
                os.remove(recording_path)
                logger.info(f"步骤 {step_order}: 已清理本地临时录音文件: {recording_path}")
            except OSError as e:
                logger.warning(f"清理本地临时录音文件失败: {e}")

            # --- 2.5. 结果验证 ---
            if expected_value:
                is_valid, validation_msg = self._validate_asr_result(asr_result, expected_value)
                if not is_valid:
                    # 【关键修复】在验证失败时，把已经上传的 oss_path 传递出去
                    raise StepExecutionError(f"{step_desc}，ASR结果验证失败: {validation_msg}", oss_path=oss_path)
                    # raise RuntimeError(f"{step_desc}，ASR结果验证失败: {validation_msg}")
                else:
                    step_desc = f"{step_desc}，ASR结果验证通过: {validation_msg}"
                logger.info(f"步骤 {step_order}: ASR结果验证成功。")
            else:
                step_desc = f"{step_desc}，ASR结果：[{asr_result}] (无预期值，跳过验证)"

        # 如果所有步骤都无异常，则步骤最终成功
        return True, step_desc, oss_path

    def _record_step_result(self, session: Session, history_id: int, step_order: int, result: int, actual: str,
                            oss_path: Optional[str]):
        """使用传入的session记录步骤结果"""
        session.execute(
            text("""
                 INSERT INTO step_execution_results (history_id, step_order, step_result, actual_result, oss_file_path,
                                                     created_by, updated_by)
                 VALUES (:hid, :so, :res, :act, :oss, 'system', 'system')
                 """),
            {"hid": history_id, "so": step_order, "res": result, "act": str(actual)[:1023], "oss": oss_path}
        )

    def _schedule_finalize_task(self, set_id: int):
        """安排一个收尾任务到独立线程池"""
        self.finalize_executor.submit(self._run_finalize_task, set_id)

    def _run_finalize_task(self, set_id: int):
        """检查执行集是否完成，如果完成则更新最终状态"""
        try:
            with self.SessionLocal() as session:
                active_count = session.execute(
                    text(
                        "SELECT COUNT(*) FROM case_execution_history WHERE set_id = :set_id AND execution_result IN (1, 2)"),
                    {"set_id": set_id}
                ).scalar_one()

                if active_count == 0:
                    session.execute(
                        text("UPDATE execution_sets SET status = :status WHERE id = :set_id AND status != 3"),
                        # 3 is 'COMPLETED'
                        {"set_id": set_id, "status": ExecutionStatus.STOPPED}
                    )
                    session.commit()
                    with self._lock:
                        self.stop_events.pop(set_id, None)
                    logger.info(f"执行集 {set_id} 所有任务已完成，状态已更新。")
        except Exception:
            logger.exception(f"收尾任务执行失败: set_id={set_id}")

    def _parse_dial_numbers(self, value: str) -> tuple[bool, str, str, str]:
        """
        解析拨号步骤的主被叫号码

        Args:
            value: 拨号步骤的value字段，格式为"主叫号码,被叫号码"

        Returns:
            tuple: (是否成功, 主叫号码, 被叫号码, 错误信息)
        """
        try:
            if not value or not value.strip():
                return False, "", "", "拨号步骤的value字段不能为空"

            parts = value.split(',')
            if len(parts) != 2:
                return False, "", "", f"拨号步骤的value格式错误，应为'主叫号码,被叫号码'，实际为: {value}"

            caller_number = parts[0].strip()
            callee_number = parts[1].strip()

            if not caller_number:
                return False, "", "", "主叫号码不能为空"

            if not callee_number:
                return False, "", "", "被叫号码不能为空"

            return True, caller_number, callee_number, ""

        except Exception as e:
            return False, "", "", f"解析拨号号码时发生异常: {str(e)}"

    def _get_caller_number_info(self, session: Session, caller_number: str) -> tuple[bool, dict, str]:
        """
        根据主叫号码获取SIP配置信息

        Args:
            session: 数据库会话
            caller_number: 主叫号码

        Returns:
            tuple: (是否成功, SIP配置信息字典, 错误信息)
        """
        try:
            # 查询主叫号码信息
            caller_info = session.query(CallerNumber).filter(
                CallerNumber.number == caller_number,
                CallerNumber.status == CallerNumberStatus.ENABLED
            ).first()

            if not caller_info:
                return False, {}, f"主叫号码 {caller_number} 不存在或已禁用，请至“配置管理->号码管理”中完成配置。"

            # 构建SIP配置信息
            sip_config = {
                'SIP_USER': caller_number,
                'SIP_PASSWD': caller_info.passwd,
                'SIP_DOMAIN': caller_info.domain,
                'SIP_PROXY': caller_info.proxy
            }

            return True, sip_config, ""

        except Exception as e:
            return False, {}, f"查询主叫号码信息时发生异常: {str(e)}"

    def _validate_asr_result(self, asr_result: str, expected_value: str) -> tuple[bool, str]:
        """
        验证ASR识别结果是否符合预期

        Args:
            asr_result: ASR识别结果
            expected_value: 预期值，逗号分隔的多个选项

        Returns:
            tuple: (是否验证通过, 详细信息)
        """
        try:
            if not expected_value or not expected_value.strip():
                return True, "预期值为空，跳过验证"

            # 将ASR结果和预期值中的中文逗号统一替换为英文逗号
            normalized_expected_value = expected_value.replace('，', ',')
            normalized_asr_result = asr_result.replace('，', ',')

            if not normalized_asr_result:
                return False, f"ASR识别结果为空"

            # 分割预期值
            expected_options = [option.strip() for option in normalized_expected_value.split(',') if option.strip()]

            if not expected_options:
                return True, "预期值处理后为空，跳过验证"

            # 检查是否命中任一预期值
            asr_result_lower = normalized_asr_result.lower()
            for option in expected_options:
                if option.lower() in asr_result_lower:
                    logger.info(f"ASR结果：[{asr_result}]，命中预期：[{option}]")
                    return True, f"ASR结果：[{asr_result}]，命中预期：[{option}]"

            # 未命中任何预期值
            logger.info(f"ASR结果：[{asr_result}]，未命中预期：{expected_options}")
            return False, f"ASR结果：[{asr_result}]，未命中预期：{expected_options}"

        except Exception as e:
            return False, f"验证ASR结果时发生异常: {str(e)}"


# ==============================================================================
# 全局实例管理
# ==============================================================================
execution_engine = None


def get_execution_engine():
    """获取全局执行引擎实例"""
    global execution_engine
    if execution_engine is None:
        from config.database import sync_engine

        # 确保settings已加载
        ivr_config = settings.IVR_CONFIG.copy()
        execution_engine = ExecutionEngine(db_engine=sync_engine, ivr_config=ivr_config)
        logger.info("全局执行引擎实例已创建。")

        execution_engine.start()
        logger.info("全局执行引擎已启动。")
    return execution_engine


def ensure_execution_engine_running():
    """确保执行引擎正在运行，如果没有则重启"""
    global execution_engine
    if execution_engine is None:
        execution_engine = get_execution_engine()
        return True

    if not execution_engine.is_running:
        logger.warning("执行引擎未运行，正在重启...")
        execution_engine.start()
        return True

    if not any(t.is_alive() for t in execution_engine.worker_threads):
        logger.warning("所有工作线程已停止，正在重启执行引擎...")
        execution_engine.stop()
        time.sleep(1)  # 等待资源释放
        execution_engine.start()
        return True

    return True


# 在模块加载时，确保引擎已创建并运行
execution_engine = get_execution_engine()