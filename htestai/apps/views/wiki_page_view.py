import json
import re
from typing import Iterable, List, Union
from urllib.parse import urlparse, parse_qs, urlencode
from django.http import HttpResponse, JsonResponse
from rest_framework.decorators import api_view

from utils.common_utils import normalize_query_params, format_markdown_content, get_conf_value
from utils.logger_utils import get_logger
from utils.oss_utils import get_oss_client
from utils.wiki import document_loader
from django.conf import settings

from utils.wiki.extract_wiki_urls import extract_wiki_urls_from_md
from utils.wiki.wiki_client import fetch_wiki_resource
from utils.wiki.wiki_image_processor import process_wiki_images
from utils.wiki.wiki_page_loader import WikiPageLoader

# 获取日志记录器
logger = get_logger('parse_wiki_page_md_to_oss')
wiki_config = getattr(settings, "WIKI_CONFIG", None)
oss_client = get_oss_client()


@api_view(['POST'])
def parse_wiki_page_to_md(request):
    # 解析请求数据
    request_data = _parse_request_data(request)
    page_ids = request_data['page_ids']
    if not page_ids or len(page_ids) == 0:
        return
    docs = document_loader.load_wiki(page_ids=page_ids, wiki_conf=wiki_config, scene="embedding")
    if not docs:
        print("未找到任何文档")
        return

    print(f"成功加载 {len(docs)} 个文档")

    # 保存每个文档为Markdown文件
    saved_files = []
    for i, doc in enumerate(docs, 1):
        try:
            formatted_content = format_markdown_content(doc.page_content)
            print(formatted_content)
            # 提取地址
            wiki_urls = extract_wiki_urls_from_md(formatted_content)
            print("wiki-meta地址：{}".format(wiki_urls))
            resp = {
                "content": formatted_content,
                "wiki_urls": list(wiki_urls),  # 将set转换为list以支持JSON序列化
            }
            saved_files.append(resp)
            # filepath = save_document_as_markdown(doc)
            # saved_files.append(filepath)
            # print(f"进度: {i}/{len(docs)} - 已保存: {os.path.basename(filepath)}")
        except Exception as e:
            print(f"保存文档 {i} 时出错: {e}")
            continue

    # print(f"\n处理完成！")
    # print(f"成功保存 {len(saved_files)} 个Markdown文件到 uploads/markdown_output/ 目录")

    # 显示保存的文件列表
    # if saved_files:
    #     print("\n保存的文件:")
    #     for filepath in saved_files:
    #         print(f"  - {os.path.basename(filepath)}")
    return JsonResponse(saved_files, safe=False, status=200)


@api_view(['POST'])
def process_wiki_images_to_base64(request):
    """
    处理wiki图片URL，获取图片并转换为base64格式
    
    请求体格式:
    {
        "wiki_urls": ["url1", "url2", ...]
    }
    
    返回格式:
    [
        {"wiki_url": "url1", "base64": "base64_data1"},
        {"wiki_url": "url2", "base64": "base64_data2"},
        ...
    ]
    """
    try:
        # 解析请求数据
        request_data = json.loads(request.body)
        image_urls = request_data.get('image_urls', [])

        if not image_urls:
            return JsonResponse({
                "error": "缺少wiki_urls参数"
            }, status=400)

        if not isinstance(image_urls, list):
            return JsonResponse({
                "error": "wiki_urls必须是列表格式"
            }, status=400)

        logger.info(f"开始处理 {len(image_urls)} 个wiki图片URL")

        # 处理图片并转换为base64
        results = process_wiki_images(image_urls)

        logger.info(f"图片处理完成，成功处理 {len(results)} 个图片")

        return JsonResponse(results, safe=False, status=200)

    except json.JSONDecodeError:
        return JsonResponse({
            "error": "请求体不是有效的JSON格式"
        }, status=400)
    except Exception as e:
        logger.error(f"处理wiki图片时出错: {e}")
        return JsonResponse({
            "error": f"处理失败: {str(e)}"
        }, status=500)


