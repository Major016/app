import ast, base64, csv, email, hashlib, hvac, io, json, math, os, oss2, pandas as pd, platform, pymysql, pyotp, \
    pyperclip, random, re, redis, requests, secrets, string, subprocess, sys, tempfile, time
from datetime import datetime, timedelta
from openpyxl import load_workbook
from gremlin_python.driver import client
from imapclient import IMAPClient
from email.utils import parsedate_to_datetime
from email.header import decode_header
from playwright.sync_api import sync_playwright
from faker import Faker

fake = Faker('zh_CN')

base_url = 'http://openapi.api.huanbeiapi.com'


def run() -> None:
    """执行开始"""
    h_run_id, h_step_id, h_step_name = "${run_id}", None, None
    run_log(h_run_id, "START")

    """用例脚本"""
    try:
        ${case_script}
    except Exception as ee:
        run_log(h_run_id, "FAILED", h_step_id, h_step_name, None, str(ee))
        return

    """执行完成"""
    run_log(h_run_id, "END")


def run_log(run_id, run_result, step_id=None, file_name=None, file_data=None, run_remark=None):
    """调用HTestAuto用例执行日志接口，完成执行日志（含附件）的上传与记录
    :param run_id: 用例执行轮次ID
    :param step_id: 测试模板步骤ID，当为空时后端会判断为当前用例执行完成
    :param run_result: 执行结果（START、SUCCESS、FAILED、END）
    :param file_name: 文件名称
    :param file_data: 文件二进制数据
    :param run_remark: 执行结果描述
    :return: 无
    """
    run_url = f'{base_url}/htestengine/web/run_log?r_c=SHUHE_SIT'
    run_params = {
        'runLogId': run_id,
        'stepId': step_id,
        'runResult': run_result,
        'runRemark': run_remark
    }
    try:
        reponse = requests.post(url=run_url, params=run_params, data=file_data)
        reponse.raise_for_status()
    except Exception as e:
        raise ValueError('Failed to send run log:' + str(e))


def output_to(run_id, step_id, output_type, output_name, output_data):
    """以打印或文件方式进行信息的输出
    :param run_id: 用例执行轮次ID
    :param step_id: 测试模板步骤ID
    :param output_type: 输出方式（枚举值：PRINT, FILE）
    :param output_name: 输出名称（文件名）
    :param output_data: 输出数据
    :return:
    """
    output_type = output_type.upper()
    run_url = f'{base_url}/htestengine/web/output_to?r_c=SHUHE_SIT'
    run_params = {
        'runLogId': run_id,
        'stepId': step_id,
        'outputType': output_type,
        'outputName': output_name
    }
    try:
        if output_type == 'FILE':
            reponse = requests.post(url=run_url, params=run_params, data=output_data)
        else:
            reponse = requests.post(url=run_url, params=run_params, data=str(output_data))
        reponse.raise_for_status()
    except Exception as e:
        raise ValueError('Failed to output to file:' + str(e))


def to_excel(data_records, data_name, data_file=None):
    """
    将给定的数据写入Excel文件中的指定工作表。
    参数:
    data_records: 要写入Excel的记录数据，通常是一个记录列表。
    data_name: 要写入数据的工作表名称。
    data_file: 可选参数，指定Excel文件的路径。如果未提供，则将Excel文件内容作为二进制数据返回。
    返回:
    如果未提供文件路径，返回Excel文件的二进制内容；否则返回文件路径。
    """
    try:
        # 如果未提供文件路径，则创建一个BytesIO对象以保存Excel文件的二进制内容
        if data_file is None:
            from io import BytesIO
            output = BytesIO()
            # 使用pandas的ExcelWriter将数据写入BytesIO对象
            with pd.ExcelWriter(output, engine='openpyxl') as writer:
                df = pd.DataFrame(data_records)
                df.to_excel(writer, sheet_name=data_name, index=False)
            # 返回Excel文件的二进制内容
            return output.getvalue()
        else:
            # 使用pandas的ExcelWriter将数据写入指定的Excel文件
            with pd.ExcelWriter(data_file, engine='openpyxl') as writer:
                df = pd.DataFrame(data_records)
                df.to_excel(writer, sheet_name=data_name, index=False)
            # 返回文件路径
            return data_file
    except Exception as e:
        # 抛出异常
        raise ValueError(f"Failed to Excel: {e}")


def set_transfer(transfer_name, transfer_value):
    """调用HTestAuto设置传值接口，设置传值
    :param transfer_name: 传值名称
    :param transfer_value: 值
    :return: 无
    """
    run_url = f'{base_url}/htestengine/web/set_transfer?r_c=SHUHE_SIT'
    run_params = {
        'caseId': '${case_id}',
        'transferName': transfer_name
    }
    try:
        reponse = requests.post(url=run_url, params=run_params, data=str(transfer_value))
    except Exception as e:
        raise ValueError('Failed to set transfer:' + str(e))


def get_transfer(transfer_name):
    """调用HTestAuto获取传值接口，获取传值
    :param transfer_name: 传值名称
    :return: 值
    """
    run_url = f'{base_url}/htestengine/web/get_transfer?r_c=SHUHE_SIT'
    run_params = {
        'caseId': '${case_id}',
        'transferName': transfer_name
    }
    try:
        reponse = requests.post(url=run_url, params=run_params)
        reponse.raise_for_status()
        return reponse.text
    except Exception as e:
        raise ValueError('Failed to get transfer:' + str(e))


def assert_with_operator(a, b, operator):
    try:
        operator = operator.lower()
        if operator == '=' or operator == '==' or operator == '等于':
            return a == b
        elif operator == '!=' or operator == '<>' or operator == '不等于':
            return a != b
        elif operator == '>' or operator == '大于':
            return a > b
        elif operator == '>=' or operator == '大于等于':
            return a >= b
        elif operator == '<' or operator == '小于':
            return a < b
        elif operator == '<=' or operator == '小于等于':
            return a <= b
        elif operator == 'contains' or operator == '包含':
            return b in a
        elif operator == 'not_contains' or operator == '不包含':
            return b not in a
        elif operator == 'in' or operator == '在…之中':
            return a in [item.strip() for item in b.split(',') if item]
        elif operator == 'not_in' or operator == '不在…之中':
            return a not in [item.strip() for item in b.split(',') if item]
        elif operator == 'starts_with' or operator == '以…开头':
            return a.startswith(b)
        elif operator == 'not_starts_with' or operator == '不以…开头':
            return not a.startswith(b)
        elif operator == 'ends_with' or operator == '以…结尾':
            return a.endswith(b)
        elif operator == 'not_ends_with' or operator == '不以…结尾':
            return not a.endswith(b)
        elif operator == 'matches_regex' or operator == '正则匹配':
            return re.match(b, a)
        elif operator == 'not_matches_regex' or operator == '正则不匹配':
            return not re.match(b, a)
        else:
            raise ValueError(f'No such assert operator: {operator}')
    except Exception as e:
        raise ValueError(f'Failed to assert with operator: {str(e)}')


