#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
提取Markdown文件中所有包含/htestai/api/v1/wiki-meta/的地址
"""

import re
from typing import Set


def extract_wiki_urls_from_md(content: str) -> Set[str]:
    """
    从Markdown文件中提取所有包含/htestai/api/v1/wiki-meta/的地址
    
    Args:
        content: Markdown文件
        
    Returns:
        包含所有匹配地址的集合
    """
    wiki_urls = set()
    
    try:
        # 使用正则表达式匹配所有包含/htestai/api/v1/wiki-meta/的地址
        # 先匹配Markdown链接格式 [text](url) 或 [](url)
        markdown_pattern = r'\[.*?\]\((.*?/htestai/api/v1/wiki-meta/.*?)\)'
        markdown_matches = re.findall(markdown_pattern, content)

        for url in markdown_matches:
            # 清理URL，移除可能的标点符号
            clean_url = url.strip('.,;!?')
            if clean_url:
                wiki_urls.add(clean_url)

        # 再匹配其他格式的URL（不包含在Markdown链接中的）
        # 匹配模式：任意字符 + /htestai/api/v1/wiki-meta/ + 任意字符
        pattern = r'[^\s]*/htestai/api/v1/wiki-meta/[^\s\)]*'
        matches = re.findall(pattern, content)

        for match in matches:
            # 清理匹配结果，移除可能的标点符号
            clean_url = match.strip('.,;!?')

            # 移除开头的 [] 部分（如果不是Markdown链接格式）
            if not re.search(r'\[.*?\]\(.*?\)', clean_url):
                clean_url = re.sub(r'^\[\]', '', clean_url)

            # 确保URL不为空且以http或localhost开头
            if clean_url and (clean_url.startswith('http') or clean_url.startswith('localhost')):
                wiki_urls.add(clean_url)
    except Exception as e:
        print(f"读取文件时出错：{e}")
    
    return wiki_urls
