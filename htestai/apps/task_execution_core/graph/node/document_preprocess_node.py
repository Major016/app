"""
文档预处理节点
负责从Wiki加载文档内容并转换为Markdown格式
"""

from datetime import datetime
from typing import Dict, Any
from django.conf import settings

from apps.task_execution_core.state.task_execution_state import TaskExecutionState
from apps.task_execution_core.constant import ProcessType, TaskStatus, ProcessResult, NodeStatus
from apps.task_execution_core.util.common import TaskLogContext, TaskOSSUploader
from apps.models.task_management_model import TaskManagement
from apps.models.task_execution_log_model import TaskExecutionLog
from utils.common_utils import replace_emoticon_paths
from utils.logger_utils import get_logger
from utils.wiki.document_loader import load_wiki
from utils.oss_utils import get_oss_client

# 设置日志记录器
logger = get_logger('task_execution_core')

# 获取Wiki配置
wiki_config = getattr(settings, "WIKI_CONFIG", None)


def document_preprocess_node(state: TaskExecutionState) -> Dict[str, Any]:
    """
    阶段1: 文档预处理节点 - 获取wiki文档，转MD
    
    功能：
    1. 验证输入参数
    2. 缓存处理（如果开启）
       - 按wikiid查询最新已完成任务
       - 获取该任务的文档预处理日志
       - 从OSS下载缓存的markdown内容
       - 为新任务创建执行日志并上传到新位置
    3. 从Wiki加载文档内容（无缓存或缓存失败时）
    4. 转换为Markdown格式
    5. 上传文件到OSS
    6. 记录处理日志和进度
    
    Args:
        state: 任务执行状态
        
    Returns:
        TaskExecutionState: 更新后的状态
    """
    task_id = state.get('task_id', 'unknown')
    task_title = state.get('title', 'Unknown')
    created_by = state.get('created_by', 'system')
    
    logger.info(f"[{task_id}] 开始文档预处理: {task_title}")
    
    # 使用TaskLogContext统一管理日志，auto_update=False表示手动控制更新
    with TaskLogContext(task_id, ProcessType.DOC_PREPROCESS, created_by, auto_update=False) as log_ctx:
        # 1. 验证输入参数
        page_id = state.get('source_key')

        # 2. 查看是否需要使用缓存
        is_cache = state.get('is_cache', 0)

        if not page_id:
            error_msg = "缺少必需参数: source_key (Wiki页面ID)"
            logger.error(f"[{task_id}] {error_msg}")
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "doc_preprocess_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "文档预处理",
                "node_status": NodeStatus.FAILED,
                "current_node": "document_preprocess",
                "updated_at": datetime.now().isoformat()
            }
        
        logger.info(f"[{task_id}] Wiki页面ID: {page_id}")
        
        # 2. 验证Wiki配置
        if not wiki_config:
            error_msg = "Wiki配置未设置，请检查 settings.WIKI_CONFIG"
            logger.error(f"[{task_id}] {error_msg}")
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "doc_preprocess_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "文档预处理",
                "node_status": NodeStatus.FAILED,
                "current_node": "document_preprocess",
                "updated_at": datetime.now().isoformat()
            }
        
        # 3. 缓存逻辑处理
        if is_cache == 1:
            logger.info(f"[{task_id}] 使用缓存模式，尝试从已完成任务中获取文档预处理数据")
            
            # 3.1 按wikiid查询最新一个已完成的任务
            try:
                latest_task = TaskManagement.objects.filter(
                    source_key=page_id,
                    process_status='处理完成',
                    is_del=0
                ).exclude(
                    id=int(task_id)  # 排除当前任务自身
                ).order_by('-id').first()
                
                if latest_task:
                    logger.info(f"[{task_id}] 找到缓存任务: task_id={latest_task.id}")
                    
                    # 3.2 获取该任务的最新文档预处理日志
                    latest_doc_log = TaskExecutionLog.objects.filter(
                        task_id=latest_task.id,
                        process_type=ProcessType.DOC_PREPROCESS,
                        process_result=ProcessResult.SUCCESS
                    ).order_by('-id').first()
                    
                    if latest_doc_log and latest_doc_log.oss_path:
                        logger.info(
                            f"[{task_id}] 找到文档预处理日志: log_id={latest_doc_log.id}, "
                            f"oss_path={latest_doc_log.oss_path}"
                        )
                        
                        # 3.3 从OSS下载raw_markdown
                        try:
                            oss_client = get_oss_client()
                            oss_result = oss_client.get_object(latest_doc_log.oss_path)
                            raw_markdown = oss_result.read().decode('utf-8')
                            
                            if raw_markdown and raw_markdown.strip():
                                logger.info(
                                    f"[{task_id}] 成功从OSS获取缓存内容，长度: {len(raw_markdown)} 字符"
                                )
                                
                                # 3.4 为新任务创建执行日志并上传到OSS（保存在新任务目录下）
                                # 获取页面名称（从最新任务或使用默认值）
                                page_name = latest_task.source_name or "cached_document"
                                
                                # 更新日志为成功状态
                                log_ctx.update_success(
                                    detail=f"使用缓存成功，文档名称：{page_name}（来自任务{latest_task.title}）",
                                    oss_path=latest_doc_log.oss_path
                                )
                                
                                # 返回缓存的数据
                                logger.info(f"[{task_id}] 缓存处理成功，使用任务 {latest_task.id} 的数据")
                                return {
                                    **state,
                                    "raw_markdown": raw_markdown,
                                    "markdown_oss_path": latest_doc_log.oss_path,
                                    "doc_preprocess_status": TaskStatus.SUCCESS,
                                    "node_status": NodeStatus.SUCCESS,
                                    "current_node": "document_preprocess",
                                    "updated_at": datetime.now().isoformat()
                                }
                            else:
                                logger.warning(
                                    f"[{task_id}] 从OSS下载的缓存内容为空，将重新加载文档"
                                )
                        except Exception as e:
                            logger.warning(
                                f"[{task_id}] 从OSS获取缓存失败: {str(e)}，将重新加载文档",
                                exc_info=True
                            )
                    else:
                        logger.info(
                            f"[{task_id}] 未找到有效的文档预处理日志或OSS路径，将重新加载文档"
                        )
                else:
                    logger.info(f"[{task_id}] 未找到可用的缓存任务，将重新加载文档")
            except Exception as e:
                logger.warning(
                    f"[{task_id}] 缓存查询失败: {str(e)}，将重新加载文档",
                    exc_info=True
                )
        
        # 4. 加载wiki文档（使用MD解析器，直接返回markdown格式）
        try:
            wiki_docs = load_wiki([page_id], wiki_config, scene='embedding')
        except Exception as e:
            error_msg = f"加载Wiki文档失败: {str(e)}"
            logger.error(f"[{task_id}] {error_msg}", exc_info=True)
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "doc_preprocess_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "文档预处理",
                "node_status": NodeStatus.FAILED,
                "current_node": "document_preprocess",
                "updated_at": datetime.now().isoformat()
            }
        
        # 5. 验证返回结果
        if not wiki_docs or len(wiki_docs) == 0:
            error_msg = f"Wiki页面 {page_id} 未找到或无内容"
            logger.error(f"[{task_id}] {error_msg}")
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "doc_preprocess_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "文档预处理",
                "node_status": NodeStatus.FAILED,
                "current_node": "document_preprocess",
                "updated_at": datetime.now().isoformat()
            }

        # 6. 提取markdown内容
        raw_markdown = (
            replace_emoticon_paths(wiki_docs[0].page_content)
            if hasattr(wiki_docs[0], 'page_content') 
            else str(wiki_docs[0])
        )
        
        # 7. 验证内容
        if not raw_markdown or not raw_markdown.strip():
            error_msg = f"Wiki页面 {page_id} 内容为空"
            logger.warning(f"[{task_id}] {error_msg}")
        
        page_name = wiki_docs[0].metadata['title']
        markdown_length = len(raw_markdown)
        logger.info(f"[{task_id}] 成功加载Wiki文档，文档名称：{page_name}，内容长度: {markdown_length} 字符")
        
        # 8. 上传Markdown文件到OSS
        oss_uploader = TaskOSSUploader(task_id, log_ctx.get_log_id())
        oss_result = oss_uploader.upload_markdown(
            content=raw_markdown,
            page_name=page_name,
            file_prefix="raw_markdown"
        )
        
        markdown_oss_path = oss_result.get('oss_path', '')
        
        # 9. 更新日志状态为成功
        log_ctx.update_success(
            detail=f"文档预处理成功，文档名称：{page_name}",
            oss_path=markdown_oss_path
        )
        
        # 10. 返回更新后的状态
        return {
            **state,
            "raw_markdown": raw_markdown,
            "markdown_oss_path": markdown_oss_path,
            "doc_preprocess_status": TaskStatus.SUCCESS,
            "node_status": NodeStatus.SUCCESS,
            "current_node": "document_preprocess",
            "updated_at": datetime.now().isoformat()
        }

