"""
需求分析API客户端
封装需求分析相关的API调用
"""

import json
from typing import Optional

# from aiflow.constants import TriggerType
from django.conf import settings
from utils.http_client import HTTPClient
from utils.logger_utils import get_logger
# from aiflow import AiFlowExecutor, GraphRunParams

# 设置日志记录器
logger = get_logger('task_execution_core')


class RequirementAnalysisAPIClient:
    """
    需求分析API客户端
    
    封装需求分析相关的API调用，包括通过接口进行需求分析等功能。
    """

    def __init__(self, base_url: Optional[str] = None, timeout: int = 1200):
        """
        初始化需求分析API客户端
        
        Args:
            base_url: 接口基础URL，如果为None则从settings.HTESTAI_BASE_URL获取
            timeout: 请求超时时间（秒），默认1200秒（20分钟）
        """
        if base_url is None:
            base_url = getattr(settings, 'HTESTAI_BASE_URL', None)

        if not base_url:
            raise ValueError("接口配置不完整: base_url 或 settings.HTESTAI_BASE_URL 未配置")

        self.base_url = base_url.rstrip('/')
        self.timeout = timeout
        self.http_client = HTTPClient(base_url=self.base_url, timeout=timeout)
        logger.info(f"需求分析API客户端初始化成功，base_url: {self.base_url}")

    def analyze_requirement(
            self,
            document_content: str,
            task_id: str
    ) -> str:
        """
        通过接口调用进行需求分析
        
        Args:
            document_content: Markdown文档内容
            task_id: 任务ID
            
        Returns:
            str: 分析结果
            
        Raises:
            ValueError: 当接口配置不完整或响应格式不支持时抛出
            Exception: 当接口调用失败时抛出
        """
        # 构建接口URL
        api_url = "/htestdemo/analysis"
        logger.info(f"[{task_id}] 通过接口调用进行分析，URL: {self.base_url}{api_url}")

        # 构建请求数据
        request_data = {
            "document_content": document_content,
            "task_id": task_id
        }

        # 发送POST请求
        try:
            logger.info(f"[{task_id}] 发送POST请求到接口: {api_url}")
            result_data = self.http_client.post(
                endpoint=api_url,
                json_data=request_data,
                timeout=self.timeout
            )

            # 提取分析结果（根据实际接口返回格式调整）
            if isinstance(result_data, dict):
                # 尝试多种可能的字段名
                analysis_result = (
                        result_data.get('analysis_result') or
                        result_data.get('result') or
                        result_data.get('data') or
                        result_data.get('content')
                )

                if analysis_result:
                    logger.info(f"[{task_id}] 接口分析完成，结果长度: {len(str(analysis_result))} 字符")
                    return str(analysis_result)
                else:
                    # 如果找不到结果字段，返回整个响应（可能是字符串格式）
                    logger.warning(f"[{task_id}] 接口响应中未找到标准结果字段，返回完整响应")
                    return json.dumps(result_data, ensure_ascii=False, indent=2)
            elif isinstance(result_data, str):
                logger.info(f"[{task_id}] 接口分析完成，结果长度: {len(result_data)} 字符")
                return result_data
            else:
                error_msg = f"接口返回格式不支持: {type(result_data)}"
                logger.error(f"[{task_id}] {error_msg}")
                raise ValueError(error_msg)

        except Exception as e:
            error_msg = f"接口调用失败: {str(e)}"
            logger.error(f"[{task_id}] {error_msg}")
            raise Exception(error_msg) from e

    def close(self):
        """关闭HTTP客户端"""
        self.http_client.close()


def _get_workflow_id() -> str:
    """
    获取需求分析工作流ID配置（从 settings 文件获取）
    
    Returns:
        str: 工作流ID
        
    Raises:
        ValueError: 当工作流ID配置不存在时抛出
    """
    workflow_id = getattr(settings, 'REQUIREMENT_ANALYSIS_WORKFLOW_ID', None)
    
    if not workflow_id:
        error_msg = "settings 中未配置 REQUIREMENT_ANALYSIS_WORKFLOW_ID"
        logger.error(error_msg)
        raise ValueError(error_msg)
    
    workflow_id = str(workflow_id).strip()
    if not workflow_id:
        error_msg = "settings.REQUIREMENT_ANALYSIS_WORKFLOW_ID 配置值为空"
        logger.error(error_msg)
        raise ValueError(error_msg)
    
    logger.info(f"从 settings 加载需求分析工作流ID配置: {workflow_id}")
    return workflow_id


