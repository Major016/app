# coding=utf-8

"""
pip3 install asyncio
pip3 install websockets
pip3 install python-dotenv
pip3 install fastrand
"""

import asyncio
import copy
import json
import os
import logging
import socket
import ssl
import subprocess
import time
import aiofiles
import fastrand
import websockets
from dotenv import load_dotenv
# 【新增】从 websockets 库导入所需的父类
from websockets.legacy.client import WebSocketClientProtocol

# ... [您脚本中所有的常量定义保持不变] ...
# header
PROTOCOL_VERSION = 0b0001
DEFAULT_HEADER_SIZE = 0b0001
# Message Type:
FULL_CLIENT_REQUEST = 0b0001
AUDIO_ONLY_RESPONSE = 0b1011
FULL_SERVER_RESPONSE = 0b1001
ERROR_INFORMATION = 0b1111
# Message Type Specific Flags
MsgTypeFlagWithEvent = 0b100
# Message Serialization
NO_SERIALIZATION = 0b0000
JSON = 0b0001
# Message Compression
COMPRESSION_NO = 0b0000
COMPRESSION_GZIP = 0b0001
# event
EVENT_NONE = 0
EVENT_FinishConnection = 2
EVENT_SessionFinished = 152
EVENT_TTSResponse = 352
EVENT_TTSSentenceStart = 350
EVENT_TTSSentenceEnd = 351

# ... [加载 .env 和打印配置部分保持不变] ...
load_dotenv()
appid = os.getenv("VOLCENGINE_APPID", "")
token = os.getenv("VOLCENGINE_TOKEN", "")
cluster = os.getenv("VOLCENGINE_CLUSTER", "volcano_tts")
voice_type = os.getenv("VOLCENGINE_VOICE_TYPE", "")
host = os.getenv("VOLCENGINE_HOST", "openspeech.bytedance.com")
print("=== Configuration ===")
print(f"AppID: {appid}")
print(f"Token: {token}")
print(f"Cluster: {cluster}")
print(f"Voice Type: {voice_type}")
print(f"Host: {host}")
print("====================")

# ... [您的 logger, Optional, Header, Response 类的定义保持不变] ...
logger = logging.getLogger("websockets.client")
logger.addHandler(logging.StreamHandler())
logger.setLevel(logging.DEBUG)


class Optional:
    def __init__(self, event: int = EVENT_NONE, sessionId: str = None, sequence: int = None):
        self.event = event
        self.sessionId = sessionId
        self.errorCode: int = 0
        self.connectionId: Optional[str] = None
        self.response_meta_json: Optional[str] = None
        self.sequence = sequence

    def as_bytes(self) -> bytes:
        option_bytes = bytearray()
        if self.event != EVENT_NONE:
            option_bytes.extend(self.event.to_bytes(4, "big", signed=True))
        if self.sessionId is not None:
            session_id_bytes = str.encode(self.sessionId)
            size = len(session_id_bytes).to_bytes(4, "big", signed=True)
            option_bytes.extend(size)
            option_bytes.extend(session_id_bytes)
        if self.sequence is not None:
            option_bytes.extend(self.sequence.to_bytes(4, "big", signed=True))
        return option_bytes


class Header:
    def __init__(self, protocol_version=PROTOCOL_VERSION, header_size=DEFAULT_HEADER_SIZE, message_type: int = 0,
                 message_type_specific_flags: int = 0, serial_method: int = NO_SERIALIZATION,
                 compression_type: int = COMPRESSION_NO, reserved_data=0):
        self.header_size = header_size
        self.protocol_version = protocol_version
        self.message_type = message_type
        self.message_type_specific_flags = message_type_specific_flags
        self.serial_method = serial_method
        self.compression_type = compression_type
        self.reserved_data = reserved_data

    def as_bytes(self) -> bytes:
        return bytes([(self.protocol_version << 4) | self.header_size,
                      (self.message_type << 4) | self.message_type_specific_flags,
                      (self.serial_method << 4) | self.compression_type, self.reserved_data])


class Response:
    def __init__(self, header: Header, optional: Optional):
        self.optional = optional
        self.header = header
        self.payload: Optional = None
        self.payload_json: Optional = None

    def __str__(self):
        return super().__str__()


