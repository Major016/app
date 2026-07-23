from django_filters import rest_framework as filters

from apps.models.task_management_model import TaskManagement


class TaskManagementFilter(filters.FilterSet):
    """
    任务管理表过滤器
    
    用于对TaskManagement模型进行高级过滤查询。
    支持多种过滤条件，包括精确匹配、模糊查询、时间范围等。
    
    支持的过滤参数:
    - title: 任务标题（支持模糊查询）
    - task_type: 任务类型（精确匹配）
    - process_status: 处理状态（精确匹配）
    - is_cache: 是否使用缓存（精确匹配）
    - product_name: 产品名称（支持模糊查询）
    - requester: 需求提出人（支持模糊查询）
    - req_no: REQ编号（精确匹配）
    - is_del: 删除状态（精确匹配）
    - created_at: 创建时间（支持范围查询）
    - updated_at: 更新时间（支持范围查询）
    """
    
    # 基本信息过滤字段
    title = filters.CharFilter(
        lookup_expr='icontains',
        help_text='任务标题过滤，支持模糊查询'
    )
    task_type = filters.CharFilter(
        help_text='任务类型过滤，精确匹配'
    )
    process_status = filters.CharFilter(
        help_text='处理状态过滤，精确匹配'
    )
    is_cache = filters.NumberFilter(
        help_text='是否使用缓存过滤，0表示不使用，1表示使用'
    )
    
    # 产品相关过滤字段
    product_name = filters.CharFilter(
        lookup_expr='icontains',
        help_text='产品名称过滤，支持模糊查询'
    )
    source_key = filters.CharFilter(
        help_text='Wiki页面ID过滤，精确匹配'
    )
    
    # 需求相关过滤字段
    requester = filters.CharFilter(
        lookup_expr='icontains',
        help_text='需求提出人过滤，支持模糊查询'
    )
    req_no = filters.CharFilter(
        help_text='REQ编号过滤，精确匹配'
    )
    
    # 状态过滤字段
    is_del = filters.NumberFilter(
        help_text='删除状态过滤，0表示正常，1表示已删除'
    )
    
    # 时间范围过滤字段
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
        model = TaskManagement
        fields = {
            'title': ['exact', 'icontains'],
            'task_type': ['exact'],
            'process_status': ['exact'],
            'is_cache': ['exact'],
            'product_name': ['exact', 'icontains'],
            'source_key': ['exact'],
            'requester': ['exact', 'icontains'],
            'req_no': ['exact'],
            'is_del': ['exact'],
            'created_at': ['gte', 'lte'],
            'updated_at': ['gte', 'lte'],
        }

