import json
import asyncio
import wave
import io
import websockets
import time
import os
import re
import random
import statistics
import socket
from typing import Optional, List, Dict, Any, Tuple
from collections import namedtuple, Counter


# --- 配置参数 ---

# 服务器配置
class AppConfigs:
    TTS_SERVER_URL = "ws://gptsovits.apps01.ali-bj-bdsit01.shuheo.net/gptsovits/ws/tts"

configs = AppConfigs()

# 测试负载配置
CONCURRENCY_LEVEL = 2

# 超时与重试配置
CONNECTION_TIMEOUT = 10.0
IO_TIMEOUT = 30.0

# 音频参数
AUDIO_FORMAT = "pcm"
SAMPLE_RATE = 16000
PLAY_SAMPLE_RATE = 8000
CHANNELS = 1
SAMPLE_WIDTH = 2

# 默认音色配置：音量:1~100, 默认为50; 语速:-500~500, 默认为0
DEFAULT_TIMBRE_KEY = "sh_zhuning"
DEFAULT_SPEED = 0
DEFAULT_VOLUME = 50

# 测试语料库：读取文本文件并初始化到TEXT_CORPUS列表中
TEXT_CORPUS_FILE = os.path.join(os.path.dirname(__file__), "tts_corpus.txt")
TEXT_CORPUS = []
for line in open(TEXT_CORPUS_FILE, 'r', encoding='utf-8'):
    TEXT_CORPUS.append(line.strip())
TOTAL_REQUESTS = len(TEXT_CORPUS)
# TOTAL_REQUESTS = 5

# 音频保存配置
OUTPUT_AUDIO_DIR = os.path.join(os.path.dirname(__file__), "tts_shuhe_audio_output")
if not os.path.exists(OUTPUT_AUDIO_DIR):
    os.makedirs(OUTPUT_AUDIO_DIR)

# # 测试语料库
# TEXT_CORPUS = [
#     '可以理解，不过欠款是一定要处理的，不还款影响的是您自己，希望您能妥善处理，那先不打扰您了，再见，',
#     '您好，欢迎使用数禾智能语音服务，祝您生活愉快。',
#     '今天天气真不错，适合出门散步。',
#     '请问您需要什么帮助吗？我很乐意为您服务。',
#     '感谢您的耐心等待，我们会尽快为您处理。'
# ]

TestResult = namedtuple("TestResult", ["success", "ttfb", "total_latency", "audio_duration", "rtf", "error_message"])


# --- 压测功能模块 ---

def save_audio_file(task_id: int, audio_duration: float, text: str, audio_data: bytes):
    """将音频数据保存为WAV文件"""
    try:
        timestamp = time.strftime("%Y%m%d_%H%M%S")
        sanitized_text = re.sub(r'[\\/*?:"<>|]', "", text[:20])
        filename = f"SUCCESS_task_{task_id:03d}_{timestamp}_{audio_duration:.3f}s_{sanitized_text}.wav"
        filepath = os.path.join(OUTPUT_AUDIO_DIR, filename)

        # 直接保存WAV格式的数据
        with open(filepath, 'wb') as f:
            f.write(audio_data)

    except Exception as e:
        print(f"[Task {task_id}] 警告: 保存音频文件失败 - {e}")


