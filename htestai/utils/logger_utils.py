"""
日志工具模块
提供便捷的日志记录方法
"""
import logging
import traceback
import json
from functools import wraps
from typing import Optional, Any, Dict, List


def get_logger(name: str = 'apps') -> logging.Logger:
    """
    获取日志记录器
    
    Args:
        name: 日志记录器名称，默认为 'apps'
    
    Returns:
        logging.Logger: 日志记录器实例
    """
    return logging.getLogger(name)


def log_function_call(func):
    """
    函数调用日志装饰器
    记录函数的调用、参数和返回值
    """
    @wraps(func)
    def wrapper(*args, **kwargs):
        logger = get_logger()
        func_name = func.__name__
        
        # 记录函数调用
        logger.debug(f"调用函数: {func_name}")
        logger.debug(f"参数: args={args}, kwargs={kwargs}")
        
        try:
            result = func(*args, **kwargs)
            logger.debug(f"函数 {func_name} 执行成功，返回值: {result}")
            return result
        except Exception as e:
            logger.error(f"函数 {func_name} 执行失败: {str(e)}")
            logger.error(f"错误详情: {traceback.format_exc()}")
            raise
    
    return wrapper


def log_api_request(view_func):
    """
    API请求日志装饰器
    记录API请求的详细信息
    
    注意：Django 的 request.body 只能读取一次，所以在读取后需要重新设置 request._body
    以确保视图函数能够正常读取请求体。
    """
    @wraps(view_func)
    def wrapper(request, *args, **kwargs):
        logger = get_logger()
        
        # 记录请求信息
        logger.info(f"API请求: {request.method} {request.path}")
        logger.debug(f"请求头: {dict(request.headers)}")
        logger.debug(f"请求参数: {request.GET}")
        
        # 处理请求体，正确显示中文
        # 重要：Django 的 request.body 只能读取一次，需要先保存再重新设置
        # 确保读取后重新设置 request._body，这样视图函数可以正常读取
        body_bytes = None
        try:
            # 如果 _body 已经存在，直接使用；否则读取并保存
            if hasattr(request, '_body') and request._body is not None:
                body_bytes = request._body
            else:
                # 读取请求体（这会消耗流，所以需要保存）
                body_bytes = request.body
                # 重新设置 _body，这样视图函数可以再次读取
                request._body = body_bytes
            
            if body_bytes:
                # 尝试解码为UTF-8字符串
                body_str = body_bytes.decode('utf-8')
                # 尝试解析为JSON并格式化输出
                try:
                    body_json = json.loads(body_str)
                    logger.debug(f"请求体: {json.dumps(body_json, ensure_ascii=False, indent=2)}")
                except (json.JSONDecodeError, ValueError):
                    # 如果不是JSON，直接输出字符串
                    logger.debug(f"请求体: {body_str}")
            else:
                logger.debug("请求体: (空)")
        except UnicodeDecodeError:
            # 如果解码失败，尝试其他编码或显示原始字节
            logger.debug(f"请求体: {body_bytes if body_bytes else '(无法读取)'}")
        except Exception as e:
            # 捕获其他可能的异常，避免影响请求处理
            logger.warning(f"读取请求体时发生错误: {str(e)}")
        
        try:
            response = view_func(request, *args, **kwargs)
            logger.info(f"API响应: {response.status_code}")
            return response
        except Exception as e:
            logger.error(f"API请求失败: {str(e)}")
            logger.error(f"错误详情: {traceback.format_exc()}")
            raise
    
    return wrapper


class LoggerMixin:
    """
    日志混入类
    为类提供日志功能
    """
    
    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self.logger = get_logger(self.__class__.__module__)
    
    def log_info(self, message: str, **kwargs):
        """记录信息日志"""
        self.logger.info(message, **kwargs)
    
    def log_debug(self, message: str, **kwargs):
        """记录调试日志"""
        self.logger.debug(message, **kwargs)
    
    def log_warning(self, message: str, **kwargs):
        """记录警告日志"""
        self.logger.warning(message, **kwargs)
    
    def log_error(self, message: str, **kwargs):
        """记录错误日志"""
        self.logger.error(message, **kwargs)
    
    def log_critical(self, message: str, **kwargs):
        """记录严重错误日志"""
        self.logger.critical(message, **kwargs)


