"""
需求分析结果解析节点
负责解析AI返回的JSON结果并保存到数据库
"""

import json
import re
from datetime import datetime
from typing import Optional, Dict, Any, List
from decimal import Decimal

from apps.task_execution_core.state.task_execution_state import TaskExecutionState
from apps.task_execution_core.constant import ProcessType, TaskStatus, NodeStatus
from apps.task_execution_core.util.common import TaskLogContext
from apps.task_execution_core.util.common.oss_uploader import TaskOSSUploader
from apps.models.task_requirement_analysis_model import TaskRequirementAnalysis
from apps.models.task_requirement_highlight_risk_model import TaskRequirementHighlightRisk
from apps.models.task_requirement_score_detail_model import TaskRequirementScoreDetail
from utils.logger_utils import get_logger

# 设置日志记录器
logger = get_logger('task_execution_core')


def _extract_json_from_text(text: str) -> Optional[Dict[str, Any]]:
    """
    从文本中提取JSON对象
    
    尝试从文本中提取JSON内容，支持以下格式：
    1. 纯JSON字符串
    2. 包含在代码块中的JSON（```json ... ```）
    3. 包含在普通代码块中的JSON（``` ... ```）
    
    Args:
        text: 包含JSON的文本
        
    Returns:
        Optional[Dict[str, Any]]: 解析后的JSON字典，如果解析失败返回None
    """
    if not text:
        return None
    
    # 尝试直接解析
    try:
        return json.loads(text.strip())
    except json.JSONDecodeError:
        pass
    
    # 尝试提取代码块中的JSON
    # 匹配 ```json ... ``` 或 ``` ... ```
    code_block_pattern = r'```(?:json)?\s*\n?(.*?)\n?```'
    matches = re.findall(code_block_pattern, text, re.DOTALL | re.IGNORECASE)
    
    for match in matches:
        try:
            return json.loads(match.strip())
        except json.JSONDecodeError:
            continue
    
    # 尝试提取大括号之间的内容
    brace_pattern = r'\{[^{}]*(?:\{[^{}]*\}[^{}]*)*\}'
    matches = re.findall(brace_pattern, text, re.DOTALL)
    
    for match in matches:
        try:
            return json.loads(match)
        except json.JSONDecodeError:
            continue
    
    logger.warning("无法从文本中提取有效的JSON")
    return None


def _save_requirement_analysis(
    task_id: str,
    analysis_data: Dict[str, Any],
    created_by: str
) -> Optional[int]:
    """
    保存需求分析基本信息到数据库
    
    Args:
        task_id: 任务ID
        analysis_data: 分析结果数据
        created_by: 创建人
        
    Returns:
        Optional[int]: 保存后的analysis_id，如果保存失败返回None
    """
    try:
        # 准备数据
        requirement_overview = analysis_data.get('requirementOverview', '')
        total_score_with_format = analysis_data.get('totalScoreWithFormat', '')
        quality_rating = analysis_data.get('qualityRating', '')
        core_suggestion = analysis_data.get('coreSuggestion', '')
        
        # 使用get_or_create，如果已存在则更新
        analysis, created = TaskRequirementAnalysis.objects.get_or_create(
            task_id=int(task_id),
            defaults={
                'requirement_overview': requirement_overview,
                'total_score': total_score_with_format,
                'quality_rating': quality_rating,
                'core_suggestion': core_suggestion,
                'created_by': created_by,
                'updated_by': created_by,
                'is_del': 0
            }
        )
        
        # 如果已存在，则更新
        if not created:
            analysis.requirement_overview = requirement_overview
            analysis.total_score = total_score_with_format
            analysis.quality_rating = quality_rating
            analysis.core_suggestion = core_suggestion
            analysis.updated_by = created_by
            analysis.save()
            logger.info(f"[{task_id}] 更新需求分析基本信息，analysis_id: {analysis.id}")
        else:
            logger.info(f"[{task_id}] 创建需求分析基本信息，analysis_id: {analysis.id}")
        
        return analysis.id
        
    except Exception as e:
        logger.error(f"[{task_id}] 保存需求分析基本信息失败: {str(e)}", exc_info=True)
        return None


