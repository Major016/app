import json
import uuid
from json import JSONDecodeError
from django.http import StreamingHttpResponse
from rest_framework.decorators import api_view
from rest_framework.response import Response
from rest_framework import status
from apps.core.graph.interface.graph_interface import stream_test_assistant_flow
from apps.models.chat_conversation_session_model import ChatConversationSession
from apps.models.chat_conversation_message_model import ChatConversationMessage
from apps.serializers.chat_conversation_session_serializer import ChatConversationSessionSerializer
from apps.serializers.chat_conversation_message_serializer import ChatConversationMessageSerializer
from utils.llm_chunk_utils import chunk_to_event_stream, chunk_to_event_stream_done
from utils.logger_utils import log_api_request, log_info, log_error, get_logger
from apps.models.chat_conversation_attachment_model import ChatConversationAttachment
from utils.oss_utils import download_file_from_oss

# 获取日志记录器
logger = get_logger('chat_test_assistant')


@api_view(['POST'])
@log_api_request
def user_conversation_with_messages(request):
    """
    根据user_id返回该用户最新一条会话及其消息列表
    """
    try:
        user_id = request.data.get('user_id')
        if not user_id:
            log_error("user_id不能为空")
            return Response({'detail': 'user_id不能为空'}, status=status.HTTP_400_BAD_REQUEST)

        # 查询该用户最新一条未删除的会话
        session = ChatConversationSession.objects.filter(user_id=user_id, is_del=0).order_by('-created_at').first()

        if not session:
            log_info(f"用户 {user_id} 没有找到会话")
            return Response({}, status=status.HTTP_200_OK)

        session_data = ChatConversationSessionSerializer(session).data

        # 查询该会话下最近20条消息
        messages = ChatConversationMessage.objects.filter(session_id=session.id).order_by('-created_at')[
                   :20]

        if not messages:
            log_info(f"会话 {session.id} 没有找到消息")
            return Response(session_data, status=status.HTTP_200_OK)

        message_list = ChatConversationMessageSerializer(list(messages)[::-1], many=True).data
        session_data['message_list'] = message_list

        log_info(f"成功返回用户 {user_id} 的会话数据，包含 {len(message_list)} 条消息")
        return Response(session_data, status=status.HTTP_200_OK)

    except Exception as e:
        log_error(f"获取用户会话时发生异常: {str(e)}")
        return Response({'detail': '服务器内部错误'}, status=status.HTTP_500_INTERNAL_SERVER_ERROR)


@api_view(['POST'])
@log_api_request
def test_assistant_graph_stream(request):
    """
    测试助手 Graph 流式接口（SSE）。

    - 解析请求体并进行必要的参数校验
    - 使用 `stream_test_assistant_flow` 进行流式推理
    - 统一输出 Server-Sent Events
    """
    request_data = _parse_test_assistant_request_data(request)
    logger.debug(f"解析的请求数据: {request_data}")

    # 前置校验（在进入流式生成前尽早失败）
    if not request_data.get('content'):
        return Response({'detail': 'content不能为空'}, status=status.HTTP_400_BAD_REQUEST)
    if not request_data.get('model_name'):
        return Response({'detail': 'model不能为空'}, status=status.HTTP_400_BAD_REQUEST)
    if not request_data.get('chat_type'):
        return Response({'detail': 'chatType不能为空'}, status=status.HTTP_400_BAD_REQUEST)
    # 根据attachments的ID，从ChatConversationAttachment获取file_url,然后从oss下载流给到大模型，然后进行推理
    attachments_data = []
    if request_data.get('attachments') and isinstance(request_data.get('attachments'), list) and len(
            request_data.get('attachments')) > 0:
        attachments_data = _get_oss_file_list(request_data.get('attachments'))
    message_key = request_data['message_key']

    def stream_generator():
        """SSE 流式响应生成器。"""
        try:
            result = ""
            for event, data in stream_test_assistant_flow(model=request_data['model_name'],
                                                          chat_type=request_data['chat_type'],
                                                          session_id=request_data['session_id'],
                                                          attachments=attachments_data,
                                                          current_env=request_data['curren_env'],
                                                          content=request_data['content'],
                                                          stream_mode="messages"):
                if event == "messages":
                    message_chunk, metadata = data
                    if metadata.get("checkpoint_ns") is not None:
                        result += message_chunk.content
                        yield chunk_to_event_stream(message_key, message_chunk, metadata)
            # 保存对话记录
            _save_conversation_records(request_data, result)

            # 结束标记
            yield chunk_to_event_stream_done(message_key)

        except Exception as e:
            logger.error(f"流式生成过程中发生错误: {str(e)}", exc_info=True)
            error_response = {"error": "生成过程中发生错误", "message": str(e)}
            yield f"data: {json.dumps(error_response, ensure_ascii=False)}\n\n"
            yield chunk_to_event_stream_done(message_key)

    return StreamingHttpResponse(streaming_content=stream_generator(), content_type="text/event-stream")


