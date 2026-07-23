# 将构建的graph可视化保存为 PNG 文件
import base64
import logging
import mimetypes
import os
from io import BytesIO
from typing import Dict, Any

logging.basicConfig(level=logging.INFO, format='%(asctime)s - %(name)s - %(levelname)s - %(message)s')
logger = logging.getLogger(__name__)

# 支持的图片格式
SUPPORTED_IMAGE_FORMATS = {'.jpg', '.jpeg', '.png', '.gif', '.bmp', '.webp', '.svg'}

# 支持的文本格式
SUPPORTED_TEXT_FORMATS = {'.txt', '.md', '.json', '.xml', '.csv', '.log'}


def is_image_file(file_name: str) -> bool:
    """判断文件是否为图片格式"""
    if not file_name:
        return False
    _, ext = os.path.splitext(file_name.lower())
    return ext in SUPPORTED_IMAGE_FORMATS


def is_text_file(file_name: str) -> bool:
    """判断文件是否为文本格式"""
    if not file_name:
        return False
    _, ext = os.path.splitext(file_name.lower())
    return ext in SUPPORTED_TEXT_FORMATS


def get_file_mime_type(file_name: str) -> str:
    """获取文件的MIME类型"""
    mime_type, _ = mimetypes.guess_type(file_name)
    return mime_type or 'application/octet-stream'


def validate_image_data(image_data: str) -> bool:
    """
    验证图片数据是否有效

    Args:
        image_data: base64编码的图片数据

    Returns:
        bool: 是否为有效的图片数据
    """
    try:
        # 尝试解码base64
        decoded = base64.b64decode(image_data)

        # 检查文件头是否为图片格式
        image_signatures = {
            b'\xff\xd8\xff': 'JPEG',
            b'\x89PNG\r\n\x1a\n': 'PNG',
            b'GIF87a': 'GIF',
            b'GIF89a': 'GIF',
            b'BM': 'BMP',
            b'RIFF': 'WEBP'
        }

        for signature, format_name in image_signatures.items():
            if decoded.startswith(signature):
                return True

        logger.warning("图片数据格式不被识别")
        return False

    except Exception as e:
        logger.error(f"图片数据验证失败: {e}")
        return False


def _compress_image_if_needed(image_data: str, max_size_mb: float = 5.0) -> str:
    """
    如果图片过大，尝试压缩图片

    Args:
        image_data: base64编码的图片数据
        max_size_mb: 最大文件大小（MB）

    Returns:
        str: 压缩后的base64图片数据
    """
    try:
        # 计算当前大小
        current_size_mb = len(image_data) * 3 / 4 / 1024 / 1024  # base64解码后的大小

        if current_size_mb <= max_size_mb:
            return image_data

        logger.info(f"图片大小 {current_size_mb:.2f}MB 超过限制 {max_size_mb}MB，尝试压缩")

        # 尝试使用PIL压缩（如果可用）
        try:
            from PIL import Image

            # 解码base64
            image_bytes = base64.b64decode(image_data)
            image = Image.open(BytesIO(image_bytes))

            # 计算压缩比例
            compression_ratio = max_size_mb / current_size_mb
            new_quality = max(10, int(85 * compression_ratio))

            # 如果图片很大，先调整尺寸
            if image.width > 2048 or image.height > 2048:
                ratio = min(2048 / image.width, 2048 / image.height)
                new_size = (int(image.width * ratio), int(image.height * ratio))
                image = image.resize(new_size, Image.Resampling.LANCZOS)
                logger.info(f"调整图片尺寸到: {new_size}")

            # 压缩并重新编码
            output = BytesIO()
            if image.format in ['JPEG', 'JPG']:
                image.save(output, format='JPEG', quality=new_quality, optimize=True)
            else:
                # 转换为JPEG格式以减小文件大小
                if image.mode in ('RGBA', 'LA', 'P'):
                    image = image.convert('RGB')
                image.save(output, format='JPEG', quality=new_quality, optimize=True)

            compressed_data = base64.b64encode(output.getvalue()).decode('utf-8')
            new_size_mb = len(compressed_data) * 3 / 4 / 1024 / 1024

            logger.info(f"图片压缩完成: {current_size_mb:.2f}MB -> {new_size_mb:.2f}MB")
            return compressed_data

        except ImportError:
            logger.warning("PIL库未安装，无法压缩图片，将使用原始图片")
            return image_data
        except Exception as e:
            logger.error(f"图片压缩失败: {e}，使用原始图片")
            return image_data

    except Exception as e:
        logger.error(f"图片压缩处理失败: {e}")
        return image_data


