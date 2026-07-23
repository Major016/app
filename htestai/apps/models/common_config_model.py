from django.db import models


class CommonConfig(models.Model):
    """
    通用配置表模型
    
    用于存储系统的通用配置信息，支持键值对形式的配置存储。
    支持软删除机制，通过is_del字段标记删除状态。
    
    数据库表名: common_config
    """
    
    # 配置相关字段
    config_key = models.CharField(
        max_length=128,
        unique=True,
        verbose_name='配置键',
        help_text='配置键，唯一标识'
    )
    config_value = models.TextField(
        null=True,
        blank=True,
        verbose_name='配置值',
        help_text='配置值'
    )
    description = models.CharField(
        max_length=512,
        null=True,
        blank=True,
        verbose_name='描述',
        help_text='配置用途或使用场景说明'
    )
    
    # 状态字段
    is_enabled = models.IntegerField(
        default=1,
        verbose_name='是否启用：0-禁用|1-启用',
        help_text='是否启用：0-禁用|1-启用'
    )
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
        db_table = 'common_config'
        verbose_name = '通用配置表'
        verbose_name_plural = '通用配置表'
        indexes = [
            models.Index(fields=['is_enabled'], name='idx_is_enabled'),
            models.Index(fields=['is_del'], name='idx_is_del'),
        ]

    def __str__(self):
        """
        模型的字符串表示方法
        
        Returns:
            str: 配置键名称
        """
        return f"{self.config_key}"

