"""
需求分析节点（切片分析）
负责对文档切片进行批量需求分析并合并结果
"""

from datetime import datetime
from typing import Optional, List
from langchain_core.messages import SystemMessage, HumanMessage

from apps.task_execution_core.state.task_execution_state import TaskExecutionState
from apps.task_execution_core.constant import ProcessType, TaskStatus, RequirementChunkAnalysisPrompts, NodeStatus
from apps.task_execution_core.util.common import TaskLogContext, TaskOSSUploader
from apps.task_execution_core.util.request.requirement_analysis_api_client import analyze_requirement_with_api
from apps.models.common_config_model import CommonConfig
from utils.logger_utils import get_logger
from utils.llm_utils import get_llm, stream_llm_response

# 设置日志记录器
logger = get_logger('task_execution_core')

# 配置键名
REQUIREMENT_CHUNK_ANALYSIS_SOURCE_CONFIG_KEY = 'requirement_chunk_analysis_source'
REQUIREMENT_CHUNK_ANALYSIS_PROMPT_CONFIG_KEY = RequirementChunkAnalysisPrompts.DB_CONFIG_KEY


def _get_chunk_analysis_source() -> int:
    """
    获取切片需求分析来源配置
    
    Returns:
        int: 需求分析来源
            - 1: 本地LLM调用
            - 2: 接口调用
            默认返回1（本地LLM）
    """
    try:
        config_record = CommonConfig.objects.filter(
            config_key=REQUIREMENT_CHUNK_ANALYSIS_SOURCE_CONFIG_KEY,
            is_enabled=1,
            is_del=0
        ).first()
        
        if config_record and config_record.config_value:
            source = int(config_record.config_value.strip())
            logger.info(f"从数据库加载切片需求分析来源配置: {source}")
            return source
        else:
            logger.info("数据库中未找到切片需求分析来源配置，使用默认值: 1（本地LLM）")
            return 1
            
    except (ValueError, AttributeError) as e:
        logger.warning(f"解析切片需求分析来源配置失败: {str(e)}，使用默认值: 1")
        return 1
    except Exception as e:
        logger.warning(f"获取切片需求分析来源配置失败: {str(e)}，使用默认值: 1")
        return 1


def _get_chunk_analysis_prompt() -> str:
    """
    获取切片需求分析提示词
    
    优先从数据库加载，如果不存在则使用默认提示词。
    
    Returns:
        str: 切片需求分析提示词
    """
    try:
        config_record = CommonConfig.objects.filter(
            config_key=REQUIREMENT_CHUNK_ANALYSIS_PROMPT_CONFIG_KEY,
            is_enabled=1,
            is_del=0
        ).first()
        
        if config_record and config_record.config_value:
            prompt = config_record.config_value.strip()
            logger.info("成功从数据库加载切片需求分析提示词")
            return prompt
        else:
            logger.info("数据库中未找到切片需求分析提示词配置，使用默认提示词")
            return RequirementChunkAnalysisPrompts.SYSTEM_PROMPT
            
    except Exception as e:
        logger.warning(f"获取切片需求分析提示词失败: {str(e)}，使用默认提示词")
        return RequirementChunkAnalysisPrompts.SYSTEM_PROMPT


