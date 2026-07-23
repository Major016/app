"""
需求分析结果合并汇总节点
负责对多个切片的分析结果进行AI二次整合和汇总
"""

from datetime import datetime
from typing import List, Optional, Dict, Any
import json
import re
from langchain_core.messages import SystemMessage, HumanMessage

from apps.task_execution_core.constant.prompt_templates import MergedResultAnalysisPrompts
from apps.task_execution_core.state.task_execution_state import TaskExecutionState
from apps.task_execution_core.constant import ProcessType, TaskStatus, NodeStatus
from apps.task_execution_core.util.common import TaskLogContext, TaskOSSUploader
from apps.task_execution_core.util.request.requirement_analysis_api_client import analyze_requirement_with_api
from apps.models.common_config_model import CommonConfig
from utils.logger_utils import get_logger
from utils.llm_utils import get_llm, stream_llm_response

# 设置日志记录器
logger = get_logger('task_execution_core')

# 配置键名
MERGED_RESULT_ANALYSIS_SOURCE_CONFIG_KEY = 'merged_result_analysis_source'



def _get_merge_analysis_source() -> int:
    """
    获取合并分析来源配置
    
    Returns:
        int: 分析来源
            - 1: 本地LLM调用（默认）
            - 2: 接口调用
    """
    try:
        config_record = CommonConfig.objects.filter(
            config_key=MERGED_RESULT_ANALYSIS_SOURCE_CONFIG_KEY,
            is_enabled=1,
            is_del=0
        ).first()
        
        if config_record and config_record.config_value:
            source = int(config_record.config_value.strip())
            logger.info(f"从数据库加载合并分析来源配置: {source}")
            return source
        else:
            logger.info("数据库中未找到合并分析来源配置，使用默认值: 1（本地LLM）")
            return 1
            
    except (ValueError, AttributeError) as e:
        logger.warning(f"解析合并分析来源配置失败: {str(e)}，使用默认值: 1")
        return 1
    except Exception as e:
        logger.warning(f"获取合并分析来源配置失败: {str(e)}，使用默认值: 1")
        return 1


def _get_merge_analysis_prompt() -> str:
    """
    获取合并分析提示词
    
    优先从数据库加载，如果不存在则使用默认提示词。
    
    Returns:
        str: 合并分析提示词
    """
    try:
        config_record = CommonConfig.objects.filter(
            config_key=MergedResultAnalysisPrompts.DB_CONFIG_KEY,
            is_enabled=1,
            is_del=0
        ).first()
        
        if config_record and config_record.config_value:
            prompt = config_record.config_value.strip()
            logger.info("成功从数据库加载合并分析提示词")
            return prompt
        else:
            logger.info("数据库中未找到合并分析提示词配置，使用默认提示词")
            return MergedResultAnalysisPrompts.SYSTEM_PROMPT
            
    except Exception as e:
        logger.warning(f"获取合并分析提示词失败: {str(e)}，使用默认提示词")
        return MergedResultAnalysisPrompts.SYSTEM_PROMPT


def _parse_json_from_result(result: str) -> Dict[str, Any]:
    """
    从结果字符串中解析JSON数据
    
    Args:
        result: 可能包含markdown代码块的JSON字符串
        
    Returns:
        Dict: 解析后的JSON字典
    """
    # 移除可能的markdown代码块标记
    cleaned_result = result.strip()
    
    # 如果包含 ```json 或 ``` 标记，提取其中的JSON内容
    if cleaned_result.startswith('```'):
        # 匹配 ```json ... ``` 或 ``` ... ```
        match = re.search(r'```(?:json)?\s*\n(.*?)\n```', cleaned_result, re.DOTALL)
        if match:
            cleaned_result = match.group(1).strip()
    
    try:
        return json.loads(cleaned_result)
    except json.JSONDecodeError as e:
        logger.warning(f"JSON解析失败: {str(e)}，尝试直接解析原始字符串")
        # 如果解析失败，尝试直接解析
        try:
            return json.loads(result)
        except:
            raise ValueError(f"无法解析JSON数据: {str(e)}")


