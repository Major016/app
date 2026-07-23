import pjsua2 as pj
import threading
import uuid
import time
import os
from datetime import datetime
import traceback
import logging

# ==============================================================================
# 0. 日志配置
# ==============================================================================
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(levelname)s - %(message)s',
    datefmt='%Y-%m-%d %H:%M:%S'
)
logger = logging.getLogger(__name__)


# ==============================================================================
# 1. PJSIP 核心类
# ==============================================================================

# 【修复】移除全局事件，它们将被移到 MyCall 和 MyAccount 的实例中

class MyAccount(pj.Account):
    """代表一个SIP账户，并处理其注册状态。"""

    def __init__(self):
        super().__init__()
        # 【修复】每个账户实例都有自己的注册事件
        self.reg_event = threading.Event()
        self.reg_status = 0
        self.reg_reason = ""

    def onRegState(self, prm):
        logger.info(f"MyAccount->注册状态变更: {prm.reason} (代码: {prm.code})")
        self.reg_status = prm.code
        self.reg_reason = prm.reason
        # 只要有任何注册状态的回调，就通知等待方
        self.reg_event.set()


class MyCall(pj.Call):
    """代表一个单独的呼叫，处理其通话和媒体状态。"""

    def __init__(self, account):
        super().__init__(account)
        # 【修复】每个通话实例都有自己的状态和媒体事件
        self.call_state_event = threading.Event()
        self.call_media_event = threading.Event()
        self.call_state = None
        self.last_reason = None
        self.state_text = None

    def onCallState(self, prm):
        try:
            ci = self.getInfo()
            self.call_state = ci.state
            self.last_reason = ci.lastReason
            self.state_text = ci.stateText
            logger.info(f"MyCall->呼叫状态变更: {ci.stateText}")

            if ci.state == pj.PJSIP_INV_STATE_CONFIRMED:
                logger.info("MyCall->呼叫已确认，连接成功建立")
                self.call_state_event.set()
            elif ci.state == pj.PJSIP_INV_STATE_DISCONNECTED:
                logger.info(f"MyCall->呼叫已断开，原因: {ci.lastReason}")
                self.call_state_event.set()
        except Exception as e:
            logger.error(f"MyCall->onCallState回调中发生错误: {e}")
            self.call_state_event.set()

    def onCallMediaState(self, prm):
        try:
            ci = self.getInfo()
            logger.debug(f"MyCall->媒体状态变更，媒体流数量: {len(ci.media)}")
            for mi in ci.media:
                if mi.type == pj.PJMEDIA_TYPE_AUDIO and mi.status == pj.PJSUA_CALL_MEDIA_ACTIVE:
                    logger.info("MyCall->音频媒体流已激活")
                    self.call_media_event.set()
        except Exception as e:
            logger.error(f"MyCall->onCallMediaState回调中发生错误: {e}")

    def get_safe_call_state(self):
        return {'state': self.call_state, 'last_reason': self.last_reason, 'state_text': self.state_text}


# ==============================================================================
# 2. IVR 测试控制器
# ==============================================================================

