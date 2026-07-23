import asyncio
import base64
import concurrent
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
import wave
from typing import Optional
import websocket  # pip install websocket-client


# Custom exception for ASR errors
class ASRError(Exception):
    pass


class AliCloudTokenFetcher:
    """Handles fetching of authentication tokens from Alibaba Cloud."""

    def __init__(self, access_key_id: str, access_key_secret: str, domain: str = "nls-meta.cn-shanghai.aliyuncs.com"):
        self.access_key_id = access_key_id
        self.access_key_secret = access_key_secret
        self.domain = domain

    def _sign_request(self, params: dict) -> dict:
        """Signs the request parameters using HMAC-SHA1."""
        sorted_params = sorted(params.items(), key=lambda x: x[0])
        canonicalized_query_string = urllib.parse.urlencode(sorted_params)
        string_to_sign = 'POST' + '&' + urllib.parse.quote_plus('/') + '&' + urllib.parse.quote_plus(
            canonicalized_query_string)
        secret = self.access_key_secret + '&'
        h = hmac.new(secret.encode('utf-8'), string_to_sign.encode('utf-8'), hashlib.sha1)
        signature = base64.b64encode(h.digest()).strip()
        params['Signature'] = signature
        return params

    def get_token(self) -> Optional[str]:
        """Fetches and returns a token."""
        url = f"https://{self.domain}/"
        params = {
            'Action': 'CreateToken', 'Format': 'JSON', 'Version': '2019-02-28',
            'AccessKeyId': self.access_key_id, 'SignatureMethod': 'HMAC-SHA1',
            'Timestamp': datetime.datetime.utcnow().strftime('%Y-%m-%dT%H:%M:%SZ'),
            'SignatureVersion': '1.0', 'SignatureNonce': str(uuid.uuid4())
        }
        signed_params = self._sign_request(params)
        try:
            response = requests.post(url, params=signed_params, timeout=10)
            response.raise_for_status()
            response_json = response.json()
            token = response_json.get('Token', {}).get('Id')
            if token:
                return token
            else:
                raise ASRError(f"Failed to get token. Response: {response.text}")
        except requests.exceptions.RequestException as e:
            raise ASRError(f"Network error while fetching token: {e}")