def _format_chunk_results_for_merge(analysis_results: List[str], task_id: str) -> str:
    """
    格式化切片分析结果，准备进行合并
    
    规则：
    1. 保留第一个切片（i=0）的基本信息：coreSuggestion, requirementOverview, coreObjective, keyFunctionList
    2. 合并所有切片的需求亮点（highlightList）和风险清单（riskList）
    
    Args:
        analysis_results: 所有切片的分析结果列表
        task_id: 任务ID
        
    Returns:
        str: 格式化后的结果字符串（JSON格式）
    """
    if not analysis_results:
        return ""
    
    logger.info(f"[{task_id}] 开始格式化 {len(analysis_results)} 个切片的分析结果")
    
    try:
        # 解析所有切片的结果
        parsed_results = []
        for i, result in enumerate(analysis_results):
            try:
                parsed = _parse_json_from_result(result)
                parsed_results.append(parsed)
                logger.debug(f"[{task_id}] 成功解析切片 {i + 1} 的JSON数据")
            except Exception as e:
                logger.error(f"[{task_id}] 解析切片 {i + 1} 的JSON数据失败: {str(e)}")
                raise
        
        if not parsed_results:
            raise ValueError("没有成功解析任何切片结果")
        
        # 初始化合并结果
        merged_result = {}
        
        # 1. 保留第一个切片的基本信息
        first_chunk = parsed_results[0]
        merged_result['coreSuggestion'] = first_chunk.get('coreSuggestion', '')
        merged_result['requirementOverview'] = first_chunk.get('requirementOverview', '')
        merged_result['coreObjective'] = first_chunk.get('coreObjective', '')
        merged_result['keyFunctionList'] = first_chunk.get('keyFunctionList', [])
        
        logger.info(f"[{task_id}] 已保留第一个切片的基本信息")
        
        # 2. 合并所有切片的需求亮点（highlightList）
        all_highlights = []
        for i, chunk_data in enumerate(parsed_results):
            highlights = chunk_data.get('highlightList', [])
            if highlights:
                all_highlights.extend(highlights)
                logger.debug(f"[{task_id}] 切片 {i + 1} 贡献了 {len(highlights)} 个需求亮点")
        
        merged_result['highlightList'] = all_highlights
        logger.info(f"[{task_id}] 已合并 {len(all_highlights)} 个需求亮点")
        
        # 3. 合并所有切片的风险清单（riskList）
        all_risks = []
        for i, chunk_data in enumerate(parsed_results):
            risks = chunk_data.get('riskList', [])
            if risks:
                all_risks.extend(risks)
                logger.debug(f"[{task_id}] 切片 {i + 1} 贡献了 {len(risks)} 个风险项")
        
        merged_result['riskList'] = all_risks
        logger.info(f"[{task_id}] 已合并 {len(all_risks)} 个风险项")
        
        # 4. 格式化为JSON字符串
        formatted_result = json.dumps(merged_result, ensure_ascii=False, indent=2)
        
        logger.info(f"[{task_id}] 格式化完成，总长度: {len(formatted_result)} 字符")
        logger.info(f"[{task_id}] 合并统计: 基本信息来自切片1, {len(all_highlights)} 个亮点, {len(all_risks)} 个风险")
        
        return formatted_result
        
    except Exception as e:
        error_msg = f"格式化切片结果失败: {str(e)}"
        logger.error(f"[{task_id}] {error_msg}", exc_info=True)
        # 如果解析失败，返回原始格式（向后兼容）
        logger.warning(f"[{task_id}] 使用原始格式返回结果")
        formatted_parts = []
        separator = "\n\n" + "=" * 80 + "\n\n"
        for i, result in enumerate(analysis_results):
            formatted_parts.append(
                f"### 切片 {i + 1} 的分析结果\n\n{result}"
            )
        return separator.join(formatted_parts)


