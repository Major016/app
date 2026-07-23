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

EVENT_FinishConnection = 2  # 上行: client -> server 客户端告诉服务端断开连接，可以对连接进行释放。资源有限，如果不释放

EVENT_SessionFinished = 152 # 下行: server -> client
EVENT_TTSResponse = 352     # 下行: server -> client
# 下行TTS事件
EVENT_TTSSentenceStart = 350 # 这个服务端返回，切句的每一句需要返回

EVENT_TTSSentenceEnd = 351 # 服务端返回，切句返回

# 加载 .env 文件
load_dotenv()

# 从环境变量读取配置
appid = os.getenv("VOLCENGINE_APPID", "")  # 默认值作为后备
token = os.getenv("VOLCENGINE_TOKEN", "")
cluster = os.getenv("VOLCENGINE_CLUSTER", "volcano_tts")
voice_type = os.getenv("VOLCENGINE_VOICE_TYPE", "")
host = os.getenv("VOLCENGINE_HOST", "openspeech.bytedance.com")

# 打印配置信息（可选，用于调试）
print("=== Configuration ===")
print(f"AppID: {appid}")
print(f"Token: {token}")
print(f"Cluster: {cluster}")
print(f"Voice Type: {voice_type}")
print(f"Host: {host}")
print("====================")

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

    # 转成 byte 序列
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
    def __init__(self,
                 protocol_version=PROTOCOL_VERSION,
                 header_size=DEFAULT_HEADER_SIZE,
                 message_type: int = 0,
                 message_type_specific_flags: int = 0,
                 serial_method: int = NO_SERIALIZATION,
                 compression_type: int = COMPRESSION_NO,
                 reserved_data=0):
        self.header_size = header_size
        self.protocol_version = protocol_version
        self.message_type = message_type
        self.message_type_specific_flags = message_type_specific_flags
        self.serial_method = serial_method
        self.compression_type = compression_type
        self.reserved_data = reserved_data
    def as_bytes(self) -> bytes:
        return bytes([
            (self.protocol_version << 4) | self.header_size,
            (self.message_type << 4) | self.message_type_specific_flags,
            (self.serial_method << 4) | self.compression_type,
            self.reserved_data
        ])

class Response:
    def __init__(self, header: Header, optional: Optional):
        self.optional = optional
        self.header = header
        self.payload: Optional = None
        self.payload_json: Optional = None

    def __str__(self):
        return super().__str__()

# 读取 payload
def read_res_payload(res: bytes, offset: int):
    payload_size = int.from_bytes(res[offset: offset + 4], byteorder="big")
    offset += 4
    payload = res[offset: offset + payload_size]
    offset += payload_size
    return payload, offset

# 读取 res 数组某段 字符串内容
def read_res_content(res: bytes, offset: int):
    content_size = int.from_bytes(res[offset: offset + 4], byteorder="big")
    offset += 4
    content = str(res[offset: offset + content_size], encoding='utf8')
    offset += content_size
    return content, offset

