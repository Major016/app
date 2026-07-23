"""
图片预处理节点
负责提取图片URL、OCR识别并生成带图片描述的Markdown
"""

import re
import json
from datetime import datetime
from typing import Dict, List, Optional
from django.conf import settings
from langchain_core.messages import SystemMessage, HumanMessage
from langchain_openai import ChatOpenAI

from apps.task_execution_core.state.task_execution_state import TaskExecutionState
from apps.task_execution_core.constant import ProcessType, TaskStatus, ProcessResult, NodeStatus
from apps.task_execution_core.util.common import (
    TaskLogContext,
    TaskOSSUploader,
    get_ocr_system_prompt,
    get_ocr_user_prompt
)
from apps.models.task_management_model import TaskManagement
from apps.models.task_execution_log_model import TaskExecutionLog
from utils.common_utils import insert_ocr_descriptions
from utils.logger_utils import get_logger
from utils.wiki.extract_wiki_urls import extract_wiki_urls_from_md
from utils.wiki.wiki_image_processor import fetch_image_from_wiki_url
from utils.oss_utils import get_oss_client

# 设置日志记录器
logger = get_logger('task_execution_core')


def _create_vl_llm_instance(model_name: str) -> Optional[ChatOpenAI]:
    """
    创建VL模型LLM实例
    
    Args:
        model_name: 模型名称
        
    Returns:
        Optional[ChatOpenAI]: 配置好的LLM实例，失败返回None
        
    Raises:
        ValueError: 当配置不完整时抛出
    """
    model_cfg = getattr(settings, "LLM_MODEL_CONFIGS", None)
    
    if not isinstance(model_cfg, dict) or not model_cfg:
        raise ValueError("模型未配置: settings.LLM_MODEL_CONFIGS 必须为非空字典")
    
    base_url = model_cfg.get("base_url")
    api_key = model_cfg.get("api_key")
    
    if not base_url or not api_key:
        raise ValueError("模型配置不完整: base_url 或 api_key 缺失")
    
    logger.debug(f"创建VL LLM实例: model={model_name}, api_base={base_url}")
    
    return ChatOpenAI(
        model=model_name,
        openai_api_key=api_key,
        openai_api_base=base_url,
        temperature=0,
    )


def _extract_image_urls(markdown_content: str) -> List[str]:
    """
    从Markdown内容中提取图片URL
    
    Args:
        markdown_content: Markdown文本内容
        
    Returns:
        List[str]: 图片URL列表
    """
    image_urls = []
    
    # 匹配markdown图片语法: ![alt](url)
    image_pattern = r'!\[([^\]]*)\]\(([^)]+)\)'
    matches = re.findall(image_pattern, markdown_content)
    image_urls = [match[1].strip() for match in matches if match[1]]
    
    # 提取wiki URL格式的图片
    wiki_urls = extract_wiki_urls_from_md(markdown_content)
    for url in wiki_urls:
        if url not in image_urls:
            image_urls.append(url)
    
    return image_urls


