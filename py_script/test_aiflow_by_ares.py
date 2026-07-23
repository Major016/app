import pymysql
import asyncio
import aiohttp
import json
import csv
from datetime import datetime

# --- 全局参数配置 ---

# (1) MySQL 数据库连接信息
DB_CONFIG = {
    'host': 'cjjloan.db.ali-bj-sit01.shuheo.net',
    'user': 'shuhe_testin_dept',
    'password': 'sit_user_d1146cc_73dfbc',
    'port': 3306,
    'database': 'ares',
    'cursorclass': pymysql.cursors.DictCursor  # 设置游标以返回字典格式的结果
}

# (2) 从数据库获取的记录总数
TOTAL_REQUESTS = 3000

# (3) 协程并发控制
CONCURRENCY_LEVEL = 10

# (4) 接口请求相关配置
API_URL = "http://moka.dmz.sit.caijj.net/registryopr/mqplus/amqp/v2/sendMsg"
API_HEADERS = {
    "X-TOKEN": "48a70c86-6249-44c6-bbc7-b8472e15c2b4",
    "Content-Type": "application/json"
}

# (5) 日志输出文件名
OUTPUT_CSV_FILE = 'test_aiflow_by_ares_log.csv'


def fetch_test_data() -> list:
    """
    连接到MySQL数据库并根据SQL查询获取测试数据。
    """
    print("正在连接数据库并获取测试数据...")
    try:
        connection = pymysql.connect(**DB_CONFIG)
        with connection.cursor() as cursor:
            # (2) 从数据库中获取测试数据
            sql = f"""
                SELECT call_id, tel_service 
                FROM plc_call_record  
                WHERE phone IS NOT NULL 
                AND record_file_url IS NOT NULL 
                AND record_file_url != ''  
                AND call_id not in(select call_id from plc_ai_auto_record)
                ORDER BY id DESC 
                LIMIT {TOTAL_REQUESTS};
            """
            cursor.execute(sql)
            results = cursor.fetchall()
            print(f"成功从数据库获取 {len(results)} 条测试数据。")
            return results
    except pymysql.MySQLError as e:
        print(f"数据库操作失败: {e}")
        return []
    finally:
        if 'connection' in locals() and connection.open:
            connection.close()
            print("数据库连接已关闭。")


async def send_request(session, semaphore, record, success_log):
    """
    单个协程任务，用于发送API请求并记录结果。

    Args:
        session (aiohttp.ClientSession): aiohttp会话对象.
        semaphore (asyncio.Semaphore): 用于控制并发的信号量.
        record (dict): 从数据库查询出的单条记录 (e.g., {'call_id': '...', 'tel_service': '...'}).
        success_log (list): 用于存储成功请求日志的列表.
    """
    async with semaphore:  # 等待信号量，控制并发
        call_id = record.get('call_id')
        tel_service = record.get('tel_service')

        # 构造请求报文
        payload = {
            "isAdmin": True,
            "sendType": "Queue",
            "msgList": [
                {
                    "payload": json.dumps({
                        "qualitySourceKey": call_id,
                        "source": tel_service
                    })
                }
            ],
            "queue": "aresjob.queue.asr.completed"
        }

        request_time = datetime.now()
        print(f"[{request_time.strftime('%H:%M:%S.%f')}] 正在发送 call_id: {call_id} 的请求...")

        try:
            async with session.post(API_URL, headers=API_HEADERS, json=payload, timeout=30) as response:
                if 200 <= response.status < 300:
                    print(f"✅ 请求成功: call_id={call_id}, 状态码={response.status}")
                    # 请求成功后，将日志信息添加到列表中
                    success_log.append({
                        'call_id': call_id,
                        'tel_service': tel_service,
                        'request_time': request_time.strftime('%Y-%m-%d %H:%M:%S')
                    })
                else:
                    response_text = await response.text()
                    print(f"❌ 请求失败: call_id={call_id}, 状态码={response.status}, 响应={response_text[:200]}")
        except asyncio.TimeoutError:
            print(f"❌ 请求超时: call_id={call_id}")
        except aiohttp.ClientError as e:
            print(f"❌ 请求连接错误: call_id={call_id}, 错误={e}")
        except Exception as e:
            print(f"❌ 未知错误: call_id={call_id}, 错误={e}")


def write_log_to_csv(log_data):
    """
    将记录的成功日志写入到CSV文件中。
    """
    if not log_data:
        print("没有成功的请求可供记录。")
        return

    print(f"\n正在将 {len(log_data)} 条成功日志写入到文件 {OUTPUT_CSV_FILE} ...")
    headers = ['call_id', 'tel_service', 'request_time']
    try:
        with open(OUTPUT_CSV_FILE, 'w', newline='', encoding='utf-8') as csvfile:
            writer = csv.DictWriter(csvfile, fieldnames=headers)
            writer.writeheader()
            writer.writerows(log_data)
        print("CSV文件写入完成。")
    except IOError as e:
        print(f"写入CSV文件失败: {e}")


async def main():
    """
    主函数，协调整个流程。
    """
    # 1. 获取测试数据
    records = fetch_test_data()
    if not records:
        print("未获取到测试数据，程序退出。")
        return
    # print(records)

    # 2. 初始化并发控制器和日志记录器
    semaphore = asyncio.Semaphore(CONCURRENCY_LEVEL)
    success_log = []

    # 3. 创建aiohttp会话并并发执行任务
    async with aiohttp.ClientSession() as session:
        tasks = [send_request(session, semaphore, record, success_log) for record in records]
        await asyncio.gather(*tasks)

    # 4. 将成功日志写入CSV文件
    write_log_to_csv(success_log)


if __name__ == "__main__":
    start_time = datetime.now()
    print(f"--- 脚本开始于: {start_time.strftime('%Y-%m-%d %H:%M:%S')} ---")

    # 启动asyncio事件循环
    asyncio.run(main())

    end_time = datetime.now()
    print(f"--- 脚本结束于: {end_time.strftime('%Y-%m-%d %H:%M:%S')} ---")
    print(f"--- 总耗时: {end_time - start_time} ---")
