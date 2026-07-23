import logging
import os
from typing import Iterator, Dict, Any, Optional
from langchain_openai import ChatOpenAI
from langchain_core.messages import HumanMessage, SystemMessage, AIMessage
from django.conf import settings
from utils.constant_utils import DEFAULT_LLM_TYPE, DEFAULT_TEMPERATURE
from utils.exception_utils import LLMInitializationError

# 设置日志模版
logging.basicConfig(level=logging.INFO, format='%(asctime)s - %(name)s - %(levelname)s - %(message)s')
logger = logging.getLogger(__name__)


def get_llm(llm_type, streaming=False, temperature=None, timeout=None, max_retries=None):
    """
    获取LLM实例的封装函数，提供默认值和错误处理

    Args:
        llm_type (str): LLM类型
        streaming (bool): 是否启用流式调用，默认为 False
        temperature (float): 温度参数，默认使用 DEFAULT_TEMPERATURE
        timeout (int): 超时时间（秒），默认为 1200
        max_retries (int): 最大重试次数，默认为 1

    Returns:
        ChatOpenAI: LLM实例
    """
    try:
        return initialize_llm(
            llm_type=llm_type,
            streaming=streaming,
            temperature=temperature,
            timeout=timeout,
            max_retries=max_retries
        )
    except LLMInitializationError as e:
        logger.warning(f"使用默认配置重试: {str(e)}")
        if llm_type != DEFAULT_LLM_TYPE:
            return initialize_llm(
                llm_type=DEFAULT_LLM_TYPE,
                streaming=streaming,
                temperature=temperature,
                timeout=timeout,
                max_retries=max_retries
            )
        raise  # 如果默认配置也失败，则抛出异常


def initialize_llm(llm_type, streaming=False, temperature=None, timeout=None, max_retries=None):
    """
    初始化LLM实例

    Args:
        llm_type (str): LLM类型，可选值为 'openai', 'oneapi', 'qwen', 'ollama'
        streaming (bool): 是否启用流式调用，默认为 False
        temperature (float): 温度参数，默认使用 DEFAULT_TEMPERATURE
        timeout (int): 超时时间（秒），默认为 1200
        max_retries (int): 最大重试次数，默认为 1

    Returns:
        ChatOpenAI: 初始化后的LLM实例

    Raises:
        LLMInitializationError: 当LLM初始化失败时抛出
    """
    try:
        # 获取模型配置
        model_cfg = getattr(settings, "LLM_MODEL_CONFIGS", None)
        if not isinstance(model_cfg, dict) or not model_cfg:
            error_msg = "模型未配置: settings.LLM_MODEL_CONFIGS 必须为非空字典"
            logger.error(error_msg)
            raise ValueError(error_msg)

        base_url = model_cfg.get("base_url")
        api_key = model_cfg.get("api_key")

        # 设置默认值
        if temperature is None:
            temperature = DEFAULT_TEMPERATURE
        if timeout is None:
            timeout = 1200
        if max_retries is None:
            max_retries = 1

        # 创建LLM实例
        llm = ChatOpenAI(
            base_url=base_url,
            api_key=api_key,
            model=llm_type,
            temperature=temperature,
            timeout=timeout,
            max_retries=max_retries,
            streaming=streaming  # 启用或禁用流式调用
        )

        streaming_status = "流式" if streaming else "非流式"
        logger.info(f"成功初始化 {llm_type} LLM ({streaming_status}模式)")
        return llm

    except ValueError as ve:
        logger.error(f"LLM配置错误: {str(ve)}")
        raise LLMInitializationError(f"LLM配置错误: {str(ve)}")
    except Exception as e:
        logger.error(f"初始化LLM失败: {str(e)}")
        raise LLMInitializationError(f"初始化LLM失败: {str(e)}")


def stream_llm_response(llm: ChatOpenAI, messages: list, **kwargs) -> Iterator[str]:
    """
    流式调用LLM并返回响应迭代器

    Args:
        llm (ChatOpenAI): LLM实例（需要启用streaming=True）
        messages (list): 消息列表，可以是字符串列表或LangChain消息对象列表
        **kwargs: 传递给LLM的额外参数

    Yields:
        str: 流式响应的文本片段

    Example:
        >>> llm = get_llm("gpt-4", streaming=True)
        >>> messages = [{"role": "user", "content": "你好"}]
        >>> for chunk in stream_llm_response(llm, messages):
        ...     print(chunk, end="", flush=True)
    """
    try:
        # 转换消息格式
        formatted_messages = _format_messages(messages)

        # 流式调用
        for chunk in llm.stream(formatted_messages, **kwargs):
            if hasattr(chunk, 'content'):
                yield chunk.content
            else:
                yield str(chunk)

    except Exception as e:
        logger.error(f"流式调用LLM失败: {str(e)}")
        raise


