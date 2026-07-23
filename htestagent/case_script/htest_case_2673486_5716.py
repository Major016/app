import ast, base64, csv, hashlib, hvac, io, json, os, oss2, pandas as pd, platform, pymysql, pyotp, pyperclip, random, re, redis, requests, string, subprocess, sys, tempfile, time
from datetime import datetime, timedelta
from openpyxl import load_workbook
from gremlin_python.driver import client
from playwright.sync_api import Playwright, sync_playwright, expect
base_url = 'http://openapi.api.huanbeiapi.com'
 
def run(playwright: Playwright) -> None:
    """执行开始"""
    h_run_id, h_step_id, h_step_name, page = "2673486", None, None, None
    run_log(h_run_id, "START")
    
    try:
        """初始化浏览器"""
        page = chrome_init(playwright, 'PRIVATE')
        page.wait_for_timeout(1000)
        # print(page.title())

        """用例脚本"""
        
        ###===<o_login>===<登录系统>===
        h_run_id, h_step_id, h_step_name = "2673486", "1016", "登录系统.png"
        
        pp = "${密码}"
        # 生成唯一的nonce值：结合UUID和时间戳确保唯一性
        unique_id = str(uuid())
        timestamp = str(int(time.time() * 1000))  # 毫秒级时间戳
        nonce = f"{unique_id}_{timestamp}"
        
        # 构建SSO登录URL
        sso_url = f"https://sso.sit.caijj.net/ssoui/#/login?redirect_uri=https%3A%2F%2Fsso.sit.caijj.net%2Fssoui%2F%23%2Foidc%3Fclient_id%3Didaassit%26response_type%3Did_token%26nonce%3D{nonce}%26tenantCode%3Dshuhe%26redirect_uri%3Dhttp%253A%252F%252Fmoka.dmz.sit.caijj.net%252Fidaasui%252F%2523%252Fkeycloak-login-callback%253Fredirect%253D%2526proxy%253Dhttp%25253A%25252F%25252Fmoka.dmz.sit.caijj.net&tenantCode=shuhe"
        print(f"访问SSO登录页面: {sso_url}")
        
        # 导航到SSO登录页面
        page.goto(sso_url)
        
        # 等待页面加载完成，然后点击登录图标
        # 添加隐形等待，确保元素完全加载并可交互
        page.wait_for_load_state("networkidle")  # 等待网络请求完成
        page.wait_for_selector(".login-icon > div:nth-child(4)", state="visible", timeout=10000)  # 等待元素可见
        
        # 点击账密登录
        page.locator(".login-icon > div:nth-child(4)").click()
        
        # 填写用户名
        page.locator("#login_username").click()
        page.locator("#login_username").fill("zhangwen")
        
        # 填写密码
        page.locator("#login_password").click()
        page.locator("#login_password").fill("1qaz@WSX")
        
        # 点击登录按钮
        page.get_by_role("button", name="登 录").click()
        
        # 密钥， 占位
        user_secret = "${密钥}"
        
        # 等待登录完成（可选：等待重定向或特定元素出现）
        try:
            page.wait_for_load_state("networkidle", timeout=15000)
            print("登录流程完成")
        except Exception as e:
            print(f"登录等待超时或出现异常: {e}")
        
        # 等待"我的项目"元素出现并点击
        # 使用text选择器查找包含"我的项目"文本的元素
        # print("等待'我的项目'元素加载...")
        page.wait_for_selector("text=数禾门户", state="visible", timeout=30000)
        # time.sleep(15)
        
        # 访问对应页面
        page.goto("http://moka.dmz.sit.caijj.net/featurestoreui/#/featureManage/featureGroupDetails/fg.rt.name_no.name_no3/ftr.rt.name_no.name_no3.account_type")
        
        # 等待页面加载和渲染完成
        time.sleep(15)
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name, page.screenshot(timeout=6000))
        
        ###===<step>===<切换>===
        h_run_id, h_step_id, h_step_name = "2673486", "1033", "切换.png"
        page.locator('//a[@title="版本"]').click()
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name, page.screenshot(timeout=6000))
        
        ###===<step>===<跳转空跑报告>===
        h_run_id, h_step_id, h_step_name = "2673486", "4530", "跳转空跑报告.png"
        with page.expect_popup() as page_info:
            page.get_by_role("row", name="版本1").get_by_role("button", name="空跑报告").click()
        page = page_info.value
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name, page.screenshot(timeout=6000))
        
    except Exception as ee:
        if page is None:
            run_log(h_run_id, "FAILED", None, None, None, str(ee))   
        else:
            run_log(h_run_id, "FAILED", h_step_id, h_step_name, page.screenshot(), str(ee))     
        return
    
    """执行完成"""
    run_log(h_run_id, "END")
 
 