def _merge_results_with_llm(
        analysis_results: List[str],
        text_model: Optional[str],
        task_id: str
) -> str:
    """
    使用LLM对多个切片的分析结果进行合并和汇总

    Args:
        analysis_results: 所有切片的分析结果列表
        text_model: 文本模型名称
        task_id: 任务ID

    Returns:
        str: 合并后的分析结果（JSON格式）

    Raises:
        Exception: 当LLM调用失败时抛出
    """
    if not analysis_results:
        raise ValueError("分析结果列表为空，无法进行合并")

    # 获取模型名称
    model_name = text_model or "qwen-plus"
    logger.info(f"[{task_id}] 使用LLM合并 {len(analysis_results)} 个切片的分析结果，模型: {model_name}")

    # 获取LLM实例（启用流式调用）
    try:
        llm = get_llm(model_name, streaming=True)
    except Exception as e:
        error_msg = f"获取LLM实例失败: {str(e)}"
        logger.error(f"[{task_id}] {error_msg}")
        raise ValueError(error_msg)

    # 获取提示词
    system_prompt = _get_merge_analysis_prompt()

    # 格式化切片结果
    formatted_results = _format_chunk_results_for_merge(analysis_results, task_id)

    # 构建完整的提示词
    full_prompt = system_prompt + formatted_results

    # 构建消息
    messages = [
        SystemMessage(content=full_prompt),
        HumanMessage(content="请开始整合和汇总以上所有切片的需求分析结果，输出完整的JSON格式报告。")
    ]

    # 流式调用LLM进行合并分析
    try:
        logger.info(f"[{task_id}] 开始流式调用LLM进行结果合并分析")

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
        logger.info(f"[{task_id}] 合并分析完成，结果长度: {len(result)} 字符")
        return result

    except Exception as e:
        error_msg = f"LLM流式调用失败: {str(e)}"
        logger.error(f"[{task_id}] {error_msg}")
        raise Exception(error_msg)


def _merge_results_with_api(
    analysis_results: List[str],
    task_id: str
) -> str:
    """
    通过接口调用对多个切片的分析结果进行合并和汇总
    
    Args:
        analysis_results: 所有切片的分析结果列表
        task_id: 任务ID
        
    Returns:
        str: 合并后的分析结果（JSON格式）
        
    Raises:
        Exception: 当接口调用失败时抛出
    """
    if not analysis_results:
        raise ValueError("分析结果列表为空，无法进行合并")
    
    logger.info(f"[{task_id}] 通过接口调用合并 {len(analysis_results)} 个切片的分析结果")
    
    try:
        # 格式化切片结果
        formatted_results = _format_chunk_results_for_merge(analysis_results, task_id)
        
        # 调用 analyze_requirement_with_api，传递 chunk_type=3 表示合并分析
        result = analyze_requirement_with_api(
            document_content=formatted_results,
            task_id=task_id,
            chunk_type=3  # 3表示合并分析类型
        )
        logger.info(f"[{task_id}] 接口调用合并分析完成，结果长度: {len(result)} 字符")
        return result
    except Exception as e:
        error_msg = f"接口调用失败: {str(e)}"
        logger.error(f"[{task_id}] {error_msg}")
        raise Exception(error_msg)


