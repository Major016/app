from datetime import datetime
from celery import shared_task
from django.utils import timezone

from apps.models.task_management_model import TaskManagement
from apps.task_execution_core.interface.task_execution_interface import invoke_task_execution_flow
from utils.logger_utils import get_logger

logger = get_logger('celery_tasks')


def update_task_status(task_id: int, status: str, started_at: datetime = None, completed_at: datetime = None):
    """
    更新任务状态和时间
    
    Args:
        task_id: 任务ID
        status: 任务状态（待处理|处理中|处理完成）
        started_at: 开始时间（可选）
        completed_at: 完成时间（可选）
    """
    try:
        task = TaskManagement.objects.get(id=task_id)
        task.process_status = status
        
        if started_at:
            task.started_at = started_at
        
        if completed_at:
            task.completed_at = completed_at
            # 计算处理耗时（秒）
            if task.started_at:
                duration = (completed_at - task.started_at).total_seconds()
                task.duration = int(duration)
        
        task.save()
        logger.info(f"任务 {task_id} 状态已更新为: {status}")
    except TaskManagement.DoesNotExist:
        logger.error(f"任务 {task_id} 不存在，无法更新状态")
    except Exception as e:
        logger.error(f"更新任务 {task_id} 状态失败: {e}", exc_info=True)


@shared_task(
    bind=True,  # 绑定任务实例，可通过 self 访问任务信息（如 self.request.id）
    queue='normal_priority',  # 指定任务队列为普通优先级
    time_limit=30 * 60,  # 必须：任务硬超时时间（秒），与全局配置保持一致，超时会被强制终止
    soft_time_limit=28 * 60,  # 推荐：任务软超时时间（秒），比硬超时少2分钟，超时会抛出 SoftTimeLimitExceeded 异常，允许优雅处理
    acks_late=True,  # 推荐：延迟确认，任务执行完才确认，防止任务丢失（Worker 崩溃时任务会重新入队）
    reject_on_worker_lost=True,  # 推荐：Worker 意外退出时拒绝任务，防止任务丢失
    track_started=True,  # 推荐：追踪任务启动状态，与全局配置保持一致
    ignore_result=False,  # 可选：是否忽略任务结果（False 表示需要存储结果，便于调试和监控）
)
def execute_single_task(self, task_data: dict):
    """
    异步执行单个任务（普通优先级）

    Args:
        task_data: 任务数据字典，包含以下字段：
            - id: 任务ID
            - title: 任务标题
            - analysisType: 分析类型
            - processMode: 处理模式
            - processStatus: 处理状态
            - productName: 产品名称
            - requester: 请求者
            - sourceKey: 源键
            - sourceName: 源名称
            - taskType: 任务类型
            - textModel: 文本模型
            - vlModel: VL模型
            - isCache: 是否使用缓存
            - reqNo: 需求编号（可选）
            - reqName: 需求名称（可选）

    Returns:
        dict: 任务执行结果
    """
    task_id = task_data.get('id')
    task_title = task_data.get('title')

    logger.info(f"[Celery Task {self.request.id}] [普通优先级] 开始执行任务: {task_title} (ID: {task_id})")

    # 更新任务状态为"处理中"，设置开始时间
    started_at = timezone.now()
    update_task_status(task_id, '处理中', started_at=started_at)

    try:
        final_state = invoke_task_execution_flow(task_data)
        logger.info(f"[Celery Task {self.request.id}] [普通优先级] 任务执行成功: {task_title}")

        # 更新任务状态为"处理完成"，设置结束时间
        completed_at = timezone.now()
        update_task_status(task_id, '处理完成', completed_at=completed_at)

        return {
            'success': True,
            'task_id': task_id,
            'celery_task_id': self.request.id,
            'priority': 'normal',
            'final_state': final_state,
            'message': f'任务 {task_title} 执行成功'
        }

    except Exception as e:
        logger.error(f"[Celery Task {self.request.id}] [普通优先级] 任务执行失败: {e}", exc_info=True)

        # 更新任务状态为"处理完成"（失败）
        completed_at = timezone.now()
        update_task_status(task_id, '处理完成', completed_at=completed_at)
        
        return {
            'success': False,
            'task_id': task_id,
            'celery_task_id': self.request.id,
            'priority': 'normal',
            'error': str(e)
        }


@shared_task(
    bind=True,  # 绑定任务实例
    queue='high_priority',  # 指定任务队列为高优先级
    time_limit=30 * 60,  # 必须：任务硬超时时间（秒），与全局配置保持一致，超时会被强制终止
    soft_time_limit=28 * 60,  # 推荐：任务软超时时间（秒），比硬超时少2分钟，超时会抛出 SoftTimeLimitExceeded 异常，允许优雅处理
    acks_late=True,  # 推荐：延迟确认，任务执行完才确认，防止任务丢失（Worker 崩溃时任务会重新入队）
    reject_on_worker_lost=True,  # 推荐：Worker 意外退出时拒绝任务，防止任务丢失
    track_started=True,  # 推荐：追踪任务启动状态，与全局配置保持一致
    ignore_result=False,  # 可选：是否忽略任务结果（False 表示需要存储结果，便于调试和监控）
)
def manually_execute_single_task(self, task_data: dict):
    """
    手动执行单个任务（高优先级）

    Args:
        task_data: 任务数据字典，包含以下字段：
            - id: 任务ID
            - title: 任务标题
            - analysisType: 分析类型
            - processMode: 处理模式
            - processStatus: 处理状态
            - productName: 产品名称
            - requester: 请求者
            - sourceKey: 源键
            - sourceName: 源名称
            - taskType: 任务类型
            - textModel: 文本模型
            - vlModel: VL模型
            - reqNo: 需求编号（可选）
            - reqName: 需求名称（可选）

    Returns:
        dict: 任务执行结果
    """
    task_id = task_data.get('id')
    task_title = task_data.get('title')

    logger.info(f"[Celery Task {self.request.id}] [高优先级] 开始执行任务: {task_title} (ID: {task_id})")

    # 更新任务状态为"处理中"，设置开始时间
    started_at = timezone.now()
    update_task_status(task_id, '处理中', started_at=started_at)

    try:
        invoke_task_execution_flow(task_data)
        logger.info(f"[Celery Task {self.request.id}] [高优先级] 任务执行成功: {task_title}")

        # 更新任务状态为"处理完成"，设置结束时间
        completed_at = timezone.now()
        update_task_status(task_id, '处理完成', completed_at=completed_at)

        return {
            'success': True,
            'task_id': task_id,
            'celery_task_id': self.request.id,
            'priority': 'high',
            'message': f'任务 {task_title} 执行成功'
        }

    except Exception as e:
        logger.error(f"[Celery Task {self.request.id}] [高优先级] 任务执行失败: {e}", exc_info=True)

        # 更新任务状态为"处理完成"（失败）
        completed_at = timezone.now()
        update_task_status(task_id, '处理完成', completed_at=completed_at)
        
        return {
            'success': False,
            'task_id': task_id,
            'celery_task_id': self.request.id,
            'priority': 'high',
            'error': str(e)
        }
