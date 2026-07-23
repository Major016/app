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
from typing import List, NamedTuple, Optional, Tuple, Union

import dashscope
from dashscope.audio.tts_v2 import SpeechSynthesizer, ResultCallback, AudioFormat
from dotenv import load_dotenv

# --- 基本配置 (与原脚本相同) ---
logging.basicConfig(
    level=logging.WARNING, format='%(asctime)s - %(levelname)s - %(message)s')
load_dotenv()

# --- 压测配置 (与原脚本相同) --- longjielidou_v2
COSY_VOICE_TTS_CONFIG = {
    "api_key": os.getenv("DASHSCOPE_API_KEY", "sk-4fe10635fab2453cafe99a75b43749a1"),
    "base_url": os.getenv("DASHSCOPE_BASE_URL", "http://egressgw.ali-bj-sit01.shuheo.net/egress_ai_dashscope"),
    "model": "cosyvoice-v2",
    "voice": "longshao_v2",
    "format": AudioFormat.PCM_8000HZ_MONO_16BIT
}
DEFAULT_CONCURRENCY_LEVEL = 1
DEFAULT_TOTAL_REQUESTS = 100
IO_TIMEOUT = 180.0
TEXT_CORPUS_FILE = os.path.join(os.path.dirname(__file__), "tts_corpus_cosyvoice==.txt")
TEXT_CORPUS = []
try:
    with open(TEXT_CORPUS_FILE, 'r', encoding='utf-8') as f:
        for line in f:
            line = line.strip()
            if line: TEXT_CORPUS.append(line)
except FileNotFoundError:
    print(f"警告: 语料文件 '{TEXT_CORPUS_FILE}' 未找到, 使用内置的默认语料。")
    TEXT_CORPUS = [
        # '想不到时间过得这么快！昨天和你视频聊天，看到你那自豪又满意的笑容，我的心里呀，就如同喝了一瓶蜜一样甜呢！真心为你开心呢！',
        # '可以理解，不过欠款是一定要处理的，不还款影响的是您自己，希望您能妥善处理，那先不打扰您了，再见，',
        # '您好，欢迎使用通义千问智能语音服务，祝您生活愉快。', '今天天气真不错，适合出门散步。',
        # "欢迎你，年轻的宇航员！",
        # "你即将驾驶的，是我国最新一代智能火箭——梦幻号！",
        # "你的任务，是执行一项伟大的计划！",
        # "你需要驾驶火箭，将这颗蕴含生命希望的生态种子，安全送往我们的火星基地。",
        # "这颗种子，是开启‘智创未来’的关键！它将在火星上，帮助我们建立起一个自给自足的生态穹顶，为人类创造新的家园。",
        # "但是，旅途充满了挑战！你必须穿越危险的小行星带。",
        # "这些陨石，是几十亿年前太阳系诞生时留下的碎片，它们的飞行速度极快！",
        # "现在，‘未来梦’号的控制权交给你了！请你灵活躲避陨石，守护好我们的希望。人类的星海之梦，在你手中！",
        # "准备好就点击‘开始’按钮，出发吧！",
        # "欢迎你，小宇航员，你即将驾驶的，是我国最新一代智能火箭——梦幻号，你的任务，是执行一项伟大的计划，你需要驾驶火箭，将这颗蕴含生命希望的生态种子，安全送往我们的火星基地，这颗种子，是开启‘智创未来’的关键，它将在火星上，帮助我们建立起一个自给自足的生态穹顶，为人类创造新的家园，但是，旅途充满了挑战，你必须穿越危险的小行星带，这些陨石，是几十亿年前太阳系诞生时留下的碎片，它们的飞行速度极快，现在，梦幻号的控制权交给你了，请你灵活躲避陨石，守护好我们的希望，人类的星海之梦，在你手中，准备好就点击‘开始’按钮，出发吧！",
        "欢迎你，小宇航员，你即将驾驶的，是我国最新一代智能飞船——梦幻号，你的任务，是执行一项伟大的计划，你需要驾驶飞船，将这颗蕴含生命希望的生态种子，安全送往我们的火星基地，这颗种子，是开启‘智创未来’的关键，它将在火星上，帮助我们建立起一个自给自足的生态穹顶，为人类创造新的家园，但是，旅途充满了挑战，你必须穿越危险的小行星带，这些陨石，是几十亿年前太阳系诞生时留下的碎片，它们的飞行速度极快，现在，梦幻号的控制权交给你了，请你灵活躲避陨石，守护好我们的希望，人类的星海之梦，在你手中，准备好就点击‘开始’按钮，出发吧！"
    ]
