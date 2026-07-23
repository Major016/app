# import re
#
#
# def calculate_speech_duration_final(
#         text: str,
#         speed: float = 7.0,
#         pause_time: float = 0.2,
#         buffer_time: float = 0.1,
#         min_duration: float = 1.0
# ) -> float:
#     """
#     计算一个更精确、更实用的播报时间（秒）。
#
#     它综合考虑了：
#     - 基础语速
#     - 标点停顿
#     - 启齿和收尾的缓冲时间
#     - 一个最小的时长限制
#
#     Args:
#         text (str): 需要计算时长的文本。
#         speed (float, optional): 语速，单位：字/秒。默认为 4.0。
#         pause_time (float, optional): 每个停顿符号额外增加的秒数。默认为 0.5。
#         buffer_time (float, optional): 在总时长基础上额外增加的缓冲时间。默认为 0.5。
#         min_duration (float, optional): 返回的最小秒数。默认为 1.0。
#
#     Returns:
#         float: 最终估算出的播报秒数。
#     """
#     if not text or not isinstance(text, str):
#         return 0.0
#
#     text_length = len(text.strip())  # 使用 .strip() 忽略首尾空格
#     if text_length == 0:
#         return 0.0
#
#     # 1. 计算基础朗读时间
#     base_duration = text_length / speed
#
#     # 2. 统计停顿符号数量
#     pause_symbols = re.findall(r'[，。？！；,?!;]', text)
#     num_pauses = len(pause_symbols)
#
#     # 3. 计算额外停顿时间
#     total_pause_duration = num_pauses * pause_time
#
#     # 4. 计算总时长（包含缓冲）
#     calculated_duration = base_duration + total_pause_duration + buffer_time
#
#     # 5. 应用最小时间限制
#     final_duration = max(calculated_duration, min_duration)
#
#     return round(final_duration, 2)
#
#
# # --- 使用示例 ---
# text3 = "您好，欢迎使用本系统。请问有什么可以帮您？"  # 22个字符, 3个停顿
# duration3 = calculate_speech_duration_final(text3)
# print(f"\n文本: '{text3}' (长度: {len(text3)})")
# print(f"估算时长 (最终版): {duration3} 秒")  # 预期: (22 / 4) + (3 * 0.5) + 0.5 = 5.5 + 1.5 + 0.5 = 7.5 秒
#
# text4 = "好的"  # 2个字符, 0个停顿
# duration4 = calculate_speech_duration_final(text4)
# print(f"\n文本: '{text4}' (长度: {len(text4)})")
# # 计算值: (2/4) + 0 + 0.5 = 1.0 秒。 max(1.0, 1.0) = 1.0
# print(f"估算时长 (最终版): {duration4} 秒")
#
# text5 = "请输入还被APP注册使用的身份证号码，字母请用星号键代替，结束请按井号键。"
# duration5 = calculate_speech_duration_final(text5)
# print(f"\n文本: '{text5}' (长度: {len(text5)})")
# # 计算值: (2/4) + 0 + 0.5 = 1.0 秒。 max(1.0, 1.0) = 1.0
# print(f"估算时长 (最终版): {duration5} 秒")


import re


def calculate_speech_duration_with_pauses(text: str, speed: float = 5.0, pause_time: float = 0.5) -> float:
    """
    计算播报时间，并额外考虑了常见标点符号的停顿。

    Args:
        text (str): 需要计算时长的文本。
        speed (float, optional): 语速，单位：字/秒。默认为 4.0。
        pause_time (float, optional): 每个停顿符号额外增加的秒数。默认为 0.5。

    Returns:
        float: 估算出的播报秒数。
    """
    if not text or not isinstance(text, str):
        return 0.0

    text_length = len(text)
    if text_length == 0:
        return 0.0

    # 1. 计算基础的朗读时间
    base_duration = text_length / speed

    # 2. 统计需要停顿的标点符号数量
    # 我们考虑中文和英文的逗号、句号、问号、感叹号、分号
    pause_symbols = re.findall(r'[，。？！；,?!;]', text)
    num_pauses = len(pause_symbols)

    # 3. 计算额外的停顿时间
    total_pause_duration = num_pauses * pause_time

    # 4. 计算总时长
    total_duration = base_duration + total_pause_duration

    # 5. 取整，且小于5秒时取5秒
    return max(int(round(total_duration, 0)),5)


# --- 使用示例 ---
text2 = "请输入还被APP注册使用的身份证号码，字母请用星号键代替，结束请按井号键。"  # 22个字符, 3个停顿
text2 = '没有查到记录'
duration2 = calculate_speech_duration_with_pauses(text2)
print(f"\n文本: '{text2}' (长度: {len(text2)})")
print(f"估算时长 (带停顿版): {duration2} 秒")  # 预期: (22 / 4) + (3 * 0.5) = 5.5 + 1.5 = 7.0 秒