def process_image_attachment(attachment: Dict[str, Any], idx: int) -> Dict[str, Any]:
    """
    处理图片附件，返回适合多模态模型的消息格式

    Args:
        attachment: 附件信息字典
        idx: 附件索引

    Returns:
        Dict: 包含图片信息的字典
    """
    file_name = attachment.get("file_name") or attachment.get("file_key") or f"图片{idx}"
    file_type = attachment.get("file_type", "")

    # 获取图片数据
    image_data = None
    image_url = None
    processing_info = []

    # 优先使用base64数据
    if attachment.get("base64"):
        raw_data = attachment["base64"]

        # 验证图片数据
        if validate_image_data(raw_data):
            # 压缩图片（如果需要）
            image_data = _compress_image_if_needed(raw_data)
            processing_info.append("已压缩")
        else:
            logger.warning(f"图片 {file_name} 数据格式无效")
            return None

    # 其次使用文件路径
    elif attachment.get("file_path") and os.path.exists(attachment["file_path"]):
        try:
            with open(attachment["file_path"], "rb") as f:
                raw_data = base64.b64encode(f.read()).decode('utf-8')

            # 验证并压缩
            if validate_image_data(raw_data):
                image_data = _compress_image_if_needed(raw_data)
                processing_info.append("从文件读取并压缩")
            else:
                logger.warning(f"图片文件 {attachment['file_path']} 格式无效")
                return None

        except Exception as e:
            logger.error(f"读取图片文件失败 {attachment['file_path']}: {e}")
            return None

    # 最后使用URL（如果模型支持）
    elif attachment.get("url"):
        image_url = attachment["url"]
        processing_info.append("使用URL")

    if not image_data and not image_url:
        logger.warning(f"图片 {file_name} 没有有效的数据源")
        return None

    return {
        "type": "image",
        "file_name": file_name,
        "file_type": file_type,
        "mime_type": get_file_mime_type(file_name),
        "data": image_data,
        "url": image_url,
        "description": attachment.get("description", ""),
        "processing_info": processing_info
    }


def process_text_attachment(attachment: Dict[str, Any], idx: int) -> Dict[str, Any]:
    """
    处理文本附件

    Args:
        attachment: 附件信息字典
        idx: 附件索引

    Returns:
        Dict: 包含文本信息的字典
    """
    file_name = attachment.get("file_name") or attachment.get("file_key") or f"文本{idx}"
    file_type = attachment.get("file_type", "")

    # 获取文本内容
    text_content = ""
    if attachment.get("base64"):
        try:
            # 尝试解码base64内容
            text_content = base64.b64decode(attachment["base64"]).decode('utf-8')
        except Exception as e:
            logger.warning(f"解码base64文本失败: {e}")
            text_content = attachment["base64"]
    elif attachment.get("content"):
        text_content = attachment["content"]
    elif attachment.get("file_path") and os.path.exists(attachment["file_path"]):
        try:
            with open(attachment["file_path"], "r", encoding='utf-8') as f:
                text_content = f.read()
        except Exception as e:
            logger.error(f"读取文本文件失败 {attachment['file_path']}: {e}")

    return {
        "type": "text",
        "file_name": file_name,
        "file_type": file_type,
        "content": text_content,
        "description": attachment.get("description", "")
    }
