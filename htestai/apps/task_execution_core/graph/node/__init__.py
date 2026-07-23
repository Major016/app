"""
节点模块 - 包含所有任务执行图的节点函数
"""

from apps.task_execution_core.graph.node.document_preprocess_node import document_preprocess_node
from apps.task_execution_core.graph.node.image_preprocess_node import image_preprocess_node

__all__ = [
    'document_preprocess_node',
    'image_preprocess_node',
]

