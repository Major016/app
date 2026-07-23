import os
import re
from typing import TextIO


def calculate_at_symbol_segment_ratio(file_obj: TextIO) -> float:
    """
    逐行读取文件，按标点分割，合并短字符串，并计算含'@'的字符串占比。

    处理规则:
    1. 逐行读取记录。
    2. 使用标点符号（中英文逗号、句号、问号、叹号）进行分割。
    3. 若分割后的字符串长度小于6，则自动合并到下一个临近的分割字符串中。
       - 如果一个短字符串是最后一个，它将被合并到前一个字符串中。
    4. 计算处理后所有字符串中，包含'@'符号的字符串所占的百分比。

    Args:
        file_obj: 一个以文本模式打开的文件对象 (e.g., from open('filename.txt', 'r'))。

    Returns:
        一个浮点数，表示包含'@'符号的片段占总片段的百分比。
    """
    total_lines = 0
    total_segments = 0
    segments_with_at = 0

    # 正则表达式，用于按标点分割字符串，并保留标点在字符串末尾
    segment_pattern = re.compile(r'[^，。？！,?!]+[，。？！,?!]?')

    total_parts = {}
    for line in file_obj:
        line = line.strip()
        if not line:
            continue

        initial_parts = segment_pattern.findall(line)
        if not initial_parts:
            continue

        # 统计有效数据行数
        total_lines += 1

        # 合并长度小于6的字符串
        final_parts = []
        buffer = ""
        # for part in initial_parts:
        #     buffer += part
        #     if len(buffer) >= 6:
        #         # 将缓存内容buffer作为key添加到字典中，若字典中存在则字典value=value+1，否则value=1
        #         total_parts[buffer] = total_parts.get(buffer, 0) + 1
        #         final_parts.append(buffer)
        #         buffer = ""
        #
        # # 如果循环结束后缓冲区中还有内容 (意味着末尾的字符串太短)
        # # 将其合并到最后一个有效的片段中
        # if buffer:
        #     if final_parts:
        #         final_parts[-1] += buffer
        #     else:
        #         # 如果整行组合起来都不到3个字符
        #         final_parts.append(buffer)
        #         # 将缓存内容buffer作为key添加到字典中，若字典中存在则字典value=value+1，否则value=1
        #         total_parts[buffer] = total_parts.get(buffer, 0) + 1
        # 步骤 1: 遍历所有初步分割的子串，执行向前合并
        for part in initial_parts:
            buffer += part
            if len(buffer) >= 15:
                final_parts.append(buffer)
                buffer = ""

        # 步骤 2: 循环结束后，处理末尾可能剩下的小于6的子串
        # 如果 buffer 中还有内容，说明它是最后一个且长度小于6
        if buffer:
            if final_parts:  # 确保 final_parts 中有“前一个”子串可以合并
                # 将 buffer 的内容合并到 final_parts 的最后一个元素中
                final_parts[-1] += buffer
            else:
                # 特殊情况：如果整行处理完，只有一个长度小于6的子串
                # 此时 final_parts 为空，直接将 buffer 作为唯一元素添加
                final_parts.append(buffer)

        # 步骤 3: 在确认 final_parts 完全构建好之后，再更新统计字典
        for part in final_parts:
            # 将最终的子串作为key添加到字典中，若字典中存在则字典计数value=value+1，否则value=1
            total_parts[part] = total_parts.get(part, 0) + 1

        # 统计处理后的结果
        if final_parts:
            # print(final_parts)
            total_segments += len(final_parts)
            for part in final_parts:
                # if '@' in part:
                #     segments_with_at += 1
                # elif '[' in part and ']' in part:
                #     segments_with_at += 1
                if '[' in part and ']' in part:
                    segments_with_at += 1
                elif '{' in part and '}' in part:
                    segments_with_at += 1

    # 打印字典
    total_segments_2 = len(total_parts)
    segments_with_at_2 = 0
    k = 0
    for key, value in total_parts.items():
        k += 1
        print(f"{k}\t{key}\t{value}")
        if '@' in key:
            segments_with_at_2 += 1
        elif '[' in key and ']' in key:
            segments_with_at_2 += 1

    # 计算最终占比
    if total_segments == 0:
        return 0.0

    print("-----------------------")
    print(f"有效数据行总数: {total_lines}")
    print("-----------------------")
    ratio = (total_segments - segments_with_at) / total_segments * 100
    print(f"应拆分子句总数: {total_segments}")
    print(f"非参数化子句数: {total_segments - segments_with_at}")
    print(f"缓存占比: {ratio:.2f}%")
    print("-----------------------")
    ratio_2 = (total_segments_2 - segments_with_at_2) / total_segments_2 * 100
    print(f"去重后子句总数: {total_segments_2} ")
    print(f"去重后非参数化子句数: {total_segments_2 - segments_with_at_2}")
    print(f"去重后缓存占比: {ratio_2:.2f}%")
    print("-----------------------")


    return ratio


if __name__ == "__main__":
    # 指定您的文件名
    file_name = os.path.join(os.path.dirname(__file__), "tts_corpus88.txt")
    try:
        # 以只读和UTF-8编码模式打开文件
        with open(file_name, 'r', encoding='utf-8') as f:
            # 调用函数并获取结果
            percentage = calculate_at_symbol_segment_ratio(f)

            # 打印格式化的结果
            # print(f"缓存占比2: {percentage:.2f}%")

    except FileNotFoundError:
        print(f"错误: 文件 '{file_name}' 未找到。")
    except Exception as e:
        print(f"处理文件时发生错误: {e}")



    # import hashlib
    # # 假设一个原始字符串
    # original_string = "hello world"
    # # 1. 将字符串编码为字节 (UTF-8是标准)
    # encoded_string = original_string.encode('utf-8')
    # # 2. 使用 sha256 算法进行哈希
    # hasher = hashlib.sha256(encoded_string)
    # # 3. 获取十六进制表示的哈希结果
    # hex_hash = hasher.hexdigest()
    # print(f"原始字符串: '{original_string}'")
    # print(f"SHA-256 哈希值: {hex_hash}")
    # print(f"哈希值长度: {len(hex_hash)}")