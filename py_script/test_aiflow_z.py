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
import asyncio  # [最终重构] 导入asyncio
import threading
from concurrent.futures import ThreadPoolExecutor, as_completed
from pydantic import ValidationError

import pandas as pd
from aiflow import AiFlowExecutor, GraphRunParams
from aiflow.constants import TriggerType

# --- 基本配置 ---
logging.basicConfig(level=logging.WARNING, format='%(asctime)s - %(levelname)s - %(message)s')
logging.getLogger("aiflow").setLevel(logging.WARNING)
logging.getLogger("cjjai").setLevel(logging.WARNING)
logging.getLogger("urllib3").setLevel(logging.WARNING)

# --- 压测配置 ---
AIFLOW_CONFIG = {"workflowId": "0500a4352d3c4c7f823997c253df290f"}
DEFAULT_CONCURRENCY_LEVEL = 200
DEFAULT_TOTAL_REQUESTS = 1400
IO_TIMEOUT = 180.0

# --- 语料库加载 ---
TEXT_CORPUS_FILE = os.path.join(os.path.dirname(__file__), "aiflow_corpus.csv")
TEXT_CORPUS = []
try:
    df = pd.read_csv(TEXT_CORPUS_FILE, dtype={'asr文本': str})
    original_count = len(df)
    df.dropna(subset=['asr文本'], inplace=True)
    df = df[df['asr文本'].str.strip() != '']
    filtered_count = len(df)
    TEXT_CORPUS = df.to_dict(orient='records')
    print(
        f"语料库 '{os.path.basename(TEXT_CORPUS_FILE)}' 加载: 共 {original_count} 条记录, 过滤空'asr文本'后剩余 {filtered_count} 条。")
except Exception:
    print(f"警告: 语料文件加载失败, 使用内置的默认语料。")
    TEXT_CORPUS = [{"asr文本": "C:已转至语音留言，你尝试联系的用户无法接听，请在提示音后录制留言录音完成后挂断即可。",
                    "relation_type": "本人"},
                   {"asr文本": "C:已转至语音留言，你尝试联系的用户无法接听，请在提示音后录制留言录音完成后挂断即可。",
                    "relation_type": "本人"}]

MAX_CORPUS_SIZE = len(TEXT_CORPUS)
TIME_STAMP = time.strftime("%Y%m%d_%H%M%S")

# --- 结果保存配置 ---
OUTPUT_DIR = os.path.join(os.path.dirname(__file__), "aiflow_results")
if not os.path.exists(OUTPUT_DIR):
    os.makedirs(OUTPUT_DIR)

TestResult = NamedTuple("TestResult",
                        [("success", bool), ("total_latency", float), ("input_length", float), ("output_length", float),
                         ("error_message", str)])

# thread_local = threading.local()
executor = AiFlowExecutor()


