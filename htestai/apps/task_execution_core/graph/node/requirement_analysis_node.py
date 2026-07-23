"""
需求分析节点（全文分析）
负责对完整文档进行需求分析
"""

from datetime import datetime
from typing import Optional
from langchain_core.messages import SystemMessage, HumanMessage

from apps.task_execution_core.state.task_execution_state import TaskExecutionState
from apps.task_execution_core.constant import ProcessType, TaskStatus, RequirementAnalysisPrompts, NodeStatus
from apps.task_execution_core.util.common import TaskLogContext, TaskOSSUploader
from apps.task_execution_core.util.request.requirement_analysis_api_client import analyze_requirement_with_api
from apps.models.common_config_model import CommonConfig
from utils.logger_utils import get_logger
from utils.llm_utils import get_llm, stream_llm_response

# 设置日志记录器
logger = get_logger('task_execution_core')

# 配置键名
REQUIREMENT_ANALYSIS_SOURCE_CONFIG_KEY = 'requirement_analysis_source'
REQUIREMENT_ANALYSIS_PROMPT_CONFIG_KEY = RequirementAnalysisPrompts.DB_CONFIG_KEY


def _get_requirement_analysis_source() -> int:
    """
    获取需求分析来源配置
    
    Returns:
        int: 需求分析来源
            - 1: 本地LLM调用
            - 2: 接口调用
            默认返回1（本地LLM）
    """
    try:
        config_record = CommonConfig.objects.filter(
            config_key=REQUIREMENT_ANALYSIS_SOURCE_CONFIG_KEY,
            is_enabled=1,
            is_del=0
        ).first()
        
        if config_record and config_record.config_value:
            source = int(config_record.config_value.strip())
            logger.info(f"从数据库加载需求分析来源配置: {source}")
            return source
        else:
            logger.info("数据库中未找到需求分析来源配置，使用默认值: 1（本地LLM）")
            return 1
            
    except (ValueError, AttributeError) as e:
        logger.warning(f"解析需求分析来源配置失败: {str(e)}，使用默认值: 1")
        return 1
    except Exception as e:
        logger.warning(f"获取需求分析来源配置失败: {str(e)}，使用默认值: 1")
        return 1


def _get_requirement_analysis_prompt() -> str:
    """
    获取需求分析提示词
    
    优先从数据库加载，如果不存在则使用默认提示词。
    
    Returns:
        str: 需求分析提示词
    """
    try:
        config_record = CommonConfig.objects.filter(
            config_key=REQUIREMENT_ANALYSIS_PROMPT_CONFIG_KEY,
            is_enabled=1,
            is_del=0
        ).first()
        
        if config_record and config_record.config_value:
            prompt = config_record.config_value.strip()
            logger.info("成功从数据库加载需求分析提示词")
            return prompt
        else:
            logger.info("数据库中未找到需求分析提示词配置，使用默认提示词")
            return RequirementAnalysisPrompts.SYSTEM_PROMPT
            
    except Exception as e:
        logger.warning(f"获取需求分析提示词失败: {str(e)}，使用默认提示词")
        return RequirementAnalysisPrompts.SYSTEM_PROMPT


def _analyze_with_local_llm(
        markdown_content: str,
        text_model: Optional[str],
        task_id: str
) -> str:
    """
    使用本地LLM进行需求分析

    Args:
        markdown_content: Markdown文档内容
        text_model: 文本模型名称
        task_id: 任务ID

    Returns:
        str: 分析结果

    Raises:
        ValueError: 当模型配置不完整时抛出
        Exception: 当LLM调用失败时抛出
    """
    # 获取模型名称，如果没有则使用默认值
    model_name = text_model or "qwen-plus"
    logger.info(f"[{task_id}] 使用本地LLM进行分析，模型: {model_name}")

    # 获取LLM实例（启用流式调用）
    try:
        llm = get_llm(model_name, streaming=True)
    except Exception as e:
        error_msg = f"获取LLM实例失败: {str(e)}"
        logger.error(f"[{task_id}] {error_msg}")
        raise ValueError(error_msg)

    # 获取提示词
    prompt_template = _get_requirement_analysis_prompt()
    # 使用字符串拼接而不是 format，避免 JSON 示例中的花括号被误认为是格式化占位符
    prompt = prompt_template + "\n\n" + markdown_content

    # 构建消息
    messages = [
        SystemMessage(content=prompt),
        HumanMessage(content="请开始分析上述PRD文档内容。")
    ]

    # 流式调用LLM进行分析
    try:
        logger.info(f"[{task_id}] 开始流式调用LLM进行分析")

        # 使用 stream_llm_response 辅助函数进行流式调用
        result_chunks = []
        for chunk in stream_llm_response(llm, messages):
            if chunk:
                result_chunks.append(chunk)

        # 拼接所有响应块
        result = ''.join(result_chunks)
        logger.info(f"[{task_id}] LLM流式分析完成，结果长度: {len(result)} 字符")
        return result

    except Exception as e:
        error_msg = f"LLM流式调用失败: {str(e)}"
        logger.error(f"[{task_id}] {error_msg}")
        raise Exception(error_msg)