MAX_CORPUS_SIZE = len(TEXT_CORPUS)
OUTPUT_AUDIO_DIR = os.path.join(os.path.dirname(__file__), "tts_cosy_voice_audio_output")
if not os.path.exists(OUTPUT_AUDIO_DIR):
    os.makedirs(OUTPUT_AUDIO_DIR)

# --- 数据结构定义 (与原脚本相同) ---
TestResult = NamedTuple("TestResult", [
    ("success", bool), ("ttfb", float), ("total_latency", float),
    ("audio_duration", float), ("rtf", float), ("error_message", str)
])
TaskItem = NamedTuple("TaskItem", [("task_id", int), ("text", str)])


# ======================================================================
# 1. 异步TTS压测任务模块 (已改造)
# ======================================================================

def save_audio_file(task_id: int, audio_duration: float, text: str, audio_data: bytes, sample_rate: int):
    """将PCM音频数据保存为WAV文件 (与原脚本相同)"""
    try:
        timestamp = time.strftime("%Y%m%d_%H%M%S")
        sanitized_text = re.sub(r'[\\/*?:"<>|]', "", text[:30])
        filename = f"SUCCESS_task_{task_id:03d}_{timestamp}_{audio_duration:.3f}s_{sanitized_text}.wav"
        filepath = os.path.join(OUTPUT_AUDIO_DIR, filename)
        with wave.open(filepath, 'wb') as wf:
            wf.setnchannels(1)
            wf.setsampwidth(2)
            wf.setframerate(sample_rate)
            wf.writeframes(audio_data)
    except Exception as e:
        print(f"[Task {task_id}] 警告: 保存音频文件失败 - {e}")


# 【核心改造】定义一个可复用的、有状态的回调类
class StatefulCallback(ResultCallback):
    """
    一个与Worker绑定的回调类。
    通过一个asyncio.Queue与Worker的执行循环通信，以传递结果。
    它自己持有处理单次请求所需的状态。
    """

    def __init__(self, comm_queue: asyncio.Queue, worker_id: int):
        self.comm_queue = comm_queue
        self.worker_id = worker_id
        self.loop = asyncio.get_running_loop()
        self.reset()

    def reset(self):
        """为下一次请求重置状态"""
        self.t_first_audio_byte = 0
        self.t_end_synthesis = 0
        self.audio_chunks = []
        self.error_message = None

    def on_open(self):
        logging.info(f"[Worker-{self.worker_id}] WebSocket connection is open.")

    def on_complete(self):
        self.t_end_synthesis = time.perf_counter()
        # 将成功结果放入队列
        result = (b''.join(self.audio_chunks), self.t_first_audio_byte, self.t_end_synthesis)
        self.loop.call_soon_threadsafe(self.comm_queue.put_nowait, result)

    def on_error(self, message: str):
        # 将失败结果放入队列
        self.error_message = f"语音合成任务失败: {message}"
        self.loop.call_soon_threadsafe(self.comm_queue.put_nowait, RuntimeError(self.error_message))

    def on_close(self):
        logging.info(f"[Worker-{self.worker_id}] Warning: Underlying WebSocket was closed.")
        # 如果连接意外关闭，也需要通知worker，让它从等待中解除
        if self.t_end_synthesis == 0 and not self.error_message:
            error = RuntimeError("WebSocket connection closed unexpectedly before completion.")
            if not self.comm_queue.full():
                self.loop.call_soon_threadsafe(self.comm_queue.put_nowait, error)

    def on_data(self, data: bytes) -> None:
        if not self.t_first_audio_byte:
            self.t_first_audio_byte = time.perf_counter()
        self.audio_chunks.append(data)


# ======================================================================
# 2. 统计分析功能 (与原脚本相同)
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
# 3. 主执行逻辑 (已改造)
# ======================================================================
def parse_command_line_args():
    # ... (代码完全相同，此处省略以节约篇幅)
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


# ======================================================================
# 只需要替换这个 worker 函数！
# ======================================================================

