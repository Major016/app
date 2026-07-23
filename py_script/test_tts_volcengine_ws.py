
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
from collections import Counter
from dataclasses import dataclass
from typing import Optional, List, NamedTuple
import websockets
from dotenv import load_dotenv

# --- 基本配置 ---

# 配置日志记录 (简化压测过程中的日志输出)
logging.basicConfig(
    level=logging.WARNING,  # 设置为WARNING，避免在压测时输出过多的INFO日志
    format='%(asctime)s - %(levelname)s - %(message)s'
)

# 加载 .env 文件中的环境变量
load_dotenv()

# --- 压测配置 ---

# 火山引擎TTS服务配置
# 从环境变量获取AppID和Token，如果未设置则为空字符串
VOLCANO_TTS_CONFIG = {
    "app_id": os.getenv("VOLCENGINE_APPID", "8902794614"),
    "token": os.getenv("VOLCENGINE_TOKEN", "kIzbxNCvZSCQ8RZxNHmQcpyktaqOgkO4"),
    "host": os.getenv("VOLCENGINE_HOST", "openspeech.bytedance.com"),
    "uri": os.getenv("VOLCENGINE_URI", "wss://openspeech.bytedance.com/api/v3/tts/unidirectional/stream"),
    "speaker":  os.getenv("VOLCENGINE_SPEAKER", "S_ZS5WLC7n1"),
    "resource_id": os.getenv("VOLCENGINE_RESOURCE_ID", "volc.megatts.default"),
    "format": "pcm",
    "sample_rate": 8000,  # 使用pcm格式，建议采样率 8000, 16000 或 24000
}

# 测试负载配置（默认值，可通过命令行参数覆盖）
DEFAULT_CONCURRENCY_LEVEL = 20
DEFAULT_TOTAL_REQUESTS = 1000  # None 表示使用文件内容记录数

# 超时配置
CONNECTION_TIMEOUT = 10.0
IO_TIMEOUT = 180.0  # 单个任务从连接到结束的总超时 (增加到3分钟以适应长文本)

# 测试语料库：读取文本文件并初始化到TEXT_CORPUS列表中
TEXT_CORPUS_FILE = os.path.join(os.path.dirname(__file__), "tts_corpus885=.txt")
TEXT_CORPUS = []
try:
    with open(TEXT_CORPUS_FILE, 'r', encoding='utf-8') as f:
        for line in f:
            line = line.strip()
            # if line:  # 跳过空行
            TEXT_CORPUS.append(line)
except FileNotFoundError:
    # 如果文件不存在，使用默认语料库
    print(f"警告: 语料文件 '{TEXT_CORPUS_FILE}' 未找到, 使用内置的默认语料。")
    TEXT_CORPUS = [
        '想不到时间过得这么快！昨天和你视频聊天，看到你那自豪又满意的笑容，我的心里呀，就如同喝了一瓶蜜一样甜呢！真心为你开心呢！',
        '可以理解，不过欠款是一定要处理的，不还款影响的是您自己，希望您能妥善处理，那先不打扰您了，再见，',
        '您好，欢迎使用火山引擎智能语音服务，祝您生活愉快。',
        '今天天气真不错，适合出门散步。',
        '请问您需要什么帮助吗？我很乐意为您服务。',
        '感谢您的耐心等待，我们会尽快为您处理。'
    ]

MAX_CORPUS_SIZE = len(TEXT_CORPUS)

# 音频保存配置
OUTPUT_AUDIO_DIR = os.path.join(os.path.dirname(__file__), "tts_volcano_audio_output")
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
# 1. 火山引擎TTS协议封装模块 (函数式)
# ======================================================================

# --- 协议常量 ---
PROTOCOL_VERSION = 0b0001
DEFAULT_HEADER_SIZE = 0b0001
FULL_CLIENT_REQUEST = 0b0001
AUDIO_ONLY_RESPONSE = 0b1011
FULL_SERVER_RESPONSE = 0b1001
ERROR_INFORMATION = 0b1111
MSG_TYPE_FLAG_WITH_EVENT = 0b100
SERIALIZATION_JSON = 0b0001
COMPRESSION_NO = 0b0000
EVENT_TTS_RESPONSE = 352
EVENT_TTS_SENTENCE_START = 350
EVENT_TTS_SENTENCE_END = 351
EVENT_SessionFinished = 152  # <--- FIX: Added the missing constant for the session finished event


