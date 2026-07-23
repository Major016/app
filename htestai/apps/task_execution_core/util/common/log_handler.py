"""
任务执行日志统一处理模块

提供统一的日志管理上下文，简化任务执行过程中的日志记录操作。
使用上下文管理器模式，自动处理日志的创建、更新和异常情况。
"""

from typing import Optional
from django.utils import timezone
from utils.logger_utils import get_logger
from apps.task_execution_core.constant import ProcessType, ProcessResult
from apps.task_execution_core.util.datasource.execution_log_helper import (
    save_task_execution_log,
    update_task_execution_log
)

logger = get_logger('task_execution_core')


class TaskLogContext:
    """
    任务日志上下文管理器
    
    用于统一管理任务执行过程中的日志记录，自动处理日志的创建、更新和异常情况。
    支持自动记录开始时间、结束时间，并在异常时自动标记失败状态。
    
    使用方式：
    ```python
    # 基础用法 - 自动处理成功/失败
    with TaskLogContext(task_id, ProcessType.DOC_PREPROCESS, created_by) as log_ctx:
        # 执行业务逻辑
        result = do_something()
        # 如果没有异常，自动标记为成功
    
    # 手动控制 - 不自动更新状态
    with TaskLogContext(task_id, ProcessType.IMAGE_PREPROCESS, created_by, 
                        auto_update=False) as log_ctx:
        result = do_something()
        # 手动更新成功状态
        log_ctx.update_success("处理成功", oss_path="s3://bucket/file.md")
    
    # 提前失败 - 手动标记失败
    with TaskLogContext(task_id, ProcessType.REQUIREMENT_ANALYSIS, created_by) as log_ctx:
        if not validate_input():
            log_ctx.update_failed("输入验证失败")
            return error_state
        result = process_data()
    ```
    
    Attributes:
        task_id: 任务ID
        process_type: 处理类型（来自ProcessType常量）
        created_by: 创建人
        log_id: 创建的日志记录ID
        start_time: 任务开始时间
        auto_update: 是否自动更新日志状态（默认True）
    """
    
    def __init__(
        self,
        task_id: str,
        process_type: int,
        created_by: str = 'system',
        initial_detail: Optional[str] = None,
        auto_update: bool = True
    ):
        """
        初始化任务日志上下文
        
        Args:
            task_id: 任务ID
            process_type: 处理类型（使用ProcessType常量）
            created_by: 创建人，默认为'system'
            initial_detail: 初始日志详情，默认为"开始{处理类型}处理"
            auto_update: 是否在退出时自动更新日志状态，默认True
        """
        self.task_id = str(task_id)
        self.process_type = process_type
        self.created_by = created_by
        self.log_id: Optional[int] = None
        self.start_time = None
        self.auto_update = auto_update
        self._updated = False  # 标记是否已手动更新
        
        # 设置初始详情
        if initial_detail is None:
            process_name = ProcessType.get_description(process_type)
            self.initial_detail = f"开始{process_name}"
        else:
            self.initial_detail = initial_detail
    
    def __enter__(self) -> 'TaskLogContext':
        """
        进入上下文，创建日志记录
        
        Returns:
            TaskLogContext: 当前实例
        """
        self.start_time = timezone.now()
        
        try:
            log_result = save_task_execution_log(
                task_id=self.task_id,
                process_type=self.process_type,
                process_result=ProcessResult.PROCESSING,
                result_detail=self.initial_detail,
                start_time=self.start_time,
                created_by=self.created_by
            )
            
            if log_result.get('success'):
                self.log_id = log_result.get('log_id')
                logger.info(
                    f"[{self.task_id}] 创建任务执行日志成功: "
                    f"log_id={self.log_id}, process_type={self.process_type}"
                )
            else:
                logger.warning(
                    f"[{self.task_id}] 创建任务执行日志失败: {log_result.get('error')}"
                )
        except Exception as e:
            logger.error(f"[{self.task_id}] 创建任务执行日志异常: {str(e)}", exc_info=True)
        
        return self
    
    def __exit__(self, exc_type, exc_val, exc_tb) -> bool:
        """
        退出上下文，自动更新日志状态
        
        Args:
            exc_type: 异常类型
            exc_val: 异常值
            exc_tb: 异常堆栈
            
        Returns:
            bool: False表示不抑制异常
        """
        if not self.log_id:
            return False
        
        # 如果已经手动更新过，则不再自动更新
        if self._updated:
            logger.debug(f"[{self.task_id}] 日志已手动更新，跳过自动更新: log_id={self.log_id}")
            return False
        
        # 如果设置了不自动更新，则跳过
        if not self.auto_update:
            logger.debug(f"[{self.task_id}] 设置了不自动更新日志: log_id={self.log_id}")
            return False
        
        try:
            if exc_type is None:
                # 正常退出，标记为成功
                process_name = ProcessType.get_description(self.process_type)
                self._do_update(
                    process_result=ProcessResult.SUCCESS,
                    result_detail=f"{process_name}完成"
                )
            else:
                # 异常退出，标记为失败
                error_msg = str(exc_val) if exc_val else "未知错误"
                self._do_update(
                    process_result=ProcessResult.FAILED,
                    result_detail=f"处理失败: {error_msg}"
                )
        except Exception as e:
            logger.error(f"[{self.task_id}] 自动更新日志状态异常: {str(e)}", exc_info=True)
        
        # 不抑制异常，让异常继续传播
        return False
    
    def update_success(
        self,
        detail: str,
        oss_path: Optional[str] = None,
        data_type: Optional[str] = None
    ) -> bool:
        """
        手动更新日志为成功状态
        
        Args:
            detail: 成功详情描述
            oss_path: OSS存储路径（可选）
            data_type: 数据类型（可选）
            
        Returns:
            bool: 更新是否成功
        """
        return self._do_update(
            process_result=ProcessResult.SUCCESS,
            result_detail=detail,
            oss_path=oss_path,
            data_type=data_type
        )
    
    def update_failed(
        self,
        detail: str,
        oss_path: Optional[str] = None
    ) -> bool:
        """
        手动更新日志为失败状态
        
        Args:
            detail: 失败详情描述
            oss_path: OSS存储路径（可选）
            
        Returns:
            bool: 更新是否成功
        """
        return self._do_update(
            process_result=ProcessResult.FAILED,
            result_detail=detail,
            oss_path=oss_path
        )
    
    def update_processing(
        self,
        detail: str
    ) -> bool:
        """
        更新处理中的日志详情
        
        用于在长时间运行的任务中更新进度信息。
        
        Args:
            detail: 处理进度描述
            
        Returns:
            bool: 更新是否成功
        """
        return self._do_update(
            process_result=ProcessResult.PROCESSING,
            result_detail=detail,
            update_end_time=False  # 处理中不更新结束时间
        )
    
    def _do_update(
        self,
        process_result: int,
        result_detail: str,
        oss_path: Optional[str] = None,
        data_type: Optional[str] = None,
        update_end_time: bool = True
    ) -> bool:
        """
        执行日志更新操作（内部方法）
        
        Args:
            process_result: 处理结果
            result_detail: 结果详情
            oss_path: OSS路径
            data_type: 数据类型
            update_end_time: 是否更新结束时间
            
        Returns:
            bool: 更新是否成功
        """
        if not self.log_id:
            logger.warning(f"[{self.task_id}] 日志ID不存在，无法更新日志")
            return False
        
        try:
            end_time = timezone.now() if update_end_time else None
            
            update_result = update_task_execution_log(
                log_id=self.log_id,
                process_result=process_result,
                result_detail=result_detail,
                oss_path=oss_path,
                end_time=end_time,
                updated_by=self.created_by
            )
            
            if update_result.get('success'):
                self._updated = True
                result_name = ProcessResult.get_description(process_result)
                logger.info(
                    f"[{self.task_id}] 任务执行日志更新成功: "
                    f"log_id={self.log_id}, result={result_name}"
                )
                return True
            else:
                logger.warning(
                    f"[{self.task_id}] 任务执行日志更新失败: "
                    f"{update_result.get('error')}"
                )
                return False
                
        except Exception as e:
            logger.error(
                f"[{self.task_id}] 更新任务执行日志异常: {str(e)}",
                exc_info=True
            )
            return False
    
    def get_log_id(self) -> Optional[int]:
        """
        获取日志记录ID
        
        Returns:
            Optional[int]: 日志ID，未创建则返回None
        """
        return self.log_id
    
    def is_created(self) -> bool:
        """
        检查日志是否已创建
        
        Returns:
            bool: 日志是否已创建
        """
        return self.log_id is not None