def start_job(uid, appName, jobName, shardingFlag, shardingTotal, externalData):
    """调用schedulerplus应用JOB启动接口，完成JOB的启动
    :param uid: 用户ID
    :param appName: 应用名
    :param jobName: JOB名
    :param shardingFlag: 是否分片
    :param shardingTotal: 分片数
    :param externalData: 附加参数
    """
    # 初始化参数
    try:
        if type(shardingFlag) != bool:
            shardingFlag = True if shardingFlag.lower() == 'true' else False
        if shardingFlag:
            if type(shardingTotal) != int:
                shardingTotal = int(shardingTotal)
        else:
            shardingTotal = 0
        if externalData.lower() == 'none' or externalData.startswith("${"):
            externalData = ''
    except Exception as e:
        raise ValueError(f'Failed to start job: Illegal parameter values for "shardingFlag" or "shardingTotal"')
    # 启动JOB
    try:
        url = 'http://schedulerplus.apps01.ali-bj-sit03.shuheo.net/schedulerplus/job/flow/addFlow?p_u=' + uid
        data = {
            'jobGroup': appName,
            'jobName': jobName,
            'executeType': 0,
            'shardingFlag': shardingFlag,
            'shardingTotal': shardingTotal,
            'externalData': externalData,
            'remark': '默认（开发、测试环境自动填入）',
            'dataSize': '<10w',
            'dataRate': '<5kb/s',
            'tester': uid,
            'checkerOrg': '05523f37-4d0c-4084-86ee-fc0c559956de',
            'checker': '刘芳',
            'jiraNo': 'REQ-123',
            'jiraName': 'REQ-123'
        }
        response = requests.post(url=url, json=data)
        # print(response.text)
        if response.status_code != 200:
            raise ValueError(f'Failed to start job: {response.text}')
    except Exception as e:
        raise ValueError(f'Failed to start job: {str(e)}')


def mock_service_on(app_name, api_name, rsp_name):
    """
    开启某个应用的某个接口的某个应答mock
    :param app_name: 应用名
    :param api_name: 接口名
    :param rsp_name: 应答场景名
    :return:
    :example: mock_service_on('collectionchannel', '/caseInfo/getForOutsource', '委外自动分案应答mock')
    """
    try:
        # 创建连接
        config = {
            'host': 'cjjarch.db.ali-bj-sit01.shuheo.net',
            'user': 'shuhe_testin_dept',
            'password': 'sit_user_d1146cc_73dfbc',
            'port': 3306,
            'database': 'mockservice',
            'charset': 'utf8mb4',
            'cursorclass': pymysql.cursors.DictCursor
        }
        connection = pymysql.connect(**config)
        # 创建游标
        cursor = connection.cursor()
        updated_flag = False
        sql = f"select switch_flag from standard_mock_application where app_name = '{app_name}';"
        cursor.execute(sql)
        result = cursor.fetchone()
        # 如果查询结果为空，则抛出错误
        if not result:
            raise ValueError(f"Mock service not found: {app_name}")
        if result['switch_flag'] != 1:
            updated_flag = True
            sql = f"update standard_mock_application set switch_flag = 1 where app_name = '{app_name}';"
            cursor.execute(sql)
        # 查询应用接口应答mock是否已开启，若未开启则实施开启操作
        sql = f"""
            select r.switch_flag from standard_mock_response r
            join standard_mock_interface i on i.id = r.interface_id
            join standard_mock_application a on a.id = i.application_id
            where a.app_name = '{app_name}'
            and (i.name = '{api_name}' or i.url ='{api_name}')
            and r.name = '{rsp_name}';
        """
        cursor.execute(sql)
        result = cursor.fetchone()
        # 如果查询结果为空，则抛出错误
        if not result:
            raise ValueError(f"Mock service not found: {app_name}、{api_name}、{rsp_name}")
        if result['switch_flag'] != 1:
            updated_flag = True
            sql = f"""
                update standard_mock_response r
                join standard_mock_interface i on i.id = r.interface_id
                join standard_mock_application a on a.id = i.application_id
                set r.switch_flag = 1
                where a.app_name = '{app_name}'
                and (i.name = '{api_name}' or i.url ='{api_name}')
                and r.name = '{rsp_name}';
            """
            cursor.execute(sql)
        # 如果进行了更新操作，则强制等待1分钟，以尽可能保证mock生效
        if updated_flag:
            connection.commit()
            time.sleep(60)
    except Exception as e:
        raise ValueError(f"Mock service unexpected error: {e}")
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


def mock_service_off(app_name, api_name):
    """
    关闭某个应用的某个接口mock
    :param app_name: 应用名
    :param api_name: 接口名
    :return:
    :example: mock_service_off('collectionchannel', '/caseInfo/getForOutsource')
    """
    try:
        # 创建连接
        config = {
            'host': 'cjjarch.db.ali-bj-sit01.shuheo.net',
            'user': 'shuhe_testin_dept',
            'password': 'sit_user_d1146cc_73dfbc',
            'port': 3306,
            'database': 'mockservice',
            'charset': 'utf8mb4',
            'cursorclass': pymysql.cursors.DictCursor
        }
        connection = pymysql.connect(**config)
        # 创建游标
        cursor = connection.cursor()
        updated_flag = False
        # 查询应用接口下的全部应答mock是否均已关闭，若存在未关闭则实施关闭操作
        sql = f"""
            select count(r.id) as record_count from standard_mock_response r
            join standard_mock_interface i on i.id = r.interface_id
            join standard_mock_application a on a.id = i.application_id
            where a.app_name = '{app_name}'
            and (i.name = '{api_name}' or i.url ='{api_name}')
            and r.switch_flag = 1;
        """
        cursor.execute(sql)
        result = cursor.fetchone()
        # 如果查询结果为空，则抛出错误
        if not result:
            raise ValueError(f"Mock service not found: {app_name}、{api_name}")
        if result['record_count'] > 0:
            updated_flag = True
            sql = f"""
                update standard_mock_response r
                join standard_mock_interface i on i.id = r.interface_id
                join standard_mock_application a on a.id = i.application_id
                set r.switch_flag = 0
                where a.app_name = '{app_name}'
                and (i.name = '{api_name}' or i.url ='{api_name}');
            """
            cursor.execute(sql)
        # 如果进行了更新操作，则强制等待1分钟，以尽可能保证mock生效
        if updated_flag:
            connection.commit()
            time.sleep(60)
    except Exception as e:
        raise ValueError(f"Mock service unexpected error: {e}")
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


