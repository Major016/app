import json
import asyncio
import wave
import io
import websockets
from typing import Optional, List, Dict, Any, Tuple


# --- 以下部分需要你根据自己的项目结构进行实现 ---

# 假设的配置，你需要替换为你的实际配置
class AppConfigs:
    # TTS_SERVER_URL = "ws://your-tts-server.com/tts-endpoint"  # 你的WebSocket服务器地址

    TTS_SERVER_URL = f"ws://gptsovits.apps01.ali-bj-bdsit01.shuheo.net/gptsovits/ws/tts"


configs = AppConfigs()


# 模拟的音色状态常量
class AiTimbreStatus:
    STATUS_ONLINE = 1
    STATUS_OFFLINE = 2
    # 其他状态...


# 模拟的音色信息数据类
class AiTimbreInfo:
    def __init__(self, key: str, status: int):
        self.key = key
        self.status = status


def check_ai_timbre_info_by_audio_key(timbre_key: str) -> Optional[AiTimbreInfo]:
    """
    模拟从数据库或仓库中根据 timbre_key 查询音色信息。
    你需要用你自己的数据访问逻辑替换这里。

    :param timbre_key: 音色键值
    :return: AiTimbreInfo对象或None
    """
    print(f"正在查询音色: {timbre_key}...")
    # 示例逻辑：如果 timbre_key 是 'sample_voice', 则返回一个有效的对象
    if timbre_key == "sample_voice":
        # 假设这个音色是有效的并且在线
        return AiTimbreInfo(key=timbre_key, status=AiTimbreStatus.STATUS_ONLINE)
    # 否则返回None，模拟找不到任务
    return None


# --- 以上部分需要你根据自己的项目结构进行实现 ---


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


async def _send_ws_request(uri: str, messages: List[str]) -> bytes:
    """
    通过WebSocket发送一系列消息并接收返回的二进制数据。
    这是一个异步辅助函数。
    """
    all_audio_data = bytearray()
    try:
        async with websockets.connect(uri) as websocket:
            # 1. 发送所有启动和配置指令
            for msg in messages:
                print(f"发送消息: {msg}")
                await websocket.send(msg)

            # 2. 循环接收服务器返回的数据
            async for received_message in websocket:
                # 我们期望收到的是音频字节流
                if isinstance(received_message, bytes):
                    all_audio_data.extend(received_message)
                else:
                    # 可以处理服务器可能发送的文本信息，例如 "END" 或错误信息
                    print(f"收到文本消息: {received_message}")

    except websockets.exceptions.ConnectionClosed as e:
        print(f"WebSocket 连接已关闭: {e}")
    except Exception as e:
        print(f"WebSocket 通信出错: {e}")
        # 在实际应用中，你可能需要重新抛出异常
        raise

    return bytes(all_audio_data)


def preview_timbre(text: str, timbre_key: str, speed: Optional[int] = None, volume: Optional[int] = None) -> bytes:
    """
    预览音色方法 (Python实现)
    该方法用于通过WebSocket连接预览特定音色的合成语音

    :param text: 要合成语音的文本
    :param timbre_key: 音色的键值，用于指定希望合成的音色
    :param speed: 语音的速度，可选参数
    :param volume: 语音的音量，可选参数
    :return: 返回WAV格式的合成语音字节流
    """

    # 4. 构建配置字典
    config = {
        "format": "pcm",
        "sampleRate": "16000"
    }
    if speed is not None:
        config["speed"] = speed
    if volume is not None:
        config["volume"] = volume

    # 5. 构建WebSocket指令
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

    # 6. 将指令序列化为JSON字符串列表
    request_messages = [
        json.dumps(start_command),
        json.dumps(get_command)
    ]

    # 7. 构建WebSocket URI并发送请求
    uri = f"{configs.TTS_SERVER_URL}/{timbre_key}"

    # 因为 `websockets` 是异步库，我们使用 `asyncio.run()` 来同步执行它
    print(f"正在向 {uri} 发送请求...")
    raw_pcm_result = asyncio.run(_send_ws_request(uri, request_messages))

    if not raw_pcm_result:
        print("警告：未收到任何音频数据。")
        return b''  # 返回空字节串

    # 8. 将原始的RAW(PCM)数据转换为WAV格式
    wav_result = convert_raw_to_wav(raw_pcm_result)

    return wav_result


# --- 使用示例 ---
if __name__ == "__main__":
    try:
        # 假设我们有一个名为 'sample_voice' 的有效音色
        # 并且你的WebSocket服务器正在运行
        # 注意：这里的调用会真实地尝试连接WebSocket服务器，如果服务器不存在会失败
        audio_bytes = preview_timbre(
            text="可以理解，不过欠款是一定要处理的，不还款影响的是您自己，希望您能妥善处理，那先不打扰您了，再见。",
            timbre_key="sh_zhuning",
            speed=5,
            volume=5
        )

        if audio_bytes:
            # 将返回的WAV字节流保存到文件
            with open("preview_output.wav", "wb") as f:
                f.write(audio_bytes)
            print("语音合成成功，已保存为 preview_output.wav")

    except ValueError as e:
        print(f"发生错误: {e}")
    except Exception as e:
        # 捕获WebSocket连接等其他可能发生的错误
        print(f"发生未预料的错误: {e}")