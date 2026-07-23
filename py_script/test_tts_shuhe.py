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
# from typing import Optional, List, Dict, Any, Tuple
from collections import namedtuple, Counter
from typing import List, NamedTuple
from faker import Faker
fake = Faker('zh_CN')


def replace_placeholders2(text: str) -> str:
    text = re.sub(r"\[.*?\]", lambda _: fake.name()+fake.name(), text)
    return re.sub(r"\{.*?\}", lambda _: fake.name()+fake.name(), text)

def replace_placeholders(text: str) -> str:
    """
    替换字符串中的占位符为随机生成的中文姓名和称谓
    占位符说明：
    - @name: 替换为随机的完整姓名
    - @DXname: 替换为随机的姓氏
    - @gender: 替换为随机的"先生"或"女士"
    - @DXgender: 替换为随机的"先生"或"女士"
    :param text: 包含占位符的原始字符串
    :return: 替换后的字符串
    """
    # 为每个占位符生成随机值
    replacements = {}
    # 检查是否包含 @name 占位符
    if '@name' in text:
        replacements['@name'] = fake.name()
    # 检查是否包含 @DXname 占位符
    if '@DXname' in text:
        replacements['@DXname'] = fake.last_name()
    # 检查是否包含 @gender 占位符
    if '@gender' in text:
        replacements['@gender'] = fake.random_element(elements=('先生', '女士'))
    # 检查是否包含 @DXgender 占位符
    if '@DXgender' in text:
        replacements['@DXgender'] = fake.random_element(elements=('先生', '女士'))
    # 检查是否包含 @CustomerOvdDay 逾期天数 占位符
    if '@CustomerOvdDay' in text:
        replacements['@CustomerOvdDay'] = str(fake.random_int(min=1, max=365))
    # 检查是否包含 @CustomerOvdAmt 逾期金额 占位符
    if '@CustomerOvdAmt' in text:
        replacements['@CustomerOvdAmt'] = '{:.2f}'.format(
            fake.pydecimal(right_digits=2, positive=True, min_value=100.00, max_value=20000.00))
    # 检查是否包含 @CustomerTotalUnpaidAmount 欠款总额 占位符
    if '@CustomerTotalUnpaidAmount' in text:
        replacements['@CustomerTotalUnpaidAmount'] = '{:.2f}'.format(
            fake.pydecimal(right_digits=2, positive=True, min_value=100.00, max_value=20000.00))
    # 检查是否包含 @CustomerAmt 应还金额 占位符
    if '@CustomerAmt' in text:
        replacements['@CustomerAmt'] = str(fake.random_int(min=4, max=40) * 500)
    # 检查是否包含 @credit 可用额度 占位符
    if '@credit' in text:
        replacements['@credit'] = str(fake.random_int(min=4, max=40) * 500)
    # 检查是否包含 @可用额度 占位符
    if '@可用额度' in text:
        replacements['@可用额度'] = str(fake.random_int(min=4, max=40) * 500)
    # 检查是否包含 @渠道 占位符
    if '@渠道' in text:
        replacements['@渠道'] = 'app'
    # 执行替换
    result = text
    for placeholder, value in replacements.items():
        result = result.replace(placeholder, value)
    return result


"""
【AI外呼开场白话术模板-缓存率试算】
电销促动支：85.36%
电销促申完：98.11%
电销整体：89.25%

贷后整体：81.13%

电销+贷后：84.38%
"""

# --- 配置参数 ---

# 服务器配置
class AppConfigs:
    # TTS_SERVER_URL = "ws://gptsovits.apps01.ali-bj-bdsit01.shuheo.net/gptsovits/ws/tts"
    TTS_SERVER_URL = "ws://aitts.apps01.ali-bj-sit03.shuheo.net/aitts/ws/tts"

configs = AppConfigs()

# 测试负载配置（默认值，可通过命令行参数覆盖）
DEFAULT_CONCURRENCY_LEVEL = 10
DEFAULT_TOTAL_REQUESTS = None  # None 表示使用文件内容记录数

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
# DEFAULT_TIMBRE_KEY = "sh_zhuying"
DEFAULT_TIMBRE_KEY = "zhuying"
DEFAULT_SPEED = 0
DEFAULT_VOLUME = 50

# 测试语料库：读取文本文件并初始化到TEXT_CORPUS列表中
TEXT_CORPUS = []
TEXT_CORPUS_FILE = os.path.join(os.path.dirname(__file__), "tts_corpus88.txt")
for i in range(1):
    try:
        with open(TEXT_CORPUS_FILE, 'r', encoding='utf-8') as f:
            for line in f:
                line = line.strip()
                if line:  # 跳过空行
                    # print(line)
                    line = replace_placeholders2(line)
                    TEXT_CORPUS.append(line)
    except FileNotFoundError:
        # 如果文件不存在，使用默认语料库
        TEXT_CORPUS = [
            '可以理解，不过欠款是一定要处理的，不还款影响的是您自己，希望您能妥善处理，那先不打扰您了，再见，',
            '您好，欢迎使用数禾智能语音服务，祝您生活愉快。',
            '今天天气真不错，适合出门散步。',
            '请问您需要什么帮助吗？我很乐意为您服务。',
            '感谢您的耐心等待，我们会尽快为您处理。'
        ]

