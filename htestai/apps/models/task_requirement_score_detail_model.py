from django.db import models


class TaskRequirementScoreDetail(models.Model):
    """
    需求分析评分依据表模型
    
    用于存储需求分析的详细评分信息，包括各维度的评分、权重、评分原因等。
    
    数据库表名: task_requirement_score_detail
    """
    
    # 关联字段
    analysis_id = models.BigIntegerField(
        verbose_name='需求分析ID',
        help_text='需求分析ID，关联requirement_analysis表'
    )
    
    # 评分相关字段
    dimension = models.CharField(
        max_length=32,
        verbose_name='评分维度',
        help_text='评分维度：完整性|清晰性|可测性|一致性|逻辑性'
    )
    weight = models.IntegerField(
        verbose_name='权重百分比(1-100)',
        help_text='权重百分比(1-100)'
    )
    score = models.DecimalField(
        max_digits=5,
        decimal_places=2,
        verbose_name='评分(1-10)',
        help_text='评分(1-10)'
    )
    score_reason = models.TextField(
        null=True,
        blank=True,
        verbose_name='评分原因',
        help_text='评分原因'
    )
    
    # 排序字段
    sort_order = models.IntegerField(
        default=1,
        verbose_name='排序序号',
        help_text='排序序号'
    )
    
    # 审计字段
    created_by = models.CharField(
        max_length=20,
        default='',
        verbose_name='创建人中文名',
        help_text='创建此记录的用户中文名称'
    )
    updated_by = models.CharField(
        max_length=20,
        default='',
        verbose_name='更新人中文名',
        help_text='最后更新此记录的用户中文名称'
    )
    created_at = models.DateTimeField(
        auto_now_add=True,
        verbose_name='创建时间',
        help_text='记录创建的时间戳，自动设置'
    )
    updated_at = models.DateTimeField(
        auto_now=True,
        verbose_name='更新时间',
        help_text='记录最后更新的时间戳，自动更新'
    )

    class Meta:
        """
        模型元数据配置
        """
        db_table = 'task_requirement_score_detail'
        verbose_name = '需求分析评分依据表'
        verbose_name_plural = '需求分析评分依据表'
        indexes = [
            models.Index(fields=['analysis_id'], name='idx_analysis_id'),
            models.Index(fields=['dimension'], name='idx_dimension'),
        ]

    def __str__(self):
        """
        模型的字符串表示方法
        
        Returns:
            str: 格式为 "分析ID-维度-评分" 的字符串
        """
        return f"分析{self.analysis_id}-{self.dimension}-{self.score}分"

