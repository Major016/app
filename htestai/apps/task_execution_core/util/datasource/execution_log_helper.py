"""
任务执行日志数据库辅助工具模块
提供任务执行日志的创建、查询等功能
"""

import logging
from datetime import datetime
from typing import Dict, Any, Optional

from django.utils import timezone

from apps.models.task_execution_log_model import TaskExecutionLog
from utils.logger_utils import get_logger

# 设置日志记录器
logger = get_logger('task_execution_core')


def save_task_execution_log(
    task_id: str,
    process_type: int,
    process_result: int,
    result_detail: Optional[str] = None,
    process_id: Optional[int] = None,
    oss_path: Optional[str] = None,
    data_type: Optional[str] = None,
    start_time: Optional[datetime] = None,
    end_time: Optional[datetime] = None,
    created_by: Optional[str] = None
) -> Dict[str, Any]:
    """
    保存任务执行日志到数据库
    
    功能：
    1. 创建TaskExecutionLog记录
    2. 记录任务执行的详细信息
    3. 支持各种处理类型和结果
    
    Args:
        task_id: 任务ID
        process_type: 处理类型
            1-文档预处理
            2-图片预处理
            3-需求分析
            4-规则提取
            5-用例生成
        process_result: 处理结果
            0-处理中
            1-成功
            2-失败
        result_detail: 处理结果详情
        process_id: 关联ID（需求分析ID/规则提取ID/用例生成ID）
        oss_path: OSS存储路径
        data_type: 文件类型（如：markdown、json、image等）
        start_time: 开始时间
        end_time: 结束时间
        created_by: 创建人
        
    Returns:
        Dict: 包含以下字段
            - success: bool, 是否成功
            - log_id: int, 日志记录ID
            - created_at: str, 创建时间（ISO格式）
            - error: str, 错误信息（如果失败）
            
    Examples:
        >>> result = save_task_execution_log(
        ...     task_id="123",
        ...     process_type=1,
        ...     process_result=1,
        ...     result_detail="文档预处理成功",
        ...     data_type="markdown"
        ... )
        >>> print(result['success'])
        True
    """
    try:
        logger.info(f"[{task_id}] 保存任务执行日志: 处理类型={process_type}, 结果={process_result}")
        
        # 创建日志记录
        log = TaskExecutionLog.objects.create(
            task_id=int(task_id),
            process_id=process_id,
            process_type=process_type,
            process_result=process_result,
            result_detail=result_detail,
            oss_path=oss_path,
            data_type=data_type,
            start_time=start_time or timezone.now(),
            end_time=end_time,
            created_by=created_by or 'system',
            updated_by=created_by or 'system'
        )
        
        logger.info(f"[{task_id}] 任务执行日志保存成功: ID={log.id}")
        return {
            "success": True,
            "log_id": log.id,
            "created_at": log.created_at.isoformat()
        }
        
    except Exception as e:
        error_msg = f"保存任务执行日志时发生异常: {str(e)}"
        logger.error(f"[{task_id}] {error_msg}", exc_info=True)
        return {
            "success": False,
            "log_id": None,
            "error": error_msg
        }


def get_task_execution_logs(
    task_id: str,
    process_type: Optional[int] = None,
    process_result: Optional[int] = None
) -> Dict[str, Any]:
    """
    查询任务执行日志
    
    Args:
        task_id: 任务ID
        process_type: 处理类型（可选，用于筛选）
        process_result: 处理结果（可选，用于筛选）
        
    Returns:
        Dict: 包含以下字段
            - success: bool, 是否成功
            - logs: list, 日志记录列表
            - count: int, 记录数量
            - error: str, 错误信息（如果失败）
    """
    try:
        logger.info(f"[{task_id}] 查询任务执行日志")
        
        # 构建查询条件
        filters = {'task_id': int(task_id)}
        if process_type is not None:
            filters['process_type'] = process_type
        if process_result is not None:
            filters['process_result'] = process_result
        
        # 查询日志
        logs = TaskExecutionLog.objects.filter(**filters).order_by('-created_at')
        
        # 转换为字典列表
        log_list = []
        for log in logs:
            log_list.append({
                'id': log.id,
                'task_id': log.task_id,
                'process_id': log.process_id,
                'process_type': log.process_type,
                'process_result': log.process_result,
                'result_detail': log.result_detail,
                'oss_path': log.oss_path,
                'data_type': log.data_type,
                'start_time': log.start_time.isoformat() if log.start_time else None,
                'end_time': log.end_time.isoformat() if log.end_time else None,
                'created_at': log.created_at.isoformat(),
                'created_by': log.created_by,
            })
        
        logger.info(f"[{task_id}] 查询到 {len(log_list)} 条日志记录")
        return {
            "success": True,
            "logs": log_list,
            "count": len(log_list)
        }
        
    except Exception as e:
        error_msg = f"查询任务执行日志时发生异常: {str(e)}"
        logger.error(f"[{task_id}] {error_msg}", exc_info=True)
        return {
            "success": False,
            "logs": [],
            "count": 0,
            "error": error_msg
        }


def update_task_execution_log(
    log_id: int,
    process_result: Optional[int] = None,
    result_detail: Optional[str] = None,
    end_time: Optional[datetime] = None,
    oss_path: Optional[str] = None,
    updated_by: Optional[str] = None
) -> Dict[str, Any]:
    """
    更新任务执行日志
    
    Args:
        log_id: 日志记录ID
        process_result: 处理结果
        result_detail: 处理结果详情
        end_time: 结束时间
        oss_path: OSS存储路径
        updated_by: 更新人
        
    Returns:
        Dict: 包含以下字段
            - success: bool, 是否成功
            - log_id: int, 日志记录ID
            - updated_at: str, 更新时间（ISO格式）
            - error: str, 错误信息（如果失败）
    """
    try:
        logger.info(f"[log_id={log_id}] 更新任务执行日志")
        
        # 查询日志记录
        log = TaskExecutionLog.objects.get(id=log_id)
        
        # 更新字段
        if process_result is not None:
            log.process_result = process_result
        if result_detail is not None:
            log.result_detail = result_detail
        if end_time is not None:
            log.end_time = end_time
        if oss_path is not None:
            log.oss_path = oss_path
        if updated_by is not None:
            log.updated_by = updated_by
        
        log.save()
        
        logger.info(f"[log_id={log_id}] 任务执行日志更新成功")
        return {
            "success": True,
            "log_id": log.id,
            "updated_at": log.updated_at.isoformat()
        }
        
    except TaskExecutionLog.DoesNotExist:
        error_msg = f"日志记录不存在: log_id={log_id}"
        logger.error(error_msg)
        return {
            "success": False,
            "log_id": None,
            "error": error_msg
        }
    except Exception as e:
        error_msg = f"更新任务执行日志时发生异常: {str(e)}"
        logger.error(f"[log_id={log_id}] {error_msg}", exc_info=True)
        return {
            "success": False,
            "log_id": None,
            "error": error_msg
        }

