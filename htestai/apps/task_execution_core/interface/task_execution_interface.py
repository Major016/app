from typing import Any, Dict

from datetime import datetime

from apps.task_execution_core.graph.task_execution_graph import task_graph
from apps.task_execution_core.state.task_execution_state import TaskExecutionState
from utils.logger_utils import get_logger

# 设置日志记录器
logger = get_logger('task_execution_core')


def _build_wiki_url(source_key: str = None, source_name: str = None) -> str:
    """
    构建 Wiki URL
    
    Args:
        source_key: Wiki页面ID
        source_name: Wiki页面名称
        
    Returns:
        str: Wiki URL，如果无法构建则返回空字符串
    """
    # TODO: 根据实际的 Wiki URL 格式构建
    # 示例：如果 source_key 存在，使用它构建 URL
    if source_key:
        return f"wiki/{source_key}"
    elif source_name:
        # 可以根据 source_name 构建 URL
        return f"wiki/{source_name}"
    return ""


def _map_task_data_to_state(task_data: Dict[str, Any]) -> TaskExecutionState:
    """
    将任务数据字典映射到 TaskExecutionState
    
    Args:
        task_data: 任务数据字典
        
    Returns:
        TaskExecutionState: 初始化后的状态对象
        
    Raises:
        ValueError: 当缺少必需字段时
    """
    # 验证必需字段
    required_fields = ['id', 'title', 'taskType', 'analysisType', 'processMode', 'isCache',
                       'processStatus', 'productName', 'requester', 'textModel', 'vlModel']
    missing_fields = [field for field in required_fields if field not in task_data or task_data[field] is None]

    if missing_fields:
        raise ValueError(f"缺少必需字段: {', '.join(missing_fields)}")

    # 获取当前时间戳
    current_time = datetime.now().isoformat()

    # 初始化状态
    initial_state: TaskExecutionState = {
        # 任务基本信息
        "task_id": str(task_data['id']),
        "title": str(task_data['title']),
        "task_type": str(task_data['taskType']),
        "analysis_type": int(task_data['analysisType']),
        "process_mode": int(task_data['processMode']),
        "process_status": str(task_data['processStatus']),
        "is_cache":  int(task_data['isCache']),

        # 产品相关字段
        "product_name": str(task_data['productName']),
        "source_key": task_data.get('sourceKey'),
        "source_name": task_data.get('sourceName'),

        # 需求相关字段
        "requester": str(task_data['requester']),
        "req_no": task_data.get('reqNo'),
        "req_name": task_data.get('reqName'),

        # 模型相关字段
        "text_model": str(task_data['textModel']),
        "vl_model": str(task_data['vlModel']),

        # 时间相关字段
        "started_at": current_time,
        "completed_at": None,
        "duration": None,
        "created_at": current_time,
        "updated_at": current_time,

        # 审计字段
        "created_by": task_data.get('requester'),  # 使用 requester 作为创建人
        "updated_by": task_data.get('requester'),

        # 阶段1: 文档预处理
        "raw_markdown": None,
        "markdown_oss_path": None,
        "doc_preprocess_status": None,

        # 阶段2: 图片预处理
        "image_urls": [],
        "image_ocr_results": {},
        "markdown_with_images": None,
        "image_preprocess_status": None,

        # 阶段3: 文档切片
        "document_chunks": [],
        "chunk_oss_paths": [],
        "chunk_status": None,

        # 阶段4: 需求分析
        "analysis_results": [],
        "final_analysis_result": None,
        "analysis_oss_path": None,
        "analysis_status": None,
        "failed_chunks": [],

        # 错误信息
        "error_message": None,
        "error_stage": None,
    }

    return initial_state


def invoke_task_execution_flow(task_data: Dict[str, Any]) -> Dict[str, Any]:
    """
    同步调用任务执行流程，返回最终结果。

    Args:
        task_data: 任务数据字典，包含以下字段：
            - id: 任务ID (必需)
            - title: 任务标题 (必需)
            - taskType: 任务类型 (必需)
            - analysisType: 分析类型，1-全文|2-切片 (必需)
            - processMode: 处理模式，1-批量处理|2-即时聊天 (必需)
            - processStatus: 处理状态 (必需)
            - productName: 产品名称 (必需)
            - requester: 请求者 (必需)
            - sourceKey: 源键 (可选)
            - sourceName: 源名称 (可选)
            - textModel: 文本模型 (必需)
            - vlModel: VL模型 (必需)
            - isCache: 是否使用缓存
            - reqNo: 需求编号 (可选)
            - reqName: 需求名称 (可选)

    Returns:
        Dict[str, Any]: 最终状态字典

    Raises:
        ValueError: 当缺少必需字段时
        RuntimeError: 当图执行失败时
    """
    task_id = task_data.get('id')
    task_title = task_data.get('title', 'Unknown')

    logger.info(f"开始执行任务流程: {task_title} (ID: {task_id})")

    try:
        # 映射任务数据到状态
        initial_state = _map_task_data_to_state(task_data)

        # 配置图执行参数
        config = {"configurable": {"thread_id": str(task_id)}}

        final_state = task_graph.invoke(initial_state, config)
        logger.info(f"任务执行成功: {task_title} (ID: {task_id})")
        return final_state

    except ValueError as e:
        logger.error(f"参数验证失败: {e}", exc_info=True)
        raise
    except Exception as e:
        logger.error(f"任务执行失败: {task_title} (ID: {task_id}), 错误: {e}", exc_info=True)
        raise RuntimeError(f"任务执行失败: {str(e)}") from e
