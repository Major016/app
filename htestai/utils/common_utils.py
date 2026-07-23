import os
import re
from collections import defaultdict
from typing import Dict
from urllib.parse import urlencode

import mdformat


def get_common_parameters(request):
    """
    获取通用参数的依赖注入函数
    类似FastAPI中的deps.common_parameters

    Args:
        request: Django请求对象

    Returns:
        dict: 包含用户ID和用户名的字典
    """
    # 从请求头或请求体中获取用户信息
    user_id = request.headers.get('X-User-ID', 'system')
    user_name = request.headers.get('X-User-Name', 'system')

    return {
        'user_id': user_id,
        'user_name': user_name,
        'creator': user_name,
        'updater': user_name
    }


def get_conf_value(conf, key):
    """
    支持 dict 或 具有属性的对象两种配置传入方式
    """
    if isinstance(conf, dict):
        return conf.get(key)
    return getattr(conf, key, None)


def normalize_query_params(query_params):
    normalized = defaultdict(list)
    for key, value in query_params.multi_items():
        # 检测 key 是否是数组形式，比如 type[0]
        if "[" in key and key.endswith("]"):
            base_key = key.split("[")[0]
            normalized[base_key].append(value)
        else:
            normalized[key].append(value)
    return urlencode(normalized, doseq=True)


def format_markdown_content(content):
    """
    格式化美化Markdown内容
    优先使用mdformat，如果不可用则使用基础格式化
    """
    # 使用mdformat进行专业格式化
    formatted_content = mdformat.text(content)
    print("使用mdformat进行格式化")
    return formatted_content


def save_document_as_markdown(doc, output_dir="uploads/markdown_output"):
    """
    将Document对象保存为格式化的Markdown文件
    """
    # 创建输出目录
    if not os.path.exists(output_dir):
        os.makedirs(output_dir)

    # 获取文档信息
    metadata = doc.metadata
    page_id = metadata.get('page_id', 'unknown')
    title = metadata.get('title', 'untitled')

    # 生成文件名：title_page_id.md
    filename = f"{title}_{page_id}.md"
    filepath = os.path.join(output_dir, filename)

    # 格式化内容
    formatted_content = format_markdown_content(doc.page_content)

    # 保存文件
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(formatted_content)

    print(f"已保存文档: {filepath}")
    return filepath


def save_string_as_markdown(content, title, page_id=1, output_dir="uploads/markdown_output"):
    """
    将Document对象保存为格式化的Markdown文件
    """
    # 创建输出目录
    if not os.path.exists(output_dir):
        os.makedirs(output_dir)

    # 获取文档信息

    # 生成文件名：title_page_id.md
    filename = f"{title}_{page_id}.md"
    filepath = os.path.join(output_dir, filename)

    # 格式化内容
    formatted_content = format_markdown_content(content)

    # 保存文件
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(formatted_content)

    print(f"已保存文档: {filepath}")
    return filepath


def insert_ocr_descriptions(markdown_content: str, ocr_results: Dict[str, str]) -> str:
    """
    在Markdown内容中插入OCR描述

    Args:
        markdown_content: 原始Markdown内容
        ocr_results: URL到OCR描述的映射

    Returns:
        str: 带OCR描述的Markdown内容
    """
    if not ocr_results:
        return markdown_content

    # 匹配markdown图片语法: ![alt](url)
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
            for ocr_url, ocr_desc in ocr_results.items():
                # URL匹配检查
                if image_url == ocr_url or image_url in ocr_url or ocr_url in image_url:
                    # 在图片下方插入OCR描述
                    result_lines.append('**以下为图片OCR识别内容：**')
                    result_lines.append(ocr_desc)
                    result_lines.append('**以上内容为本次图片识别内容**')
                    break

    return '\n'.join(result_lines)


def replace_emoticon_paths(content: str) -> str:
    """
    将包含 /images/icons/emoticons/ 的markdown图片语法替换为只保留文件名
    
    示例:
        输入: "![(error)](/images/icons/emoticons/error.svg)"
        输出: "error.svg"
        
        输入: "text ![(smile)](/wiki/images/icons/emoticons/smile.svg) more text"
        输出: "text smile.svg more text"
        
        输入: "![(error)](error.svg)"  # 没有emoticons路径的也会处理
        输出: "error.svg"
    
    Args:
        content: 需要处理的文本内容（markdown格式）
    
    Returns:
        str: 替换后的内容
    """
    # 匹配markdown图片语法: ![任意内容](路径)
    # 如果路径包含 /images/icons/emoticons/ 或者直接是 *.svg，则替换为文件名
    pattern = r'!\[[^\]]*\]\((?:.*?/images/icons/emoticons/)?([^/\s)]+\.svg)\)'
    
    def replacer(match):
        # match.group(1) 是文件名（*.svg）
        return match.group(1)
    
    # 执行替换
    result = re.sub(pattern, replacer, content)
    
    return result