@api_view(['POST'])
def wiki_page_and_image_splicing(request):
    """
    将wiki页面和图片ocr内容拼接成最终Markdown
    
    请求体格式:
    {
        "ocr_list": [
            {
                "desc": "OCR识别的内容（markdown格式）",
                "wiki_url": "图片URL",
                "success": true/false
            }
        ],
        "prd_md": "原始的PRD markdown内容"
    }
    
    返回格式:
    {
        "enriched_md": "拼接后的markdown内容",
        "processed_count": 处理的图片数量
    }
    """
    try:
        request_data = json.loads(request.body)
    except json.JSONDecodeError:
        logger.warning("请求体不是有效的JSON")
        return JsonResponse({
            "error": "请求体不是有效的JSON格式"
        }, status=400)
    
    ocr_list = request_data.get('ocr_list', [])
    prd_md = request_data.get('prd_md', '')
    
    if not ocr_list or not prd_md:
        return JsonResponse({
            "error": "缺少必要参数 ocr_list 或 prd_md"
        }, status=400)
    
    logger.info(f"开始拼接markdown，共有 {len(ocr_list)} 个OCR结果")
    
    # 创建URL到OCR描述的映射字典（只包含成功的记录）
    ocr_map = {}
    for ocr_item in ocr_list:
        if ocr_item.get('success', False):
            wiki_url = ocr_item.get('wiki_url', '').strip()
            desc = ocr_item.get('desc', '').strip()
            if wiki_url and desc:
                ocr_map[wiki_url] = desc
    
    logger.info(f"成功解析 {len(ocr_map)} 个有效的OCR结果")
    
    # 拼接markdown内容
    enriched_md = _insert_ocr_descriptions(prd_md, ocr_map)
    
    processed_count = len(ocr_map)
    
    logger.info(f"Markdown拼接完成，处理了 {processed_count} 个图片")
    
    return JsonResponse({
        "enriched_md": enriched_md,
        "processed_count": processed_count
    }, status=200)


@api_view(['POST'])
def split_and_merge_markdown(request):
    """
    切分并合并Markdown文本
    
    算法：
    1. 第一步：递归按标题层级切分
       - 先按 # 切分，如果某个块超过 max_chunk_size，再按 ## 切分
       - 如果某个块还超过 max_chunk_size，再按 ### 切分
       - 以此类推，直到 ###### (6级标题)
       
    2. 第二步：合并小块
       - 遍历所有块，如果当前块 + 下一个块的大小 < max_chunk_size，则合并
       - 例如：[400, 300, 500, 900, 100, 500] --> [700, 500, 900, 600]
    
    请求参数：
        md_content: Markdown文本内容
        max_chunk_size: 最大块大小（字符数），默认800
    
    返回：
        chunks: 切分后的文本块列表
    """
    try:
        # 获取请求参数
        md_content = request.data.get('md_content', '')
        max_chunk_size = request.data.get('max_chunk_size', 800)
        
        if not md_content:
            return JsonResponse({
                "error": "md_content参数不能为空"
            }, status=400)
        
        # 调用工具函数进行切分和合并
        # from utils.llm_chunk_utils import split_and_merge_markdown as split_merge_util
        
        # chunks = split_merge_util(md_content, max_chunk_size=max_chunk_size)
        chunks = []

        # 返回结果
        return JsonResponse({
            "chunks": chunks,
            "total_chunks": len(chunks),
            "chunk_sizes": [len(chunk) for chunk in chunks],
            "max_chunk_size": max_chunk_size,
            "avg_chunk_size": sum(len(chunk) for chunk in chunks) / len(chunks) if chunks else 0
        }, status=200)
        
    except Exception as e:
        logger.error(f"切分Markdown失败: {str(e)}", exc_info=True)
        return JsonResponse({
            "error": f"切分Markdown失败: {str(e)}"
        }, status=500)


def _insert_ocr_descriptions(markdown_content: str, ocr_map: dict) -> str:
    """
    在markdown内容中，将OCR描述插入到对应图片URL的下方
    
    Args:
        markdown_content: 原始markdown内容
        ocr_map: URL到OCR描述的映射字典
    
    Returns:
        str: 拼接后的markdown内容
    """
    if not ocr_map:
        return markdown_content
    
    # 匹配markdown图片语法: ![alt](url) 或 单独的图片URL行
    # 图片URL模式: ![...](http://...)
    image_pattern = r'!\[([^\]]*)\]\(([^)]+)\)'
    
    lines = markdown_content.split('\n')
    result_lines = []
    
    for line in lines:
        result_lines.append(line)
        
        # 查找当前行中的所有图片
        matches = re.finditer(image_pattern, line)
        
        for match in matches:
            image_url = match.group(2).strip()
            
            # 检查是否有对应的OCR描述
            for wiki_url, ocr_desc in ocr_map.items():
                # 比较URL（考虑URL可能有参数等差异，做灵活匹配）
                if _url_matches(image_url, wiki_url):
                    # 在图片下方插入OCR描述
                    # 添加空行和OCR内容
                    result_lines.append('')
                    result_lines.append('**OCR识别内容：**')
                    result_lines.append('')
                    result_lines.append(ocr_desc)
                    result_lines.append('')
                    logger.info(f"为图片 {image_url} 添加了OCR描述")
                    break
    
    return '\n'.join(result_lines)


