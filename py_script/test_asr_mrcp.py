import asyncio
import base64
import hmac
import hashlib
import uuid
import urllib.parse
import json
import requests
import datetime
import time
import threading
import os
import re
import random
import statistics
import socket
import wave
from collections import namedtuple, Counter
from typing import List, NamedTuple

# pip install websocket-client
import websocket

# --- 配置参数 ---

# Token获取配置 (仅公有云需要填写AK/SK)
TOKEN_CONFIG = {
    "AccessKeyId": "xxxxxxxxxxxxxxxxxxxxxxxx",
    "AccessKeySecret": "xxxxxxxxxxxxxxxxxxxxxxxx",
    "Domain": "nls-meta.cn-shanghai.aliyuncs.com"
}

# ASR服务配置
ASR_CONFIG = {
    "url": "wss://nls-gateway.cn-shanghai.aliyuncs.com/ws/v1",
    "appkey": "rMGlYmdFuNvv6MGV",  # 如果是私有云，这里应为 "default"
    "format": "pcm",
    "sample_rate": 8000,
    "enable_punctuation_prediction": True,
    "enable_inverse_text_normalization": True
}

# 测试负载配置（默认值，可通过命令行参数覆盖）
DEFAULT_CONCURRENCY_LEVEL = 1
DEFAULT_TOTAL_REQUESTS = None  # None表示使用目录下所有音频文件

# 超时与重试配置
CONNECTION_TIMEOUT = 10.0
IO_TIMEOUT = 60.0  # ASR可能需要更长的IO超时时间

# 音频语料库配置
ASR_AUDIO_DIR = os.path.join(os.path.dirname(__file__), "asr_corpus")
if not os.path.exists(ASR_AUDIO_DIR):
    os.makedirs(ASR_AUDIO_DIR)

# 识别结果保存目录
OUTPUT_RESULT_DIR = os.path.join(os.path.dirname(__file__), "asr_mrcp_result_output")
if not os.path.exists(OUTPUT_RESULT_DIR):
    os.makedirs(OUTPUT_RESULT_DIR)

# 检查音频文件，如果不存在则创建一个虚拟文件
AUDIO_CORPUS = [os.path.join(ASR_AUDIO_DIR, f) for f in os.listdir(ASR_AUDIO_DIR) if f.endswith('.wav')]
if not AUDIO_CORPUS:
    print(f"警告: 目录 '{ASR_AUDIO_DIR}' 中没有找到 .wav 文件。")
    dummy_file_path = os.path.join(ASR_AUDIO_DIR, "dummy_audio_8k.wav")
    try:
        with wave.open(dummy_file_path, 'wb') as wf:
            wf.setnchannels(1)
            wf.setsampwidth(2)
            wf.setframerate(8000)
            wf.writeframes(b'\x00\x00' * 8000)  # 1秒静音
        AUDIO_CORPUS.append(dummy_file_path)
        print(f"已自动创建测试文件: {dummy_file_path}")
    except Exception as e:
        print(f"错误：创建虚拟音频文件失败: {e}")

MAX_CORPUS_SIZE = len(AUDIO_CORPUS)

TestResult = NamedTuple("TestResult", [
    ("success", bool),
    ("ttfr", float),  # Time To First Result
    ("total_latency", float),
    ("audio_duration", float),
    ("rtf", float),
    ("recognized_text", str),
    ("error_message", str)
])


# ======================================================================
# 1. 阿里云POP网关Token获取模块 (与TTS脚本完全相同)
# ======================================================================
class AliCloudTokenFetcher:
    def __init__(self, access_key_id, access_key_secret, domain):
        self.access_key_id = access_key_id
        self.access_key_secret = access_key_secret
        self.domain = domain

    def get_token(self):
        url = f"https://{self.domain}/"
        params = {
            'Action': 'CreateToken', 'Format': 'JSON', 'Version': '2019-02-28',
            'AccessKeyId': self.access_key_id, 'SignatureMethod': 'HMAC-SHA1',
            'Timestamp': datetime.datetime.utcnow().strftime('%Y-%m-%dT%H:%M:%SZ'),
            'SignatureVersion': '1.0', 'SignatureNonce': str(uuid.uuid4())
        }
        sorted_params = sorted(params.items(), key=lambda x: x[0])
        canonicalized_query_string = urllib.parse.urlencode(sorted_params)
        string_to_sign = 'POST' + '&' + urllib.parse.quote_plus('/') + '&' + urllib.parse.quote_plus(
            canonicalized_query_string)
        secret = self.access_key_secret + '&'
        h = hmac.new(secret.encode('utf-8'), string_to_sign.encode('utf-8'), hashlib.sha1)
        signature = base64.b64encode(h.digest()).strip()
        params['Signature'] = signature
        try:
            response = requests.post(url, params=params, timeout=10)
            response.raise_for_status()
            response_json = response.json()
            if 'Token' in response_json and 'Id' in response_json['Token']:
                print("成功获取Token!")
                return response_json['Token']['Id']
            else:
                print(f"获取Token失败，状态码: {response.status_code}, 响应: {response.text}")
                return None
        except requests.exceptions.RequestException as e:
            print(f"请求Token时发生网络错误: {e}")
            if e.response is not None:
                print(f"错误响应内容: {e.response.text}")
            return None


