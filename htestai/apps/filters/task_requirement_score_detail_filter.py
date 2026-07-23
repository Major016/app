from django_filters import rest_framework as filters

from apps.models.task_requirement_score_detail_model import TaskRequirementScoreDetail


class TaskRequirementScoreDetailFilter(filters.FilterSet):
    """
    需求分析评分依据表过滤器
    
    用于对TaskRequirementScoreDetail模型进行高级过滤查询。
    支持多种过滤条件，包括精确匹配、时间范围等。
    
    支持的过滤参数:
    - analysis_id: 需求分析ID（精确匹配）
    - dimension: 评分维度（精确匹配）
    - score: 评分（支持范围查询）
    - created_at: 创建时间（支持范围查询）
    - updated_at: 更新时间（支持范围查询）
    """
    
    # 关联字段过滤
    analysis_id = filters.NumberFilter(
        help_text='需求分析ID过滤，精确匹配'
    )
    
    # 评分相关过滤字段
    dimension = filters.CharFilter(
        help_text='评分维度过滤，精确匹配'
    )
    score__gte = filters.NumberFilter(
        field_name='score',
        lookup_expr='gte',
        help_text='评分起始过滤'
    )
    score__lte = filters.NumberFilter(
        field_name='score',
        lookup_expr='lte',
        help_text='评分结束过滤'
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
        model = TaskRequirementScoreDetail
        fields = {
            'analysis_id': ['exact'],
            'dimension': ['exact'],
            'score': ['gte', 'lte'],
            'created_at': ['gte', 'lte'],
            'updated_at': ['gte', 'lte'],
        }

