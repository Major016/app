from django_filters import rest_framework as filters

from apps.models.task_requirement_analysis_model import TaskRequirementAnalysis


class TaskRequirementAnalysisFilter(filters.FilterSet):
    """
    需求分析基本信息表过滤器
    
    用于对TaskRequirementAnalysis模型进行高级过滤查询。
    支持多种过滤条件，包括精确匹配、模糊查询、时间范围等。
    
    支持的过滤参数:
    - task_id: 任务ID（精确匹配）
    - quality_rating: 质量评级（精确匹配）
    - total_score: 综合评分（支持范围查询）
    - is_del: 删除状态（精确匹配）
    - created_at: 创建时间（支持范围查询）
    - updated_at: 更新时间（支持范围查询）
    """
    
    # 关联字段过滤
    task_id = filters.NumberFilter(
        help_text='任务ID过滤，精确匹配'
    )
    
    # 分析结果过滤字段
    quality_rating = filters.CharFilter(
        help_text='质量评级过滤，精确匹配'
    )
    total_score__gte = filters.CharFilter(
        field_name='total_score',
        lookup_expr='gte',
        help_text='综合评分起始过滤'
    )
    total_score__lte = filters.CharFilter(
        field_name='total_score',
        lookup_expr='lte',
        help_text='综合评分结束过滤'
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
        model = TaskRequirementAnalysis
        fields = {
            'task_id': ['exact'],
            'quality_rating': ['exact'],
            'total_score': ['gte', 'lte'],
            'is_del': ['exact'],
            'created_at': ['gte', 'lte'],
            'updated_at': ['gte', 'lte'],
        }