def mock_service_switch(app_name, api_name, rsp_name, app_switch, rsp_switch):
    """
    开启/关闭某个应用的某个接口的某个应答mock
    :param app_name: 应用名
    :param api_name: 接口名
    :param rsp_name: 应答名
    :param app_switch: 应用开关：0-关闭, 1-开启
    :param rsp_switch: 应答开关：0-关闭, 1-开启
    :return:
    :example: mock_service_switch('collectionchannel', '/caseInfo/getForOutsource', '委外自动分案应答mock', 1, 0)
    """
    try:
        # 创建连接
        config = {
            'host': 'cjjarch.db.ali-bj-sit01.shuheo.net',
            'user': 'shuhe_testin_dept',
            'password': 'sit_user_d1146cc_73dfbc',
            'port': 3306,
            'database': 'mockservice',
            'charset': 'utf8mb4',
            'cursorclass': pymysql.cursors.DictCursor
        }
        connection = pymysql.connect(**config)
        # 创建游标
        cursor = connection.cursor()
        # 执行SQL语句开启/关闭应用mock
        sql = f"update standard_mock_application set switch_flag = {app_switch}, is_del=0  where app_name = '{app_name}';"
        cursor.execute(sql)
        # 执行SQL语句开启/关闭应用接口应答mock
        sql = f"""
            update standard_mock_response r
            join standard_mock_interface i on i.id = r.interface_id
            join standard_mock_application a on a.id = i.application_id
            set r.switch_flag = {rsp_switch}
            where a.app_name = '{app_name}'
            and i.name = '{api_name}'
            and r.name = '{rsp_name}';
        """
        cursor.execute(sql)
        connection.commit()
    except Exception as e:
        raise ValueError(f"Mock service unexpected error: {e}")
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


def batch_sql_executor(config, sql_list):
    """
    批量执行多个 SQL 语句，并返回每个 SQL 语句的执行结果。
    :param config: 数据库连接配置信息
    :param sql_list: 包含多个 SQL 语句及其类型和名称的列表，格式为 [(name, sql)]
    :return: 包含每个 SQL 语句执行结果的字典列表，格式为 [{"name": name, "sql": sql, "result": result, "data": data}]
    """
    if not sql_list:
        return [{"name": None, "sql": None, "result": False, "data": "Error: Empty SQL list"}]
    results = []
    connection = None
    cursor = None
    try:
        # 添加字符集和游标类配置
        config['charset'] = 'utf8mb4'
        config['cursorclass'] = pymysql.cursors.DictCursor
        # 使用上下文管理器确保连接和游标正确关闭
        with pymysql.connect(**config) as connection:
            with connection.cursor() as cursor:
                connection.begin()
                for name, sql in sql_list:
                    try:
                        # 执行SQL语句
                        cursor.execute(sql)
                        if sql.strip().upper().startswith('SELECT'):
                            # result = cursor.fetchall()
                            # 流式读取大结果集
                            result = [row for row in cursor]
                            results.append({"name": name, "sql": sql, "result": True, "data": result})
                        elif sql.strip().upper().startswith('INSERT'):
                            last_row_id = cursor.lastrowid
                            results.append({"name": name, "sql": sql, "result": True, "data": last_row_id})
                        else:
                            row_count = cursor.rowcount
                            results.append({"name": name, "sql": sql, "result": True, "data": row_count})
                    except Exception as e:
                        results.append({"name": name, "sql": sql, "result": False, "data": f"Error: {str(e)}"})
                        connection.rollback()
                        break
                connection.commit()
    except Exception as e:
        results.clear()
        results.append({"name": None, "sql": None, "result": False, "data": f"Global Error: {str(e)}"})
    return results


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
    if sql is None or sql == "":
        return False, "Error: Empty SQL"
    results = ()
    connection = None
    cursor = None
    try:
        # 添加字符集和游标类配置
        config['charset'] = 'utf8mb4'
        config['cursorclass'] = pymysql.cursors.DictCursor
        # 使用上下文管理器确保连接和游标正确关闭
        with pymysql.connect(**config) as connection:
            with connection.cursor() as cursor:
                connection.begin()
                try:
                    # 执行SQL语句
                    cursor.execute(sql)
                    if sql.strip().upper().startswith('SELECT'):
                        # result = cursor.fetchall()
                        # 流式读取大结果集
                        result = [row for row in cursor]
                        # 返回True及查询结果
                        results = True, result
                    elif sql.strip().upper().startswith('INSERT'):
                        last_row_id = cursor.lastrowid
                        # 返回True及插入的数据id（若数据表有自增主键则返回自增主键值，否则返回0）
                        results = True, last_row_id
                    else:
                        row_count = cursor.rowcount
                        results = True, row_count
                except Exception as e:
                    # 返回False及错误信息
                    results = False, str(e)
                    connection.rollback()
                connection.commit()
    except Exception as e:
        # 返回False及错误信息
        results = False, str(e)
    return results


def compare_sql_results(config1, sql1, config2, sql2):
    """
    比较两个SQL查询结果是否一致（注意查询的字段名可以不同，但查询的字段顺序一定要一致，同时查询数据顺序也要一致）
    :param config1: 第一个数据源的配置信息
    :param sql1: 第一个SQL查询语句
    :param config2: 第一个数据源的配置信息
    :param sql2: 第一个SQL查询语句
    :return: 如果查询结果一致，返回空；如果查询结果不一致，返回具体的差异信息。
    """
    # 执行第一个SQL查询
    result1 = sql_executor(config1, sql1)
    if not result1[0]:
        raise ValueError(f"数据源1查询异常：{result1}")
    # 执行第二个SQL查询
    result2 = sql_executor(config2, sql2)
    if not result2[0]:
        raise ValueError(f"数据源2查询异常：{result2}")
    # 提取查询结果
    rows1 = result1[1]
    rows2 = result2[1]

    # 获取列名
    columns1 = rows1[0].keys() if rows1 else []
    columns2 = rows2[0].keys() if rows2 else []

    # 比较记录数
    if len(rows1) != len(rows2):
        raise ValueError(f"查询结果记录数不一致：数据源1有 {len(rows1)} 条记录，数据源2有 {len(rows2)} 条记录")

    # 比较列数
    if len(columns1) != len(columns2):
        raise ValueError(f"查询结果列数不一致：数据源1有 {len(columns1)} 列，数据源2有 {len(columns2)} 列")

    # 逐行逐字段比较
    for i, (row1, row2) in enumerate(zip(rows1, rows2)):
        for j, (col1, col2, (val1, val2)) in enumerate(zip(columns1, columns2, zip(row1.values(), row2.values()))):
            if val1 != val2:
                raise ValueError(
                    f"查询结果字段值不一致：行 {i + 1}, 列 {j + 1}, 数据源1 {col1}:{val1}, 数据源2 {col2}:{val2}")


def compare_sql_oss_data(config, sql, csv_bucket, csv_file):
    """
    比较SQL查询结果与oss文件内容是否一致（注意查询的字段名可以不同，但查询的字段顺序一定要一致，同时查询行数据顺序也要一致）
    :param config: 数据源的配置信息
    :param sql: SQL查询语句
    :param csv_bucket: oss桶名
    :param csv_file: oss桶csv文件地址
    :return: 如果查询结果一致，返回空；如果查询结果不一致，返回具体的差异信息。
    """
    # 执行第一个SQL查询
    result = sql_executor(config, sql)
    if not result[0]:
        raise ValueError(f"sql数据源查询异常：{result}")
    # 将sql查询结果所有字段值均转化为字符串类型（若字段值为None类型则转化为空字符串）
    sql_rows = []
    for row in result[1]:
        sql_row = {key: str(value) if value is not None else '' for key, value in row.items()}
        sql_rows.append(sql_row)
    # 下载csv文件数据
    csv_file_data = oss_download_file_data(csv_bucket, csv_file)
    # 将csv数据转化为字典列表
    csv_rows = csv_to_dict_list(csv_file_data)
    # 比较记录数
    if len(sql_rows) != len(csv_rows):
        raise ValueError(
            f"查询结果记录数不一致：sql数据源有 {len(sql_rows)} 条记录，oss文件{csv_bucket}/{csv_file}有 {len(csv_rows)} 条记录")
    # 逐行逐字段比较
    differences = []
    for i, (row0, row1) in enumerate(zip(sql_rows, csv_rows)):
        for j, (val1, val2) in enumerate(zip(row0.values(), row1.values())):
            if val1 != val2:
                raise ValueError(
                    f"查询结果字段值不一致：行 {i + 1}, 列 {j + 1}, sql数据源的值为 {val1}, oss文件{csv_bucket}/{csv_file}的值为 {val2}")