async def run_single_shuhe_tts_task(task_id: int, text: str, timbre_key: str = DEFAULT_TIMBRE_KEY,
                                   speed: int = DEFAULT_SPEED, volume: int = DEFAULT_VOLUME) -> TestResult:
    """执行单次数禾TTS请求并返回结果"""

    t_start_request = 0
    t_first_audio_byte = 0
    t_end_synthesis = 0
    all_audio_data = bytearray()

    try:
        # 构建配置
        config = {
            "format": AUDIO_FORMAT,
            "sampleRate": str(SAMPLE_RATE),
            "speed": speed,
            "volume": volume
        }

        # 构建WebSocket指令
        start_command = {
            "text": text,
            "config": config,
            "command": "START"
        }
        get_command = {
            "command": "GET_AUDIO",
            "config": {
                "timeSlice": 200
            }
        }

        uri = f"{configs.TTS_SERVER_URL}/{timbre_key}"

        t_start_request = time.perf_counter()

        async with websockets.connect(uri, open_timeout=CONNECTION_TIMEOUT) as websocket:
            # 发送启动指令
            await asyncio.wait_for(websocket.send(json.dumps(start_command)), timeout=IO_TIMEOUT)

            # 发送获取音频指令
            await asyncio.wait_for(websocket.send(json.dumps(get_command)), timeout=IO_TIMEOUT)

            # 接收音频数据
            async for received_message in websocket:
                if isinstance(received_message, bytes):
                    if not t_first_audio_byte:
                        t_first_audio_byte = time.perf_counter()
                    all_audio_data.extend(received_message)
                else:
                    # 处理文本消息，可能是结束信号
                    if "END" in received_message or "COMPLETE" in received_message:
                        t_end_synthesis = time.perf_counter()
                        break

        if not t_end_synthesis:
            t_end_synthesis = time.perf_counter()

        # 转换为WAV格式
        raw_pcm_data = bytes(all_audio_data)
        if raw_pcm_data:
            wav_data = convert_raw_to_wav(raw_pcm_data, CHANNELS, SAMPLE_WIDTH, PLAY_SAMPLE_RATE)
        else:
            wav_data = b''

        # 计算指标
        audio_duration = len(raw_pcm_data) / (PLAY_SAMPLE_RATE * CHANNELS * SAMPLE_WIDTH) if raw_pcm_data else 0
        ttfb = t_first_audio_byte - t_start_request if t_first_audio_byte > 0 else -1
        total_latency = t_end_synthesis - t_start_request if t_end_synthesis > 0 else -1
        rtf = total_latency / audio_duration if audio_duration > 0 and total_latency > 0 else -1

        print(f"[Task {task_id}] 成功完成, RTF: {rtf:.4f}, TTFB: {ttfb:.4f}s, Total Latency: {total_latency:.4f}s, Audio Duration: {audio_duration:.4f}s")

        # 保存音频文件
        if wav_data:
            save_audio_file(task_id, audio_duration, text, wav_data)

        return TestResult(True, ttfb, total_latency, audio_duration, rtf, None)

    except asyncio.TimeoutError:
        error_message = f"Task {task_id} 失败: 网络I/O超时 (>{IO_TIMEOUT}s)"
    except websockets.exceptions.ConnectionClosedError:
        error_message = f"Task {task_id} 失败: WebSocket连接意外关闭"
    except ConnectionRefusedError:
        error_message = f"Task {task_id} 失败: 连接被拒绝"
    except (socket.gaierror, OSError):
        error_message = f"Task {task_id} 失败: DNS解析或网络错误"
    except Exception as e:
        error_message = f"Task {task_id} 失败: 发生未知异常: {type(e).__name__} - {e}"

    return TestResult(False, -1, -1, -1, -1, error_message)


def convert_raw_to_wav(
        pcm_data: bytes,
        channels: int = 1,
        sample_width: int = 2,
        framerate: int = 8000
) -> bytes:
    """
    将原始的PCM数据流转换为WAV格式的字节流。

    :param pcm_data: 原始PCM音频数据
    :param channels: 通道数 (1 for mono, 2 for stereo)
    :param sample_width: 采样宽度（字节数），2 for 16-bit audio
    :param framerate: 采样率 (e.g., 16000, 44100)
    :return: WAV格式的音频字节流
    """
    # 使用BytesIO在内存中创建文件对象
    with io.BytesIO() as wav_file:
        # 使用wave库写入WAV头和数据
        with wave.open(wav_file, 'wb') as wf:
            wf.setnchannels(channels)
            wf.setsampwidth(sample_width)
            wf.setframerate(framerate)
            wf.writeframes(pcm_data)
        # 获取内存中文件的全部内容
        return wav_file.getvalue()


# --- 统计分析功能 ---

