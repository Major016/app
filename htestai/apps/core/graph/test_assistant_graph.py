# -*- coding: utf-8 -*-
"""
"""

from operator import add
from typing import TypedDict, Annotated, Dict, Any, List, Union
import logging
from langchain_core.messages import AnyMessage, HumanMessage, SystemMessage, AIMessage
from langchain_openai import ChatOpenAI
from langgraph.checkpoint.memory import InMemorySaver
from langgraph.config import get_stream_writer
from langgraph.constants import START, END
from langgraph.graph import StateGraph

from django.conf import settings
from apps.core.prompt.test_assistant_prompt import (testcase_generate_node_prompt, requirement_analysis_node_prompt,
                                                    qa_prompt)
from utils.langgraph_utils import is_image_file, process_image_attachment, is_text_file, process_text_attachment

# 设置日志记录器
logger = logging.getLogger(__name__)

# LLM客户端缓存
_llm_cache = {}


def _get_llm_from_state(state: "State") -> ChatOpenAI:
    """
    根据 `state.runtime` 中的配置构造并返回 LLM 客户端。
    使用缓存机制避免重复创建客户端实例。

    Args:
        state: 包含runtime配置的状态对象

    Returns:
        ChatOpenAI: 配置好的LLM客户端

    Raises:
        ValueError: 当缺少必要的模型名称或全局配置无效时抛出。
    """
    runtime = state.get("runtime", {})
    model_name = runtime.get("model")

    if not model_name:
        error_msg = "缺少模型名称: runtime.model 不能为空"
        logger.error(error_msg)
        raise ValueError(error_msg)

    # 检查缓存
    cache_key = f"{model_name}_{hash(str(runtime))}"
    if cache_key in _llm_cache:
        logger.debug(f"使用缓存的LLM客户端: {model_name}")
        return _llm_cache[cache_key]

    # 获取模型配置
    model_cfg = getattr(settings, "LLM_MODEL_CONFIGS", None)
    if not isinstance(model_cfg, dict) or not model_cfg:
        error_msg = "模型未配置: settings.LLM_MODEL_CONFIGS 必须为非空字典"
        logger.error(error_msg)
        raise ValueError(error_msg)

    base_url = model_cfg.get("base_url")
    api_key = model_cfg.get("api_key")

    if not base_url or not api_key:
        error_msg = "模型未配置: base_url 或 api_key 缺失"
        logger.error(error_msg)
        raise ValueError(error_msg)

    try:
        llm_client = ChatOpenAI(
            base_url=base_url,
            api_key=api_key,
            model=model_name,
            temperature=0.1,  # 添加温度参数以获得更稳定的输出
        )

        # 缓存客户端
        _llm_cache[cache_key] = llm_client
        logger.info(f"创建新的LLM客户端: {model_name}")

        return llm_client

    except Exception as e:
        error_msg = f"创建LLM客户端失败: {str(e)}"
        logger.error(error_msg)
        raise ValueError(error_msg)


