from django_filters.rest_framework import DjangoFilterBackend
from rest_framework import viewsets, filters
from rest_framework.pagination import PageNumberPagination

from apps.filters.chat_conversation_session_filter import ChatConversationSessionFilter
from apps.models.chat_conversation_session_model import ChatConversationSession
from apps.serializers.chat_conversation_session_serializer import ChatConversationSessionSerializer


class ChatConversationSessionViewSet(viewsets.ModelViewSet):
    """
    会话信息表的增删改查接口

    提供完整的CRUD操作，包括创建、读取、更新、删除会话信息。
    支持高级过滤、排序和分页功能。

    功能特性:
    - 支持过滤：user_id, user_name, is_del, created_at, updated_at
    - 支持排序：created_at, updated_at, user_id, user_name
    - 支持分页：默认每页10条记录
    - 软删除：删除操作实际设置is_del=1
    - 自动审计：自动设置创建人和更新人
    """

    # 基础配置
    queryset = ChatConversationSession.objects.all()  # 查询集
    serializer_class = ChatConversationSessionSerializer  # 序列化器类
    filter_backends = [DjangoFilterBackend, filters.OrderingFilter]  # 过滤后端
    filterset_class = ChatConversationSessionFilter  # 过滤器类
    ordering_fields = ['created_at', 'updated_at', 'user_id', 'user_name']  # 可排序字段
    ordering = ['-created_at']  # 默认排序：按创建时间倒序
    pagination_class = PageNumberPagination  # 分页类

    def get_queryset(self):
        """
        获取查询集，默认只显示未删除的记录

        Returns:
            QuerySet: 过滤后的查询集，只包含is_del=0的记录
        """
        return ChatConversationSession.objects.filter(is_del=0)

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