def csv_to_dict_list(csv_content):
    """
    将CSV字节内容转换为字典列表
    :param csv_content: CSV文件内容（字节类型）
    :return: 字典列表
    """
    dict_list = []
    # 使用io.BytesIO将字节内容转换为文件对象
    with io.BytesIO(csv_content) as csvfile:
        # 使用csv.DictReader读取CSV内容
        csv_reader = csv.DictReader(io.TextIOWrapper(csvfile, encoding='utf-8'))
        for row in csv_reader:
            dict_list.append(row)
    return dict_list


def oss_upload_file_data(bucket_name, file_path, file_data):
    """
        将文件数据上传到阿里云OSS（该函数首先从阿里云的Vault服务中获取临时访问凭证，然后使用这些凭证通过OSS2库上传文件数据）
        :param bucket_name: OSS存储桶的名称
        :param file_path: 文件在OSS中的路径
        :param file_data: 要上传的文件数据，以字节形式上传
    """
    # 获取 OSS 临时凭证
    client = hvac.Client(url="http://vault.ali-bj-sit01.shuheo.net/")
    client.login('/v1/auth/approle/login', use_token=True,
                 json={'role_id': 'testoss', "secret_id": "94692c9a-afbc-79d0-a8ce-d36a161926a1"})
    oss_credentials = client.secrets.aws.generate_credentials(name="testoss", mount_point='alicloud')
    oss_credentials_data = oss_credentials['data']
    access_key_id = oss_credentials_data['access_key']
    access_key_secret = oss_credentials_data['secret_key']
    security_token = oss_credentials_data['security_token']
    endpoint = 'http://oss-cn-beijing.aliyuncs.com'
    # 创建 Bucket 对象
    sts_auth = oss2.StsAuth(access_key_id, access_key_secret, security_token)
    bucket = oss2.Bucket(sts_auth, endpoint, bucket_name)
    # 上传文件
    result = bucket.put_object(file_path, file_data)
    if result.status != 200:
        raise ValueError(f"Failed to upload node data.")


def oss_download_file_data(bucket_name, file_path):
    """
    使用阿里云的OSS服务下载文件数据（该函数首先从阿里云的Vault服务中获取临时访问凭证，然后使用这些凭证通过OSS2库下载指定文件的数据）
    :param bucket_name: OSS存储桶的名称
    :param file_path: 要下载的文件在存储桶中的路径
    :return: 下载的文件数据，以字节形式返回
    """
    # 获取 OSS 临时凭证
    client = hvac.Client(url="http://vault.ali-bj-sit01.shuheo.net/")
    client.login('/v1/auth/approle/login', use_token=True,
                 json={'role_id': 'testoss', "secret_id": "94692c9a-afbc-79d0-a8ce-d36a161926a1"})
    oss_credentials = client.secrets.aws.generate_credentials(name="testoss", mount_point='alicloud')
    oss_credentials_data = oss_credentials['data']
    access_key_id = oss_credentials_data['access_key']
    access_key_secret = oss_credentials_data['secret_key']
    security_token = oss_credentials_data['security_token']
    endpoint = 'http://oss-cn-beijing.aliyuncs.com'
    # 创建 Bucket 对象
    sts_auth = oss2.StsAuth(access_key_id, access_key_secret, security_token)
    bucket = oss2.Bucket(sts_auth, endpoint, bucket_name)
    # 下载文件
    result = bucket.get_object(file_path)
    if result.status != 200:
        raise ValueError(f"Failed to download node data.")
    return result.read()


def gdb_executor(config, dsl):
    """
    执行GDB数据平台DSL语句，返回查询结果
    :param config: 数据库链接信息
    :param dsl: 要执行的DSL语句
    :return: 查询结果，若执行失败则返回None
    """
    try:
        gdb_client = client.Client(**config)
        result = gdb_client.submit(dsl).all().result()
    except Exception as e:
        raise ValueError(f'Failed to execute GDB DSL: {str(e)}')
    finally:
        try:
            gdb_client.close()
        except:
            pass
    # 返回结果
    return result


def dp_sql_executor(project_name, sql):
    """
    通过发送HTTP POST请求执行一个DP SQL任务并函数返回执行任务ID，以便于后续根据任务ID查询执行结果。
    :param project_name: 项目名称，用于指定执行SQL的项目。
    :param sql: 要执行的SQL语句。
    :return task_id: 任务ID，用于追踪和管理执行的SQL任务。
    """
    # 定义请求URL
    url = 'http://datasparrow.apps01.ali-bj-sit03.shuheo.net/datasparrow/dp/dataprocess/execTask?r_e=datasparrow'
    # 定义请求头，包含认证信息
    headers = {
        'x-ds-token': '22b6f2ef43e1ddd1bb6ca9554dba54e9'
    }
    # 定义请求体，包含项目名称和任务ID
    data = {
        "projectName": project_name,
        "codeBody": sql,
        "operatorType": "OneService_SQL"
    }
    # 发送POST请求
    response = requests.post(url=url, headers=headers, json=data)
    # 检查响应状态码
    if response.status_code == 200:
        # 解析响应JSON
        result = response.json()
        # 提取任务ID
        task_id = result['data']['taskId']
        # 返回任务ID
        return task_id
    else:
        # 抛出错误
        raise ValueError(
            f'DP SQL任务执行失败, project_name: {project_name}, resp_code: {response.status_code}, resp_info: {response.text}')