def _build_attachments_context(state: "State", max_chars: int = 8000) -> Union[str, List[Dict[str, Any]]]:
    """
    将运行时传入的附件列表构造成适合模型处理的多模态上下文。

    Args:
        state: 包含runtime配置的状态对象
        max_chars: 文本内容的最大字符数限制，默认8000

    Returns:
        Union[str, List[Dict]]: 如果是纯文本附件返回字符串，如果包含图片返回结构化数据
    """
    runtime = state.get("runtime", {})
    attachments = runtime.get("attachments", [])

    if not attachments:
        logger.debug("没有附件需要处理")
        return ""

    logger.info(f"处理 {len(attachments)} 个附件")

    processed_attachments = []
    text_parts = []
    total_chars = 0
    has_images = False

    for idx, att in enumerate(attachments, start=1):
        file_name = att.get("file_name") or att.get("file_key") or f"附件{idx}"

        # 判断文件类型并分别处理
        if is_image_file(file_name):
            has_images = True
            processed_att = process_image_attachment(att, idx)
            if processed_att and (processed_att["data"] or processed_att["url"]):
                processed_attachments.append(processed_att)
                logger.info(f"处理图片附件: {file_name} ({', '.join(processed_att.get('processing_info', []))})")
            else:
                logger.warning(f"图片附件 {file_name} 处理失败，将作为文本处理")
                # 如果图片处理失败，尝试作为文本处理
                text_parts.append(
                    f"[{idx}] 文件: {file_name} ({att.get('file_type', '')})\n内容: 图片处理失败，无法显示")

        elif is_text_file(file_name) or att.get("content") or att.get("base64"):
            processed_att = process_text_attachment(att, idx)
            if processed_att["content"]:
                # 检查文本长度限制
                content = processed_att["content"]
                if total_chars + len(content) > max_chars:
                    remaining_chars = max_chars - total_chars
                    if remaining_chars > 100:
                        content = content[:remaining_chars - 50] + "\n[内容已截断]"
                    else:
                        break

                text_parts.append(f"[{idx}] 文件: {file_name} ({processed_att['file_type']})\n内容:\n{content}")
                total_chars += len(content)
                logger.info(f"处理文本附件: {file_name}")
        else:
            # 未知类型，尝试作为文本处理
            base64_content = (att.get("base64") or "").strip()
            if base64_content:
                if total_chars + len(base64_content) > max_chars:
                    remaining_chars = max_chars - total_chars
                    if remaining_chars > 100:
                        base64_content = base64_content[:remaining_chars - 50] + "\n[内容已截断]"
                    else:
                        break

                text_parts.append(f"[{idx}] 文件: {file_name} ({att.get('file_type', '')})\n内容:\n{base64_content}")
                total_chars += len(base64_content)
            else:
                text_parts.append(f"[{idx}] 文件: {file_name} ({att.get('file_type', '')})\n内容: 暂无可读内容")

    # 如果有图片，返回结构化数据
    if has_images:
        result = {
            "type": "multimodal",
            "text_content": "\n\n".join(text_parts) if text_parts else "",
            "images": processed_attachments,
            "summary": f"包含 {len(processed_attachments)} 个图片和 {len(text_parts)} 个文本附件"
        }
        logger.info(f"构建多模态附件上下文: {result['summary']}")
        return result

    # 纯文本附件，返回字符串
    if not text_parts:
        logger.warning("所有附件内容都被截断或为空")
        return ""

    full_text = "\n\n".join(text_parts)

    # 添加统一前缀
    prefix = (
        "以下是用户上传的附件内容，可能包含需求、界面字段、规则或其他上下文。"
        "在回答、需求分析节点、生成用例时，请参考这些附件内容：\n\n"
    )

    result = prefix + full_text

    # 最终长度检查
    if len(result) > max_chars:
        result = result[:max_chars - 50] + "\n\n[附件内容已截断]"
        logger.warning(f"附件上下文被截断到 {max_chars} 字符")

    logger.debug(f"构建文本附件上下文完成，总长度: {len(result)} 字符")
    return result


def _call_llm_with_prompt(state: "State", system_prompt: str, node_name: str) -> str:
    """
    通用的LLM调用函数，支持多模态输入，减少重复代码。

    Args:
        state: 状态对象
        system_prompt: 系统提示词
        node_name: 节点名称，用于日志记录

    Returns:
        str: LLM的响应内容

    Raises:
        Exception: 当LLM调用失败时抛出
    """
    try:
        llm = _get_llm_from_state(state)
        attachments_ctx = _build_attachments_context(state)

        # 构建消息列表
        prompts = [SystemMessage(content=system_prompt)]

        # 处理附件内容
        if attachments_ctx:
            if isinstance(attachments_ctx, dict) and attachments_ctx.get("type") == "multimodal":
                # 多模态内容（包含图片）
                logger.info(f"{node_name}: 处理多模态附件，包含 {len(attachments_ctx['images'])} 个图片")

                # 添加文本内容
                if attachments_ctx.get("text_content"):
                    prompts.append(HumanMessage(content=attachments_ctx["text_content"]))

                # 为每个图片创建单独的消息
                for img_info in attachments_ctx["images"]:
                    if img_info.get("data"):
                        # 使用base64数据
                        image_message = HumanMessage(
                            content=[
                                {
                                    "type": "text",
                                    "text": f"图片: {img_info['file_name']}"
                                },
                                {
                                    "type": "image_url",
                                    "image_url": {
                                        "url": f"data:{img_info['mime_type']};base64,{img_info['data']}"
                                    }
                                }
                            ]
                        )
                        prompts.append(image_message)
                    elif img_info.get("url"):
                        # 使用URL（如果模型支持）
                        image_message = HumanMessage(
                            content=[
                                {
                                    "type": "text",
                                    "text": f"图片: {img_info['file_name']}"
                                },
                                {
                                    "type": "image_url",
                                    "image_url": {
                                        "url": img_info["url"]
                                    }
                                }
                            ]
                        )
                        prompts.append(image_message)
            else:
                # 纯文本内容
                prompts.append(HumanMessage(content=attachments_ctx))

        # 获取用户输入内容 - 使用完整的对话历史
        if state["messages"]:
            # 构建完整的对话历史上下文
            conversation_context = []
            for i, msg in enumerate(state["messages"]):
                if hasattr(msg, "content"):
                    if hasattr(msg, "type") and msg.type == "human":
                        conversation_context.append(f"用户: {msg.content}")
                    elif hasattr(msg, "type") and msg.type == "ai":
                        conversation_context.append(f"助手: {msg.content}")
                    else:
                        # 默认作为用户消息处理
                        conversation_context.append(f"用户: {msg.content}")
                else:
                    conversation_context.append(f"用户: {str(msg)}")

            # 将完整对话历史作为用户输入
            full_conversation = "\n".join(conversation_context)
            prompts.append(HumanMessage(content=full_conversation))

            logger.info(f"{node_name}: 构建对话历史，共 {len(conversation_context)} 条消息")

        logger.info(f"{node_name}: 开始调用LLM，消息数量: {len(prompts)}")

        # 调用LLM
        resp = llm.invoke(prompts)

        logger.info(f"{node_name}: LLM调用成功，响应长度: {len(resp.content)}")
        return resp.content

    except Exception as exc:
        error_msg = f"{node_name} 调用失败: {str(exc)}"
        logger.error(error_msg)
        raise