async def run_demo(appId: str, token: str, resource_id: str, speaker: str, text: str, ssml: str, output_path: str):
    start_time = time.time()

    ws_header = {
        "X-Api-App-Id": appId,
        "X-Api-Resource-Id": resource_id,
        "X-Api-Access-Key": token,
        "X-Api-App-Key": "aGjiRDfUWi",
    }

    url = f"wss://openspeech.bytedance.com/api/v3/tts/unidirectional/stream"
    ws = await websockets.connect(
        url, extra_headers=ws_header, ping_interval=None
    )
    # async with ws:
    #     await send_text(ws, speaker, text, "")
    #     async with aiofiles.open(output_path, mode="wb") as output_file:
    #         while True:
    #             res = parse_response(await ws.recv(), start_time)
    #             print_response(res, 'send_text response:')
    #             if res.optional.event == EVENT_TTSResponse and res.header.message_type == AUDIO_ONLY_RESPONSE:
    #                 await output_file.write(res.payload)
    #             elif res.optional.event in [EVENT_TTSSentenceStart, EVENT_TTSSentenceEnd]:
    #                 continue
    #             else:
    #                 break
    #     await finish_connection(ws)
    #     res = parse_response(await ws.recv(), start_time)
    #     print_response(res, 'finish_connection response:')
    #     print('===> 退出程序')
    try:
        # First, send the initial text request
        await send_text(ws, speaker, text, ssml, "")

        # Then, open the file and start listening for responses
        async with aiofiles.open(output_path, mode="wb") as output_file:
            # Use `async for` to handle incoming messages
            async for message in ws:
                res = parse_response(message, start_time)
                print_response(res, 'send_text response:')

                if res.optional.event == EVENT_TTSResponse and res.header.message_type == AUDIO_ONLY_RESPONSE:
                    await output_file.write(res.payload)
                elif res.optional.event in [EVENT_TTSSentenceStart, EVENT_TTSSentenceEnd]:
                    # Continue listening for more messages
                    continue
                else:
                    # If it's a final message or an error, break the loop
                    break
    finally:
        # Ensure the connection is closed properly
        await ws.close()
        print('===> 连接已关闭，退出程序')
    finish_time = time.time() - start_time
    print(f"finish in {finish_time:.3f}s")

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
    # print("header=========:", header.__dict__)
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
    if header.message_type == FULL_SERVER_RESPONSE or AUDIO_ONLY_RESPONSE:
        # read event
        if header.message_type_specific_flags == MsgTypeFlagWithEvent:
            optional.event = int.from_bytes(res[offset:8], byteorder="big")
            offset += 4
            if optional.event == EVENT_NONE:
                print("None type")
                return response
            if optional.event == EVENT_SessionFinished:
                optional.sessionId, offset = read_res_content(res, offset)
                optional.response_meta_json, offset = read_res_content(res, offset)
            elif optional.event == EVENT_TTSSentenceEnd or optional.event == EVENT_TTSSentenceStart:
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
    print("\n=== Network Diagnosis ===")

    # DNS解析测试
    try:
        print(f"\nDNS Resolution for {host}:")
        ip_address = socket.gethostbyname(host)
        print(f"IP Address: {ip_address}")
    except socket.gaierror as e:
        print(f"DNS resolution failed: {e}")

    # Ping测试
    try:
        print(f"\nPing test to {host}:")
        ping_result = subprocess.run(
            ["ping", "-c", "4", host], capture_output=True, text=True
        )
        print(ping_result.stdout)
    except subprocess.SubprocessError as e:
        print(f"Ping failed: {e}")

    # TCP连接测试
    try:
        print(f"\nTCP connection test to {host}:{port}")
        start_time = time.time()
        sock = socket.create_connection((host, port), timeout=10)
        tcp_time = time.time() - start_time
        print(f"TCP connection established in {tcp_time:.3f}s")

        # SSL握手测试
        start_time = time.time()
        ssl_context = ssl.create_default_context()
        ssl_sock = ssl_context.wrap_socket(sock, server_hostname=host)
        ssl_time = time.time() - start_time
        print(f"SSL handshake completed in {ssl_time:.3f}s")

        sock.close()
    except Exception as e:
        print(f"Connection test failed: {e}")


def gen_log_id():
    """生成类似Go代码的logID（简化实现）"""
    ts = int(time.time() * 1000)  # 毫秒时间戳
    r = fastrand.pcg32bounded(1 << 24) + (1 << 20)
    local_ip = "00000000000000000000000000000000"
    return f"02{ts}{local_ip}{r:08x}"


async def send_text(ws: websockets, speaker: str, text: str, ssml:str, session_id):
    header = Header(message_type=FULL_CLIENT_REQUEST,
                    message_type_specific_flags=0,
                    serial_method=JSON).as_bytes()
    optional = Optional(event=EVENT_NONE, sessionId=None).as_bytes()
    payload = get_payload_bytes(event=EVENT_NONE, text=text, ssml=ssml, speaker=speaker)
    print("<<<<<payload:", payload, )
    return await send_event(ws, header, optional, payload)



async def finish_connection(ws):
    header = Header(message_type=FULL_CLIENT_REQUEST,
                    message_type_specific_flags=MsgTypeFlagWithEvent,
                    serial_method=JSON
                    ).as_bytes()
    optional = Optional(event=EVENT_FinishConnection).as_bytes()
    payload = str.encode('{}')
    return await send_event(ws, header, optional, payload)

