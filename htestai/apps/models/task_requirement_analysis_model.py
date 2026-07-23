from django.db import models


class TaskRequirementAnalysis(models.Model):
    """
    需求分析基本信息表模型
    
    用于存储需求分析的基本信息，包括需求概述、综合评分、质量评级等。
    支持软删除机制，通过is_del字段标记删除状态。
    
    数据库表名: task_requirement_analysis
    """
    
    # 关联字段
    task_id = models.BigIntegerField(
        unique=True,
        verbose_name='任务ID',
        help_text='任务ID，关联task_management表'
    )
    
    # 分析结果字段
    requirement_overview = models.TextField(
        null=True,
        blank=True,
        verbose_name='需求概述',
        help_text='需求概述'
    )
    total_score = models.CharField(
        max_length=20,
        null=True,
        blank=True,
        verbose_name='综合评分（0-100分）',
        help_text='综合评分（0-100分）'
    )
    quality_rating = models.CharField(
        max_length=32,
        null=True,
        blank=True,
        verbose_name='质量评级',
        help_text='质量评级：优秀|良好|一般|较差|很差'
    )
    core_suggestion = models.TextField(
        null=True,
        blank=True,
        verbose_name='核心建议',
        help_text='核心建议'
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
        db_table = 'task_requirement_analysis'
        verbose_name = '需求分析基本信息表'
        verbose_name_plural = '需求分析基本信息表'
        indexes = [
            models.Index(fields=['quality_rating'], name='idx_quality_rating'),
            models.Index(fields=['total_score'], name='idx_total_score'),
        ]

    def __str__(self):
        """
        模型的字符串表示方法
        
        Returns:
            str: 格式为 "任务ID-质量评级" 的字符串
        """
        return f"任务{self.task_id}-{self.quality_rating or '未评级'}"

