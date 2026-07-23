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

# TTS服务配置
# 默认音色配置：音量:1~100, 默认为50; 语速:-500~500, 默认为0
# DEFAULT_TIMBRE_KEY = "qingqing"
DEFAULT_TIMBRE_KEY = "zhiya"
DEFAULT_SPEED = 0
DEFAULT_VOLUME = 50
TTS_CONFIG = {
    "url": "wss://nls-gateway.cn-shanghai.aliyuncs.com/ws/v1",
    "appkey": "rMGlYmdFuNvv6MGV",  # 如果是私有云，这里应为 "default"
    "format": "pcm",
    "sample_rate": 8000,
    "voice": DEFAULT_TIMBRE_KEY,
    "volume": DEFAULT_VOLUME,
    "speech_rate": DEFAULT_SPEED,
    "pitch_rate": 0,
    "method": 0
}

# 测试负载配置（默认值，可通过命令行参数覆盖）
DEFAULT_CONCURRENCY_LEVEL = 30
DEFAULT_TOTAL_REQUESTS = None  # None表示使用文件内容记录数

# 超时与重试配置
CONNECTION_TIMEOUT = 10.0
IO_TIMEOUT = 30.0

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
    # 如果文件不存在，使用默认语料库
    # TEXT_CORPUS = [
    #     '可以理解，不过欠款是一定要处理的，不还款影响的是您自己，希望您能妥善处理，那先不打扰您了，再见，',
    #     '您好，欢迎使用阿里云智能语音服务，祝您生活愉快。',
    #     '今天天气真不错，适合出门散步。',
    #     '请问您需要什么帮助吗？我很乐意为您服务。',
    #     '感谢您的耐心等待，我们会尽快为您处理。'
    # ]
    TEXT_CORPUS = [
        '尊敬的客户，目前人工坐席正忙，请稍后再拨',
        '正在为您转接人工，请稍候',
    ]

MAX_CORPUS_SIZE = len(TEXT_CORPUS)

# 音频保存配置
OUTPUT_AUDIO_DIR = os.path.join(os.path.dirname(__file__), "tts_mrcp_audio_output")
if not os.path.exists(OUTPUT_AUDIO_DIR):
    os.makedirs(OUTPUT_AUDIO_DIR)

TestResult = NamedTuple("TestResult", [
       ("success", bool),
       ("ttfb", float),
       ("total_latency", float),
       ("audio_duration", float),
       ("rtf", float),
       ("error_message", str)
   ])

# ======================================================================
# 1. 阿里云POP网关Token获取模块
# ======================================================================
class AliCloudTokenFetcher:
    def __init__(self, access_key_id, access_key_secret, domain):
        self.access_key_id = access_key_id
        self.access_key_secret = access_key_secret
        self.domain = domain
        # 注意：不再需要 self.server_path，直接在方法中构建

    def get_token(self):
        """发送POST请求并携带Action参数获取Token"""

        # 构建完整的URL，包含Action查询参数
        url = f"https://{self.domain}/"

        # 构造请求参数，这是RPC风格
        params = {
            'Action': 'CreateToken',
            'Format': 'JSON',
            'Version': '2019-02-28',
            'AccessKeyId': self.access_key_id,
            'SignatureMethod': 'HMAC-SHA1',
            'Timestamp': datetime.datetime.utcnow().strftime('%Y-%m-%dT%H:%M:%SZ'),
            'SignatureVersion': '1.0',
            'SignatureNonce': str(uuid.uuid4())
        }

        # 对参数进行签名 (类似最开始的GET请求签名方式)
        sorted_params = sorted(params.items(), key=lambda x: x[0])
        canonicalized_query_string = urllib.parse.urlencode(sorted_params)

        string_to_sign = 'POST' + '&' + urllib.parse.quote_plus('/') + '&' + urllib.parse.quote_plus(
            canonicalized_query_string)

        secret = self.access_key_secret + '&'
        h = hmac.new(secret.encode('utf-8'), string_to_sign.encode('utf-8'), hashlib.sha1)
        signature = base64.b64encode(h.digest()).strip()

        # 将签名加入到参数中
        params['Signature'] = signature

        try:
            # 发送POST请求，但参数在URL中编码，body为空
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
# 2. 异步MRCP TTS客户端（用于压测）
# ======================================================================