async def send_event(ws: websockets, header: bytes, optional: Optional = None,
                     payload: bytes = None):
    full_client_request = bytearray(header)
    if optional is not None:
        full_client_request.extend(optional)
    if payload is not None:
        payload_size = len(payload).to_bytes(4, 'big', signed=True)
        full_client_request.extend(payload_size)
        full_client_request.extend(payload)


    await ws.send(full_client_request)

# 打印请求时间和请求ID
import uuid
uid = str(uuid.uuid4())
print("请求时间:", time.strftime("%Y-%m-%d %H:%M:%S", time.localtime()))
print("请求ID:", f"{uid}")
request_json = {
            "user": {
                "uid": uid
            },
            "req_params": {
                "text": "火山引擎语音合成技术，致力于提供业界领先的、高质量的、服务稳定的语音能力，让您的应用“开口说话”。",
                "speaker": "zh_male_beijingxiaoye_emo_v2_mars_bigtts",
                "audio_params": {
                    "format": "wav",
                    "sample_rate": 8000,
                    "enable_timestamp": True,
                    "loudness_rate": 200,
                },
            },
        }

def get_payload_bytes(uid='1234', event=EVENT_NONE, text='', ssml='',speaker='', audio_format='mp3',
                      audio_sample_rate=48000):
    submit_request_json = copy.deepcopy(request_json)
    submit_request_json["req_params"]["text"] = text
    submit_request_json["req_params"]["ssml"] = ssml
    submit_request_json["req_params"]["speaker"] = speaker
    submit_request_json["req_params"]["audio_format"] = audio_format

    print(submit_request_json)
    # 构建请求字节
    payload_bytes = str.encode(json.dumps(submit_request_json))
    return payload_bytes

if __name__ == "__main__":
    appId = '8902794614'
    token = 'kIzbxNCvZSCQ8RZxNHmQcpyktaqOgkO4'
    resource_id = 'volc.megatts.default'
    speaker = 'S_ZS5WLC7n1' # zh_male_beijingxiaoye_emo_v2_mars_bigtts  zh_female_wanwanxiaohe_moon_bigtts
    # resource_id = 'volc.service_type.10029'
    # speaker = 'zh_male_beijingxiaoye_emo_v2_mars_bigtts' #  zh_female_wanwanxiaohe_moon_bigtts
    # text = '火山引擎语音合成技术，致力于提供业界领先的、高质量的、服务稳定的语音能力，让您的应用“开口说话”。'
    # text = '<speak> 欢迎使用 <phoneme alphabet="pinyin" ph="huan2 bei4">还呗</phoneme> APP。 </speak> '
    # text = '<speak>下载我们的APP<phoneme alphabet="pinyin" ph="huan2 bei4">还呗</phoneme>，解决您的资金问题。</speak>'
    # text = '<speak> 《<phoneme alphabet="pinyin" ph="xi1 xi1">茜茜</phoneme>公主》是奥地利拍摄的历史题材的德语三部曲电影之一。</speak>'
    # text = '我们公司的APP名字叫还呗。'
    # text = '<speak> 欢迎使用 <sub alias="环贝">还呗</sub> APP。 </speak>'
    # text = "请按*号键确认。"
    ssml = ""
    text = "可以理解，不过欠款是一定要处理的，不还款影响的是您自己，希望您能妥善处理，那先不打扰您了，再见。"
    # ssml = '<speak> 欢迎使用 <phoneme alphabet="pinyin" ph="huan2 bei4">还呗</phoneme> APP。 </speak>'
    # ssml = '<speak> 请您到应用市场中下载 <phoneme alphabet="pinyin" ph="huan2 bei4">还呗</phoneme> APP。 </speak>'
    # ssml = '<speak>我们组总得分是<say-as interpret-as="digits">6789</say-as>。</speak>'
    output_path = '单向流式tts.wav'
    asyncio.run(run_demo(appId, token, resource_id, speaker, text, ssml, output_path))
