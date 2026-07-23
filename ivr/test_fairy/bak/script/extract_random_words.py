import random
from textrank4zh import TextRank4Keyword
from typing import List
def extract_random_words_by_textrank(text: str) -> List[str]:
    """
    [修正版] 使用成熟的第三方库 textrank4zh 从文本中提取关键词，并随机选择2到3个。
    修复了 'allow_speech_tags' 参数传递位置错误的bug。

    Args:
        text (str): 需要从中抽取词语的原始文本字符串。

    Returns:
        List[str]: 一个包含2到3个随机关键词的列表。
    """
    # 1. 在创建 TextRank4Keyword 对象时，通过构造函数传入词性过滤列表。
    # an‌：形容词性语素（如“非”在“非法”中）
    # i‌：习用语或成语（如“守株待兔”）
    # j‌：简称或略语（如“北大”代指“北京大学”）
    # l‌：习惯用语或固定短语（非成语，如“总而言之”）
    # n‌：普通名词（如“苹果”“桌子”）
    # nr‌：人名（如“张三”“李四”）
    # nrfg‌：音译人名或古代人名（如“爱因斯坦”“杜甫”）
    # ns‌：地名（如“北京”“长江”）
    # nt‌：机构团体名（如“联合国”“清华大学”）
    # nz‌：其他专有名词（如品牌名、专业术语）
    # t‌：时间名词（如“今天”“春季”）
    # v‌：动词（如“跑步”“阅读”）
    # vd‌：副动词（可作状语的动词，如“继续”在“继续进行”）
    # vn‌：动名词（动词作名词用，如“游泳”在“喜欢游泳”）
    # eng‌：英文单词（中文文本中嵌入的英文词汇）
    # 我们选择名词(n)、人名(nr)、地名(ns)、机构名(nt)、其他专名(nz)、动词(v)、形容词(a)、副词(d)
    # 有效地过滤掉助词、介词等无意义的词。
    tr4w = TextRank4Keyword(allow_speech_tags=['n', 'nr', 'ns', 'nt', 'nz', 'v', 'a', 'd'])

    # 2. 调用 analyze 方法时，只传入它支持的参数。
    tr4w.analyze(text=text, lower=True, window=2)

    # 3. 获取最重要的关键词列表
    keywords = [item.word for item in tr4w.get_keywords(num=20, word_min_len=2)]
    # print(keywords)

    # 4. 如果没有提取到任何关键词，返回空列表
    if not keywords:
        return []

    # 5. 确定要抽取的数量
    if len(keywords) <= 2:
        return keywords

    num_to_extract = random.randint(2, 3)
    num_to_extract = min(num_to_extract, len(keywords))

    # 6. 从关键词列表中随机抽样
    random_words = random.sample(keywords, num_to_extract)

    return random_words


# --- 使用示例 ---
if __name__ == '__main__':
    # sample_text1 = "环呗是和多家银行及金融机构合作放款，会受到放款方政策及系统影响。"
    # sample_text2 = "欢迎致电，我们将为您提供最优质的服务。"
    # sample_text3 = "您的验证码是886532，请在5分钟内输入，工作人员不会向您索取。"
    sample_text1 = '还款问题请按1，\n借款问题请按2，\n账户问题请按3，\n会员问题请按4，\n人工服务请按0，\n投诉与建议请按5，\n重听请按9'
    sample_text2 = '账务查询请按1，\n还款入账查询请按2，\n提前还款咨询请按3，\n结清证明请按4，\n未逾期还款问题请按5，\n返回上一级请按星号键，重听请按9，'
    sample_text3 = '提前还款费用请按1\n如何提前还款请按2\n返回上一级请按星号键，重听请按9'
    sample_text4 = "确认"
    sample_text5 = "您好"

    print(f"原始文本: \"{sample_text1}\"")
    extracted1 = extract_random_words_by_textrank(sample_text1)
    print(f"  -> 随机抽取的关键词: {extracted1}")
    print("-" * 30)
    # 将返回的列表以逗号分割输出
    print(f"  -> 随机抽取的关键词2: {','.join(extracted1)}")

    print(f"原始文本: \"{sample_text2}\"")
    extracted2 = extract_random_words_by_textrank(sample_text2)
    print(f"  -> 随机抽取的关键词: {extracted2}")
    print("-" * 30)

    print(f"原始文本: \"{sample_text3}\"")
    extracted3 = extract_random_words_by_textrank(sample_text3)
    print(f"  -> 随机抽取的关键词: {extracted3}")
    print("-" * 30)

    print(f"原始文本: \"{sample_text4}\"")
    extracted4 = extract_random_words_by_textrank(sample_text4)
    print(f"  -> 随机抽取的关键词: {extracted4}")
    print("-" * 30)

    print(f"原始文本: \"{sample_text5}\"")
    extracted5 = extract_random_words_by_textrank(sample_text5)
    print(f"  -> 随机抽取的关键词: {extracted5}")
    print("-" * 30)

    # 多次运行查看随机性
    print("多次运行查看随机性:")
    for i in range(5):
        print(f"  第 {i + 1} 次抽取: {extract_random_words_by_textrank(sample_text1)}")