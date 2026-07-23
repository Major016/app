#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
独立的缓存Key生成器
基于GPT-SoVITS项目的缓存逻辑实现

使用示例:
    from cache_key_generator import CacheKeyGenerator
    
    generator = CacheKeyGenerator()
    
    # 生成单个文本的缓存key
    key = generator.generate_cache_key(text="你好世界", speaker="sh_fuyuyang")
    print(key)  # 输出: a1b2c3d4e5f6...
    
    # 生成分段文本的缓存keys
    keys = generator.generate_segment_cache_keys(
        text="你好，世界！这是一个测试。", 
        speaker="sh_fuyuyang"
    )
    print(keys)  # 输出: [('你好，', 'key1'), ('世界！', 'key2'), ('这是一个测试。', 'key3')]
"""

import hashlib
import re
from typing import List, Tuple, Dict, Any, Optional
import json


class CacheKeyGenerator:
    """缓存Key生成器"""
    
    def __init__(self, 
                 keys: List[str] = None,
                 hash_algorithm: str = 'sha256',
                 encoding: str = 'utf-8'):
        """
        初始化缓存Key生成器
        
        Args:
            keys: 参与缓存key计算的字段列表，默认为['text', 'speaker']
            hash_algorithm: 哈希算法，支持'md5', 'sha1', 'sha256'等
            encoding: 字符串编码格式
        """
        self.keys = keys or ['text', 'speaker']
        self.hash_algorithm = hash_algorithm.lower()
        self.encoding = encoding
        
        # 验证哈希算法
        if not hasattr(hashlib, self.hash_algorithm):
            raise ValueError(f"不支持的哈希算法: {hash_algorithm}")
    
    def generate_cache_key(self, **kwargs) -> str:
        """
        生成单个缓存key
        
        Args:
            **kwargs: 包含text, speaker等参数的字典
            
        Returns:
            str: 32位十六进制缓存key
            
        Examples:
            >>> generator = CacheKeyGenerator()
            >>> key = generator.generate_cache_key(text="你好", speaker="sh_fuyuyang")
            >>> print(len(key))  # 32
        """
        # 按照keys顺序提取参数值
        values = []
        for key in self.keys:
            if key in kwargs:
                values.append(str(kwargs[key]))
            else:
                raise ValueError(f"缺少必需的参数: {key}")
        
        # 创建用于哈希的字符串
        hash_string = self._create_hash_string(values, kwargs)
        
        # 计算哈希值
        hash_obj = getattr(hashlib, self.hash_algorithm)()
        hash_obj.update(hash_string.encode(self.encoding))
        
        return hash_obj.hexdigest()
    
    def _create_hash_string(self, values: List[str], kwargs: Dict[str, Any]) -> str:
        """
        创建用于哈希计算的字符串
        
        Args:
            values: 主要参数值列表
            kwargs: 所有参数字典
            
        Returns:
            str: 用于哈希的字符串
        """
        # 基础字符串：主要参数用分隔符连接
        base_string = "|".join(values)
        
        # 添加额外参数（如果有的话）
        extra_params = {}
        for key, value in kwargs.items():
            if key not in self.keys and key not in ['text']:  # 排除主要参数
                extra_params[key] = value
        
        if extra_params:
            # 对额外参数进行排序，确保一致性
            sorted_extras = sorted(extra_params.items())
            extra_string = json.dumps(sorted_extras, ensure_ascii=False, sort_keys=True)
            base_string += f"||{extra_string}"
        
        return base_string
    
    def split_text_by_punctuation(self, text: str) -> List[str]:
        """
        按标点符号分割文本
        
        Args:
            text: 输入文本
            
        Returns:
            List[str]: 分割后的文本段列表
            
        Examples:
            >>> generator = CacheKeyGenerator()
            >>> segments = generator.split_text_by_punctuation("你好，世界！这是测试。")
            >>> print(segments)  # ['你好，', '世界！', '这是测试。']
        """
        # 中文标点符号
        punctuation = '，。！？、；：'
        
        # 使用正则表达式分割，保留标点符号
        segments = [s for s in re.split(r'([，。！？、；：])', text) if s.strip()]
        
        result = []
        i = 0
        while i < len(segments):
            segment = segments[i]
            # 如果当前段是标点符号，合并到前一段
            if segment in punctuation and result:
                result[-1] += segment
            # 如果当前段不是标点符号
            elif segment not in punctuation:
                # 检查下一段是否是标点符号
                if i + 1 < len(segments) and segments[i + 1] in punctuation:
                    result.append(segment + segments[i + 1])
                    i += 1  # 跳过下一个标点符号
                else:
                    result.append(segment)
            i += 1
        
        # 过滤空字符串和只包含空白字符的段
        return [seg.strip() for seg in result if seg.strip()]
    
    def has_placeholder(self, text: str) -> bool:
        """
        检查文本是否包含占位符 [...]
        
        Args:
            text: 输入文本
            
        Returns:
            bool: 是否包含占位符
            
        Examples:
            >>> generator = CacheKeyGenerator()
            >>> generator.has_placeholder("这是[MTAwMDAxBBEQ]测试")  # True
            >>> generator.has_placeholder("这是普通测试")  # False
        """
        # 检查是否包含 [xxx] 格式的占位符
        pattern = r'\[([A-Za-z0-9+/=]+)\]'
        return bool(re.search(pattern, text))
    
    def generate_segment_cache_keys(self, text: str, **kwargs) -> List[Tuple[str, Optional[str]]]:
        """
        为分段文本生成缓存keys
        
        Args:
            text: 完整文本
            **kwargs: 其他参数（如speaker等）
            
        Returns:
            List[Tuple[str, Optional[str]]]: (文本段, 缓存key)的列表
            包含占位符的段返回None作为缓存key
            
        Examples:
            >>> generator = CacheKeyGenerator()
            >>> keys = generator.generate_segment_cache_keys(
            ...     text="你好，世界！", 
            ...     speaker="sh_fuyuyang"
            ... )
            >>> print(keys)  # [('你好，', 'abc123...'), ('世界！', 'def456...')]
        """
        segments = self.split_text_by_punctuation(text)
        result = []
        
        for segment in segments:
            if self.has_placeholder(segment):
                # 包含占位符的段不生成缓存key
                result.append((segment, None))
            else:
                # 生成缓存key
                cache_key = self.generate_cache_key(text=segment, **kwargs)
                result.append((segment, cache_key))
        
        return result
    
    def generate_batch_cache_keys(self, texts: List[str], **kwargs) -> Dict[str, str]:
        """
        批量生成缓存keys
        
        Args:
            texts: 文本列表
            **kwargs: 其他参数
            
        Returns:
            Dict[str, str]: {文本: 缓存key} 的映射字典
        """
        result = {}
        for text in texts:
            if not self.has_placeholder(text):
                result[text] = self.generate_cache_key(text=text, **kwargs)
        return result
    
    def validate_cache_key(self, cache_key: str) -> bool:
        """
        验证缓存key格式是否正确
        
        Args:
            cache_key: 缓存key字符串
            
        Returns:
            bool: 是否为有效的缓存key
        """
        if not isinstance(cache_key, str):
            return False
        
        # 根据哈希算法验证长度
        expected_lengths = {
            'md5': 32,
            'sha1': 40,
            'sha256': 64,
        }
        
        expected_length = expected_lengths.get(self.hash_algorithm)
        if expected_length and len(cache_key) != expected_length:
            return False
        
        # 验证是否为十六进制字符串
        try:
            int(cache_key, 16)
            return True
        except ValueError:
            return False


# 便捷函数
def generate_cache_key(text: str, speaker: str, **kwargs) -> str:
    """
    便捷函数：生成单个缓存key
    
    Args:
        text: 文本内容
        speaker: 说话人ID
        **kwargs: 其他参数
        
    Returns:
        str: 缓存key
    """
    generator = CacheKeyGenerator()
    return generator.generate_cache_key(text=text, speaker=speaker, **kwargs)


def generate_segment_cache_keys(text: str, speaker: str, **kwargs) -> List[Tuple[str, Optional[str]]]:
    """
    便捷函数：为分段文本生成缓存keys
    
    Args:
        text: 完整文本
        speaker: 说话人ID
        **kwargs: 其他参数
        
    Returns:
        List[Tuple[str, Optional[str]]]: (文本段, 缓存key)的列表
    """
    generator = CacheKeyGenerator()
    return generator.generate_segment_cache_keys(text=text, speaker=speaker, **kwargs)


if __name__ == "__main__":
    # 测试代码
    generator = CacheKeyGenerator()
    
    # 测试单个缓存key生成
    print("=== 单个缓存key生成测试 ===")
    key1 = generator.generate_cache_key(text="这件事对[MTAwMDAxzfeqhJalRdMpXQ46MoYvmU][MTAwMDAxjLIGIbxUQncv4g2Rluo07Y]本人很重要，希望您能转告她今天尽快处理在环呗的业务，打扰您了，再见！", speaker="sh_fuyuyang")
    print(f"缓存key: {key1}")
    print(f"长度: {len(key1)}")
    
    # 测试分段缓存key生成
    print("\n=== 分段缓存key生成测试 ===")
    text = "你好，世界！这是一个测试。包含[MTAwMDAxBBEQ]占位符的内容。"
    segments = generator.generate_segment_cache_keys(text=text, speaker="sh_fuyuyang")
    
    for segment, key in segments:
        if key:
            print(f"文本段: '{segment}' -> 缓存key: {key}")
        else:
            print(f"文本段: '{segment}' -> 跳过(包含占位符)")
    
    # 测试文本分割
    print("\n=== 文本分割测试 ===")
    test_text = "这件事对[MTAwMDAxzfeqhJalRdMpXQ46MoYvmU][MTAwMDAxjLIGIbxUQncv4g2Rluo07Y]本人很重要，希望您能转告她今天尽快处理在环呗的业务，打扰您了，再见！"
    segments = generator.split_text_by_punctuation(test_text)
    print(f"原文本: {test_text}")
    print(f"分割结果: {segments}")
    
    # 测试占位符检测
    print("\n=== 占位符检测测试 ===")
    test_cases = [
        "普通文本",
        "包含[MTAwMDAxBBEQ]占位符",
        "多个[ABC123][DEF456]占位符",
        "这是[MTAwMDAxBBEQfstpTIElOoc98vaVeM]测试文本"
    ]
    
    for case in test_cases:
        has_ph = generator.has_placeholder(case)
        print(f"'{case}' -> 包含占位符: {has_ph}")