def _url_matches(url1: str, url2: str) -> bool:
    """
    判断两个URL是否匹配
    
    考虑URL的不同表示方式，比如：
    - 参数顺序可能不同
    - 可能有或没有协议前缀
    - 可能有编码差异
    
    Args:
        url1: 第一个URL
        url2: 第二个URL
    
    Returns:
        bool: 是否匹配
    """
    # 简单情况：完全相同
    if url1 == url2:
        return True
    
    # 解析URL并比较主要部分
    try:
        parsed1 = urlparse(url1)
        parsed2 = urlparse(url2)
        
        # 比较路径部分
        if parsed1.path != parsed2.path:
            return False
        
        # 比较查询参数（忽略顺序）
        params1 = parse_qs(parsed1.query)
        params2 = parse_qs(parsed2.query)
        
        # 检查关键参数是否相同
        # 对于wiki图片，主要看路径和关键参数
        return parsed1.path == parsed2.path and params1 == params2
        
    except Exception as e:
        logger.warning(f"URL解析出错: {e}")
        # 如果解析失败，尝试简单的字符串包含关系
        return url1 in url2 or url2 in url1


@api_view(['GET'])
def wiki_page_exists(request):
    """
    检查wiki页面是否存在
    
    请求参数:
        page_ids: 逗号分隔的页面ID字符串，例如 "123,456,789"
    
    返回:
        存在的页面ID列表
    """
    try:
        # 获取查询参数
        page_ids_str = request.GET.get('page_ids', '')
        
        if not page_ids_str:
            return JsonResponse({
                "error": "缺少page_ids参数"
            }, status=400)
        
        # 分割页面ID
        page_ids = [pid.strip() for pid in page_ids_str.split(",") if pid.strip()]
        
        if not page_ids:
            return JsonResponse({
                "error": "page_ids参数不能为空"
            }, status=400)
        
        # 获取wiki配置
        wiki = wiki_config
        if not wiki:
            return JsonResponse({
                "error": "Wiki配置未找到"
            }, status=500)
        
        # 从配置中获取wiki信息
        wiki_host = get_conf_value(wiki, "host")
        wiki_username = get_conf_value(wiki, "username")
        wiki_password = get_conf_value(wiki, "password")
        
        # 创建WikiPageLoader实例
        loader = WikiPageLoader(
            wiki_host=wiki_host,
            wiki_username=wiki_username,
            wiki_password=wiki_password,
            page_ids=page_ids,
            raise_for_status=False,
            scene="search",
        )
        
        # 检查每个页面是否存在（同步方式）
        exist_res = []
        session = loader.get_session()
        
        for page_id in page_ids:
            try:
                url = f"{wiki_host}/rest/api/content/{page_id}"
                response = session.get(url)
                if response.status_code == 200:
                    exist_res.append(page_id)
            except Exception as e:
                logger.warning(f"检查页面 {page_id} 时出错: {e}")
                continue
        
        return JsonResponse(exist_res, safe=False, status=200)
        
    except Exception as e:
        logger.error(f"检查wiki页面存在性时出错: {e}", exc_info=True)
        return JsonResponse({
            "error": f"检查失败: {str(e)}"
        }, status=500)


@api_view(['POST'])
def wiki_page_children(request):
    """
    获取wiki页面的子页面树
    
    请求体格式:
    {
        "page_id": "123456"
    }
    
    返回:
        wiki页面树结构
    """
    try:
        # 解析请求体
        try:
            request_data = json.loads(request.body)
        except json.JSONDecodeError:
            return JsonResponse({
                "error": "请求体不是有效的JSON格式"
            }, status=400)
        
        # 获取page_id
        page_id = request_data.get('page_id')
        if not page_id:
            return JsonResponse({
                "error": "缺少page_id参数"
            }, status=400)
        
        # 转换为字符串（如果传入的是数字）
        page_id = str(page_id)
        
        # 获取wiki配置
        wiki = wiki_config
        if not wiki:
            return JsonResponse({
                "error": "Wiki配置未找到"
            }, status=500)
        
        # 从配置中获取wiki信息
        wiki_host = get_conf_value(wiki, "host")
        wiki_username = get_conf_value(wiki, "username")
        wiki_password = get_conf_value(wiki, "password")
        
        # 创建WikiPageLoader实例
        loader = WikiPageLoader(
            wiki_host=wiki_host,
            wiki_username=wiki_username,
            wiki_password=wiki_password,
            page_ids=[page_id],
            raise_for_status=False,
            scene="search",
        )
        
        # 调用get_page_tree，exist_doc_ids默认为空集合，max_depth默认为1
        tree_result = loader.get_page_tree(
            root_page_id=page_id,
            exist_doc_ids=set(),
            max_depth=1,
        )
        
        return JsonResponse(tree_result, safe=False, status=200)
        
    except Exception as e:
        logger.error(f"获取wiki页面子节点时出错: {e}", exc_info=True)
        return JsonResponse({
            "error": f"获取失败: {str(e)}"
        }, status=500)


