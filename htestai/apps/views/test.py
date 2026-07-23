
import json
from rest_framework.decorators import api_view
from django.http import JsonResponse

from apps.task_execution_core.interface.task_execution_interface import invoke_task_execution_flow
from apps.tasks import execute_single_task, manually_execute_single_task
from apps.views.task_management_execution_view import _parse_request_data, _validate_required_fields
from utils.logger_utils import get_logger, log_api_request

# 获取日志记录器
logger = get_logger('test_execution')


@api_view(['POST'])
@log_api_request
def test_execution(request):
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

    final_state = invoke_task_execution_flow(request_data)
    # from langchain_core.messages import SystemMessage, HumanMessage
    #
    # from utils.llm_utils import get_llm
    # messages = [
    #     SystemMessage(content="你是一个专业的智能客服机器人"),
    #     HumanMessage(content="讲一个100字的笑话")
    # ]
    # llm = get_llm('pub_qwen3-235b-a22b_bailian_0721')
    # res = llm.invoke(messages)

    # print(res.content)

    return JsonResponse({
        "success": True,
        "message": "任务已提交异步执行",
        "final_state": final_state,
        "data": {
            "id": request_data.get('id'),
            "title": request_data.get('title')
        }
    })