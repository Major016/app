from django.http import JsonResponse
from rest_framework.decorators import api_view

from utils.logger_utils import log_api_request, get_logger
from utils.oss_utils import (
    download_file_from_oss, 
    upload_file_to_oss, 
    delete_file_from_oss, 
    list_files_in_oss,
    check_file_exists_in_oss
)

# 获取日志记录器
logger = get_logger('oss_download')


@api_view(['GET'])
@log_api_request
def download_file(request):
    """
    GET /api/fetch-image?file=/xxx/xxx.png
    从 OSS 获取文件并返回 base64
    """
    file_key = request.GET.get("file")
    if not file_key:
        return JsonResponse({"error": "missing file parameter"}, status=400)

    # 使用OSS工具类下载文件
    result = download_file_from_oss(file_key)
    
    if result["success"]:
        return JsonResponse({
            "file": result["file"],
            "base64": result["base64"]
        })
    else:
        return JsonResponse({
            "error": result["error"]
        }, status=500)


@api_view(['POST'])
@log_api_request
def upload_file(request):
    """
    POST /api/upload-file
    上传文件到OSS
    请求参数: file_key, file_data (base64), content_type
    """
    file_key = request.data.get("file_key")
    file_data_base64 = request.data.get("file_data")
    content_type = request.data.get("content_type")
    
    if not file_key or not file_data_base64:
        return JsonResponse({"error": "missing file_key or file_data parameter"}, status=400)
    
    try:
        # 解码base64数据
        import base64
        file_data = base64.b64decode(file_data_base64)
    except Exception as e:
        return JsonResponse({"error": f"base64解码失败: {str(e)}"}, status=400)
    
    # 使用OSS工具类上传文件
    result = upload_file_to_oss(file_key, file_data, content_type)
    
    if result["success"]:
        return JsonResponse({
            "file": result["file"],
            "url": result["url"],
            "etag": result["etag"]
        })
    else:
        return JsonResponse({
            "error": result["error"]
        }, status=500)


@api_view(['DELETE'])
@log_api_request
def delete_file(request):
    """
    DELETE /api/delete-file?file=/xxx/xxx.png
    从OSS删除文件
    """
    file_key = request.GET.get("file")
    if not file_key:
        return JsonResponse({"error": "missing file parameter"}, status=400)

    # 使用OSS工具类删除文件
    result = delete_file_from_oss(file_key)
    
    if result["success"]:
        return JsonResponse({
            "message": f"文件 {result['file']} 删除成功"
        })
    else:
        return JsonResponse({
            "error": result["error"]
        }, status=500)


@api_view(['GET'])
@log_api_request
def list_files(request):
    """
    GET /api/list-files?prefix=xxx&max_keys=100
    列出OSS中的文件
    """
    prefix = request.GET.get("prefix", "")
    max_keys = int(request.GET.get("max_keys", 100))

    # 使用OSS工具类列出文件
    result = list_files_in_oss(prefix, max_keys)
    
    if result["success"]:
        return JsonResponse({
            "files": result["files"],
            "count": result["count"],
            "prefix": prefix
        })
    else:
        return JsonResponse({
            "error": result["error"]
        }, status=500)


@api_view(['GET'])
@log_api_request
def check_file_exists(request):
    """
    GET /api/check-file?file=/xxx/xxx.png
    检查文件是否存在
    """
    file_key = request.GET.get("file")
    if not file_key:
        return JsonResponse({"error": "missing file parameter"}, status=400)

    # 使用OSS工具类检查文件是否存在
    exists = check_file_exists_in_oss(file_key)
    
    return JsonResponse({
        "file": f"/{file_key.lstrip('/')}",
        "exists": exists
    })