def run_log(run_id, run_result, step_id=None, file_name=None, file_data=None, run_remark=None):
    """调用HTestAuto用例执行日志接口，完成执行日志（含附件）的上传与记录
    :param run_id: 用例执行轮次ID
    :param step_id: 测试模板步骤ID，当为空时后端会判断为当前用例执行完成
    :param run_result: 执行结果（succ、fail， None时为succ），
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
    reponse = requests.post(url=run_url,  params=run_params, data=file_data)
    return reponse.text
 
 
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
        'caseId': '3375',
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
        'caseId': '3375',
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
        if externalData == 'None':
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
            raise ValueError(f'Failed to start job')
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


def batch_sql_executor(config, sql_list):
    """
    批量执行多个 SQL 语句，并返回每个 SQL 语句的执行结果。
    :param config: 数据库连接配置信息
    :param sql_list: 包含多个 SQL 语句及其类型和名称的列表，格式为 [(name, sql)]
    :return: 包含每个 SQL 语句执行结果的字典列表，格式为 [{"name": name, "sql": sql, "result": result, "data": data}]
    """
    name = None
    sql = None
    results = []
    try:
        # 连接到数据库
        config['charset'] = 'utf8mb4'
        config['cursorclass'] = pymysql.cursors.DictCursor
        connection = pymysql.connect(**config)
        # 创建游标
        cursor = connection.cursor()
        # 开始事务
        connection.begin()
        # 批量执行 SQL 语句
        for name, sql in sql_list:
            # try:
            if sql.strip().upper().startswith('SELECT'):
                cursor.execute(sql)
                result = cursor.fetchall()
                results.append({"name": name, "sql": sql, "result": True, "data": result})
            elif sql.strip().upper().startswith('INSERT'):
                cursor.execute(sql)
                # 返回新增记录主键ID
                last_row_id = cursor.lastrowid
                results.append({"name": name, "sql": sql, "result": True, "data": last_row_id})
            else:
                cursor.execute(sql)
                # 返回修改或删除记录数
                row_count = cursor.rowcount
                results.append({"name": name, "sql": sql, "result": True, "data": row_count})
        # 提交事务
        connection.commit()
    except Exception as e:
        try:
            # 回滚事务
            connection.rollback()
        except:
            pass
        results.clear()
        results.append({"name": name, "sql": sql, "result": False, "data": f"{str(e)}"})
    finally:
        try:
            # 关闭数据库连接
            connection.close()
        except:
            pass
    # 返回结果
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
            connection.close()
        except:
            pass
    # 返回结果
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
        raise ValueError(f"查询结果记录数不一致：sql数据源有 {len(sql_rows)} 条记录，oss文件{csv_bucket}/{csv_file}有 {len(csv_rows)} 条记录")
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
    client.login('/v1/auth/approle/login', use_token=True, json={'role_id': 'testoss', "secret_id": "94692c9a-afbc-79d0-a8ce-d36a161926a1"})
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
    client.login('/v1/auth/approle/login', use_token=True, json={'role_id': 'testoss', "secret_id": "94692c9a-afbc-79d0-a8ce-d36a161926a1"})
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
        raise ValueError(f'DP SQL任务执行失败, project_name: {project_name}, resp_code: {response.status_code}, resp_info: {response.text}')


def get_dp_result(project_name, task_id):
    """
    以任务ID通过HTTP POST请求从DP平台获取即席查询任务结果。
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
    response = requests.post(url=url,headers=headers, json=data)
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
            raise ValueError(f'DP即席查询结果为空, project_name: {project_name}, task_id: {task_id}, resp_code: {response.status_code}, resp_info: {response.text}')
    else:
        # 抛出错误
        raise ValueError(f'DP即席查询失败, project_name: {project_name}, task_id: {task_id}, resp_code: {response.status_code}, resp_info: {response.text}')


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
            result = {key.decode('utf-8'): value.decode('utf-8') if value is not None else None for key, value in zip(keys, values)}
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
        # print(keys)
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
    except Exception as e:
        raise ValueError('Failed to get user login info:' + str(e))

        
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


