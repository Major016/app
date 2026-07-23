import json
from django.http import StreamingHttpResponse
from rest_framework.decorators import api_view
from apps.core.chat_completions.shuhe_llmgateway_open_ai import agent
from apps.models.chat_conversation_session_model import ChatConversationSession
from apps.models.chat_conversation_message_model import ChatConversationMessage
from utils.llm_chunk_utils import chunk_to_event_stream
from utils.logger_utils import get_logger

# 获取日志记录器
logger = get_logger('chat_generate_testcase')


@api_view(['POST'])
def test_case_graph_agent_generate(request):
    """
    测试用例图生成接口
    
    功能说明:
    - 接收用户请求，生成测试用例
    - 使用流式响应返回AI生成的内容
    - 保存对话会话和消息记录
    
    Args:
        request: Django请求对象，包含JSON格式的请求数据
        
    Returns:
        StreamingHttpResponse: 流式响应，使用SSE格式返回AI生成的内容
        
    Raises:
        json.JSONDecodeError: JSON解析错误时使用默认值
        Exception: 其他异常会被记录并重新抛出
    """
    # 解析请求数据
    request_data = _parse_request_data(request)
    logger.debug(f"解析的请求数据: {request_data}")

    def stream_generator():
        """流式响应生成器"""
        try:
            # 用于收集完整的AI生成内容
            full_content = ""

            # 构建消息格式
            message = {"role": "user", "content": request_data['content']}
            logger.debug(f"构建的消息: {message}")

            # 调用agent.stream生成测试用例
            logger.info("开始调用AI agent生成测试用例")
            for kind, data in agent.stream({"messages": [message]}, stream_mode=["messages", "updates"]):
                logger.debug(f"收到流数据 - kind: {kind}, data: {data}")

                if kind == "messages":
                    # 处理消息块数据
                    message_chunk, metadata = data
                    yield chunk_to_event_stream(message_chunk, metadata)

                elif kind == "updates":
                    # 处理更新数据，收集完整内容
                    agent_data = data.get("agent", {})
                    messages = agent_data.get("messages", [])

                    for mes in messages:
                        full_content += mes.content

            logger.info(f"AI生成完成，内容长度: {len(full_content)}")

            # 保存对话记录
            _save_conversation_records(request_data, full_content)

            # 添加结束标记
            yield "data: [DONE]\n\n"

        except Exception as e:
            logger.error(f"流式生成过程中发生错误: {str(e)}", exc_info=True)
            # 返回错误信息
            error_response = {
                "error": "生成过程中发生错误",
                "message": str(e)
            }
            yield f"data: {json.dumps(error_response, ensure_ascii=False)}\n\n"
            yield "data: [DONE]\n\n"

    # 返回流式响应，使用SSE格式
    return StreamingHttpResponse(streaming_content=stream_generator(), content_type="text/event-stream")


def _parse_request_data(request):
    """
    解析请求数据
    
    Args:
        request: Django请求对象
        
    Returns:
        dict: 解析后的请求数据字典
        
    Raises:
        json.JSONDecodeError: JSON解析错误时使用默认值
    """
    try:
        request_data = json.loads(request.body)
        message = request_data.get('message', {})

        parsed_data = {
            'content': message.get('content', ''),
            'creator': message.get('creator', 'system'),
            'role': message.get('role', 'user'),
            'user_id': request_data.get('user_id', 'system'),
            'chat_type': request_data.get('chatType', ''),
            'session_id': request_data.get('curSessionId')
        }

        logger.info(f"成功解析请求数据: {parsed_data}")
        return parsed_data

    except json.JSONDecodeError as e:
        logger.warning(f"JSON解析错误: {e}，使用默认值")
        # 使用默认值
        return {
            'content': "帮我写一个测试用例！",
            'creator': "system",
            'role': "user",
            'user_id': "system",
            'chat_type': "",
            'session_id': None
        }


def _save_conversation_records(request_data, full_content):
    """
    保存对话记录到数据库
    
    Args:
        request_data: 请求数据字典
        full_content: AI生成的完整内容
    """
    try:
        # 确定会话ID
        session = None
        session_id = request_data.get('session_id')
        if session_id:
            session = ChatConversationSession.objects.filter(id=session_id).first()
        if session is None:
            session = ChatConversationSession.objects.create(
                user_id=request_data.get('user_id', ''),
                user_name=request_data.get('user_id', ''),
                created_by=request_data.get('creator', ''),
                updated_by=request_data.get('creator', ''),
            )
            logger.info(f"创建新会话，ID: {session.id}")
        else:
            logger.debug(f"使用现有会话，ID: {session.id}")

        # 保存用户输入消息
        user_message = ChatConversationMessage.objects.create(
            session_id=session.id,
            role='user',
            content=request_data['content'],
            chat_type=request_data.get('chat_type', ''),
            created_by=request_data['creator'],
            updated_by=request_data['creator']
        )
        logger.debug(f"保存用户消息，ID: {user_message.id}")

        # 保存AI回复消息
        ai_message = ChatConversationMessage.objects.create(
            session_id=session.id,
            role='assistant',
            content=full_content,
            chat_type=request_data.get('chat_type', ''),
            created_by=request_data['creator'],
            updated_by=request_data['creator']
        )
        logger.debug(f"保存AI消息，ID: {ai_message.id}")

    except Exception as e:
        logger.error(f"保存对话记录时发生错误: {str(e)}", exc_info=True)
        # 不抛出异常，避免影响流式响应