MAX_CORPUS_SIZE = len(TEXT_CORPUS)

# 音频保存配置
OUTPUT_AUDIO_DIR = os.path.join(os.path.dirname(__file__), "tts_shuhe_audio_output")
if not os.path.exists(OUTPUT_AUDIO_DIR):
    os.makedirs(OUTPUT_AUDIO_DIR)

# 将TEXT_CORPUS列表内容输出到文件中
timestamp = time.strftime("%Y%m%d%H%M%S")
TEXT_CORPUS_FILE = os.path.join(OUTPUT_AUDIO_DIR, f"tts_corpus_{timestamp}.txt")
with open(TEXT_CORPUS_FILE, 'w', encoding='utf-8') as f:
    for line in TEXT_CORPUS:
        f.write(line + '\n')


# # 测试语料库
# TEXT_CORPUS = [
#     '可以理解，不过欠款是一定要处理的，不还款影响的是您自己，希望您能妥善处理，那先不打扰您了，再见，',
#     '您好，欢迎使用数禾智能语音服务，祝您生活愉快。',
#     '今天天气真不错，适合出门散步。',
#     '请问您需要什么帮助吗？我很乐意为您服务。',
#     '感谢您的耐心等待，我们会尽快为您处理。'
# ]

# TestResult = namedtuple("TestResult", ["success", "ttfb", "total_latency", "audio_duration", "rtf", "error_message"])
TestResult = NamedTuple("TestResult", [
       ("success", bool),
       ("ttfb", float),
       ("total_latency", float),
       ("audio_duration", float),
       ("rtf", float),
       ("error_message", str)
   ])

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

def print_statistics(results: list[TestResult], concurrency_level: int):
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
    print(f"并发数： {concurrency_level}")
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

def parse_command_line_args():
    """解析命令行参数"""
    import sys

    concurrency_level = DEFAULT_CONCURRENCY_LEVEL
    total_requests = DEFAULT_TOTAL_REQUESTS

    if len(sys.argv) > 1:
        try:
            concurrency_level = int(sys.argv[1])
            if concurrency_level <= 0:
                concurrency_level = DEFAULT_CONCURRENCY_LEVEL
                print(f"警告: 并发数必须大于0，使用默认值 {DEFAULT_CONCURRENCY_LEVEL}")
        except ValueError:
            print(f"警告: 并发数参数无效，使用默认值 {DEFAULT_CONCURRENCY_LEVEL}")
            concurrency_level = DEFAULT_CONCURRENCY_LEVEL

    if len(sys.argv) > 2:
        try:
            total_requests = int(sys.argv[2])
            if total_requests <= 0:
                total_requests = MAX_CORPUS_SIZE
                print(f"警告: 请求总数必须大于0，使用文件记录数 {MAX_CORPUS_SIZE}")
            elif total_requests > MAX_CORPUS_SIZE:
                total_requests = MAX_CORPUS_SIZE
                print(f"警告: 请求总数超过文件记录数，使用文件记录数 {MAX_CORPUS_SIZE}")
        except ValueError:
            print(f"警告: 请求总数参数无效，使用文件记录数 {MAX_CORPUS_SIZE}")
            total_requests = MAX_CORPUS_SIZE

    if total_requests is None:
        total_requests = MAX_CORPUS_SIZE

    return concurrency_level, total_requests


async def main():
    """主函数，负责调度并发任务并收集结果"""
    # 解析命令行参数
    concurrency_level, total_requests = parse_command_line_args()
    start_time_point = time.strftime('%Y-%m-%d %H:%M:%S')
    print(f"开始进行数禾TTS并发测试...")
    print(f"开始时间: {start_time_point}")
    print(f"并发数: {concurrency_level}, 总请求数: {total_requests}")
    print(f"连接超时: {CONNECTION_TIMEOUT}s, I/O超时: {IO_TIMEOUT}s")
    print(f"语料库总数: {MAX_CORPUS_SIZE}")
    print(f"音色: {DEFAULT_TIMBRE_KEY}, 速度: {DEFAULT_SPEED}, 音量: {DEFAULT_VOLUME}")
    print(f"使用参数说明: python {os.path.basename(__file__)} [并发数] [请求总数]")

    semaphore = asyncio.Semaphore(concurrency_level)

    async def limited_task_runner(task_id, text):
        async with semaphore:
            return await run_single_shuhe_tts_task(task_id, text, DEFAULT_TIMBRE_KEY, DEFAULT_SPEED, DEFAULT_VOLUME)

    # 创建任务列表
    tasks = [limited_task_runner(i + 1, text) for i, text in enumerate(TEXT_CORPUS[:total_requests])]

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

    print_statistics(all_results, concurrency_level)
    print(f"开始时间: {start_time_point}")
    print(f"结束时间: {time.strftime('%Y-%m-%d %H:%M:%S')}")


# --- 使用示例 ---
if __name__ == "__main__":
    try:
        print("运行压测模式...")
        asyncio.run(main())
    except KeyboardInterrupt:
        print("\n测试被用户中断。")