def invoke_llm(llm: ChatOpenAI, messages: list, **kwargs) -> str:
    """
    非流式调用LLM并返回完整响应

    Args:
        llm (ChatOpenAI): LLM实例
        messages (list): 消息列表，可以是字符串列表或LangChain消息对象列表
        **kwargs: 传递给LLM的额外参数

    Returns:
        str: LLM的完整响应文本

    Example:
        >>> llm = get_llm("gpt-4")
        >>> messages = [{"role": "user", "content": "你好"}]
        >>> response = invoke_llm(llm, messages)
        >>> print(response)
    """
    try:
        # 转换消息格式
        formatted_messages = _format_messages(messages)

        # 调用LLM
        response = llm.invoke(formatted_messages, **kwargs)

        if hasattr(response, 'content'):
            return response.content
        return str(response)

    except Exception as e:
        logger.error(f"调用LLM失败: {str(e)}")
        raise


def _format_messages(messages: list) -> list:
    """
    格式化消息为LangChain消息对象

    Args:
        messages (list): 消息列表，支持以下格式：
            - 字符串列表: ["user message"]
            - 字典列表: [{"role": "user", "content": "message"}]
            - LangChain消息对象列表: [HumanMessage(content="message")]

    Returns:
        list: LangChain消息对象列表
    """
    formatted = []

    for msg in messages:
        # 如果已经是LangChain消息对象
        if isinstance(msg, (HumanMessage, SystemMessage, AIMessage)):
            formatted.append(msg)
        # 如果是字典格式
        elif isinstance(msg, dict):
            role = msg.get("role", "user").lower()
            content = msg.get("content", "")

            if role == "system":
                formatted.append(SystemMessage(content=content))
            elif role == "assistant" or role == "ai":
                formatted.append(AIMessage(content=content))
            else:  # user or human
                formatted.append(HumanMessage(content=content))
        # 如果是字符串，默认作为用户消息
        elif isinstance(msg, str):
            formatted.append(HumanMessage(content=msg))
        else:
            logger.warning(f"未知的消息格式: {type(msg)}, 将作为字符串处理")
            formatted.append(HumanMessage(content=str(msg)))

    return formatted


async def astream_llm_response(llm: ChatOpenAI, messages: list, **kwargs) -> Iterator[str]:
    """
    异步流式调用LLM并返回响应迭代器

    Args:
        llm (ChatOpenAI): LLM实例（需要启用streaming=True）
        messages (list): 消息列表
        **kwargs: 传递给LLM的额外参数

    Yields:
        str: 流式响应的文本片段

    Example:
        >>> llm = get_llm("gpt-4", streaming=True)
        >>> messages = [{"role": "user", "content": "你好"}]
        >>> async for chunk in astream_llm_response(llm, messages):
        ...     print(chunk, end="", flush=True)
    """
    try:
        # 转换消息格式
        formatted_messages = _format_messages(messages)

        # 异步流式调用
        async for chunk in llm.astream(formatted_messages, **kwargs):
            if hasattr(chunk, 'content'):
                yield chunk.content
            else:
                yield str(chunk)

    except Exception as e:
        logger.error(f"异步流式调用LLM失败: {str(e)}")
        raise


async def ainvoke_llm(llm: ChatOpenAI, messages: list, **kwargs) -> str:
    """
    异步非流式调用LLM并返回完整响应

    Args:
        llm (ChatOpenAI): LLM实例
        messages (list): 消息列表
        **kwargs: 传递给LLM的额外参数

    Returns:
        str: LLM的完整响应文本

    Example:
        >>> llm = get_llm("gpt-4")
        >>> messages = [{"role": "user", "content": "你好"}]
        >>> response = await ainvoke_llm(llm, messages)
        >>> print(response)
    """
    try:
        # 转换消息格式
        formatted_messages = _format_messages(messages)

        # 异步调用LLM
        response = await llm.ainvoke(formatted_messages, **kwargs)

        if hasattr(response, 'content'):
            return response.content
        return str(response)

    except Exception as e:
        logger.error(f"异步调用LLM失败: {str(e)}")
        raise
