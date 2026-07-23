import requests
import re
import time
import pandas as pd
from datetime import datetime

# 1. 输入参数定义
event_ids_str = """
E20250903000033527
E20250829000033422
E20250828000033349
E20250828000033342
E20250828000033341
E20250828000033338
E20250828000033337
E20250826000033237
E20250826000033206
E20250825000033166
E20250825000033160
E20250822000033132
E20250822000033119
E20250822000033114
E20250822000033112
E20250821000032926
E20250821000032887
E20250820000032776
E20250820000032774
E20250820000032769
E20250820000032768
E20250819000032731
E20250819000032710
E20250819000032705
E20250818000032635
E20250818000032634
E20250818000032633
E20250815000032562
E20250814000032544
E20250813000032528
E20250813000032517
E20250808000032472
E20250806000032414
E20250806000032393
E20250805000032277
E20250805000032276
E20250805000032274
E20250804000032269
E20250804000032258
E20250804000032257
E20250801000032204
E20250730000032077
E20250730000031993
E20250729000031898
E20250729000031897
E20250729000031884
E20250728000031787
E20250728000031786
E20250728000031773
E20250728000031743
E20250728000031742
E20250728000031740
E20250728000031733
E20250727000031704
E20250727000031701
E20250724000031640
E20250724000031639
E20250724000031625
E20250723000031586
E20250722000031552
E20250722000031551
E20250722000031546
E20250721000031535
E20250721000031528
E20250721000031527
E20250718000031516
E20250717000031514
E2_20250717000031512
E20250717000031511
E20250715000031433
E20250715000031420
E20250714000031385
E20250714000031373
E20250714000031360
E20250714000031355
E20250713000031310
E20250710000031219
E20250709000031158
E20250709000031157
E20250708000031067
E20250708000031043
E20250707000030977
E20250707000030976
E20250707000030960
E20250707000030959
E20250707000030958
E20250707000030956
E20250707000030955
E20250704000030947
E20250703000030922
E20250703000030918
E20250703000030909
E20250703000030908
E20250703000030905
E20250702000030864
E20250701000030812
E20250701000030799
E20250701000030798
"""

# 清理并分割 eventId 字符串为列表
event_ids = [eid.strip() for eid in event_ids_str.strip().split('\n')]

timestamp = time.strftime("%Y%m%d%H%M%S")
# HTTP 请求的 URL 模板和请求头
BASE_URL = "http://moka.dmz.prod.caijj.net/smartevent/event/order/detail/{eventId}"
HEADERS = {"X-TOKEN": "277ae403-bf86-4e34-8443-f4893e582909"}
# 定义输出文件名
EXPORT_FILE = f"prod_event_data_{timestamp}.csv"
# 目标活动名称
TARGET_ACTIVITIES = [
    "运维处理",
    "测试认定缺陷",
    "研发认定缺陷",
    "产品认定缺陷"
]


def parse_user_name(html_string):
    """从包含HTML的UserName字段中提取中文姓名"""
    if not isinstance(html_string, str):
        return ""
    match = re.search(r'>([^<]+)</span>', html_string)
    if match:
        return match.group(1).strip()
    return html_string


def get_activity_data(records, activity_name):
    """从bpmRecords中倒序查找最后一个匹配的活动记录，并返回所需数据。"""
    sorted_records = sorted(records, key=lambda x: x.get('No', 0), reverse=True)
    for record in sorted_records:
        if record.get("ActivityName") == activity_name:
            return {
                f"{activity_name}时间": record.get("CreateDate", ""),
                f"{activity_name}部门": record.get("UserPositionName", ""),
                f"{activity_name}小组": record.get("UserDepartmentName", ""),
                f"{activity_name}人员": parse_user_name(record.get("UserName", "")),
            }
    return {
        f"{activity_name}时间": "",
        f"{activity_name}部门": "",
        f"{activity_name}小组": "",
        f"{activity_name}人员": "",
    }


# 用于存储所有事件处理结果的列表
all_events_data = []

print(f"开始处理 {len(event_ids)} 个事件...")

