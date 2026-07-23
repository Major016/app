import json

from django.conf import settings
from django.http import JsonResponse
from langchain_core.messages import SystemMessage, HumanMessage
from langchain_openai import ChatOpenAI
from rest_framework.decorators import api_view

from utils.logger_utils import get_logger

# 获取日志记录器
logger = get_logger(__name__)

# 系统提示词常量
SYSTEM_PROMPT = "你是一个解析Confluence中图片的大师，能够根据页面交互图、流程图产出清晰描述，并以Markdown格式返回。注意：直接返回Markdown内容，不要用```markdown```代码块包裹。"
USER_PROMPT = "请解析这张图片的内容，直接以Markdown格式输出，不要使用代码块标记："

# 默认模型
DEFAULT_MODEL = "pub_qwen2.5-vl-72b-instruct_bailian"


@api_view(['POST'])
def images_base64_to_text(request):
    """
    将base64编码的图片转换为文本描述
    
    Args:
        request: Django请求对象，body应包含以下字段：
            - ocr_list: 图片列表，每个图片包含base64和wiki_url字段
            - model: (可选)使用的模型名称，默认为 DEFAULT_MODEL
        
    Returns:
        JsonResponse: 包含描述和wiki_url的列表
        
    Example:
        POST body: {
            "ocr_list": [{"base64": "...", "wiki_url": "https://..."}],
            "model": "pub_qwen2.5-vl-72b-instruct_bailian"
        }
        Response: [{"desc": "...", "wiki_url": "https://...", "success": true}]
    """
    # 解析请求数据
    request_data = _parse_request_data(request)
    
    # 验证请求数据
    if not request_data:
        logger.warning("请求数据解析失败")
        return JsonResponse({"error": "请求数据格式错误"}, status=400)
    
    ocr_list = request_data.get('ocr_list', [])
    model = request_data.get('model', DEFAULT_MODEL)
    
    if not ocr_list or len(ocr_list) == 0:
        logger.warning("OCR列表为空")
        return JsonResponse({"error": "OCR列表为空"}, status=400)

    logger.info(f"开始处理 {len(ocr_list)} 张图片，使用模型: {model}")
    
    resp_list = []
    
    try:
        # 在循环外创建LLM实例以提高性能
        llm = _create_llm_instance(model=model)
        
        for index, item in enumerate(ocr_list):
            try:
                # 验证必需字段
                if not _validate_item(item, index):
                    resp_list.append({
                        "desc": "",
                        "wiki_url": item.get('wiki_url', ''),
                        "success": False,
                        "error": "缺少必需字段"
                    })
                    continue
                
                # 构建提示语
                prompts = _build_prompts(item['base64'])
                
                logger.debug(f"处理第 {index + 1}/{len(ocr_list)} 张图片，wiki_url: {item['wiki_url']}")
                
                # 调用模型
                response = llm.invoke(prompts)
                
                # 清理返回内容中可能存在的代码块标记
                cleaned_content = _clean_markdown_code_blocks(response.content)
                
                new_item = {
                    "desc": cleaned_content,
                    "wiki_url": item['wiki_url'],
                    "success": True
                }
                resp_list.append(new_item)
                
                logger.info(f"成功处理第 {index + 1}/{len(ocr_list)} 张图片")
                
            except KeyError as e:
                logger.error(f"处理第 {index + 1} 张图片时缺少字段: {e}")
                resp_list.append({
                    "desc": "",
                    "wiki_url": item.get('wiki_url', ''),
                    "success": False,
                    "error": f"缺少字段: {str(e)}"
                })
            except Exception as e:
                logger.error(f"处理第 {index + 1} 张图片时发生错误: {e}", exc_info=True)
                resp_list.append({
                    "desc": "",
                    "wiki_url": item.get('wiki_url', ''),
                    "success": False,
                    "error": str(e)
                })
        
        success_count = sum(1 for item in resp_list if item.get('success'))
        logger.info(f"完成处理，成功: {success_count}/{len(ocr_list)}")
        
        return JsonResponse(resp_list, safe=False, status=200)
        
    except ValueError as e:
        # 配置错误
        logger.error(f"配置错误: {e}", exc_info=True)
        return JsonResponse({"error": f"配置错误: {str(e)}"}, status=500)
    except Exception as e:
        logger.error(f"处理图片时发生致命错误: {e}", exc_info=True)
        return JsonResponse({"error": f"处理失败: {str(e)}"}, status=500)