# ======================================================================
# 1. AiFlow压测任务模块 (同步函数，无需改动)
# ======================================================================
def run_single_aiflow_task(task_id: int, text: str, relation_type: str) -> TestResult:
    """这是一个标准的同步阻塞函数，将被asyncio在后台线程中执行"""
    t_start_request = time.perf_counter()
    # print(f"启动任务:{task_id}")
    try:
        # if not hasattr(thread_local, 'executor'):
        #     thread_local.executor = AiFlowExecutor()
        # executor = thread_local.executor
        # executor = AiFlowExecutor()
        params = GraphRunParams(
            workflowId=AIFLOW_CONFIG["workflowId"],
            workflowInputs={"user_input": text, "relation_type": relation_type},
            triggerType=TriggerType.API
        )
        results = executor.invoke(params)
        output_found = False
        output = ""
        for result in results:
            if result and hasattr(result, 'type_') and result.type_ == 'variables' and getattr(result,
                                                                                               'variables') is not None:
                output = getattr(result, 'variables').get('output', 'N/A')
                output_found = True
                break
        if not output_found:
            raise ValueError(f"执行未返回有效结果: {list(results)}")
        print(f"Task {task_id} 执行结果: {output}")
        
        t_end_request = time.perf_counter()
        total_latency = t_end_request - t_start_request
        input_length = len(text)
        output_length = len(str(output))
        print(f"[Task {task_id}] 成功, 耗时: {total_latency:.2f}s, 输入长度: {input_length}, 输出长度: {output_length}")
        return TestResult(True, total_latency, input_length, output_length, "")
    except ValidationError as e:
        error_message = f"Task {task_id} 失败 (响应数据验证失败): 服务端可能在高并发下返回了不完整或错误的数据。 {e}"
        print(error_message)
        return TestResult(False, -1, len(text), -1, f"ValidationError: Server response invalid under load.")
    except Exception as e:
        error_message = f"Task {task_id} 失败: {type(e).__name__} - {e}"
        print(error_message)
        # 在asyncio.gather中，异常会被捕获，我们需要返回一个标准的错误结果
        return TestResult(False, -1, len(text), -1, f"{type(e).__name__} - {e}")


# ======================================================================
# 2. 统计分析功能 (无变化)
# ======================================================================
def print_statistics(results: List, concurrency_level: int, total_time: float, qps: float, timeout: float, start_time_point: str, end_time_point: str):
    # (此函数内容无任何变化，此处省略以保持简洁)
    report_lines = []
    # 清理gather返回的异常对象
    all_results = []
    for r in results:
        if isinstance(r, TestResult):
            all_results.append(r)
        else:  # 如果是Exception对象
            all_results.append(TestResult(False, -1, -1, -1, str(r)))

    successful_results = [r for r in all_results if r.success]
    total_requests = len(all_results)
    success_count = len(successful_results)
    if total_requests == 0:
        print("\n--- 未执行任何请求 ---")
        return
    success_rate = (success_count / total_requests) * 100 if total_requests > 0 else 0
    report_lines.append("=" * 100);
    report_lines.append(" " * 40 + "AiFlow 并发性能测试统计报告 (Asyncio)");
    report_lines.append("=" * 100)
    report_lines.append(f"所有 {total_requests} 个任务已在 {total_time:.2f} 秒内完成。")
    report_lines.append(f"开始时间点: {start_time_point}")
    report_lines.append(f"结束时间点: {end_time_point}")
    report_lines.append(f"超时设置: {timeout}s");
    report_lines.append(f"吞吐率(QPS): {qps:.2f}");
    report_lines.append(f"并发数： {concurrency_level}")
    report_lines.append(f"总请求数: {total_requests}");
    report_lines.append(f"成功请求数: {success_count}");
    report_lines.append(f"成功率: {success_rate:.2f}%");
    report_lines.append("-" * 100)
    errors = [r.error_message for r in all_results if not r.success]
    if errors:
        error_causes = Counter([e.split(":", 1)[1].strip().split('\n')[0] if ":" in e else e for e in errors])
        report_lines.append("\n错误类型统计:");
        [report_lines.append(f"- {count}次: {error}") for error, count in
         sorted(error_causes.items(), key=lambda item: item[1], reverse=True)];
        report_lines.append("-" * 100)
    if not successful_results:
        report_lines.append("所有请求均失败，无性能数据可统计。");
        report_lines.append("=" * 100)
    else:
        latencies = [r.total_latency for r in successful_results];
        input_lengths = [r.input_length for r in successful_results if r.input_length != -1];
        output_lengths = [r.output_length for r in successful_results if r.output_length != -1]
        report_lines.append(
            "指标              |   平均值   |   中位数   |    P90     |    P95     |    P99     |   最小值   |   最大值   ");
        report_lines.append("-" * 100)

        def format_stats(data: List[float]) -> str:
            if not data: return " " * 72
            sorted_data = sorted(data);
            p90 = sorted_data[min(int(len(sorted_data) * 0.9), len(sorted_data) - 1)];
            p95 = sorted_data[min(int(len(sorted_data) * 0.95), len(sorted_data) - 1)];
            p99 = sorted_data[min(int(len(sorted_data) * 0.99), len(sorted_data) - 1)]
            return (
                f"{statistics.mean(data):^12.4f}|{statistics.median(data):^12.4f}|{p90:^12.4f}|{p95:^12.4f}|{p99:^12.4f}|{min(data):^12.4f}|{max(data):^12.4f}")

        if input_lengths: report_lines.append(f"输入长度 (Input Length) | {format_stats(input_lengths)}")
        if output_lengths: report_lines.append(f"输出长度 (Output Length) | {format_stats(output_lengths)}")
        if latencies: report_lines.append(f"响应时间 (Response Time, s) | {format_stats(latencies)}")
        report_lines.append("=" * 100)
    final_report = "\n".join(report_lines);
    print("\n" + final_report)
    try:
        report_file = os.path.join(OUTPUT_DIR, f"result_{TIME_STAMP}_并发{concurrency_level}_async.txt")
        with open(report_file, "w", encoding='utf-8') as f:
            f.write(final_report)
        print(f"\n统计报告已同步保存至: {report_file}")
    except Exception as e:
        print(f"\n错误: 无法保存统计报告文件 - {e}")