for eid in event_ids:
    print(f"正在请求 eventId: {eid}...")
    try:
        url = BASE_URL.format(eventId=eid)
        response = requests.get(url, headers=HEADERS, timeout=10)
        response.raise_for_status()
        json_data = response.json()
        if json_data.get("status") == 0 and "data" in json_data:
            data = json_data["data"]
            event_info = {
                "事件编号": data.get("eventId", eid),
                "事件名称": data.get("eventTitle", ""),
                "产品目录": data.get("eventCatalogName", "")
            }
            bpm_records = data.get("bpmRecords", [])
            for activity in TARGET_ACTIVITIES:
                activity_data = get_activity_data(bpm_records, activity)
                event_info.update(activity_data)
            all_events_data.append(event_info)
            print(f"处理成功: {eid}")
        else:
            print(f"处理失败 (API返回错误): {eid} - {json_data.get('msg', '未知错误')}")
    except requests.exceptions.RequestException as e:
        print(f"请求异常: {eid} - {e}")
    except Exception as e:
        print(f"解析或处理数据时发生未知错误: {eid} - {e}")

if all_events_data:
    df = pd.DataFrame(all_events_data)


    # --- 新增时效计算逻辑 ---

    # 定义一个辅助函数用于计算两个日期列之间的天数差
    def calculate_duration_days(df, start_col, end_col):
        # 将字符串列转换为日期时间格式，无法转换的变为空值(NaT)
        start_ts = pd.to_datetime(df[start_col], errors='coerce')
        end_ts = pd.to_datetime(df[end_col], errors='coerce')

        # 计算时间差 (Timedelta)，如果任一时间为空，结果也为空(NaT)
        duration = end_ts - start_ts

        # 将时间差转换为天数（浮点数），空值(NaT)会变成NaN
        # 1天 = 24 * 3600 秒
        duration_days = duration.dt.total_seconds() / (24 * 3600)

        # 将NaN值（即无法计算的时效）填充为0，然后四舍五入到2位小数
        return duration_days.fillna(0).round(2)


    print("\n正在计算认定时效...")

    # 计算各项认定时效
    df['测试认定缺陷时效'] = calculate_duration_days(df, '运维处理时间', '测试认定缺陷时间')
    df['研发认定缺陷时效'] = calculate_duration_days(df, '测试认定缺陷时间', '研发认定缺陷时间')
    df['产品认定缺陷时效'] = calculate_duration_days(df, '研发认定缺陷时间', '产品认定缺陷时间')

    # 计算总时效
    df['认定缺陷总时效'] = (df['测试认定缺陷时效'] + df['研发认定缺陷时效'] + df['产品认定缺陷时效']).round(2)

    # 定义最终表格的列顺序（使用您提供的最新版本）
    columns_order = [
        "事件编号", "事件名称", "产品目录",
        "运维处理时间", "运维处理部门", "运维处理小组", "运维处理人员",
        "测试认定缺陷时间", "测试认定缺陷部门", "测试认定缺陷小组", "测试认定缺陷人员", "测试认定缺陷时效",
        "研发认定缺陷时间", "研发认定缺陷部门", "研发认定缺陷小组", "研发认定缺陷人员", "研发认定缺陷时效",
        "产品认定缺陷时间", "产品认定缺陷部门", "产品认定缺陷小组", "产品认定缺陷人员", "产品认定缺陷时效",
        "认定缺陷总时效",
    ]

    for col in columns_order:
        if col not in df.columns:
            df[col] = ""

    df = df[columns_order]

    try:
        df.to_csv(EXPORT_FILE, index=False, encoding='utf-8-sig')
        print(f"\n--- 处理完成 ---")
        print(f"结果已成功保存到文件: {EXPORT_FILE}")
    except Exception as e:
        print(f"\n保存文件时出错: {e}")
else:
    print("\n没有成功处理任何事件。")







