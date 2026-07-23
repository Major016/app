import base64, hashlib, os, pandas as pd, platform, pymysql, pyotp, pyperclip, random, re, requests, subprocess, sys, \
    tempfile, time, uuid
from datetime import datetime, timedelta
from openpyxl import load_workbook
from selenium import webdriver
from selenium.webdriver import ActionChains
from selenium.webdriver.common.by import By
from selenium.webdriver.common.keys import Keys
from selenium.webdriver.remote.webelement import WebElement
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.wait import WebDriverWait

base_url = 'http://openapi.api.huanbeiapi.com'


def run() -> None:
    """执行开始"""
    h_run_id, h_step_id, h_step_name, driver = "${run_id}", None, None, None
    run_log(h_run_id, "START")

    try:
        """初始化浏览器"""
        driver = chrome_init('${browser_mode}')
        print(driver.title)

        """用例脚本"""
        ${case_script}
    except Exception as ee:
        if driver is None:
            run_log(h_run_id, "FAILED", None, None, None, str(ee))
        else:
            run_log(h_run_id, "FAILED", h_step_id, h_step_name, driver.get_screenshot_as_png(), str(ee))
        return

    """执行完成"""
    run_log(h_run_id, "END")


def get_element(driver_obj, locate_by, locate_expr) -> WebElement:
    """
    通过WebDriverWait方法等待元素加载，若30秒内成功定位到元素则返回元素，若30秒内未成功定位则抛出错误
    :param driver_obj: 驱动
    :param locate_by: 定位器
    :param locate_expr: 定位表达式
    :return: 定位到的元素
    """
    try:
        return WebDriverWait(driver_obj, 30, 1).until(EC.visibility_of_element_located((locate_by, locate_expr)))
    except Exception as e:
        raise Exception('No such element: method=' + locate_by + ', selector=' + locate_expr)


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
    run_url = f'{base_url}/htestengine/web/output_to?r_c=SHUHE_SIT'
    run_params = {
        'runLogId': run_id,
        'stepId': step_id,
        'outputType': output_type,
        'outputName': output_name
    }
    try:
        reponse = requests.post(url=run_url, params=run_params, data=output_data)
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
            shardingTotal = None
        if externalData == 'None':
            externalData = None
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
    time.sleep(2)
    print(f'{system}启动chrome：{command}')
    return True


def chrome_init(browser_mode):
    """初始化chrome浏览器
    :param new_browser: 布尔字符串, ture-打开新浏览器、false-使用已有浏览器（若连接失败则自动重新打开浏览器）
    :return: driver
    """
    # 浏览器应用模式
    if browser_mode == "PRIVATE":
        # options = webdriver.ChromeOptions()
        # 跳过SSL证书验证
        # options.add_argument('verify=False')
        # 执行完不自动关闭浏览器
        # options.add_experimental_option("detach", True)
        # options.add_argument('--ignore-certificate-errors')
        # option.add_argument('--no-sandbox')  # fix:DevToolsActivePort file doesn't exist
        # option.add_argument('--disable-gpu')  # fix:DevToolsActivePort file doesn't exist
        # option.add_argument('--disable-dev-shm-usage')  # fix:DevToolsActivePort file doesn't exist
        # driver = webdriver.Chrome(options=options)
        driver = webdriver.Chrome()
        if driver is None:
            raise ValueError('独占模式下启动浏览器失败！')
    else:
        # 自动根据系统登录账号哈希计算得出浏览器连接端口号
        user_port = get_user_port()
        try:
            # 连接已有浏览器
            options = webdriver.ChromeOptions()
            options.add_experimental_option("debuggerAddress", "localhost:" + str(user_port))
            driver = webdriver.Chrome(options=options)
        except Exception as ee:
            # 若已有浏览器连接失败，则自动启动浏览器
            if chrome_launch():
                # 重新连接已打开的浏览器
                options = webdriver.ChromeOptions()
                options.add_experimental_option("debuggerAddress", "localhost:" + str(user_port))
                driver = webdriver.Chrome(options=options)
                if driver is None:
                    raise ValueError('复用模式下连接浏览器失败！')
            else:
                raise ValueError('复用模式下启动浏览器失败！')
    # 最大化浏览器
    try:
        driver.maximize_window()
    except:
        pass
    # 返回driver
    return driver


if __name__ == "__main__":
    run()