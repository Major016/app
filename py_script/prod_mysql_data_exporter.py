import csv
import re
import time
import math
import requests
import pandas as pd

# 基础配置
timestamp = time.strftime("%Y%m%d%H%M%S")
BASE_URL = "http://moka.dmz.prod.caijj.net/midwareopr/firekylin/exec-query"
HEADERS = {"X-TOKEN": "464b095c-dd40-400b-899e-7e70bd70604a"}
# INSTANCE_NAME = "prijietongai"
# DATABASE_NAME = "aicc"
INSTANCE_NAME = "dsmetersphere"
DATABASE_NAME = "metersphere"
# INSTANCE_NAME = "dsbase"
# DATABASE_NAME = "schedulerplus"
# INSTANCE_NAME = "dsmetersphere"
# DATABASE_NAME = "htestauto"
EXPORT_FILE_TYPE = "xlsx"  # csv, xlsx, sql
EXPORT_FILE_PATH = f"{timestamp}_{INSTANCE_NAME}_{DATABASE_NAME}.{EXPORT_FILE_TYPE}"
INSERT_TABLE_NAME = "aicc.oc_scene_nodes"  # 当EXPORT_FILE_TYPE="sql"时，此字段有效，用于生成INSERT语句的目标表名
PAGE_SIZE = 1000
# Excel单元格最大字符数限制 (安全起见，设置得小一点)
EXCEL_CELL_CHAR_LIMIT = 32767
COUNT_SQL= """
SELECT
    count(DISTINCT CONCAT(a.app_name,'-',a.version)) AS app_ver
FROM
    metersphere.test_flow_report_artifact a
LEFT JOIN
    metersphere.test_flow_report r ON a.flow_report_id=r.id
LEFT JOIN metersphere.test_flow f
    ON r.flow_id=f.id --
WHERE
    r.status = 1
    AND f.status != 'Suspended'
    AND FROM_UNIXTIME(left(r.send_mail_time,10)) >= '2025-07-01 00:00:00'
    AND FROM_UNIXTIME(left(r.send_mail_time,10)) < '2025-10-01 00:00:00'
"""
QUERY_SQL = """
SELECT
    DISTINCT CONCAT(a.app_name,'-',a.version) AS app_ver
FROM
    metersphere.test_flow_report_artifact a
LEFT JOIN
    metersphere.test_flow_report r ON a.flow_report_id=r.id
LEFT JOIN metersphere.test_flow f
    ON r.flow_id=f.id --
WHERE
    r.status = 1
    AND f.status != 'Suspended'
    AND FROM_UNIXTIME(left(r.send_mail_time,10)) >= '2025-07-01 00:00:00'
    AND FROM_UNIXTIME(left(r.send_mail_time,10)) < '2025-10-01 00:00:00'
limit 1000 offset {offset};
"""

# COUNT_SQL= """
# SELECT
#     count(id)
# from case_info
# where type in(1,2)
#   and status in(1,2)
#   and scope_name like '/R-回归用例/R-%'
#   and id not in(
#     select distinct(d.case_id)
#     from case_set_detail d
#     left join case_set_info s on d.case_set_id=s.id
#     where d.enable=1 and s.status=1)
#            """
# QUERY_SQL = """
# select org, owner, scope_name, id as case_id, name as case_name
# from case_info
# where type in(1,2)
#   and status in(1,2)
#   and scope_name like '/R-回归用例/R-%'
#   and id not in(
#     select distinct(d.case_id)
#     from case_set_detail d
#     left join case_set_info s on d.case_set_id=s.id
#     where d.enable=1 and s.status=1)
# order by org, owner, scope_name, case_id, case_name
# limit 1000 offset {offset};
# """
# COUNT_SQL = """
#             select count(distinct (def_speech))
#             from aicc.`oc_scene_nodes`
#             where deleted = 0;
#             """
# QUERY_SQL = """
#             select distinct(def_speech)
#             from aicc.`oc_scene_nodes`
#             where deleted = 0
#             limit 1000 offset {offset};
#             """
# COUNT_SQL = """
#             select count(distinct (broad_text))
#             from aicc.`oc_scene_node_conditions`;
#             """
# QUERY_SQL = """
#             select distinct(broad_text)
#             from aicc.`oc_scene_node_conditions`
#             limit 1000 offset {offset};
#             """


def clean_illegal_chars(text):
    """
    使用正则表达式移除字符串中不符合XML规范的非法字符。
    """
    if not isinstance(text, str):
        return text
    # 正则表达式，匹配所有不在合法范围内的字符
    # \x09: tab, \x0a: LF, \x0d: CR
    # \u0020-\uD7FF, \uE000-\uFFFD, \U00010000-\U0010FFFF
    illegal_char_re = re.compile(r'[^\x09\x0a\x0d\u0020-\ud7ff\ue000-\ufffd\U00010000-\U0010ffff]')
    return illegal_char_re.sub('', text)

def make_post_request(sql_statement):
    """
    封装POST请求，用于查询数据
    """
    body = {
        "instanceName": INSTANCE_NAME,
        "schemaName": DATABASE_NAME,
        "queryStatement": sql_statement
    }
    try:
        response = requests.post(BASE_URL, headers=HEADERS, json=body, timeout=60)  # 建议增加超时时间
        response.raise_for_status()
        return response.json()
    except requests.exceptions.RequestException as e:
        print(f"请求失败: {e}")
        return None


