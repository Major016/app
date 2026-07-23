# coding=utf-8
import asyncio
import json
import logging
import os
import time
import uuid
import re
import wave
import statistics
import sys
from collections import namedtuple, Counter
from typing import List, NamedTuple

import dashscope
from dashscope.audio.tts_v2 import SpeechSynthesizer, ResultCallback, AudioFormat
from dotenv import load_dotenv

# --- 基本配置 ---

# 配置日志记录 (简化压测过程中的日志输出)
logging.basicConfig(
    level=logging.WARNING,  # 设置为INFO以观察更多细节
    format='%(asctime)s - %(levelname)s - %(message)s'
)

# 加载 .env 文件中的环境变量
load_dotenv()

# --- 压测配置 ---

# Cosy Voice TTS 服务配置
# 从环境变量获取，如果未设置则使用默认值
COSY_VOICE_TTS_CONFIG = {
    "api_key": os.getenv("DASHSCOPE_API_KEY", "sk-4fe10635fab2453cafe99a75b43749a1"),
    "base_url": os.getenv("DASHSCOPE_BASE_URL", "http://egressgw.ali-bj-sit01.shuheo.net/egress_ai_dashscope"),
    "model": "cosyvoice-v2",
    "voice": "longshao_v2",
    "format": AudioFormat.PCM_8000HZ_MONO_16BIT
}

# 测试负载配置（默认值，可通过命令行参数覆盖）
DEFAULT_CONCURRENCY_LEVEL = 5
DEFAULT_TOTAL_REQUESTS = 1000

# 超时配置
IO_TIMEOUT = 180.0  # 单个任务从连接到结束的总超时

# 测试语料库：读取文本文件并初始化到TEXT_CORPUS列表中
TEXT_CORPUS_FILE = os.path.join(os.path.dirname(__file__), "tts_corpus=.txt")
TEXT_CORPUS = []
try:
    with open(TEXT_CORPUS_FILE, 'r', encoding='utf-8') as f:
        for line in f:
            line = line.strip()
            if line:  # 跳过空行
                TEXT_CORPUS.append(line)
except FileNotFoundError:
    print(f"警告: 语料文件 '{TEXT_CORPUS_FILE}' 未找到, 使用内置的默认语料。")
    TEXT_CORPUS = [
        # '想不到时间过得这么快！昨天和你视频聊天，看到你那自豪又满意的笑容，我的心里呀，就如同喝了一瓶蜜一样甜呢！真心为你开心呢！',
        # '可以理解，不过欠款是一定要处理的，不还款影响的是您自己，希望您能妥善处理，那先不打扰您了，再见，',
        # '您好，欢迎使用通义千问智能语音服务，祝您生活愉快。',
        # '今天天气真不错，适合出门散步。',
        '指挥中心呼叫‘梦幻梦’号，陨石的撞击太猛烈了，火箭受到了损伤，我们不得不返航，任务暂时中止，但是，伟大的探索从不畏惧失败！每一次尝试，都让我们离梦想更近一步！继续加油！',
        '太棒了！，地面指挥中心收到了你的信号！，‘梦幻’号安全抵达火星！',
        '看！ 我们的‘智创未来’火星家园，正在变为现实，你是一位真正的星海英雄！'
    ]

MAX_CORPUS_SIZE = len(TEXT_CORPUS)

# 音频保存配置
OUTPUT_AUDIO_DIR = os.path.join(os.path.dirname(__file__), "tts_cosy_voice_audio_output")
if not os.path.exists(OUTPUT_AUDIO_DIR):
    os.makedirs(OUTPUT_AUDIO_DIR)

# 定义测试结果的数据结构
TestResult = NamedTuple("TestResult", [
    ("success", bool),
    ("ttfb", float),
    ("total_latency", float),
    ("audio_duration", float),
    ("rtf", float),
    ("error_message", str)
])


# ======================================================================
# 1. 异步TTS压测任务模块
# ======================================================================

