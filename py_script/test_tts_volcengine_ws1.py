# coding=utf-8
import asyncio
import json
import logging
import os
import time
from dataclasses import dataclass
from typing import Optional

import aiofiles
import websockets
from dotenv import load_dotenv

# 配置日志记录
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(levelname)s - %(message)s'
)
# 如果需要详细的 websockets 调试信息，可以取消下面这行的注释
# logging.getLogger("websockets").setLevel(logging.DEBUG)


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


class VolcanoTTSClient:
    """
    火山引擎流式语音合成 WebSocket 客户端
    封装了二进制协议的打包和解包过程
    """
    # --- 协议常量 ---
    # 版本和头部大小
    PROTOCOL_VERSION = 0b0001
    DEFAULT_HEADER_SIZE = 0b0001
    # 消息类型
    FULL_CLIENT_REQUEST = 0b0001
    AUDIO_ONLY_RESPONSE = 0b1011
    FULL_SERVER_RESPONSE = 0b1001
    ERROR_INFORMATION = 0b1111
    # 消息类型特定标志
    MSG_TYPE_FLAG_WITH_EVENT = 0b100
    # 序列化和压缩
    SERIALIZATION_JSON = 0b0001
    COMPRESSION_NO = 0b0000
    # 事件类型
    EVENT_NONE = 0
    EVENT_TTS_RESPONSE = 352
    EVENT_TTS_SENTENCE_START = 350
    EVENT_TTS_SENTENCE_END = 351

    def __init__(self, app_id: str, token: str, speaker: str):
        self.app_id = app_id
        self.token = token
        self.speaker = speaker
        self.host = "openspeech.bytedance.com"
        self.uri = f"wss://{self.host}/api/v3/tts/unidirectional/stream"

    def _build_request_bytes(self, text: str) -> bytes:
        """构建初始的TTS请求二进制数据"""
        # 1. 协议头
        header = bytes([
            (self.PROTOCOL_VERSION << 4) | self.DEFAULT_HEADER_SIZE,
            (self.FULL_CLIENT_REQUEST << 4) | 0,
            (self.SERIALIZATION_JSON << 4) | self.COMPRESSION_NO,
            0
        ])

        # 2. Payload
        import uuid
        uid = str(uuid.uuid4())
        # 打印请求时间和请求ID
        print("请求时间:", time.strftime("%Y-%m-%d %H:%M:%S", time.localtime()))
        print("请求ID:", f"{uid}")
        payload_json = {
            "user": {"uid": uid},
            "req_params": {
                "text": text,
                "speaker": self.speaker,
                "audio_params": {
                    "format": "mp3",
                    "sample_rate": 48000,
                    "enable_timestamp": False,
                },
            },
        }
        payload_bytes = json.dumps(payload_json).encode('utf-8')
        payload_size_bytes = len(payload_bytes).to_bytes(4, 'big')

        return header + payload_size_bytes + payload_bytes

    def _parse_response(self, data: bytes) -> _ResponseData:
        """解析服务器返回的二进制数据"""
        # 1. 解析协议头
        header = _Header(
            protocol_version=(data[0] >> 4) & 0x0F,
            header_size=data[0] & 0x0F,
            message_type=(data[1] >> 4) & 0x0F,
            message_type_specific_flags=data[1] & 0x0F,
            serialization_method=(data[2] >> 4) & 0x0F,
            message_compression=data[2] & 0x0F,
            reserved=data[3]
        )
        response = _ResponseData(header=header)
        offset = 4  # 头部固定4字节

        def read_content(offset: int) -> tuple[str, int]:
            size = int.from_bytes(data[offset:offset + 4], "big")
            offset += 4
            content = data[offset:offset + size].decode('utf-8')
            offset += size
            return content, offset

        # 2. 根据消息类型解析内容
        if header.message_type_specific_flags == self.MSG_TYPE_FLAG_WITH_EVENT:
            response.event = int.from_bytes(data[offset:offset + 4], "big")
            offset += 4
            response.session_id, offset = read_content(offset)

            if response.event == self.EVENT_TTS_RESPONSE:
                payload_size = int.from_bytes(data[offset:offset + 4], "big")
                offset += 4
                response.payload = data[offset:offset + payload_size]
            elif response.event in [self.EVENT_TTS_SENTENCE_START, self.EVENT_TTS_SENTENCE_END]:
                payload_str, _ = read_content(offset)
                response.payload_json = json.loads(payload_str)

        elif header.message_type == self.ERROR_INFORMATION:
            response.error_code = int.from_bytes(data[offset:offset + 4], "big")
            # 可以进一步解析错误信息 payload，此处省略

        return response

    async def synthesize(self, text: str, output_path: str):
        """执行语音合成"""
        logging.info(f"开始合成任务，文本: '{text[:20]}...' -> 输出: {output_path}")
        start_time = time.time()

        ws_headers = {
            "X-Api-App-Id": self.app_id,
            "X-Api-Access-Key": self.token,
            "X-Api-Resource-Id": "volc.service_type.10029",  # volc.service_type.10029、volc.service_type.10048（并发版）
            "X-Api-App-Key": "aGjiRDfUWi",
        }

        try:
            async with websockets.connect(
                self.uri,
                extra_headers=ws_headers,
                ping_interval=None
            ) as ws:
                logging.info("WebSocket 连接成功.")
                # 发送TTS请求
                request_bytes = self._build_request_bytes(text)
                await ws.send(request_bytes)
                logging.info("请求已发送，等待音频数据...")

                audio_received = False
                async with aiofiles.open(output_path, "wb") as f:
                    # 循环接收服务器消息
                    async for message in ws:
                        resp = self._parse_response(message)

                        if resp.event == self.EVENT_TTS_RESPONSE and resp.payload:
                            if not audio_received:
                                first_pkg_time = time.time() - start_time
                                logging.info(f"收到首个音频包，耗时: {first_pkg_time:.3f}s")
                                audio_received = True
                            await f.write(resp.payload)

                        elif resp.event in [self.EVENT_TTS_SENTENCE_START, self.EVENT_TTS_SENTENCE_END]:
                            logging.info(f"收到事件: {resp.event}, SessionID: {resp.session_id}")
                            continue

                        else: # 其他事件（如会话结束）或消息类型，结束接收
                            logging.info("收到结束信号，停止接收。")
                            break
        except Exception as e:
            logging.error(f"发生错误: {e}")
        finally:
            finish_time = time.time() - start_time
            logging.info(f"任务完成，总耗时: {finish_time:.3f}s. 音频文件已保存至 {output_path}")


async def main():
    """主执行函数"""
    # 加载 .env 文件中的环境变量
    load_dotenv()

    # --- 请在此处配置你的参数 ---
    config = {
        "app_id": os.getenv("VOLCENGINE_APPID", ""),
        "token": os.getenv("VOLCENGINE_TOKEN", ""),
        "speaker": "zh_male_beijingxiaoye_emo_v2_mars_bigtts",
        "text": "火山引擎语音合成技术，致力于提供业界领先的、高质量的、服务稳定的语音能力，让您的应用“开口说话”。",
        "output_path": "tts_output2.mp3",
    }

    print("=== Configuration ==="
          f"\n  AppID: {config['app_id']}"
          f"\n  Speaker: {config['speaker']}"
          f"\n=====================")

    if config["app_id"] == "YOUR_APP_ID" or config["token"] == "YOUR_TOKEN":
        logging.error("请在脚本的 main 函数中或 .env 文件中配置你的 AppID 和 Token！")
        return

    client = VolcanoTTSClient(
        app_id=config["app_id"],
        token=config["token"],
        speaker=config["speaker"]
    )
    await client.synthesize(
        text=config["text"],
        output_path=config["output_path"]
    )


if __name__ == "__main__":
    asyncio.run(main())