def analyze_requirement_with_api(
        document_content: str,
        task_id: str,
        chunk_type: int = 1
) -> str:
    """
    通过SDK调用进行需求分析（使用 AiFlowExecutor）
    
    Args:
        document_content: Markdown文档内容
        task_id: 任务ID
        chunk_type: 分析类型，1=全文分析，2=切片分析，默认为1
        
    Returns:
        str: 分析结果
        
    Raises:
        ValueError: 当SDK未安装或配置不完整时抛出
        RuntimeError: 当工作流返回结果为空或格式不正确时抛出
        Exception: 当SDK调用失败时抛出
    """
    try:
        # 1. 获取工作流ID
        workflow_id = _get_workflow_id()
        logger.info(f"[{task_id}] 工作流ID: {workflow_id}")

        # 2. 创建 SDK 执行器实例
        # aiflow_executor = AiFlowExecutor()
        logger.info(f"[{task_id}] AiFlowExecutor 实例创建成功")

        # 3. 构建工作流运行参数
        # 注意：workflowInputs 中的字段名需要根据实际工作流的输入要求进行调整
        # 如果工作流期望不同的字段名（如 "user_input"），请修改此处
        # params = GraphRunParams(
        #     workflowId=workflow_id,
        #     workflowInputs={
        #         "user_input": document_content,
        #         "chunk_type": chunk_type,
        #     },
        #     triggerType=TriggerType.API,
        # )
        logger.info(f"[{task_id}] 工作流参数构建完成，chunk_type: {chunk_type}，文档内容长度: {len(document_content)} 字符")

        # 4. 调用工作流（非流式）
        logger.info(f"[{task_id}] 开始调用工作流")
        # res = aiflow_executor.invoke(params, use_stream=False)
        res = []

        # 5. 处理工作流返回结果
        result_count = 0
        for result_item in res:
            result_count += 1
            # 检查结果项是否有 variables 属性
            if not hasattr(result_item, 'variables'):
                logger.warning(f"[{task_id}] 结果项缺少 variables 属性，跳过")
                continue

            variables = result_item.variables
            if not isinstance(variables, dict):
                logger.warning(f"[{task_id}] variables 不是字典类型，跳过")
                continue

            # 检查是否有 data 字段
            if 'data' not in variables:
                logger.warning(f"[{task_id}] variables 中缺少 'data' 字段，跳过")
                continue

            data = variables['data']
            # 检查 data 是否有效（非空且为字符串）
            if data is not None and data != '':
                if isinstance(data, str):
                    logger.info(f"[{task_id}] 成功获取分析结果，结果长度: {len(data)} 字符")
                    return data
                else:
                    # 如果不是字符串，尝试转换为字符串
                    logger.info(f"[{task_id}] 分析结果为非字符串类型，转换为字符串")
                    return str(data)

        # 如果遍历完所有结果都没有找到有效数据
        error_msg = f"工作流返回结果为空或格式不正确（共处理 {result_count} 个结果项，但未找到有效的 'data' 字段）"
        logger.error(f"[{task_id}] {error_msg}")
        raise RuntimeError(error_msg)

    except ValueError as e:
        # 配置错误，直接抛出
        raise
    except RuntimeError as e:
        # 运行时错误（如结果为空），直接抛出
        raise
    except KeyError as e:
        error_msg = f"工作流返回结果格式错误，缺少必要的字段: {str(e)}"
        logger.error(f"[{task_id}] {error_msg}", exc_info=True)
        raise RuntimeError(error_msg) from e
    except Exception as e:
        error_msg = f"SDK 调用失败: {str(e)}"
        logger.error(f"[{task_id}] {error_msg}", exc_info=True)
        raise Exception(error_msg) from e