# import requests
# import re
# import pandas as pd
#
# # 1. 输入参数定义
# event_ids_str = """
# E20250903000033527
# E20250829000033422
# E20250828000033349
# E20250828000033342
# E20250828000033341
# E20250828000033338
# E20250828000033337
# E20250826000033237
# E20250826000033206
# E20250825000033166
# E20250825000033160
# E20250822000033132
# E20250822000033119
# E20250822000033114
# E20250822000033112
# E20250821000032926
# E20250821000032887
# E20250820000032776
# E20250820000032774
# E20250820000032769
# E20250820000032768
# E20250819000032731
# E20250819000032710
# E20250819000032705
# E20250818000032635
# E20250818000032634
# E20250818000032633
# E20250815000032562
# E20250814000032544
# E20250813000032528
# E20250813000032517
# E20250808000032472
# E20250806000032414
# E20250806000032393
# E20250805000032277
# E20250805000032276
# E20250805000032274
# E20250804000032269
# E20250804000032258
# E20250804000032257
# E20250801000032204
# E20250730000032077
# E20250730000031993
# E20250729000031898
# E20250729000031897
# E20250729000031884
# E20250728000031787
# E20250728000031786
# E20250728000031773
# E20250728000031743
# E20250728000031742
# E20250728000031740
# E20250728000031733
# E20250727000031704
# E20250727000031701
# E20250724000031640
# E20250724000031639
# E20250724000031625
# E20250723000031586
# E20250722000031552
# E20250722000031551
# E20250722000031546
# E20250721000031535
# E20250721000031528
# E20250721000031527
# E20250718000031516
# E20250717000031514
# E20250717000031512
# E20250717000031511
# E20250715000031433
# E20250715000031420
# E20250714000031385
# E20250714000031373
# E20250714000031360
# E20250714000031355
# E20250713000031310
# E20250710000031219
# E20250709000031158
# E20250709000031157
# E20250708000031067
# E20250708000031043
# E20250707000030977
# E20250707000030976
# E20250707000030960
# E20250707000030959
# E20250707000030958
# E20250707000030956
# E20250707000030955
# E20250704000030947
# E20250703000030922
# E20250703000030918
# E20250703000030909
# E20250703000030908
# E20250703000030905
# E20250702000030864
# E20250701000030812
# E20250701000030799
# E20250701000030798
# """
#
# # 清理并分割 eventId 字符串为列表
# event_ids = [eid.strip() for eid in event_ids_str.strip().split('\n')]
#
# # HTTP 请求的 URL 模板和请求头
# BASE_URL = "http://moka.dmz.prod.caijj.net/smartevent/event/order/detail/{eventId}"
# HEADERS = {
#     "X-TOKEN": "d4492810-f12a-4dfd-8e34-ac9fd9945c54"
# }
# # 定义输出文件名
# EXPORT_FILE = "event_details_output.csv"
#
# # 目标活动名称
# TARGET_ACTIVITIES = [
#     "运维处理",
#     "测试认定缺陷",
#     "研发认定缺陷",
#     "产品认定缺陷"
# ]
#
#
# def parse_user_name(html_string):
#     """从包含HTML的UserName字段中提取中文姓名"""
#     if not isinstance(html_string, str):
#         return ""
#     # 使用正则表达式匹配 > 和 < 之间的文本
#     match = re.search(r'>([^<]+)</span>', html_string)
#     if match:
#         return match.group(1).strip()
#     return html_string  # 如果匹配失败，返回原始字符串
#
#
# def get_activity_data(records, activity_name):
#     """
#     从bpmRecords中倒序查找最后一个匹配的活动记录，并返回所需数据。
#     """
#     # 按No字段倒序排列记录
#     sorted_records = sorted(records, key=lambda x: x.get('No', 0), reverse=True)
#
#     for record in sorted_records:
#         if record.get("ActivityName") == activity_name:
#             return {
#                 f"{activity_name}时间": record.get("CreateDate", ""),
#                 f"{activity_name}部门": record.get("UserPositionName", ""),
#                 f"{activity_name}小组": record.get("UserDepartmentName", ""),
#                 f"{activity_name}人员": parse_user_name(record.get("UserName", "")),
#             }
#     # 如果没有找到匹配的记录，返回空数据
#     return {
#         f"{activity_name}时间": "",
#         f"{activity_name}部门": "",
#         f"{activity_name}小组": "",
#         f"{activity_name}人员": "",
#     }
#
#
# # 用于存储所有事件处理结果的列表
# all_events_data = []
#
# # 2. 遍历所有 eventId 并处理
# print(f"开始处理 {len(event_ids)} 个事件...")
#
# for eid in event_ids:
#     print(f"正在请求 eventId: {eid}...")
#
#     try:
#         # 构造完整的请求URL
#         url = BASE_URL.format(eventId=eid)
#         response = requests.get(url, headers=HEADERS, timeout=10)  # 设置10秒超时
#         response.raise_for_status()  # 如果请求失败 (状态码不是2xx), 抛出异常
#
#         # 解析JSON响应
#         json_data = response.json()
#
#         if json_data.get("status") == 0 and "data" in json_data:
#             data = json_data["data"]
#
#             # 提取基础信息
#             event_info = {
#                 "事件编号": data.get("eventId", eid),
#                 "事件名称": data.get("eventTitle", ""),
#                 "产品目录": data.get("eventCatalogName", "")
#             }
#
#             bpm_records = data.get("bpmRecords", [])
#
#             # 提取四类活动的数据
#             for activity in TARGET_ACTIVITIES:
#                 activity_data = get_activity_data(bpm_records, activity)
#                 event_info.update(activity_data)
#
#             all_events_data.append(event_info)
#             print(f"处理成功: {eid}")
#         else:
#             print(f"处理失败 (API返回错误): {eid} - {json_data.get('msg', '未知错误')}")
#
#     except requests.exceptions.RequestException as e:
#         print(f"请求异常: {eid} - {e}")
#     except Exception as e:
#         print(f"解析或处理数据时发生未知错误: {eid} - {e}")
#
# # 3. 最终输出为CSV文件
# if all_events_data:
#     # 定义最终表格的列顺序
#     columns_order = [
#         "事件编号", "事件名称", "产品目录",
#         "运维处理时间", "运维处理部门", "运维处理小组", "运维处理人员",
#         "测试认定缺陷时间", "测试认定缺陷部门", "测试认定缺陷小组", "测试认定缺陷人员",
#         "研发认定缺陷时间", "研发认定缺陷部门", "研发认定缺陷小组", "研发认定缺陷人员",
#         "产品认定缺陷时间", "产品认定缺陷部门", "产品认定缺陷小组", "产品认定缺陷人员",
#     ]
#
#     # 创建DataFrame
#     df = pd.DataFrame(all_events_data)
#
#     # 确保所有需要的列都存在，如果不存在则用空字符串填充
#     for col in columns_order:
#         if col not in df.columns:
#             df[col] = ""
#
#     # 调整列顺序
#     df = df[columns_order]
#
#     try:
#         # 使用 to_csv 将DataFrame保存到文件
#         # index=False 表示不保存DataFrame的索引列
#         # encoding='utf-8-sig' 确保中文在Excel中正常显示
#         df.to_csv(EXPORT_FILE, index=False, encoding='utf-8-sig')
#         print(f"\n--- 处理完成 ---")
#         print(f"结果已成功保存到文件: {EXPORT_FILE}")
#     except Exception as e:
#         print(f"\n保存文件时出错: {e}")
# else:
#     print("\n没有成功处理任何事件。")
#
#
# 请按照如下需求，修改以上代码：
# 新增认定时效，分别为”测试认定时效、研发认定时效、产品认定时效、缺陷认定总时效”，认定时效的计算公式为：
# 测试认定缺陷时效=测试认定缺陷时间-运维处理时间
# 研发认定缺陷时效=研发认定缺陷时间-测试认定缺陷时间
# 产品认定缺陷时效=产品认定缺陷时间-研发认定缺陷时间
# 若其中一个为空，则该列值为0，否则为两个时间之差，单位为天，保留2位小数
# 认定缺陷总时效 = 测试认定缺陷时效 + 研发认定缺陷时效 + 产品认定缺陷时效
#
# #最终表格的列顺序
# columns_order = [
#     "事件编号", "事件名称", "产品目录",
#     "运维处理时间", "运维处理部门", "运维处理小组", "运维处理人员",
#     "测试认定缺陷时间", "测试认定缺陷部门", "测试认定缺陷小组", "测试认定缺陷人员", "测试认定缺陷时效",
#     "研发认定缺陷时间", "研发认定缺陷部门", "研发认定缺陷小组", "研发认定缺陷人员", "研发认定缺陷时效",
#     "产品认定缺陷时间", "产品认定缺陷部门", "产品认定缺陷小组", "产品认定缺陷人员", "产品认定缺陷时效",
#     "认定缺陷总时效",
# ]
#
