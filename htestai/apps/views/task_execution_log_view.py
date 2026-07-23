from django_filters.rest_framework import DjangoFilterBackend
from rest_framework import viewsets, filters
from rest_framework.pagination import PageNumberPagination

from apps.filters.task_execution_log_filter import TaskExecutionLogFilter
from apps.models.task_execution_log_model import TaskExecutionLog
from apps.serializers.task_execution_log_serializer import TaskExecutionLogSerializer


class TaskExecutionLogViewSet(viewsets.ModelViewSet):
    """
    任务执行运行日志表的增删改查接口

    提供完整的CRUD操作，包括创建、读取、更新、删除执行日志信息。
    支持高级过滤、排序和分页功能。

    功能特性:
    - 支持过滤：task_id, process_id, process_type, process_result等
    - 支持排序：created_at, updated_at, start_time等
    - 支持分页：默认每页10条记录
    - 自动审计：自动设置创建人和更新人
    """

    # 基础配置
    queryset = TaskExecutionLog.objects.all()
    serializer_class = TaskExecutionLogSerializer
    filter_backends = [DjangoFilterBackend, filters.OrderingFilter]
    filterset_class = TaskExecutionLogFilter
    ordering_fields = ['created_at', 'updated_at', 'start_time', 'task_id']
    ordering = ['-created_at']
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

