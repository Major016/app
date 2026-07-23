"""
任务执行常量定义模块
定义任务执行过程中使用的所有常量
"""


class ProcessType:
    """
    处理类型常量
    
    用于标识任务执行过程中的不同处理阶段
    """
    DOC_PREPROCESS = 1  # 文档预处理
    IMAGE_PREPROCESS = 2  # 图片预处理
    IMAGE_PREPROCESS_DETAIL = 21  # 图片预处理过程数据（OCR结果等详细数据）
    DOCUMENT_CHUNK = 3  # 文档切片
    REQUIREMENT_ANALYSIS = 4  # 需求分析
    REQUIREMENT_ANALYSIS_CHUNK_RESULTS_MERGE_ANALYSIS = 41  # 需求分析结果合并,AI汇总及保存
    REQUIREMENT_ANALYSIS_RESULTS_PARSE = 42  # 需求分析结果解析并保存
    RULE_EXTRACTION = 5  # 规则提取
    CASE_GENERATION = 6  # 用例生成
    
    @classmethod
    def get_description(cls, process_type: int) -> str:
        """
        获取处理类型描述
        
        Args:
            process_type: 处理类型代码
            
        Returns:
            str: 处理类型描述
        """
        descriptions = {
            cls.DOC_PREPROCESS: "文档预处理",
            cls.IMAGE_PREPROCESS: "图片预处理",
            cls.IMAGE_PREPROCESS_DETAIL: "图片预处理过程数据",
            cls.DOCUMENT_CHUNK: "文档切片",
            cls.REQUIREMENT_ANALYSIS: "需求分析",
            cls.RULE_EXTRACTION: "规则提取",
            cls.CASE_GENERATION: "用例生成",
            cls.REQUIREMENT_ANALYSIS_RESULTS_PARSE: "需求分析结果解析并保存",
            cls.REQUIREMENT_ANALYSIS_CHUNK_RESULTS_MERGE_ANALYSIS: "需求分析结果汇总分析",
        }
        return descriptions.get(process_type, f"未知类型({process_type})")


class ProcessResult:
    """
    处理结果常量
    
    用于标识任务执行的结果状态
    """
    PROCESSING = 0  # 处理中
    SUCCESS = 1  # 成功
    FAILED = 2  # 失败
    
    @classmethod
    def get_description(cls, process_result: int) -> str:
        """
        获取处理结果描述
        
        Args:
            process_result: 处理结果代码
            
        Returns:
            str: 处理结果描述
        """
        descriptions = {
            cls.PROCESSING: "处理中",
            cls.SUCCESS: "成功",
            cls.FAILED: "失败",
        }
        return descriptions.get(process_result, f"未知状态({process_result})")


class TaskStatus:
    """
    任务状态常量
    
    用于节点返回的状态标识
    """
    SUCCESS = "success"
    FAILED = "failed"
    SKIPPED = "skipped"
    NO_IMAGES = "no_images"
    NO_CHUNK_NEEDED = "no_chunk_needed"


class NodeStatus:
    """
    节点执行状态常量
    
    用于标识节点的执行状态
    """
    SUCCESS = "success"  # 节点执行成功
    FAILED = "failed"  # 节点执行失败

