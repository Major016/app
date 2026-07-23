from django.db import models


class ChatConversationMessage(models.Model):
    """
    对话消息记录表模型
    
    用于存储用户与AI之间的对话消息记录，包括消息内容、角色、token使用量等。
    每条消息都关联到特定的会话，支持软删除机制。
    
    数据库表名: chat_conversation_message
    主要索引: (conversation_id, is_del), (updated_at)
    """
    
    # 关联字段
    session_id = models.BigIntegerField(
        verbose_name='会话ID',
        help_text='关联的会话ID，指向chat_conversation_session表的主键'
    )
    
    # 消息内容字段
    role = models.CharField(
        max_length=20, 
        verbose_name='角色',
        help_text='消息发送者的角色，如user(用户)、assistant(AI助手)、system(系统)'
    )
    content = models.TextField(
        null=True, 
        blank=True, 
        verbose_name='消息内容',
        help_text='消息的具体内容，支持长文本格式'
    )
    
    # 聊天类型字段
    chat_type = models.CharField(
        max_length=64,
        default='',
        verbose_name='聊天类型：1-用例生成｜2-规则生成｜3-聊天助手',
        help_text='聊天类型，用于区分不同业务场景'
    )

    # 消息key
    message_key = models.CharField(
        max_length=64,
        default='',
        verbose_name='消息key',
        help_text='消息key'
    )
    
    # 统计字段
    status = models.IntegerField(
        default=0, 
        verbose_name='状态',
        help_text='处理状态: 0-未处理 | 1-已处理'
    )
    
    # 移除软删除字段（由库表结构变更）
    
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
        db_table = 'chat_conversation_message'  # 指定数据库表名
        verbose_name = '对话消息记录表'  # 在Django admin中的显示名称
        verbose_name_plural = '对话消息记录表'  # 复数形式显示名称
        indexes = [
            # 会话ID索引
            models.Index(fields=['session_id'], name='idx_message_id'),
        ]

    def __str__(self):
        """
        模型的字符串表示方法
        
        Returns:
            str: 格式为 "会话{会话ID} - {角色}" 的字符串
        """
        return f"会话{self.session_id} - {self.role}"