def chrome_launch():
    """启动不同系统下的chrome浏览器
    :return: b布尔值
    """
    # 获取当前登录用户端口
    user_port = get_user_port()
    # 获取当前系统类型
    system = platform.system()
    # 获取Chrome路径
    chrome_path = get_chrome_path(system)
    if not chrome_path:
        return False
    # 构建查杀chrome进程命令和Chrome缓存目录
    if system == "Windows":
        # 获取当前登录用户名
        user_name = os.getlogin()
        cmds = ["taskkill", "/im", "chrome.exe", "/f"]
        driver_path = 'D:' if os.path.exists('D:') else 'C:'
        user_data_dir = f"{driver_path}/Users/{user_name}/chrome_profiles_{user_port}"
    elif system == "Darwin":
        # 获取当前登录用户名
        user_name = os.environ['USER']
        cmds = ["osascript", "-e", 'tell application "Google Chrome" to quit']
        user_data_dir = f"/Users/{user_name}/chrome_profiles_{user_port}"
    else:  # Linux
        # 获取当前登录用户名
        user_name = os.getlogin()
        cmds = ['pkill', 'google-chrome']
        user_data_dir = f"/tmp/{user_name}/chrome_profiles_{user_port}"
    # 查杀chrome
    out_temp = tempfile.SpooledTemporaryFile()
    fileno = out_temp.fileno()
    # subprocess.Popen(cmds, stdout=fileno, stderr=fileno, shell=False)
    # time.sleep(1)
    # 启动Chrome
    command = [chrome_path, "--remote-debugging-port=" + str(user_port), "--user-data-dir=" + user_data_dir]
    subprocess.Popen(command, stdout=fileno, stderr=fileno, shell=False)
    out_temp.close()
    # print(f'{system}启动chrome：{command}')
    return True


def chrome_init(playwright, browser_mode):
    """初始化chrome浏览器
    :param playwright: playwright
    :param new_browser: 布尔字符串, ture-打开新浏览器、false-使用已有浏览器（若连接失败则自动重新打开浏览器）
    :return: page
    """
    # 浏览器应用模式
    if browser_mode == "PRIVATE":
        system = platform.system()
        chrome_path = get_chrome_path(system)
        browser = playwright.chromium.launch(headless=False, executable_path=chrome_path, args=['--start-maximized', '--disable-web-security'], slow_mo=100)
        # browser = playwright.chromium.launch(headless=False, args=['--start-maximized', '--disable-web-security'], slow_mo=100)
        context = browser.new_context(no_viewport=True, user_agent='Mozilla/5.0 （Windows NT 10.0; Win64; x64） AppleWebKit/537.36 （KHTML, like Gecko） evolution/1.1')
        page = context.new_page()
        if page is None:
            raise ValueError('独占模式下启动浏览器失败！')        
    else:
        # 自动根据系统登录账号哈希计算得出浏览器连接端口号
        user_port = get_user_port()
        try:
            # 连接已有浏览器
            browser = playwright.chromium.connect_over_cdp("http://localhost:" + str(user_port))
            # 获取第一个上下文
            context = browser.contexts[0]
            # 从第一个上下文中获取页面
            page = context.pages[0]
            context.set_default_timeout(30000)
            page.set_default_timeout(30000)
        except Exception as ee:
            # 若已有浏览器连接失败，则自动启动浏览器
            if chrome_launch():
                time.sleep(2)
                # 重新连接已打开的浏览器
                browser = playwright.chromium.connect_over_cdp("http://localhost:" + str(user_port))
                # 获取第一个上下文
                context = browser.contexts[0]
                # 从第一个上下文中获取页面
                page = context.pages[0]
                context.set_default_timeout(30000)
                page.set_default_timeout(30000)
                if page is None:
                    raise ValueError('复用模式下连接浏览器失败！')                                
            else:
                if page is None:
                    raise ValueError('复用模式下启动浏览器失败！')   
    # 返回page
    return page


if __name__ == "__main__":
    with sync_playwright() as playwright:
        run(playwright)