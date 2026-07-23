"""
数据库工具模块
提供任务执行日志等数据库操作功能
"""

from .execution_log_helper import save_task_execution_log

__all__ = [
    'save_task_execution_log',
]

