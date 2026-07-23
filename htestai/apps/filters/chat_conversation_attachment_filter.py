from django_filters import rest_framework as filters

from apps.models.chat_conversation_attachment_model import ChatConversationAttachment


class ChatConversationAttachmentFilter(filters.FilterSet):
    """
    对话附件记录表过滤器
    
    用于对ChatConversationAttachment模型进行高级过滤查询。
    支持多种过滤条件，包括会话ID、文件名、文件类型、时间范围等。
    
    支持的过滤参数:
    - conversation_id: 会话ID（精确匹配）
    - file_name: 文件名（支持模糊查询）
    - file_type: 文件类型（支持模糊查询）
    - is_del: 删除状态（精确匹配）
    - created_at: 创建时间（支持范围查询）
    - updated_at: 更新时间（支持范围查询）
    """
    
    # 关联过滤字段
    message_id = filters.NumberFilter(
        help_text='消息ID过滤，精确匹配特定会话的附件'
    )
    
    # 文件信息过滤字段
    file_name = filters.CharFilter(
        lookup_expr='icontains',
        help_text='文件名过滤，支持模糊查询'
    )
    file_type = filters.CharFilter(
        lookup_expr='icontains',
        help_text='文件类型过滤，支持模糊查询，如pdf、jpg、docx等'
    )
    
    # 状态过滤字段
    is_del = filters.NumberFilter(
        help_text='删除状态过滤，0表示正常，1表示已删除'
    )
    
    # 时间范围过滤字段
    created_at__gte = filters.DateTimeFilter(
        field_name='created_at', 
        lookup_expr='gte',
        help_text='创建时间起始过滤，格式：YYYY-MM-DD HH:MM:SS'
    )
    created_at__lte = filters.DateTimeFilter(
        field_name='created_at', 
        lookup_expr='lte',
        help_text='创建时间结束过滤，格式：YYYY-MM-DD HH:MM:SS'
    )
    updated_at__gte = filters.DateTimeFilter(
        field_name='updated_at', 
        lookup_expr='gte',
        help_text='更新时间起始过滤，格式：YYYY-MM-DD HH:MM:SS'
    )
    updated_at__lte = filters.DateTimeFilter(
        field_name='updated_at', 
        lookup_expr='lte',
        help_text='更新时间结束过滤，格式：YYYY-MM-DD HH:MM:SS'
    )

    class Meta:
        """
        过滤器元数据配置
        
        Attributes:
            model: 关联的Django模型类
            fields: 支持的过滤字段和查询方式
        """
        model = ChatConversationAttachment  # 关联的模型类
        fields = {
            'message_id': ['exact'],            # 会话ID：精确匹配
            'file_name': ['exact', 'icontains'],     # 文件名：精确匹配、模糊查询
            'file_type': ['exact', 'icontains'],     # 文件类型：精确匹配、模糊查询
            'is_del': ['exact'],                     # 删除状态：精确匹配
            'created_at': ['gte', 'lte'],            # 创建时间：大于等于、小于等于
            'updated_at': ['gte', 'lte'],            # 更新时间：大于等于、小于等于
        }
