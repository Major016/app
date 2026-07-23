"""
任务执行常量模块
"""

from .task_execution_constant import ProcessType, ProcessResult, TaskStatus, NodeStatus
from .prompt_templates import (
    OCRPrompts,
    RequirementAnalysisPrompts,
    RuleExtractionPrompts,
    TestCaseGenerationPrompts,
    DocumentChunkConfig,
    RequirementChunkAnalysisPrompts
)

__all__ = [
    'ProcessType',
    'ProcessResult',
    'TaskStatus',
    'NodeStatus',
    'OCRPrompts',
    'RequirementAnalysisPrompts',
    'RuleExtractionPrompts',
    'TestCaseGenerationPrompts',
    'DocumentChunkConfig',
    'RequirementChunkAnalysisPrompts'
]