def save_audio_file(task_id: int, audio_duration: float, text: str, audio_data: bytes, sample_rate: int):
    """将PCM音频数据保存为WAV文件"""
    try:
        timestamp = time.strftime("%Y%m%d_%H%M%S")
        sanitized_text = re.sub(r'[\\/*?:"<>|]', "", text[:30])
        filename = f"SUCCESS_task_{task_id:03d}_{timestamp}_{audio_duration:.3f}s_{sanitized_text}.wav"
        filepath = os.path.join(OUTPUT_AUDIO_DIR, filename)

        with wave.open(filepath, 'wb') as wf:
            wf.setnchannels(1)  # 单声道
            wf.setsampwidth(2)  # 16-bit
            wf.setframerate(sample_rate)
            wf.writeframes(audio_data)

    except Exception as e:
        print(f"[Task {task_id}] 警告: 保存音频文件失败 - {e}")


async def run_single_cosy_voice_task(task_id: int, text: str, tts_config: dict) -> TestResult:
    """执行单次Cosy Voice TTS请求并返回结果"""
    audio_chunks = []
    t_start_request = 0
    t_first_audio_byte = 0
    t_end_synthesis = 0

    loop = asyncio.get_running_loop()
    future = loop.create_future()

    class CustomCallback(ResultCallback):
        def on_open(self):
            logging.info(f"[Task {task_id}] WebSocket opened.")
            pass

        def on_complete(self):
            nonlocal t_end_synthesis
            t_end_synthesis = time.perf_counter()
            # 这是主要的成功信号，确保只设置一次
            if not future.done():
                loop.call_soon_threadsafe(future.set_result, None)

        def on_error(self, message: str):
            error_msg = f"语音合成任务失败: {message}"
            # 这是主要的失败信号，确保只设置一次
            if not future.done():
                loop.call_soon_threadsafe(future.set_exception, RuntimeError(error_msg))

        def on_close(self):
            logging.info(f"[Task {task_id}] WebSocket closed.")
            # ** FIX **: 移除了在 on_close 中设置 future 状态的逻辑。
            # on_close 仅用于记录日志。如果连接在 on_complete 或 on_error 之前意外关闭，
            # 外层的 asyncio.wait_for 会捕获超时，从而正确处理失败情况，避免竞态条件。
            pass

        def on_data(self, data: bytes) -> None:
            nonlocal t_first_audio_byte
            if not t_first_audio_byte:
                t_first_audio_byte = time.perf_counter()
            audio_chunks.append(data)

    try:
        synthesizer = SpeechSynthesizer(
            model=tts_config['model'],
            voice=tts_config['voice'],
            format=tts_config['format'],
            callback=CustomCallback()
        )
        def sync_call():
            # 这个函数将在另一个线程中执行
            synthesizer.call(text)

        t_start_request = time.perf_counter()

        # 使用run_in_executor在另一个线程中运行同步的SDK调用
        await loop.run_in_executor(None, sync_call)

        # 等待回调函数通过线程安全的方式发出的完成信号
        await future

        # print('[Metric] requestId: {}, first package delay ms: {}'.format(
        #     synthesizer.get_last_request_id(),
        #     synthesizer.get_first_package_delay()))

        full_audio_data = b''.join(audio_chunks)
        sample_rate = tts_config['format'].sample_rate
        audio_duration = len(full_audio_data) / (sample_rate * 1 * 2) if full_audio_data else 0
        ttfb = t_first_audio_byte - t_start_request if t_first_audio_byte > 0 else -1
        total_latency = t_end_synthesis - t_start_request if t_end_synthesis > 0 else -1
        rtf = total_latency / audio_duration if audio_duration > 0 and total_latency > 0 else -1

        print(
            f"[Task {task_id}] 成功完成, RTF: {rtf:.4f}, TTFB: {ttfb:.4f}s, Total Latency: {total_latency:.4f}s, Audio Duration: {audio_duration:.4f}s")

        if full_audio_data:
            save_audio_file(task_id, audio_duration, text, full_audio_data, sample_rate)

        return TestResult(True, ttfb, total_latency, audio_duration, rtf, "")

    except Exception as e:
        error_message = f"Task {task_id} 失败: {type(e).__name__} - {e}"
        return TestResult(False, -1, -1, -1, -1, error_message)


# ======================================================================
# 2. 统计分析功能
# ======================================================================