@dataclass
class _Header:
    """协议头部"""
    protocol_version: int
    header_size: int
    message_type: int
    message_type_specific_flags: int
    serialization_method: int
    message_compression: int
    reserved: int


@dataclass
class _ResponseData:
    """解析后的响应数据"""
    header: _Header
    event: int = 0
    session_id: Optional[str] = None
    error_code: int = 0
    payload: Optional[bytes] = None
    payload_json: Optional[dict] = None


def _build_request_bytes(text: str, req_id: str, tts_config: dict) -> bytes:
    """构建初始的TTS请求二进制数据"""
    header = bytes([
        (PROTOCOL_VERSION << 4) | DEFAULT_HEADER_SIZE,
        (FULL_CLIENT_REQUEST << 4) | 0,
        (SERIALIZATION_JSON << 4) | COMPRESSION_NO,
        0
    ])
    ssml = ""
    if text.startswith("<speak>"):
        ssml = text
        text =  ""

    payload_json = {
        "user": {"uid": req_id},
        "req_params": {
            "ssml": ssml,
            "text": text,
            "speaker": tts_config["speaker"],
            "audio_params": {
                "format": tts_config["format"],
                "sample_rate": tts_config["sample_rate"],
                "enable_timestamp": False,
            },
        },
    }
    payload_bytes = json.dumps(payload_json).encode('utf-8')
    payload_size_bytes = len(payload_bytes).to_bytes(4, 'big')
    return header + payload_size_bytes + payload_bytes


def _parse_response(data: bytes) -> _ResponseData:
    """解析服务器返回的二进制数据"""
    header_obj = _Header(
        protocol_version=(data[0] >> 4) & 0x0F, header_size=data[0] & 0x0F,
        message_type=(data[1] >> 4) & 0x0F, message_type_specific_flags=data[1] & 0x0F,
        serialization_method=(data[2] >> 4) & 0x0F, message_compression=data[2] & 0x0F,
        reserved=data[3]
    )
    response = _ResponseData(header=header_obj)
    offset = 4

    def read_content(offset: int) -> tuple[str, int]:
        size = int.from_bytes(data[offset:offset + 4], "big")
        offset += 4
        content = data[offset:offset + size].decode('utf-8')
        offset += size
        return content, offset

    if header_obj.message_type_specific_flags == MSG_TYPE_FLAG_WITH_EVENT:
        response.event = int.from_bytes(data[offset:offset + 4], "big")
        offset += 4
        response.session_id, offset = read_content(offset)
        if response.event == EVENT_TTS_RESPONSE:
            payload_size = int.from_bytes(data[offset:offset + 4], "big")
            offset += 4
            response.payload = data[offset:offset + payload_size]
        elif response.event in [EVENT_TTS_SENTENCE_START, EVENT_TTS_SENTENCE_END, EVENT_SessionFinished]:
            # This logic now correctly handles parsing the payload for multiple event types
            payload_str, _ = read_content(offset)
            try:
                response.payload_json = json.loads(payload_str)
            except json.JSONDecodeError:
                response.payload_json = {"payload": payload_str} # Handle non-json payloads
    elif header_obj.message_type == ERROR_INFORMATION:
        response.error_code = int.from_bytes(data[offset:offset + 4], "big")
    return response


# ======================================================================
# 2. 异步TTS压测任务模块
# ======================================================================

def save_audio_file(task_id: int, audio_duration: float, text: str, audio_data: bytes):
    """将PCM音频数据保存为WAV文件"""
    try:
        timestamp = time.strftime("%Y%m%d_%H%M%S")
        sanitized_text = re.sub(r'[\\/*?:"<>|]', "", text[:30]) # Increased length for better identification
        filename = f"SUCCESS_task_{task_id:03d}_{timestamp}_{audio_duration:.3f}s_{sanitized_text}.wav"
        filepath = os.path.join(OUTPUT_AUDIO_DIR, filename)

        with wave.open(filepath, 'wb') as wf:
            wf.setnchannels(1)  # 单声道
            wf.setsampwidth(2)  # 16-bit
            wf.setframerate(VOLCANO_TTS_CONFIG['sample_rate'])
            wf.writeframes(audio_data)

    except Exception as e:
        print(f"[Task {task_id}] 警告: 保存音频文件失败 - {e}")