def log_performance(func):
    """
    性能日志装饰器
    记录函数执行时间
    """
    import time
    
    @wraps(func)
    def wrapper(*args, **kwargs):
        logger = get_logger()
        start_time = time.time()
        
        try:
            result = func(*args, **kwargs)
            end_time = time.time()
            execution_time = end_time - start_time
            logger.info(f"函数 {func.__name__} 执行时间: {execution_time:.4f} 秒")
            return result
        except Exception as e:
            end_time = time.time()
            execution_time = end_time - start_time
            logger.error(f"函数 {func.__name__} 执行失败，耗时: {execution_time:.4f} 秒，错误: {str(e)}")
            raise
    
    return wrapper


# 便捷的日志记录函数
def log_info(message: str, logger_name: str = 'apps', **kwargs):
    """记录信息日志"""
    get_logger(logger_name).info(message, **kwargs)


def log_debug(message: str, logger_name: str = 'apps', **kwargs):
    """记录调试日志"""
    get_logger(logger_name).debug(message, **kwargs)


def log_warning(message: str, logger_name: str = 'apps', **kwargs):
    """记录警告日志"""
    get_logger(logger_name).warning(message, **kwargs)


def log_error(message: str, logger_name: str = 'apps', **kwargs):
    """记录错误日志"""
    get_logger(logger_name).error(message, **kwargs)


def log_critical(message: str, logger_name: str = 'apps', **kwargs):
    """记录严重错误日志"""
    get_logger(logger_name).critical(message, **kwargs)


def log_exception(message: str = "发生异常", logger_name: str = 'apps', **kwargs):
    """记录异常日志"""
    logger = get_logger(logger_name)
    logger.error(message, **kwargs)
    logger.error(f"异常详情: {traceback.format_exc()}")


def log_with_context(message: str, level: str = 'INFO', logger_name: str = 'apps', 
                    trace_id: str = None, span_id: str = None, parent_id: str = None, 
                    uid: str = None, **kwargs):
    """
    记录带有上下文信息的日志
    
    Args:
        message: 日志消息
        level: 日志级别 (DEBUG, INFO, WARNING, ERROR, CRITICAL)
        logger_name: 日志器名称
        trace_id: 链路追踪ID
        span_id: 跨度ID
        parent_id: 父级ID
        uid: 用户ID
        **kwargs: 其他额外参数
    """
    logger = get_logger(logger_name)
    
    # 创建日志记录
    record = logger.makeRecord(
        logger.name, 
        getattr(logging, level.upper(), logging.INFO), 
        "", 0, message, (), None
    )
    
    # 添加自定义字段
    if trace_id:
        record.traceId = trace_id
    if span_id:
        record.spanId = span_id
    if parent_id:
        record.parentId = parent_id
    if uid:
        record.uid = uid
    
    # 记录日志
    logger.handle(record)


def log_api_with_trace(message: str, trace_id: str = None, span_id: str = None, 
                      parent_id: str = None, uid: str = None, logger_name: str = 'apps'):
    """
    记录API相关的日志，包含链路追踪信息
    
    Args:
        message: 日志消息
        trace_id: 链路追踪ID
        span_id: 跨度ID
        parent_id: 父级ID
        uid: 用户ID
        logger_name: 日志器名称
    """
    log_with_context(
        message=message,
        level='INFO',
        logger_name=logger_name,
        trace_id=trace_id,
        span_id=span_id,
        parent_id=parent_id,
        uid=uid
    )


def log_business(message: str, uid: str = None, logger_name: str = 'apps'):
    """
    记录业务日志
    
    Args:
        message: 日志消息
        uid: 用户ID
        logger_name: 日志器名称
    """
    log_with_context(
        message=message,
        level='INFO',
        logger_name=logger_name,
        uid=uid
    ) 