def get_all_records(count_sql, query_sql_template):
    """
    根据总数和查询模板，分页获取所有记录
    """
    count_response = make_post_request(count_sql)
    if not count_response or count_response.get("queryStatus") != "SUCCESS" or not count_response.get("result"):
        print("获取记录总数失败或返回结果为空")
        return None

    row_count = next(iter(count_response["result"][0].values()))
    print(f"总记录数：{row_count}")
    if row_count == 0:
        print("记录数为0，无需查询。")
        return []

    query_pages = math.ceil(int(row_count) / PAGE_SIZE)
    all_records = []

    for i in range(query_pages):
        offset = i * PAGE_SIZE
        query_sql = query_sql_template.format(offset=offset)
        print(f"正在查询第 {i + 1}/{query_pages} 页...")
        query_response = make_post_request(query_sql)
        if query_response and query_response.get("queryStatus") == "SUCCESS":
            all_records.extend(query_response["result"])
        else:
            print(f"分页查询第 {i + 1} 页失败")
            # 可选择在这里返回或继续尝试下一页
            return None
    return all_records

def main():
    """
    主函数
    """
    print("#################### 开始查询数据库数据 ####################")
    param_list = get_all_records(COUNT_SQL, QUERY_SQL)
    if param_list is None:
        print("获取数据失败，程序终止。")
        return

    if not param_list:
        print("未查询到任何数据记录。")
        return

    print(f"成功获取 {len(param_list)} 条数据记录")

    # ===== 新增：确定最终的列顺序 =====
    # 1. 以第一行数据的键作为基准顺序 (这最能反映SELECT语句的顺序)
    ordered_columns = list(param_list[0].keys())

    # 2. 遍历数据，发现所有额外的列，以应对字段不一致的情况
    all_keys = set(ordered_columns)
    for row in param_list[1:]:
        all_keys.update(row.keys())

    extra_columns = all_keys - set(ordered_columns)

    # 3. 将额外列排序后追加到末尾，形成最终的、完整的列顺序
    final_columns = ordered_columns + sorted(list(extra_columns))
    # print(f"导出的字段顺序为: {final_columns}")

    # 4. 开始导出文件
    print(f"正在导出数据到 {EXPORT_FILE_TYPE} 文件...")
    EXPORT_FILE_TYPE_lower = EXPORT_FILE_TYPE.lower()
    if EXPORT_FILE_TYPE_lower == "csv":
        # 文件名中增加时间戳
        try:
            with open(EXPORT_FILE_PATH, 'w', newline='', encoding='utf-8-sig') as f:
                # 使用 final_columns 作为表头和顺序
                writer = csv.DictWriter(f, fieldnames=final_columns)
                writer.writeheader()
                writer.writerows(param_list)
            print(f"数据已成功写入到文件: {EXPORT_FILE_PATH}")
        except Exception as e:
            print(f"写入CSV文件时发生错误: {e}")

    elif EXPORT_FILE_TYPE_lower == "xlsx":
        # try:
        print("正在清洗数据中的非法字符并截断超长数据...")
        for row in param_list:
            for key, value in row.items():
                # 1. 清洗非法字符 (这是新增的关键步骤)
                cleaned_value = clean_illegal_chars(value)
                # 2. 截断超长字符串
                if isinstance(cleaned_value, str) and len(cleaned_value) > EXCEL_CELL_CHAR_LIMIT:
                    row[key] = cleaned_value[:EXCEL_CELL_CHAR_LIMIT]
                    print(f"警告：记录中的字段 '{key}' 内容过长，已被截断。")
                else:
                    row[key] = cleaned_value

        df = pd.DataFrame(param_list)
        # 强制DataFrame按照 final_columns 的顺序排列列
        df = df[final_columns]
        df.to_excel(EXPORT_FILE_PATH, index=False, engine='openpyxl')
        print(f"数据已成功写入到文件: {EXPORT_FILE_PATH}")
        # except Exception as e:
        #     print(f"写入Excel文件时发生错误: {e}")

    elif EXPORT_FILE_TYPE_lower == "sql":
        try:
            # 1. 对 final_columns 进行局部清洗，生成用于 SQL 的干净列名，如将 'po.id' 转换为 'id'
            cleaned_columns_for_sql = [col.split('.')[-1] for col in final_columns]
            # 2. 使用清洗后的列名来构建 INSERT 语句的列部分
            column_str = ", ".join([f"`{col}`" for col in cleaned_columns_for_sql])
            sql_lines = [f"INSERT INTO {INSERT_TABLE_NAME} ({column_str}) VALUES"]

            value_rows = []
            for record in param_list:
                values = []
                # 严格按照 final_columns 的顺序获取值
                for col in final_columns:
                    # 使用 .get(col) 来安全地获取值，如果某个记录缺少某个“额外”列，则返回None
                    val = record.get(col)
                    if val is None:
                        values.append("NULL")
                    elif isinstance(val, (int, float)):
                        values.append(str(val))
                    else:
                        escaped_val = str(val).replace("'", "''")
                        values.append(f"'{escaped_val}'")
                value_rows.append(f"({', '.join(values)})")

            sql_lines.append(",\n".join(value_rows) + ";")

            with open(EXPORT_FILE_PATH, 'w', encoding='utf-8') as f:
                f.write("\n".join(sql_lines))

            print(f"数据已成功写入到文件: {EXPORT_FILE_PATH}")
        except Exception as e:
            print(f"生成SQL文件时发生错误: {e}")

    else:
        print(f"不支持的导出类型: {EXPORT_FILE_TYPE}")


if __name__ == "__main__":
    main()