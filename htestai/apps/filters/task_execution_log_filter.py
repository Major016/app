from django_filters import rest_framework as filters

from apps.models.task_execution_log_model import TaskExecutionLog


class TaskExecutionLogFilter(filters.FilterSet):
    """
    任务执行运行日志表过滤器
    
    用于对TaskExecutionLog模型进行高级过滤查询。
    支持多种过滤条件，包括精确匹配、时间范围等。
    
    支持的过滤参数:
    - task_id: 任务ID（精确匹配）
    - process_id: 关联ID（精确匹配）
    - process_type: 处理类型（精确匹配）
    - process_result: 处理结果（精确匹配）
    - start_time: 开始时间（支持范围查询）
    - created_at: 创建时间（支持范围查询）
    - updated_at: 更新时间（支持范围查询）
    """
    
    # 关联字段过滤
    task_id = filters.NumberFilter(
        help_text='任务ID过滤，精确匹配'
    )
    process_id = filters.NumberFilter(
        help_text='关联ID过滤，精确匹配'
    )
    
    # 处理相关过滤字段
    process_type = filters.NumberFilter(
        help_text='处理类型过滤，精确匹配'
    )
    process_result = filters.NumberFilter(
        help_text='处理结果过滤，精确匹配'
    )
    
    # 时间范围过滤字段
    start_time__gte = filters.DateTimeFilter(
        field_name='start_time',
        lookup_expr='gte',
        help_text='开始时间起始过滤，格式：YYYY-MM-DD HH:MM:SS'
    )
    start_time__lte = filters.DateTimeFilter(
        field_name='start_time',
        lookup_expr='lte',
        help_text='开始时间结束过滤，格式：YYYY-MM-DD HH:MM:SS'
    )
    created_at__gte = filters.DateTimeFilter(
        field_name='created_at',
        lookup_expr='gte',
        help_text='创建时间起始过滤，格式：YYYY-MM-DD HH:MM:SS'
    )
    created_at__lte = filters.DateTimeFilter(
        field_name='created_at',
        lookup_expr='lte',
        help_text='创建时间结束过滤，格式：YYYY-MM-DD HH:MM:SS'
    )
    updated_at__gte = filters.DateTimeFilter(
        field_name='updated_at',
        lookup_expr='gte',
        help_text='更新时间起始过滤，格式：YYYY-MM-DD HH:MM:SS'
    )
    updated_at__lte = filters.DateTimeFilter(
        field_name='updated_at',
        lookup_expr='lte',
        help_text='更新时间结束过滤，格式：YYYY-MM-DD HH:MM:SS'
    )

    class Meta:
        """
        过滤器元数据配置
        
        Attributes:
            model: 关联的Django模型类
            fields: 支持的过滤字段和查询方式
        """
        model = TaskExecutionLog
        fields = {
            'task_id': ['exact'],
            'process_id': ['exact'],
            'process_type': ['exact'],
            'process_result': ['exact'],
            'start_time': ['gte', 'lte'],
            'created_at': ['gte', 'lte'],
            'updated_at': ['gte', 'lte'],
        }