# class AliyunASRClient:
#     """
#     A client for Alibaba Cloud's real-time speech recognition (ASR) service.
#
#     This class handles authentication, WebSocket connection, and audio streaming,
#     providing a simple interface to recognize speech from an audio file.
#     """
#
#     def __init__(self, appkey: str, access_key_id: str, access_key_secret: str):
#         """
#         Initializes the ASR client.
#
#         Args:
#             appkey (str): Your project's AppKey from Alibaba Cloud.
#             access_key_id (str): Your AccessKey ID.
#             access_key_secret (str): Your AccessKey Secret.
#         """
#         self.appkey = appkey
#         self.url = "wss://nls-gateway.cn-shanghai.aliyuncs.com/ws/v1"
#         self._token_fetcher = AliCloudTokenFetcher(access_key_id, access_key_secret)
#         self._token = None
#         self._token_expiry = 0
#
#     def _refresh_token_if_needed(self):
#         """Refreshes the token if it's expired or doesn't exist."""
#         if time.time() > self._token_expiry - 3600:  # Refresh if less than 1 hour remains
#             print("Fetching new ASR token...")
#             self._token = self._token_fetcher.get_token()
#             self._token_expiry = time.time() + 23 * 3600  # Token is valid for 24h
#             print("Token fetched successfully.")
#
#     def recognize(self, audio_filepath: str, enable_punctuation=True, enable_inverse_normalization=True) -> str:
#         """
#         Performs speech recognition on a local audio file (synchronous).
#
#         Args:
#             audio_filepath (str): Path to the audio file. Must be WAV PCM, 8000Hz, 16-bit, mono.
#             enable_punctuation (bool): Whether to enable automatic punctuation.
#             enable_inverse_normalization (bool): Whether to convert numbers to Arabic numerals.
#
#         Returns:
#             str: The recognized text.
#
#         Raises:
#             ASRError: If any error occurs during the recognition process.
#             FileNotFoundError: If the audio file does not exist.
#         """
#         if not os.path.exists(audio_filepath):
#             raise FileNotFoundError(f"ASR语音文件不存在: {audio_filepath}")
#
#         try:
#             # For synchronous calls, we run a new asyncio event loop
#             return asyncio.run(self.recognize_async(audio_filepath, enable_punctuation, enable_inverse_normalization))
#         except Exception as e:
#             raise ASRError(f"ASR语音识别失败: {e}")
#
#     async def recognize_async(self, audio_filepath: str, enable_punctuation=True,
#                               enable_inverse_normalization=True) -> str:
#         """
#         Performs speech recognition on a local audio file (asynchronous).
#
#         This is the core async method. The synchronous 'recognize' method is a wrapper around this.
#         """
#         self._refresh_token_if_needed()
#
#         loop = asyncio.get_running_loop()
#         future = loop.create_future()
#
#         final_text_result = ""
#         ready_to_send_audio = threading.Event()
#         task_id = str(uuid.uuid4()).replace('-', '')
#
#         def on_message(ws, message):
#             nonlocal final_text_result
#             try:
#                 res = json.loads(message)
#                 name = res.get('header', {}).get('name')
#
#                 if name == "TranscriptionStarted":
#                     ready_to_send_audio.set()
#
#                 elif name in ["TranscriptionResultChanged", "SentenceEnd"]:
#                     if name == "SentenceEnd":
#                         final_text_result += res.get('payload', {}).get('result', '')
#
#                 elif name == "TranscriptionCompleted":
#                     ws.close()
#
#                 elif name == "TaskFailed":
#                     err_msg = res.get('header', {}).get('status_text', 'Unknown error')
#                     if not future.done():
#                         loop.call_soon_threadsafe(future.set_exception, ASRError(f"TaskFailed: {err_msg}"))
#                     ws.close()
#
#             except Exception as e:
#                 if not future.done():
#                     loop.call_soon_threadsafe(future.set_exception, ASRError(f"Error processing message: {e}"))
#                 ws.close()
#
#         def on_error(ws, error):
#             if not future.done():
#                 loop.call_soon_threadsafe(future.set_exception, ASRError(f"WebSocket Error: {error}"))
#
#         def on_close(ws, status_code, msg):
#             if not future.done():
#                 loop.call_soon_threadsafe(future.set_result, final_text_result.strip())
#
#         def on_open(ws):
#             start_request = {
#                 "header": {
#                     "appkey": self.appkey,
#                     "namespace": "SpeechTranscriber",
#                     "name": "StartTranscription",
#                     "task_id": task_id,
#                     "message_id": str(uuid.uuid4()).replace('-', '')  # 【FIX】Re-added message_id
#                 },
#                 "payload": {
#                     "format": "pcm",
#                     "sample_rate": 8000,
#                     "enable_punctuation_prediction": enable_punctuation,
#                     "enable_inverse_text_normalization": enable_inverse_normalization
#                 },
#                 "context": {
#                     "sdk": {"name": "python-sdk-custom", "version": "1.0.0"}
#                 }
#             }
#             ws.send(json.dumps(start_request))
#             threading.Thread(target=send_audio_data, args=(ws,)).start()
#
#         def send_audio_data(ws):
#             if not ready_to_send_audio.wait(timeout=5):
#                 if not future.done():
#                     loop.call_soon_threadsafe(future.set_exception, ASRError("Server ready signal timeout."))
#                 ws.close()
#                 return
#
#             try:
#                 with wave.open(audio_filepath, 'rb') as wf:
#                     while True:
#                         data = wf.readframes(1600)
#                         if not data: break
#                         if not ws.sock or not ws.sock.connected: break
#                         ws.send(data, websocket.ABNF.OPCODE_BINARY)
#                         # time.sleep(0.1)
#
#                 if ws.sock and ws.sock.connected:
#                     stop_request = {
#                         "header": {
#                             "appkey": self.appkey,
#                             "namespace": "SpeechTranscriber",
#                             "name": "StopTranscription",
#                             "task_id": task_id,
#                             "message_id": str(uuid.uuid4()).replace('-', '')  # 【FIX】Re-added message_id
#                         }
#                     }
#                     ws.send(json.dumps(stop_request))
#             except Exception as e:
#                 if not future.done():
#                     loop.call_soon_threadsafe(future.set_exception, ASRError(f"Audio sending failed: {e}"))
#                 if ws.sock and ws.sock.connected:
#                     ws.close()
#
#         ws_app = websocket.WebSocketApp(
#             self.url,
#             header={"X-NLS-Token": self._token},
#             on_open=on_open, on_message=on_message, on_error=on_error, on_close=on_close
#         )
#
#         wst = threading.Thread(target=ws_app.run_forever)
#         wst.daemon = True
#         wst.start()
#
#         return await future