def _analyze_chunk_with_local_llm(
        chunk_content: str,
        chunk_index: int,
        total_chunks: int,
        text_model: Optional[str],
        task_id: str,
        prompt_template: str
) -> str:
    """
    使用本地LLM对单个切片进行需求分析

    Args:
        chunk_content: 切片内容
        chunk_index: 切片索引（从0开始）
        total_chunks: 总切片数
        text_model: 文本模型名称
        task_id: 任务ID

    Returns:
        str: 分析结果

    Raises:
        ValueError: 当模型配置不完整时抛出
        Exception: 当LLM调用失败时抛出
    """
    # 确保chunk_content是字符串（防御性编程）
    if isinstance(chunk_content, dict):
        logger.warning(f"[{task_id}] chunk_content是字典，尝试提取content字段")
        chunk_content = chunk_content.get('content', str(chunk_content))

    chunk_content = str(chunk_content) if chunk_content else ""

    if not chunk_content:
        raise ValueError(f"切片 {chunk_index + 1} 内容为空")

    # 获取模型名称，如果没有则使用默认值
    model_name = text_model or "qwen-plus"
    logger.info(f"[{task_id}] 使用本地LLM分析切片 {chunk_index + 1}/{total_chunks}，模型: {model_name}")

    # 获取LLM实例（启用流式调用）
    try:
        llm = get_llm(model_name, streaming=True)
    except Exception as e:
        error_msg = f"获取LLM实例失败: {str(e)}"
        logger.error(f"[{task_id}] {error_msg}")
        raise ValueError(error_msg)

    # 为切片分析添加上下文说明
    chunk_context = f"\n\n注意：这是文档的第 {chunk_index + 1} 部分（共 {total_chunks} 部分）。请分析这部分内容，重点关注该部分的需求质量。"
    # 使用字符串拼接而不是 format，避免 JSON 示例中的花括号被误认为是格式化占位符
    prompt = prompt_template + chunk_context + "\n\n" + chunk_content

    # 构建消息
    messages = [
        SystemMessage(content=prompt),
        HumanMessage(content="请开始分析上述PRD文档内容。")
    ]

    # 流式调用LLM进行分析
    try:
        logger.info(f"[{task_id}] 开始流式调用LLM分析切片 {chunk_index + 1}/{total_chunks}")

        # 使用 stream_llm_response 辅助函数进行流式调用
        result_chunks = []
        for chunk in stream_llm_response(
                llm,
                messages,
                config={"configurable": {"session_id": task_id}}
        ):
            if chunk:
                result_chunks.append(chunk)

        # 拼接所有响应块
        result = ''.join(result_chunks)
        logger.info(f"[{task_id}] 切片 {chunk_index + 1}/{total_chunks} 分析完成，结果长度: {len(result)} 字符")
        return result

    except Exception as e:
        error_msg = f"LLM流式调用失败: {str(e)}"
        logger.error(f"[{task_id}] 切片 {chunk_index + 1}/{total_chunks} {error_msg}")
        raise Exception(error_msg)


def _analyze_chunk_with_api(
    chunk_content: str,
    chunk_index: int,
    total_chunks: int,
    task_id: str
) -> str:
    """
    通过接口调用对单个切片进行需求分析
    
    参考 requirement_analysis_node 中的实现，使用 AiFlowExecutor SDK 进行调用。
    
    Args:
        chunk_content: 切片内容
        chunk_index: 切片索引（从0开始）
        total_chunks: 总切片数
        task_id: 任务ID
        
    Returns:
        str: 分析结果
        
    Raises:
        Exception: 当接口调用失败时抛出
    """
    # 确保chunk_content是字符串（防御性编程）
    if isinstance(chunk_content, dict):
        logger.warning(f"[{task_id}] chunk_content是字典，尝试提取content字段")
        chunk_content = chunk_content.get('content', str(chunk_content))
    
    chunk_content = str(chunk_content) if chunk_content else ""
    
    if not chunk_content:
        raise ValueError(f"切片 {chunk_index + 1} 内容为空")
    
    logger.info(f"[{task_id}] 通过接口调用分析切片 {chunk_index + 1}/{total_chunks}")
    
    try:
        # 直接调用 analyze_requirement_with_api，传递 chunk_type=2 表示切片分析
        result = analyze_requirement_with_api(
            document_content=chunk_content,
            task_id=task_id,
            chunk_type=2  # 切片分析类型
        )
        logger.info(f"[{task_id}] 切片 {chunk_index + 1}/{total_chunks} 分析完成，结果长度: {len(result)} 字符")
        return result
    except Exception as e:
        error_msg = f"接口调用失败: {str(e)}"
        logger.error(f"[{task_id}] 切片 {chunk_index + 1}/{total_chunks} {error_msg}")
        raise Exception(error_msg)


def _merge_analysis_results(analysis_results: List[str], chunks: List, task_id: str) -> str:
    """
    合并多个切片的分析结果
    
    Args:
        analysis_results: 所有切片的分析结果列表
        chunks: 原始切片数据列表（用于提取元数据）
        task_id: 任务ID
        
    Returns:
        str: 合并后的分析结果
    """
    if not analysis_results:
        return ""
    
    logger.info(f"[{task_id}] 开始合并 {len(analysis_results)} 个切片的分析结果")
    
    # 简单的合并策略：使用分隔符连接所有结果
    # 可以根据实际需求调整合并策略，比如使用LLM进行二次整合
    separator = "\n\n" + "=" * 80 + "\n\n"
    merged_parts = []
    
    for i, result in enumerate(analysis_results):
        # 提取chunk元数据
        chunk_info = ""
        if i < len(chunks) and isinstance(chunks[i], dict):
            chunk_data = chunks[i]
            chunk_id = chunk_data.get('chunk_id', str(i))
            context_path = chunk_data.get('context_path', '')
            
            chunk_info = f"**切片ID**: {chunk_id}\n"
            if context_path:
                chunk_info += f"**文档路径**: {context_path}\n"
            chunk_info += "\n"
        
        merged_parts.append(f"## 切片 {i + 1} 的分析结果\n\n{chunk_info}{result}")
    
    merged_result = separator.join(merged_parts)
    
    # 添加总体说明
    header = f"# 需求质量分析报告（切片分析）\n\n本文档包含 {len(analysis_results)} 个切片的分析结果。\n\n"
    footer = f"\n\n---\n\n**说明**: 本报告由 {len(analysis_results)} 个文档切片的分析结果合并而成。"
    
    final_result = header + merged_result + footer
    
    logger.info(f"[{task_id}] 合并完成，最终结果长度: {len(final_result)} 字符")
    return final_result