def get_dp_result(project_name, task_id):
    """
    通过HTTP POST请求从DP平台获取即席查询任务结果。
    :param projectName (str): 项目名称。
    :param taskId (str): 任务ID。
    :return list: 包含数据处理结果的字典列表，每个字典代表一行数据。
    """
    # 定义请求URL
    url = 'http://datasparrow.apps01.ali-bj-sit03.shuheo.net/datasparrow/dp/dataprocess/getResult?r_e=datasparrow'
    # 定义请求头，包含认证信息
    headers = {
        'x-ds-token': '22b6f2ef43e1ddd1bb6ca9554dba54e9'
    }
    # 定义请求体，包含项目名称和任务ID
    data = {
        "projectName": project_name,
        "taskId": task_id
    }
    # 发送POST请求
    response = requests.post(url=url, headers=headers, json=data)
    # 检查响应状态码
    if response.status_code == 200:
        # 解析响应JSON
        result = response.json()
        result_data = result['data']
        if 'result' in result_data and result_data['result'] != '':
            # 将结果数据转换为字典列表
            result_list = json.loads(result_data['result'])
            # 提取表头
            headers = result_list[0]
            # 提取数据行
            rows = result_list[1:]
            # 将数据行转换为字典列表
            dict_list = [dict(zip(headers, row)) for row in rows]
            # 返回字典列表
            return dict_list
        else:
            # 抛出错误
            raise ValueError(
                f'DP即席查询结果为空, project_name: {project_name}, task_id: {task_id}, resp_code: {response.status_code}, resp_info: {response.text}')
    else:
        # 抛出错误
        raise ValueError(
            f'DP即席查询失败, project_name: {project_name}, task_id: {task_id}, resp_code: {response.status_code}, resp_info: {response.text}')


def dp_sql_executor_wait_result(project_name, sql, timeout=60, interval=5):
    """
    执行DP SQL查询并等待结果返回。
    :param project_name: 项目名称，用于指定执行SQL查询的项目环境。
    :param sql: 要执行的SQL查询语句。
    :param timeout: 可选参数，指定等待任务完成的最大时间，默认为60秒。
    :param interval: 可选参数，指定查询任务结果的请求频率，默认为5秒。
    :return 查询结果: 如果任务在指定时间内完成，则返回查询结果；否则抛出超时异常。
    """
    # 提交DP SQL查询任务，并获取任务ID
    task_id = dp_sql_executor(project_name, sql)
    # 记录开始时间，用于后续的超时判断
    start_time = time.time()
    # 循环检查任务状态，直到任务完成或超时
    while True:
        # 等待5秒后再次检查任务状态，减少对服务的请求频率
        time.sleep(interval)
        try:
            # 尝试获取DP SQL查询结果
            result = get_dp_result(project_name, task_id)
            # 如果成功获取结果，返回查询结果
            return result
        except ValueError as e:
            # 如果在指定时间内任务未完成，抛出超时异常
            if time.time() - start_time > timeout:
                raise ValueError(f'DP SQL任务执行超时, project_name: {project_name}, task_id: {task_id}')
            # 如果任务尚未完成，继续等待
            continue


def md5string(string):
    """
    将输入的字符串转换为MD5格式的哈希值
    :param: string (str): 需要转换为MD5哈希的字符串
    :return: 输入字符串的MD5哈希值，以十六进制表示
    """
    return hashlib.md5(string.encode()).hexdigest()


def sha256string(string):
    """
    计算输入字符串的SHA-256哈希值。
    :param string (str):: 输入字符串
    :return: SHA-256哈希值的十六进制表示
    """
    # 创建一个sha256哈希对象
    sha256 = hashlib.sha256()
    # 更新哈希对象以包含输入字符串的字节表示
    sha256.update(string.encode('utf-8'))
    # 返回哈希值的十六进制表示
    return sha256.hexdigest()


def uuid():
    """
    随机生成uuid
    :return: 返回36位小写uuid
    """
    import uuid
    return str(uuid.uuid4())


def phone_number():
    """
    随机生成手机号码
    :return: 返回手机号码
    """
    # 随机生成手机号码前三位
    phone_prefix = random.choice(
        ['130', '131', '132', '133', '134', '135', '136', '137', '138', '139', '145', '147', '150', '151', '152', '153',
         '155', '156', '157', '158', '159', '170', '176', '177', '178', '180', '181', '182', '183', '184', '185', '186',
         '187', '188', '189', '149', '171', '173', '175', '172', '199', '166', '198', '146', '141', '174', '165', '191',
         '148', '167', '162', '195', '196', '193', '190'])
    # 随机生成手机号码后八位
    phone_suffix = ''.join(random.choice('0123456789') for _ in range(8))
    # 拼接手机号码
    phone_number = phone_prefix + phone_suffix
    return phone_number


def redis_get_keys_count(config, pattern):
    """
    使用 Lua 脚本根据模式批量查询Redis中的键。
    :param config (dict): Redis连接配置，包括host、port、db等信息。
    :param pattern (str): 匹配key的模式，例如 "prefix:*"。
    :return int: 匹配的键的数量。
    """
    try:
        pool = redis.ConnectionPool(**config)
        r = redis.StrictRedis(connection_pool=pool)
        # Lua 脚本用于统计匹配的 key 的数量
        lua_script = "local cursor = 0; local total_count = 0; repeat local result = redis.call('SCAN', cursor, 'MATCH', KEYS[1]); cursor = tonumber(result[1]); local keys = result[2]; total_count = total_count + #keys; until cursor == 0; return total_count"
        # 执行 Lua 脚本
        record_count = r.eval(lua_script, 1, pattern)
        return record_count
    except redis.exceptions.ConnectionError as e:
        raise ValueError(f"Redis connection error: {e}")
    except redis.exceptions.TimeoutError as e:
        raise ValueError(f"Redis timeout error: {e}")
    except Exception as e:
        raise ValueError(f"Redis unexpected error: {e}")


def redis_get_key(config, key):
    """
    从Redis中获取指定键的值。
    :param config (dict): Redis连接配置，包括host、port、db等信息。
    :param key (str): 要获取的Redis键。
    :return: str | None: 如果键存在且获取成功，则返回键的值，否则返回None。
    """
    try:
        # 创建Redis连接池
        pool = redis.ConnectionPool(**config)
        # 通过连接池创建Redis客户端实例
        r = redis.StrictRedis(connection_pool=pool)
        # 从Redis中获取键的值
        result = r.get(key)
        # 如果键不存在或值为None，则直接返回None
        if result is None:
            return None
        # 将获取到的值解码为UTF-8格式的字符串并返回
        return result.decode('utf-8')
    except redis.exceptions.ConnectionError as e:
        # 捕获并打印Redis连接错误
        raise ValueError(f"Redis connection error: {e}")
    except redis.exceptions.TimeoutError as e:
        # 捕获并打印Redis操作超时错误
        raise ValueError(f"Redis timeout error: {e}")
    except Exception as e:
        # 捕获其他异常错误并打印
        raise ValueError(f"Redis unexpected error: {e}")


def redis_get_keys(config, pattern):
    """
    根据模式批量查询Redis中的键值对。
    :param config (dict): Redis连接配置，包括host、port、db等信息。
    :param pattern (str): 匹配key的模式，例如 "prefix:*"。
    :return dict: 匹配的键值对。
    """
    try:
        # 创建Redis连接池
        pool = redis.ConnectionPool(**config)
        # 通过连接池创建Redis客户端实例
        r = redis.StrictRedis(connection_pool=pool)
        # 获取匹配的key列表
        keys = r.keys(pattern=pattern)
        if keys:
            # 批量获取键值对
            values = r.mget(keys)
            # 将键和值组合成字典
            result = {key.decode('utf-8'): value.decode('utf-8') if value is not None else None for key, value in
                      zip(keys, values)}
            return result
        else:
            return {}
    except redis.exceptions.ConnectionError as e:
        raise ValueError(f"Redis connection error: {e}")
    except redis.exceptions.TimeoutError as e:
        raise ValueError(f"Redis timeout error: {e}")
    except Exception as e:
        raise ValueError(f"Redis unexpected error: {e}")


