"""
任务执行图模块
负责创建和管理任务执行的工作流图
"""

from langgraph.checkpoint.memory import InMemorySaver
from langgraph.constants import START, END
from langgraph.graph import StateGraph

from apps.task_execution_core.state.task_execution_state import TaskExecutionState
from apps.task_execution_core.constant import NodeStatus
from apps.task_execution_core.graph.node.document_preprocess_node import document_preprocess_node
from apps.task_execution_core.graph.node.image_preprocess_node import image_preprocess_node
from apps.task_execution_core.graph.node.document_chunk_node import document_chunk_node
from apps.task_execution_core.graph.node.requirement_analysis_node import requirement_analysis_node
from apps.task_execution_core.graph.node.requirement_analysis_chunk_node import requirement_analysis_chunk_node
from apps.task_execution_core.graph.node.merged_result_analysis_node import merged_result_analysis_node
from apps.task_execution_core.graph.node.requirement_analysis_results_parse_node import requirement_analysis_results_parse_node
from utils.logger_utils import get_logger

# 设置日志记录器
logger = get_logger('task_execution_core')


def check_node_status(state: TaskExecutionState) -> str:
    """
    检查节点执行状态
    
    Args:
        state: 任务执行状态
        
    Returns:
        str: 下一步动作
            - "continue": 继续执行
            - "end": 结束流程
    """
    node_status = state.get('node_status')
    task_id = state.get('task_id', 'unknown')
    current_node = state.get('current_node', 'unknown')
    
    if node_status == NodeStatus.FAILED:
        logger.error(f"[{task_id}] 节点 {current_node} 执行失败，终止整个流程")
        return "end"
    else:
        logger.info(f"[{task_id}] 节点 {current_node} 执行成功，继续执行")
        return "continue"


def should_chunk_route(state: TaskExecutionState) -> str:
    """
    条件路由函数 - 判断是否需要进行文档切片
    
    根据 analysis_type 决定后续流程：
    - analysis_type == 2 (切片分析): 进入文档切片节点
    - analysis_type == 1 (全文分析): 直接进入需求分析节点
    
    Args:
        state: 任务执行状态
        
    Returns:
        str: 下一个节点的名称
            - "document_chunk": 需要切片，进入切片节点
            - "requirement_analysis": 不需要切片，直接进入全文分析
    """
    analysis_type = state.get('analysis_type', 1)  # 1-全文|2-切片
    
    if analysis_type == 2:
        logger.info(f"[{state.get('task_id')}] 路由决策: 需要切片分析，进入document_chunk节点")
        return "document_chunk"
    else:
        logger.info(f"[{state.get('task_id')}] 路由决策: 全文分析，直接进入requirement_analysis节点")
        return "requirement_analysis"


def image_preprocess_route(state: TaskExecutionState) -> str:
    """图片预处理后的路由决策"""
    # 先检查节点状态
    if state.get('node_status') == NodeStatus.FAILED:
        logger.error(f"[{state.get('task_id')}] 图片预处理失败，终止流程")
        return "end"

    # 节点成功，根据 analysis_type 决定下一步
    return should_chunk_route(state)


def create_task_execution_graph():
    """
    创建批处理任务工作流图
    
    工作流程：
    1. START -> 文档预处理 -> 图片预处理
    2. 图片预处理后根据 analysis_type 条件分支：
       - 全文分析(analysis_type=1): 图片预处理 -> 需求分析(全文) -> END
       - 切片分析(analysis_type=2): 图片预处理 -> 文档切片 -> 需求分析(切片) -> END
    """
    builder = StateGraph(TaskExecutionState)
    
    # 添加节点
    builder.add_node("document_preprocess", document_preprocess_node)
    builder.add_node("image_preprocess", image_preprocess_node)
    builder.add_node("document_chunk", document_chunk_node)
    builder.add_node("requirement_analysis", requirement_analysis_node)  # 全文分析节点
    builder.add_node("requirement_analysis_chunk", requirement_analysis_chunk_node)  # 切片分析节点
    builder.add_node("merged_result_analysis", merged_result_analysis_node)

    builder.add_node("requirement_analysis_results_parse", requirement_analysis_results_parse_node)
    
    # 设置边和状态检查
    # START -> 文档预处理
    builder.add_edge(START, "document_preprocess")
    
    # 文档预处理后检查状态
    builder.add_conditional_edges(
        "document_preprocess",
        check_node_status,
        {
            "continue": "image_preprocess",
            "end": END
        }
    )
    
    builder.add_conditional_edges(
        "image_preprocess",
        image_preprocess_route,
        {
            "document_chunk": "document_chunk",  # 需要切片：进入切片节点
            "requirement_analysis": "requirement_analysis",  # 不需要切片：直接进入全文分析
            "end": END
        }
    )
    
    # 文档切片后检查状态
    builder.add_conditional_edges(
        "document_chunk",
        check_node_status,
        {
            "continue": "requirement_analysis_chunk",
            "end": END
        }
    )
    
    # 需求分析（全文）后检查状态
    builder.add_conditional_edges(
        "requirement_analysis",
        check_node_status,
        {
            "continue": "requirement_analysis_results_parse",
            "end": END
        }
    )
    
    # 需求分析（切片）后检查状态
    builder.add_conditional_edges(
        "requirement_analysis_chunk",
        check_node_status,
        {
            "continue": "merged_result_analysis",
            "end": END
        }
    )
    
    # 合并分析后检查状态
    builder.add_conditional_edges(
        "merged_result_analysis",
        check_node_status,
        {
            "continue": "requirement_analysis_results_parse",
            "end": END
        }
    )

    # 结果解析节点 -> END
    builder.add_edge("requirement_analysis_results_parse", END)

    # 编译图
    checkpointer = InMemorySaver()
    return builder.compile(checkpointer=checkpointer)


# 创建全局图实例
task_graph = create_task_execution_graph()