from django.db import models


class TaskExecutionLog(models.Model):
    """
    任务执行运行日志表模型
    
    用于存储任务执行的详细日志信息，包括处理类型、处理结果等。
    
    数据库表名: task_execution_log
    """
    
    # 关联字段
    task_id = models.BigIntegerField(
        verbose_name='任务ID',
        help_text='任务ID，关联task_management表'
    )
    process_id = models.BigIntegerField(
        null=True,
        blank=True,
        verbose_name='关联ID',
        help_text='关联ID：需求分析ID/规则提取ID/用例生成ID'
    )
    
    # 处理相关字段
    process_type = models.IntegerField(
        verbose_name='处理类型',
        help_text='处理类型：1-文档预处理|2-图片预处理|3-需求分析|4-规则提取|5-用例生成'
    )
    process_result = models.IntegerField(
        default=0,
        verbose_name='处理结果',
        help_text='处理结果：0-处理中|1-成功|2-失败'
    )
    result_detail = models.TextField(
        null=True,
        blank=True,
        verbose_name='处理结果详情',
        help_text='处理结果详情'
    )
    
    # 时间相关字段
    start_time = models.DateTimeField(
        null=True,
        blank=True,
        verbose_name='开始分析时间',
        help_text='开始分析时间'
    )
    end_time = models.DateTimeField(
        null=True,
        blank=True,
        verbose_name='分析结束时间',
        help_text='分析结束时间'
    )
    
    # 文件相关字段
    oss_path = models.CharField(
        max_length=512,
        null=True,
        blank=True,
        verbose_name='OSS存储路径',
        help_text='OSS存储路径'
    )
    data_type = models.CharField(
        max_length=64,
        null=True,
        blank=True,
        verbose_name='文件类型',
        help_text='文件类型'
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
        db_table = 'task_execution_log'
        verbose_name = '任务执行运行日志表'
        verbose_name_plural = '任务执行运行日志表'
        indexes = [
            models.Index(fields=['task_id'], name='idx_task_id'),
            models.Index(fields=['process_id'], name='idx_process_id'),
            models.Index(fields=['process_type'], name='idx_process_type'),
            models.Index(fields=['process_result'], name='idx_process_result'),
        ]

    def __str__(self):
        """
        模型的字符串表示方法
        
        Returns:
            str: 格式为 "任务ID-处理类型" 的字符串
        """
        return f"任务{self.task_id}-处理类型{self.process_type}"

