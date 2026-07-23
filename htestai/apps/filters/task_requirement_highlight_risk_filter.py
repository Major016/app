from django_filters import rest_framework as filters

from apps.models.task_requirement_highlight_risk_model import TaskRequirementHighlightRisk


class TaskRequirementHighlightRiskFilter(filters.FilterSet):
    """
    需求亮点与风险表过滤器
    
    用于对TaskRequirementHighlightRisk模型进行高级过滤查询。
    支持多种过滤条件，包括精确匹配、模糊查询、时间范围等。
    
    支持的过滤参数:
    - analysis_id: 需求分析ID（精确匹配）
    - type: 类型（精确匹配）
    - category: 分类名称（支持模糊查询）
    - severity_level: 严重程度（精确匹配）
    - is_del: 删除状态（精确匹配）
    - created_at: 创建时间（支持范围查询）
    - updated_at: 更新时间（支持范围查询）
    """
    
    # 关联字段过滤
    analysis_id = filters.NumberFilter(
        help_text='需求分析ID过滤，精确匹配'
    )
    
    # 类型过滤字段
    type = filters.NumberFilter(
        help_text='类型过滤，1-需求亮点|2-需求风险'
    )
    
    # 分类过滤字段
    category = filters.CharFilter(
        lookup_expr='icontains',
        help_text='分类名称过滤，支持模糊查询'
    )
    severity_level = filters.CharFilter(
        help_text='严重程度过滤，精确匹配'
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
        model = TaskRequirementHighlightRisk
        fields = {
            'analysis_id': ['exact'],
            'type': ['exact'],
            'category': ['exact', 'icontains'],
            'severity_level': ['exact'],
            'is_del': ['exact'],
            'created_at': ['gte', 'lte'],
            'updated_at': ['gte', 'lte'],
        }

