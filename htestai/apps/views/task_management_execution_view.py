import json
from rest_framework.decorators import api_view
from django.http import JsonResponse

from apps.tasks import execute_single_task, manually_execute_single_task
from utils.logger_utils import get_logger, log_api_request

# 获取日志记录器
logger = get_logger('batch_task_execution_view')

# 必填字段列表
REQUIRED_FIELDS = [
    'analysisType',
    'id',
    'isDel',
    'processMode',
    'processStatus',
    'productName',
    'requester',
    'sourceKey',
    'sourceName',
    'taskType',
    'textModel',
    'title',
    'vlModel',
    'isCache'
]

# 非必填字段列表（用于文档说明）
OPTIONAL_FIELDS = [
    'reqNo',
    'reqName'
]


def _parse_request_data(request):
    """
    解析请求数据

    Args:
        request: Django请求对象

    Returns:
        dict: 解析后的请求数据字典，如果解析失败返回 None
    """
    try:
        request_data = json.loads(request.body)
        
        if not isinstance(request_data, dict):
            logger.warning("请求体不是字典格式")
            return None

        logger.info(f"成功解析请求数据: {request_data}")
        return request_data
        
    except json.JSONDecodeError as e:
        logger.warning(f"请求体不是有效的JSON: {e}")
        return None
    except Exception as e:
        logger.error(f"解析请求数据时发生错误: {e}", exc_info=True)
        return None


def _validate_required_fields(data):
    """
    验证必填字段

    Args:
        data: 要验证的数据字典

    Returns:
        tuple: (is_valid: bool, missing_fields: list)
    """
    if not isinstance(data, dict):
        logger.warning("数据不是字典类型")
        return False, []

    missing_fields = []
    for field in REQUIRED_FIELDS:
        if field not in data or data[field] is None:
            missing_fields.append(field)
            logger.warning(f"缺少必填字段: {field}")

    if missing_fields:
        logger.warning(f"验证失败，缺少必填字段: {missing_fields}")
        return False, missing_fields

    logger.info("所有必填字段验证通过")
    return True, []


@api_view(['POST'])
@log_api_request
def task_single_execution(request):
    """
    任务执行
    :param request:
    :return:  
    """
    # 解析请求数据
    request_data = _parse_request_data(request)
    if request_data is None:
        return JsonResponse({
            "success": False,
            "error": "请求数据格式错误，请提供有效的JSON数据"
        }, status=400)

    # 验证必填字段
    is_valid, missing_fields = _validate_required_fields(request_data)
    if not is_valid:
        return JsonResponse({
            "success": False,
            "error": f"缺少必填字段: {', '.join(missing_fields)}",
            "missing_fields": missing_fields
        }, status=400)

    # 异步执行任务
    logger.info(f"任务数据验证通过，提交异步任务: {request_data.get('title')}")
    result = execute_single_task.delay(request_data)

    return JsonResponse({
        "success": True,
        "message": "任务已提交异步执行",
        "task_id": result.id,
        "data": {
            "id": request_data.get('id'),
            "title": request_data.get('title')
        }
    })



@api_view(['POST'])
@log_api_request
def task_single_manually_execution(request):
    """
    手动任务执行（高优先级）
    :param request:
    :return:
    """
    # 解析请求数据
    request_data = _parse_request_data(request)
    if request_data is None:
        return JsonResponse({
            "success": False,
            "error": "请求数据格式错误，请提供有效的JSON数据"
        }, status=400)

    # 验证必填字段
    is_valid, missing_fields = _validate_required_fields(request_data)
    if not is_valid:
        return JsonResponse({
            "success": False,
            "error": f"缺少必填字段: {', '.join(missing_fields)}",
            "missing_fields": missing_fields
        }, status=400)

    # 提交高优先级异步任务
    logger.info(f"任务数据验证通过，提交高优先级异步任务: {request_data.get('title')}")
    result = manually_execute_single_task.delay(request_data)

    return JsonResponse({
        "success": True,
        "message": "任务已提交高优先级异步执行",
        "task_id": result.id,
        "priority": "high",
        "data": {
            "id": request_data.get('id'),
            "title": request_data.get('title')
        }
    })