def redis_set_key(config, key, value):
    """
    设置Redis键值对。
    :param config (dict): Redis连接配置，包括host、port、db等信息。
    :param key (str): 要设置的键。
    :param value (str): 与键关联的值。
    :return bool: 键值对设置操作的结果，成功返回True，失败返回False。
    """
    try:
        # 创建Redis连接池
        pool = redis.ConnectionPool(**config)
        # 通过连接池创建Redis客户端实例
        r = redis.StrictRedis(connection_pool=pool)
        # 设置键值对，并将操作结果存储在result变量中
        return r.set(key, value)
    except redis.exceptions.ConnectionError as e:
        # 捕获并打印Redis连接错误
        raise ValueError(f"Redis connection error: {e}")
    except redis.exceptions.TimeoutError as e:
        # 捕获并打印Redis操作超时错误
        raise ValueError(f"Redis timeout error: {e}")
    except Exception as e:
        # 捕获其他异常错误并打印
        raise ValueError(f"Redis unexpected error: {e}")


def redis_set_keys(config, key_value_pairs):
    """
    批量设置Redis键值对。
    :param config (dict): Redis连接配置，包括host、port、db等信息。
    :param key_value_pairs (dict): 值对字典，例如 {'key1': 'value1', 'key2': 'value2'}。
    :return:
    """
    try:
        # 创建Redis连接池
        pool = redis.ConnectionPool(**config)
        # 通过连接池创建Redis客户端实例
        r = redis.StrictRedis(connection_pool=pool)
        # 批量设置键值对
        with r.pipeline() as pipe:
            for key, value in key_value_pairs.items():
                pipe.set(key, value)
            # 执行管道中的所有命令
            pipe.execute()
    except redis.exceptions.ConnectionError as e:
        # 捕获并打印Redis连接错误
        raise ValueError(f"Redis connection error: {e}")
    except redis.exceptions.TimeoutError as e:
        # 捕获并打印Redis操作超时错误
        raise ValueError(f"Redis timeout error: {e}")
    except Exception as e:
        # 捕获其他异常错误并打印
        raise ValueError(f"Redis unexpected error: {e}")


def redis_del_key(config, key):
    """
    删除Redis中的指定键。
    :param config (dict): Redis连接配置，包括host、port、db等信息。
    :param key (str): 要删除的Redis键。
    :return int: 成功删除键时返回1，否则返回0。
    """
    try:
        # 创建Redis连接池
        pool = redis.ConnectionPool(**config)
        # 通过连接池创建Redis客户端实例
        r = redis.StrictRedis(connection_pool=pool)
        # 删除指定的Redis键并返回结果
        return r.delete(key)
    except redis.exceptions.ConnectionError as e:
        # 捕获并抛出Redis连接错误
        raise ValueError(f"Redis connection error: {e}")
    except redis.exceptions.TimeoutError as e:
        # 捕获并抛出Redis操作超时错误
        raise ValueError(f"Redis timeout error: {e}")
    except Exception as e:
        # 捕获并抛出其他异常错误
        raise ValueError(f"Redis unexpected error: {e}")


def redis_del_keys(config, pattern):
    """
    根据模式批量删除Redis中的key。
    :param config (dict): Redis连接配置，包括host、port、db等信息。
    :param pattern (str): 匹配key的模式，例如 "prefix:*"。
    :return int: 删除的key数量。
    """
    try:
        # 创建Redis连接池
        pool = redis.ConnectionPool(**config)
        # 通过连接池创建Redis客户端实例
        r = redis.StrictRedis(connection_pool=pool)
        # 获取匹配的key列表
        keys = r.keys(pattern=pattern)
        print(keys)
        if keys:
            # 批量删除key
            deleted_count = r.delete(*keys)
            return deleted_count
        else:
            return 0
    except redis.exceptions.ConnectionError as e:
        raise ValueError(f"Redis connection error: {e}")
    except redis.exceptions.TimeoutError as e:
        raise ValueError(f"Redis timeout error: {e}")
    except Exception as e:
        raise ValueError(f"Redis unexpected error: {e}")


def get_date_by_the_month_day(the_month, the_day):
    """
    返回指定月指定日
    :param the_month: 1-本月、2-下月、3-下下月
    :param the_day: 指定日，当指定日超高当月最后一天时则自动取最后一天
    :return:
    """
    import calendar
    from datetime import datetime
    from dateutil.relativedelta import relativedelta
    target_month = datetime.now() + relativedelta(months=the_month - 1)
    _, last_day = calendar.monthrange(target_month.year, target_month.month)
    if int(the_day) > last_day:
        result_date = datetime(target_month.year, target_month.month, last_day)
    else:
        result_date = datetime(target_month.year, target_month.month, int(the_day))
    return result_date.strftime("%Y-%m-%d")


def random_spliter(total, n):
    """
    将 total 随机分成 n 份，并确保这 n 份的总和为 total。
    :param total: 总数
    :param n: 分成的份数
    :return: 一个包含 n 个整数的列表，这些整数的总和为 total
    """
    if n <= 0:
        raise ValueError("n 必须大于 0")
    if total < n:
        raise ValueError("total 必须大于或等于 n")
    # 生成 n-1 个随机数
    random_points = sorted(random.sample(range(1, total), n - 1))
    # 计算每一份的值
    parts = [random_points[0]]
    for i in range(1, len(random_points)):
        parts.append(random_points[i] - random_points[i - 1])
    parts.append(total - random_points[-1])
    return parts


def cartesian_product(params_dict):
    """
    生成给定字典参数的所有可能组合的笛卡尔积。
    :param params_dict: 字典，键是参数名，值是参数的可能取值列表
    :return: 包含所有可能组合的列表
    """
    from itertools import product
    # 获取字典的键和对应的值列表
    keys = params_dict.keys()
    values = params_dict.values()
    # 使用 itertools.product 生成笛卡尔积
    combinations = list(product(*values))
    # 将每个组合转换为字典
    result = [dict(zip(keys, combination)) for combination in combinations]
    return result


def get_mac():
    """返回机器MAC地址
    :return: MAC地址
    """
    import psutil
    for interface, addrs in psutil.net_if_addrs().items():
        for addr in addrs:
            if addr.family == psutil.AF_LINK:
                return addr.address


def get_user_login_info(user_name):
    """
    根据用户名获取password与secret
    :param user_name: 用户账号，支持两种：张三016、zhangsan016
    :return:password, secret
    """

    run_url = f'{base_url}/htestengine/web/get_user_login_info?r_c=SHUHE_SIT'
    run_params = {
        'userName': user_name,
        'userMac': get_mac()
    }
    try:
        reponse = requests.post(url=run_url, params=run_params).json()
        return reponse['password'], reponse['key']
    except requests.ConnectionError:
        raise ValueError('Failed to get user login info: Connection error')
    except Exception as e:
        raise ValueError('Failed to get user login info:' + str(e) + str(reponse))


