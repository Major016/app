from django_filters.rest_framework import DjangoFilterBackend
from rest_framework import viewsets, filters, status
from rest_framework.decorators import permission_classes, authentication_classes
from rest_framework.pagination import PageNumberPagination
from rest_framework.parsers import FormParser, MultiPartParser
from rest_framework.permissions import AllowAny
from rest_framework.response import Response
from rest_framework.views import APIView

from apps.filters.chat_conversation_attachment_filter import ChatConversationAttachmentFilter
from apps.models.chat_conversation_attachment_model import ChatConversationAttachment
from apps.serializers.chat_conversation_attachment_serializer import ChatConversationAttachmentSerializer


class ChatConversationAttachmentViewSet(viewsets.ModelViewSet):
    """
    对话附件记录表的增删改查接口
    
    提供完整的CRUD操作，包括创建、读取、更新、删除附件记录。
    支持高级过滤、排序和分页功能。
    
    功能特性:
    - 支持过滤：conversation_id, file_name, file_type, is_del, created_at, updated_at
    - 支持排序：created_at, updated_at, conversation_id, file_name
    - 支持分页：默认每页10条记录
    - 软删除：删除操作实际设置is_del=1
    - 自动审计：自动设置创建人和更新人
    - 文件管理：支持多种文件类型和解析内容
    """

    # 基础配置
    queryset = ChatConversationAttachment.objects.all()  # 查询集
    serializer_class = ChatConversationAttachmentSerializer  # 序列化器类
    filter_backends = [DjangoFilterBackend, filters.OrderingFilter]  # 过滤后端
    filterset_class = ChatConversationAttachmentFilter  # 过滤器类
    ordering_fields = ['created_at', 'updated_at', 'message_id', 'file_name']  # 可排序字段
    ordering = ['-created_at']  # 默认排序：按创建时间倒序
    pagination_class = PageNumberPagination  # 分页类

    def get_queryset(self):
        """
        获取查询集，默认只显示未删除的记录
        
        Returns:
            QuerySet: 过滤后的查询集，只包含is_del=0的记录
        """
        return ChatConversationAttachment.objects.filter(is_del=0)

    def perform_create(self, serializer):
        """
        执行创建操作时的自定义逻辑
        
        Args:
            serializer: 序列化器实例，包含验证后的数据
            
        功能:
        - 自动设置创建人字段
        - 如果用户已登录，使用用户名；否则使用'system'
        """
        # 获取当前用户名，如果未登录则使用'system'
        username = self.request.user.username if hasattr(self.request, 'user') else 'system'
        serializer.save(created_by=username)

    def perform_update(self, serializer):
        """
        执行更新操作时的自定义逻辑
        
        Args:
            serializer: 序列化器实例，包含验证后的数据
            
        功能:
        - 自动设置更新人字段
        - 如果用户已登录，使用用户名；否则使用'system'
        """
        # 获取当前用户名，如果未登录则使用'system'
        username = self.request.user.username if hasattr(self.request, 'user') else 'system'
        serializer.save(updated_by=username)

    def perform_destroy(self, instance):
        """
        执行删除操作时的自定义逻辑（软删除）
        
        Args:
            instance: 要删除的模型实例
            
        功能:
        - 执行软删除，设置is_del=1而不是真正删除记录
        - 自动设置更新人字段
        - 保存更新后的实例
        """
        # 软删除：设置删除标记
        instance.is_del = 1
        # 获取当前用户名，如果未登录则使用'system'
        username = self.request.user.username if hasattr(self.request, 'user') else 'system'
        instance.updated_by = username
        # 保存更新后的实例
        instance.save()


class ChatConversationAttachmentUploadView(APIView):
    parser_classes = (MultiPartParser, FormParser)

    def post(self, request, *args, **kwargs):
        files = request.FILES.getlist('file')
        result = []
        for f in files:
            # 直接使用文件对象，而不是字符串路径
            data = {
                'file_name': f.name, 
                'file_url': f,  # 直接传入文件对象
                'file_type': f.content_type
            }
            serializer = ChatConversationAttachmentSerializer(data=data)
            if serializer.is_valid():
                serializer.save()
                result.append(serializer.data)
            else:
                return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)
        return Response(result, status=status.HTTP_201_CREATED)
