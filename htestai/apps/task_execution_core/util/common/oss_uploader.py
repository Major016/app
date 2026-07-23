"""
任务OSS上传统一处理模块

提供统一的OSS上传管理器，简化任务执行过程中的文件上传操作。
自动处理task_id、log_id等参数，提供便捷的上传方法。
"""

import json
from typing import Optional, Dict, Any
from datetime import datetime

from utils.logger_utils import get_logger
from apps.task_execution_core.util.oss.oss_helper import upload_markdown_to_oss, upload_file_to_oss

logger = get_logger('task_execution_core')


class TaskOSSUploader:
    """
    任务OSS上传管理器
    
    用于统一管理任务执行过程中的文件上传操作，提供便捷的上传方法。
    自动维护task_id和log_id，简化调用代码。
    
    使用方式：
    ```python
    # 基础用法
    uploader = TaskOSSUploader(task_id="123", log_id=456)
    
    # 上传Markdown文件
    result = uploader.upload_markdown(
        content=markdown_content,
        page_name="文档名称",
        file_prefix="raw_markdown"
    )
    
    # 上传JSON数据
    result = uploader.upload_json(
        data={"key": "value"},
        file_prefix="ocr_results"
    )
    
    # 上传任意文件
    result = uploader.upload_file(
        file_data=b"binary data",
        file_extension="pdf",
        file_prefix="attachment"
    )
    ```
    
    Attributes:
        task_id: 任务ID
        log_id: 日志ID（可选）
    """
    
    def __init__(self, task_id: str, log_id: Optional[int] = None):
        """
        初始化OSS上传器
        
        Args:
            task_id: 任务ID
            log_id: 日志ID（可选，某些上传可能不关联日志）
        """
        self.task_id = str(task_id)
        self.log_id = log_id if log_id else 0
        self._uploaded_files: list = []  # 记录已上传的文件
    
    def upload_markdown(
        self,
        content: str,
        page_name: str = "document",
        file_prefix: str = "markdown"
    ) -> Dict[str, Any]:
        """
        上传Markdown文件到OSS
        
        Args:
            content: Markdown文本内容
            page_name: 文档名称，用于生成文件名
            file_prefix: 文件前缀（如：raw_markdown, markdown_with_images）
            
        Returns:
            Dict: 上传结果
                - success: bool, 是否成功
                - oss_path: str, OSS存储路径
                - file_size: int, 文件大小（字节）
                - url: str, OSS访问URL（如果成功）
                - error: str, 错误信息（如果失败）
        """
        logger.info(
            f"[{self.task_id}] 上传Markdown: "
            f"page_name={page_name}, prefix={file_prefix}, log_id={self.log_id}"
        )
        
        try:
            result = upload_markdown_to_oss(
                content=content,
                task_id=self.task_id,
                log_id=self.log_id,
                page_name=page_name,
                file_prefix=file_prefix
            )
            
            if result.get('success'):
                self._record_upload(result, 'markdown', page_name)
                logger.info(
                    f"[{self.task_id}] Markdown上传成功: "
                    f"{result.get('oss_path')}, size={result.get('file_size')} bytes"
                )
            else:
                logger.warning(
                    f"[{self.task_id}] Markdown上传失败: {result.get('error')}"
                )
            
            return result
            
        except Exception as e:
            error_msg = f"上传Markdown异常: {str(e)}"
            logger.error(f"[{self.task_id}] {error_msg}", exc_info=True)
            return {
                "success": False,
                "oss_path": "",
                "file_size": 0,
                "error": error_msg
            }
    
    def upload_json(
        self,
        data: Dict[str, Any],
        file_prefix: str = "data",
        pretty: bool = True
    ) -> Dict[str, Any]:
        """
        上传JSON数据到OSS
        
        Args:
            data: 要上传的字典数据
            file_prefix: 文件前缀（如：ocr_results, analysis_result）
            pretty: 是否格式化JSON（缩进）
            
        Returns:
            Dict: 上传结果（同upload_markdown）
        """
        logger.info(
            f"[{self.task_id}] 上传JSON数据: "
            f"prefix={file_prefix}, log_id={self.log_id}"
        )
        
        try:
            # 将字典转换为JSON字符串
            if pretty:
                json_content = json.dumps(data, ensure_ascii=False, indent=2)
            else:
                json_content = json.dumps(data, ensure_ascii=False)
            
            json_bytes = json_content.encode('utf-8')
            
            result = upload_file_to_oss(
                file_data=json_bytes,
                task_id=self.task_id,
                log_id=self.log_id,
                file_extension="json",
                file_prefix=file_prefix,
                content_type="application/json; charset=utf-8"
            )
            
            if result.get('success'):
                self._record_upload(result, 'json', file_prefix)
                logger.info(
                    f"[{self.task_id}] JSON上传成功: "
                    f"{result.get('oss_path')}, size={result.get('file_size')} bytes"
                )
            else:
                logger.warning(
                    f"[{self.task_id}] JSON上传失败: {result.get('error')}"
                )
            
            return result
            
        except Exception as e:
            error_msg = f"上传JSON异常: {str(e)}"
            logger.error(f"[{self.task_id}] {error_msg}", exc_info=True)
            return {
                "success": False,
                "oss_path": "",
                "file_size": 0,
                "error": error_msg
            }
    
    def upload_file(
        self,
        file_data: bytes,
        file_extension: str,
        file_prefix: str = "file",
        content_type: str = "application/octet-stream"
    ) -> Dict[str, Any]:
        """
        上传任意文件到OSS
        
        Args:
            file_data: 文件二进制数据
            file_extension: 文件扩展名（不包含点，如：pdf, xlsx, png）
            file_prefix: 文件前缀
            content_type: 文件MIME类型
            
        Returns:
            Dict: 上传结果（同upload_markdown）
        """
        logger.info(
            f"[{self.task_id}] 上传文件: "
            f"extension={file_extension}, prefix={file_prefix}, log_id={self.log_id}"
        )
        
        try:
            result = upload_file_to_oss(
                file_data=file_data,
                task_id=self.task_id,
                log_id=self.log_id,
                file_extension=file_extension,
                file_prefix=file_prefix,
                content_type=content_type
            )
            
            if result.get('success'):
                self._record_upload(result, file_extension, file_prefix)
                logger.info(
                    f"[{self.task_id}] 文件上传成功: "
                    f"{result.get('oss_path')}, size={result.get('file_size')} bytes"
                )
            else:
                logger.warning(
                    f"[{self.task_id}] 文件上传失败: {result.get('error')}"
                )
            
            return result
            
        except Exception as e:
            error_msg = f"上传文件异常: {str(e)}"
            logger.error(f"[{self.task_id}] {error_msg}", exc_info=True)
            return {
                "success": False,
                "oss_path": "",
                "file_size": 0,
                "error": error_msg
            }
    
    def upload_text(
        self,
        content: str,
        file_extension: str = "txt",
        file_prefix: str = "text",
        encoding: str = "utf-8"
    ) -> Dict[str, Any]:
        """
        上传文本文件到OSS
        
        Args:
            content: 文本内容
            file_extension: 文件扩展名（默认txt）
            file_prefix: 文件前缀
            encoding: 文本编码（默认utf-8）
            
        Returns:
            Dict: 上传结果（同upload_markdown）
        """
        try:
            content_bytes = content.encode(encoding)
            content_type = f"text/plain; charset={encoding}"
            
            return self.upload_file(
                file_data=content_bytes,
                file_extension=file_extension,
                file_prefix=file_prefix,
                content_type=content_type
            )
            
        except Exception as e:
            error_msg = f"上传文本文件异常: {str(e)}"
            logger.error(f"[{self.task_id}] {error_msg}", exc_info=True)
            return {
                "success": False,
                "oss_path": "",
                "file_size": 0,
                "error": error_msg
            }
    
    def update_log_id(self, log_id: int) -> None:
        """
        更新日志ID
        
        某些场景下，创建uploader时还没有log_id，需要后续更新。
        
        Args:
            log_id: 新的日志ID
        """
        old_log_id = self.log_id
        self.log_id = log_id
        logger.debug(
            f"[{self.task_id}] 更新log_id: {old_log_id} -> {log_id}"
        )
    
    def get_uploaded_files(self) -> list:
        """
        获取已上传的文件列表
        
        Returns:
            list: 已上传文件的信息列表
        """
        return self._uploaded_files.copy()
    
    def get_upload_summary(self) -> Dict[str, Any]:
        """
        获取上传统计摘要
        
        Returns:
            Dict: 包含上传统计信息
                - total_count: 总上传文件数
                - success_count: 成功上传文件数
                - total_size: 总文件大小（字节）
                - files: 文件列表
        """
        total_count = len(self._uploaded_files)
        success_count = sum(1 for f in self._uploaded_files if f.get('success'))
        total_size = sum(f.get('file_size', 0) for f in self._uploaded_files)
        
        return {
            "total_count": total_count,
            "success_count": success_count,
            "total_size": total_size,
            "files": self._uploaded_files.copy()
        }
    
    def _record_upload(
        self,
        result: Dict[str, Any],
        file_type: str,
        file_name: str
    ) -> None:
        """
        记录上传信息（内部方法）
        
        Args:
            result: 上传结果
            file_type: 文件类型
            file_name: 文件名称
        """
        record = {
            "timestamp": datetime.now().isoformat(),
            "file_type": file_type,
            "file_name": file_name,
            "success": result.get('success', False),
            "oss_path": result.get('oss_path', ''),
            "file_size": result.get('file_size', 0)
        }
        self._uploaded_files.append(record)
    
    def __repr__(self) -> str:
        """字符串表示"""
        return (
            f"TaskOSSUploader(task_id={self.task_id}, log_id={self.log_id}, "
            f"uploaded={len(self._uploaded_files)})"
        )