# ======================================================================
# 3. 主执行逻辑 (重构为async/await模式)
# ======================================================================

def parse_command_line_args():
    # (此函数无变化)
    concurrency_level = DEFAULT_CONCURRENCY_LEVEL;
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
            print(f"警告: 请求总数参数无效，将使用所有语料 ({MAX_CORPUS_SIZE}条)"); total_requests = MAX_CORPUS_SIZE
    total_requests = min(total_requests, MAX_CORPUS_SIZE)
    return concurrency_level, total_requests


# async def main():
#     """主函数，负责调度并发任务并收集结果"""
#     concurrency_level, total_requests = parse_command_line_args()
#     # [最终重构] asyncio的并发控制是通过同时运行的协程数量实现的
#     # Python 3.8+ 的默认ThreadPoolExecutor大小可能与CPU核心数有关，但asyncio.gather会一次性全提交
#     # 这里的concurrency_level更多是逻辑上的概念
#     start_time_point = time.strftime('%Y-%m-%d %H:%M:%S')
#     print(f"开始进行 AiFlow 并发测试 (Asyncio模式)...")
#     print(f"并发数 (逻辑): {concurrency_level}, 总请求数: {total_requests}")
#     print(f"任务超时 (逻辑): {IO_TIMEOUT}s")
#     print(f"使用参数说明: python {os.path.basename(__file__)} [并发数] [请求总数]")
#
#     os.environ['VAULT_ADDR'] = 'ali-bj-sit'
#     os.environ['caijiajia.invoke.configservice.url'] = 'http://configservice.apps01.ali-bj-sit03.shuheo.net:80/'
#     target_host = "shuheo.net"
#     os.environ['NO_PROXY'] = os.environ.get('NO_PROXY', '') + ',' + target_host
#
#     all_results = []
#     start_time = time.time()
#
#     # [最终重构] 创建所有异步任务
#     tasks = []
#     for i, text_item in enumerate(TEXT_CORPUS[:total_requests]):
#         # 使用 asyncio.to_thread 在事件循环的后台线程池中运行同步阻塞函数
#         task = asyncio.to_thread(
#             run_single_aiflow_task,
#             i + 1,
#             text_item['asr文本'],
#             text_item.get('relation_type', '本人')
#         )
#         tasks.append(task)
#
#     # [最终重构] 使用 asyncio.gather 并发执行所有任务
#     # return_exceptions=True 使得一个任务失败不会取消其他任务，而是将异常对象作为结果返回
#     all_results = await asyncio.gather(*tasks, return_exceptions=True)
#
#     end_time = time.time()
#
#     # --- 结果保存与统计 ---
#     result_file_csv = os.path.join(OUTPUT_DIR, f"detail_{TIME_STAMP}_并发{concurrency_level}_async.csv")
#     with open(result_file_csv, "w", encoding='utf-8') as f:
#         f.write(f"Concurrency: {concurrency_level}, Total Requests: {total_requests}\n")
#         f.write("Success,TotalLatency,InputLength,OutputLength,ErrorMessage\n")
#         # 同样需要处理结果列表
#         cleaned_results = []
#         for r in all_results:
#             if isinstance(r, TestResult):
#                 cleaned_results.append(r)
#             else:
#                 cleaned_results.append(TestResult(False, -1, -1, -1, str(r)))
#
#         for r in cleaned_results:
#             error_msg_cleaned = f'"{r.error_message}"'.replace('\n', ' ') if r.error_message else ""
#             f.write(f"{r.success},{r.total_latency},{r.input_length},{r.output_length},{error_msg_cleaned}\n")
#     print(f"\n详细测试结果已保存至: {result_file_csv}")
#
#     total_time = end_time - start_time
#     qps = len(all_results) / total_time if total_time > 0 else 0
#     end_time_point = time.strftime('%Y-%m-%d %H:%M:%S')
#     print_statistics(all_results, concurrency_level, total_time, qps, IO_TIMEOUT, start_time_point, end_time_point)

