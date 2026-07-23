from django_filters.rest_framework import DjangoFilterBackend
from rest_framework import viewsets, filters
from rest_framework.pagination import PageNumberPagination

from apps.filters.chat_conversation_message_filter import ChatConversationMessageFilter
from apps.models.chat_conversation_message_model import ChatConversationMessage
from apps.serializers.chat_conversation_message_serializer import ChatConversationMessageBaseSerializer


class ChatConversationMessageViewSet(viewsets.ModelViewSet):
    """
    对话消息记录表的增删改查接口
    
    提供完整的CRUD操作，包括创建、读取、更新、删除对话消息。
    支持高级过滤、排序和分页功能。
    
    功能特性:
    - 支持过滤：session_id, role, created_at, updated_at
    - 支持排序：created_at, updated_at, session_id, role
    - 支持分页：默认每页10条记录
    - 自动审计：自动设置创建人和更新人
    - Token统计：支持记录token使用量
    """

    # 基础配置
    queryset = ChatConversationMessage.objects.all()  # 查询集
    serializer_class = ChatConversationMessageBaseSerializer  # 序列化器类
    filter_backends = [DjangoFilterBackend, filters.OrderingFilter]  # 过滤后端
    filterset_class = ChatConversationMessageFilter  # 过滤器类
    ordering_fields = ['created_at', 'updated_at', 'session_id', 'role']  # 可排序字段
    ordering = ['-created_at']  # 默认排序：按创建时间倒序
    pagination_class = PageNumberPagination  # 分页类

    def get_queryset(self):
        """
        获取查询集
        
        Returns:
            QuerySet: 查询集
        """
        return ChatConversationMessage.objects.all()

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
        执行删除操作时的自定义逻辑
        """
        instance.delete()
