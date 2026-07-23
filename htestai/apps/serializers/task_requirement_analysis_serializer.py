from rest_framework import serializers

from apps.models.task_requirement_analysis_model import TaskRequirementAnalysis


class TaskRequirementAnalysisSerializer(serializers.ModelSerializer):
    """
    需求分析基本信息表序列化器
    
    用于在API接口中序列化和反序列化TaskRequirementAnalysis模型的数据。
    支持完整的CRUD操作，包括创建、读取、更新、删除需求分析信息。
    
    功能特性:
    - 自动序列化所有模型字段
    - 保护只读字段不被修改
    - 提供数据验证
    """
    
    class Meta:
        """
        序列化器元数据配置
        
        Attributes:
            model: 关联的Django模型类
            fields: 序列化的字段列表，'__all__'表示所有字段
            read_only_fields: 只读字段列表，这些字段在创建和更新时会被忽略
        """
        model = TaskRequirementAnalysis
        fields = '__all__'
        read_only_fields = (
            'id',
            'created_at',
            'updated_at'
        )