def get_user_port():
    """依据当前系统登录账号，哈希计算出指定范围内的端口
    :return: 端口
    """
    # 获取当前登录用户名
    login_user = os.getlogin()
    # 使用 SHA-256 哈希函数对字符串进行哈希
    hash_object = hashlib.sha256(login_user.encode())
    hash_hex = hash_object.hexdigest()
    # 将哈希值转换为整数
    hash_int = int(hash_hex, 16)
    # 使用取模运算将哈希值压缩到端口范围内9600~10000
    return (hash_int % 400) + 9600


def get_verify_code_by_email(account: str, password: str) -> str:
    """使用IMAP从指定邮箱获取最新的验证码
    :param account: 邮箱账号，如 mayongzhi@lattebank.com
    :param password: 邮箱三方客户端安全密码，需要在邮箱中生成
    :return: 验证码
    """
    INTERVAL = 0
    with IMAPClient('imap.lattebank.com', use_uid=True, ssl=True) as client:
        try:
            client.login(account, password)
            print("邮箱登录成功，开始检查收件箱...")
        except Exception as e:
            print(f"邮箱登录失败: {e}")
            return None
        while True:
            try:
                time.sleep(4)
                INTERVAL += 1
                if INTERVAL >= 5:
                    return None
                # 检查收件箱
                client.select_folder('INBOX')
                # 获取最近3封邮件的UID
                all_uids = client.search(['ALL'])
                latest_uids = all_uids[-3:]
                # 遍历最新3封邮件
                for uid in reversed(latest_uids):
                    print(f"邮件: {uid}")
                    raw_message = client.fetch([uid], ['RFC822'])[uid][b'RFC822']
                    msg = email.message_from_bytes(raw_message)
                    # 获取邮件发件人
                    sender, charset = decode_header(msg['From'])[0]
                    if isinstance(sender, bytes):
                        sender = sender.decode(charset if charset else 'utf-8', 'ignore')
                    print(f"邮件发件人: {sender}")
                    if '数禾O系统' not in sender:
                        continue

                    #  获取邮件标题
                    subject, charset = decode_header(msg['Subject'])[0]
                    if isinstance(subject, bytes):
                        subject = subject.decode(charset if charset else 'utf-8', 'ignore')
                    print(f"邮件标题: {subject}")
                    if '上海数禾信息科技有限公司-验证码' not in subject:
                        continue

                    # 获取邮件时间
                    send_time = parsedate_to_datetime(msg['Date'])
                    print(f"发送时间: {send_time}")
                    now = datetime.now(send_time.tzinfo)
                    if (now - send_time).total_seconds() > 600:
                        continue

                    # 读取邮件正文
                    if msg.is_multipart():
                        for part in msg.walk():
                            if part.get_content_type() == "text/html" and "attachment" not in str(
                                    part.get("Content-Disposition")):
                                body = part.get_payload(decode=True).decode(errors='ignore')
                                # 从邮件HTML正文中提取4位验证码
                                match = re.search(r'size="4" style="">?\s*(\d{4})', body)
                                if match:
                                    verify_code = match.group(1)
                                    print(f"验证码: {verify_code}")
                                    return verify_code
            except Exception as e:
                print(f"收取邮件时发生错误: {e}")
                return None


def get_prod_token_with_playwright(account: str, password: str) -> str:
    """
    使用 Playwright 打开 Chrome 浏览器，模拟WEB页面登录并获取token。
    :param account: 邮箱账号，如 mayongzhi@lattebank.com
    :param password: 邮箱三方客户端安全密码，需要在邮箱中生成
    :return: token
    """

    def generate_nonce(length=6):
        """生成随机字符串用于URL参数"""
        alphabet = string.ascii_letters + string.digits
        return ''.join(secrets.choice(alphabet) for _ in range(length))

    url = f"https://sso.caijj.net/ssoui/#/login?redirect_uri=https%3A%2F%2Fsso.caijj.net%2Fssoui%2F%23%2Foidc%3Fresponse_type%3Did_token%26redirect_uri%3Dhttp%253A%252F%252Fmoka.dmz.prod.caijj.net%252Fidaasui%252F%2523%252Fkeycloak-login-callback%253Fredirect%253D%2526tenantIdOrCode%253Dshuhe%26nonce%3D{generate_nonce()}%26ddqrType%3Dfalse%26client_id%3Didaasprod%26tenantCode%3Dshuhe&tenantCode=shuhe"

    with sync_playwright() as p:
        # 启动 Chromium (Chrome) 浏览器，headless=False可以在调试时看到浏览器界面
        system = platform.system()
        chrome_path = get_chrome_path(system)
        browser = p.chromium.launch(headless=True, executable_path=chrome_path,
                                    args=['--start-maximized', '--disable-web-security'], slow_mo=100)
        context = browser.new_context(no_viewport=True,
                                      user_agent='Mozilla/5.0 （Windows NT 10.0; Win64; x64） AppleWebKit/537.36 （KHTML, like Gecko） evolution/1.1')
        # browser = p.chromium.launch(headless=False)
        # # browser = p.firefox.launch(headless=False)
        # context = browser.new_context()
        page = context.new_page()

        try:
            print(f"正在导航到: {url}")
            page.goto(url)
            page.screenshot(path="playwright_start.png")

            # Playwright的locator会自动等待元素出现，无需显式等待
            print("等待并点击 'EMAIL' 登录方式...")
            email_login_button = page.locator("div.icon-item.EMAIL")
            email_login_button.click()

            print("输入邮箱账号...")
            email_input = page.locator("#login_receiver")
            email_input.fill(account)

            print("点击 '获取验证码' 按钮...")
            # 使用 get_by_role 定位器，更符合用户行为，更稳定
            get_code_button = page.get_by_role("button", name="获取验证码")
            get_code_button.click()

            print("等待收取邮件验证码...")
            code_input = page.locator('//span[.//span[text()="验证码"]]/input')

            verify_code = None
            for _ in range(3):  # 最多尝试3次获取邮件
                code = get_verify_code_by_email(account, password)
                if code:
                    verify_code = code
                    print(f"成功获取到验证码: {verify_code}")
                    break
                else:
                    time.sleep(3)

            if not verify_code:
                raise Exception("超时，未能获取到邮件验证码！")

            print("输入验证码...")
            code_input.fill(verify_code)

            print("点击 '登 录' 按钮...")
            login_button = page.get_by_role("button", name="登 录")
            login_button.click()

            print("登录已提交，等待页面跳转...")

            # 等待登录成功后跳转到的页面出现特定元素，超时时间设置为30秒
            final_element = page.locator("#to-portal")
            final_element.wait_for(timeout=30000)

            print("登录成功，已跳转到目标页面！")
            print("当前 URL:", page.url)
            print("页面标题:", page.title())

            # 使用 page.evaluate 执行JS脚本，从localStorage获取X-TOKEN
            token = page.evaluate("() => window.localStorage.getItem('X-TOKEN')")
            print(f"成功从 Local Storage 获取到 Token: {token}")
            return token

        except Exception as e:
            print(f"自动化登录过程中发生错误: {e}")
            page.screenshot(path="playwright_error.png")  # 发生错误时截图，方便排查
            return None
        finally:
            # 确保浏览器被关闭
            print("正在关闭浏览器...")
            browser.close()