def save_audio_file(task_id: int, audio_duration: float, text: str, audio_data: bytes):
    """将PCM音频数据保存为WAV文件"""
    try:
        timestamp = time.strftime("%Y%m%d_%H%M%S")
        sanitized_text = re.sub(r'[\\/*?:"<>|]', "", text[:20])
        filename = f"SUCCESS_task_{task_id:03d}_{timestamp}_{audio_duration:.3f}s_{sanitized_text}.wav"
        filepath = os.path.join(OUTPUT_AUDIO_DIR, filename)

        with wave.open(filepath, 'wb') as wf:
            wf.setnchannels(1)  # 单声道
            wf.setsampwidth(2)  # 16-bit
            wf.setframerate(TTS_CONFIG['sample_rate'])
            wf.writeframes(audio_data)

    except Exception as e:
        print(f"[Task {task_id}] 警告: 保存音频文件失败 - {e}")


async def run_single_mrcp_tts_task(task_id: int, text: str, token: str) -> TestResult:
    """执行单次MRCP TTS请求并返回结果"""
    print(f"启动任务:{task_id}……")
    # time.sleep(2)

    audio_chunks = []
    t_start_request = 0
    t_first_audio_byte = 0
    t_end_synthesis = 0
    synthesis_completed = False
    error_occurred = False
    error_message = ""

    def on_open(ws):
        nonlocal t_start_request
        t_start_request = time.perf_counter()

        start_request = {
            "header": {
                "appkey": TTS_CONFIG['appkey'],
                "namespace": "SpeechSynthesizer",
                "name": "StartSynthesis",
                "task_id": str(uuid.uuid4()).replace('-', ''),
                "message_id": str(uuid.uuid4()).replace('-', '')
            },
            "payload": {
                "text": text,
                "format": TTS_CONFIG.get('format', 'pcm'),
                "sample_rate": TTS_CONFIG.get('sample_rate', 8000),
                "voice": TTS_CONFIG.get('voice', 'xiaoyun'),
                "volume": TTS_CONFIG.get('volume', 50),
                "speech_rate": TTS_CONFIG.get('speech_rate', 0),
                "pitch_rate": TTS_CONFIG.get('pitch_rate', 0),
                "method": TTS_CONFIG.get('method', 0)
            },
            "context": {
                "sdk": {
                    "name": "mrcp-python-sdk",
                    "version": "1.0.0"
                }
            }
        }
        ws.send(json.dumps(start_request))

    def on_message(ws, message):
        nonlocal t_first_audio_byte, t_end_synthesis, synthesis_completed

        if isinstance(message, bytes):
            if not t_first_audio_byte:
                t_first_audio_byte = time.perf_counter()
            audio_chunks.append(message)
        else:
            try:
                response_json = json.loads(message)
                header = response_json.get('header', {})
                name = header.get('name')

                if name == "SynthesisCompleted":
                    synthesis_completed = True
                    t_end_synthesis = time.perf_counter()
                    ws.close()
                elif name == "TaskFailed":
                    nonlocal error_occurred, error_message
                    error_occurred = True
                    print(f"error:{response_json}")
                    error_message = f"MRCP任务失败: {response_json.get('payload', {}).get('message', 'Unknown error')}"
                    synthesis_completed = True
                    ws.close()
            except json.JSONDecodeError:
                pass

    def on_error(ws, error):
        nonlocal error_occurred, error_message, synthesis_completed
        error_occurred = True
        error_message = f"WebSocket错误: {error}"
        synthesis_completed = True

    def on_close(ws, close_status_code, close_msg):
        nonlocal synthesis_completed
        synthesis_completed = True

    try:
        # 构造握手头
        handshake_header = {"X-NLS-Token": token}

        ws = websocket.WebSocketApp(
            TTS_CONFIG['url'],
            header=handshake_header,
            on_open=on_open,
            on_message=on_message,
            on_error=on_error,
            on_close=on_close
        )

        # 在线程中运行WebSocket
        wst = threading.Thread(target=ws.run_forever)
        wst.daemon = True
        wst.start()

        # 等待完成或超时
        start_wait = time.time()
        while not synthesis_completed and (time.time() - start_wait) < IO_TIMEOUT:
            await asyncio.sleep(0.1)

        if not synthesis_completed:
            error_occurred = True
            error_message = f"Task {task_id} 超时 (>{IO_TIMEOUT}s)"
            ws.close()

        if error_occurred:
            return TestResult(False, -1, -1, -1, -1, error_message)

        # 计算指标
        full_audio_data = b''.join(audio_chunks)
        audio_duration = len(full_audio_data) / (TTS_CONFIG['sample_rate'] * 1 * 2) if full_audio_data else 0
        ttfb = t_first_audio_byte - t_start_request if t_first_audio_byte > 0 else -1
        total_latency = t_end_synthesis - t_start_request if t_end_synthesis > 0 else -1
        rtf = total_latency / audio_duration if audio_duration > 0 and total_latency > 0 else -1

        print(f"[Task {task_id}] 成功完成, RTF: {rtf:.4f}, TTFB: {ttfb:.4f}s, Total Latency: {total_latency:.4f}s, Audio Duration: {audio_duration:.4f}s")

        # 保存音频文件
        if full_audio_data:
            save_audio_file(task_id, audio_duration, text, full_audio_data)

        return TestResult(True, ttfb, total_latency, audio_duration, rtf, None)

    except Exception as e:
        error_message = f"Task {task_id} 失败: 发生未知异常: {type(e).__name__} - {e}"
        return TestResult(False, -1, -1, -1, -1, error_message)


