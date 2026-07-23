# 文件名: run_playwright_test_fixed_v2.py
import multiprocessing
from concurrent.futures import ProcessPoolExecutor, as_completed
from playwright.sync_api import sync_playwright
import pymysql
import pymysql.cursors
import time

# --- 数据库配置 ---
config_knowledge = {
    'host': 'cjjperftest.db.ali-bj-sit01.shuheo.net',
    'user': 'sit_mayongzhi',
    'password': 'sit_user_6643db8_923c83',
    'port': 3306,
    'database': 'knowledge',
    'charset': 'utf8mb4',
    'cursorclass': pymysql.cursors.DictCursor
}

# --- 核心处理函数 ---
def process_question_batch(batch_questions, url):
    """
    [已修正API调用] 处理一批问题的函数，在独立的进程中运行。
    使用 page.expect_response 实现对关键API的可靠等待。
    """
    with sync_playwright() as playwright:
        # 在Windows上，有时默认的 slow_mo 会有奇怪的行为，可以尝试去掉或调整
        browser = playwright.chromium.launch(headless=False, args=['--start-maximized', '--disable-web-security'])
        context = browser.new_context(no_viewport=True)
        page = context.new_page()

        uid = None
        session_id = None
        
        try:
            print(f"进程 {multiprocessing.current_process().pid}: 正在导航至页面...")
            page.goto(url, wait_until="domcontentloaded") # 等待DOM加载完成即可开始监听

            print(f"进程 {multiprocessing.current_process().pid}: 正在等待会话创建API的响应...")
            try:
                # ★★★ 核心修正：使用 page.expect_response ★★★
                # with 语句确保了即使超时，上下文也能被正确处理
                with page.expect_response(
                    lambda res: "chatCustomer/createRobotSession" in res.url,
                    timeout=30000 # 等待30秒
                ) as response_info:
                    response = response_info.value
                    data = response.json().get('data', {})
                    session_id = data.get('sessionId')
                    uid = data.get('customerNo')
                
                if not session_id or not uid:
                    raise ValueError(f"API响应中缺少关键会话信息")
                print(f"进程 {multiprocessing.current_process().pid}: 成功捕获到会话信息。")

            except Exception as e:
                print(f"进程 {multiprocessing.current_process().pid}: 严重警告 - 等待会话API超时或失败: {e}")
            
            # 等待输入框出现
            input_box = page.locator('//*[starts-with(@id, "text-elem")]')
            input_box.wait_for(timeout=10000)

            for qu in batch_questions:
                question_id = qu['id']
                question_desc = qu['question_desc']
                try:
                    input_box.fill(question_desc)
                    input_box.press("Enter")
                    page.wait_for_timeout(2000)
                    update_test_data(question_id, uid, session_id)
                except Exception as e:
                    print(f"进程 {multiprocessing.current_process().pid}: 处理问题ID {question_id} 时出错: {e}")
                    continue
        
        except Exception as e:
            print(f"进程 {multiprocessing.current_process().pid}: 执行批次时发生严重错误: {e}")
        finally:
            print(f"进程 {multiprocessing.current_process().pid}: 正在关闭浏览器...")
            # 增加try-except块，防止关闭时出错导致进程卡住
            try:
                page.close()
                context.close()
                browser.close()
            except Exception as close_err:
                print(f"进程 {multiprocessing.current_process().pid}: 关闭浏览器时发生错误: {close_err}")

        return uid, session_id, len(batch_questions)

def sql_executor(sql, params=None):
    """
    [已重构] 一个简化的SQL执行器，支持参数化查询以防止SQL注入。
    :param sql: 要执行的SQL语句，使用 %s 作为占位符。
    :param params: 一个元组，包含要替换到占位符中的值。
    :return: (is_success, result_or_error_message)
    """
    try:
        # 每次都建立新连接，这在多进程环境中是必须的，可以避免连接状态混乱
        with pymysql.connect(**config_knowledge) as connection:
            with connection.cursor() as cursor:
                # 执行SQL，将参数元组传递给 execute 方法
                cursor.execute(sql, params)
                
                # 判断SQL语句类型
                if sql.strip().upper().startswith('SELECT'):
                    result = cursor.fetchall()
                    return True, result
                else:
                    # 对于 UPDATE, INSERT, DELETE 等操作，需要提交事务
                    connection.commit()
                    return True, ''
    except Exception as e:
        # 返回False及错误信息
        return False, str(e)

def get_questions():
    # 使用参数化查询，即使这里没有参数，也是一个好习惯
    sql = """
    SELECT id, str2 AS question_desc
    FROM auto_test_data
    WHERE str3 IN (%s, %s, %s, %s, %s)
    and ext2 in('数禾未命中','No record')
    order by id desc;
    """
    params = ('标准问3', '相似问3', '衍生问3','未知问', '安全测试')
    
    is_success, result = sql_executor(sql, params)
    if is_success:
        return result
    else:
        raise ValueError(f"获取测试数据失败: {result}")

