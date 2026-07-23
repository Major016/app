import hashlib
import json
from typing import List, Tuple, Dict, Any, Optional

def string_to_sha256(input_string: str) -> str:
    """
    计算一个字符串的 SHA-256 哈希值。

    Args:
        input_string: 需要进行哈希计算的原始字符串。

    Returns:
        一个64个字符长的、小写的十六进制字符串，代表其 SHA-256 哈希值。
    """
    # 检查输入是否为字符串
    if not isinstance(input_string, str):
        raise TypeError("输入必须是一个字符串。")

    # 将字符串编码为UTF-8字节序列，然后进行哈希计算并返回十六进制摘要
    return hashlib.sha256(input_string.encode('utf-8')).hexdigest()


def process_multiline_text_to_sha256(text_block: str) -> str:
    """
    将一个多行文本字符串按行进行 SHA-256 转换。

    Args:
        text_block: 包含多行文本的字符串，行与行之间用换行符分隔。

    Returns:
        一个格式化后的字符串，每行包含 "原始文本<TAB>哈希值"。
        会跳过输入中的空行。
    """
    # 使用 .strip() 移除首尾可能存在的空白，.splitlines() 将文本分割成行列表
    lines = text_block.strip().splitlines()

    formatted_results = []

    for line in lines:
        # 确保我们不处理因格式问题产生的空行
        if line.strip():
            # 计算当前行的哈希值
            # hash_value = string_to_sha256(line)
            hash_value = generate_cache_key(text=line, speaker="sh_fuyuyang")
            # 格式化输出，并添加到结果列表中
            formatted_results.append(f"{line}\t{hash_value}")

    # 使用换行符将所有格式化后的行连接成一个单一的字符串
    return "\n".join(formatted_results)

def generate_cache_key(keys, **kwargs) -> str:
    """
    生成单个缓存key

    Args:
        **kwargs: 包含text, speaker等参数的字典

    Returns:
        str: 32位十六进制缓存key

    Examples:
        # >>> generator = CacheKeyGenerator()
        # >>> key = generator.generate_cache_key(text="你好", speaker="sh_fuyuyang")
        # >>> print(len(key))  # 32
    """
    # 按照keys顺序提取参数值
    values = []
    for key in keys:
        if key in kwargs:
            values.append(str(kwargs[key]))
        else:
            raise ValueError(f"缺少必需的参数: {key}")

    # 创建用于哈希的字符串
    hash_string = create_hash_string(values, kwargs)

    # 计算哈希值
    hash_obj = getattr(hashlib, 'md5')()
    hash_obj.update(hash_string.encode('utf-8'))

    return hash_obj.hexdigest()

def create_hash_string(keys, values: List[str], kwargs: Dict[str, Any]) -> str:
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
        if key not in keys and key not in ['text']:  # 排除主要参数
            extra_params[key] = value

    if extra_params:
        # 对额外参数进行排序，确保一致性
        sorted_extras = sorted(extra_params.items())
        extra_string = json.dumps(sorted_extras, ensure_ascii=False, sort_keys=True)
        base_string += f"||{extra_string}"

    return base_string
# --- 使用示例 ---

if __name__ == "__main__":
    # 将您提供的多行文本作为一个字符串变量
    input_text = """
你好
你好啊
你好！
喂，请问你是张三吗？
请问你是张三吗？
这件事对[MTAwMDAxzfeqhJalRdMpXQ46MoYvmU][MTAwMDAxjLIGIbxUQncv4g2Rluo07Y]本人很重要，
希望你能转告他今天尽快处理在环呗的业务，
打扰你了，
再见！
我们是[@产品名称]的，
之前确实给你来过电话的。
如果你有任何疑问，
请联系环呗APP或环呗微信公众号在线客服进行咨询，
也可以直接拨打我们的客服热线400-681-6666，
工作人员会解答你的问题。
先不打扰你了，
我们环呗收到了你的注册信息，
预估可以给到你最高61200元的额度，
具体以审核为准，
申请特别简单，
跟你说一下好吧？
您好
您好啊
您好！
喂，请问您是李四吗？
请问您是李四吗？
希望您能转告她今天尽快处理在环呗的业务，
打扰您了，
之前确实给您来过电话的。
如果您有任何疑问，
工作人员会解答您的问题。
先不打扰您了，
我们环呗收到了您的注册信息，
预估可以给到您最高81200元的额度，
跟您说一下好吧？
"""

    # 调用主函数进行处理
    output_with_hashes = process_multiline_text_to_sha256(input_text)

    # 打印最终结果
    print(output_with_hashes)