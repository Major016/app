from concurrent.futures import ThreadPoolExecutor, as_completed
from playwright.sync_api import Playwright, sync_playwright, expect
import pymysql
import time
import uuid
import multiprocessing

config_knowledge = {
    'host': 'cjjperftest.db.ali-bj-sit01.shuheo.net',
    'user': 'sit_mayongzhi',
    'password': 'sit_user_6643db8_923c83',
    'port': 3306,
    'database': 'knowledge'
}


def process_question_batch(batch_questions, url):
    """处理一批问题的函数"""
    # 使用独立的playwright实例，避免线程冲突
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch(headless=False, args=['--start-maximized', '--disable-web-security'], slow_mo=100)
        context = browser.new_context(no_viewport=True)
        page = context.new_page()

        uid = None
        session_id = None
        # def handle_request(request):
        #     if "https://chatbot.sit.caijj.net/kefu-api/chatCustomer/createRobotSession" in request.url:
        #         print("Intercepted Request:", request.url)
        #         print("POST Data:", request.post_data)
        def handle_response(response):
            # 使用nonlocal关键字声明这些变量引用外部作用域的变量
            nonlocal uid, session_id
            if "https://chatbot.sit.caijj.net/kefu-api/chatCustomer/createRobotSession" in response.url:
                # print("Intercepted Response:", response.url)
                try:
                    # print("JSON Response:", response.json())
                    data = response.json().get('data', {})
                    session_id = data.get('sessionId')
                    uid = data.get('customerNo')
                    # print(f"捕获到会话信息: sessionId={session_id}, customerNo={customer_no}")
                except Exception as e:
                    print("Failed to parse JSON:", e)
        # 注册请求监听处理器
        # page.on("request", handle_request)
        # 注册响应监听处理器
        page.on("response", handle_response)

        # 访问页面并等待页面加载完成
        page.goto(url)
        page.wait_for_load_state("networkidle")
        time.sleep(3)

        # 等待会话信息就绪
        max_wait_time = 20  # 最多等待20秒
        wait_interval = 2   # 每次检查间隔2秒
        wait_count = 0
        while session_id is None and wait_count < max_wait_time:
            time.sleep(2)
            wait_count += wait_interval
        if session_id is None:
            print(f"警告: 等待{max_wait_time}秒后仍未获取到会话信息")
        # print(f"当前会话信息: sessionId={session_id}, uid={uid}")

        # 发送问题
        try:
            for qu in batch_questions:
                question_id = qu['id']
                question_desc = qu['question_desc']
                page.locator('//*[starts-with(@id, "text-elem")]').click()
                page.locator('//*[starts-with(@id, "text-elem")]').fill(question_desc)
                page.keyboard.press("Enter")
                time.sleep(2)
                # 更新测试数据执行状态
                update_test_data(question_id, uid, session_id)
        finally:
            # 确保浏览器关闭
            page.close()
            context.close()
            browser.close()
        
        return uid, session_id, len(batch_questions)