def requirement_analysis_chunk_node(state: TaskExecutionState) -> TaskExecutionState:
    """
    阶段4: 需求分析节点（切片分析）- 对文档切片进行批量分析
    
    功能：
    1. 获取文档切片列表
    2. 根据配置选择分析方式（本地LLM或接口调用）
    3. 对每个切片进行需求分析
    4. 合并所有切片的分析结果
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
    
    logger.info(f"[{task_id}] 开始需求分析（切片）: {task_title}")
    
    # 使用TaskLogContext统一管理日志
    with TaskLogContext(task_id, ProcessType.REQUIREMENT_ANALYSIS, created_by, auto_update=False) as log_ctx:
        # 1. 获取文档切片列表
        chunks = state.get('document_chunks', [])
        
        if not chunks:
            error_msg = "没有文档切片，无法进行切片分析"
            logger.error(f"[{task_id}] {error_msg}")
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "analysis_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "需求分析（切片）",
                "node_status": NodeStatus.FAILED,
                "current_node": "requirement_analysis_chunk",
                "updated_at": datetime.now().isoformat()
            }
        
        logger.info(f"[{task_id}] 待分析切片数量: {len(chunks)}")
        
        # 2. 获取需求分析来源配置并验证
        analysis_source = _get_chunk_analysis_source()
        logger.info(f"[{task_id}] 需求分析来源配置: {analysis_source} ({'本地LLM' if analysis_source == 1 else '接口调用'})")
        
        # 验证分析来源配置的有效性
        if analysis_source not in (1, 2):
            error_msg = f"不支持的需求分析来源配置: {analysis_source}，仅支持1（本地LLM）或2（接口调用）"
            logger.error(f"[{task_id}] {error_msg}")
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "analysis_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "需求分析（切片）",
                "node_status": NodeStatus.FAILED,
                "current_node": "requirement_analysis_chunk",
                "updated_at": datetime.now().isoformat()
            }
        
        # 3. 对每个切片进行分析
        analysis_results: List[str] = []
        failed_chunks: List[int] = []
        text_model = state.get('text_model')
        
        try:
            for chunk_index, chunk_data in enumerate(chunks):
                try:
                    # 提取chunk数据（支持字典和字符串两种格式）
                    if isinstance(chunk_data, dict):
                        chunk_content = chunk_data.get('content', '')
                        chunk_id = chunk_data.get('chunk_id', str(chunk_index))
                        context_path = chunk_data.get('context_path', '')
                        chunk_size = chunk_data.get('size', len(chunk_content))
                    else:
                        # 兼容旧的字符串格式
                        chunk_content = str(chunk_data)
                        chunk_id = str(chunk_index)
                        context_path = ''
                        chunk_size = len(chunk_content)
                    
                    # 验证chunk内容不为空
                    if not chunk_content:
                        logger.warning(f"[{task_id}] 切片 {chunk_index + 1} (ID: {chunk_id}) 内容为空，跳过")
                        failed_chunks.append(chunk_index + 1)
                        continue
                    
                    # 记录开始分析日志，包含更多上下文信息
                    log_msg = f"开始分析切片 {chunk_index + 1}/{len(chunks)} (ID: {chunk_id}, 大小: {chunk_size} 字符"
                    if context_path:
                        log_msg += f", 路径: {context_path}"
                    log_msg += ")"
                    logger.info(f"[{task_id}] {log_msg}")
                    
                    # 如果有context_path，在内容前添加路径信息
                    if context_path:
                        chunk_content_with_context = f"【文档路径】: {context_path}\n\n{chunk_content}"
                    else:
                        chunk_content_with_context = chunk_content
                    
                    if analysis_source == 1:
                        # 获取提示词
                        prompt_template = _get_chunk_analysis_prompt()
                        # 使用本地LLM进行分析
                        result = _analyze_chunk_with_local_llm(
                            chunk_content=chunk_content_with_context,
                            chunk_index=chunk_index,
                            total_chunks=len(chunks),
                            text_model=text_model,
                            task_id=task_id,
                            prompt_template=prompt_template,
                        )
                    else:  # analysis_source == 2
                        # 通过接口调用进行分析
                        result = _analyze_chunk_with_api(
                            chunk_content=chunk_content_with_context,
                            chunk_index=chunk_index,
                            total_chunks=len(chunks),
                            task_id=task_id
                        )
                    
                    analysis_results.append(result)
                    logger.info(f"[{task_id}] 切片 {chunk_index + 1}/{len(chunks)} (ID: {chunk_id}) 分析成功")
                    
                except Exception as e:
                    chunk_id = chunk_data.get('chunk_id', str(chunk_index)) if isinstance(chunk_data, dict) else str(chunk_index)
                    error_msg = f"切片 {chunk_index + 1}/{len(chunks)} (ID: {chunk_id}) 分析失败: {str(e)}"
                    logger.error(f"[{task_id}] {error_msg}", exc_info=True)
                    failed_chunks.append(chunk_index + 1)
                    # 继续处理下一个切片，不中断整个流程
                    continue
            
            # 检查是否有成功的分析结果
            if not analysis_results:
                error_msg = f"所有切片分析均失败，共 {len(chunks)} 个切片"
                logger.error(f"[{task_id}] {error_msg}")
                log_ctx.update_failed(error_msg)
                
                return {
                    **state,
                    "analysis_status": TaskStatus.FAILED,
                    "error_message": error_msg,
                    "error_stage": "需求分析（切片）",
                    "updated_at": datetime.now().isoformat()
                }
            
            # 如果有部分切片失败，记录警告
            if failed_chunks:
                logger.warning(f"[{task_id}] 部分切片分析失败: {failed_chunks}，成功: {len(analysis_results)}/{len(chunks)}")
            
        except Exception as e:
            error_msg = f"切片分析过程异常: {str(e)}"
            logger.error(f"[{task_id}] {error_msg}", exc_info=True)
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "analysis_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "需求分析（切片）",
                "node_status": NodeStatus.FAILED,
                "current_node": "requirement_analysis_chunk",
                "updated_at": datetime.now().isoformat()
            }
        
        # 4. 合并所有切片的分析结果
        try:
            final_result = _merge_analysis_results(analysis_results, chunks, task_id)
            logger.info(f"[{task_id}] 切片分析结果合并完成，最终结果长度: {len(final_result)} 字符")
        except Exception as e:
            error_msg = f"合并分析结果失败: {str(e)}"
            logger.error(f"[{task_id}] {error_msg}", exc_info=True)
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "analysis_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "需求分析（切片）",
                "node_status": NodeStatus.FAILED,
                "current_node": "requirement_analysis_chunk",
                "updated_at": datetime.now().isoformat()
            }
        
        # 5. 上传分析结果到OSS
        oss_path = ''
        try:
            oss_uploader = TaskOSSUploader(task_id, log_ctx.get_log_id())
            oss_result = oss_uploader.upload_markdown(
                content=final_result,
                page_name="requirement_analysis_result",
                file_prefix="requirement_analysis_chunk"
            )
            
            if oss_result.get('success'):
                oss_path = oss_result.get('oss_path', '')
                logger.info(f"[{task_id}] 分析结果已上传到OSS: {oss_path}")
            else:
                logger.warning(f"[{task_id}] 分析结果上传到OSS失败: {oss_result.get('error')}")
                
        except Exception as e:
            logger.warning(f"[{task_id}] 上传分析结果到OSS异常: {str(e)}")
        
        # 6. 更新日志状态为成功
        try:
            result_length = len(final_result) if final_result else 0
            detail = f"需求分析完成（切片），成功分析 {len(analysis_results)}/{len(chunks)} 个切片，结果长度: {result_length} 字符"
            if failed_chunks:
                detail += f"，失败切片: {failed_chunks}"
            
            log_ctx.update_success(
                detail=detail,
                oss_path=oss_path
            )
        except Exception as e:
            logger.error(f"[{task_id}] 更新日志状态失败: {str(e)}", exc_info=True)
            # 即使更新失败，也继续返回结果
        
        # 7. 返回更新后的状态
        return {
            **state,
            "analysis_results": analysis_results,
            "final_analysis_result": final_result,
            "analysis_oss_path": oss_path,
            "analysis_status": TaskStatus.SUCCESS,
            "node_status": NodeStatus.SUCCESS,
            "current_node": "requirement_analysis_chunk",
            "updated_at": datetime.now().isoformat()
        }