def post_query_request(token, instance_name, schema_name, sql):
    """
    封装POST请求，用于查询生产环境数据
    :param token: token
    :param instance_name: 实例名
    :param schema_name: 数据库名
    :param sql: sql查询语句
    :return: sql单页查询结果
    """
    headers = {"X-TOKEN": token}
    body = {
        "instanceName": instance_name,
        "schemaName": schema_name,
        "queryStatement": sql
    }
    try:
        url = 'http://moka.dmz.prod.caijj.net/midwareopr/firekylin/exec-query'
        response = requests.post(url, headers=headers, json=body, timeout=30)
        response.raise_for_status()
        return response.json()
    except requests.exceptions.RequestException as e:
        print(f"请求失败: {e}")
        return None


def get_query_request_records(token, instance_name, schema_name, count_sql, query_sql_template):
    """
    根据总数和查询语句模板，分页获取所有记录
    :param token: token
    :param instance_name: 实例名
    :param schema_name: 数据库名
    :param count_sql: sql计数查询语句
    :param query_sql_template: sql结果查询语句模板
    :return: 所有页查询结果
    """
    count_response = post_query_request(token, instance_name, schema_name, count_sql)
    if not count_response or count_response.get("queryStatus") != "SUCCESS":
        print("获取记录总数失败")
        return None

    row_count = count_response["result"][0]["row_count"]
    print(f"总记录数：{row_count}")
    query_pages = math.ceil(int(row_count) / 1000)
    all_records = []

    for i in range(query_pages):
        offset = i * 1000
        query_sql = query_sql_template.format(offset=offset)
        query_response = post_query_request(token, instance_name, schema_name, query_sql)
        if query_response and query_response.get("queryStatus") == "SUCCESS":
            all_records.extend(query_response["result"])
        else:
            print(f"分页查询第 {i + 1} 页失败")
            return None
    return all_records


def verify_json_consistency(list_a, list_b):
    """
    对比两个包含 uid 和 json_data 的列表。
    如果不一致，直接抛出异常 (ValueError)。

    :param list_a: 第一个结果列表 [{'uid': '...', 'json_data': '...'}, ...]
    :param list_b: 第二个结果列表
    """

    # 1. 转换列表为字典映射，方便按 UID 查找
    # 格式: {'uid_val': 'json_string', ...}
    map_a = {item['uid']: item['json_data'] for item in list_a}
    map_b = {item['uid']: item['json_data'] for item in list_b}

    # 2. 对比 UID 集合是否一致
    uids_a = set(map_a.keys())
    uids_b = set(map_b.keys())

    if uids_a != uids_b:
        diff_a = uids_a - uids_b
        diff_b = uids_b - uids_a
        error_msg = "UID 列表不一致！"
        if diff_a: error_msg += f"\nList A 独有: {diff_a}"
        if diff_b: error_msg += f"\nList B 独有: {diff_b}"
        raise ValueError(error_msg)

    print(f"UID 数量一致 (共 {len(uids_a)} 个)，开始逐条比对 JSON 内容...")

    # 3. 遍历每个 UID 进行深度比对
    for uid in uids_a:
        json_str_a = map_a[uid]
        json_str_b = map_b[uid]

        # 解析 JSON 字符串
        try:
            data_a = json.loads(json_str_a)
        except json.JSONDecodeError:
            raise ValueError(f"[UID: {uid}] List A 中的 json_data 不是有效的 JSON 格式。")

        try:
            data_b = json.loads(json_str_b)
        except json.JSONDecodeError:
            raise ValueError(f"[UID: {uid}] List B 中的 json_data 不是有效的 JSON 格式。")

        # 3.1 对比字段名 (Keys)
        keys_a = set(data_a.keys())
        keys_b = set(data_b.keys())

        if keys_a != keys_b:
            missing_in_b = keys_a - keys_b
            missing_in_a = keys_b - keys_a
            raise ValueError(
                f"[UID: {uid}] 字段结构不一致！\n"
                f"List A 独有字段: {missing_in_b}\n"
                f"List B 独有字段: {missing_in_a}"
            )

        # 3.2 对比字段值 (Values)
        for key in keys_a:
            val_a = data_a[key]
            val_b = data_b[key]

            # 注意：这里进行严格比对，包括数据类型 (例如 "1" != 1)
            # 如果需要忽略类型差异（如全转字符串），需在此处做处理
            if val_a != val_b:
                print(json_str_a)
                print(json_str_b)
                raise ValueError(
                    f"[UID: {uid}] 字段值不匹配！\n"
                    f"字段名: {key}\n"
                    f"List A 值: {val_a} (类型: {type(val_a).__name__})\n"
                    f"List B 值: {val_b} (类型: {type(val_b).__name__})"
                )
    print("比对通过：两个列表的所有 UID 及其对应的 JSON 数据完全一致。")


def get_chrome_path(system):
    """根据系统类型获取Chrome路径"""
    if system == "Windows":
        import winreg
        reg_paths = [
            r"HKEY_LOCAL_MACHINE\SOFTWARE\WOW6432Node\Microsoft\Windows\CurrentVersion\App Paths\chrome.exe",
            r"HKEY_LOCAL_MACHINE\SOFTWARE\Microsoft\Windows\CurrentVersion\App Paths\chrome.exe",
            r"SOFTWARE\Wow6432Node\Microsoft\Windows\CurrentVersion\Uninstall\Google Chrome",
            r"SOFTWARE\Microsoft\Windows\CurrentVersion\Uninstall\Google Chrome"
        ]
        for path in reg_paths:
            try:
                key = winreg.OpenKey(winreg.HKEY_LOCAL_MACHINE, path)
                if "Uninstall" in path:
                    chrome_path, _ = winreg.QueryValueEx(key, "InstallLocation")
                else:
                    chrome_path, _ = winreg.QueryValueEx(key, "")
                chrome_path = chrome_path.strip() + "\\chrome.exe"
                winreg.CloseKey(key)
                return chrome_path
            except FileNotFoundError:
                continue
        # 如果注册表中没有找到，尝试使用 where 命令查找
        try:
            result = subprocess.run(['where', 'chrome.exe'], capture_output=True, text=True, encoding='utf-8',
                                    errors='ignore', check=True)
            chrome_path = result.stdout.strip().split('\n')[0]
            return chrome_path
        except Exception as ee:
            return None
    elif system == "Darwin":
        try:
            result = subprocess.run(['mdfind', "kMDItemCFBundleIdentifier == 'com.google.Chrome'"], capture_output=True,
                                    text=True, encoding='utf-8', errors='ignore', check=True)
            paths = result.stdout.split('\n')
            for path in paths:
                if 'Google Chrome.app' in path:
                    chrome_path = path + '/Contents/MacOS/Google Chrome'
                    # return chrome_path.replace(' ', '\\ ')
                    return chrome_path
            return None
        except Exception as e:
            return None
    else:  # Linux
        return 'google-chrome'


if __name__ == "__main__":
    run()