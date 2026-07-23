"""
阿里云OSS文件服务
基于Vault临时凭证的OSS文件上传下载服务
"""

import hvac
import oss2
import logging
import time
import uuid
import os
from typing import Optional, Tuple
from datetime import datetime, timedelta
from config.settings import settings

logger = logging.getLogger(__name__)


class OSSFileService:
    """阿里云OSS文件服务类"""
    
    def __init__(self, vault_url: str = None, role_id: str = None, secret_id: str = None,
                 endpoint: str = None, mount_point: str = 'alicloud'):
        """
        初始化OSS文件服务

        Args:
            vault_url: Vault服务地址
            role_id: Vault角色ID
            secret_id: Vault密钥ID
            endpoint: OSS端点地址
            mount_point: Vault挂载点
        """
        # 尝试从配置文件获取设置

        self.vault_url = vault_url or settings.VAULT_URL
        self.role_id = role_id or settings.VAULT_ROLE_ID
        self.secret_id = secret_id or settings.VAULT_SECRET_ID
        self.endpoint = endpoint or settings.OSS_ENDPOINT
        logger.info("OSS文件服务使用统一配置初始化")

        self.mount_point = mount_point
        
        # 凭证缓存
        self._credentials_cache = None
        self._credentials_expire_time = None
        self._cache_duration = timedelta(minutes=50)  # 缓存50分钟，临时凭证通常1小时过期
    
    def _get_oss_credentials(self) -> dict:
        """
        从Vault获取OSS临时凭证
        
        Returns:
            dict: 包含access_key, secret_key, security_token的字典
        """
        try:
            # 检查缓存的凭证是否还有效
            if (self._credentials_cache and 
                self._credentials_expire_time and 
                datetime.now() < self._credentials_expire_time):
                logger.debug("使用缓存的OSS凭证")
                return self._credentials_cache
            
            logger.info("从Vault获取新的OSS临时凭证")
            
            # 创建Vault客户端
            client = hvac.Client(url=self.vault_url)
            
            # 登录Vault
            client.login(
                '/v1/auth/approle/login', 
                use_token=True, 
                json={
                    'role_id': self.role_id,
                    'secret_id': self.secret_id
                }
            )
            
            # 获取OSS临时凭证
            oss_credentials = client.secrets.aws.generate_credentials(
                name="testoss", 
                mount_point=self.mount_point
            )
            
            oss_credentials_data = oss_credentials['data']
            credentials = {
                'access_key': oss_credentials_data['access_key'],
                'secret_key': oss_credentials_data['secret_key'],
                'security_token': oss_credentials_data['security_token']
            }
            
            # 缓存凭证
            self._credentials_cache = credentials
            self._credentials_expire_time = datetime.now() + self._cache_duration
            
            logger.info("成功获取OSS临时凭证")
            return credentials
            
        except Exception as e:
            logger.error(f"获取OSS临时凭证失败: {e}")
            raise Exception(f"获取OSS临时凭证失败: {str(e)}")
    
    def _get_bucket(self, bucket_name: str):
        """
        获取OSS Bucket对象
        
        Args:
            bucket_name: 存储桶名称
            
        Returns:
            oss2.Bucket: Bucket对象
        """
        credentials = self._get_oss_credentials()
        
        sts_auth = oss2.StsAuth(
            credentials['access_key'],
            credentials['secret_key'],
            credentials['security_token']
        )
        
        return oss2.Bucket(sts_auth, self.endpoint, bucket_name)
    
    def upload_file_data(self, bucket_name: str, file_path: str, file_data: bytes, 
                        content_type: str = None) -> bool:
        """
        将文件数据上传到阿里云OSS
        
        Args:
            bucket_name: OSS存储桶的名称
            file_path: 文件在OSS中的路径
            file_data: 要上传的文件数据，以字节形式上传
            content_type: 文件MIME类型
            
        Returns:
            bool: 上传是否成功
            
        Raises:
            Exception: 上传失败时抛出异常
        """
        try:
            logger.info(f"开始上传文件到OSS: {bucket_name}/{file_path}")
            
            # 获取Bucket对象
            bucket = self._get_bucket(bucket_name)
            
            # 设置上传参数
            headers = {}
            if content_type:
                headers['Content-Type'] = content_type
            
            # 上传文件
            result = bucket.put_object(file_path, file_data, headers=headers)
            
            if result.status != 200:
                raise Exception(f"上传失败，状态码: {result.status}")
            
            logger.info(f"文件上传成功: {bucket_name}/{file_path}")
            return True
            
        except Exception as e:
            logger.error(f"上传文件失败: {e}")
            raise Exception(f"上传文件失败: {str(e)}")
    
    def download_file_data(self, bucket_name: str, file_path: str) -> bytes:
        """
        使用阿里云的OSS服务下载文件数据
        
        Args:
            bucket_name: OSS存储桶的名称
            file_path: 要下载的文件在存储桶中的路径
            
        Returns:
            bytes: 下载的文件数据，以字节形式返回
            
        Raises:
            Exception: 下载失败时抛出异常
        """
        try:
            logger.info(f"开始从OSS下载文件: {bucket_name}/{file_path}")
            
            # 获取Bucket对象
            bucket = self._get_bucket(bucket_name)
            
            # 下载文件
            result = bucket.get_object(file_path)
            
            if result.status != 200:
                raise Exception(f"下载失败，状态码: {result.status}")
            
            file_data = result.read()
            logger.info(f"文件下载成功: {bucket_name}/{file_path}, 大小: {len(file_data)} 字节")
            return file_data
            
        except Exception as e:
            logger.error(f"下载文件失败: {e}")
            raise Exception(f"下载文件失败: {str(e)}")
    
    def upload_file(self, bucket_name: str, local_file_path: str, 
                   oss_file_path: str = None, content_type: str = None) -> str:
        """
        上传本地文件到OSS
        
        Args:
            bucket_name: OSS存储桶名称
            local_file_path: 本地文件路径
            oss_file_path: OSS中的文件路径，如果为None则自动生成
            content_type: 文件MIME类型
            
        Returns:
            str: OSS中的文件路径
        """
        try:
            # 读取本地文件
            with open(local_file_path, 'rb') as f:
                file_data = f.read()
            
            # 如果没有指定OSS路径，则自动生成
            if not oss_file_path:
                file_name = os.path.basename(local_file_path)
                file_ext = os.path.splitext(file_name)[1]
                unique_filename = f"{uuid.uuid4().hex}{file_ext}"
                date_path = datetime.now().strftime("%Y/%m/%d")
                oss_file_path = f"uploads/{date_path}/{unique_filename}"
            
            # 上传文件
            self.upload_file_data(bucket_name, oss_file_path, file_data, content_type)
            
            return oss_file_path
            
        except Exception as e:
            logger.error(f"上传本地文件失败: {e}")
            raise Exception(f"上传本地文件失败: {str(e)}")
    
    def download_file(self, bucket_name: str, oss_file_path: str, 
                     local_file_path: str) -> bool:
        """
        从OSS下载文件到本地
        
        Args:
            bucket_name: OSS存储桶名称
            oss_file_path: OSS中的文件路径
            local_file_path: 本地保存路径
            
        Returns:
            bool: 下载是否成功
        """
        try:
            # 从OSS下载文件数据
            file_data = self.download_file_data(bucket_name, oss_file_path)
            
            # 确保本地目录存在
            os.makedirs(os.path.dirname(local_file_path), exist_ok=True)
            
            # 保存到本地文件
            with open(local_file_path, 'wb') as f:
                f.write(file_data)
            
            logger.info(f"文件下载到本地成功: {local_file_path}")
            return True
            
        except Exception as e:
            logger.error(f"下载文件到本地失败: {e}")
            raise Exception(f"下载文件到本地失败: {str(e)}")
    
    def file_exists(self, bucket_name: str, file_path: str) -> bool:
        """
        检查OSS中文件是否存在
        
        Args:
            bucket_name: OSS存储桶名称
            file_path: 文件路径
            
        Returns:
            bool: 文件是否存在
        """
        try:
            bucket = self._get_bucket(bucket_name)
            return bucket.object_exists(file_path)
        except Exception as e:
            logger.error(f"检查文件是否存在失败: {e}")
            return False
    
    def delete_file(self, bucket_name: str, file_path: str) -> bool:
        """
        删除OSS中的文件
        
        Args:
            bucket_name: OSS存储桶名称
            file_path: 文件路径
            
        Returns:
            bool: 删除是否成功
        """
        try:
            bucket = self._get_bucket(bucket_name)
            result = bucket.delete_object(file_path)
            
            if result.status == 204:  # 删除成功
                logger.info(f"文件删除成功: {bucket_name}/{file_path}")
                return True
            else:
                logger.warning(f"文件删除失败，状态码: {result.status}")
                return False
                
        except Exception as e:
            logger.error(f"删除文件失败: {e}")
            return False


# 全局实例
oss_file_service = OSSFileService()


# 便捷函数
def oss_upload_file_data(bucket_name: str, file_path: str, file_data: bytes, 
                        content_type: str = None) -> bool:
    """
    将文件数据上传到阿里云OSS（便捷函数）
    
    Args:
        bucket_name: OSS存储桶的名称
        file_path: 文件在OSS中的路径
        file_data: 要上传的文件数据，以字节形式上传
        content_type: 文件MIME类型
        
    Returns:
        bool: 上传是否成功
    """
    return oss_file_service.upload_file_data(bucket_name, file_path, file_data, content_type)


def oss_download_file_data(bucket_name: str, file_path: str) -> bytes:
    """
    使用阿里云的OSS服务下载文件数据（便捷函数）
    
    Args:
        bucket_name: OSS存储桶的名称
        file_path: 要下载的文件在存储桶中的路径
        
    Returns:
        bytes: 下载的文件数据，以字节形式返回
    """
    return oss_file_service.download_file_data(bucket_name, file_path)
