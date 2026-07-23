"""
OSS (Object Storage Service) 通用工具类
提供阿里云OSS的通用操作方法
"""
import base64
import oss2
from typing import Optional, Dict, Any, List
from django.conf import settings
from utils.logger_utils import get_logger

# 获取日志记录器
logger = get_logger('oss_utils')


class OSSClient:
    """OSS客户端封装类"""

    def __init__(self, config: Optional[Dict[str, str]] = None):
        """
        初始化OSS客户端
        
        Args:
            config: OSS配置字典，包含access_key_id, access_key_secret, endpoint, bucket_name
                   如果为None，则使用Django settings中的ALI_OSS_CONFIG
        """
        if config is None:
            config = getattr(settings, 'ALI_OSS_CONFIG', {})

        if not config:
            raise ValueError("OSS配置不能为空")

        required_keys = ['access_key_id', 'access_key_secret', 'endpoint', 'bucket_name']
        for key in required_keys:
            if key not in config:
                raise ValueError(f"OSS配置缺少必需的键: {key}")

        self.config = config
        self._auth = None
        self._bucket = None
        self._initialize_client()

    def _initialize_client(self):
        """初始化OSS认证和Bucket对象"""
        try:
            self._auth = oss2.Auth(
                self.config["access_key_id"],
                self.config["access_key_secret"]
            )
            self._bucket = oss2.Bucket(
                self._auth,
                self.config["endpoint"],
                self.config["bucket_name"]
            )
            logger.info(f"OSS客户端初始化成功，Bucket: {self.config['bucket_name']}")
        except Exception as e:
            logger.error(f"OSS客户端初始化失败: {str(e)}")
            raise

    @property
    def bucket(self):
        """获取Bucket对象"""
        if self._bucket is None:
            self._initialize_client()
        return self._bucket

    def download_file(self, file_key: str) -> Dict[str, Any]:
        """
        从OSS下载文件并返回base64编码
        
        Args:
            file_key: 文件在OSS中的键名
            
        Returns:
            Dict: 包含文件信息和base64数据的字典
                - success: bool, 操作是否成功
                - file: str, 文件路径
                - base64: str, base64编码的文件内容
                - error: str, 错误信息（如果失败）
        """
        try:
            # 去掉可能多余的斜杠
            file_key = file_key.lstrip("/")

            obj = self.bucket.get_object(file_key)
            file_data = obj.read()
            file_base64 = base64.b64encode(file_data).decode("utf-8")

            logger.info(f"成功下载文件: {file_key}")
            return {
                "success": True,
                "file": f"/{file_key}",
                "base64": file_base64
            }
        except Exception as e:
            error_msg = f"OSS下载文件失败: {str(e)}"
            logger.error(f"{error_msg}, 文件: {file_key}")
            return {
                "success": False,
                "file": f"/{file_key}",
                "base64": "",
                "error": error_msg
            }

    def upload_file(self, file_key: str, file_data: bytes, content_type: Optional[str] = None) -> Dict[str, Any]:
        """
        上传文件到OSS
        
        Args:
            file_key: 文件在OSS中的键名
            file_data: 文件二进制数据
            content_type: 文件MIME类型
            
        Returns:
            Dict: 包含上传结果的字典
                - success: bool, 操作是否成功
                - file: str, 文件路径
                - url: str, 文件访问URL
                - error: str, 错误信息（如果失败）
        """
        try:
            # 去掉可能多余的斜杠
            file_key = file_key.lstrip("/")

            # 设置请求头
            headers = {}
            if content_type:
                headers['Content-Type'] = content_type

            result = self.bucket.put_object(file_key, file_data, headers=headers)

            # 构建文件访问URL
            file_url = f"{self.config['endpoint'].rstrip('/')}/{self.config['bucket_name']}/{file_key}"

            logger.info(f"成功上传文件: {file_key}")
            return {
                "success": True,
                "file": f"/{file_key}",
                "url": file_url,
                "etag": result.etag
            }
        except Exception as e:
            error_msg = f"OSS上传文件失败: {str(e)}"
            logger.error(f"{error_msg}, 文件: {file_key}")
            return {
                "success": False,
                "file": f"/{file_key}",
                "url": "",
                "error": error_msg
            }

    def delete_file(self, file_key: str) -> Dict[str, Any]:
        """
        从OSS删除文件
        
        Args:
            file_key: 文件在OSS中的键名
            
        Returns:
            Dict: 包含删除结果的字典
                - success: bool, 操作是否成功
                - file: str, 文件路径
                - error: str, 错误信息（如果失败）
        """
        try:
            # 去掉可能多余的斜杠
            file_key = file_key.lstrip("/")

            self.bucket.delete_object(file_key)

            logger.info(f"成功删除文件: {file_key}")
            return {
                "success": True,
                "file": f"/{file_key}"
            }
        except Exception as e:
            error_msg = f"OSS删除文件失败: {str(e)}"
            logger.error(f"{error_msg}, 文件: {file_key}")
            return {
                "success": False,
                "file": f"/{file_key}",
                "error": error_msg
            }

    def list_files(self, prefix: str = "", max_keys: int = 100) -> Dict[str, Any]:
        """
        列出OSS中的文件
        
        Args:
            prefix: 文件前缀过滤
            max_keys: 最大返回文件数量
            
        Returns:
            Dict: 包含文件列表的字典
                - success: bool, 操作是否成功
                - files: List[str], 文件路径列表
                - count: int, 文件数量
                - error: str, 错误信息（如果失败）
        """
        try:
            files = []
            for obj in oss2.ObjectIterator(self.bucket, prefix=prefix, max_keys=max_keys):
                files.append(obj.key)

            logger.info(f"成功列出文件，前缀: {prefix}, 数量: {len(files)}")
            return {
                "success": True,
                "files": files,
                "count": len(files)
            }
        except Exception as e:
            error_msg = f"OSS列出文件失败: {str(e)}"
            logger.error(f"{error_msg}, 前缀: {prefix}")
            return {
                "success": False,
                "files": [],
                "count": 0,
                "error": error_msg
            }

    def file_exists(self, file_key: str) -> bool:
        """
        检查文件是否存在
        
        Args:
            file_key: 文件在OSS中的键名
            
        Returns:
            bool: 文件是否存在
        """
        try:
            # 去掉可能多余的斜杠
            file_key = file_key.lstrip("/")

            return self.bucket.object_exists(file_key)
        except Exception as e:
            logger.error(f"检查文件存在性失败: {str(e)}, 文件: {file_key}")
            return False

    def upload_file_from_path(self, local_file_path: str, remote_file_path: str) -> None:
        """
        上传本地文件到OSS（流式，适合大文件）
        Args:
            local_file_path: 本地文件路径
            remote_file_path: 远程文件路径（对象Key）
        """
        self.bucket.put_object_from_file(remote_file_path, local_file_path)

    def put_object(self,
                   key: str,
                   data,
                   headers: Optional[Dict[str, str]] = None,
                   progress_callback=None):
        """
        直接调用底层 put_object（支持流/迭代器），用于高阶场景
        Args:
            key: 对象Key
            data: 可为 bytes、可迭代字节流或文件对象
            headers: 头参数
            progress_callback: 进度回调
        Returns:
            PutObjectResult: oss2 返回对象
        """
        return self.bucket.put_object(key,
                                      data,
                                      headers=headers,
                                      progress_callback=progress_callback)

    def download_file_to_path(self, remote_file_path: str, local_file_path: str) -> None:
        """
        从OSS下载到本地文件（流式，适合大文件）
        Args:
            remote_file_path: 远程文件路径（对象Key）
            local_file_path: 本地文件保存路径
        """
        self.bucket.get_object_to_file(remote_file_path, local_file_path)

    def list_objects(self, prefix: str = ''):
        """
        返回对象迭代器（适合大列表的边迭代边处理）
        Args:
            prefix: 前缀过滤
        Returns:
            ObjectIterator
        """
        return oss2.ObjectIterator(self.bucket, prefix=prefix)

    def get_object(self,
                   key: str,
                   byte_range=None,
                   headers: Optional[Dict[str, str]] = None,
                   progress_callback=None,
                   process: Optional[str] = None,
                   params: Optional[Dict[str, Any]] = None):
        """
        获取对象的流式响应，支持范围下载与处理参数
        """
        return self.bucket.get_object(
            key,
            byte_range=byte_range,
            headers=headers,
            progress_callback=progress_callback,
            process=process,
            params=params
        )


