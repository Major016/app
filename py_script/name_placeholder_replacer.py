#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
中文姓名占位符替换工具

功能：将字符串中的占位符替换为随机生成的中文姓名和称谓
占位符说明：
- @name: 替换为随机的完整姓名
- @DXname: 替换为随机的姓氏  
- @gender: 替换为随机的"先生"或"女士"
- @DXgender: 替换为随机的"先生"或"女士"
"""

def replace_placeholders(text: str) -> str:
    """
    替换字符串中的占位符为随机生成的中文姓名和称谓
    
    占位符说明：
    - @name: 替换为随机的完整姓名
    - @DXname: 替换为随机的姓氏
    - @gender: 替换为随机的"先生"或"女士"
    - @DXgender: 替换为随机的"先生"或"女士"
    
    :param text: 包含占位符的原始字符串
    :return: 替换后的字符串
    """
    from faker import Faker
    
    fake = Faker('zh_CN')
    
    # 为每个占位符生成随机值
    replacements = {}
    
    # 检查是否包含 @name 占位符
    if '@name' in text:
        replacements['@name'] = fake.name()
    
    # 检查是否包含 @DXname 占位符
    if '@DXname' in text:
        replacements['@DXname'] = fake.last_name()
    
    # 检查是否包含 @gender 占位符
    if '@gender' in text:
        replacements['@gender'] = fake.random_element(elements=('先生', '女士'))
    
    # 检查是否包含 @DXgender 占位符
    if '@DXgender' in text:
        replacements['@DXgender'] = fake.random_element(elements=('先生', '女士'))
    
    # 执行替换
    result = text
    for placeholder, value in replacements.items():
        result = result.replace(placeholder, value)
    
    return result


def batch_replace_placeholders(text_list: list) -> list:
    """
    批量替换文本列表中的占位符
    
    :param text_list: 包含占位符的文本列表
    :return: 替换后的文本列表
    """
    return [replace_placeholders(text) for text in text_list]


def test_replace_placeholders():
    """测试占位符替换函数"""
    test_cases = [
        "您好@name@gender，请问您需要什么帮助吗？",
        "@DXname@DXgender，您的订单已经处理完成。",
        "尊敬的@name@gender，感谢您的来电，@DXname@DXgender会为您服务。",
        "可以理解@name@gender，不过欠款是一定要处理的，希望@DXname@DXgender能妥善处理。",
        "@name@gender您好，这里是客服中心，@DXname@DXgender为您服务。",
        "感谢@name@gender的耐心等待，@DXname@DXgender会尽快为您处理。"
    ]
    
    print("占位符替换测试结果：")
    print("=" * 60)
    
    for i, test_text in enumerate(test_cases, 1):
        print(f"测试 {i}:")
        print(f"原文: {test_text}")
        print(f"替换后: {replace_placeholders(test_text)}")
        print("-" * 40)
    
    # 测试批量替换
    print("\n批量替换测试：")
    print("=" * 60)
    batch_results = batch_replace_placeholders(test_cases)
    for i, (original, replaced) in enumerate(zip(test_cases, batch_results), 1):
        print(f"批量 {i}:")
        print(f"原文: {original}")
        print(f"替换后: {replaced}")
        print("-" * 40)


def generate_tts_corpus_with_names(base_texts: list, count: int = 10) -> list:
    """
    基于基础文本模板生成包含随机姓名的TTS语料库
    
    :param base_texts: 包含占位符的基础文本模板列表
    :param count: 每个模板生成的变体数量
    :return: 生成的语料库列表
    """
    corpus = []
    for base_text in base_texts:
        for _ in range(count):
            corpus.append(replace_placeholders(base_text))
    return corpus


# 使用示例
if __name__ == "__main__":
    # 运行测试
    test_replace_placeholders()
    
    print("\n" + "=" * 60)
    print("TTS语料库生成示例：")
    print("=" * 60)
    
    # 示例：生成TTS测试语料
    base_templates = [
        "可以理解@name@gender，不过欠款是一定要处理的，不还款影响的是您自己，希望@DXname@DXgender能妥善处理，那先不打扰您了，再见。",
        "您好@name@gender，欢迎使用智能语音服务，@DXname@DXgender祝您生活愉快。",
        "@name@gender您好，请问您需要什么帮助吗？@DXname@DXgender很乐意为您服务。"
    ]
    
    # 生成语料库
    tts_corpus = generate_tts_corpus_with_names(base_templates, count=3)
    
    print(f"生成了 {len(tts_corpus)} 条TTS测试语料：")
    for i, text in enumerate(tts_corpus, 1):
        print(f"{i:2d}. {text}")
    
    print("\n" + "=" * 60)
    print("单次替换示例：")
    print("=" * 60)
    
    # 单次替换示例
    sample_text = "尊敬的@name@gender，您好！这里是@DXname@DXgender为您提供的专业服务。"
    print(f"原文: {sample_text}")
    
    # 生成多个不同的替换结果
    for i in range(5):
        print(f"替换 {i+1}: {replace_placeholders(sample_text)}")