@api_view(['GET', 'POST'])
def proxy_to_confluence(request, full_path: str):
    """
    代理访问wiki（Django/DRF 版本）
    """

    def _encode_query_params() -> str:
        # 将 QueryDict 保持多值编码为 querystring
        pairs = []
        for key in request.query_params:
            for v in request.query_params.getlist(key):
                pairs.append((key, v))
        return urlencode(pairs, doseq=True)

    wiki = wiki_config
    content = None
    status_code = 200
    media_type = None

    # 处理查询参数
    url_params = _encode_query_params()
    if request.method == "GET" and "rest/quicknav/1/search" in full_path:
        # 特殊接口需要归一化数组参数
        url_params = normalize_query_params(request.query_params)

    # 命中临时下载的静态资源，优先从 OSS 读取
    if request.method == "GET" and (
            "wiki/download/temp" in full_path or re.search(r"wiki/[^/]+/download/temp", full_path)
    ):
        file_key = full_path.rsplit("?", 1)[0]
        try:
            file_obj = oss_client.get_object(f"{file_key}")
            content = file_obj.read()
            status_code = file_obj.status
            media_type = file_obj.headers.get("Content-Type", "application/json")
        except Exception:
            pass

    if content is not None:
        return HttpResponse(content, status=status_code, content_type=media_type)

    body = request.body if request.method == "POST" else None
    # 透传请求到 Confluence
    resp = fetch_wiki_resource(
        full_path=full_path,
        wiki=wiki,
        method=request.method,
        params=url_params,
        headers={
            k: v for k, v in request.headers.items() if k.lower() not in ["host", "content-length"]
        },
        body=body,
    )
    return HttpResponse(
        resp.content,
        status=resp.status_code,
        content_type=resp.headers.get("Content-Type", "application/json"),
    )


def _parse_request_data(request):
    """
    解析请求数据

    Args:
        request: Django请求对象

    Returns:
        dict: 解析后的请求数据字典

    Raises:
        json.JSONDecodeError: JSON解析错误时使用默认值
    """
    try:
        request_data = json.loads(request.body)
    except json.JSONDecodeError:
        logger.warning("请求体不是有效的JSON，使用默认值处理")
        request_data = {}

    page_list = request_data.get('page_list', [])

    # 允许 page_list 传单值，统一转换为 list
    if not isinstance(page_list, list):
        page_list = [page_list]

    page_ids = _extract_page_ids(page_list)

    parsed_data = {
        'page_ids': page_ids
    }

    logger.info(f"成功解析请求数据: {parsed_data}")
    return parsed_data


def _extract_page_ids(page_list: Iterable[Union[str, int]]) -> List[int]:
    """
    从混合列表中提取所有有效 pageId，并去重保持出现顺序。

    支持：
    - URL 形如 '...pageId=231836157'（可带 '@' 前缀）
    - 直接的整数或纯数字字符串
    """
    seen: set[int] = set()
    result: List[int] = []

    for item in page_list:
        candidate: Union[str, int, None]

        if isinstance(item, int):
            candidate = item
        elif isinstance(item, str):
            s = item.strip().lstrip('@')

            if s.isdigit():
                candidate = int(s)
            else:
                # 优先从URL query中拿 pageId
                try:
                    parsed = urlparse(s)
                    if parsed.query:
                        qs = parse_qs(parsed.query)
                        if 'pageId' in qs and qs['pageId']:
                            val = qs['pageId'][0]
                            if isinstance(val, str) and val.isdigit():
                                candidate = int(val)
                            else:
                                candidate = None
                        else:
                            candidate = None
                    else:
                        candidate = None
                    # 若没取到，再用正则兜底
                    if candidate is None:
                        m = re.search(r"pageId=(\d+)", s)
                        if m:
                            candidate = int(m.group(1))
                except Exception:
                    candidate = None
        else:
            candidate = None

        if isinstance(candidate, int) and candidate not in seen:
            seen.add(candidate)
            result.append(candidate)

    return result
