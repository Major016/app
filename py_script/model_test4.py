from playwright.sync_api import Playwright, sync_playwright, expect
import pymysql
import time

config_knowledge = {
    'host': 'cjjperftest.db.ali-bj-sit01.shuheo.net',
    'user': 'sit_mayongzhi',
    'password': 'sit_user_6643db8_923c83',
    'port': 3306,
    'database': 'knowledge'
}
def run(playwright: Playwright) -> None:
    # 获取测试数据
    qu_list = get_questions()

    # 初始化浏览器
    url = "https://chatbot.sit.lattebank.com/custom/web?uid=8efa1f40-0e48-43e1-8ddf-212460054ad4&channel=huanbeiAPP&correlationId=054d5ab2-2d02-4c40-8494-e70c5c19ba70&d_b=HONOR&d_m=LSA-AN00&d_v=12&data=&enterId=5&enterPageId=tabP&extendedData=%7B%22skillGroup%22%3A%222%22,%22turnHumanReason%22%3A%22clc_usr_com_usr_grp_cus_opr_usr%22,%22overflow%22%3A%223,4%22,%22data%22%3A%22%22,%22requestId%22%3A%2277974496-1792-4c00-8baf-7e366e1ecf39%22,%22turnHumanFlag%22%3A%221%22,%22turnHumanPriority%22%3A%2210%22,%22scene%22%3A%22direct%22%7D&moduleName=%E6%88%91&navHeight=150&nonce=58e71110-32b0-4d32-a955-7b9bf592fc97&o_v=5.12.0&p_c=4F6CF452785E0C7CFEA7EB55615D8070&p_i=1051200&p_l=&p_m=%E5%8D%8E%E4%B8%BA%E5%BA%94%E7%94%A8%E5%B8%82%E5%9C%BA&p_o=a&p_p=1&p_t=B_2wz6ByfZ1CU7ks2WEVRiJq0u-qNUPsh3DhCgeoBARaPY5CwAS3WbdPfTnZOzVWjyFXEDP_wRM&pageId=onlineConsult_H5_mainContainer&previousViewId=cn.shuhe.dmhuanbei.ui.onlineservice.OnlineConsultGatewayActivity%40501f2b3&r_c=hb&r_e=hb&r_i=78effc91-ba15-417e-a01b-d4741e01452a.M&s_h=2316&s_w=1080&scene=direct&statusBarHeight=84&token=B_2wz6ByfZ1CU7ks2WEVRiJq0u-qNUPsh3DhCgeoBARaPY5CwAS3WbdPfTnZOzVWjyFXEDP_wRM&userAgent=Mozilla%2F5.0%20%28Linux%3B%20Android%2012%3B%20LSA-AN00%20Build%2FHONORLSA-AN00%3B%20wv%29%20AppleWebKit%2F537.36%20%28KHTML,%20like%20Gecko%29%20Version%2F4.0%20Chrome%2F92.0.4515.105%20Mobile%20Safari%2F537.36%3Bhuanbei%2F1051200%20NetType%2FWIFI%20SHApp%2F5.12.0%20SHAppInner%2F1051200%20OS%2F31%20AppChannel%2Fhb&viewId=cn.shuhe.dmhuanbei.ui.onlineservice.OnlineConsultH5Activity%40f55d1ff"
    browser = playwright.chromium.launch(headless=False, args=['--start-maximized', '--disable-web-security'], slow_mo=100)
    context = browser.new_context(no_viewport=True)
    page = context.new_page()
    page.goto(url)
    time.sleep(5)

    # 每满20条后关闭当前浏览器并重启
    count = 0
    batch_size = 20
    for idx, qu in enumerate(qu_list):
        if idx % batch_size == 0:
            if idx > 0:
                page.close()
                browser = playwright.chromium.launch(headless=False, args=['--start-maximized', '--disable-web-security'], slow_mo=100)
                context = browser.new_context(no_viewport=True)
                page = context.new_page()
                page.goto(url)
                time.sleep(5)
        # 发送问题
        question_id = qu['id']
        question_desc = qu['问题']
        page.locator('//*[starts-with(@id, "text-elem")]').click()
        page.locator('//*[starts-with(@id, "text-elem")]').fill(question_desc)
        page.keyboard.press("Enter")
        time.sleep(1)
        # 更新测试数据执行状态
        update_test_data(question_id)

    # 最后关闭浏览器
    page.close()

def get_questions():
    sql = """
    select id, str1 as '知识点id', str2 as '问题', str3 as '问题类型'
    from auto_test_data
    where `int1` = 1    -- 有效数据
        -- and `int2` <= 20  -- 衍生问id
        and `int3` = 0    -- 未执行
        and str3 in ('标准问', '相似问', '衍生问')
        and id mod 3 = 2
    """
    result = sql_executor(config_knowledge, sql)
    if result[0]:
        return result[1]
    else:
        raise ValueError(f"SQL执行异常失败, {result}")


def update_test_data(question_id):
    sql = f"""
        update auto_test_data
        set `int3` = 1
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
    with sync_playwright() as playwright:
        run(playwright)