def print_statistics(results: list[TestResult]):
    """对测试结果列表进行统计并打印"""
    successful_results = [r for r in results if r.success and r.rtf != -1]

    total_requests = len(results)
    success_count = len(successful_results)

    if total_requests == 0:
        print("\n--- 未执行任何请求 ---")
        return

    success_rate = (success_count / total_requests) * 100 if total_requests > 0 else 0

    print("\n" + "=" * 50)
    print(" " * 15 + "数禾 TTS 并发性能测试统计报告")
    print("=" * 50)
    print(f"并发数： {CONCURRENCY_LEVEL}")
    print(f"总请求数: {total_requests}")
    print(f"成功请求数: {success_count}")
    print(f"成功率: {success_rate:.2f}%")
    print("-" * 50)

    if not successful_results:
        print("所有请求均失败，无性能数据可统计。")

    # 错误统计
    errors = [r.error_message for r in results if not r.success]
    if errors:
        error_counts = Counter(errors)
        print("\n错误类型统计:")
        for error, count in sorted(error_counts.items(), key=lambda item: item[1], reverse=True):
            print(f"- {count}次: {error}")
        print("-" * 50)

    if not successful_results:
        return

    ttfbs = [r.ttfb for r in successful_results if r.ttfb != -1]
    latencies = [r.total_latency for r in successful_results]
    rtfs = [r.rtf for r in successful_results]

    print("指标              |   平均值   |   中位数   |    P90     |    P95     |    P99     |   最小值   |   最大值   ")
    print("-" * 98)

    def format_stats(data):
        if not data: return "      N/A      " * 6
        p90_index = min(int(len(data) * 0.9), len(data) - 1)
        p95_index = min(int(len(data) * 0.95), len(data) - 1)
        p99_index = min(int(len(data) * 0.99), len(data) - 1)
        p90 = sorted(data)[p90_index]
        p95 = sorted(data)[p95_index]
        p99 = sorted(data)[p99_index]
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


# --- 主执行逻辑 ---

async def main():
    """主函数，负责调度并发任务并收集结果"""
    print(f"开始进行数禾TTS并发测试...")
    print(f"并发数: {CONCURRENCY_LEVEL}, 总请求数: {TOTAL_REQUESTS}")
    print(f"连接超时: {CONNECTION_TIMEOUT}s, I/O超时: {IO_TIMEOUT}s")
    print(f"音色: {DEFAULT_TIMBRE_KEY}, 速度: {DEFAULT_SPEED}, 音量: {DEFAULT_VOLUME}")

    semaphore = asyncio.Semaphore(CONCURRENCY_LEVEL)

    async def limited_task_runner(task_id, text):
        async with semaphore:
            return await run_single_shuhe_tts_task(task_id, text, DEFAULT_TIMBRE_KEY, DEFAULT_SPEED, DEFAULT_VOLUME)

    # 创建任务列表
    tasks = [limited_task_runner(i + 1, text) for i, text in enumerate(TEXT_CORPUS[:TOTAL_REQUESTS])]

    start_time = time.time()
    all_results = await asyncio.gather(*tasks)
    end_time = time.time()

    # 保存结果到文件
    timestamp = time.strftime("%Y%m%d_%H%M%S")
    result_file = os.path.join(OUTPUT_AUDIO_DIR, f"shuhe_results_{timestamp}.txt")
    with open(result_file, "w", encoding='utf-8') as f:
        for result in all_results:
            f.write(f"{result}\n")

    total_time = end_time - start_time
    qps = len(tasks) / total_time if total_time > 0 else 0

    print("\n" + "=" * 50)
    print("测试执行摘要")
    print(f"所有 {len(tasks)} 个任务已在 {total_time:.2f} 秒内完成。")
    print(f"系统吞吐率 (QPS): {qps:.2f} requests/sec")

    print_statistics(all_results)


# --- 使用示例 ---
if __name__ == "__main__":
    try:
        print("运行压测模式...")
        asyncio.run(main())
    except KeyboardInterrupt:
        print("\n测试被用户中断。")