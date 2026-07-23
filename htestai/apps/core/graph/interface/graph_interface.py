from typing import Iterable, Tuple, Any, List, Optional, Union
import logging

from langchain_core.messages import HumanMessage

# 设置日志记录器
logger = logging.getLogger(__name__)


def stream_test_assistant_flow(
        *,
        model: str,
        chat_type: str,
        session_id: str,
        attachments: Optional[List[str]],
        current_env: str,
        content: str,
        stream_mode: Optional[Union[str, List[str], Tuple[str, ...]]] = ("messages", "updates"),
) -> Iterable[Tuple[str, Any]]:
    """
    统一封装"测试助手"LangGraph 的流式调用接口。
    """
    from apps.core.graph.test_assistant_graph import graph

    # 参数校验
    if not isinstance(model, str) or not model:
        raise ValueError("model 必须为非空字符串")
    if not isinstance(chat_type, str) or not chat_type:
        raise ValueError("chat_type 必须为非空字符串")
    if not content or not isinstance(content, str):
        raise ValueError("content 不能为空")

    if attachments is not None and not isinstance(attachments, list):
        raise TypeError("attachments 必须为列表或 None")

    # 标准化 stream_mode
    if stream_mode is None:
        normalized_stream_mode: List[str] = ["messages", "updates"]
    elif isinstance(stream_mode, (list, tuple)):
        normalized_stream_mode = list(stream_mode)
    elif isinstance(stream_mode, str):
        normalized_stream_mode = [stream_mode]
    else:
        raise TypeError("stream_mode 类型不支持，应为 str/list/tuple/None")

    config = {"configurable": {"thread_id": session_id}}

    # 初始化 state（不用手动拼接历史消息，Graph 会自动追加）
    initial_state = {
        "messages": [HumanMessage(content=content)],
        "runtime": {
            "chat_type": chat_type,
            "model": model,
            "attachments": attachments or [],
            "current_env": current_env,  # ✅ 修正拼写
        }
    }

    return graph.stream(initial_state, config, stream_mode=normalized_stream_mode)