# 【新增】自定义WebSocket协议类，用于捕获响应头
class CustomTTSProtocol(WebSocketClientProtocol):
    """
    一个自定义的WebSocket客户端协议，它会拦截并保存初始握手时的HTTP响应头。
    """

    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        # 初始化一个属性来存放响应头
        self.handshake_response_headers = None

    async def read_response_headers(self) -> None:
        """
        这个方法在 `websockets` 库内部处理握手时会被调用。
        我们重写它，以便在它完成工作后，把结果保存下来。
        """
        # 首先，调用父类的原始方法，让它完成标准的握手响应头读取
        status_code, headers = await super().read_response_headers()

        # 然后，将读取到的 headers 对象保存到我们自己的实例属性中
        self.handshake_response_headers = headers

        # 最后，按要求返回原始结果
        return status_code, headers


# ... [您脚本中所有的辅助函数如 read_res_payload, read_res_content 等保持不变] ...
def read_res_payload(res: bytes, offset: int):
    payload_size = int.from_bytes(res[offset: offset + 4], byteorder="big")
    offset += 4
    payload = res[offset: offset + payload_size]
    offset += payload_size
    return payload, offset


def read_res_content(res: bytes, offset: int):
    content_size = int.from_bytes(res[offset: offset + 4], byteorder="big")
    offset += 4
    content = str(res[offset: offset + content_size], encoding='utf8')
    offset += content_size
    return content, offset


async def run_demo(appId: str, token: str, speaker: str, text: str, output_path: str):
    start_time = time.time()

    # 如果您确认需要使用 Access Key 的方式，请使用下面这种格式
    ws_header = {
        "X-Api-Resource-Id": "volc.service_type.10029", # 请确认Resource-Id是否正确
        "X-Api-Access-Key": token,
        "X-Api-App-Key": "YOUR_APP_KEY", # AppKey也需要提供
    }

    # url = f"wss://{host}/api/v3/tts/unidirectional/stream"
    url = f"wss://openspeech.bytedance.com/api/v3/tts/unidirectional/stream"

    # 【修改】在 websockets.connect 调用中添加 create_protocol 参数
    ws = await websockets.connect(
        url,
        extra_headers=ws_header,
        ping_interval=None,
        create_protocol=CustomTTSProtocol  # 告诉库使用我们自定义的协议类
    )

    # 【新增】在连接成功后，立即检查并打印 LogID
    if hasattr(ws, 'handshake_response_headers') and ws.handshake_response_headers:
        log_id = ws.handshake_response_headers.get('X-Tt-Logid')
        if log_id:
            print(f"\n✅ 成功获取服务端 LogID: {log_id}\n")
        else:
            print("\n⚠️ 警告: 握手响应中未找到 'X-Tt-Logid' 头。\n")
    else:
        print("\n⚠️ 警告: 无法访问握手响应头。\n")

    # 【修改】使用 async with ws: 结构，确保连接在任何情况下都能被正确关闭
    async with ws:
        try:
            await send_text(ws, speaker, text, "")
            async with aiofiles.open(output_path, mode="wb") as output_file:
                while True:
                    # 添加超时以防无限等待
                    message = await asyncio.wait_for(ws.recv(), timeout=30.0)
                    res = parse_response(message, start_time)
                    print_response(res, 'send_text response:')

                    if res.optional.event == EVENT_TTSResponse:
                        if res.payload:
                            await output_file.write(res.payload)
                    # 收到会话结束标志，正常退出循环
                    elif res.optional.event == EVENT_SessionFinished:
                        print("收到会话结束事件，正常退出。")
                        break
                    # 其他事件（如切句）直接忽略
                    elif res.optional.event in [EVENT_TTSSentenceStart, EVENT_TTSSentenceEnd]:
                        continue

            # 在 async with 块的末尾，不再需要手动调用 finish_connection
            # 连接的关闭由 async with 自动处理

        except asyncio.TimeoutError:
            print("错误：等待服务器响应超时。")
        except websockets.exceptions.ConnectionClosed as e:
            print(f"错误：WebSocket连接异常关闭 - Code: {e.code}, Reason: {e.reason}")
        finally:
            # 确保即使发生错误，也能打印最终信息
            print('===> 退出程序')

    finish_time = time.time() - start_time
    print(f"finish in {finish_time:.3f}s")


# ... [您脚本中其余的所有函数定义 print_response, parse_response, diagnose_connection, gen_log_id, send_text, finish_connection, send_event, get_payload_bytes 保持不变] ...
def print_response(res, tag: str):
    print(f'===>{tag} header:{res.header.__dict__}')
    print(f'===>{tag} optional:{res.optional.__dict__}')
    print(f'===>{tag} payload len:{0 if res.payload is None else len(res.payload)}')
    print(f'===>{tag} payload_json:{res.payload_json}')


