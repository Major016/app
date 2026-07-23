# coding=utf-8
import json
import logging
import os
import time
import uuid
import statistics
import sys
from collections import Counter
from typing import List, NamedTuple
import concurrent.futures

import pandas as pd
import pymysql
from aiflow import AiFlowExecutor, GraphRunParams
from aiflow.constants import TriggerType

# --- 基本配置 ---

# 配置日志记录 (简化压测过程中的日志输出)
logging.basicConfig(
    level=logging.WARNING,
    format='%(asctime)s - %(levelname)s - %(message)s'
)
# 提高 aiflow 及其依赖库的日志级别，以屏蔽 DEBUG 和 INFO 日志
logging.getLogger("aiflow").setLevel(logging.WARNING)
logging.getLogger("cjjai").setLevel(logging.WARNING)
logging.getLogger("urllib3").setLevel(logging.WARNING)


DB_CONFIG = {
    'host': 'cjjcrm.db.ali-bj-sit01.shuheo.net',
    'user': 'sit_user_05672c7',
    'password': 'sit_user_05672c7_9fdcda',
    'port': 3306,
    'database': 'copilot',
    # 'cursorclass': pymysql.cursors.DictCursor  # 设置游标以返回字典格式的结果
}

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
                select input_data from copilot.ai_script_recommendation_log
                where source='postLoan' and created_at > CURDATE() 
                LIMIT {DEFAULT_TOTAL_REQUESTS};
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


# --- 压测配置 ---

# AiFlow 模型测试配置
AIFLOW_CONFIG = {
    # "workflowId": "0500a4352d3c4c7f823997c253df290f",
    "workflowId": "25b65c76c7054f9785f303bc92d0c0b6",
}

# 测试负载配置（默认值，可通过命令行参数覆盖）
DEFAULT_CONCURRENCY_LEVEL = 25
DEFAULT_TOTAL_REQUESTS = 1000

# 超时配置
IO_TIMEOUT = 30.0  # 单个任务从请求到结束的总超时 (3分钟)

# 测试语料库：从数据库中读取
TEXT_CORPUS_FILE = os.path.join(os.path.dirname(__file__), "aiflow_corpus.csv")
TEXT_CORPUS = fetch_test_data()


MAX_CORPUS_SIZE = len(TEXT_CORPUS)
TIME_STAMP = time.strftime("%Y%m%d_%H%M%S")

# 结果保存配置
OUTPUT_DIR = os.path.join(os.path.dirname(__file__), "ai_play_results")
if not os.path.exists(OUTPUT_DIR):
    os.makedirs(OUTPUT_DIR)

# 定义测试结果的数据结构
TestResult = NamedTuple("TestResult", [
    ("success", bool),
    ("total_latency", float),
    ("input_length", float),
    ("output_length", float),
    ("error_message", str)
])


# ======================================================================
# 1. AiFlow压测任务模块
# ======================================================================

def run_single_aiflow_task(task_id: int, executor: AiFlowExecutor, text: str) -> TestResult:
    """
    执行单次AiFlow请求并返回结果。
    这是一个同步函数，将被线程池并发调用。
    """
    t_start_request = time.perf_counter()
    try:
        params = GraphRunParams(
            workflowId=AIFLOW_CONFIG["workflowId"],
            workflowInputs={"user_input": text},
            triggerType=TriggerType.API,
        )

        results = executor.invoke(params)

        output_found = False
        output = ""
        for result in results:
            if result and hasattr(result, 'type_') and result.type_ == 'variables' and getattr(result,
                                                                                               'variables') is not None:
                output = getattr(result, 'variables') # .get('output', 'N/A')
                # print(output)
                output_found = True
                break

        if not output_found:
            raise ValueError(f"执行未返回有效结果: {results}")

        t_end_request = time.perf_counter()
        total_latency = t_end_request - t_start_request
        input_length = len(text)
        output_length = len(str(output))

        print(f"[Task {task_id}] 成功, 耗时: {total_latency:.2f}s, 输入长度: {input_length}, 输出长度: {output_length}")
        return TestResult(True, total_latency, input_length, output_length, output)
    except Exception as e:
        # error_message = f"Task {task_id} 失败: {type(e).__name__} - {e} - {text}"
        error_message = f"Task {task_id} 失败: {type(e).__name__} - {e}"
        print(error_message)
        return TestResult(False, -1, len(text), -1, error_message)


