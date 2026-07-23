from django.db import models


class ChatConversationSession(models.Model):
    """
    会话信息表模型
    
    用于存储用户与AI模型的会话基本信息，包括用户信息、使用的模型、会话状态等。
    支持软删除机制，通过is_del字段标记删除状态。
    
    数据库表名: chat_conversation_session
    主要索引: (user_id, is_del), (updated_at)
    """
    
    # 用户相关字段
    user_id = models.CharField(
        max_length=64, 
        default='', 
        verbose_name='用户ID',
        help_text='用户的唯一标识符，用于关联用户信息'
    )
    user_name = models.CharField(
        max_length=64, 
        default='', 
        verbose_name='用户名称',
        help_text='用户的显示名称，用于界面展示'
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
        db_table = 'chat_conversation_session'  # 指定数据库表名
        verbose_name = '会话信息表'  # 在Django admin中的显示名称
        verbose_name_plural = '会话信息表'  # 复数形式显示名称
        indexes = [
            # 复合索引：用于按用户ID和删除状态快速查询
            models.Index(fields=['user_id', 'is_del'], name='idx_session_user_del'),
            # 单字段索引：用于按更新时间排序和查询
            models.Index(fields=['updated_at'], name='idx_session_updated'),
        ]

    def __str__(self):
        """
        模型的字符串表示方法
        
        Returns:
            str: 格式为 "用户名称 - 模型名称" 的字符串
        """
        return f"{self.user_name}"


class UploadedFile(models.Model):
    file = models.FileField(upload_to='uploads/')
    name = models.CharField(max_length=255)
    user_id = models.CharField(max_length=64)
    uploaded_at = models.DateTimeField(auto_now_add=True)