def _perform_ocr_on_images(image_urls: List[str], vl_model: str, task_id: str) -> Dict[str, str]:
    """
    对图片列表执行OCR识别
    
    Args:
        image_urls: 图片URL列表
        vl_model: VL模型名称
        task_id: 任务ID
        
    Returns:
        Dict[str, str]: URL到OCR描述的映射 {url: description}
    """
    ocr_results = {}
    
    if not image_urls:
        return ocr_results
    
    # 创建VL LLM实例
    try:
        llm = _create_vl_llm_instance(vl_model)
    except Exception as e:
        logger.error(f"[{task_id}] 创建VL模型实例失败: {str(e)}")
        return ocr_results
    
    # 逐个处理图片
    for idx, url in enumerate(image_urls, 1):
        try:
            logger.info(f"[{task_id}] 处理图片 {idx}/{len(image_urls)}: {url}")
            
            # 下载图片并转base64
            base64_data = fetch_image_from_wiki_url(url)
            
            if not base64_data:
                logger.warning(f"[{task_id}] 图片下载失败，跳过: {url}")
                continue

            if '/images/icons/emoticons/' in url:
                logger.info(f"[{task_id}] 图片为ico-emoticons，跳过: {url}")
                continue
            
            # 获取OCR系统提示词
            ocr_system_prompt = get_ocr_system_prompt()
            
            # 获取OCR用户提示词
            ocr_user_prompt = get_ocr_user_prompt()
            
            # 构建多模态消息
            messages = [
                SystemMessage(content=ocr_system_prompt),
                HumanMessage(content=[
                    {"type": "text", "text": ocr_user_prompt},
                    {"type": "image_url", "image_url": {"url": f"data:image/png;base64,{base64_data}"}}
                ])
            ]
            
            # 调用VL模型进行OCR
            response = llm.invoke(messages)
            ocr_description = response.content.strip()
            logger.info(f"[{task_id}, {idx}, {url}] OCR结果: {ocr_description}")
            # 清理可能的代码块标记
            if ocr_description.startswith('```markdown'):
                ocr_description = ocr_description[len('```markdown'):].strip()
            if ocr_description.startswith('```'):
                ocr_description = ocr_description[3:].strip()
            if ocr_description.endswith('```'):
                ocr_description = ocr_description[:-3].strip()
            
            ocr_results[url] = ocr_description
            logger.info(f"[{task_id}] 图片OCR完成 {idx}/{len(image_urls)}")
            
        except Exception as e:
            logger.error(f"[{task_id}] 图片OCR失败 {url}: {str(e)}", exc_info=True)
            # 继续处理其他图片
    
    return ocr_results