# ======================================================================
# 2. 统计分析功能 (已改造)
# ======================================================================

def print_statistics(results: List[TestResult], concurrency_level: int, total_time: float, qps: float, timeout: float):
    """对测试结果进行统计, 打印到控制台并保存到文件"""
    report_lines = []
    successful_results = [r for r in results if r.success]
    total_requests = len(results)
    success_count = len(successful_results)

    if total_requests == 0:
        no_requests_message = "\n--- 未执行任何请求 ---"
        print(no_requests_message)
        return

    success_rate = (success_count / total_requests) * 100 if total_requests > 0 else 0

    report_lines.append("=" * 100)
    report_lines.append(" " * 50 + "AiFlow 并发性能测试统计报告")
    report_lines.append("=" * 100)
    report_lines.append(f"所有 {total_requests} 个任务已在 {total_time:.2f} 秒内完成。")
    report_lines.append(f"任务超时: {timeout}")
    report_lines.append(f"吞吐率(QPS): {qps:.2f}")
    report_lines.append(f"并发数： {concurrency_level}")
    report_lines.append(f"总请求数: {total_requests}")
    report_lines.append(f"成功请求数: {success_count}")
    report_lines.append(f"成功率: {success_rate:.2f}%")
    report_lines.append("-" * 100)

    errors = [r.error_message for r in results if not r.success]
    if errors:
        error_causes = Counter([e.split(":", 1)[1].strip() if ":" in e else e for e in errors])
        report_lines.append("\n错误类型统计:")
        for error, count in sorted(error_causes.items(), key=lambda item: item[1], reverse=True):
            report_lines.append(f"- {count}次: {error}")
        report_lines.append("-" * 100)

    if not successful_results:
        report_lines.append("所有请求均失败，无性能数据可统计。")
        report_lines.append("=" * 100)
    else:
        latencies = [r.total_latency for r in successful_results]
        input_lengths = [r.input_length for r in successful_results if r.input_length != -1]
        output_lengths = [r.output_length for r in successful_results if r.output_length != -1]

        report_lines.append(
            "指标              |   平均值   |   中位数   |    P90     |    P95     |    P99     |   最小值   |   最大值   ")
        report_lines.append("-" * 100)

        def format_stats(data: List[float]) -> str:
            if not data: return " " * 72
            sorted_data = sorted(data)
            p90 = sorted_data[min(int(len(sorted_data) * 0.9), len(sorted_data) - 1)]
            p95 = sorted_data[min(int(len(sorted_data) * 0.95), len(sorted_data) - 1)]
            p99 = sorted_data[min(int(len(sorted_data) * 0.99), len(sorted_data) - 1)]
            return (f"{statistics.mean(data):^12.4f}|"
                    f"{statistics.median(data):^12.4f}|"
                    f"{p90:^12.4f}|"
                    f"{p95:^12.4f}|"
                    f"{p99:^12.4f}|"
                    f"{min(data):^12.4f}|"
                    f"{max(data):^12.4f}")

        if input_lengths:
            report_lines.append(f"输入长度 (Input Length) | {format_stats(input_lengths)}")
        if output_lengths:
            report_lines.append(f"输出长度 (Output Length) | {format_stats(output_lengths)}")
        if latencies:
            report_lines.append(f"响应时间 (Response Time, s) | {format_stats(latencies)}")
        report_lines.append("=" * 100)

    final_report = "\n".join(report_lines)
    print("\n" + final_report)

    try:
        report_file = os.path.join(OUTPUT_DIR, f"result_{TIME_STAMP}_并发{concurrency_level}.txt")
        with open(report_file, "w", encoding='utf-8') as f:
            f.write(final_report)
        print(f"\n统计报告已同步保存至: {report_file}")
    except Exception as e:
        print(f"\n错误: 无法保存统计报告文件 - {e}")


# ======================================================================
# 3. 主执行逻辑 (已改造)
# ======================================================================

