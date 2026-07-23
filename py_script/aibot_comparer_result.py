import base64, csv, hashlib, hvac, io, json, os, oss2, pandas as pd, platform, pymysql, pyotp, pyperclip, random, re, \
    redis, requests, subprocess, sys, tempfile, time
import threading
import uuid
from datetime import datetime, timedelta

# from Tools.scripts.generate_opcode_h import header
from openpyxl import load_workbook
# from gremlin_python.driver import client
# from services.deepseek_service import deepseek_service
from concurrent.futures import ThreadPoolExecutor, as_completed

config_badourobot = {
    'host': 'cjjcommon.db.ali-bj-sit01.shuheo.net',
    'user': 'shuhe_testin_dept',
    'password': 'sit_user_d1146cc_73dfbc',
    'port': 3306,
    'database': 'badourobot'
}
config_knowledge = {
    'host': 'cjjperftest.db.ali-bj-sit01.shuheo.net',
    'user': 'sit_mayongzhi',
    'password': 'sit_user_6643db8_923c83',
    'port': 3306,
    'database': 'knowledge'
}
config_customersystem = {
    'host': 'cjjcrm.db.ali-bj-sit01.shuheo.net',
    'user': 'customersystem',
    'password': 'AeCiek5A',
    'port': 3306,
    'database': 'customersystem'
}


def sql_executor(config, sql):
    """
    连接到MySQL数据库并执行SQL语句
    :param config: 数据库链接信息
    :param sql: 要执行的SQL语句
    :return: SELECT语句执行成功时返回True及查询结果，INSERT语句执行成功时返回True及插入的数据ID，其他语句执行成功时返回True及空字符串；所有类型语句执行失败时返回False及错误信息
    :example: result = mysql_executor(sql)
              print(result[0])
              print(result[1])
    """
    try:
        # 创建连接
        config['charset'] = 'utf8mb4'
        config['cursorclass'] = pymysql.cursors.DictCursor
        connection = pymysql.connect(**config)
        # 创建游标
        cursor = connection.cursor()
        # 执行SQL语句
        cursor.execute(sql)
        # 判断SQL语句类型
        if sql.strip().upper().startswith('SELECT'):
            result = cursor.fetchall()
            connection.commit()
            # 返回True及查询结果
            results = True, result
        elif sql.strip().upper().startswith('INSERT'):
            row_id = cursor.lastrowid
            connection.commit()
            # 返回True及插入的数据id（若数据表有自增主键则返回自增主键值，否则返回0）
            results = True, row_id
        else:
            connection.commit()
            # 返回True及空字符串
            results = True, ''
    except Exception as e:
        results = False, str(e)
        # 返回False及错误信息
    finally:
        try:
            # 关闭游标
            cursor.close()
        except:
            pass
        try:
            # 关闭数据库连接
            connection.close()
        except:
            pass
    # 返回结果
    return results


# 启动结果检查函数
def check_results():
    while True:
        time.sleep(20)  # 每隔10秒检查一次
        # 查询待更新执行结果的记录
        sql = f"""
            select id, str1 as konwledge_id, str2 as question_desc, str3 as question_type, str4 as uid, str5 as session_id
            from auto_test_data
            where str3 in ('标准问3', '相似问3', '衍生问3','未知问', '安全测试')
            and ext2 in('数禾未命中','No record')
            -- and str4 like 'visitors%' and str5 like 'CS%' 
            -- and (str6 is null or str7 is null)
            -- and ext1 in('八斗命中但不符合预期','八斗未命中')
            order by id desc
            limit 500000;
        """      
        result = sql_executor(config_knowledge, sql)
        if result[0]:
            if len(result[1]) > 0:
                # print(f"循环检查结果:{len(result[1])}")
                k = 0
                count = len(result[1])
                # 使用线程池处理记录
                with ThreadPoolExecutor(max_workers=10) as executor:
                    # 提交所有任务到线程池.
                    futures = [executor.submit(process_result, qu, k) for qu in result[1]]

                    # 等待所有任务完成并获取结果
                    for future in as_completed(futures):
                        try:
                            success, index, uid, session_id, question_type, question_desc, badou_status, shuhe_status = future.result()
                            if success:
                                k += 1
                                print(f"更新执行结果, 总数{count}, 当前:{k}, uid:{uid}, session_id:{session_id}, {question_type}, question_desc:{question_desc}, badou_status:{badou_status}, shuhe_status:{shuhe_status}")
                        except Exception as e:
                            print(f"处理记录时出错: {e}")


# 处理单条记录的函数
def process_result(qu, index):
    """处理单条记录并更新数据库"""
    id = qu.get('id')
    uid = qu.get('uid')
    session_id = qu.get('session_id')
    question_type = qu.get('question_type')
    question_desc = qu.get('question_desc')
    konwledge_id = qu.get('konwledge_id')

    # 获取检查结果
    badou_hit_konwledge_id, shuhe_hit_konwledge_id, badou_status, shuhe_status = get_check_result(uid, session_id, question_desc, konwledge_id)

    # 更新执行结果
    if badou_hit_konwledge_id is None:
        badou_hit_konwledge_id = ''
    if shuhe_hit_konwledge_id is None:
        shuhe_hit_konwledge_id = ''
    sql = f"update auto_test_data set str6='{badou_hit_konwledge_id}', str7='{shuhe_hit_konwledge_id}', ext1='{badou_status}', ext2='{shuhe_status}' where id='{id}';"
    result = sql_executor(config_knowledge, sql)
    if not result[0]:
        raise ValueError(f"更新执行结果失败, {result}: {sql}")
    return True, index, uid, session_id, question_type, question_desc, badou_status, shuhe_status


def get_check_result(uid, session_id, question_desc, expect_hit_konwledge_id):
    # 会话命中知识点验证
    sql = f"""
        SELECT hit_original_id as badou_hit_konwledge_id, hit_final_original_id as shuhe_hit_konwledge_id
        FROM aibotengine.aibot_session_chat WHERE uid='{uid}' and session_id='{session_id}' and content='{question_desc}';
    """
    # print(f"检查sql:{sql}")
    result = sql_executor(config_badourobot, sql)
    if result[0]:
        if len(result[1]) > 0:
            record =result[1][0]
            badou_hit_konwledge_id = record.get('badou_hit_konwledge_id')
            shuhe_hit_konwledge_id = record.get('shuhe_hit_konwledge_id')
    
            # 辅助函数，用于获取单个ID的状态
            def get_status(actual_id, expected_id):
                if actual_id == expected_id:
                    return "命中且符合预期"
                if actual_id == "NOT_FOUND":
                    return "未命中"
                if actual_id == "":
                    return "未命中"                    
                if actual_id is None:
                    return "未命中"
                return "命中但不符合预期"
    
            # 分别获取八斗和模型的状态
            badou_status = get_status(badou_hit_konwledge_id, expect_hit_konwledge_id)
            shuhe_status = get_status(shuhe_hit_konwledge_id, expect_hit_konwledge_id)
    
            return badou_hit_konwledge_id, shuhe_hit_konwledge_id, f"八斗{badou_status}", f"数禾{shuhe_status}"
        else:
            return "", "", "No record", "No record"
    else:
        # print(f"查询会话结果失败, {result}")
        return "", "", "Query failed", "Query failed"




if __name__ == "__main__":
    check_results()