def _create_llm_instance(model):
    """
    创建LLM实例
    
    从Django settings中读取配置创建ChatOpenAI实例
    
    Args:
        model: 要使用的模型名称
    
    Returns:
        ChatOpenAI: 配置好的LLM实例
        
    Raises:
        ValueError: 当配置不正确时抛出
    """
    # 获取VL模型配置
    model_cfg = getattr(settings, "LLM_MODEL_CONFIGS", None)
    
    if not isinstance(model_cfg, dict) or not model_cfg:
        error_msg = "模型未配置: settings.LLM_MODEL_CONFIGS 必须为非空字典"
        logger.error(error_msg)
        raise ValueError(error_msg)

    base_url = model_cfg.get("base_url")
    api_key = model_cfg.get("api_key")

    if not base_url or not api_key:
        error_msg = "模型配置不完整: base_url 或 api_key 缺失"
        logger.error(error_msg)
        raise ValueError(error_msg)
    
    logger.debug(f"创建LLM实例: model={model}, api_base={base_url}")
    
    return ChatOpenAI(
        model=model,
        openai_api_key=api_key,
        openai_api_base=base_url,
        temperature=0,
    )


def _validate_item(item, index):
    """
    验证数据项是否包含必需字段
    
    Args:
        item: 要验证的数据项
        index: 数据项的索引（用于日志）
        
    Returns:
        bool: 验证是否通过
    """
    if not isinstance(item, dict):
        logger.warning(f"第 {index + 1} 项不是字典类型")
        return False
        
    if 'base64' not in item or not item['base64']:
        logger.warning(f"第 {index + 1} 项缺少base64字段或为空")
        return False
        
    if 'wiki_url' not in item:
        logger.warning(f"第 {index + 1} 项缺少wiki_url字段")
        return False
        
    return True


def _build_prompts(base64_image):
    """
    构建LLM提示语
    
    Args:
        base64_image: base64编码的图片字符串
        
    Returns:
        list: 包含SystemMessage和HumanMessage的提示语列表
    """
    return [
        SystemMessage(content=SYSTEM_PROMPT),
        HumanMessage(
            content=[
                {"type": "text", "text": USER_PROMPT},
                {"type": "image_url", "image_url": {"url": f"data:image/png;base64,{base64_image}"}}
            ]
        )
    ]


def _clean_markdown_code_blocks(content):
    """
    清理Markdown代码块标记
    
    移除内容开头和结尾的 ```markdown``` 或 ``` 标记
    
    Args:
        content: 待清理的内容字符串
        
    Returns:
        str: 清理后的内容
        
    Example:
        >>> _clean_markdown_code_blocks("```markdown\\n# Title\\n```")
        "# Title"
        >>> _clean_markdown_code_blocks("```\\n# Title\\n```")
        "# Title"
    """
    if not content:
        return content
    
    # 去除前后空白
    content = content.strip()
    
    # 检查并移除开头的代码块标记
    # 支持: ```markdown, ```md, ```
    if content.startswith('```'):
        # 找到第一个换行符
        first_newline = content.find('\n')
        if first_newline != -1:
            # 移除第一行（包含 ``` 标记）
            content = content[first_newline + 1:]
    
    # 检查并移除结尾的代码块标记
    if content.endswith('```'):
        # 找到最后一个 ``` 之前的位置
        last_backticks = content.rfind('```')
        if last_backticks != -1:
            content = content[:last_backticks]
    
    # 再次去除前后空白
    return content.strip()


def _parse_request_data(request):
    """
    解析请求数据

    Args:
        request: Django请求对象

    Returns:
        dict: 解析后的请求数据字典，包含 ocr_list 和 model 字段
              如果解析失败返回 None

    Raises:
        无: 所有异常都会被捕获并返回None
    """
    try:
        request_data = json.loads(request.body)
        
        if not isinstance(request_data, dict):
            logger.warning("请求体不是字典格式")
            return None

        parsed_data = {
            'ocr_list': request_data.get('ocr_list', []),
            'model': request_data.get('model', DEFAULT_MODEL),
        }
        
        # 验证 ocr_list 是列表
        if not isinstance(parsed_data['ocr_list'], list):
            logger.warning(f"ocr_list 不是列表格式: {type(parsed_data['ocr_list'])}")
            parsed_data['ocr_list'] = []

        # 记录请求元信息（避免记录大量base64数据）
        logger.info(f"成功解析请求数据: model={parsed_data['model']}, ocr_list_count={len(parsed_data['ocr_list'])}")
        return parsed_data
        
    except json.JSONDecodeError as e:
        logger.warning(f"请求体不是有效的JSON: {e}")
        return None
    except Exception as e:
        logger.error(f"解析请求数据时发生错误: {e}", exc_info=True)
        return None