class AliyunASRClient:
    """
    [最终修正版] A client for Alibaba Cloud's ASR service.
    This version's 'recognize' method is now truly synchronous and thread-safe,
    making it safe to call from both synchronous threads and running asyncio event loops.
    """

    def __init__(self, appkey: str, access_key_id: str, access_key_secret: str):
        self.appkey = appkey
        self.url = "wss://nls-gateway.cn-shanghai.aliyuncs.com/ws/v1"
        self._token_fetcher = AliCloudTokenFetcher(access_key_id, access_key_secret)
        self._token = None
        self._token_expiry = 0

    def _refresh_token_if_needed(self):
        if time.time() > self._token_expiry - 3600:
            print("Fetching new ASR token...")
            self._token = self._token_fetcher.get_token()
            self._token_expiry = time.time() + 23 * 3600
            print("Token fetched successfully.")

    def recognize(self, audio_filepath: str, enable_punctuation=True, enable_inverse_normalization=True) -> str:
        """
        [全新同步实现]
        Performs speech recognition on a local audio file synchronously and thread-safely.
        This method can be safely called from any context (sync thread or async loop).
        """
        if not os.path.exists(audio_filepath):
            raise FileNotFoundError(f"ASR语音文件不存在: {audio_filepath}")

        # 使用 concurrent.futures 来在后台线程中运行异步代码并等待结果
        # 这是一种标准的、将异步操作同步化的桥接方法
        with concurrent.futures.ThreadPoolExecutor(max_workers=1) as executor:
            future = executor.submit(
                self._run_async_in_new_loop,
                audio_filepath,
                enable_punctuation,
                enable_inverse_normalization
            )
            try:
                # 设置一个合理的超时，例如60秒
                result = future.result(timeout=60)
                return result
            except concurrent.futures.TimeoutError:
                raise ASRError("ASR语音识别超时")
            except Exception as e:
                # 捕获在后台线程中抛出的任何异常
                raise ASRError(f"ASR语音识别失败: {e}")

    def _run_async_in_new_loop(self, audio_filepath, enable_punctuation, enable_inverse_normalization):
        """
        一个辅助方法，它在一个全新的事件循环中运行异步的 recognize_async 方法。
        这个方法总是在一个独立的、干净的线程中被调用。
        """
        # 在新线程中，我们可以安全地使用 asyncio.run()
        return asyncio.run(self.recognize_async(
            audio_filepath,
            enable_punctuation,
            enable_inverse_normalization
        ))

    async def recognize_async(self, audio_filepath: str, enable_punctuation=True,
                              enable_inverse_normalization=True) -> str:
        """
        这是核心的异步实现，保持不变。
        """
        self._refresh_token_if_needed()

        loop = asyncio.get_running_loop()
        future = loop.create_future()

        final_text_result = ""
        ready_to_send_audio = threading.Event()
        task_id = str(uuid.uuid4()).replace('-', '')

        def on_message(ws, message):
            nonlocal final_text_result
            try:
                res = json.loads(message)
                name = res.get('header', {}).get('name')
                if name == "TranscriptionStarted":
                    ready_to_send_audio.set()
                elif name in ["TranscriptionResultChanged", "SentenceEnd"]:
                    if name == "SentenceEnd":
                        final_text_result += res.get('payload', {}).get('result', '')
                elif name == "TranscriptionCompleted":
                    ws.close()
                elif name == "TaskFailed":
                    err_msg = res.get('header', {}).get('status_text', 'Unknown error')
                    if not future.done():
                        loop.call_soon_threadsafe(future.set_exception, ASRError(f"TaskFailed: {err_msg}"))
                    ws.close()
            except Exception as e:
                if not future.done():
                    loop.call_soon_threadsafe(future.set_exception, ASRError(f"Error processing message: {e}"))
                ws.close()

        def on_error(ws, error):
            if not future.done():
                loop.call_soon_threadsafe(future.set_exception, ASRError(f"WebSocket Error: {error}"))

        def on_close(ws, status_code, msg):
            if not future.done():
                loop.call_soon_threadsafe(future.set_result, final_text_result.strip())

        def on_open(ws):
            # ... (on_open 的内容保持不变) ...
            start_request = {
                "header": {
                    "appkey": self.appkey, "namespace": "SpeechTranscriber",
                    "name": "StartTranscription", "task_id": task_id,
                    "message_id": str(uuid.uuid4()).replace('-', '')
                },
                "payload": {
                    "format": "pcm", "sample_rate": 8000,
                    "enable_punctuation_prediction": enable_punctuation,
                    "enable_inverse_text_normalization": enable_inverse_normalization
                },
                "context": {"sdk": {"name": "python-sdk-custom", "version": "1.0.0"}}
            }
            ws.send(json.dumps(start_request))
            threading.Thread(target=send_audio_data, args=(ws,)).start()

        def send_audio_data(ws):
            # ... (send_audio_data 的内容保持不变) ...
            if not ready_to_send_audio.wait(timeout=5):
                if not future.done():
                    loop.call_soon_threadsafe(future.set_exception, ASRError("Server ready signal timeout."))
                ws.close()
                return
            try:
                with wave.open(audio_filepath, 'rb') as wf:
                    while True:
                        data = wf.readframes(1600)
                        if not data: break
                        if not ws.sock or not ws.sock.connected: break
                        ws.send(data, websocket.ABNF.OPCODE_BINARY)
                if ws.sock and ws.sock.connected:
                    stop_request = {
                        "header": {
                            "appkey": self.appkey, "namespace": "SpeechTranscriber",
                            "name": "StopTranscription", "task_id": task_id,
                            "message_id": str(uuid.uuid4()).replace('-', '')
                        }
                    }
                    ws.send(json.dumps(stop_request))
            except Exception as e:
                if not future.done():
                    loop.call_soon_threadsafe(future.set_exception, ASRError(f"Audio sending failed: {e}"))
                if ws.sock and ws.sock.connected:
                    ws.close()

        ws_app = websocket.WebSocketApp(self.url, header={"X-NLS-Token": self._token}, on_open=on_open,
                                        on_message=on_message, on_error=on_error, on_close=on_close)
        wst = threading.Thread(target=ws_app.run_forever)
        wst.daemon = True
        wst.start()
        return await future

