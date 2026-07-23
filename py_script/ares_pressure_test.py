import asyncio
import time
from typing import Dict, Any
import aiohttp

# --- 用户配置区 ---
# 您可以在这里修改压测参数

# 1. 要压测的URL (从cURL命令中提取)
URL = 'http://moka.dmz.sit.caijj.net/aresui/ares/api/constantconfig/query'

# 2. URL查询参数 (paramName已为您解码，更易读)
PARAMS = {
    'r_i': '4a7b4bda-840a-4381-aa5f-eaeae551345f',
    't_a': '0a579ec1-8417-4ec8-9cba-82ba0c1ee574',
    'p_u': '3c37be69-ac32-4c38-bd5a-20c409831aa9',
    'paramName': '滨海',  # '%E6%BB%A8%E6%B5%B7' 解码后的值
    'page': '0',
    'size': '20',
    'pageNum': '0',
    'pageSize': '20'
}

# 3. HTTP Headers
HEADERS = {
    'Accept': 'application/json',
    'Accept-Language': 'zh-CN,zh;q=0.9,en;q=0.8,en-GB;q=0.7,en-US;q=0.6',
    'Proxy-Connection': 'keep-alive',
    'Referer': 'http://moka.dmz.sit.caijj.net/aresui/system-manage/constant-manage',
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 Edg/141.0.0.0',
    'X-UUID': 'f3f5d575-c662-4d86-97a4-541ba7a191f1',
    'X-UserToken': '344d0438-166b-46ad-b8a7-b1b3d3a4d1c6'
}

# 4. Cookies
COOKIES = {
    'ARES_USER_ID': '1161'
}

# 5. 压测配置
MAX_CONCURRENCY = 1000  # <--- 在这里修改最大并发数
TOTAL_REQUESTS = 600000  # <--- 在这里修改总请求数


# --- 脚本核心代码 (一般无需修改) ---

class Stats:
    """用于存储和统计压测结果的类"""

    def __init__(self):
        self.requests_sent = 0
        self.success_count = 0
        self.failure_count = 0


async def single_request(session: aiohttp.ClientSession, stats: Stats):
    """
    执行单次HTTP请求并更新统计数据
    """
    try:
        # aiohttp会自动处理URL参数编码
        async with session.get(URL, params=PARAMS, timeout=30) as response:
            # 确保读取响应体，这样连接才能被正确释放
            await response.read()
            # 检查HTTP状态码
            # if 200 <= response.status < 300:
            if response.status == 200:
                stats.success_count += 1
            else:
                stats.failure_count += 1
                # 可以在这里打印失败的状态码以供调试
                print(f"Request failed with status: {response.status}")
    except Exception as e:
        stats.failure_count += 1
        # 可以在这里打印异常信息以供调试
        # print(f"An error occurred: {e}")


async def worker(session: aiohttp.ClientSession, stats: Stats):
    """
    一个并发工作单元，会不断发送请求直到达到总请求数
    """
    while stats.requests_sent < TOTAL_REQUESTS:
        stats.requests_sent += 1
        # 在总请求数可能不是并发数整数倍的情况下，避免超发
        if stats.requests_sent > TOTAL_REQUESTS:
            stats.requests_sent -= 1  # 回滚计数
            break
        await single_request(session, stats)


async def main():
    """
    主函数，用于设置和启动压测
    """
    start_time = time.strftime("%Y-%m-%d %H:%M:%S", time.localtime(time.time()))
    print("--- 压测开始 ---")
    print(f"开始时间:     {start_time}")
    print(f"最大并发数:   {MAX_CONCURRENCY}")
    print(f"总请求数:     {TOTAL_REQUESTS}")
    print("-" * 20)

    stats = Stats()

    # 创建TCPConnector以禁用SSL验证，对应curl的--insecure
    connector = aiohttp.TCPConnector(ssl=False)

    start_time = time.time()

    # 创建共享的ClientSession，传入headers, cookies, 和connector
    async with aiohttp.ClientSession(headers=HEADERS, cookies=COOKIES, connector=connector) as session:
        # 创建N个并发的工作任务
        tasks = [worker(session, stats) for _ in range(MAX_CONCURRENCY)]
        # 等待所有工作任务完成
        await asyncio.gather(*tasks)

    end_time = time.time()
    total_time = end_time - start_time

    # --- 结果统计与打印 ---
    actual_requests = stats.success_count + stats.failure_count
    qps = actual_requests / total_time if total_time > 0 else 0

    end_time = time.strftime("%Y-%m-%d %H:%M:%S", time.localtime(time.time()))
    print("\n--- 压测结束 ---")
    print(f"总耗时:           {total_time:.2f} 秒")
    print(f"总请求数:         {actual_requests}")
    print(f"成功请求数:       {stats.success_count}")
    print(f"失败请求数:       {stats.failure_count}")
    print(f"QPS (每秒请求数): {qps:.2f}")
    print(f"结束时间:         {end_time}")
    print("-" * 20)


if __name__ == "__main__":
    # 在Windows上运行asyncio可能需要此策略
    asyncio.set_event_loop_policy(asyncio.WindowsSelectorEventLoopPolicy())
    asyncio.run(main())