class IVRTestController:
    """管理PJSIP测试通话的整个生命周期。"""

    def __init__(self, base_config, endpoint: pj.Endpoint, clock_rate: int):
        """
        [最终修正版] 构造函数接收一个已初始化的共享Endpoint和明确的clock_rate。
        """
        logger.info("IVRTestController->正在初始化轻量级通话控制器...")
        self.base_config = base_config
        self.ep = endpoint
        # 【最终修复】将传入的 clock_rate 存储为实例变量
        self.clock_rate = clock_rate
        self.account = None
        self.current_call = None

    def dial(self, sip_config, callee_number):
        try:
            logger.info(f"IVRTestController->>>>开始注册认证SIP账户...")
            acc_cfg = pj.AccountConfig()
            acc_cfg.idUri = f"sip:{sip_config['SIP_USER']}@{sip_config['SIP_DOMAIN']}"
            acc_cfg.regConfig.registrarUri = f"sip:{sip_config['SIP_DOMAIN']}"

            if sip_config.get("SIP_PROXY"):
                acc_cfg.sipConfig.proxies.append(sip_config["SIP_PROXY"])

            cred = pj.AuthCredInfo("digest", sip_config["SIP_DOMAIN"], sip_config["SIP_USER"], 0,
                                   sip_config["SIP_PASSWD"])
            acc_cfg.sipConfig.authCreds.append(cred)

            self.account = MyAccount()
            self.account.create(acc_cfg)

            # 【修复】使用事件精确等待注册，超时10秒
            logger.info("IVRTestController->等待SIP账户注册完成...")
            if not self.account.reg_event.wait(10):
                raise RuntimeError("账户注册超时（10秒）")

            if self.account.reg_status != 200:
                raise RuntimeError(f"账户注册认证失败: {self.account.reg_reason} (代码: {self.account.reg_status})")
            logger.info("IVRTestController->SIP账户注册认证成功。")

            logger.info(f"IVRTestController->>>>开始拨号呼叫 '{callee_number}'...")
            target_uri = f"sip:{callee_number}@{sip_config['SIP_DOMAIN']}"

            self.current_call = MyCall(self.account)
            prm = pj.CallOpParam(True)
            self.current_call.makeCall(target_uri, prm)

            if not self.current_call.call_state_event.wait(10):
                raise RuntimeError("呼叫在10秒内未连接。")

            call_state_info = self.current_call.get_safe_call_state()
            if call_state_info['state'] != pj.PJSIP_INV_STATE_CONFIRMED:
                raise RuntimeError(
                    f"呼叫失败, 最终状态: {call_state_info['state_text']}, 原因: {call_state_info['last_reason']}")

            if not self.current_call.call_media_event.wait(5):
                logger.warning("IVRTestController->媒体流在5秒内未激活。")

            # return True, f"拨号呼叫 {callee_number} 连接成功。"
        except Exception as e:
            logger.error(f"拨号过程中发生错误: {e}")
            self.teardown()
            # return False, str(e)

    def send_dtmf(self, digits):
        """在活动的通话中发送DTMF按键。"""
        if not self.current_call or not self.current_call.isActive():
            raise ValueError("无法发送DTMF：没有活动的通话。")
        logger.info(f"IVRTestController->>>>开始发送DTMF '{digits}' ...")
        prm = pj.CallSendDtmfParam()
        prm.digits = digits
        self.current_call.sendDtmf(prm)
        logger.info(f"IVRTestController->DTMF '{digits}' 已发送。")

        # 文件名: services/ivr_test_by_pjsip_v2.py

    def record_audio(self, filename, duration=5):
        """
        [最终修正版 v2] 采用更简单、更可靠的录音方式。
        """
        try:
            if duration <= 0:
                raise RuntimeError("录音时长为0，无法录音")
            if not self.current_call or not self.current_call.isActive():
                raise RuntimeError("通话不活跃，无法录音")

            logger.info(f"IVRTestController->>>>开始录音 {duration} 秒，保存至 '{filename}'...")

            # 【最终修复】直接创建录音器，让PJSIP在连接时自动处理媒体参数
            recorder = pj.AudioMediaRecorder()
            recorder.createRecorder(filename)  # 使用最简单的形式

            # 获取通话的音频媒体端口
            audio_media = self.current_call.getAudioMedia(-1)

            # 将通话端口的音频传输给录音器
            # 此时，会议桥会自动进行必要的媒体参数协商（包括采样率）
            audio_media.startTransmit(recorder)
            logger.info("IVRTestController->录音已开始。")

            # 使用try...finally确保录音一定会被停止
            try:
                for i in range(duration):
                    if not self.current_call.isActive():
                        logger.warning(f"IVRTestController->通话在录音过程中意外断开 (第 {i + 1} 秒)。")
                        break
                    time.sleep(1)
            finally:
                logger.info("IVRTestController->录音时间到，正在停止录音...")
                if audio_media:
                    try:
                        audio_media.stopTransmit(recorder)
                        logger.info("IVRTestController->录音已停止。")
                    except pj.Error as e:
                        # 这个错误在通话已断开时是正常的，可以忽略
                        logger.warning(f"IVRTestController->停止录音传输时发生错误（可能是正常行为）: {e}")

            # recorder对象由PJSIP的垃圾回收管理，无需手动销毁

            if not os.path.exists(filename) or os.path.getsize(filename) < 1024:
                logger.error(f"录音失败，文件 '{filename}' 不存在或为空。")
                raise RuntimeError(f"录音失败，文件 '{filename}' 不存在或为空。")

            logger.info("IVRTestController->录音已成功完成。")

        except Exception as e:
            logger.error(f"录音时发生严重错误: {e}")
            raise RuntimeError(f"录音时发生严重错误: {e}")


    def hangup(self):
        """
        【架构变更】只挂断当前通话，不清理任何核心资源。
        """
        try:
            logger.info(f"IVRTestController->>>>开始发送挂断信号...")
            if self.current_call and self.current_call.isActive():
                prm = pj.CallOpParam(True)
                self.current_call.hangup(prm)
                logger.info("IVRTestController->挂断信号已发送。")
            else:
                logger.info("IVRTestController->没有活动的通话可供挂断。")
            return True, "挂断信号已成功发送。"
        except Exception as e:
            logger.error(f"挂断时发生错误: {e}")
            return False, str(e)

    def teardown(self):
        """
        【架构变更】此方法现在只负责清理与单次通话相关的资源（SIP账户和Call对象）。
        绝不触碰Endpoint。
        """
        logger.info("IVRTestController->正在清理账户和通话资源...")
        try:
            if self.current_call:
                if self.current_call.isActive():
                    try:
                        prm = pj.CallOpParam(True)
                        self.current_call.hangup(prm)
                    except pj.Error as e:
                        logger.warning(f"在清理过程中挂断电话时出错: {e}")
                self.current_call = None

            if self.account and self.account.isValid():
                self.account.shutdown()
                self.account = None

            logger.info("IVRTestController->账户和通话资源清理完成。")
        except Exception as e:
            logger.error(f"IVRTestController->清理账户资源时发生错误: {e}")


