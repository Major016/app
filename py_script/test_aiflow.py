# coding=utf-8
import asyncio
import json
import logging
import os
import time
import uuid
import statistics
import sys
from collections import Counter
from typing import List, NamedTuple

import pandas as pd
from aiflow import AiFlowExecutor, GraphRunParams
from aiflow.constants import TriggerType

# --- 基本配置 ---

# 配置日志记录 (简化压测过程中的日志输出)
logging.basicConfig(
    level=logging.WARNING,
    format='%(asctime)s - %(levelname)s - %(message)s'
)

# --- 压测配置 ---

# AiFlow 模型测试配置
AIFLOW_CONFIG = {
    "workflowId": "0500a4352d3c4c7f823997c253df290f",
    # 环境变量在主函数中设置
}

# 测试负载配置（默认值，可通过命令行参数覆盖）
DEFAULT_CONCURRENCY_LEVEL = 3
DEFAULT_TOTAL_REQUESTS = 3  # None 表示使用文件所有记录

# 超时配置
IO_TIMEOUT = 180.0  # 单个任务从请求到结束的总超时 (3分钟)

# 测试语料库：从CSV文件读取
TEXT_CORPUS_FILE = os.path.join(os.path.dirname(__file__), "aiflow_corpus2.csv")
TEXT_CORPUS = []
try:
    df = pd.read_csv(TEXT_CORPUS_FILE)
    # 读取第二列 'asr文本' 的数据
    # TEXT_CORPUS = df['asr文本'].dropna().astype(str).tolist()
    TEXT_CORPUS = df.to_dict(orient='records')
    # print(f"语料库: {TEXT_CORPUS}")
except FileNotFoundError:
    print(f"警告: 语料文件 '{TEXT_CORPUS_FILE}' 未找到, 使用内置的默认语料。")
    TEXT_CORPUS = ["你是谁？", "今天天气怎么样", "介绍一下你自己"]
except KeyError:
    print(f"警告: CSV文件 '{TEXT_CORPUS_FILE}' 中未找到名为 'asr文本' 的列, 使用内置的默认语料。")
    TEXT_CORPUS = ["你是谁？", "今天天气怎么样", "介绍一下你自己"]

MAX_CORPUS_SIZE = len(TEXT_CORPUS)
TIME_STAMP = time.strftime("%Y%m%d_%H%M%S")

# 结果保存配置
OUTPUT_DIR = os.path.join(os.path.dirname(__file__), "aiflow_results")
if not os.path.exists(OUTPUT_DIR):
    os.makedirs(OUTPUT_DIR)

# 定义测试结果的数据结构 (已简化)
TestResult = NamedTuple("TestResult", [
    ("success", bool),
    ("total_latency", float),
    ("error_message", str)
])


# ======================================================================
# 1. 异步AiFlow压测任务模块
# ======================================================================

def blocking_aiflow_invoke(executor: AiFlowExecutor, text: str, relation_type: str):
    """
    这是一个同步阻塞函数，用于在单独的线程中执行。
    """
    params = GraphRunParams(
        workflowId=AIFLOW_CONFIG["workflowId"],
        workflowInputs={
            "user_input": text,
            "relation_type": relation_type
        },
        triggerType=TriggerType.API,
    )
    # invoke是阻塞操作
    return executor.invoke(params)


async def run_single_aiflow_task(task_id: int, executor: AiFlowExecutor, text: str, relation_type: str) -> TestResult:
    """执行单次AiFlow请求并返回结果"""
    print(f"[Task {task_id}] 正在处理……")
    t_start_request = 0
    t_end_request = 0

    try:
        t_start_request = time.perf_counter()

        # AiFlow的SDK是同步的，为了不阻塞asyncio事件循环，
        # 我们将同步代码放到一个独立的线程中去执行。
        loop = asyncio.get_running_loop()
        results = await loop.run_in_executor(
            None,  # 使用默认的线程池执行器
            blocking_aiflow_invoke,
            executor,
            text,
            relation_type
        )

        # 校验结果是否有效
        for result in results:
            if hasattr(result, 'type_') and result.type_ == 'variables':
                output = getattr(result, 'variables')['output']
                print(f"执行结果: {output}")
                # 将执行结果写入到文件中
                with open(os.path.join(OUTPUT_DIR, f"output_{TIME_STAMP}_task_{task_id}.txt"), "w", encoding='utf-8') as f:
                    f.write(f"{text}\n\n\n{output}")
                break
            else:
                raise ValueError(f"执行失败: {result}")

        t_end_request = time.perf_counter()
        total_latency = t_end_request - t_start_request

        print(f"[Task {task_id}] 成功完成, Total Latency: {total_latency:.4f}s")
        return TestResult(True, total_latency, "")

    except Exception as e:
        error_message = f"Task {task_id} 失败: {type(e).__name__} - {e}"
        return TestResult(False, -1, error_message)


# ======================================================================
# 2. 统计分析功能
# ======================================================================

