
import os
from pydub import AudioSegment


def convert_mp3_to_wav(mp3_path, wav_path):
    """
    将一个MP3文件转换为WAV文件。

    参数:
    mp3_path (str): 输入的MP3文件路径。
    wav_path (str): 输出的WAV文件路径。

    返回:
    bool: 如果转换成功则返回 True，否则返回 False。
    """
    if not os.path.exists(mp3_path):
        print(f"错误：MP3文件不存在于 '{mp3_path}'")
        return False

    try:
        # 加载MP3文件
        audio = AudioSegment.from_mp3(mp3_path)

        # 导出为WAV格式
        audio.export(wav_path, format="wav")

        print(f"文件已成功从 '{mp3_path}' 转换为 '{wav_path}'")
        return True
    except Exception as e:
        print(f"转换失败: {e}")
        print("请确保FFmpeg已正确安装并配置在系统环境变量中。")
        return False


# --- 使用示例 ---
if __name__ == "__main__":
    # 定义输入和输出文件
    source_mp3 = "F:/IVR/recordings_cn/1750730171118_客诉进线录音.mp3"
    destination_wav = "F:/IVR/recordings_cn/1750730171118_客诉进线录音.wav"

    temp_filename = os.path.splitext(source_mp3)[0]
    print(temp_filename)

    # # 创建一个虚拟的MP3文件用于测试（如果不存在）
    # if not os.path.exists(source_mp3):
    #     print(f"未找到 '{source_mp3}'，将创建一个空白MP3文件用于演示。")
    #     # 创建一个1秒的静音音频
    #     silent_audio = AudioSegment.silent(duration=1000)
    #     silent_audio.export(source_mp3, format="mp3")
    #
    # # 执行转换
    # convert_mp3_to_wav(source_mp3, destination_wav)