async def worker(worker_id: int, task_queue: asyncio.Queue, results_list: list, tts_config: dict):
    """
    【最终修正】每个工人从任务队列取任务。
    为了确保回调正确绑定，我们在循环的每一次迭代中都创建一个新的Synthesizer实例。
    这个模型依然可以防止启动时的连接风暴。
    """
    print(f"[Worker-{worker_id}] 启动中...")
    loop = asyncio.get_running_loop()

    while True:
        task_item: Optional[TaskItem] = await task_queue.get()
        if task_item is None:
            break  # 收到退出信号

        task_id, text = task_item
        t_start_request = -1

        try:
            # 【核心修正】在处理每个任务前，都创建全新的通信队列、回调和Synthesizer实例。
            # 这确保了回调与当前的WebSocket连接正确绑定。
            comm_queue = asyncio.Queue(maxsize=1)
            callback = StatefulCallback(comm_queue, worker_id)
            synthesizer = SpeechSynthesizer(
                model=tts_config['model'],
                voice=tts_config['voice'],
                format=tts_config['format'],
                callback=callback
            )

            # 1. 定义同步调用
            def sync_call():
                synthesizer.call(text)

            t_start_request = time.perf_counter()

            # 2. 在线程池中执行同步的SDK调用
            await loop.run_in_executor(None, sync_call)

            # 3. 等待回调通过通信队列发回结果
            # 增加一个总体的任务超时判断
            total_task_timeout = IO_TIMEOUT + 5  # 给予一点缓冲
            result_payload = await asyncio.wait_for(comm_queue.get(), timeout=total_task_timeout)

            if isinstance(result_payload, Exception):
                raise result_payload

            print('[Metric] requestId: {}, first package delay ms: {}'.format(
                synthesizer.get_last_request_id(),
                synthesizer.get_first_package_delay()))

            # 4. 解析成功的结果
            full_audio_data, t_first_audio_byte, t_end_synthesis = result_payload

            sample_rate = tts_config['format'].sample_rate
            audio_duration = len(full_audio_data) / (sample_rate * 2) if full_audio_data else 0
            ttfb = t_first_audio_byte - t_start_request if t_first_audio_byte > 0 else -1
            total_latency = t_end_synthesis - t_start_request if t_end_synthesis > 0 else -1
            rtf = total_latency / audio_duration if audio_duration > 0 and total_latency > 0 else -1

            print(
                f"[Task {task_id}] 成功完成, RTF: {rtf:.4f}, TTFB: {ttfb:.4f}s, Total Latency: {total_latency:.4f}s, Audio Duration: {audio_duration:.4f}s")

            if full_audio_data:
                save_audio_file(task_id, audio_duration, text, full_audio_data, sample_rate)

            results_list.append(TestResult(True, ttfb, total_latency, audio_duration, rtf, ""))

        except asyncio.TimeoutError:
            error_message = f"Task {task_id} 失败: 整体任务超时 (>{total_task_timeout}s)"
            results_list.append(TestResult(False, -1, -1, -1, -1, error_message))
        except Exception as e:
            error_message = f"Task {task_id} 失败: {type(e).__name__} - {e}"
            results_list.append(TestResult(False, -1, -1, -1, -1, error_message))
        finally:
            task_queue.task_done()

    print(f"[Worker-{worker_id}] 收到退出信号，已关闭。")


async def main():
    """主函数，负责创建工人、分发任务并收集结果 (与上一版相似)"""
    concurrency_level, total_requests = parse_command_line_args()

    print(f"开始进行 Cosy Voice TTS 并发测试 (连接复用模式)...")
    print(f"并发数 (Workers): {concurrency_level}, 总请求数: {total_requests}")
    # ... 其他打印信息 ...

    dashscope.api_key = COSY_VOICE_TTS_CONFIG["api_key"]
    if COSY_VOICE_TTS_CONFIG["base_url"]:
        dashscope.base_url = COSY_VOICE_TTS_CONFIG["base_url"]
    if not dashscope.api_key:
        print("\n错误: 环境变量 'DASHSCOPE_API_KEY' 未设置。")
        return

    task_queue = asyncio.Queue()
    all_results = []

    for i, text in enumerate(TEXT_CORPUS[:total_requests]):
        task_queue.put_nowait(TaskItem(task_id=i + 1, text=text))

    start_time = time.time()

    worker_tasks = []
    for i in range(concurrency_level):
        task = asyncio.create_task(worker(i + 1, task_queue, all_results, COSY_VOICE_TTS_CONFIG))
        worker_tasks.append(task)

    await task_queue.join()

    for _ in range(concurrency_level):
        await task_queue.put(None)

    await asyncio.gather(*worker_tasks)

    end_time = time.time()

    # --- 结果统计与保存 (与原脚本逻辑相同) ---
    timestamp = time.strftime("%Y%m%d_%H%M%S")
    result_file = os.path.join(OUTPUT_AUDIO_DIR, f"cosy_voice_results_{timestamp}.txt")
    with open(result_file, "w", encoding='utf-8') as f:
        f.write(f"Concurrency: {concurrency_level}, Total Requests: {total_requests}\n")
        f.write("Success,TTFB,TotalLatency,AudioDuration,RTF,ErrorMessage\n")
        for r in all_results:
            f.write(f"{r.success},{r.ttfb},{r.total_latency},{r.audio_duration},{r.rtf},\"{r.error_message}\"\n")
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
        asyncio.run(main())
    except KeyboardInterrupt:
        print("\n测试被用户中断。")