def requirement_analysis_node(state: TaskExecutionState) -> TaskExecutionState:
    """
    阶段4: 需求分析节点（全文分析）- 对完整文档进行需求分析
    
    功能：
    1. 获取带图片描述的完整文档
    2. 根据配置选择分析方式（本地LLM或接口调用）
    3. 使用LLM或接口进行需求分析
    4. 生成分析结果
    5. 上传结果到OSS
    6. 记录处理日志
    
    Args:
        state: 任务执行状态
        
    Returns:
        TaskExecutionState: 更新后的状态
    """
    task_id = state.get('task_id', 'unknown')
    task_title = state.get('title', 'Unknown')
    created_by = state.get('created_by', 'system')
    
    logger.info(f"[{task_id}] 开始需求分析（全文）: {task_title}")
    
    # 使用TaskLogContext统一管理日志
    with TaskLogContext(task_id, ProcessType.REQUIREMENT_ANALYSIS, created_by, auto_update=False) as log_ctx:
        # 1. 获取待分析的文档内容
        # 优先使用带图片描述的文档，如果没有则使用原始文档
        markdown_content = state.get('markdown_with_images') or state.get('raw_markdown')
        
        if not markdown_content:
            error_msg = "没有可分析的文档内容"
            logger.error(f"[{task_id}] {error_msg}")
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "analysis_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "需求分析",
                "node_status": NodeStatus.FAILED,
                "current_node": "requirement_analysis",
                "updated_at": datetime.now().isoformat()
            }
        
        logger.info(f"[{task_id}] 待分析文档长度: {len(markdown_content)} 字符")
        
        # 2. 获取需求分析来源配置
        analysis_source = _get_requirement_analysis_source()
        logger.info(f"[{task_id}] 需求分析来源配置: {analysis_source} ({'本地LLM' if analysis_source == 1 else '接口调用'})")
        
        # 3. 根据配置选择分析方式
        try:
            if analysis_source == 1:
                # 使用本地LLM进行分析
                text_model = state.get('text_model')
                final_result = _analyze_with_local_llm(
                    markdown_content=markdown_content,
                    text_model=text_model,
                    task_id=task_id
                )
            elif analysis_source == 2:
                # 通过接口调用进行分析
                final_result = analyze_requirement_with_api(
                    document_content=markdown_content,
                    task_id=task_id
                )
            else:
                error_msg = f"不支持的需求分析来源配置: {analysis_source}，仅支持1（本地LLM）或2（接口调用）"
                logger.error(f"[{task_id}] {error_msg}")
                log_ctx.update_failed(error_msg)
                
                return {
                    **state,
                    "analysis_status": TaskStatus.FAILED,
                    "error_message": error_msg,
                    "error_stage": "需求分析",
                    "updated_at": datetime.now().isoformat()
                }
                
        except Exception as e:
            error_msg = f"需求分析失败: {str(e)}"
            logger.error(f"[{task_id}] {error_msg}", exc_info=True)
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "analysis_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "需求分析",
                "node_status": NodeStatus.FAILED,
                "current_node": "requirement_analysis",
                "updated_at": datetime.now().isoformat()
            }
        
        # 4. 上传分析结果到OSS并更新日志
        oss_path = ''
        try:
            oss_uploader = TaskOSSUploader(task_id, log_ctx.get_log_id())
            oss_result = oss_uploader.upload_markdown(
                content=final_result,
                page_name="requirement_analysis_result",
                file_prefix="requirement_analysis"
            )
            
            if oss_result.get('success'):
                oss_path = oss_result.get('oss_path', '')
                logger.info(f"[{task_id}] 分析结果已上传到OSS: {oss_path}")
            else:
                logger.warning(f"[{task_id}] 分析结果上传到OSS失败: {oss_result.get('error')}")
                
        except Exception as e:
            logger.warning(f"[{task_id}] 上传分析结果到OSS异常: {str(e)}")
        
        # 5. 更新日志状态为成功
        try:
            result_length = len(final_result) if final_result else 0
            log_ctx.update_success(
                detail=f"需求分析完成，结果长度: {result_length} 字符",
                oss_path=oss_path
            )
        except Exception as e:
            logger.error(f"[{task_id}] 更新日志状态失败: {str(e)}", exc_info=True)
            # 即使更新失败，也继续返回结果
        
        # 6. 返回更新后的状态
        return {
            **state,
            "final_analysis_result": final_result,
            "analysis_oss_path": oss_path,
            "analysis_status": TaskStatus.SUCCESS,
            "node_status": NodeStatus.SUCCESS,
            "current_node": "requirement_analysis",
            "updated_at": datetime.now().isoformat()
        }

