import os
import json
import socket
import platform
import subprocess
import time
import psutil
import requests
import logging
import hashlib
from flask import Flask, request
from concurrent.futures import ThreadPoolExecutor

# 创建Flask应用程序实例
app = Flask(__name__)
# 创建线程池
executor = ThreadPoolExecutor(max_workers=8)
# 配置日志
user_name = os.getlogin()
log_dir = os.path.dirname(os.path.abspath(__file__)) + "\\htestagent_log"
os.makedirs(log_dir, exist_ok=True)
log_file = f'{log_dir}\\{user_name}.log'
if os.path.exists(log_file): os.remove(log_file)
logging.basicConfig(filename=log_file, level=logging.INFO, format='%(asctime)s - %(levelname)s - %(message)s')


# 应用装饰器将函数绑定到URL路径上：接收脚本并执行接口
@app.route('/htestagent/execute', methods=['POST'])
def execute_script():
    # 检查是入参
    run_id = request.args.get('runLogId')
    logging.info(f"run_id: {run_id}")
    if not run_id:
        return "No run_id provided", 401
    case_id = request.args.get('caseId')
    logging.info(f"case_id: {case_id}")
    if not case_id:
        return "No case_id provided", 402
    case_script = request.json.get('entityCodeDetail')
    # logging.info(f"case_script: {case_script}")
    if not case_script:
        return "No case_script provided", 403
    # 初始化函数库
    # module_list = request.json.get('module_list')
    # if module_list:
    #     try:
    #         module_array = json.loads(module_list)
    #         if module_array:
    #             module_init(module_array)
    #     except json.JSONDecodeError as e:
    #         return f"Param 'module' provided is invalid json format: {e}", 404
    # 异步执行脚本  
    executor.submit(execute_script_async, run_id, case_id, case_script)
    # 返回
    return "success", 200

# 应用装饰器将函数绑定到URL路径上：心跳接口
@app.route('/htestagent/heartbeat', methods=['POST'])
def heartbeat():
    data = request.data.decode('utf-8')
    logging.info(f"request: {data}")
    if data == 'ping':
        return 'pong', 200
    else:
        pass


def module_init(module_list):
    # 创建脚本目录
    os.makedirs("case_script", exist_ok=True)
    # 初始化模块本地缓存
    for module in module_list:
        # print(str(module['id']) + " " + module['name'] + " " + str(module['version']))
        # 判断模块本地缓存文件是否存在
        module_file = f"case_script/{module['name']}.py"
        redefined = False
        if os.path.exists(module_file):
            # 获取文件最后修改时间戳
            # file_version = os.path.getmtime(module_file)
            file_version = os.stat(module_file).st_mtime
            # 以文件最后修改时间戳进行比对
            if file_version != module['version']:
                redefined = True
        else:
            redefined = True
        # 重刷模块本地缓存
        if redefined:
            # 调用HTestAuto接口获取模块最新信息
            module_detail = get_module_detail(module['id'])
            module_detail = json.loads(module_detail)
            if module_detail:
                # 生成模块本地缓存文件
                with open(module_file, 'w', encoding='utf-8') as file:
                    file.write(module_detail['script'])
                # 修改文件最近修改时间
                timestamp = module_detail['version']
                os.utime(module_file, times=(timestamp, timestamp))
                logging.info(f"Successfully created module cache: {module_file}")


def get_module_detail(module_id):
    # 函数模块详情获取
    run_url = f"http://openapi.api.huanbeiapi.com/htestengine/web/get_module_detail/{module_id}?r_c=SHUHE_SIT"
    # run_url = "http://htestengine.apps01.ali-bj-sit03.shuheo.net/htestengine/web/get_module_detail/{module_id}?r_c=SHUHE_SIT"
    response = requests.get(url=run_url)
    if response.status_code != 200:
        logging.info(f"Successfully get module detail: {response.text}")
        # return response.text
        return '{"id": 123,"name": "module_a", "version": 1724908929.997487, "script":"yyyyyyyyyyy"}'
    else:
        logging.error(f"Failed to get module detail: {response.text}")
        return {}
        

