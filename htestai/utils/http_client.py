"""
HTTP请求客户端工具类
提供统一的HTTP请求封装，支持GET、POST等方法，包含错误处理和日志记录
"""

import json
import requests
from typing import Optional, Dict, Any, Union
from django.conf import settings
from utils.logger_utils import get_logger

# 设置日志记录器
logger = get_logger('http_client')


class HTTPClient:
    """
    HTTP请求客户端封装类
    
    提供统一的HTTP请求方法，包含错误处理、超时控制、日志记录等功能。
    """
    
    def __init__(
        self,
        base_url: Optional[str] = None,
        timeout: int = 30,
        default_headers: Optional[Dict[str, str]] = None
    ):
        """
        初始化HTTP客户端
        
        Args:
            base_url: 基础URL，如果提供，后续请求会自动拼接
            timeout: 默认超时时间（秒），默认30秒
            default_headers: 默认请求头
        """
        self.base_url = base_url.rstrip('/') if base_url else None
        self.timeout = timeout
        self.default_headers = default_headers or {
            'Content-Type': 'application/json'
        }
        self.session = requests.Session()
        if self.default_headers:
            self.session.headers.update(self.default_headers)
    
    def _build_url(self, endpoint: str) -> str:
        """
        构建完整的请求URL
        
        Args:
            endpoint: 接口端点路径
            
        Returns:
            str: 完整的URL
        """
        if self.base_url:
            endpoint = endpoint.lstrip('/')
            return f"{self.base_url}/{endpoint}"
        return endpoint
    
    def get(
        self,
        endpoint: str,
        params: Optional[Dict[str, Any]] = None,
        headers: Optional[Dict[str, str]] = None,
        timeout: Optional[int] = None
    ) -> Dict[str, Any]:
        """
        发送GET请求
        
        Args:
            endpoint: 接口端点路径
            params: URL参数
            headers: 请求头（会与默认请求头合并）
            timeout: 超时时间（秒），如果为None则使用默认值
            
        Returns:
            Dict[str, Any]: 响应数据（JSON格式）
            
        Raises:
            ValueError: 当配置不完整时抛出
            requests.exceptions.RequestException: 当请求失败时抛出
        """
        url = self._build_url(endpoint)
        timeout = timeout or self.timeout
        
        # 合并请求头
        request_headers = {**self.default_headers}
        if headers:
            request_headers.update(headers)
        
        try:
            logger.debug(f"发送GET请求: {url}, params={params}")
            response = self.session.get(
                url,
                params=params,
                headers=request_headers,
                timeout=timeout
            )
            response.raise_for_status()
            
            # 尝试解析JSON响应
            try:
                return response.json()
            except json.JSONDecodeError:
                # 如果不是JSON，返回文本内容
                return {"content": response.text}
                
        except requests.exceptions.Timeout as e:
            error_msg = f"GET请求超时: {url}, timeout={timeout}秒"
            logger.error(error_msg)
            raise requests.exceptions.RequestException(error_msg) from e
        except requests.exceptions.HTTPError as e:
            error_msg = f"GET请求失败: {url}, status={e.response.status_code}, response={e.response.text[:200]}"
            logger.error(error_msg)
            raise requests.exceptions.RequestException(error_msg) from e
        except requests.exceptions.RequestException as e:
            error_msg = f"GET请求异常: {url}, error={str(e)}"
            logger.error(error_msg)
            raise
    
    def post(
        self,
        endpoint: str,
        data: Optional[Union[Dict[str, Any], str]] = None,
        json_data: Optional[Dict[str, Any]] = None,
        headers: Optional[Dict[str, str]] = None,
        timeout: Optional[int] = None
    ) -> Dict[str, Any]:
        """
        发送POST请求
        
        Args:
            endpoint: 接口端点路径
            data: 表单数据或字符串数据
            json_data: JSON数据（会作为JSON发送）
            headers: 请求头（会与默认请求头合并）
            timeout: 超时时间（秒），如果为None则使用默认值
            
        Returns:
            Dict[str, Any]: 响应数据（JSON格式）
            
        Raises:
            ValueError: 当配置不完整时抛出
            requests.exceptions.RequestException: 当请求失败时抛出
        """
        url = self._build_url(endpoint)
        timeout = timeout or self.timeout
        
        # 合并请求头
        request_headers = {**self.default_headers}
        if headers:
            request_headers.update(headers)
        
        try:
            logger.debug(f"发送POST请求: {url}, json_data={json_data}, data={data}")
            
            # 如果提供了json_data，使用json参数；否则使用data参数
            if json_data is not None:
                response = self.session.post(
                    url,
                    json=json_data,
                    headers=request_headers,
                    timeout=timeout
                )
            else:
                response = self.session.post(
                    url,
                    data=data,
                    headers=request_headers,
                    timeout=timeout
                )
            
            response.raise_for_status()
            
            # 尝试解析JSON响应
            try:
                return response.json()
            except json.JSONDecodeError:
                # 如果不是JSON，返回文本内容
                return {"content": response.text}
                
        except requests.exceptions.Timeout as e:
            error_msg = f"POST请求超时: {url}, timeout={timeout}秒"
            logger.error(error_msg)
            raise requests.exceptions.RequestException(error_msg) from e
        except requests.exceptions.HTTPError as e:
            error_msg = f"POST请求失败: {url}, status={e.response.status_code}, response={e.response.text[:200]}"
            logger.error(error_msg)
            raise requests.exceptions.RequestException(error_msg) from e
        except requests.exceptions.RequestException as e:
            error_msg = f"POST请求异常: {url}, error={str(e)}"
            logger.error(error_msg)
            raise
    
    def put(
        self,
        endpoint: str,
        data: Optional[Union[Dict[str, Any], str]] = None,
        json_data: Optional[Dict[str, Any]] = None,
        headers: Optional[Dict[str, str]] = None,
        timeout: Optional[int] = None
    ) -> Dict[str, Any]:
        """
        发送PUT请求
        
        Args:
            endpoint: 接口端点路径
            data: 表单数据或字符串数据
            json_data: JSON数据（会作为JSON发送）
            headers: 请求头（会与默认请求头合并）
            timeout: 超时时间（秒），如果为None则使用默认值
            
        Returns:
            Dict[str, Any]: 响应数据（JSON格式）
        """
        url = self._build_url(endpoint)
        timeout = timeout or self.timeout
        
        # 合并请求头
        request_headers = {**self.default_headers}
        if headers:
            request_headers.update(headers)
        
        try:
            logger.debug(f"发送PUT请求: {url}, json_data={json_data}")
            
            if json_data is not None:
                response = self.session.put(
                    url,
                    json=json_data,
                    headers=request_headers,
                    timeout=timeout
                )
            else:
                response = self.session.put(
                    url,
                    data=data,
                    headers=request_headers,
                    timeout=timeout
                )
            
            response.raise_for_status()
            
            try:
                return response.json()
            except json.JSONDecodeError:
                return {"content": response.text}
                
        except requests.exceptions.RequestException as e:
            error_msg = f"PUT请求异常: {url}, error={str(e)}"
            logger.error(error_msg)
            raise
    
    def delete(
        self,
        endpoint: str,
        headers: Optional[Dict[str, str]] = None,
        timeout: Optional[int] = None
    ) -> Dict[str, Any]:
        """
        发送DELETE请求
        
        Args:
            endpoint: 接口端点路径
            headers: 请求头（会与默认请求头合并）
            timeout: 超时时间（秒），如果为None则使用默认值
            
        Returns:
            Dict[str, Any]: 响应数据（JSON格式）
        """
        url = self._build_url(endpoint)
        timeout = timeout or self.timeout
        
        # 合并请求头
        request_headers = {**self.default_headers}
        if headers:
            request_headers.update(headers)
        
        try:
            logger.debug(f"发送DELETE请求: {url}")
            response = self.session.delete(
                url,
                headers=request_headers,
                timeout=timeout
            )
            response.raise_for_status()
            
            try:
                return response.json()
            except json.JSONDecodeError:
                return {"content": response.text}
                
        except requests.exceptions.RequestException as e:
            error_msg = f"DELETE请求异常: {url}, error={str(e)}"
            logger.error(error_msg)
            raise
    
    def close(self):
        """关闭会话"""
        self.session.close()


def create_http_client(
    base_url: Optional[str] = None,
    timeout: int = 30,
    default_headers: Optional[Dict[str, str]] = None
) -> HTTPClient:
    """
    创建HTTP客户端实例（便捷函数）
    
    Args:
        base_url: 基础URL
        timeout: 默认超时时间（秒）
        default_headers: 默认请求头
        
    Returns:
        HTTPClient: HTTP客户端实例
    """
    return HTTPClient(base_url=base_url, timeout=timeout, default_headers=default_headers)