def parse_response(res, start_time):
    if isinstance(res, str):
        raise RuntimeError(res)
    print("--------------------------- response ---------------------------")
    print("res:", res)
    response = Response(Header(), Optional())
    header = response.header
    num = 0b00001111
    header.protocol_version = res[0] >> 4 & num
    header.header_size = res[0] & 0x0f
    header.message_type = (res[1] >> 4) & num
    header.message_type_specific_flags = res[1] & 0x0f
    header.serialization_method = res[2] >> num
    header.message_compression = res[2] & 0x0f
    header.reserved = res[3]
    offset = 4
    optional = response.optional
    if header.message_type in [FULL_SERVER_RESPONSE, AUDIO_ONLY_RESPONSE]:
        if header.message_type_specific_flags == MsgTypeFlagWithEvent:
            optional.event = int.from_bytes(res[offset:8], byteorder="big")
            offset += 4
            if optional.event == EVENT_NONE:
                return response
            if optional.event == EVENT_SessionFinished:
                optional.sessionId, offset = read_res_content(res, offset)
                optional.response_meta_json, offset = read_res_content(res, offset)
            elif optional.event in [EVENT_TTSSentenceEnd, EVENT_TTSSentenceStart]:
                optional.sessionId, offset = read_res_content(res, offset)
                response.payload_json, offset = read_res_content(res, offset)
            if optional.event == EVENT_TTSResponse:
                print("###### first pkg", time.time() - start_time)
                optional.sessionId, offset = read_res_content(res, offset)
                response.payload, offset = read_res_payload(res, offset)
            print("<<<<event=", optional.event)
            print("<<<<sessionId=", optional.sessionId)
    elif header.message_type == ERROR_INFORMATION:
        optional.errorCode = int.from_bytes(res[offset:offset + 4], "big")
        offset += 4
        response.payload, offset = read_res_payload(res, offset)
    return response


def diagnose_connection(host, port=443):
    # ... (此函数内容不变)
    pass


def gen_log_id():
    # ... (此函数内容不变)
    pass


async def send_text(ws: websockets, speaker: str, text: str, session_id):
    header = Header(message_type=FULL_CLIENT_REQUEST, serial_method=JSON).as_bytes()
    optional = Optional(event=EVENT_NONE, sessionId=None).as_bytes()
    payload = get_payload_bytes(event=EVENT_NONE, text=text, speaker=speaker)
    print("<<<<<payload:", payload, )
    return await send_event(ws, header, optional, payload)


async def finish_connection(ws):
    header = Header(message_type=FULL_CLIENT_REQUEST, message_type_specific_flags=MsgTypeFlagWithEvent,
                    serial_method=JSON).as_bytes()
    optional = Optional(event=EVENT_FinishConnection).as_bytes()
    payload = str.encode('{}')
    return await send_event(ws, header, optional, payload)


async def send_event(ws: websockets, header: bytes, optional: Optional = None, payload: bytes = None):
    full_client_request = bytearray(header)
    if optional is not None:
        full_client_request.extend(optional)
    if payload is not None:
        payload_size = len(payload).to_bytes(4, 'big', signed=True)
        full_client_request.extend(payload_size)
        full_client_request.extend(payload)
    await ws.send(full_client_request)


import uuid

uid = str(uuid.uuid4())
print("请求时间:", time.strftime("%Y-%m-%d %H:%M:%S", time.localtime()))
print("请求ID:", f"{uid}")
request_json = {
    "user": {"uid": uid},
    "req_params": {
        "text": "火山引擎语音合成技术...",
        "speaker": "zh_male_beijingxiaoye_emo_v2_mars_bigtts",
        "audio_params": {"format": "mp3", "sample_rate": 48000}
    }
}


def get_payload_bytes(uid='1234', event=EVENT_NONE, text='', speaker='', audio_format='mp3', audio_sample_rate=48000):
    submit_request_json = copy.deepcopy(request_json)
    submit_request_json["req_params"]["text"] = text
    submit_request_json["req_params"]["speaker"] = speaker
    # 这行代码在您的脚本中是错误的，audio_format不在req_params层级
    # submit_request_json["req_params"]["audio_format"] = audio_format
    submit_request_json["req_params"]["audio_params"]["format"] = audio_format

    print(submit_request_json)
    payload_bytes = str.encode(json.dumps(submit_request_json))
    return payload_bytes


if __name__ == "__main__":
    appId = '8902794614'
    token = 'kIzbxNCvZSCQ8RZxNHmQcpyktaqOgkO4'
    speaker = 'zh_male_beijingxiaoye_emo_v2_mars_bigtts'
    text = '火山引擎语音合成技术，致力于提供业界领先的、高质量的、服务稳定的语音能力，让您的应用“开口说话”。'
    output_path = '单向流式tts.mp3'
    asyncio.run(run_demo(appId, token, speaker, text, output_path))