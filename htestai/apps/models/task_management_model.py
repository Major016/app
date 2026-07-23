from django.db import models


class TaskManagement(models.Model):
    """
    任务管理表模型
    
    用于存储任务的基本信息，包括任务类型、处理状态、产品信息等。
    支持软删除机制，通过is_del字段标记删除状态。
    
    数据库表名: task_management
    """
    
    # 基本信息字段
    title = models.CharField(
        max_length=255,
        verbose_name='任务标题',
        help_text='任务的标题名称'
    )
    task_type = models.CharField(
        max_length=64,
        verbose_name='任务类型',
        help_text='任务类型：需求分析|规则程序|用例生成'
    )
    analysis_type = models.IntegerField(
        verbose_name='文本分析方式',
        help_text='文本分析方式：1-全文|2-切片'
    )
    process_mode = models.IntegerField(
        verbose_name='处理方式',
        help_text='处理方式：1-批量处理|2-即时聊天'
    )
    is_cache = models.IntegerField(
        default=1,
        verbose_name='是否使用缓存：0-不使用|1-使用',
        help_text='是否使用缓存：0-不使用|1-使用'
    )
    process_status = models.CharField(
        max_length=64,
        default='待处理',
        verbose_name='处理状态',
        help_text='处理状态：待处理|处理中|处理完成'
    )
    
    # 产品相关字段
    product_name = models.CharField(
        max_length=128,
        verbose_name='产品名称',
        help_text='产品名称，如：P0093-催收平台、P0097-呼叫中心'
    )
    source_key = models.CharField(
        max_length=64,
        null=True,
        blank=True,
        verbose_name='Wiki页面ID',
        help_text='Wiki页面ID，如：381891440'
    )
    source_name = models.CharField(
        max_length=256,
        null=True,
        blank=True,
        verbose_name='Wiki页面title名称',
        help_text='Wiki页面title名称'
    )
    
    # 需求相关字段
    requester = models.CharField(
        max_length=32,
        verbose_name='需求提出人中文名',
        help_text='需求提出人中文名'
    )
    req_no = models.CharField(
        max_length=32,
        null=True,
        blank=True,
        verbose_name='REQ编号',
        help_text='REQ编号，如：REQ-1008'
    )
    req_name = models.CharField(
        max_length=256,
        null=True,
        blank=True,
        verbose_name='REQ名称',
        help_text='REQ名称'
    )
    
    # 模型相关字段
    text_model = models.CharField(
        max_length=128,
        null=True,
        blank=True,
        verbose_name='文本模型',
        help_text='文本模型'
    )
    vl_model = models.CharField(
        max_length=128,
        null=True,
        blank=True,
        verbose_name='视觉语言模型',
        help_text='视觉语言模型'
    )
    
    # 时间相关字段
    started_at = models.DateTimeField(
        null=True,
        blank=True,
        verbose_name='开始时间',
        help_text='开始时间'
    )
    completed_at = models.DateTimeField(
        null=True,
        blank=True,
        verbose_name='完成时间',
        help_text='完成时间'
    )
    duration = models.BigIntegerField(
        null=True,
        blank=True,
        verbose_name='处理耗时（秒）',
        help_text='处理耗时（秒）'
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
        db_table = 'task_management'
        verbose_name = '任务管理表'
        verbose_name_plural = '任务管理表'
        indexes = [
            models.Index(fields=['task_type'], name='idx_task_type'),
            models.Index(fields=['process_status'], name='idx_process_status'),
            models.Index(fields=['product_name'], name='idx_product_name'),
            models.Index(fields=['req_no'], name='idx_req_no'),
            models.Index(fields=['requester'], name='idx_requester'),
        ]

    def __str__(self):
        """
        模型的字符串表示方法
        
        Returns:
            str: 格式为 "任务标题 - 任务类型" 的字符串
        """
        return f"{self.title} - {self.task_type}"