def execute_script_async(run_id, case_id, script_content):
    # 创建脚本目录
    script_dir = os.path.dirname(os.path.abspath(__file__)) + "\\case_script"
    os.makedirs(script_dir, exist_ok=True)
    filename = f"{script_dir}\\htest_case_{run_id}_{case_id}.py"
    try:
        # 生成脚本文件
        with open(filename, 'w', encoding='utf-8', newline='') as file:
            file.write(script_content)
        # 执行脚本
        run_log(run_id, 'START')
        logging.error(f"Start executing script: {filename}")
        result = subprocess.run(['python', filename], capture_output=True, text=True, encoding='utf-8', errors='ignore', check=True)
        output = result.stdout
        error = result.stderr
        if error:
            run_log(run_id, 'FAILED', None, None, None, error)
            logging.error(f"Failed to execute script: {error}")
        else:
            logging.info(f"Successfully executed script: {output}")
    except subprocess.CalledProcessError as e:
        run_log(run_id, 'FAILED', None, None, None, error_message_filter(e.stderr))
        logging.error(f"Failed to execute script: {e.stderr}")
    except Exception as e:
        run_log(run_id, 'FAILED', None, None, None, str(e))
        logging.error(f"Failed to execute script, unexpected error: {e}")
    # finally:
    #     # 清理临时文件
    #     os.remove(filename)


def error_message_filter(error_message):
    start_index = error_message.find("File \"")
    if start_index != -1:
        end_index = error_message.find("\",", start_index)
        if end_index != -1:
            error_message = error_message[:start_index] + error_message[end_index + 2:]
    return error_message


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
    run_url = 'http://openapi.api.huanbeiapi.com/htestengine/web/run_log?r_c=SHUHE_SIT'
    # run_url = 'http://htestengine.apps01.ali-bj-sit03.shuheo.net/htestengine/web/run_log?r_c=SHUHE_SIT'
    run_params = {
        'runLogId': run_id,
        'stepId': step_id,
        'runResult': run_result,
        'runRemark': run_remark
    }
    reponse = requests.post(url=run_url, params=run_params, data=file_data)
    return reponse.text


def find_free_port_in_range(start_port, end_port):
    # 查找一个可用的端口
    for port in range(start_port, end_port + 1):
        with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
            try:
                s.bind(('localhost', port))
                return port
            except OSError:
                continue
    raise ValueError(f"No free port found in the range {start_port}-{end_port}")


def get_local_ip():
    # 获取本地 IP 地址
    s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    try:
        # 连接到一个外部服务器以获取本地 IP
        s.connect(('10.255.255.255', 1))
        ip_address = s.getsockname()[0]
    except Exception:
        ip_address = '127.0.0.1'
    finally:
        s.close()
    return ip_address


def register_terminal(loginName, ipAddress, ipPort, status):
    # Agent注册/注销
    # 序号<=10的windows账户的作为调试机器
    group = 1
    if loginName[-2:].isnumeric() and int(loginName[-2:]) <= 10:
        group = 0
    # 调用注册/注销接口完成agent的注册或注销（status：0-注销下线, 1-注册上线）
    run_url = "http://openapi.api.huanbeiapi.com/htestengine/web/agent/register?r_c=SHUHE_SIT"
    # run_url = "http://htestengine.apps01.ali-bj-sit03.shuheo.net/htestengine/web/agent/register"
    run_header = {
        "Content-Type": "application/json;charset=UTF-8"
    }
    run_data = {
        "loginName": loginName,
        "ipAddress": "http://" + ipAddress,
        "ipPort": ipPort,
        "password": "123@qaz",
        "status": status,
        "group": group
    }
    response = requests.post(url=run_url, headers=run_header, data=json.dumps(run_data))
    if response.status_code == 200:
        logging.info(f"Successfully registered terminal: {loginName}")
        return True
    else:
        logging.error(f"Failed to register terminal: {response.text}")
        return False


if __name__ == '__main__':
    # 获取当前登录账户、当前设备ip、区间内可用端口
    t_user = os.getlogin()
    t_ip = get_local_ip()
    t_port = find_free_port_in_range(5000, 9000)
    # 注册当前执行终端
    if register_terminal(t_user, t_ip, t_port, 1):
        # 启动执行服务
        app.run(host='0.0.0.0', debug=False, threaded=True, port=t_port)
        # 注销当前执行终端
        register_terminal(t_user, t_ip, t_port, 0)