# ======================================================================
# EXAMPLE USAGE
# ======================================================================
if __name__ == "__main__":
    # --- Configuration ---
    # IMPORTANT: Replace with your actual credentials
    APPKEY = "xxxxxxxxx"
    ACCESS_KEY_ID = "xxxxxxxxx"
    ACCESS_KEY_SECRET = "xxxxxxxxx"

    # --- Prepare a dummy audio file if none exists ---
    ASR_AUDIO_DIR = os.path.join(os.path.dirname(__file__), "asr_corpus")
    if not os.path.exists(ASR_AUDIO_DIR):
        os.makedirs(ASR_AUDIO_DIR)

    AUDIO_FILE_PATH = os.path.join(ASR_AUDIO_DIR, "test_audio.wav")

    # --- Main execution ---
    try:
        # 1. Initialize the client
        print("Initializing ASR client...")
        asr_client = AliyunASRClient(
            appkey=APPKEY,
            access_key_id=ACCESS_KEY_ID,
            access_key_secret=ACCESS_KEY_SECRET
        )

        # 2. Call the recognize method
        print(f"Starting recognition for file: {AUDIO_FILE_PATH}")
        recognized_text = asr_client.recognize(audio_filepath=AUDIO_FILE_PATH)

        # 3. Print the result
        print("\n" + "=" * 20 + " RECOGNITION RESULT " + "=" * 20)
        print(f"Recognized Text: {recognized_text}")
        print("=" * 62)

    except (ASRError, FileNotFoundError) as e:
        print(f"\nAn error occurred: {e}")
    except Exception as e:
        print(f"\nAn unexpected error occurred: {e}")