def print_statistics(results: List[TestResult], concurrency_level: int):
    """对测试结果列表进行统计并打印 (已简化)"""
    successful_results = [r for r in results if r.success]
    total_requests = len(results)
    success_count = len(successful_results)

    if total_requests == 0:
        print("\n--- 未执行任何请求 ---")
        return

    success_rate = (success_count / total_requests) * 100 if total_requests > 0 else 0

    print("\n" + "=" * 50)
    print(" " * 15 + "AiFlow 并发性能测试统计报告")
    print("=" * 50)
    print(f"并发数： {concurrency_level}")
    print(f"总请求数: {total_requests}")
    print(f"成功请求数: {success_count}")
    print(f"成功率: {success_rate:.2f}%")
    print("-" * 50)

    errors = [r.error_message for r in results if not r.success]
    if errors:
        error_counts = Counter(errors)
        print("\n错误类型统计:")
        for error, count in sorted(error_counts.items(), key=lambda item: item[1], reverse=True):
            print(f"- {count}次: {error}")
        print("-" * 50)

    if not successful_results:
        print("所有请求均失败，无性能数据可统计。")
        print("=" * 50)
        return

    latencies = [r.total_latency for r in successful_results]

    print(
        "指标              |   平均值   |   中位数   |    P90     |    P95     |    P99     |   最小值   |   最大值   ")
    print("-" * 98)

    def format_stats(data: List[float]) -> str:
        if not data: return " " * 97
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

    print(f"响应时间 (Response Time, s) | {format_stats(latencies)}")
    print("=" * 50)


# ======================================================================
# 3. 主执行逻辑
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
            concurrency_level = DEFAULT_CONCURRENCY_LEVEL

    if len(sys.argv) > 2:
        try:
            total_requests = int(sys.argv[2])
        except (ValueError, IndexError):
            print(f"警告: 请求总数参数无效，将使用所有语料 ({MAX_CORPUS_SIZE}条)")
            total_requests = MAX_CORPUS_SIZE

    if total_requests is None:
        total_requests = MAX_CORPUS_SIZE

    total_requests = min(total_requests, MAX_CORPUS_SIZE)
    return concurrency_level, total_requests


async def main():
    """主函数，负责调度并发任务并收集结果"""
    concurrency_level, total_requests = parse_command_line_args()

    print(f"开始进行 AiFlow 并发测试...")
    print(f"并发数: {concurrency_level}, 总请求数: {total_requests}")
    print(f"请求超时: {IO_TIMEOUT}s")
    print(f"从 '{os.path.basename(TEXT_CORPUS_FILE)}' 加载语料数: {MAX_CORPUS_SIZE}")
    print(f"使用参数说明: python {os.path.basename(__file__)} [并发数] [请求总数]")

    # 设置环境变量
    os.environ['VAULT_ADDR'] = 'ali-bj-sit'
    os.environ['caijiajia.invoke.configservice.url'] = 'http://configservice.apps01.ali-bj-sit03.shuheo.net:80/'
    print("环境变量已设置。")

    # 创建一个执行器实例，供所有并发任务共享
    try:
        executor = AiFlowExecutor()
    except Exception as e:
        print(f"\n错误: 初始化 AiFlowExecutor 失败 - {e}")
        print("请检查环境变量或AiFlow配置。程序退出。")
        return

    semaphore = asyncio.Semaphore(concurrency_level)

    async def limited_task_runner(task_id: int, text: str, relation_type: str):
        async with semaphore:
            try:
                return await asyncio.wait_for(
                    run_single_aiflow_task(task_id, executor, text, relation_type),
                    timeout=IO_TIMEOUT
                )
            except asyncio.TimeoutError:
                error_message = f"Task {task_id} 失败: 超时 (>{IO_TIMEOUT}s)"
                return TestResult(False, -1, error_message)

    # tasks = [limited_task_runner(i + 1, text) for i, text in enumerate(TEXT_CORPUS[:total_requests])]
    tasks = [limited_task_runner(i + 1, text_item['asr文本'], text_item['relation_type']) for i, text_item in enumerate(TEXT_CORPUS[:total_requests])]

    start_time = time.time()
    all_results = await asyncio.gather(*tasks)
    end_time = time.time()

    result_file = os.path.join(OUTPUT_DIR, f"results_{TIME_STAMP}.csv")
    with open(result_file, "w", encoding='utf-8') as f:
        f.write(f"Concurrency: {concurrency_level}, Total Requests: {total_requests}\n")
        f.write("Success,TotalLatency,ErrorMessage\n")
        for r in all_results:
            # 处理错误信息中的逗号，避免破坏CSV格式
            error_msg_cleaned = f'"{r.error_message}"' if r.error_message else ""
            f.write(f"{r.success},{r.total_latency},{error_msg_cleaned}\n")
    print(f"\n详细测试结果已保存至: {result_file}")

    total_time = end_time - start_time
    qps = len(tasks) / total_time if total_time > 0 else 0

    print("\n" + "=" * 50)
    print("测试执行摘要")
    print(f"所有 {len(tasks)} 个任务已在 {total_time:.2f} 秒内完成。")
    print(f"系统吞吐率 (QPS): {qps:.2f} requests/sec")

    print_statistics(all_results, concurrency_level)


if __name__ == "__main__":
    try:
        asyncio.run(main())
    except KeyboardInterrupt:
        print("\n测试被用户中断。")