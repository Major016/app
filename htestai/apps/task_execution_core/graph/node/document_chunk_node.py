"""
文档切片节点
负责将Markdown文档按照标题层级和大小进行智能切分
"""

import json
from datetime import datetime
from typing import List, Dict, Any

from apps.task_execution_core.state.task_execution_state import TaskExecutionState
from apps.task_execution_core.constant import ProcessType, TaskStatus, DocumentChunkConfig, NodeStatus
from apps.task_execution_core.util.common import TaskLogContext, TaskOSSUploader
from apps.models.common_config_model import CommonConfig
from utils.logger_utils import get_logger
from utils.markdown.langchain_split_markdown import split_markdown_by_headers

# 设置日志记录器
logger = get_logger('task_execution_core')


def _get_chunk_config(state: TaskExecutionState) -> Dict[str, Any]:
    """
    获取文档切片配置参数
    
    优先从数据库加载配置，如果数据库中没有配置则使用默认值。
    
    数据库配置格式（JSON）：
    {
        "max_chunk_size": 8000,
        "chunk_overlap": 200
    }
    
    Args:
        state: 任务执行状态
        
    Returns:
        Dict[str, Any]: 切片配置参数
            - max_chunk_size: 最大块大小（字符数）
            - chunk_overlap: 块间重叠大小（字符数）
            - need_chunk: 是否需要切片
    """
    # 从state中获取分析类型
    analysis_type = state.get('analysis_type', 1)  # 1-全文|2-切片

    # 根据分析类型决定是否需要切片
    need_chunk = (analysis_type == 2)

    # 默认切片配置
    max_chunk_size = DocumentChunkConfig.DEFAULT_MAX_CHUNK_SIZE
    chunk_overlap = DocumentChunkConfig.DEFAULT_CHUNK_OVERLAP

    # 尝试从数据库加载配置
    try:
        config_record = CommonConfig.objects.filter(
            config_key=DocumentChunkConfig.DB_CONFIG_KEY,
            is_enabled=1,
            is_del=0
        ).first()

        if config_record and config_record.config_value:
            # 解析JSON配置
            db_config = json.loads(config_record.config_value)

            # 从数据库配置中获取参数，如果没有则使用默认值
            max_chunk_size = db_config.get('max_chunk_size', max_chunk_size)
            chunk_overlap = db_config.get('chunk_overlap', chunk_overlap)

            logger.info(
                f"成功从数据库加载切片配置: "
                f"max_chunk_size={max_chunk_size}, chunk_overlap={chunk_overlap}"
            )
        else:
            logger.info(
                f"数据库中未找到切片配置，使用默认值: "
                f"max_chunk_size={max_chunk_size}, chunk_overlap={chunk_overlap}"
            )

    except json.JSONDecodeError as e:
        logger.warning(f"解析切片配置JSON失败: {str(e)}，使用默认值")
    except Exception as e:
        logger.warning(f"获取切片配置失败: {str(e)}，使用默认值")

    config = {
        'max_chunk_size': max_chunk_size,
        'chunk_overlap': chunk_overlap,
        'need_chunk': need_chunk
    }

    return config


