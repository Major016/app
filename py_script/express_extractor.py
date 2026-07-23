import json


def extract_template_codes_from_file(file_path):
    """
    按行读取文件，解析每行的JSON字符串，并提取templateCode参数值。

    Args:
        file_path (str): 输入文件的路径。

    Returns:
        list: 包含从文件中每一行提取的templateCode字符串的列表。
              如果一行中存在多个templateCode，它们将被顿号分割。
    """
    all_template_codes = []
    with open(file_path, 'r', encoding='utf-8') as f:
        for line in f:
            line = line.strip()
            if not line:
                continue

            try:
                data = json.loads(line)
                line_codes = []

                # 直接检查顶层字典中是否存在 "templateCode"
                if 'templateCode' in data:
                    line_codes.append(data['templateCode'])

                # 检查是否存在 "filterExprList"，如果存在则遍历其中的每个表达式
                if 'filterExprList' in data and isinstance(data['filterExprList'], list):
                    for item in data['filterExprList']:
                        if 'templateCode' in item:
                            line_codes.append(item['templateCode'])

                if line_codes:
                    all_template_codes.append('、'.join(line_codes))

            except json.JSONDecodeError:
                print(f"警告：跳过无法解析为JSON的行: {line}")

    return all_template_codes


# --- 使用示例 ---

# # 1. 首先，我们创建一个包含示例内容的文件。
# file_content = """
# {"expCode":"a1","templateCode":"fl_in","dataType":"STRING","placeholderMap":{"var":"crt2_p_essentialinformation.accountType","arr_lit":["R3"]}}
# {"expCode":"a1","templateCode":"fl_in","dataType":"STRING","placeholderMap":{"var":"crt2_p_essentialinformation.accountType","arr_lit":["D1","R1","R2","R4","C1"]}}
# {"logicExpr": "a1_or_b1", "filterExprList": [{"expCode":"a1","templateCode":"fl_null","dataType":"STRING","placeholderMap":{"var":"crt2_p_lastmonthly.lastRepaymentDate"}}, {"expCode": "b1", "templateCode": "dt_datediff_le_day", "dataType": "Date", "placeholderMap": {"var1": "crt2_p_identification.reportCreateTime", "var2": "crt2_p_lastmonthly.lastRepaymentDate", "lit": "31"}}]}
# {"logicExpr": "a1_and_b1", "filterExprList": [{"expCode":"a1","templateCode":"fl_not_null","dataType":"STRING","placeholderMap":{"var":"crt2_p_lastmonthly.lastRepaymentDate"}}, {"expCode": "b1", "templateCode": "dt_datediff_gt_day", "dataType": "Date", "placeholderMap": {"var1": "crt2_p_identification.reportCreateTime", "var2": "crt2_p_lastmonthly.lastRepaymentDate", "lit": "31"}}]}
# {"expCode":"a1","templateCode":"cal_avg","dataType":"FLOAT","placeholderMap":{"var":"crt2_p_thelatestperformance.latestRepaymentAmount"}}
# """
#
# file_path = 'data.txt'
# with open(file_path, 'w', encoding='utf-8') as f:
#     f.write(file_content.strip())
# 2. 调用函数并处理文件

file_path = 'express_content.txt'
extracted_codes = extract_template_codes_from_file(file_path)

# 3. 按行输出结果
for codes in extracted_codes:
    print(codes)