# ======================================================================
# 2. 异步MRCP ASR客户端（用于压测）
# ======================================================================

# ======================================================================
# 2. 异步MRCP ASR客户端（用于压测） - 已修复版本
# ======================================================================

async def run_single_mrcp_asr_task(task_id: int, audio_filepath: str, token: str) -> TestResult:
    """执行单次MRCP ASR请求并返回结果"""

    t_start_request = 0
    t_first_result = 0
    t_end_recognition = 0
    recognition_completed = False
    error_occurred = False
    error_message = ""
    final_text_result = ""

    # 【新增】用于同步的Event，确保收到服务端确认后再发送音频
    ready_to_send_audio = threading.Event()

    # 从WAV文件获取音频时长
    try:
        with wave.open(audio_filepath, 'rb') as wf:
            frames = wf.getnframes()
            rate = wf.getframerate()
            audio_duration = frames / float(rate)
    except Exception as e:
        return TestResult(False, -1, -1, -1, -1, "", f"读取音频文件失败: {e}")

    def on_open(ws):
        nonlocal t_start_request
        t_start_request = time.perf_counter()

        start_request = {
            "header": {
                "appkey": ASR_CONFIG['appkey'],
                "namespace": "SpeechTranscriber",
                "name": "StartTranscription",
                "task_id": str(uuid.uuid4()).replace('-', ''),
                "message_id": str(uuid.uuid4()).replace('-', '')
            },
            "payload": {
                "format": ASR_CONFIG.get('format', 'pcm'),
                "sample_rate": ASR_CONFIG.get('sample_rate', 8000),
                "enable_punctuation_prediction": ASR_CONFIG.get('enable_punctuation_prediction', False),
                "enable_inverse_text_normalization": ASR_CONFIG.get('enable_inverse_text_normalization', False)
            },
            "context": {
                "sdk": {"name": "mrcp-python-sdk", "version": "1.0.0"}
            }
        }
        ws.send(json.dumps(start_request))

        # 【修改】启动音频发送线程，并传入Event对象
        threading.Thread(target=send_audio_data, args=(ws, ready_to_send_audio)).start()

    # 【修改】send_audio_data函数增加了Event参数
    def send_audio_data(ws, ready_event):
        """等待信号后，读取并发送音频数据"""
        # 等待on_message收到TranscriptionStarted信号，设置5秒超时
        is_ready = ready_event.wait(timeout=5)

        if not is_ready:
            print(f"[Task {task_id}] 错误: 等待服务器 'TranscriptionStarted' 信号超时")
            nonlocal error_occurred, error_message, recognition_completed
            error_occurred = True
            error_message = "ASR任务失败: 等待服务器就绪信号超时"
            recognition_completed = True
            ws.close()
            return

        try:
            with wave.open(audio_filepath, 'rb') as wf:
                chunk_size = 8000
                while True:
                    # 检查连接是否仍然存活
                    if not ws.sock or not ws.sock.connected:
                        break
                    data = wf.readframes(chunk_size // 2)
                    if not data:
                        break
                    ws.send(data, websocket.ABNF.OPCODE_BINARY)
                    time.sleep(0.1)

            # 发送结束指令
            stop_request = {
                "header": {
                    "appkey": ASR_CONFIG['appkey'],
                    "namespace": "SpeechTranscriber",
                    "name": "StopTranscription",
                    "task_id": json.loads(ws.last_sent_text)['header']['task_id'],
                    "message_id": str(uuid.uuid4()).replace('-', '')
                }
            }
            if ws.sock and ws.sock.connected:
                ws.send(json.dumps(stop_request))
        except Exception as e:
            # 这里的异常通常是连接已关闭，是结果而非原因，可以忽略或仅作调试记录
            # print(f"[Task {task_id}] 音频发送线程退出: {e}")
            pass

    def on_message(ws, message):
        nonlocal t_first_result, t_end_recognition, recognition_completed, final_text_result
        try:
            response_json = json.loads(message)
            header = response_json.get('header', {})
            name = header.get('name')

            # 【新增】处理服务器就绪消息
            if name == "TranscriptionStarted":
                # 收到此消息，表示服务器已准备好接收音频
                ready_to_send_audio.set()  # 释放等待的Event，允许音频线程开始发送
                return

            if name in ["TranscriptionResultChanged", "SentenceEnd"]:
                if not t_first_result:
                    t_first_result = time.perf_counter()
                if name == "SentenceEnd":
                    final_text_result += response_json.get('payload', {}).get('result', '')

            elif name == "TranscriptionCompleted":
                recognition_completed = True
                t_end_recognition = time.perf_counter()
                ws.close()
            elif name == "TaskFailed":
                nonlocal error_occurred, error_message
                error_occurred = True
                print(f"error:{response_json}")
                error_message = f"ASR任务失败: {response_json.get('payload', {}).get('message', 'Unknown error')}"
                # 如果任务失败，也需要设置Event，防止音频发送线程永久阻塞
                if not ready_to_send_audio.is_set():
                    ready_to_send_audio.set()
                recognition_completed = True
                ws.close()
        except (json.JSONDecodeError, AttributeError):
            pass

    def on_error(ws, error):
        nonlocal error_occurred, error_message, recognition_completed
        error_occurred = True
        error_message = f"WebSocket错误: {error}"
        if not ready_to_send_audio.is_set():
            ready_to_send_audio.set()  # 发生错误时，也释放Event
        recognition_completed = True

    def on_close(ws, close_status_code, close_msg):
        nonlocal recognition_completed
        if not recognition_completed:
            recognition_completed = True
        if not ready_to_send_audio.is_set():
            ready_to_send_audio.set()  # 关闭时，也释放Event

    try:
        handshake_header = {"X-NLS-Token": token}
        ws = websocket.WebSocketApp(
            ASR_CONFIG['url'], header=handshake_header,
            on_open=on_open, on_message=on_message, on_error=on_error, on_close=on_close
        )
        ws.last_sent_text = ''

        def custom_send(data, opcode=websocket.ABNF.OPCODE_TEXT):
            if opcode == websocket.ABNF.OPCODE_TEXT:
                ws.last_sent_text = data
            return ws.send_orig(data, opcode)

        ws.send_orig = ws.send
        ws.send = custom_send

        wst = threading.Thread(target=ws.run_forever)
        wst.daemon = True
        wst.start()

        start_wait = time.time()
        while not recognition_completed and (time.time() - start_wait) < IO_TIMEOUT:
            await asyncio.sleep(0.1)

        if not recognition_completed:
            error_occurred = True
            error_message = f"Task {task_id} 超时 (>{IO_TIMEOUT}s)"
            ws.close()

        if error_occurred:
            return TestResult(False, -1, -1, audio_duration, -1, "", error_message)

        ttfr = t_first_result - t_start_request if t_first_result > 0 else -1
        total_latency = t_end_recognition - t_start_request if t_end_recognition > 0 else -1
        rtf = total_latency / audio_duration if audio_duration > 0 and total_latency > 0 else -1

        print(
            f"[Task {task_id}] 成功完成, RTF: {rtf:.4f}, TTFR: {ttfr:.4f}s, Latency: {total_latency:.4f}s, Audio: {os.path.basename(audio_filepath)}")

        return TestResult(True, ttfr, total_latency, audio_duration, rtf, final_text_result.strip(), None)

    except Exception as e:
        error_message = f"Task {task_id} 失败: 发生未知异常: {type(e).__name__} - {e}"
        return TestResult(False, -1, -1, audio_duration, -1, "", error_message)


# ======================================================================
# 3. 统计分析功能 (与TTS脚本类似，调整了指标名称)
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
    print(" " * 15 + "MRCP ASR 并发性能测试统计报告")
    print("=" * 50)
    print(f"并发数： {concurrency_level}")
    print(f"总请求数: {total_requests}")
    print(f"成功请求数: {success_count}")
    print(f"成功率: {success_rate:.2f}%")
    print("-" * 50)

    if not successful_results:
        print("所有请求均失败，无性能数据可统计。")

    errors = [r.error_message for r in results if not r.success]
    if errors:
        error_counts = Counter(errors)
        print("\n错误类型统计:")
        for error, count in sorted(error_counts.items(), key=lambda item: item[1], reverse=True):
            print(f"- {count}次: {error}")
        print("-" * 50)

    if not successful_results:
        return

    ttfrs = [r.ttfr for r in successful_results if r.ttfr != -1]
    latencies = [r.total_latency for r in successful_results]
    rtfs = [r.rtf for r in successful_results]

    print(
        "指标              |   平均值   |   中位数   |    P90     |    P95     |    P99     |   最小值   |   最大值   ")
    print("-" * 98)

    def format_stats(data):
        if not data: return "      N/A      " * 7
        data_sorted = sorted(data)
        p90 = data_sorted[min(int(len(data_sorted) * 0.9), len(data_sorted) - 1)]
        p95 = data_sorted[min(int(len(data_sorted) * 0.95), len(data_sorted) - 1)]
        p99 = data_sorted[min(int(len(data_sorted) * 0.99), len(data_sorted) - 1)]
        return (f"{statistics.mean(data):^12.4f}|"
                f"{statistics.median(data):^12.4f}|"
                f"{p90:^12.4f}|"
                f"{p95:^12.4f}|"
                f"{p99:^12.4f}|"
                f"{min(data):^12.4f}|"
                f"{max(data):^12.4f}")

    print(f"首结果时延 (TTFR, s)| {format_stats(ttfrs)}")
    print(f"总耗时 (Latency, s) | {format_stats(latencies)}")
    print(f"实时率 (RTF)        | {format_stats(rtfs)}")
    print("=" * 50)


# ======================================================================
# 4. 主执行逻辑 (与TTS脚本类似)
# ======================================================================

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
                print(f"警告: 请求总数必须大于0，使用音频文件数 {MAX_CORPUS_SIZE}")
        except ValueError:
            print(f"警告: 请求总数参数无效，使用音频文件数 {MAX_CORPUS_SIZE}")
            total_requests = MAX_CORPUS_SIZE

    if total_requests is None:
        total_requests = MAX_CORPUS_SIZE
    elif total_requests > MAX_CORPUS_SIZE:
        print(f"警告: 请求总数({total_requests})超过文件数({MAX_CORPUS_SIZE})，将使用文件数。")
        total_requests = MAX_CORPUS_SIZE

    return concurrency_level, total_requests


async def main():
    """主函数，负责调度并发任务并收集结果"""
    concurrency_level, total_requests = parse_command_line_args()

    print(f"开始进行MRCP ASR并发测试...")
    print(f"并发数: {concurrency_level}, 总请求数: {total_requests}")
    print(f"连接超时: {CONNECTION_TIMEOUT}s, I/O超时: {IO_TIMEOUT}s")
    print(f"音频语料库总数: {MAX_CORPUS_SIZE}")
    print(f"使用参数说明: python {os.path.basename(__file__)} [并发数] [请求总数]")

    is_private_cloud = ASR_CONFIG['appkey'].lower() == 'default'
    auth_token = ""
    if is_private_cloud:
        print("检测到私有云配置，使用 'default' Token。")
        auth_token = "default"
    else:
        print("检测到公有云配置，正在获取动态Token...")
        fetcher = AliCloudTokenFetcher(
            TOKEN_CONFIG['AccessKeyId'], TOKEN_CONFIG['AccessKeySecret'], TOKEN_CONFIG['Domain']
        )
        auth_token = fetcher.get_token()

    if not auth_token:
        print("无法获取Token，程序退出。")
        return

    print(f"Token获取成功: {auth_token[:20]}...")

    semaphore = asyncio.Semaphore(concurrency_level)

    async def limited_task_runner(task_id, audio_file):
        async with semaphore:
            return await run_single_mrcp_asr_task(task_id, audio_file, auth_token)

    # 如果请求数多于文件数，循环使用音频文件
    tasks_to_run = (AUDIO_CORPUS * (total_requests // len(AUDIO_CORPUS) + 1))[:total_requests]
    tasks = [limited_task_runner(i + 1, audio_file) for i, audio_file in enumerate(tasks_to_run)]

    start_time = time.time()
    all_results = await asyncio.gather(*tasks)
    end_time = time.time()

    timestamp = time.strftime("%Y%m%d_%H%M%S")
    result_file = os.path.join(OUTPUT_RESULT_DIR, f"asr_results_{timestamp}_C{concurrency_level}_N{total_requests}.txt")
    with open(result_file, "w", encoding='utf-8') as f:
        f.write("Success\tTTFR\tLatency\tAudioDuration\tRTF\tRecognizedText\tErrorMessage\n")
        for r in all_results:
            f.write(
                f"{r.success}\t{r.ttfr:.4f}\t{r.total_latency:.4f}\t{r.audio_duration:.4f}\t{r.rtf:.4f}\t{r.recognized_text}\t{r.error_message}\n")
    print(f"\n详细结果已保存至: {result_file}")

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