def _perform_document_chunking(
        markdown_content: str,
        max_chunk_size: int,
        chunk_overlap: int,
        task_id: str,
        image_ocr_results: Dict[str, str]
) -> List[Dict[str, Any]]:
    """
    执行文档切片操作
    
    使用智能切片算法，按照标题层级和大小进行切分，
    保护表格完整性，并在块间添加重叠内容以保持上下文连续性。
    切片后会进行智能合并，将小块合并成更大的块，直到接近max_chunk_size。
    
    Args:
        markdown_content: Markdown文本内容
        max_chunk_size: 最大块大小（字符数）
        chunk_overlap: 块间重叠大小（字符数）
        task_id: 任务ID
        image_ocr_results: 图片OCR识别结果字典
        
    Returns:
        List[Dict[str, Any]]: 切分后的文档块列表，每个块包含chunk_id、content、metadata、context_path、size等字段
        
    Raises:
        ValueError: 当文档内容为空时抛出
    """
    if not markdown_content or not markdown_content.strip():
        raise ValueError("文档内容为空，无法进行切片")

    logger.info(
        f"[{task_id}] 开始文档切片: "
        f"content_length={len(markdown_content)}, "
        f"max_chunk_size={max_chunk_size}, "
        f"chunk_overlap={chunk_overlap}"
    )

    try:
        # 调用切片工具函数
        chunks = split_markdown_by_headers(markdown_content, True, image_ocr_results, max_chunk_size, chunk_overlap)

        if not chunks:
            logger.warning(f"[{task_id}] 切片结果为空，将返回原始内容作为单个块")
            # 返回符合格式的单个块
            return [{
                "chunk_id": "0",
                "content": markdown_content,
                "metadata": {"start_line": 0, "end_line": markdown_content.count('\n')},
                "context_path": "Document Root",
                "size": len(markdown_content.encode('utf-8'))
            }]

        logger.info(
            f"[{task_id}] 初始切片完成: "
            f"chunk_count={len(chunks)}, "
            f"chunk_sizes={[chunk.get('size', 0) for chunk in chunks]}"
        )

        # 对切片进行智能合并
        merged_chunks = _merge_chunks_by_size(chunks, max_chunk_size, task_id)

        logger.info(
            f"[{task_id}] 文档切片合并完成: "
            f"原始块数={len(chunks)}, "
            f"合并后块数={len(merged_chunks)}, "
            f"合并后chunk_sizes={[chunk.get('size', 0) for chunk in merged_chunks]}"
        )

        return merged_chunks

    except Exception as e:
        logger.error(f"[{task_id}] 文档切片失败: {str(e)}", exc_info=True)
        # 切片失败时，返回原始内容作为单个块
        logger.warning(f"[{task_id}] 使用原始内容作为单个块")
        return [{
            "chunk_id": "0",
            "content": markdown_content,
            "metadata": {"start_line": 0, "end_line": markdown_content.count('\n')},
            "context_path": "Document Root",
            "size": len(markdown_content.encode('utf-8'))
        }]


def _merge_chunks_by_size(
        chunks: List[Dict[str, Any]],
        max_chunk_size: int,
        task_id: str
) -> List[Dict[str, Any]]:
    """
    按大小合并切片块
    
    将小的切片按顺序合并，确保合并后的块大小尽可能接近但不超过max_chunk_size。
    合并时会保留第一个块的metadata和context_path信息。
    
    Args:
        chunks: 原始切片列表
        max_chunk_size: 最大块大小（字节数）
        task_id: 任务ID
        
    Returns:
        List[Dict[str, Any]]: 合并后的切片列表
    """
    if not chunks:
        return []
    
    merged_chunks = []
    current_merged_chunk = None
    merged_chunk_id = 0
    
    for chunk in chunks:
        chunk_content = chunk.get('content', '')
        
        # 如果当前没有正在合并的块，创建新的合并块
        if current_merged_chunk is None:
            current_merged_chunk = {
                "chunk_id": str(merged_chunk_id),
                "content": chunk_content,
                "metadata": chunk.get('metadata', {}).copy(),
                "context_path": chunk.get('context_path', 'Document Root'),
                "size": chunk.get('size', 0)
            }
        else:
            # 尝试将当前块合并到正在处理的块中
            # 合并内容并计算实际大小
            merged_content = current_merged_chunk['content'] + '\n\n' + chunk_content
            merged_size = len(merged_content.encode('utf-8'))
            
            # 如果合并后不超过max_chunk_size，则进行合并
            if merged_size <= max_chunk_size:
                current_merged_chunk['content'] = merged_content
                current_merged_chunk['size'] = merged_size
                
                # 更新metadata中的end_line
                if 'end_line' in chunk.get('metadata', {}):
                    current_merged_chunk['metadata']['end_line'] = chunk['metadata']['end_line']
            else:
                # 如果合并后超过max_chunk_size，保存当前合并块，开始新的合并
                merged_chunks.append(current_merged_chunk)
                merged_chunk_id += 1
                
                # 开始新的合并块
                current_merged_chunk = {
                    "chunk_id": str(merged_chunk_id),
                    "content": chunk_content,
                    "metadata": chunk.get('metadata', {}).copy(),
                    "context_path": chunk.get('context_path', 'Document Root'),
                    "size": chunk.get('size', 0)
                }
    
    # 添加最后一个合并块
    if current_merged_chunk is not None:
        merged_chunks.append(current_merged_chunk)
    
    logger.info(
        f"[{task_id}] 块合并统计: "
        f"原始块数={len(chunks)}, "
        f"合并后块数={len(merged_chunks)}, "
        f"平均合并比例={len(chunks)/len(merged_chunks):.2f}:1"
    )
    
    return merged_chunks