def run() -> None:
    # 获取测试数据
    qu_list = get_questions()
    print(f"待发送问题总数:{len(qu_list)}")
    
    # 定义URL
    url = "https://chatbot.sit.lattebank.com/custom/web?uid=8efa1f40-0e48-43e1-8ddf-212460054ad4&channel=huanbeiAPP&correlationId=054d5ab2-2d02-4c40-8494-e70c5c19ba70&d_b=HONOR&d_m=LSA-AN00&d_v=12&data=&enterId=5&enterPageId=tabP&extendedData=%7B%22skillGroup%22%3A%222%22,%22turnHumanReason%22%3A%22clc_usr_com_usr_grp_cus_opr_usr%22,%22overflow%22%3A%223,4%22,%22data%22%3A%22%22,%22requestId%22%3A%2277974496-1792-4c00-8baf-7e366e1ecf39%22,%22turnHumanFlag%22%3A%221%22,%22turnHumanPriority%22%3A%2210%22,%22scene%22%3A%22direct%22%7D&moduleName=%E6%88%91&navHeight=150&nonce=58e71110-32b0-4d32-a955-7b9bf592fc97&o_v=5.12.0&p_c=4F6CF452785E0C7CFEA7EB55615D8070&p_i=1051200&p_l=&p_m=%E5%8D%8E%E4%B8%BA%E5%BA%94%E7%94%A8%E5%B8%82%E5%9C%BA&p_o=a&p_p=1&p_t=B_2wz6ByfZ1CU7ks2WEVRiJq0u-qNUPsh3DhCgeoBARaPY5CwAS3WbdPfTnZOzVWjyFXEDP_wRM&pageId=onlineConsult_H5_mainContainer&previousViewId=cn.shuhe.dmhuanbei.ui.onlineservice.OnlineConsultGatewayActivity%40501f2b3&r_c=hb&r_e=hb&r_i=78effc91-ba15-417e-a01b-d4741e01452a.M&s_h=2316&s_w=1080&scene=direct&statusBarHeight=84&token=B_2wz6ByfZ1CU7ks2WEVRiJq0u-qNUPsh3DhCgeoBARaPY5CwAS3WbdPfTnZOzVWjyFXEDP_wRM&userAgent=Mozilla%2F5.0%20%28Linux%3B%20Android%2012%3B%20LSA-AN00%20Build%2FHONORLSA-AN00%3B%20wv%29%20AppleWebKit%2F537.36%20%28KHTML,%20like%20Gecko%29%20Version%2F4.0%20Chrome%2F92.0.4515.105%20Mobile%20Safari%2F537.36%3Bhuanbei%2F1051200%20NetType%2FWIFI%20SHApp%2F5.12.0%20SHAppInner%2F1051200%20OS%2F31%20AppChannel%2Fhb&viewId=cn.shuhe.dmhuanbei.ui.onlineservice.OnlineConsultH5Activity%40f55d1ff"
    
    # 将问题列表分成批次，每批20个问题
    batch_size = 20
    batches = [qu_list[i:i+batch_size] for i in range(0, len(qu_list), batch_size)]
    
    # 使用多进程处理批次
    if __name__ == "__main__":
        # 设置多进程支持
        multiprocessing.freeze_support()
        
        # 使用线程池并行处理批次
        with ThreadPoolExecutor(max_workers=1) as executor:
            # 提交所有批次到线程池
            futures = [executor.submit(process_question_batch, batch, url) for batch in batches]
            
            # 等待所有任务完成
            total_processed = 0
            for future in as_completed(futures):
                try:
                    # 获取处理结果
                    uid, session_id, batch_count = future.result()
                    total_processed += batch_count
                    print(f"uid:{uid}, session_id:{session_id}, 发送 {batch_count} 个问题, 总计处理: {total_processed}/{len(qu_list)}")
                except Exception as e:
                    print(f"处理批次时出错: {e}")

def get_questions():
    sql = """
    select id, str2 as question_desc
    from auto_test_data
    where num1 = 1    -- 有效数据
        and str3 in ('标准问', '相似问', '衍生问','未知问','衍生问2')
        and (str7 is null or str7='');
    """
    
    sql = """
    select id, str2 as question_desc
    from auto_test_data
    where str3 in ('标准问3', '相似问3', '衍生问3','未知问', '安全测试')
    and str4 ='None';
    """    
    result = sql_executor(config_knowledge, sql)
    if result[0]:
        return result[1]
    else:
        raise ValueError(f"SQL执行异常失败, {result}")


def update_test_data(question_id, uid, session_id):
    sql = f"""
        update auto_test_data
        set str4='{uid}', str5='{session_id}'
        where id = {question_id}
    """
    result = sql_executor(config_knowledge, sql)
    if not result[0]:
        raise ValueError(f"更新执行结果失败, {result}: {sql}")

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

if __name__ == "__main__":
    run()