# ==============================================================================
# 3. 动态配置服务 (占位符)
# ==============================================================================
def get_sip_config_from_service(caller_id):
    """
    模拟从服务获取SIP凭证的占位符函数。
    在真实场景中，这里应该查询数据库或外部API。
    """
    logger.info(f"\n正在为号码 {caller_id} 获取SIP配置...")
    # 这是一个模拟响应，请用您的实际服务逻辑替换它。
    if caller_id == "18621869356":
        return {
            "SIP_DOMAIN": "kefu.shuhe.com",
            "SIP_PROXY": "sip:172.19.10.65:5060",
            "SIP_USER": "18621869356",
            "SIP_PASSWD": "1234",
        }
    else:
        raise ValueError(f"没有找到号码 '{caller_id}' 的SIP配置。")


# ==============================================================================
# 4. 主测试执行逻辑
# ==============================================================================
def main():
    # --- 测试用例定义 ---
    # 在一个字典列表中定义测试步骤。
    test_steps = [
        {"step_order": 1, "action": "0", "value": "18621869356,666666", "wait_duration": 10, "expected_value": "欢迎致电"},
        {"step_order": 2, "action": "1", "value": "1", "wait_duration": 10, "expected_value": "还款入账"},
        {"step_order": 3, "action": "1", "value": "2", "wait_duration": 10, "expected_value": "身份证号码"},
        {"step_order": 4, "action": "1", "value": "3", "wait_duration": 10, "expected_value": "余额不足"},
        {"step_order": 5, "action": "1", "value": "4", "wait_duration": 10, "expected_value": "余额不足2"},
        {"step_order": 6, "action": "2", "value": "", "wait_duration": 0, "expected_value": ""},
    ]

    # --- 基础应用配置 ---
    base_config = {
        "ASR_MODEL": "medium",
        "ASR_LANGUAGE": "zh",
        "RECORDINGS_DIR": "./recordings_cn",  # 使用新的目录以示区别
        "LOG_DIR": "./logs_cn"
    }

    logger.info("--- 开始动态IVR测试 ---")
    logger.info(f"在测试用例中找到 {len(test_steps)} 个步骤。")

    controller = None

    try:
        for step in test_steps:
            step_order = step.get("step_order")
            action_raw = str(step.get("action"))
            action_map = {"0": "拨号", "1": "按键", "2": "挂断"}
            action = action_map.get(action_raw, "未知")
            action_value = step.get("value", "")
            wait_duration = step.get("wait_duration", 0)
            expected_value = step.get("expected_value", "")
            audio_id = str(uuid.uuid4())
            filename = os.path.join(base_config["RECORDINGS_DIR"], f"{audio_id}.wav")

            logger.info("=" * 20 + f"开始执行步骤 {step_order}: 动作='{action}', 值='{action_value}', 等待={wait_duration}秒" + "=" * 20)
            # --- 动作处理 ---
            if action == "拨号":
                if controller:
                    logger.warning("警告: 控制器实例已存在。正在销毁旧实例。")
                    controller.teardown()

                caller, callee = [v.strip() for v in action_value.split(',')]
                sip_config = get_sip_config_from_service(caller)

                # 将基础配置和SIP配置合并
                full_config = {**base_config, **sip_config}

                controller = IVRTestController(full_config)
                controller.dial(sip_config, callee)

                # 通话录音
                controller.record_audio(filename, wait_duration)

                from services.oss_file_service import oss_file_service
                from services.aliyun_asr_client import AliyunASRClient
                from config.settings import settings

                # ASR语音识别与预期值检查
                if os.path.exists(filename) and os.path.getsize(filename) > 0:
                    asr_client = AliyunASRClient(
                        appkey=APPKEY,
                        access_key_id=ACCESS_KEY_ID,
                        access_key_secret=ACCESS_KEY_SECRET
                    )
                    asr_result = asr_client.recognize(audio_filepath=filename)
                    check_asr_result(asr_result, expected_value)

                    # 存储文件至oss
                    date_path = datetime.now().strftime("%Y/%m/%d")
                    file_name =os.path.basename(filename)
                    oss_file_path = f"{settings.OSS_BASE_PATH}/recordings/{date_path}/{file_name}"
                    oss_file_service.upload_file(bucket_name=settings.OSS_BUCKET_NAME, local_file_path=filename, oss_file_path=oss_file_path)


            elif action == "按键":
                if not controller:
                    raise RuntimeError("无法执行 '按键' 动作: 没有活动的通话。'拨号' 必须是第一步。")
                time.sleep(1)  # 在按键前短暂延时，让IVR系统准备就绪
                controller.send_dtmf(action_value)

                # 通话录音
                controller.record_audio(filename, wait_duration)

            elif action == "挂断":
                if not controller:
                    logger.warning("警告: 调用 '挂断' 动作，但没有活动的控制器。")
                    continue
                controller.hangup()
                controller = None  # 控制器在hangup内部被销毁
                logger.info("测试流程因 '挂断' 动作而结束。")
                break  # 挂断后退出循环

            else:
                logger.warning(f"警告: 步骤 {step_order} 的未知动作 '{action_raw}'，已跳过。")
                continue

    except Exception as e:
        logger.critical(f"[致命错误] 测试执行期间发生异常: {e}")
        logger.error(traceback.format_exc())
    finally:
        if controller:
            logger.info("测试执行结束或失败。正在执行最终的清理工作。")
            controller.teardown()

    logger.info("=" * 50)
    logger.info("测试完成")
    logger.info("=" * 50)


if __name__ == "__main__":
    main()