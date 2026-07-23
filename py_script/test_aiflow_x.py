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
import concurrent.futures  # 引入 concurrent.futures

import pandas as pd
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

# --- 压测配置 ---

# AiFlow 模型测试配置
AIFLOW_CONFIG = {
    "workflowId": "0500a4352d3c4c7f823997c253df290f",
}

# 测试负载配置（默认值，可通过命令行参数覆盖）
DEFAULT_CONCURRENCY_LEVEL = 60
DEFAULT_TOTAL_REQUESTS = 120

# 超时配置
IO_TIMEOUT = 180.0  # 单个任务从请求到结束的总超时 (3分钟)

# 测试语料库：从CSV文件读取
TEXT_CORPUS_FILE = os.path.join(os.path.dirname(__file__), "aiflow_corpus.csv")
TEXT_CORPUS = []
try:
    # df = pd.read_csv(TEXT_CORPUS_FILE)
    # TEXT_CORPUS = df.to_dict(orient='records')
    df = pd.read_csv(TEXT_CORPUS_FILE, dtype={'asr文本': str})  # 建议指定asr文本为字符串类型
    original_count = len(df)

    # 核心过滤逻辑：
    # 1. 移除 'asr文本' 列为空 (NaN) 的行
    df.dropna(subset=['asr文本'], inplace=True)
    # 2. 移除 'asr文本' 列为空字符串或纯空格的行
    df = df[df['asr文本'].str.strip() != '']

    filtered_count = len(df)
    TEXT_CORPUS = df.to_dict(orient='records')

    print(f"语料库 '{os.path.basename(TEXT_CORPUS_FILE)}' 加载: 共 {original_count} 条记录, 过滤空'asr文本'后剩余 {filtered_count} 条。")
except FileNotFoundError:
    print(f"警告: 语料文件 '{TEXT_CORPUS_FILE}' 未找到, 使用内置的默认语料。")
    TEXT_CORPUS = [
        {"asr文本": "你是谁？", "relation_type": "本人"},
        {"asr文本": "今天天气怎么样", "relation_type": "朋友"}
    ]
except KeyError:
    print(f"警告: CSV文件 '{TEXT_CORPUS_FILE}' 中未找到 'asr文本' 或 'relation_type' 列, 使用内置的默认语料。")
    TEXT_CORPUS = [
        {"asr文本": "你是谁？", "relation_type": "本人"},
        {"asr文本": "今天天气怎么样", "relation_type": "朋友"}
    ]

MAX_CORPUS_SIZE = len(TEXT_CORPUS)
TIME_STAMP = time.strftime("%Y%m%d_%H%M%S")

# 结果保存配置
OUTPUT_DIR = os.path.join(os.path.dirname(__file__), "aiflow_results")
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
# 1. AiFlow压测任务模块 (改造后)
# ======================================================================

def run_single_aiflow_task(task_id: int, executor: AiFlowExecutor, text: str, relation_type: str) -> TestResult:
    """
    执行单次AiFlow请求并返回结果。
    这是一个同步函数，将被线程池并发调用。
    """
    # print(f"[Task {task_id}] 正在处理……")
    t_start_request = time.perf_counter()

    try:
        # 构建执行参数
        params = GraphRunParams(
            workflowId=AIFLOW_CONFIG["workflowId"],
            workflowInputs={
                "user_input": text,
                "relation_type": relation_type
            },
            triggerType=TriggerType.API,
        )

        # 直接调用阻塞的 aiflow-sdk
        results = executor.invoke(params)

        # 校验结果是否有效
        output_found = False
        output = ""
        for result in results:
            if hasattr(result, 'type_') and result.type_ == 'variables':
                output = getattr(result, 'variables').get('output', 'N/A')
                # print(f"执行结果: {output}")
                # # 将执行结果写入到文件中
                # with open(os.path.join(OUTPUT_DIR, f"output_{TIME_STAMP}_task_{task_id}.txt"), "w",
                #           encoding='utf-8') as f:
                #     f.write(f"Input Text: {text}\nRelation Type: {relation_type}\n\n--- Output ---\n{output}")
                output_found = True
                break

        if not output_found:
            raise ValueError(f"执行未返回有效结果: {results}")

        t_end_request = time.perf_counter()
        total_latency = t_end_request - t_start_request
        input_length = len(text)
        output_length = len(str(output))

        print(f"[Task {task_id}] 成功完成, Total Latency: {total_latency:.4f}s, Input Length: {input_length}, Output Length: {output_length}")
        return TestResult(True, total_latency, input_length, output_length, "")

    except Exception as e:
        # 捕获执行中的任何异常，并将其打包成失败结果返回
        error_message = f"Task {task_id} 失败: {type(e).__name__} - {e}"
        print(error_message)  # 实时打印错误
        return TestResult(False, -1, -1, -1, error_message)


