"""
OSS文件管理路由
"""

from fastapi import APIRouter, HTTPException, Depends
from fastapi.responses import StreamingResponse
from typing import Optional
import logging
import io

from utils.auth import get_current_user
from services.oss_file_service import oss_file_service

logger = logging.getLogger(__name__)

router = APIRouter(prefix="/api/oss", tags=["OSS文件"])


@router.get("/download/{bucket_name}/{file_path:path}")
async def download_file(
    bucket_name: str,
    file_path: str,
    current_user: dict = Depends(get_current_user)
):
    """
    下载OSS文件
    
    Args:
        bucket_name: OSS存储桶名称
        file_path: 文件路径
        current_user: 当前用户信息
        
    Returns:
        StreamingResponse: 文件流响应
    """
    try:
        logger.info(f"用户 {current_user['sub']} 请求下载文件: {bucket_name}/{file_path}")
        
        # 检查文件是否存在
        if not oss_file_service.file_exists(bucket_name, file_path):
            raise HTTPException(status_code=404, detail="文件不存在")
        
        # 下载文件数据
        file_data = oss_file_service.download_file_data(bucket_name, file_path)
        
        # 获取文件名
        filename = file_path.split('/')[-1]
        
        # 根据文件扩展名设置Content-Type
        content_type = get_content_type(filename)
        
        # 创建文件流
        file_stream = io.BytesIO(file_data)
        
        logger.info(f"文件下载成功: {bucket_name}/{file_path}, 大小: {len(file_data)} 字节")
        
        return StreamingResponse(
            io.BytesIO(file_data),
            media_type=content_type,
            headers={
                "Content-Disposition": f"inline; filename={filename}",
                "Content-Length": str(len(file_data))
            }
        )
        
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"下载文件失败: {e}")
        raise HTTPException(status_code=500, detail=f"下载文件失败: {str(e)}")


@router.get("/stream/{bucket_name}/{file_path:path}")
async def stream_audio_file(
    bucket_name: str,
    file_path: str,
    current_user: dict = Depends(get_current_user)
):
    """
    流式播放音频文件
    
    Args:
        bucket_name: OSS存储桶名称
        file_path: 文件路径
        current_user: 当前用户信息
        
    Returns:
        StreamingResponse: 音频流响应
    """
    try:
        logger.info(f"用户 {current_user['sub']} 请求流式播放音频: {bucket_name}/{file_path}")
        
        # 检查文件是否存在
        if not oss_file_service.file_exists(bucket_name, file_path):
            raise HTTPException(status_code=404, detail="音频文件不存在")
        
        # 下载文件数据
        file_data = oss_file_service.download_file_data(bucket_name, file_path)
        
        # 获取文件名
        filename = file_path.split('/')[-1]
        
        # 检查是否为音频文件
        if not is_audio_file(filename):
            raise HTTPException(status_code=400, detail="不是有效的音频文件")
        
        # 设置音频Content-Type
        content_type = get_audio_content_type(filename)
        
        logger.info(f"音频流式播放成功: {bucket_name}/{file_path}, 大小: {len(file_data)} 字节")
        
        return StreamingResponse(
            io.BytesIO(file_data),
            media_type=content_type,
            headers={
                "Content-Disposition": f"inline; filename={filename}",
                "Content-Length": str(len(file_data)),
                "Accept-Ranges": "bytes",
                "Cache-Control": "no-cache"
            }
        )
        
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"流式播放音频失败: {e}")
        raise HTTPException(status_code=500, detail=f"流式播放音频失败: {str(e)}")


@router.head("/exists/{bucket_name}/{file_path:path}")
async def check_file_exists(
    bucket_name: str,
    file_path: str,
    current_user: dict = Depends(get_current_user)
):
    """
    检查文件是否存在
    
    Args:
        bucket_name: OSS存储桶名称
        file_path: 文件路径
        current_user: 当前用户信息
        
    Returns:
        HTTP状态码: 200存在，404不存在
    """
    try:
        exists = oss_file_service.file_exists(bucket_name, file_path)
        if exists:
            return {"status": "exists"}
        else:
            raise HTTPException(status_code=404, detail="文件不存在")
            
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"检查文件存在性失败: {e}")
        raise HTTPException(status_code=500, detail=f"检查文件失败: {str(e)}")


def get_content_type(filename: str) -> str:
    """根据文件名获取Content-Type"""
    extension = filename.lower().split('.')[-1] if '.' in filename else ''
    
    content_types = {
        # 音频文件
        'wav': 'audio/wav',
        'mp3': 'audio/mpeg',
        'mp4': 'audio/mp4',
        'aac': 'audio/aac',
        'ogg': 'audio/ogg',
        'flac': 'audio/flac',
        
        # 其他文件
        'pdf': 'application/pdf',
        'txt': 'text/plain',
        'json': 'application/json',
        'xml': 'application/xml',
        'zip': 'application/zip',
        'jpg': 'image/jpeg',
        'jpeg': 'image/jpeg',
        'png': 'image/png',
        'gif': 'image/gif'
    }
    
    return content_types.get(extension, 'application/octet-stream')


def get_audio_content_type(filename: str) -> str:
    """根据文件名获取音频Content-Type"""
    extension = filename.lower().split('.')[-1] if '.' in filename else ''
    
    audio_types = {
        'wav': 'audio/wav',
        'mp3': 'audio/mpeg',
        'mp4': 'audio/mp4',
        'aac': 'audio/aac',
        'ogg': 'audio/ogg',
        'flac': 'audio/flac',
        'm4a': 'audio/mp4',
        'wma': 'audio/x-ms-wma'
    }
    
    return audio_types.get(extension, 'audio/wav')  # 默认为wav


def is_audio_file(filename: str) -> bool:
    """检查是否为音频文件"""
    extension = filename.lower().split('.')[-1] if '.' in filename else ''
    
    audio_extensions = {
        'wav', 'mp3', 'mp4', 'aac', 'ogg', 'flac', 'm4a', 'wma'
    }
    
    return extension in audio_extensions