# ======================================================================
# 3. 统计分析功能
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
    print(" " * 15 + "MRCP TTS 并发性能测试统计报告")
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


# ======================================================================
# 4. 主执行逻辑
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

    print(f"开始进行MRCP TTS并发测试...")
    print(f"并发数: {concurrency_level}, 总请求数: {total_requests}")
    print(f"连接超时: {CONNECTION_TIMEOUT}s, I/O超时: {IO_TIMEOUT}s")
    print(f"语料库总数: {MAX_CORPUS_SIZE}")
    print(f"使用参数说明: python {os.path.basename(__file__)} [并发数] [请求总数]")

    # 根据appkey判断是公有云还是私有云
    is_private_cloud = TTS_CONFIG['appkey'].lower() == 'default'

    auth_token = ""
    if is_private_cloud:
        print("检测到私有云配置，使用 'default' Token。")
        auth_token = "default"
    else:
        print("检测到公有云配置，正在获取动态Token...")
        fetcher = AliCloudTokenFetcher(
            TOKEN_CONFIG['AccessKeyId'],
            TOKEN_CONFIG['AccessKeySecret'],
            TOKEN_CONFIG['Domain']
        )
        auth_token = fetcher.get_token()

    if not auth_token:
        print("无法获取Token，程序退出。")
        return

    print(f"Token获取成功: {auth_token[:20]}...")

    semaphore = asyncio.Semaphore(concurrency_level)

    async def limited_task_runner(task_id, text):
        async with semaphore:
            return await run_single_mrcp_tts_task(task_id, text, auth_token)

    # 创建任务列表
    tasks = [limited_task_runner(i + 1, text) for i, text in enumerate(TEXT_CORPUS[:total_requests])]

    start_time = time.time()
    all_results = await asyncio.gather(*tasks)
    end_time = time.time()

    # 保存结果到文件
    # result_dir = os.path.join(os.path.dirname(__file__), "tts_mrcp_result_output")
    # if not os.path.exists(result_dir):
    #     os.makedirs(result_dir)
    timestamp = time.strftime("%Y%m%d_%H%M%S")
    result_file = os.path.join(OUTPUT_AUDIO_DIR, f"mrcp_results_{timestamp}.txt")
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


if __name__ == "__main__":
    try:
        asyncio.run(main())
    except KeyboardInterrupt:
        print("\n测试被用户中断。")