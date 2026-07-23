from rest_framework import serializers

from apps.models.chat_conversation_attachment_model import ChatConversationAttachment


class ChatConversationAttachmentSerializer(serializers.ModelSerializer):
    """
    对话附件记录表序列化器
    
    用于在API接口中序列化和反序列化ChatConversationAttachment模型的数据。
    支持完整的CRUD操作，包括创建、读取、更新、删除附件记录。
    
    功能特性:
    - 自动序列化所有模型字段
    - 保护只读字段不被修改
    - 支持文件URL和解析内容序列化
    - 提供数据验证
    - 支持多种文件类型
    """

    class Meta:
        """
        序列化器元数据配置
        
        Attributes:
            model: 关联的Django模型类
            fields: 序列化的字段列表，'__all__'表示所有字段
            read_only_fields: 只读字段列表，这些字段在创建和更新时会被忽略
        """
        model = ChatConversationAttachment  # 关联的模型类
        fields = '__all__'  # 序列化所有字段
        read_only_fields = (
            'id',  # 主键ID，自动生成，不允许修改
            'created_at',  # 创建时间，自动设置，不允许修改
            'updated_at'  # 更新时间，自动更新，不允许修改
        )