async def run_single_volcano_tts_task(task_id: int,  text: str, tts_config: dict) -> TestResult:
    """执行单次火山TTS请求并返回结果"""
    req_id = f"{task_id}-{uuid.uuid4()}"
    audio_chunks = []
    t_start_request = 0
    t_first_audio_byte = 0
    t_end_synthesis = 0

    ws_headers = {
        "X-Api-App-Id": tts_config["app_id"],
        "X-Api-Access-Key": tts_config["token"],
        "X-Api-Resource-Id": tts_config["resource_id"], #"volc.service_type.10029", # Resource ID for this TTS service
        "X-Api-App-Key": "aGjiRDfUWi",
    }

    try:
        async with websockets.connect(
                tts_config['uri'],
                extra_headers=ws_headers,
                open_timeout=CONNECTION_TIMEOUT
        ) as ws:
            request_bytes = _build_request_bytes(text, req_id, tts_config)
            t_start_request = time.perf_counter()
            await ws.send(request_bytes)

            # --- CORRECTED LOOP LOGIC ---
            async for message in ws:
                resp = _parse_response(message)

                if resp.event == EVENT_TTS_RESPONSE and resp.payload:
                    if not t_first_audio_byte:
                        t_first_audio_byte = time.perf_counter()
                    audio_chunks.append(resp.payload)
                elif resp.event == EVENT_SessionFinished:
                    # FIX: This is the correct final message. Break the loop to prevent deadlock.
                    break
                elif resp.header.message_type == ERROR_INFORMATION:
                    raise ConnectionAbortedError(f"服务器返回错误码: {resp.error_code}, SessionID: {resp.session_id}")
                # All other events (like SentenceStart/End) are safely ignored,
                # which fixes the incomplete audio issue for long texts.

            t_end_synthesis = time.perf_counter()

        full_audio_data = b''.join(audio_chunks)
        audio_duration = len(full_audio_data) / (tts_config['sample_rate'] * 1 * 2) if full_audio_data else 0
        ttfb = t_first_audio_byte - t_start_request if t_first_audio_byte > 0 else -1
        total_latency = t_end_synthesis - t_start_request if t_end_synthesis > 0 else -1
        rtf = total_latency / audio_duration if audio_duration > 0 and total_latency > 0 else -1

        print(
            f"[Task {task_id}] 成功完成, RTF: {rtf:.4f}, TTFB: {ttfb:.4f}s, Total Latency: {total_latency:.4f}s, Audio Duration: {audio_duration:.4f}s")

        if full_audio_data:
            save_audio_file(task_id, audio_duration, text, full_audio_data)

        return TestResult(True, ttfb, total_latency, audio_duration, rtf, "")

    except Exception as e:
        error_message = f"Task {task_id} 失败: {type(e).__name__} - {e}"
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
    print(" " * 15 + "火山引擎 TTS 并发性能测试统计报告")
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
# 4. 主执行逻辑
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

    if total_requests is None:
        total_requests = MAX_CORPUS_SIZE

    # 确保请求总数不超过语料库大小
    total_requests = min(total_requests, MAX_CORPUS_SIZE)

    return concurrency_level, total_requests


async def main():
    """主函数，负责调度并发任务并收集结果"""
    concurrency_level, total_requests = parse_command_line_args()

    print(f"开始进行火山引擎TTS并发测试...")
    print(f"并发数: {concurrency_level}, 总请求数: {total_requests}")
    print(f"连接超时: {CONNECTION_TIMEOUT}s, I/O超时: {IO_TIMEOUT}s")
    print(f"语料库总数: {MAX_CORPUS_SIZE}")
    print(f"音频格式: {VOLCANO_TTS_CONFIG['format']}, 采样率: {VOLCANO_TTS_CONFIG['sample_rate']}")
    print(f"使用参数说明: python {os.path.basename(__file__)} [并发数] [请求总数]")

    if not VOLCANO_TTS_CONFIG["app_id"] or not VOLCANO_TTS_CONFIG["token"]:
        print("\n错误: 环境变量 'VOLCENGINE_APPID' 和 'VOLCENGINE_TOKEN' 未设置。")
        print("请创建 .env 文件并填入凭证，或直接在脚本中配置。程序退出。")
        return

    semaphore = asyncio.Semaphore(concurrency_level)

    async def limited_task_runner(task_id: int, text: str):
        async with semaphore:
            # 使用 wait_for 实现整体IO超时控制
            try:
                return await asyncio.wait_for(
                    run_single_volcano_tts_task(task_id, text, VOLCANO_TTS_CONFIG),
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
    result_file = os.path.join(OUTPUT_AUDIO_DIR, f"volcano_results_{timestamp}.txt")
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
