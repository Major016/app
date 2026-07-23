#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Wiki图片处理模块
用于从wiki URL获取图片并转换为base64格式
"""

import base64
import requests
from typing import List, Dict, Optional
from urllib.parse import urlparse

from utils.logger_utils import get_logger
from utils.langgraph_utils import validate_image_data, _compress_image_if_needed
from django.conf import settings

logger = get_logger('wiki_image_processor')
wiki_config = getattr(settings, "WIKI_CONFIG", None)


def fetch_image_from_wiki_url(wiki_url: str) -> Optional[str]:
    """
    从wiki URL获取图片并转换为base64格式
    通过proxy_to_confluence接口获取图片数据
    
    Args:
        wiki_url: wiki图片URL
        
    Returns:
        str: base64编码的图片数据，失败时返回None
    """
    try:
        # 修复URL格式，确保包含协议前缀
        if not wiki_url.startswith(('http://', 'https://')):
            # 如果URL以localhost开头，添加http://前缀
            if wiki_url.startswith('localhost:'):
                wiki_url = 'http://' + wiki_url
            else:
                # 其他情况添加https://前缀
                wiki_url = 'https://' + wiki_url
        
        logger.info(f"处理图片URL: {wiki_url}")
        
        # 通过requests获取图片数据
        response = requests.get(wiki_url, timeout=30)
        response.raise_for_status()
        
        # 检查响应内容类型
        content_type = response.headers.get('content-type', '').lower()
        if not any(img_type in content_type for img_type in ['image/', 'application/octet-stream']):
            logger.warning(f"从 {wiki_url} 获取的内容不是图片格式: {content_type}")
            return None
        
        # 转换为base64
        image_base64 = base64.b64encode(response.content).decode('utf-8')
        
        # 验证图片数据
        if not validate_image_data(image_base64):
            logger.warning(f"从 {wiki_url} 获取的图片数据格式无效")
            return None
        
        # 压缩图片（如果需要）
        compressed_image = _compress_image_if_needed(image_base64)
        
        logger.info(f"成功获取并处理图片: {wiki_url}")
        return compressed_image
        
    except requests.exceptions.RequestException as e:
        logger.error(f"请求图片失败 {wiki_url}: {e}")
        return None
    except Exception as e:
        logger.error(f"处理图片时出错 {wiki_url}: {e}")
        return None


def process_wiki_images(image_urls: List[str]) -> List[Dict[str, str]]:
    """
    批量处理wiki图片URL，获取图片并转换为base64
    
    Args:
        image_urls: wiki图片URL列表
        
    Returns:
        List[Dict[str, str]]: 包含wiki_url和base64数据的字典列表
        格式: [{"wiki_url": "url", "base64": "base64_data"}, ...]
    """
    results = []
    
    # 首先从wiki URLs中提取图片URL

    if not image_urls:
        logger.warning("未找到任何图片URL")
        return results
    
    logger.info(f"找到 {len(image_urls)} 个图片URL，开始处理")
    
    for image_url in image_urls:
        logger.info(f"开始处理图片: {image_url}")
        
        # 获取图片base64数据
        image_base64 = fetch_image_from_wiki_url(image_url)
        
        if image_base64:
            results.append({
                "wiki_url": image_url,
                "base64": image_base64
            })
            logger.info(f"成功处理图片: {image_url}")
        else:
            logger.warning(f"处理图片失败: {image_url}")
    
    logger.info(f"图片处理完成，成功处理 {len(results)}/{len(image_urls)} 个图片")
    return results


def _is_image_url(url: str) -> bool:
    """
    判断URL是否指向图片资源
    
    Args:
        url: 要检查的URL
        
    Returns:
        bool: 是否为图片URL
    """
    # 检查URL路径是否包含图片相关的关键词
    image_keywords = ['download', 'attachment', 'image', 'img', 'picture', 'photo']
    url_lower = url.lower()
    
    for keyword in image_keywords:
        if keyword in url_lower:
            return True
    
    # 检查文件扩展名
    image_extensions = ['.jpg', '.jpeg', '.png', '.gif', '.bmp', '.webp', '.svg']
    for ext in image_extensions:
        if url_lower.endswith(ext):
            return True
    
    return False


def _build_image_url_from_wiki_url(wiki_url: str) -> Optional[str]:
    """
    从wiki URL构建图片URL
    
    Args:
        wiki_url: wiki URL
        
    Returns:
        str: 构建的图片URL，如果无法构建则返回None
    """
    try:
        parsed_url = urlparse(wiki_url)
        
        # 如果URL包含pageId参数，尝试构建附件下载URL
        if 'pageId=' in parsed_url.query:
            # 提取pageId
            from urllib.parse import parse_qs
            query_params = parse_qs(parsed_url.query)
            page_id = query_params.get('pageId', [None])[0]
            
            if page_id:
                # 构建附件下载URL
                base_url = f"{parsed_url.scheme}://{parsed_url.netloc}"
                image_url = f"{base_url}/wiki/download/attachments/{page_id}/"
                return image_url
        
        # 如果URL路径包含attachment或download关键词，直接返回
        if any(keyword in parsed_url.path.lower() for keyword in ['attachment', 'download']):
            return wiki_url
        
        # 如果URL包含文件名，尝试构建下载URL
        if parsed_url.path and '.' in parsed_url.path:
            # 提取文件名
            filename = parsed_url.path.split('/')[-1]
            if any(filename.lower().endswith(ext) for ext in ['.jpg', '.jpeg', '.png', '.gif', '.bmp', '.webp', '.svg']):
                return wiki_url
        
        return None
        
    except Exception as e:
        logger.error(f"构建图片URL失败 {wiki_url}: {e}")
        return None