async def main():
    """主函数，负责调度并发任务并收集结果 (已加入Semaphore并发控制)"""
    concurrency_level, total_requests = parse_command_line_args()

    start_time_point = time.strftime('%Y-%m-%d %H:%M:%S')
    print(f"开始进行 AiFlow 并发测试 (Asyncio模式)...")
    print(f"并发数 (已生效): {concurrency_level}, 总请求数: {total_requests}")  # <--- 确认并发数已生效
    print(f"任务超时 (逻辑): {IO_TIMEOUT}s")
    print(f"使用参数说明: python {os.path.basename(__file__)} [并发数] [请求总数]")

    os.environ['VAULT_ADDR'] = 'ali-bj-sit'
    os.environ['caijiajia.invoke.configservice.url'] = 'http://configservice.apps01.ali-bj-sit03.shuheo.net:80/'
    target_host = "shuheo.net"
    os.environ['NO_PROXY'] = os.environ.get('NO_PROXY', '') + ',' + target_host

    all_results = []
    start_time = time.time()

    # semaphore = asyncio.Semaphore(concurrency_level)
    # async def worker(task_id, text, relation_type):
    #     async with semaphore:
    #         print(f"[Task {task_id}] 获取到信号量, 开始执行。") # (可选) 用于调试
    #         return await asyncio.to_thread(
    #             run_single_aiflow_task,
    #             task_id,
    #             text,
    #             relation_type
    #         )
    # tasks = []
    # for i, text_item in enumerate(TEXT_CORPUS[:total_requests]):
    #     task = worker(
    #         i + 1,
    #         text_item['asr文本'],
    #         text_item.get('relation_type', '本人')
    #     )
    #     tasks.append(task)
    #
    # # semaphore = asyncio.Semaphore(concurrency_level)
    # # async def limited_task_runner(task_id, text, relation_type):
    # #     async with semaphore:
    # #         return await run_single_aiflow_task(task_id, text, relation_type)
    # #
    # # # 创建任务列表
    # # tasks = [limited_task_runner(i + 1, text_item['asr文本'], text_item.get('relation_type', '本人')) for i, text_item
    # #          in enumerate(TEXT_CORPUS[:total_requests])]
    #
    #
    # # 4. 使用 asyncio.gather 并发执行所有worker任务
    # # 此时，gather虽然一次性提交所有任务，但Semaphore会确保只有 concurrency_level 个任务能同时执行
    # all_results = await asyncio.gather(*tasks, return_exceptions=True)
    #
    #
    # # # 使用 with 语句确保线程池被正确关闭
    # # with ThreadPoolExecutor(max_workers=concurrency_level) as executor:
    # #     # 提交所有任务到线程池，executor.submit() 会立即返回一个 future 对象
    # #     futures = []
    # #     for i, text_item in enumerate(TEXT_CORPUS[:total_requests]):
    # #         future = executor.submit(
    # #             run_single_aiflow_task,
    # #             i + 1,
    # #             text_item['asr文本'],
    # #             text_item.get('relation_type', '本人')
    # #         )
    # #         futures.append(future)
    # #
    # #     # 使用 as_completed 迭代已完成的任务，这样可以更早地处理结果
    # #     for future in as_completed(futures):
    # #         # 如果任务中发生异常，.result()会重新引发该异常，但我们的任务函数已经处理了异常
    # #         result = future.result()
    # #         all_results.append(result)

    # 1. 创建一个Semaphore，控制协程并发
    semaphore = asyncio.Semaphore(concurrency_level)

    # 2. [核心修改] 创建一个大小与并发数一致的线程池
    # 使用 with 语句可以确保线程池在任务结束后被正确关闭
    with ThreadPoolExecutor(max_workers=concurrency_level) as executor:

        # 获取当前事件循环，用于 run_in_executor
        loop = asyncio.get_running_loop()

        async def worker2(task_id, text, relation_type):
            async with semaphore:
                # print(f"[Task {task_id}] 获取到信号量, 开始执行。")  # (可选) 用于调试
                # 使用 loop.run_in_executor 来在指定的线程池中运行阻塞函数
                # 它会返回一个 future，await 这个 future 即可等待任务完成
                return await loop.run_in_executor(
                    executor,
                    run_single_aiflow_task,  # 要执行的阻塞函数
                    task_id,  # *args 传给阻塞函数的位置参数
                    text,
                    relation_type
                )

        tasks = []
        for i, text_item in enumerate(TEXT_CORPUS[:total_requests]):
            task = worker2(
                i + 1,
                text_item['asr文本'],
                text_item.get('relation_type', '本人')
            )
            tasks.append(task)

        all_results = await asyncio.gather(*tasks, return_exceptions=True)


    end_time = time.time()

    # --- 结果保存与统计 (这部分代码无需任何改动) ---
    result_file_csv = os.path.join(OUTPUT_DIR, f"detail_{TIME_STAMP}_并发{concurrency_level}_async.csv")
    with open(result_file_csv, "w", encoding='utf-8') as f:
        f.write(f"Concurrency: {concurrency_level}, Total Requests: {total_requests}\n")
        f.write("Success,TotalLatency,InputLength,OutputLength,ErrorMessage\n")
        cleaned_results = []
        for r in all_results:
            if isinstance(r, TestResult):
                cleaned_results.append(r)
            else:
                cleaned_results.append(TestResult(False, -1, -1, -1, str(r)))

        for r in cleaned_results:
            error_msg_cleaned = f'"{r.error_message}"'.replace('\n', ' ') if r.error_message else ""
            f.write(f"{r.success},{r.total_latency},{r.input_length},{r.output_length},{error_msg_cleaned}\n")
    print(f"\n详细测试结果已保存至: {result_file_csv}")

    total_time = end_time - start_time
    qps = len(all_results) / total_time if total_time > 0 else 0
    end_time_point = time.strftime('%Y-%m-%d %H:%M:%S')
    print_statistics(all_results, concurrency_level, total_time, qps, IO_TIMEOUT, start_time_point, end_time_point)
    print(f"开始时间: {start_time_point}")
    print(f"结束时间: {end_time_point}")

if __name__ == "__main__":
    try:
        # [最终重构] 使用 asyncio.run 来运行异步主函数
        asyncio.run(main())
    except KeyboardInterrupt:
        print("\n测试被用户中断。")