def print_statistics(results: List[TestResult], concurrency_level: int):
    """对测试结果列表进行统计并打印"""
    successful_results = [r for r in results if r.success and r.rtf != -1]

    total_requests = len(results)
    success_count = len(successful_results)

    if total_requests == 0:
        print("\n--- 未执行任何请求 ---")
        return

    success_rate = (success_count / total_requests) * 100 if total_requests > 0 else 0

    print("\n" + "=" * 50)
    print(" " * 15 + "Cosy Voice TTS 并发性能测试统计报告")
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

    ttfbs = [r.ttfb for r in successful_results if r.ttfb != -1]
    latencies = [r.total_latency for r in successful_results]
    rtfs = [r.rtf for r in successful_results]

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

    print(f"首包时延 (TTFB, s) | {format_stats(ttfbs)}")
    print(f"总耗时 (Latency, s) | {format_stats(latencies)}")
    print(f"实时率 (RTF)        | {format_stats(rtfs)}")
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
            if concurrency_level <= 0:
                print(f"警告: 并发数必须大于0，使用默认值 {DEFAULT_CONCURRENCY_LEVEL}")
                concurrency_level = DEFAULT_CONCURRENCY_LEVEL
        except ValueError:
            print(f"警告: 并发数参数无效，使用默认值 {DEFAULT_CONCURRENCY_LEVEL}")
            concurrency_level = DEFAULT_CONCURRENCY_LEVEL

    if len(sys.argv) > 2:
        try:
            total_requests = int(sys.argv[2])
            if total_requests <= 0:
                print(f"警告: 请求总数必须大于0，将使用所有语料 ({MAX_CORPUS_SIZE}条)")
                total_requests = MAX_CORPUS_SIZE
        except ValueError:
            print(f"警告: 请求总数参数无效，将使用所有语料 ({MAX_CORPUS_SIZE}条)")
            total_requests = MAX_CORPUS_SIZE

    # 确保请求总数不超过语料库大小
    total_requests = min(total_requests, MAX_CORPUS_SIZE)

    return concurrency_level, total_requests


async def main():
    """主函数，负责调度并发任务并收集结果"""
    concurrency_level, total_requests = parse_command_line_args()

    print(f"开始进行 Cosy Voice TTS 并发测试...")
    print(f"并发数: {concurrency_level}, 总请求数: {total_requests}")
    print(f"I/O超时: {IO_TIMEOUT}s")
    print(f"语料库总数: {MAX_CORPUS_SIZE}")

    # 优化打印信息
    format_str = COSY_VOICE_TTS_CONFIG['format'].format
    sample_rate = COSY_VOICE_TTS_CONFIG['format'].sample_rate
    # sample_rate = COSY_VOICE_TTS_CONFIG['sample_rate']
    print(f"音频格式: {format_str}, 采样率: {sample_rate}")

    print(f"使用参数说明: python {os.path.basename(__file__)} [并发数] [请求总数]")

    # 初始化DashScope API Key
    dashscope.api_key = COSY_VOICE_TTS_CONFIG["api_key"]
    if COSY_VOICE_TTS_CONFIG["base_url"]:
        dashscope.base_url = COSY_VOICE_TTS_CONFIG["base_url"]

    if not dashscope.api_key:
        print("\n错误: 环境变量 'DASHSCOPE_API_KEY' 未设置。")
        print("请创建 .env 文件并填入凭证，或直接在脚本中配置。程序退出。")
        return

    semaphore = asyncio.Semaphore(concurrency_level)

    async def limited_task_runner(task_id: int, text: str):
        async with semaphore:
            try:
                return await asyncio.wait_for(
                    run_single_cosy_voice_task(task_id, text, COSY_VOICE_TTS_CONFIG),
                    timeout=IO_TIMEOUT
                )
            except asyncio.TimeoutError:
                error_message = f"Task {task_id} 失败: 超时 (>{IO_TIMEOUT}s)"
                return TestResult(False, -1, -1, -1, -1, error_message)

    tasks = [limited_task_runner(i + 1, text) for i, text in enumerate(TEXT_CORPUS[:total_requests])]

    start_time = time.time()
    all_results = await asyncio.gather(*tasks)
    end_time = time.time()

    timestamp = time.strftime("%Y%m%d_%H%M%S")
    result_file = os.path.join(OUTPUT_AUDIO_DIR, f"cosy_voice_results_{timestamp}.txt")
    with open(result_file, "w", encoding='utf-8') as f:
        f.write(f"Concurrency: {concurrency_level}, Total Requests: {total_requests}\n")
        f.write("Success,TTFB,TotalLatency,AudioDuration,RTF,ErrorMessage\n")
        for r in all_results:
            f.write(f"{r.success},{r.ttfb},{r.total_latency},{r.audio_duration},{r.rtf},\"{r.error_message}\"\n")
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
