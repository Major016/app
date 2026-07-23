from django_filters import rest_framework as filters

from apps.models.chat_conversation_message_model import ChatConversationMessage


class ChatConversationMessageFilter(filters.FilterSet):
    """
    对话消息记录表过滤器
    
    用于对ChatConversationMessage模型进行高级过滤查询。
    支持多种过滤条件，包括会话ID、角色、时间范围等。
    
    支持的过滤参数:
    - session_id: 会话ID（精确匹配）
    - role: 消息角色（支持模糊查询）
    - created_at: 创建时间（支持范围查询）
    - updated_at: 更新时间（支持范围查询）
    """
    
    # 关联过滤字段
    session_id = filters.NumberFilter(
        help_text='会话ID过滤，精确匹配特定会话的消息'
    )
    
    # 消息内容过滤字段
    role = filters.CharFilter(
        lookup_expr='icontains',
        help_text='消息角色过滤，支持模糊查询，如user、assistant、system'
    )
    
    # 聊天类型过滤字段
    chat_type = filters.CharFilter(
        lookup_expr='icontains',
        help_text='聊天类型过滤，如case、rule、assistant等'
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
        model = ChatConversationMessage  # 关联的模型类
        fields = {
            'session_id': ['exact'],                 # 会话ID：精确匹配
            'role': ['exact', 'icontains'],          # 角色：精确匹配、模糊查询
            'chat_type': ['exact', 'icontains'],     # 聊天类型：精确匹配、模糊查询
            'created_at': ['gte', 'lte'],            # 创建时间：大于等于、小于等于
            'updated_at': ['gte', 'lte'],            # 更新时间：大于等于、小于等于
        }