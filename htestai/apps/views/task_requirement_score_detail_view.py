from django_filters.rest_framework import DjangoFilterBackend
from rest_framework import viewsets, filters
from rest_framework.pagination import PageNumberPagination

from apps.filters.task_requirement_score_detail_filter import TaskRequirementScoreDetailFilter
from apps.models.task_requirement_score_detail_model import TaskRequirementScoreDetail
from apps.serializers.task_requirement_score_detail_serializer import TaskRequirementScoreDetailSerializer


class TaskRequirementScoreDetailViewSet(viewsets.ModelViewSet):
    """
    需求分析评分依据表的增删改查接口

    提供完整的CRUD操作，包括创建、读取、更新、删除评分详情信息。
    支持高级过滤、排序和分页功能。

    功能特性:
    - 支持过滤：analysis_id, dimension, score等
    - 支持排序：created_at, updated_at, sort_order等
    - 支持分页：默认每页10条记录
    - 自动审计：自动设置创建人和更新人
    """

    # 基础配置
    queryset = TaskRequirementScoreDetail.objects.all()
    serializer_class = TaskRequirementScoreDetailSerializer
    filter_backends = [DjangoFilterBackend, filters.OrderingFilter]
    filterset_class = TaskRequirementScoreDetailFilter
    ordering_fields = ['created_at', 'updated_at', 'sort_order', 'analysis_id']
    ordering = ['sort_order', '-created_at']
    pagination_class = PageNumberPagination

    def perform_create(self, serializer):
        """
        执行创建操作时的自定义逻辑

        Args:
            serializer: 序列化器实例，包含验证后的数据

        功能:
        - 自动设置创建人字段
        - 如果用户已登录，使用用户名；否则使用'system'
        """
        username = self.request.user.username if hasattr(self.request, 'user') and self.request.user.is_authenticated else 'system'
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
        username = self.request.user.username if hasattr(self.request, 'user') and self.request.user.is_authenticated else 'system'
        serializer.save(updated_by=username)

