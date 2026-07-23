from django.db import models


class TaskRequirementHighlightRisk(models.Model):
    """
    需求亮点与风险表模型
    
    用于存储需求分析中的亮点和风险信息。
    支持软删除机制，通过is_del字段标记删除状态。
    
    数据库表名: task_requirement_highlight_risk
    """
    
    # 关联字段
    analysis_id = models.BigIntegerField(
        verbose_name='需求分析ID',
        help_text='需求分析ID，关联requirement_analysis表'
    )
    
    # 类型字段
    type = models.IntegerField(
        verbose_name='类型',
        help_text='类型：1-需求亮点|2-需求风险'
    )
    
    # 分类字段
    category = models.CharField(
        max_length=64,
        null=True,
        blank=True,
        verbose_name='分类名称',
        help_text='分类名称（亮点类别或风险类别）'
    )
    sub_category = models.CharField(
        max_length=128,
        null=True,
        blank=True,
        verbose_name='子分类',
        help_text='子分类'
    )
    
    # 严重程度字段（仅风险项有）
    severity_level = models.CharField(
        max_length=32,
        null=True,
        blank=True,
        verbose_name='严重程度',
        help_text='严重程度：P1(高)|P2(中)|P3(低)|P4(微小)，仅风险项有'
    )
    
    # 内容字段
    description = models.TextField(
        null=True,
        blank=True,
        verbose_name='亮点/风险描述',
        help_text='亮点/风险描述'
    )
    source_quote = models.CharField(
        max_length=512,
        null=True,
        blank=True,
        verbose_name='来源(PRD原文引用)',
        help_text='来源(PRD原文引用)'
    )
    improvement_suggestion = models.TextField(
        null=True,
        blank=True,
        verbose_name='改进建议',
        help_text='改进建议'
    )
    
    # 排序字段
    sort_order = models.IntegerField(
        default=1,
        verbose_name='排序序号',
        help_text='排序序号'
    )
    
    # 状态字段
    is_del = models.IntegerField(
        default=0,
        verbose_name='是否删除：0-未删除|1-已删除',
        help_text='软删除标记，0表示正常，1表示已删除'
    )
    
    # 审计字段
    created_by = models.CharField(
        max_length=20,
        default='AI',
        verbose_name='创建人中文名',
        help_text='创建此记录的用户中文名称'
    )
    updated_by = models.CharField(
        max_length=20,
        default='AI',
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
        db_table = 'task_requirement_highlight_risk'
        verbose_name = '需求亮点与风险表'
        verbose_name_plural = '需求亮点与风险表'
        indexes = [
            models.Index(fields=['type'], name='idx_type'),
            models.Index(fields=['severity_level'], name='idx_severity_level'),
        ]

    def __str__(self):
        """
        模型的字符串表示方法
        
        Returns:
            str: 格式为 "分析ID-类型-分类" 的字符串
        """
        type_name = '亮点' if self.type == 1 else '风险'
        return f"分析{self.analysis_id}-{type_name}-{self.category or '未分类'}"

