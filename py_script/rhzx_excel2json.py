import pandas as pd
from openpyxl import load_workbook
import json
import re
from collections import defaultdict


def generate_json_from_mappings(text_content: str) -> str:
    """
    解析 addToMap 格式的文本内容，并生成指定格式的 JSON 字符串。

    Args:
        text_content: 包含多行 addToMap(...) 调用的字符串。

    Returns:
        一个格式化的 JSON 字符串。
    """
    # 使用 defaultdict 可以让代码更简洁，当访问一个不存在的 key 时，会自动创建一个默认值（这里是 dict）
    # 例如：当第一次遇到 "crt2_p_latest60monthrepaymentstate" 时，会自动创建 result_data["crt2_p_latest60monthrepaymentstate"] = {}
    result_data = defaultdict(dict)

    # 定义正则表达式来捕获两个引号内的内容
    # addToMap\("([^"]+)", "([^"]+)"\);
    # - "([^"]+)" : 这是一个捕获组，匹配双引号内的一个或多个非双引号字符
    # pattern = re.compile(r'addToMap\("([^"]+)", "([^"]+)"\);')
    pattern = re.compile(r'addToMap\("([^"]+)",\s*"([^"]+)"\);')

    # 遍历文本的每一行
    for line in text_content.strip().split('\n'):
        # 尝试在当前行中查找匹配项
        match = pattern.search(line)
        if match:
            # group(1) 是第一个捕获组的内容 (字段名)
            # group(2) 是第二个捕获组的内容 (组名)
            field_name = match.group(1)
            group_name = match.group(2)

            # 将字段名作为 key，一个空字典作为 value，添加到对应的组名下
            result_data[group_name][field_name] = {}

    # 将构建好的 Python 字典转换为 JSON 字符串
    # - indent='\t' : 使用制表符进行缩进，以匹配您期望的输出格式
    # - sort_keys=True : 对字典的 key 进行排序，以保证输出的顺序一致性，这是一个好习惯
    return json.dumps(result_data, indent='\t', sort_keys=True)


def generate_db_json(file_path):
    """
    读取指定Excel文件，根据“索引”表单的内容，自动遍历其他表单，
    并构造符合指定JSON格式的数据库字段字典。

    Args:
        file_path (str): Excel文件的路径。

    Returns:
        dict: 构造完成的JSON数据字典。
    """
    try:
        # 使用openpyxl读取包含超链接的'索引'表单
        workbook = load_workbook(filename=file_path)
        index_sheet = workbook['索引']

        # 使用pandas读取所有表单数据，以便后续处理
        xls = pd.ExcelFile(file_path)

        db_json = {}

        # 遍历'索引'表单，从第2行开始（索引为1）
        for row_index in range(2, index_sheet.max_row + 1):
            cell_c = index_sheet.cell(row=row_index, column=3)
            # table_name_cn = cell_c.value
            table_name_en = index_sheet.cell(row=row_index, column=4).value

            # 获取超链接对应的表单名称
            if cell_c.hyperlink:
                sheet_name_from_link = cell_c.hyperlink.location.split("!")[0]
                sheet_name_from_link = sheet_name_from_link.replace("'", "")
                # print(sheet_name_from_link)
            else:
                # 如果没有超链接，跳过此行
                continue

            # ... (rest of the code is the same)
            # 检查表单是否存在
            if sheet_name_from_link not in xls.sheet_names:
                print(f"警告：超链接 '{sheet_name_from_link}' 对应的表单不存在，跳过。")
                continue

            # 重要更新：指定 header=1 来读取第2行作为标题
            df = pd.read_excel(xls, sheet_name=sheet_name_from_link, header=1)

            # 过滤掉表头和空行，确保只处理字段信息
            if 'XML标签' not in df.columns:
                print(f"警告：表单 '{sheet_name_from_link}' 缺少'XML标签'列，跳过。")
                # continue

            # 过滤空行
            df = df.dropna(subset=['标识符'], how='all')

            # 构造子JSON数据
            fields_json = {}
            for _, row in df.iterrows():
                # 检查标识符是否为空
                identifier = row.get('标识符')
                if pd.isna(identifier) or identifier is None:
                    continue
                #
                # fields_json[str(identifier)] = {
                #     "xmlTag": row.get('XML标签', ''),
                #     "name": row.get('数据项名称', ''),
                #     "type": row.get('类型', ''),
                #     "desc": row.get('数据项描述', ''),
                #     "length": row.get('长度', ''),
                #     "constraint": row.get('约束', '')
                # }

                # 创建一个辅助函数来安全地获取值并处理 NaN
                def get_safe_value(row, col):
                    value = row.get(col, '')
                    return '' if pd.isna(value) else str(value)
                # 将identifier转化为驼峰模式
                def to_lower_camel_case(identifier: str) -> str:
                    """
                    将字符串从大驼峰 (PascalCase) 转换为小驼峰 (lowerCamelCase)。
                    例如: 'AccountNumber' -> 'accountNumber'
                    """
                    # 检查字符串是否为空，以避免索引错误
                    if not identifier:
                        return ""
                    # 将第一个字符转换为小写，然后拼接上字符串的其余部分
                    return identifier[0].lower() + identifier[1:]

                identifier = to_lower_camel_case(identifier)
                fields_json[str(identifier)] = {
                    "xmlTag": get_safe_value(row, 'XML标签'),
                    "name": get_safe_value(row, '数据项名称'),
                    "type": get_safe_value(row, '类型'),
                    "desc": get_safe_value(row, '数据项描述'),
                    "length": get_safe_value(row, '长度'),
                    "constraint": get_safe_value(row, '约束')
                }

            # 将表单的字段JSON添加到总JSON中，表名转换为小写
            if table_name_en:
                db_json[table_name_en.lower()] = fields_json

        return db_json

    except FileNotFoundError:
        print(f"错误：文件 '{file_path}' 未找到。请检查文件路径是否正确。")
        return None
    except Exception as e:
        print(f"发生了一个错误：{e}")
        return None


# 使用示例
if __name__ == "__main__":
    # # 将excel人行征信信息转化为json
    # file_path = "二代征信查询系统（个人）数据库设计1.05--拍平后的db(1).xlsx"
    # db_schema = generate_db_json(file_path)
    # if db_schema:
    #     # 将结果以JSON格式打印出来，方便查看
    #     print(json.dumps(db_schema, indent=4, ensure_ascii=False))

    # 将addToMap(...)格式的字符串转化为json
    file_path = "rhzx_addToMap格式的字符串.txt"
    with open(file_path, 'r', encoding='utf-8') as f:
        input_text = f.read()
        # 调用函数并打印结果
        json_output = generate_json_from_mappings(input_text)
        print(json_output)