# =============================================================================
# State 定义
# =============================================================================
class State(TypedDict):
    messages: Annotated[list[AnyMessage], add]
    type: str
    runtime: Dict[str, Any]


# =============================================================================
# 节点定义
# =============================================================================
def supervisor_node(state: State) -> State:
    """路由决策节点：根据 `runtime.chat_type` 判定业务分支。"""
    writer = get_stream_writer()
    writer({"node": ">>>>supervisor_node"})

    chat_type = state.get("runtime", {}).get("chat_type", "chat")
    mapping = {
        "chat": "qa",
        "rule": "requirement_analysis",
        "case": "testcase_generate",
    }
    resolved_type = mapping.get(chat_type, "other")

    return {
        "type": resolved_type,
        "messages": state["messages"],
        "runtime": state["runtime"],
    }


def testcase_generate_node(state: State) -> State:
    writer = get_stream_writer()
    writer({"node": ">>>>testcase_generate_node"})

    result_content = _call_llm_with_prompt(state, testcase_generate_node_prompt, "testcase_generate_node")
    writer({"testcase_generate_result": result_content})

    return {
        "messages": [AIMessage(content=result_content, name="testcase_generate")],
        "type": "testcase_generate",
        "runtime": state["runtime"],
    }


def requirement_analysis_node(state: State) -> State:
    writer = get_stream_writer()
    writer({"node": ">>>>requirement_analysis_node"})

    result_content = _call_llm_with_prompt(state, requirement_analysis_node_prompt, "requirement_analysis_node")
    writer({"requirement_analysis_result": result_content})

    return {
        "messages": [AIMessage(content=result_content, name="requirement_analysis")],
        "type": "requirement_analysis",
        "runtime": state["runtime"],
    }


def qa_node(state: State) -> State:
    writer = get_stream_writer()
    writer({"node": ">>>>qa_node"})

    result_content = _call_llm_with_prompt(state, qa_prompt, "qa_node")
    writer({"qa_result": result_content})

    return {
        "messages": [AIMessage(content=result_content, name="qa")],
        "type": "qa",
        "runtime": state["runtime"],
    }


def other_node(state: State) -> State:
    logger.warning("进入兜底节点，无法识别用户请求类型")
    writer = get_stream_writer()
    writer({"node": ">>>>other_node"})

    return {
        "messages": [AIMessage(content="我暂时无法回答该问题", name="other")],
        "type": "other",
        "runtime": state["runtime"],
    }


def routing_function(state: State) -> str:
    """根据 state.type 路由到具体的业务节点或结束。"""
    node_type = state.get("type", "unknown")
    logger.debug(f"路由决策: {node_type}")

    writer = get_stream_writer()
    writer({"node": ">>>>routing_function", "type": node_type})

    routing_map = {
        "testcase_generate": "testcase_generate_node",
        "qa": "qa_node",
        "requirement_analysis": "requirement_analysis_node",
        "other": "other_node",
        END: END,
    }

    return routing_map.get(node_type, "other_node")


# =============================================================================
# Graph 构建和配置
# =============================================================================
def create_test_assistant_graph():
    builder = StateGraph(State)

    # 节点
    builder.add_node("supervisor_node", supervisor_node)
    builder.add_node("testcase_generate_node", testcase_generate_node)
    builder.add_node("requirement_analysis_node", requirement_analysis_node)
    builder.add_node("qa_node", qa_node)
    builder.add_node("other_node", other_node)

    # 起点
    builder.add_edge(START, "supervisor_node")

    # 路由逻辑
    builder.add_conditional_edges(
        "supervisor_node",
        routing_function,
        [
            "testcase_generate_node",
            "qa_node",
            "requirement_analysis_node",
            "other_node",
            END,
        ],
    )

    # 编译
    checkpointer = InMemorySaver()
    return builder.compile(checkpointer=checkpointer)


# 创建全局 Graph
graph = create_test_assistant_graph()