def _save_highlight_risks(
    analysis_id: int,
    highlight_list: List[Dict[str, Any]],
    risk_list: List[Dict[str, Any]],
    task_id: str,
    created_by: str
) -> None:
    """
    保存亮点和风险信息到数据库
    
    Args:
        analysis_id: 需求分析ID
        highlight_list: 亮点列表
        risk_list: 风险列表
        task_id: 任务ID
        created_by: 创建人
    """
    try:
        # 先删除该analysis_id下的所有旧记录（软删除）
        TaskRequirementHighlightRisk.objects.filter(
            analysis_id=analysis_id,
            is_del=0
        ).update(is_del=1, updated_by=created_by)
        
        # 保存亮点（type=1）
        for index, highlight in enumerate(highlight_list, start=1):
            try:
                TaskRequirementHighlightRisk.objects.create(
                    analysis_id=analysis_id,
                    type=1,  # 亮点
                    category=highlight.get('category', ''),
                    sub_category=highlight.get('subCategory', ''),
                    severity_level=None,  # 亮点没有严重程度
                    description=highlight.get('description', ''),
                    source_quote=highlight.get('sourceQuote', ''),
                    improvement_suggestion=highlight.get('improvementSuggestion', ''),
                    sort_order=index,
                    created_by=created_by,
                    updated_by=created_by,
                    is_del=0
                )
            except Exception as e:
                logger.error(f"[{task_id}] 保存亮点失败: {str(e)}", exc_info=True)
        
        # 保存风险（type=2）
        for index, risk in enumerate(risk_list, start=1):
            try:
                # 提取严重程度，去掉括号中的内容，只保留P1、P2等
                severity_level = risk.get('severityLevel', '')
                if severity_level:
                    # 提取P1、P2等格式
                    match = re.search(r'P\d+', severity_level)
                    if match:
                        severity_level = match.group()
                
                TaskRequirementHighlightRisk.objects.create(
                    analysis_id=analysis_id,
                    type=2,  # 风险
                    category=risk.get('category', ''),
                    sub_category=risk.get('subCategory', ''),
                    severity_level=severity_level,
                    description=risk.get('description', ''),
                    source_quote=risk.get('sourceQuote', ''),
                    improvement_suggestion=risk.get('improvementSuggestion', ''),
                    sort_order=index,
                    created_by=created_by,
                    updated_by=created_by,
                    is_del=0
                )
            except Exception as e:
                logger.error(f"[{task_id}] 保存风险失败: {str(e)}", exc_info=True)
        
        logger.info(f"[{task_id}] 保存亮点和风险完成，亮点: {len(highlight_list)} 条，风险: {len(risk_list)} 条")
        
    except Exception as e:
        logger.error(f"[{task_id}] 保存亮点和风险失败: {str(e)}", exc_info=True)


def _save_score_details(
    analysis_id: int,
    score_detail_list: List[Dict[str, Any]],
    task_id: str,
    created_by: str
) -> None:
    """
    保存评分详情到数据库
    
    Args:
        analysis_id: 需求分析ID
        score_detail_list: 评分详情列表
        task_id: 任务ID
        created_by: 创建人
    """
    try:
        # 先删除该analysis_id下的所有旧记录
        TaskRequirementScoreDetail.objects.filter(analysis_id=analysis_id).delete()
        
        # 保存评分详情
        for index, score_detail in enumerate(score_detail_list, start=1):
            try:
                dimension = score_detail.get('dimension', '')
                weight = score_detail.get('weight', 0)
                score = score_detail.get('score', 0)
                score_reason = score_detail.get('scoreReason', '')
                
                # 确保score是Decimal类型
                if isinstance(score, (int, float)):
                    score = Decimal(str(score))
                elif isinstance(score, str):
                    try:
                        score = Decimal(score)
                    except:
                        score = Decimal('0')
                
                TaskRequirementScoreDetail.objects.create(
                    analysis_id=analysis_id,
                    dimension=dimension,
                    weight=weight,
                    score=score,
                    score_reason=score_reason,
                    sort_order=index,
                    created_by=created_by,
                    updated_by=created_by
                )
            except Exception as e:
                logger.error(f"[{task_id}] 保存评分详情失败: {str(e)}", exc_info=True)
        
        logger.info(f"[{task_id}] 保存评分详情完成，共 {len(score_detail_list)} 条")
        
    except Exception as e:
        logger.error(f"[{task_id}] 保存评分详情失败: {str(e)}", exc_info=True)


