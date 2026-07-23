"""
OSS辅助工具模块
提供Markdown文件上传到OSS等功能
"""

import logging
from datetime import datetime
from typing import Dict, Any, Optional

from utils.logger_utils import get_logger
from utils.oss_utils import get_oss_client

# 设置日志记录器
logger = get_logger('task_execution_core')

# 初始化OSS客户端
oss_client = get_oss_client()


def upload_markdown_to_oss(
    content: str,
    task_id: str,
    log_id: int,
    page_name: str = "Wiki文档",
    file_prefix: str = "markdown",
) -> Dict[str, Any]:
    """
    通用的Markdown文件上传到OSS的工具
    
    功能：
    1. 生成唯一的文件名
    2. 将Markdown内容上传到OSS
    3. 返回OSS路径和上传结果
    
    Args:
        content: Markdown文本内容
        task_id: 任务ID，用于生成文件名
        file_prefix: 文件前缀，默认为"markdown"
        log_id: 日志ID
        page_name: Wiki文档名称
        
    Returns:
        Dict: 包含以下字段
            - success: bool, 是否成功
            - oss_path: str, OSS存储路径
            - file_size: int, 文件大小（字节）
            - url: str, OSS访问URL
            - error: str, 错误信息（如果失败）
    """
    try:
        # 构建OSS路径
        if file_prefix:
            oss_key = f"task/{file_prefix}/{task_id}/{log_id}/{page_name}.md"
        else:
            oss_key = f"task/markdown/{task_id}_{log_id}.md"
        # 将内容转换为字节
        content_bytes = content.encode('utf-8')
        file_size = len(content_bytes)
        
        logger.info(f"[{task_id}] 开始上传Markdown到OSS: {oss_key}, 大小: {file_size} 字节")
        
        # 上传到OSS
        result = oss_client.upload_file(
            file_key=oss_key,
            file_data=content_bytes,
            content_type='text/markdown; charset=utf-8'
        )
        
        if result.get('success'):
            logger.info(f"[{task_id}] Markdown上传成功: {oss_key}")
            return {
                "success": True,
                "oss_path": oss_key,
                "file_size": file_size,
                "url": result.get('url', '')
            }
        else:
            error_msg = result.get('error', '上传失败')
            logger.error(f"[{task_id}] Markdown上传失败: {error_msg}")
            return {
                "success": False,
                "oss_path": "",
                "file_size": file_size,
                "error": error_msg
            }
            
    except Exception as e:
        error_msg = f"上传Markdown到OSS时发生异常: {str(e)}"
        logger.error(f"[{task_id}] {error_msg}", exc_info=True)
        return {
            "success": False,
            "oss_path": "",
            "file_size": 0,
            "error": error_msg
        }


def upload_file_to_oss(
    file_data: bytes,
    task_id: str,
    log_id: int,
    file_extension: str = "txt",
    file_prefix: str = "file",
    content_type: str = "application/octet-stream"
) -> Dict[str, Any]:
    """
    通用的文件上传到OSS的工具
    
    Args:
        file_data: 文件二进制数据
        task_id: 任务ID，用于生成文件名
        file_extension: 文件扩展名（不包含点）
        file_prefix: 文件前缀，默认为"file"
        log_id: 日志ID
        content_type: 文件MIME类型
        
    Returns:
        Dict: 包含以下字段
            - success: bool, 是否成功
            - oss_path: str, OSS存储路径
            - file_size: int, 文件大小（字节）
            - url: str, OSS访问URL
            - error: str, 错误信息（如果失败）
    """
    try:
        # 生成唯一的文件名
        timestamp = datetime.now().strftime("%Y%m%d%H%M%S")
        date_str = datetime.now().strftime("%Y%m%d")
        
        # 构建OSS路径
        if file_prefix:
            oss_key = f"task/{file_prefix}/{task_id}/{log_id}/{file_prefix}_{task_id}_{timestamp}.{file_extension}"
        else:
            oss_key = f"tasks/{date_str}/{file_prefix}_{task_id}_{timestamp}.{file_extension}"
        
        file_size = len(file_data)
        logger.info(f"[{task_id}] 开始上传文件到OSS: {oss_key}, 大小: {file_size} 字节")
        
        # 上传到OSS
        result = oss_client.upload_file(
            file_key=oss_key,
            file_data=file_data,
            content_type=content_type
        )
        
        if result.get('success'):
            logger.info(f"[{task_id}] 文件上传成功: {oss_key}")
            return {
                "success": True,
                "oss_path": oss_key,
                "file_size": file_size,
                "url": result.get('url', '')
            }
        else:
            error_msg = result.get('error', '上传失败')
            logger.error(f"[{task_id}] 文件上传失败: {error_msg}")
            return {
                "success": False,
                "oss_path": "",
                "file_size": file_size,
                "error": error_msg
            }
            
    except Exception as e:
        error_msg = f"上传文件到OSS时发生异常: {str(e)}"
        logger.error(f"[{task_id}] {error_msg}", exc_info=True)
        return {
            "success": False,
            "oss_path": "",
            "file_size": 0,
            "error": error_msg
        }