def document_chunk_node(state: TaskExecutionState) -> TaskExecutionState:
    """
    阶段3: 文档切片节点 - 将文档按标题层级和大小智能切分
    
    功能：
    1. 获取切片配置（根据analysis_type判断是否需要切片）
    2. 从state中获取待切片的Markdown文档
    3. 使用智能切片算法进行文档切分
    4. 将切片上传到OSS并记录路径
    5. 保存切片元数据和统计信息
    6. 记录处理日志
    
    切片算法特性：
    - 按照标题层级递归切分（支持6级标题）
    - 保护表格完整性，避免切断表格
    - 支持块间重叠，保持上下文连续性
    - 自动合并过小的块
    
    Args:
        state: 任务执行状态
        
    Returns:
        TaskExecutionState: 更新后的状态
    """
    task_id = state.get('task_id', 'unknown')
    task_title = state.get('title', 'Unknown')
    image_ocr_results = state.get('image_ocr_results', None)
    created_by = state.get('created_by', 'system')

    logger.info(f"[{task_id}] 开始文档切片: {task_title}")

    # 使用TaskLogContext统一管理日志，auto_update=False表示手动控制更新
    with TaskLogContext(task_id, ProcessType.DOCUMENT_CHUNK, created_by, auto_update=False) as log_ctx:
        # 1. 获取切片配置
        chunk_config = _get_chunk_config(state)
        need_chunk = chunk_config['need_chunk']

        if not need_chunk:
            logger.info(f"[{task_id}] 分析类型为全文分析，跳过切片处理")
            log_ctx.update_success("全文分析模式，无需切片")

            return {
                **state,
                "document_chunks": [],
                "chunk_oss_paths": [],
                "chunk_status": TaskStatus.NO_CHUNK_NEEDED,
                "node_status": NodeStatus.SUCCESS,
                "current_node": "document_chunk",
                "updated_at": datetime.now().isoformat()
            }

        # 2. 获取待切片的文档
        # 优先使用带图片描述的文档，如果没有则使用原始文档
        markdown_content = state.get('raw_markdown') or state.get('markdown_with_images')

        if not markdown_content:
            error_msg = "没有可切片的文档内容"
            logger.error(f"[{task_id}] {error_msg}")
            log_ctx.update_failed(error_msg)

            return {
                **state,
                "chunk_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "文档切片",
                "node_status": NodeStatus.FAILED,
                "current_node": "document_chunk",
                "updated_at": datetime.now().isoformat()
            }

        logger.info(f"[{task_id}] 待切片文档长度: {len(markdown_content)} 字符")

        # 3. 执行文档切片
        try:
            chunks = _perform_document_chunking(
                markdown_content=markdown_content,
                image_ocr_results=image_ocr_results,
                max_chunk_size=chunk_config['max_chunk_size'],
                chunk_overlap=chunk_config['chunk_overlap'],
                task_id=task_id
            )
        except Exception as e:
            error_msg = f"文档切片失败: {str(e)}"
            logger.error(f"[{task_id}] {error_msg}", exc_info=True)
            log_ctx.update_failed(error_msg)

            return {
                **state,
                "chunk_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "文档切片",
                "node_status": NodeStatus.FAILED,
                "current_node": "document_chunk",
                "updated_at": datetime.now().isoformat()
            }

        logger.info(f"[{task_id}] 文档切片完成，共 {len(chunks)} 个切片")

        # 4. 构建切片元数据
        chunk_metadata = {
            'task_id': task_id,
            'chunk_count': len(chunks),
            'chunk_config': chunk_config,
            'chunk_sizes': [chunk.get('size', 0) for chunk in chunks],
            'chunks': chunks,
            'created_at': datetime.now().isoformat()
        }

        # 5. 上传切片元数据到OSS
        metadata_uploader = TaskOSSUploader(task_id, log_ctx.get_log_id())
        metadata_result = metadata_uploader.upload_json(
            data=chunk_metadata,
            file_prefix="chunk_metadata"
        )

        metadata_oss_path = metadata_result.get('oss_path', '')

        # 6. 更新日志状态为成功
        log_ctx.update_success(
            detail=f"文档切片成功，共 {len(chunks)} 个切片，上传成功",
            oss_path=metadata_oss_path
        )

        # 8. 返回更新后的状态
        return {
            **state,
            "document_chunks": chunks,
            "metadata_oss_path": metadata_oss_path,
            "chunk_status": TaskStatus.SUCCESS,
            "node_status": NodeStatus.SUCCESS,
            "current_node": "document_chunk",
            "updated_at": datetime.now().isoformat()
        }