def merged_result_analysis_node(state: TaskExecutionState) -> TaskExecutionState:
    """
    阶段4.1: 需求分析结果合并汇总节点
    
    功能：
    1. 获取所有切片的分析结果
    2. 使用LLM对结果进行二次整合和汇总
    3. 生成统一的、去重的需求质量分析报告
    4. 上传结果到OSS
    5. 记录处理日志
    
    Args:
        state: 任务执行状态
        
    Returns:
        TaskExecutionState: 更新后的状态
    """
    task_id = state.get('task_id', 'unknown')
    task_title = state.get('title', 'Unknown')
    created_by = state.get('created_by', 'system')
    
    logger.info(f"[{task_id}] 开始需求分析结果合并汇总: {task_title}")
    
    # 使用TaskLogContext统一管理日志
    with TaskLogContext(
        task_id, 
        ProcessType.REQUIREMENT_ANALYSIS_CHUNK_RESULTS_MERGE_ANALYSIS, 
        created_by, 
        auto_update=False
    ) as log_ctx:
        # 1. 获取所有切片的分析结果
        analysis_results = state.get('analysis_results', [])
        
        if not analysis_results:
            error_msg = "没有切片分析结果，无法进行合并汇总"
            logger.error(f"[{task_id}] {error_msg}")
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "analysis_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "需求分析结果合并汇总",
                "node_status": NodeStatus.FAILED,
                "current_node": "merged_result_analysis",
                "updated_at": datetime.now().isoformat()
            }
        
        logger.info(f"[{task_id}] 待合并的切片分析结果数量: {len(analysis_results)}")
        
        # 2. 获取分析来源配置
        analysis_source = _get_merge_analysis_source()
        logger.info(f"[{task_id}] 合并分析来源配置: {analysis_source} ({'本地LLM' if analysis_source == 1 else '接口调用'})")
        
        # 3. 根据配置选择合并分析方式
        try:
            text_model = state.get('text_model')
            
            if analysis_source == 1:
                # 使用本地LLM进行合并
                merged_result = _merge_results_with_llm(
                    analysis_results=analysis_results,
                    text_model=text_model,
                    task_id=task_id
                )
            elif analysis_source == 2:
                # 通过接口调用进行合并
                merged_result = _merge_results_with_api(
                    analysis_results=analysis_results,
                    task_id=task_id
                )
            else:
                error_msg = f"不支持的合并分析来源配置: {analysis_source}，仅支持1（本地LLM）或2（接口调用）"
                logger.error(f"[{task_id}] {error_msg}")
                log_ctx.update_failed(error_msg)
                
                return {
                    **state,
                    "analysis_status": TaskStatus.FAILED,
                    "error_message": error_msg,
                    "error_stage": "需求分析结果合并汇总",
                    "updated_at": datetime.now().isoformat()
                }
            
            logger.info(f"[{task_id}] 结果合并完成，最终结果长度: {len(merged_result)} 字符")
            
        except Exception as e:
            error_msg = f"结果合并失败: {str(e)}"
            logger.error(f"[{task_id}] {error_msg}", exc_info=True)
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "analysis_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "需求分析结果合并汇总",
                "node_status": NodeStatus.FAILED,
                "current_node": "merged_result_analysis",
                "updated_at": datetime.now().isoformat()
            }
        
        # 4. 上传合并后的结果到OSS
        try:
            oss_uploader = TaskOSSUploader(task_id, log_ctx.get_log_id())
            oss_result = oss_uploader.upload_markdown(
                content=merged_result,
                page_name="merged_requirement_analysis",
                file_prefix="requirement_analysis_merged"
            )
            
            if oss_result.get('success'):
                oss_path = oss_result.get('oss_path', '')
                logger.info(f"[{task_id}] 合并结果已上传到OSS: {oss_path}")
            else:
                logger.warning(f"[{task_id}] 合并结果上传到OSS失败: {oss_result.get('error')}")
                oss_path = ''
                
        except Exception as e:
            logger.warning(f"[{task_id}] 上传合并结果到OSS异常: {str(e)}")
            oss_path = ''
        
        # 5. 更新日志状态为成功
        detail = f"需求分析结果合并汇总完成，整合了 {len(analysis_results)} 个切片的分析结果，最终结果长度: {len(merged_result)} 字符"
        
        log_ctx.update_success(
            detail=detail,
            oss_path=oss_path
        )
        
        # 6. 返回更新后的状态
        # 将合并后的结果作为最终分析结果
        return {
            **state,
            "final_analysis_result": merged_result,
            "analysis_oss_path": oss_path,
            "analysis_status": TaskStatus.SUCCESS,
            "node_status": NodeStatus.SUCCESS,
            "current_node": "merged_result_analysis",
            "updated_at": datetime.now().isoformat()
        }