def image_preprocess_node(state: TaskExecutionState) -> TaskExecutionState:
    """
    阶段2: 图片预处理节点 - 提取图片URL、OCR识别、插入描述
    
    功能：
    1. 缓存处理（如果开启）
       - 按wikiid查询最新已完成任务
       - 获取该任务的图片预处理日志
       - 从OSS下载缓存的markdown_with_images和OCR结果
       - 为新任务创建执行日志并上传到新位置
    2. 从Markdown中提取图片URL（无缓存或缓存失败时）
    3. 下载图片并转换为base64
    4. 使用VL模型进行OCR识别
    5. 将OCR描述插入到Markdown中
    6. 上传到OSS并保存日志
    
    Args:
        state: 任务执行状态
        
    Returns:
        TaskExecutionState: 更新后的状态
    """
    task_id = state.get('task_id', 'unknown')
    task_title = state.get('title', 'Unknown')
    vl_model = state.get('vl_model', 'pub_qwen3-vl-plus_bailian')
    created_by = state.get('created_by', 'system')

    logger.info(f"[{task_id}] 开始图片预处理: {task_title}")
    
    # 使用TaskLogContext统一管理主日志，auto_update=False表示手动控制更新
    with TaskLogContext(task_id, ProcessType.IMAGE_PREPROCESS, created_by, auto_update=False) as log_ctx:
        # 1. 获取原始Markdown
        raw_markdown = state.get('raw_markdown')
        if not raw_markdown:
            logger.warning(f"[{task_id}] 没有原始Markdown文档，跳过图片处理")
            log_ctx.update_success("无Markdown内容，跳过图片处理")
            
            return {
                **state,
                "image_urls": [],
                "image_ocr_results": {},
                "markdown_with_images": raw_markdown,
                "image_preprocess_status": TaskStatus.SKIPPED,
                "node_status": NodeStatus.SUCCESS,
                "current_node": "image_preprocess",
                "updated_at": datetime.now().isoformat()
            }

        # 2. 缓存逻辑处理
        is_cache = state.get('is_cache', 0)
        page_id = state.get('source_key')
        
        if is_cache == 1 and page_id:
            logger.info(f"[{task_id}] 使用缓存模式，尝试从已完成任务中获取图片预处理数据")
            
            # 2.1 按wikiid查询最新一个已完成的任务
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
                    
                    # 2.2 获取该任务的最新图片预处理日志
                    latest_image_log = TaskExecutionLog.objects.filter(
                        task_id=latest_task.id,
                        process_type=ProcessType.IMAGE_PREPROCESS,
                        process_result=ProcessResult.SUCCESS
                    ).order_by('-id').first()
                    
                    # 2.3 获取OCR详细数据日志
                    latest_ocr_detail_log = TaskExecutionLog.objects.filter(
                        task_id=latest_task.id,
                        process_type=ProcessType.IMAGE_PREPROCESS_DETAIL,
                        process_result=ProcessResult.SUCCESS
                    ).order_by('-id').first()
                    
                    if latest_image_log and latest_image_log.oss_path:
                        logger.info(
                            f"[{task_id}] 找到图片预处理日志: log_id={latest_image_log.id}, "
                            f"oss_path={latest_image_log.oss_path}"
                        )
                        
                        # 2.4 从OSS下载markdown_with_images和OCR结果
                        try:
                            oss_client = get_oss_client()
                            
                            # 下载markdown_with_images
                            markdown_result = oss_client.get_object(latest_image_log.oss_path)
                            markdown_with_images = markdown_result.read().decode('utf-8')
                            
                            # 下载OCR结果（如果存在）
                            ocr_results = {}
                            image_urls = []
                            
                            if latest_ocr_detail_log and latest_ocr_detail_log.oss_path:
                                try:
                                    ocr_result = oss_client.get_object(latest_ocr_detail_log.oss_path)
                                    ocr_data = ocr_result.read().decode('utf-8')
                                    ocr_results = json.loads(ocr_data)
                                    image_urls = list(ocr_results.keys())
                                    logger.info(
                                        f"[{task_id}] 成功获取OCR缓存结果，"
                                        f"包含 {len(ocr_results)} 个图片识别结果"
                                    )
                                except Exception as e:
                                    logger.warning(
                                        f"[{task_id}] 获取OCR详细数据失败: {str(e)}，"
                                        f"将使用空的OCR结果",
                                        exc_info=True
                                    )
                            
                            if markdown_with_images and markdown_with_images.strip():
                                logger.info(
                                    f"[{task_id}] 成功从OSS获取缓存内容，"
                                    f"长度: {len(markdown_with_images)} 字符"
                                )
                                
                                # 2.5 为新任务创建执行日志并上传到OSS
                                
                                # 上传OCR详细数据（如果有）
                                if ocr_results:
                                    with TaskLogContext(
                                        task_id,
                                        ProcessType.IMAGE_PREPROCESS_DETAIL,
                                        created_by,
                                        initial_detail="图片预处理过程数据（缓存）",
                                        auto_update=False
                                    ) as ocr_log_ctx:
                                        ocr_result_oss_path = latest_ocr_detail_log.oss_path
                                        
                                        ocr_log_ctx.update_success(
                                            detail=f"使用缓存成功，OCR结果 {len(ocr_results)} 张图片（来自任务{latest_task.title}）",
                                            oss_path=ocr_result_oss_path
                                        )
                                
                                # 更新日志为成功状态
                                log_ctx.update_success(
                                    detail=f"使用缓存成功，识别 {len(ocr_results)} 张图片（来自任务{latest_task.title}）",
                                    oss_path=latest_image_log.oss_path
                                )
                                
                                # 返回缓存的数据
                                logger.info(f"[{task_id}] 缓存处理成功，使用任务 {latest_task.id} 的数据")
                                return {
                                    **state,
                                    "image_urls": image_urls,
                                    "image_ocr_results": ocr_results,
                                    "markdown_with_images": markdown_with_images,
                                    "image_preprocess_status": TaskStatus.SUCCESS,
                                    "node_status": NodeStatus.SUCCESS,
                                    "current_node": "image_preprocess",
                                    "updated_at": datetime.now().isoformat()
                                }
                            else:
                                logger.warning(
                                    f"[{task_id}] 从OSS下载的缓存内容为空，将重新处理图片"
                                )
                        except Exception as e:
                            logger.warning(
                                f"[{task_id}] 从OSS获取缓存失败: {str(e)}，将重新处理图片",
                                exc_info=True
                            )
                    else:
                        logger.info(
                            f"[{task_id}] 未找到有效的图片预处理日志或OSS路径，将重新处理图片"
                        )
                else:
                    logger.info(f"[{task_id}] 未找到可用的缓存任务，将重新处理图片")
            except Exception as e:
                logger.warning(
                    f"[{task_id}] 缓存查询失败: {str(e)}，将重新处理图片",
                    exc_info=True
                )

        # 3. 提取图片URL（正常流程）
        image_urls = _extract_image_urls(raw_markdown)
        logger.info(f"任务:{task_id} 中图片URL：[{image_urls}]")

        if not image_urls:
            logger.info(f"[{task_id}] 文档中没有图片，跳过图片处理")
            log_ctx.update_success("文档中没有图片")
            
            return {
                **state,
                "image_urls": [],
                "image_ocr_results": {},
                "markdown_with_images": raw_markdown,
                "image_preprocess_status": TaskStatus.NO_IMAGES,
                "node_status": NodeStatus.SUCCESS,
                "current_node": "image_preprocess",
                "updated_at": datetime.now().isoformat()
            }

        logger.info(f"[{task_id}] 找到 {len(image_urls)} 个图片URL")

        # 4. 执行OCR识别
        ocr_results = _perform_ocr_on_images(image_urls, vl_model, task_id)
        logger.info(f"[{task_id}] OCR识别完成: {len(ocr_results)}/{len(image_urls)} 张图片")

        # 5. 保存OCR过程数据（使用独立的日志上下文）
        with TaskLogContext(
            task_id, 
            ProcessType.IMAGE_PREPROCESS_DETAIL, 
            created_by,
            initial_detail="图片预处理过程数据",
            auto_update=False
        ) as ocr_log_ctx:
            # 6. 上传OCR结果到OSS（JSON格式，用于调试和追溯）
            ocr_result_oss_path = ""
            if ocr_results:
                ocr_uploader = TaskOSSUploader(task_id, ocr_log_ctx.get_log_id())
                ocr_oss_result = ocr_uploader.upload_json(
                    data=ocr_results,
                    file_prefix="ocr_results"
                )
                ocr_result_oss_path = ocr_oss_result.get('oss_path', '')
            
            # 7. 更新OCR过程数据日志状态
            ocr_log_ctx.update_success(
                detail=f"OCR过程数据保存成功，识别 {len(ocr_results)}/{len(image_urls)} 张图片，保存为图片地址及图片OCR结果",
                oss_path=ocr_result_oss_path
            )

        # 8. 插入OCR描述到Markdown
        markdown_with_images = insert_ocr_descriptions(raw_markdown, ocr_results)
        logger.info(f"[{task_id}] OCR描述插入完成")

        # 9. 上传最终Markdown到OSS
        oss_uploader = TaskOSSUploader(task_id, log_ctx.get_log_id())
        oss_result = oss_uploader.upload_markdown(
            content=markdown_with_images,
            page_name="document_with_images",
            file_prefix="markdown_with_images"
        )
        
        markdown_oss_path = oss_result.get('oss_path', '')

        # 10. 更新主日志状态为成功
        log_ctx.update_success(
            detail=f"图片预处理成功，识别 {len(ocr_results)}/{len(image_urls)} 张图片，并将OCR描述插入到MD文档中",
            oss_path=markdown_oss_path
        )

        # 11. 返回更新后的状态
        return {
            **state,
            "image_urls": image_urls,
            "image_ocr_results": ocr_results,
            "markdown_with_images": markdown_with_images,
            "image_preprocess_status": TaskStatus.SUCCESS,
            "node_status": NodeStatus.SUCCESS,
            "current_node": "image_preprocess",
            "updated_at": datetime.now().isoformat()
        }

