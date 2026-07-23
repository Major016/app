from __future__ import annotations
import re

PLACEHOLD = object()


def has_placehold(text: str) -> bool:
    symbol = []
    for i, c in enumerate(text):
        if len(symbol) >= 1 and c == ']':  # any '[...]' exists
            return True
        if c == '[':
            symbol.append(i)
    return False


def count_char(text: str, placehold_as: int = 5):
    cnt = 0
    placehold_symbol = []
    for i, c in enumerate(text):
        if c not in '[]' and not placehold_symbol:
            cnt += 1
            continue
        if c == ']':
            if not placehold_symbol:
                cnt += 1
            elif len(placehold_symbol) == 1:
                cnt += placehold_as
                placehold_symbol.pop()
            else:
                return -1
        if c == '[':
            placehold_symbol.append(i)
    return cnt


def extract_placeholders(text):
    """
    使用正则表达式从文本中提取所有由方括号[]包裹的内容。

    Args:
        text: 包含占位符的输入字符串。

    Returns:
        一个包含所有提取到的占位符内容的列表。
    """
    # 正则表达式模式：
    # \[   - 匹配一个字面的左方括号'['。需要使用反斜杠'\'进行转义，因为它在正则表达式中有特殊含义。
    # (    - 开始一个捕获组。findall函数会返回捕获组中的内容。
    # .*?  - 匹配任何字符（'.'代表任何字符，'*'代表零次或多次）。
    #      - '?'使其成为非贪婪模式，这意味着它会匹配尽可能少的字符，直到遇到下一个模式（也就是'\]'）。
    #      - 如果不使用'?'，对于像'[a][b]'这样的字符串，贪婪模式的'.*'会从第一个'['一直匹配到最后一个']'，得到'a][b'。
    # )    - 结束捕获组。
    # \]   - 匹配一个字面的右方括号']'。同样需要转义。
    pattern = r'\[(.*?)\]'
    
    # re.findall() 会查找字符串中所有与模式匹配的非重叠部分，
    # 并将所有捕获组的内容作为一个列表返回。
    return re.findall(pattern, text)


def replace_placeholders_with_faker_names(text):
    """
    使用 Faker 生成的随机姓名替换文本中所有由方括号[]包裹的占位符。

    Args:
        text: 包含占位符的输入字符串。

    Returns:
        一个将所有占位符替换为随机姓名的新字符串。
    """
    from itertools import cycle
    from random import choice
    try:
        from faker import Faker
    except ImportError as e:
        raise ImportError('install faker with:\n\tpip install Faker') from e

    # 初始化 Faker 生成器
    fake = Faker('zh_CN') # 使用中文数据

    # 正则表达式模式：
    # \[   - 匹配一个字面的左方括号'['。
    # .*?  - 非贪婪地匹配方括号内的任何字符。
    # \]   - 匹配一个字面的右方括号']'。
    # 这个模式会匹配整个占位符，例如 '[MTAwMDAx...]'。
    pattern = r'\[.*?\]'
    
    # re.sub() 函数用于执行替换。
    # 第一个参数是需要匹配的模式。
    # 第二个参数是替换内容。这里我们传入一个 lambda 函数。
    #   对于每一个找到的匹配项，re.sub() 都会调用这个 lambda 函数，
    #   并用函数的返回值来替换匹配到的子字符串。
    #   lambda _: fake.name() 的意思是 "忽略匹配对象，直接调用 fake.name() 并返回其结果"。
    # 第三个参数是原始输入文本。
    iter_ = cycle((fake.name_male, lambda : '先生', fake.name_female, lambda : '女士'))
    for _ in range(choice([0, 2])):
        next(iter_)
    return re.sub(pattern, lambda _: next(iter_)(), text)