# 全局OSS客户端实例（单例模式）
_oss_client = None


def get_oss_client(config: Optional[Dict[str, str]] = None) -> OSSClient:
    """
    获取OSS客户端实例（单例模式）
    
    Args:
        config: OSS配置字典，如果为None则使用Django settings中的配置
        
    Returns:
        OSSClient: OSS客户端实例
    """
    global _oss_client

    if _oss_client is None:
        _oss_client = OSSClient(config)

    return _oss_client


def download_file_from_oss(file_key: str, config: Optional[Dict[str, str]] = None) -> Dict[str, Any]:
    """
    便捷函数：从OSS下载文件
    
    Args:
        file_key: 文件在OSS中的键名
        config: OSS配置字典
        
    Returns:
        Dict: 包含文件信息和base64数据的字典
    """
    client = get_oss_client(config)
    return client.download_file(file_key)


def upload_file_to_oss(file_key: str, file_data: bytes, content_type: Optional[str] = None,
                       config: Optional[Dict[str, str]] = None) -> Dict[str, Any]:
    """
    便捷函数：上传文件到OSS
    
    Args:
        file_key: 文件在OSS中的键名
        file_data: 文件二进制数据
        content_type: 文件MIME类型
        config: OSS配置字典
        
    Returns:
        Dict: 包含上传结果的字典
    """
    client = get_oss_client(config)
    return client.upload_file(file_key, file_data, content_type)


def delete_file_from_oss(file_key: str, config: Optional[Dict[str, str]] = None) -> Dict[str, Any]:
    """
    便捷函数：从OSS删除文件
    
    Args:
        file_key: 文件在OSS中的键名
        config: OSS配置字典
        
    Returns:
        Dict: 包含删除结果的字典
    """
    client = get_oss_client(config)
    return client.delete_file(file_key)


def list_files_in_oss(prefix: str = "", max_keys: int = 100,
                      config: Optional[Dict[str, str]] = None) -> Dict[str, Any]:
    """
    便捷函数：列出OSS中的文件
    
    Args:
        prefix: 文件前缀过滤
        max_keys: 最大返回文件数量
        config: OSS配置字典
        
    Returns:
        Dict: 包含文件列表的字典
    """
    client = get_oss_client(config)
    return client.list_files(prefix, max_keys)


def check_file_exists_in_oss(file_key: str, config: Optional[Dict[str, str]] = None) -> bool:
    """
    便捷函数：检查文件是否存在
    
    Args:
        file_key: 文件在OSS中的键名
        config: OSS配置字典
        
    Returns:
        bool: 文件是否存在
    """
    client = get_oss_client(config)
    return client.file_exists(file_key)