def update_test_data(question_id, uid, session_id):
    """
    [已修正] 使用参数化查询来安全地更新数据。
    """
    # SQL语句使用 %s 作为占位符
    sql = """
        UPDATE auto_test_data
        SET str4=%s, str5=%s
        WHERE id = %s
    """
    # 将要插入的值放在一个元组中
    # 如果uid或session_id是None，它会被pymysql正确地处理为数据库中的NULL
    params = (uid, session_id, question_id)
    
    is_success, result = sql_executor(sql, params)
    if not is_success:
        # 在多进程/多线程环境中，打印错误而不是抛出异常可能更稳妥
        print(f"更新数据失败 (question_id={question_id}): {result}")


# --- 主运行函数 ---
def run_main():
    """主函数，负责编排整个测试流程。"""
    qu_list = get_questions()
    if not qu_list:
        print("没有需要测试的问题，程序退出。")
        return
        
    print(f"待发送问题总数: {len(qu_list)}")
    
    url = "https://chatbot.sit.lattebank.com/custom/web?uid=8efa1f40-0e48-43e1-8ddf-212460054ad4&channel=huanbeiAPP&correlationId=054d5ab2-2d02-4c40-8494-e70c5c19ba70&d_b=HONOR&d_m=LSA-AN00&d_v=12&data=&enterId=5&enterPageId=tabP&extendedData=%7B%22skillGroup%22%3A%222%22,%22turnHumanReason%22%3A%22clc_usr_com_usr_grp_cus_opr_usr%22,%22overflow%22%3A%223,4%22,%22data%22%3A%22%22,%22requestId%22%3A%2277974496-1792-4c00-8baf-7e366e1ecf39%22,%22turnHumanFlag%22%3A%221%22,%22turnHumanPriority%22%3A%2210%22,%22scene%22%3A%22direct%22%7D&moduleName=%E6%88%91&navHeight=150&nonce=58e71110-32b0-4d32-a955-7b9bf592fc97&o_v=5.12.0&p_c=4F6CF452785E0C7CFEA7EB55615D8070&p_i=1051200&p_l=&p_m=%E5%8D%8E%E4%B8%BA%E5%BA%94%E7%94%A8%E5%B8%82%E5%9C%BA&p_o=a&p_p=1&p_t=B_2wz6ByfZ1CU7ks2WEVRiJq0u-qNUPsh3DhCgeoBARaPY5CwAS3WbdPfTnZOzVWjyFXEDP_wRM&pageId=onlineConsult_H5_mainContainer&previousViewId=cn.shuhe.dmhuanbei.ui.onlineservice.OnlineConsultGatewayActivity%40501f2b3&r_c=hb&r_e=hb&r_i=78effc91-ba15-417e-a01b-d4741e01452a.M&s_h=2316&s_w=1080&scene=direct&statusBarHeight=84&token=B_2wz6ByfZ1CU7ks2WEVRiJq0u-qNUPsh3DhCgeoBARaPY5CwAS3WbdPfTnZOzVWjyFXEDP_wRM&userAgent=Mozilla%2F5.0%20%28Linux%3B%20Android%2012%3B%20LSA-AN00%20Build%2FHONORLSA-AN00%3B%20wv%29%20AppleWebKit%2F537.36%20%28KHTML,%20like%20Gecko%29%20Version%2F4.0%20Chrome%2F92.0.4515.105%20Mobile%20Safari%2F537.36%3Bhuanbei%2F1051200%20NetType%2FWIFI%20SHApp%2F5.12.0%20OS%2F31%20AppChannel%2Fhb&viewId=cn.shuhe.dmhuanbei.ui.onlineservice.OnlineConsultH5Activity%40f55d1ff"
    
    batch_size = 20
    batches = [qu_list[i:i + batch_size] for i in range(0, len(qu_list), batch_size)]
    
    # 根据CPU核心数来设置工作进程数，避免过多
    max_workers = min(multiprocessing.cpu_count(), 3) # 最多用3个核心
    print(f"将使用 {max_workers} 个并行进程...")
    
    with ProcessPoolExecutor(max_workers=max_workers) as executor:
        futures = {executor.submit(process_question_batch, batch, url): batch for batch in batches}
        
        total_processed = 0
        for future in as_completed(futures):
            try:
                uid, session_id, batch_count = future.result()
                total_processed += batch_count
                print(f"批次处理完成: uid={uid}, session_id={session_id}, 本批发送 {batch_count} 个问题。总计处理: {total_processed}/{len(qu_list)}")
            except Exception as e:
                print(f"一个批次执行失败: {e}")

# --- 脚本入口 ---
if __name__ == "__main__":
    multiprocessing.freeze_support()
    run_main()