def requirement_analysis_results_parse_node(state: TaskExecutionState) -> TaskExecutionState:
    """
    需求分析结果解析节点 - 解析AI返回的JSON结果并保存到数据库
    
    功能：
    1. 从state中获取分析结果
    2. 解析JSON字符串
    3. 保存到三张数据库表：
       - task_requirement_analysis: 基本信息
       - task_requirement_highlight_risk: 亮点和风险
       - task_requirement_score_detail: 评分详情
    
    Args:
        state: 任务执行状态
        
    Returns:
        TaskExecutionState: 更新后的状态
    """
    task_id = state.get('task_id', 'unknown')
    task_title = state.get('title', 'Unknown')
    created_by = state.get('created_by', 'system')
    
    logger.info(f"[{task_id}] 开始解析需求分析结果: {task_title}")
    
    # 使用TaskLogContext统一管理日志
    with TaskLogContext(task_id, ProcessType.REQUIREMENT_ANALYSIS_RESULTS_PARSE, created_by, auto_update=False) as log_ctx:
        # 1. 获取分析结果
        analysis_result = state.get('final_analysis_result')
        
        if not analysis_result:
            error_msg = "没有可解析的分析结果"
            logger.error(f"[{task_id}] {error_msg}")
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "analysis_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "结果解析",
                "node_status": NodeStatus.FAILED,
                "current_node": "requirement_analysis_results_parse",
                "updated_at": datetime.now().isoformat()
            }
        
        logger.info(f"[{task_id}] 分析结果长度: {len(analysis_result)} 字符")
        
        # 2. 解析JSON
        try:
            analysis_data = _extract_json_from_text(analysis_result)
            
            if not analysis_data:
                error_msg = "无法从分析结果中提取有效的JSON数据"
                logger.error(f"[{task_id}] {error_msg}")
                log_ctx.update_failed(error_msg)
                
                return {
                    **state,
                    "analysis_status": TaskStatus.FAILED,
                    "error_message": error_msg,
                    "error_stage": "结果解析",
                    "updated_at": datetime.now().isoformat()
                }
            
            logger.info(f"[{task_id}] JSON解析成功")
            
        except Exception as e:
            error_msg = f"解析JSON失败: {str(e)}"
            logger.error(f"[{task_id}] {error_msg}", exc_info=True)
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "analysis_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "结果解析",
                "node_status": NodeStatus.FAILED,
                "current_node": "requirement_analysis_results_parse",
                "updated_at": datetime.now().isoformat()
            }
        
        # 3. 保存到数据库
        try:
            # 3.1 保存基本信息
            analysis_id = _save_requirement_analysis(
                task_id=task_id,
                analysis_data=analysis_data,
                created_by=created_by
            )
            
            if not analysis_id:
                error_msg = "保存需求分析基本信息失败"
                logger.error(f"[{task_id}] {error_msg}")
                log_ctx.update_failed(error_msg)
                
                return {
                    **state,
                    "analysis_status": TaskStatus.FAILED,
                    "error_message": error_msg,
                    "error_stage": "结果解析",
                    "updated_at": datetime.now().isoformat()
                }
            
            # 3.2 保存亮点和风险
            highlight_list = analysis_data.get('highlightList', [])
            risk_list = analysis_data.get('riskList', [])
            _save_highlight_risks(
                analysis_id=analysis_id,
                highlight_list=highlight_list,
                risk_list=risk_list,
                task_id=task_id,
                created_by="AI"
            )
            
            # 3.3 保存评分详情
            score_detail_list = analysis_data.get('scoreDetailList', [])
            _save_score_details(
                analysis_id=analysis_id,
                score_detail_list=score_detail_list,
                task_id=task_id,
                created_by="AI"
            )
            
            logger.info(f"[{task_id}] 需求分析结果解析并保存完成")
            
        except Exception as e:
            error_msg = f"保存数据到数据库失败: {str(e)}"
            logger.error(f"[{task_id}] {error_msg}", exc_info=True)
            log_ctx.update_failed(error_msg)
            
            return {
                **state,
                "analysis_status": TaskStatus.FAILED,
                "error_message": error_msg,
                "error_stage": "结果解析",
                "node_status": NodeStatus.FAILED,
                "current_node": "requirement_analysis_results_parse",
                "updated_at": datetime.now().isoformat()
            }
        
        # 4. 将analysis_data上传到OSS
        oss_path = None
        try:
            log_id = log_ctx.get_log_id()
            uploader = TaskOSSUploader(task_id=task_id, log_id=log_id if log_id else 0)
            upload_result = uploader.upload_json(
                data=analysis_data,
                file_prefix="requirement_analysis_result",
                pretty=True
            )
            
            if upload_result.get('success'):
                oss_path = upload_result.get('oss_path', '')
                logger.info(f"[{task_id}] 分析结果上传到OSS成功: {oss_path}")
            else:
                error_msg = upload_result.get('error', '上传失败')
                logger.warning(f"[{task_id}] 分析结果上传到OSS失败: {error_msg}")
                # 上传失败不影响主流程，继续执行
                
        except Exception as e:
            logger.warning(f"[{task_id}] 上传分析结果到OSS时发生异常: {str(e)}", exc_info=True)
            # 上传失败不影响主流程，继续执行
        
        # 5. 更新日志状态为成功，并传入OSS路径
        log_ctx.update_success(
            detail="需求分析结果解析正常，已保存到数据库中",
            oss_path=oss_path,
            data_type="json"
        )
        
        # 6. 返回更新后的状态
        return {
            **state,
            "analysis_status": TaskStatus.SUCCESS,
            "node_status": NodeStatus.SUCCESS,
            "current_node": "requirement_analysis_results_parse",
            "updated_at": datetime.now().isoformat()
        }













