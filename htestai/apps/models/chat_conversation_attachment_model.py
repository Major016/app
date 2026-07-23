from django.db import models
from datetime import datetime


def get_upload_path(instance, filename):
    """
    生成基于当天日期的文件上传路径
    
    Args:
        instance: 模型实例
        filename: 原始文件名
        
    Returns:
        str: 格式为 'uploads/YYYY/MM/DD/filename' 的路径
    """
    today = datetime.now()
    return f'{today.year}{today.month:02d}{today.day:02d}/{filename}'


class ChatConversationAttachment(models.Model):
    """
    对话附件记录表模型
    
    用于存储对话中上传的附件文件信息，包括文件元数据、存储地址、解析内容等。
    支持多种文件类型，如PDF、图片、文档等，支持软删除机制。
    
    数据库表名: chat_conversation_attachment
    主要索引: (conversation_id, is_del), (updated_at)
    """
    
    # 关联字段
    message_id = models.BigIntegerField(
        null=True,
        blank=True,
        verbose_name='消息ID',
        help_text='关联的消息ID，指向chat_conversation_message表的主键'
    )
    
    # 文件信息字段
    file_name = models.CharField(
        max_length=64, 
        default='', 
        verbose_name='文件名',
        help_text='附件的原始文件名，包含扩展名'
    )
    file_type = models.CharField(
        max_length=24, 
        default='', 
        verbose_name='文件类型',
        help_text='文件的MIME类型或扩展名，如pdf、jpg、docx等'
    )
    
    # 文件内容字段
    file_url = models.FileField(
        upload_to=get_upload_path,
        null=True, 
        blank=True, 
        verbose_name='文件地址',
        help_text='文件在存储系统中的完整URL地址'
    )
    parsed_content = models.TextField(
        null=True, 
        blank=True, 
        verbose_name='附件解析后的内容',
        help_text='文件解析后的文本内容，用于AI模型理解和处理'
    )
    
    # 状态字段
    is_del = models.IntegerField(
        default=0, 
        verbose_name='是否删除：0-否｜1-是',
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
        db_table = 'chat_conversation_attachment'  # 指定数据库表名
        verbose_name = '对话附件记录表'  # 在Django admin中的显示名称
        verbose_name_plural = '对话附件记录表'  # 复数形式显示名称
        indexes = [
            # 复合索引：用于按会话ID和删除状态快速查询
            models.Index(fields=['message_id', 'is_del'], name='idx_mess_conv_del'),
            # 单字段索引：用于按更新时间排序和查询
            models.Index(fields=['updated_at'], name='idx_att_updated'),
        ]

    def __str__(self):
        """
        模型的字符串表示方法
        
        Returns:
            str: 格式为 "会话{会话ID} - {文件名}" 的字符串
        """
        return f"会话{self.message_id} - {self.file_name}"
