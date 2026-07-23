import os
import re
import time

from faker import Faker

# 初始化 Faker 库，使用中文本地化
fake = Faker('zh_CN')


def replace_placeholders3(text: str) -> str:
    """
    按照多步骤规则替换文本中的占位符。

    Args:
        text: 包含占位符的原始字符串。

    Returns:
        替换占位符后的字符串。
    """
    # (1) 首先按照固定规则进行替换
    # 使用 lambda 函数确保每次替换都生成新的随机数据
    replacements_map = {
        '[@name]': lambda: fake.name(),
        '[@DXname]': lambda: fake.last_name(),
        '[DXname]': lambda: fake.last_name(),
        '[@客户姓名]': lambda: fake.name(),
        '[客户姓名]': lambda: fake.name(),
        '[@DXgender]': lambda: fake.random_element(elements=('先生', '女士')),
        '[DXgender]': lambda: fake.random_element(elements=('先生', '女士')),
        '[@gender]': lambda: fake.random_element(elements=('先生', '女士')),
        '[@客户性别]': lambda: fake.random_element(elements=('先生', '女士')),
        '[客户性别]': lambda: fake.random_element(elements=('先生', '女士')),
        '[@产品名称]': lambda: '环呗金融',
        '[产品名称]': lambda: '环呗金融',
        '[CustomerAmt]': lambda: f'{fake.pydecimal(right_digits=2, positive=True, min_value=100.00, max_value=20000.00):.2f}',
        '[CustomerOvdAmt]': lambda: f'{fake.pydecimal(right_digits=2, positive=True, min_value=100.00, max_value=20000.00):.2f}',
        '[CustomerTotalUnpaidAmount]': lambda: f'{fake.pydecimal(right_digits=2, positive=True, min_value=100.00, max_value=20000.00):.2f}',
        '[OrderCountAmt]': lambda: f'{fake.pydecimal(right_digits=2, positive=True, min_value=100.00, max_value=20000.00):.2f}',
        '[@逾期金额]': lambda: f'{fake.pydecimal(right_digits=2, positive=True, min_value=100.00, max_value=20000.00):.2f}',
        '[@预审额度]': lambda: f'{fake.pydecimal(right_digits=2, positive=True, min_value=100.00, max_value=20000.00):.2f}',
        '[@可用额度]': lambda: f'{fake.pydecimal(right_digits=2, positive=True, min_value=100.00, max_value=20000.00):.2f}',
        '[@credit]': lambda: f'{fake.pydecimal(right_digits=2, positive=True, min_value=100.00, max_value=20000.00):.2f}',
        '[@客服电话]': lambda: '80066612345',
        '[@渠道]': lambda: 'APP',
        '[@逾期天数]': lambda: str(fake.random_int(min=1, max=365)),
        '[逾期时间]': lambda: str(fake.random_int(min=1, max=365)),
        '[CustomerOvdDay]': lambda: str(fake.random_int(min=1, max=365)),
        '[APP/微信小程序]': lambda: '环呗APP或微信小程序',
        '[反问]': lambda: '您看可以吗？',
        '[还差几步]': lambda: f'还差{fake.random_int(min=1, max=5)}步',
        '[还款方式]': lambda: '我们支持App内还款、微信公众号还款及银行卡自动代扣，您可以灵活选择。',
        '[年份]': lambda: fake.random_element(elements=('2024', '2025')),
        '[月份]': lambda: str(fake.random_int(min=1, max=12)),
        '[日]': lambda: str(fake.random_int(min=1, max=31)),
        '[提醒还款]': lambda: '为保障您的合法权益，避免不必要的法律纠纷，我们郑重敦促您立即履行还款义务。',
        '[提醒还款时间]': lambda: '晚上8',
    }

    for placeholder, generator in replacements_map.items():
        # 必须检查 placeholder 是否存在，因为某些占位符可能已被更早的步骤替换掉
        if placeholder in text:
            text = text.replace(placeholder, generator())

    # (2) 其次对“[xxxx]天”进行替换
    # 使用 re.sub 和 lambda 函数，对所有匹配项进行替换
    # 正则表达式 `\[.*?\]天` 匹配以 '[' 开头，以 ']天' 结尾的非贪婪模式字符串
    text = re.sub(r'\[.*?\]天', lambda match: f'{fake.random_int(min=1, max=365)}天', text)

    # (3) 再对“[xxxx]元”进行替换
    # 正则表达式 `\[.*?\]元` 匹配以 '[' 开头，以 ']元' 结尾的非贪婪模式字符串
    text = re.sub(r'\[.*?\]元', lambda
        match: f'{fake.pydecimal(right_digits=2, positive=True, min_value=100.00, max_value=20000.00):.2f}元', text)

    # (4) 再对连续的两个“[xxxx][xxxx]”进行替换
    # 正则表达式 `(\[.*?\])(\[.*?\])` 匹配连续的两个 [...] 块
    text = re.sub(r'(\[.*?\])(\[.*?\])', lambda match: fake.name() + fake.random_element(elements=('先生', '女士')),
                  text)

    # (5) 最后对剩余的“[xxxx]”进行替换
    # 正则表达式 `\[.*?\]` 匹配所有剩余的 [...] 块
    text = re.sub(r'\[.*?\]', lambda match: fake.name() + fake.random_element(elements=('先生', '女士')), text)

    return text



# 获取当前脚本所在目录
script_dir = os.path.dirname(__file__) if '__file__' in locals() else '.'
TEXT_CORPUS_FILE = os.path.join(script_dir, "tts_corpus88.txt")

# 开始处理文件
TEXT_CORPUS = []
with open(TEXT_CORPUS_FILE, 'r', encoding='utf-8') as f:
    for line in f:
        line = line.strip()
        if line:  # 跳过空行
            line = replace_placeholders3(line)
            TEXT_CORPUS.append(line)

# 打印最终结果
print("--- Corpus 处理完成 ---")
# for processed_line in TEXT_CORPUS:
#     print(processed_line)

# 将TEXT_CORPUS列表内容输出到文件中
timestamp = time.strftime("%Y%m%d%H%M%S")
TEXT_CORPUS_FILE = os.path.join(script_dir, f"tts_corpus_{timestamp}.txt")
with open(TEXT_CORPUS_FILE, 'w', encoding='utf-8') as f:
    for line in TEXT_CORPUS:
        f.write(line + '\n')