def parse_command_line_args():
    """解析命令行参数"""
    concurrency_level = DEFAULT_CONCURRENCY_LEVEL
    total_requests = DEFAULT_TOTAL_REQUESTS
    if len(sys.argv) > 1:
        try:
            concurrency_level = int(sys.argv[1])
        except (ValueError, IndexError):
            print(f"警告: 并发数参数无效，使用默认值 {DEFAULT_CONCURRENCY_LEVEL}")
    if len(sys.argv) > 2:
        try:
            total_requests = int(sys.argv[2])
        except (ValueError, IndexError):
            print(f"警告: 请求总数参数无效，将使用所有语料 ({MAX_CORPUS_SIZE}条)")
            total_requests = MAX_CORPUS_SIZE
    total_requests = min(total_requests, MAX_CORPUS_SIZE)
    return concurrency_level, total_requests


def main():
    """主函数，负责调度并发任务并收集结果"""
    concurrency_level, total_requests = parse_command_line_args()

    print(f"开始进行 AiFlow 并发测试...")
    print(f"并发数: {concurrency_level}, 总请求数: {total_requests}")
    print(f"任务超时: {IO_TIMEOUT}s")
    print(f"使用参数说明: python {os.path.basename(__file__)} [并发数] [请求总数]")

    os.environ['VAULT_ADDR'] = 'ali-bj-sit'
    os.environ['caijiajia.invoke.configservice.url'] = 'http://configservice.apps01.ali-bj-sit03.shuheo.net:80/'
    # print("环境变量已设置。")

    target_host = "shuheo.net"
    os.environ['NO_PROXY'] = os.environ.get('NO_PROXY', '') + ',' + target_host

    try:
        aiflow_executor = AiFlowExecutor()
    except Exception as e:
        print(f"\n错误: 初始化 AiFlowExecutor 失败 - {e}")
        return

    all_results = []
    start_time = time.time()

    with concurrent.futures.ThreadPoolExecutor(max_workers=concurrency_level) as pool:
        future_to_task_id = {
            # pool.submit(run_single_aiflow_task, i + 1, aiflow_executor, text_item['asr文本'],
            #             text_item.get('relation_type', '本人')): i + 1
            # for i, text_item in enumerate(TEXT_CORPUS[:total_requests])
            pool.submit(run_single_aiflow_task, i + 1, aiflow_executor, text_item[0]): i + 1
            for i, text_item in enumerate(TEXT_CORPUS[:total_requests])
        }

        for future in concurrent.futures.as_completed(future_to_task_id):
            task_id = future_to_task_id[future]
            try:
                result = future.result(timeout=IO_TIMEOUT)
                all_results.append(result)
            except concurrent.futures.TimeoutError:
                error_message = f"Task {task_id} 失败: 超时 (>{IO_TIMEOUT}s)"
                print(error_message)
                all_results.append(TestResult(False, -1, -1, -1, error_message))
            except Exception as exc:
                error_message = f'Task {task_id} 产生未捕获异常: {exc}'
                print(error_message)
                all_results.append(TestResult(False, -1, -1, -1, error_message))

    end_time = time.time()

    # --- 结果保存与统计 ---
    result_file_csv = os.path.join(OUTPUT_DIR, f"detail_{TIME_STAMP}_并发{concurrency_level}.csv")
    with open(result_file_csv, "w", encoding='utf-8') as f:
        f.write(f"Concurrency: {concurrency_level}, Total Requests: {total_requests}\n")
        f.write("Success,TotalLatency,InputLength,OutputLength,ErrorMessage\n")
        for r in all_results:
            error_msg_cleaned = f'"{r.error_message}"'.replace('\n', ' ') if r.error_message else ""
            f.write(f"{r.success},{r.total_latency},{r.input_length},{r.output_length},{error_msg_cleaned}\n")
    print(f"\n详细测试结果已保存至: {result_file_csv}")

    total_time = end_time - start_time
    qps = len(all_results) / total_time if total_time > 0 else 0

    # 调用集成了打印和文件保存功能的新函数
    print_statistics(all_results, concurrency_level, total_time, qps, IO_TIMEOUT)




if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        print("\n测试被用户中断。")
