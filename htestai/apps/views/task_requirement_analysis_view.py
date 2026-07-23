from django_filters.rest_framework import DjangoFilterBackend
from rest_framework import viewsets, filters
from rest_framework.pagination import PageNumberPagination

from apps.filters.task_requirement_analysis_filter import TaskRequirementAnalysisFilter
from apps.models.task_requirement_analysis_model import TaskRequirementAnalysis
from apps.serializers.task_requirement_analysis_serializer import TaskRequirementAnalysisSerializer


class TaskRequirementAnalysisViewSet(viewsets.ModelViewSet):
    """
    需求分析基本信息表的增删改查接口

    提供完整的CRUD操作，包括创建、读取、更新、删除需求分析信息。
    支持高级过滤、排序和分页功能。

    功能特性:
    - 支持过滤：task_id, quality_rating, total_score, is_del等
    - 支持排序：created_at, updated_at, total_score等
    - 支持分页：默认每页10条记录
    - 软删除：删除操作实际设置is_del=1
    - 自动审计：自动设置创建人和更新人
    """

    # 基础配置
    queryset = TaskRequirementAnalysis.objects.all()
    serializer_class = TaskRequirementAnalysisSerializer
    filter_backends = [DjangoFilterBackend, filters.OrderingFilter]
    filterset_class = TaskRequirementAnalysisFilter
    ordering_fields = ['created_at', 'updated_at', 'total_score', 'task_id']
    ordering = ['-created_at']
    pagination_class = PageNumberPagination

    def get_queryset(self):
        """
        获取查询集，默认只显示未删除的记录

        Returns:
            QuerySet: 过滤后的查询集，只包含is_del=0的记录
        """
        return TaskRequirementAnalysis.objects.filter(is_del=0)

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
        instance.is_del = 1
        username = self.request.user.username if hasattr(self.request, 'user') and self.request.user.is_authenticated else 'system'
        instance.updated_by = username
        instance.save()