def _get_oss_file_list(attachments):
    """
    根据附件ID列表，查询附件记录，提取在OSS上的文件key，并下载为base64。

    Args:
        attachments: 附件ID列表（list[int|str]）

    Returns:
        list[dict]: 每个元素包含 {id, file_name, file_type, file_key, base64}
    """
    try:
        if not isinstance(attachments, list) or not attachments:
            return []

        # 规范化ID列表为整数
        def _to_int(x):
            try:
                return int(x)
            except Exception:
                return None

        id_list = [i for i in (_to_int(a) for a in attachments) if i is not None]
        if not id_list:
            return []

        records = ChatConversationAttachment.objects.filter(id__in=id_list, is_del=0)
        result = []
        for rec in records:
            # file_url 是 FileField，可能带相对路径，取其 name 作为 OSS key
            file_key = (rec.file_url.name if hasattr(rec.file_url, 'name') else str(rec.file_url)).lstrip('/')
            if not file_key:
                continue
            dl = download_file_from_oss(file_key)
            if not dl.get('success'):
                logger.warning(f"附件下载失败 id={rec.id}, key={file_key}, err={dl.get('error')}")
                continue
            result.append({
                'id': rec.id,
                'file_name': rec.file_name,
                'file_type': rec.file_type,
                'file_key': f"/{file_key}",
                'base64': dl.get('base64', ''),
                'parsed_content': rec.parsed_content or '',
            })
        logger.info(f"已加载附件共 {len(result)} 个")
        return result
    except Exception as e:
        logger.error(f"加载附件并下载OSS文件失败: {str(e)}", exc_info=True)
        return []


def _parse_test_assistant_request_data(request):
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
            'user_id': request_data.get('userId', 'system'),
            'user_name': request_data.get('userName', 'system'),
            'model_name': request_data.get('model', 'default'),
            'chat_type': request_data.get('chatType', 'default'),
            'session_id': request_data.get('curSessionId', ''),
            'attachments': request_data.get('attachmentIds', []),
            'curren_env': request_data.get('currenEnv', ''),
            'message_key': request_data.get('messageKey', uuid.uuid4()),
        }

        logger.info(f"成功解析请求数据: {parsed_data}")
        return parsed_data

    except JSONDecodeError as e:
        logger.warning(f"JSON解析错误: {e}，使用默认值")
        # 使用默认值
        return {
            'content': "帮我写一个测试用例！",
            'creator': "system",
            'role': "user",
            'user_id': "system",
            'user_name': "system",
            'model_name': "default",
            'chat_type': "default",
            'session_id': "",
            'attachments': [],
            'curren_env': "",
            'message_key': uuid.uuid4(),
        }


def _save_conversation_records(request_data, full_content):
    """
    保存对话记录到数据库

    Args:
        request_data: 请求数据字典
        full_content: AI生成的完整内容
    """
    try:
        user_name = request_data.get('user_name', '')
        session_id = request_data.get('session_id')
        message_key = request_data.get('message_key')

        if session_id is None:
            logger.info(f"现有会话ID为None")

        # 保存用户输入消息（仅当有内容）
        user_content = request_data.get('content')
        if user_content:
            user_message = ChatConversationMessage.objects.create(
                session_id=session_id,
                role='user',
                content=user_content,
                message_key=message_key,
                chat_type=request_data.get('chat_type', ''),
                created_by=user_name,
                updated_by=user_name,
            )
            logger.debug(f"保存用户消息，ID: {user_message.id}")

        # 保存AI回复消息（允许空字符串，但避免None）
        ai_message = ChatConversationMessage.objects.create(
            session_id=session_id,
            role='assistant',
            message_key=message_key,
            content=full_content or '',
            chat_type=request_data.get('chat_type', ''),
            created_by=user_name,
            updated_by=user_name,
        )
        logger.debug(f"保存AI消息，ID: {ai_message.id}")

    except Exception as e:
        logger.error(f"保存对话记录时发生错误: {str(e)}", exc_info=True)
        # 不抛出异常，避免影响流式响应
