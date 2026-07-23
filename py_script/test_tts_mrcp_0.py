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

# pip install websocket-client
import websocket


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
# 2. 阿里云MRCP TTS WebSocket客户端
# ======================================================================
class MrcpTTSClient:
    def __init__(self, tts_config, token, text_to_synthesize):
        self.tts_config = tts_config
        self.token = token
        self.text = text_to_synthesize
        self.ws = None
        self.received_audio = b''
        self.synthesis_completed = threading.Event()

    def _on_open(self, ws):
        """WebSocket连接建立后的回调"""
        print("--- WebSocket连接已建立 ---")

        # --- 关键改动在这里 ---
        # 构造开始合成的请求
        start_request = {
            "header": {
                "appkey": self.tts_config['appkey'],
                "namespace": "SpeechSynthesizer",
                "name": "StartSynthesis",
                "task_id": str(uuid.uuid4()).replace('-', ''),
                "message_id": str(uuid.uuid4()).replace('-', '')  # <<-- 添加 message_id
            },
            "payload": {
                "text": self.text,
                "format": self.tts_config.get('format', 'pcm'),
                "sample_rate": self.tts_config.get('sample_rate', 8000),
                "voice": self.tts_config.get('voice', 'xiaoyun'),
                "volume": self.tts_config.get('volume', 50),
                "speech_rate": self.tts_config.get('speech_rate', 0),
                "pitch_rate": self.tts_config.get('pitch_rate', 0),
                "method": self.tts_config.get('method', 0)
            },
            "context": {
                "sdk": {
                    "name": "my-python-sdk",
                    "version": "1.0.0"
                }
            }
        }
        print(f"发送合成请求: {json.dumps(start_request, indent=2)}")
        ws.send(json.dumps(start_request))

    def _on_message(self, ws, message):
        """接收到消息的回调"""
        if isinstance(message, bytes):
            self.received_audio += message
            print(f"接收到音频数据，长度: {len(message)}字节")
        else:
            response_json = json.loads(message)
            header = response_json.get('header', {})
            name = header.get('name')
            print(f"接收到状态消息: {name}")

            if name == "SynthesisCompleted":
                print("--- 合成完成 ---")
                self.synthesis_completed.set()
                ws.close()
            elif name == "TaskFailed":
                print(f"--- 任务失败 ---")
                print(f"失败信息: {json.dumps(response_json, indent=2)}")
                self.synthesis_completed.set()
                ws.close()

    def _on_error(self, ws, error):
        """发生错误的回调"""
        print(f"--- WebSocket发生错误: {error} ---")
        # 打印详细的握手错误信息
        if isinstance(error, websocket.WebSocketException):
            # The error string might contain headers and body
            # but this is not a guaranteed format.
            # This is a best-effort attempt to show useful info.
            print(f"WebSocket Exception Details: {error}")
        self.synthesis_completed.set()

    def _on_close(self, ws, close_status_code, close_msg):
        """连接关闭的回调"""
        print(f"--- WebSocket连接已关闭 (Code: {close_status_code}, Msg: {close_msg}) ---")
        self.synthesis_completed.set()

    def synthesize(self):
        """启动TTS合成"""
        print(f"准备连接到: {self.tts_config['url']}")

        # --- 关键改动在这里 ---
        # 构造握手时需要的HTTP Header
        # 根据阿里云文档，使用 'X-NLS-Token' 作为认证头
        handshake_header = {
            "X-NLS-Token": self.token
        }

        self.ws = websocket.WebSocketApp(
            self.tts_config['url'],
            header=handshake_header,  # 将认证头传入
            on_open=self._on_open,
            on_message=self._on_message,
            on_error=self._on_error,
            on_close=self._on_close
        )

        wst = threading.Thread(target=self.ws.run_forever)
        wst.daemon = True
        wst.start()

        completed = self.synthesis_completed.wait(timeout=30)
        if not completed:
            print("--- 合成超时 ---")
            self.ws.close()

        return self.received_audio


def save_to_wav(filename, pcm_data, sample_rate=8000):
    """将PCM数据保存为可播放的WAV文件"""
    if not pcm_data:
        print("没有音频数据，无法保存文件。")
        return

    import wave
    channels = 1
    sampwidth = 2  # 16-bit
    with wave.open(filename, 'wb') as wf:
        wf.setnchannels(channels)
        wf.setsampwidth(sampwidth)
        wf.setframerate(sample_rate)
        wf.writeframes(pcm_data)
    print(f"音频已成功保存到 {filename}")


# ======================================================================
# 3. 主执行逻辑
# ======================================================================
if __name__ == "__main__":
    # --- 请在这里配置您的参数 ---

    # Token获取配置 (仅公有云需要填写AK/SK)
    TOKEN_CONFIG = {
        "AccessKeyId": "xxxxxxxx",
        "AccessKeySecret": "xxxxxxxx",
        "Domain": "nls-meta.cn-shanghai.aliyuncs.com"
    }

    # TTS服务配置
    TTS_CONFIG = {
        "url": "wss://nls-gateway.cn-shanghai.aliyuncs.com/ws/v1",
        "appkey": "rMGlYmdFuNvv6MGV",  # 如果是私有云，这里应为 "default"
        "format": "pcm",
        "sample_rate": 8000,
        "voice": "xiaoyun"
    }

    # 要合成的文本
    TEXT_TO_SYNTHESIZE = "您好，欢迎使用阿里云智能语音服务，祝您生活愉快。"

    # --- 配置结束 ---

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
    else:
        # 创建TTS客户端并开始合成
        print(f"Token:{auth_token}")
        tts_client = MrcpTTSClient(TTS_CONFIG, auth_token, TEXT_TO_SYNTHESIZE)
        synthesized_audio = tts_client.synthesize()

        # 保存结果
        output_filename = "output_tts.wav"
        save_to_wav(output_filename, synthesized_audio, sample_rate=TTS_CONFIG['sample_rate'])