# ======================================================================
# 2. 统计分析功能 (无需改动)
# ======================================================================

def print_statistics(results: List[TestResult], concurrency_level: int):
    """对测试结果列表进行统计并打印"""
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
        # 只显示错误的根本原因，避免因task_id不同而被视为不同错误
        error_causes = Counter([e.split(":", 1)[1].strip() if ":" in e else e for e in errors])
        print("\n错误类型统计:")
        for error, count in sorted(error_causes.items(), key=lambda item: item[1], reverse=True):
            print(f"- {count}次: {error}")
        print("-" * 50)

    if not successful_results:
        print("所有请求均失败，无性能数据可统计。")
        print("=" * 50)
        return

    latencies = [r.total_latency for r in successful_results]
    input_lengths = [r.input_length for r in successful_results if r.input_length != -1]
    output_lengths = [r.output_length for r in successful_results if r.output_length != -1]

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

    print(f"输入长度 (Input Length) | {format_stats(input_lengths)}")
    print(f"输出长度 (Output Length) | {format_stats(output_lengths)}")
    print(f"响应时间 (Response Time, s) | {format_stats(latencies)}")
    print("=" * 50)


# ======================================================================
# 3. 主执行逻辑 (改造后)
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
    print(f"从 '{os.path.basename(TEXT_CORPUS_FILE)}' 加载语料数: {MAX_CORPUS_SIZE}")
    print(f"使用参数说明: python {os.path.basename(__file__)} [并发数] [请求总数]")

    # 设置环境变量
    os.environ['VAULT_ADDR'] = 'ali-bj-sit'
    os.environ['caijiajia.invoke.configservice.url'] = 'http://configservice.apps01.ali-bj-sit03.shuheo.net:80/'
    print("环境变量已设置。")

    # 创建一个执行器实例，供所有并发任务共享
    try:
        aiflow_executor = AiFlowExecutor()
    except Exception as e:
        print(f"\n错误: 初始化 AiFlowExecutor 失败 - {e}")
        print("请检查环境变量或AiFlow配置。程序退出。")
        return

    all_results = []
    start_time = time.time()

    with concurrent.futures.ThreadPoolExecutor(max_workers=concurrency_level) as pool:
        # 提交所有任务到线程池
        future_to_task_id = {
            pool.submit(run_single_aiflow_task, i + 1, aiflow_executor, text_item['asr文本'],
                        text_item['relation_type']): i + 1
            for i, text_item in enumerate(TEXT_CORPUS[:total_requests])
        }

        # 等待任务完成并收集结果
        for future in concurrent.futures.as_completed(future_to_task_id):
            task_id = future_to_task_id[future]
            try:
                # 从future获取结果，并设置超时
                result = future.result(timeout=IO_TIMEOUT)
                all_results.append(result)
            except concurrent.futures.TimeoutError:
                error_message = f"Task {task_id} 失败: 超时 (>{IO_TIMEOUT}s)"
                print(error_message)
                all_results.append(TestResult(False, -1, -1, -1, error_message))
            except Exception as exc:
                # 捕获在任务执行期间发生的、未被task函数内部处理的意外错误
                error_message = f'Task {task_id} 产生未捕获异常: {exc}'
                print(error_message)
                all_results.append(TestResult(False, -1, -1, -1, error_message))

    end_time = time.time()

    # --- 结果保存与统计 (无需改动) ---
    result_file = os.path.join(OUTPUT_DIR, f"results_{TIME_STAMP}.csv")
    with open(result_file, "w", encoding='utf-8') as f:
        f.write(f"Concurrency: {concurrency_level}, Total Requests: {total_requests}\n")
        f.write("Success,TotalLatency,InputLength,OutputLength,ErrorMessage\n")
        for r in all_results:
            error_msg_cleaned = f'"{r.error_message}"' if r.error_message else ""
            f.write(f"{r.success},{r.total_latency},{r.input_length},{r.output_length},{error_msg_cleaned}\n")
    print(f"\n详细测试结果已保存至: {result_file}")

    total_time = end_time - start_time
    qps = len(all_results) / total_time if total_time > 0 else 0

    print("\n" + "=" * 50)
    print("测试执行摘要")
    print(f"所有 {len(all_results)} 个任务已在 {total_time:.2f} 秒内完成。")
    print(f"系统吞吐率 (QPS): {qps:.2f} requests/sec")

    print_statistics(all_results, concurrency_level)


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        print("\n测试被用户中断。")