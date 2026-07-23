
from typing import TypedDict, Annotated, Dict, List, Optional
from operator import add


class TaskExecutionState(TypedDict):
    """批处理任务工作流的状态定义"""
    # 任务基本信息
    task_id: str  # 任务ID
    title: str  # 任务标题
    task_type: str  # 任务类型：需求分析|规则程序|用例生成
    analysis_type: int  # 文本分析方式：1-全文|2-切片
    process_mode: int  # 处理方式：1-批量处理|2-即时聊天
    process_status: str  # 处理状态：待处理|处理中|处理完成
    is_cache: int  # 是否使用缓存
    
    # 节点执行状态
    node_status: Optional[str]  # 节点执行状态：success|failed
    current_node: Optional[str]  # 当前执行的节点名称
    
    # 产品相关字段
    product_name: str  # 产品名称
    source_key: Optional[str]  # Wiki页面ID
    source_name: Optional[str]  # Wiki页面title名称

    # 需求相关字段
    requester: str  # 需求提出人中文名
    req_no: Optional[str]  # REQ编号
    req_name: Optional[str]  # REQ名称
    
    # 模型相关字段
    text_model: Optional[str]  # 文本模型
    vl_model: Optional[str]  # 视觉语言模型
    
    # 时间相关字段
    started_at: Optional[str]  # 开始时间
    completed_at: Optional[str]  # 完成时间
    duration: Optional[int]  # 处理耗时（秒）
    created_at: Optional[str]  # 创建时间
    updated_at: Optional[str]  # 更新时间
    
    # 审计字段
    created_by: Optional[str]  # 创建人中文名
    updated_by: Optional[str]  # 更新人中文名

    # 阶段1: 文档预处理
    raw_markdown: Optional[str]  # 原始MD文档内容
    markdown_oss_path: Optional[str]  # MD文档在OSS的存储路径
    doc_preprocess_status: Optional[str]  # 文档预处理状态

    # 阶段2: 图片预处理
    image_urls: Annotated[List[str], add]  # 提取的图片URL列表
    image_ocr_results: Dict[str, str]  # 图片OCR结果映射 {url: description}
    markdown_with_images: Optional[str]  # 带图片描述的MD文档
    image_preprocess_status: Optional[str]  # 图片预处理状态

    # 阶段3: 文档切片
    document_chunks: Annotated[List[str], add]  # 文档切片列表
    chunk_oss_paths: Annotated[List[str], add]  # 切片在OSS的存储路径列表
    chunk_status: Optional[str]  # 切片状态

    # 阶段4: 需求分析
    analysis_results: Annotated[List[str], add]  # 分析结果列表（切片分析时）
    final_analysis_result: Optional[str]  # 最终合并的分析结果
    analysis_oss_path: Optional[str]  # 分析结果在OSS的存储路径
    analysis_status: Optional[str]  # 需求分析状态
    failed_chunks: Annotated[List[str], add]  # 失败的切片路径列表

    # 错误信息
    error_message: Optional[str]  # 错误信息
    error_stage: Optional[str]  # 错误发生的阶段
