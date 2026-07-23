"""
# WebAPI文档

` python api_v2.py -a 127.0.0.1 -p 9880 -c GPT_SoVITS/configs/tts_infer.yaml `
` python api_v3_ws.py -a 0.0.0.0 -p 9880 -c GPT_SoVITS/configs/tts_infer.yaml `

## 执行参数:
    `-a` - `绑定地址, 默认"127.0.0.1"`
    `-p` - `绑定端口, 默认9880`
    `-c` - `TTS配置文件路径, 默认"GPT_SoVITS/configs/tts_infer.yaml"`

## 调用:

### 推理

endpoint: `/tts`
GET:
```
http://127.0.0.1:9880/tts?text=先帝创业未半而中道崩殂，今天下三分，益州疲弊，此诚危急存亡之秋也。&text_lang=zh&ref_audio_path=archive_jingyuan_1.wav&prompt_lang=zh&prompt_text=我是「罗浮」云骑将军景元。不必拘谨，「将军」只是一时的身份，你称呼我景元便可&text_split_method=cut5&batch_size=1&media_type=wav&streaming_mode=true
```

POST:
```json
{
    "text": "",                   # str.(required) text to be synthesized
    "text_lang: "",               # str.(required) language of the text to be synthesized
    "ref_audio_path": "",         # str.(required) reference audio path
    "aux_ref_audio_paths": [],    # list.(optional) auxiliary reference audio paths for multi-speaker tone fusion
    "prompt_text": "",            # str.(optional) prompt text for the reference audio
    "prompt_lang": "",            # str.(required) language of the prompt text for the reference audio
    "top_k": 5,                   # int. top k sampling
    "top_p": 1,                   # float. top p sampling
    "temperature": 1,             # float. temperature for sampling
    "text_split_method": "cut0",  # str. text split method, see text_segmentation_method.py for details.
    "batch_size": 1,              # int. batch size for inference
    "batch_threshold": 0.75,      # float. threshold for batch splitting.
    "split_bucket: True,          # bool. whether to split the batch into multiple buckets.
    "speed_factor":1.0,           # float. control the speed of the synthesized audio.
    "streaming_mode": False,      # bool. whether to return a streaming response.
    "seed": -1,                   # int. random seed for reproducibility.
    "parallel_infer": True,       # bool. whether to use parallel inference.
    "repetition_penalty": 1.35    # float. repetition penalty for T2S model.
}
```

RESP:
成功: 直接返回 wav 音频流， http code 200
失败: 返回包含错误信息的 json, http code 400

### 命令控制

endpoint: `/control`

command:
"restart": 重新运行
"exit": 结束运行

GET:
```
http://127.0.0.1:9880/control?command=restart
```
POST:
```json
{
    "command": "restart"
}
```

RESP: 无


### 切换GPT模型

endpoint: `/set_gpt_weights`

GET:
```
http://127.0.0.1:9880/set_gpt_weights?weights_path=GPT_SoVITS/pretrained_models/s1bert25hz-2kh-longer-epoch=68e-step=50232.ckpt
```
RESP: 
成功: 返回"success", http code 200
失败: 返回包含错误信息的 json, http code 400


### 切换Sovits模型

endpoint: `/set_sovits_weights`

GET:
```
http://127.0.0.1:9880/set_sovits_weights?weights_path=GPT_SoVITS/pretrained_models/s2G488k.pth
```

RESP: 
成功: 返回"success", http code 200
失败: 返回包含错误信息的 json, http code 400
    
"""
import argparse
import base64
import asyncio
import multiprocessing
import hashlib
import json
import os
import signal
import subprocess
import sys
import time
import traceback
import wave
from io import BytesIO
from logging import getLogger
from typing import List, Generator, Optional

import uvicorn
import numpy as np
import soundfile as sf
from fastapi import (
    FastAPI,
    Request,
    HTTPException,
    Response,
    WebSocket,
    WebSocketDisconnect,
    BackgroundTasks,
    Query,
)
from fastapi.responses import StreamingResponse, JSONResponse
from fastapi import FastAPI, UploadFile, File
from fastapi.responses import StreamingResponse
from starlette.websockets import WebSocketState

from scipy.io import wavfile
from scipy.signal import butter, lfilter, lfilter_zi

now_dir = os.getcwd()
sys.path.append(now_dir)
sys.path.append("%s/GPT_SoVITS" % (now_dir))

from tools.i18n.i18n import I18nAuto
from pydantic import BaseModel, Field

from GPT_SoVITS.TTS_infer_pack.TTS import TTS, TTS_Config
from GPT_SoVITS.TTS_infer_pack.text_segmentation_method import get_method_names as get_cut_method_names

from cjjai.cache.audio import cache
from jie_tong_script.cache import optimize_jie_tong_script_cache
from jie_tong_script.placeholder import PLACEHOLD

_logger = getLogger(__name__)

i18n = I18nAuto()
cut_method_names = get_cut_method_names()

parser = argparse.ArgumentParser(description="GPT-SoVITS api")
parser.add_argument("-c", "--tts_config", type=str, default="GPT_SoVITS/configs/tts_infer.yaml", help="tts_infer路径")
parser.add_argument("-a", "--bind_addr", type=str, default="127.0.0.1", help="default: 127.0.0.1")
parser.add_argument("-p", "--port", type=int, default="9880", help="default: 9880")
args = parser.parse_args()
config_path = args.tts_config
# device = args.device
port = args.port
host = args.bind_addr
argv = sys.argv

if config_path in [None, ""]:
    config_path = "GPT-SoVITS/configs/tts_infer.yaml"

tts_config = TTS_Config(config_path)
print('##### tts config:', tts_config)
# tts_pipeline = TTS(tts_config)
# 音色参数配置
VOICE_PARAMS = {
    "sh_zhuning": {
        "seed": -1,
        "volume": 1.0,   
        "speed_factor": 1.0,
        "text_split_method": "cut5"
    },
    "sh_zhuying": {
        "seed": -1,
        "volume": 1.0,   
        "speed_factor": 1.0,
        "text_split_method": "cut5"
    },
    "sh_fuyuyang": {
        "seed": -1,
        "volume": 4.0,   # 5.0
        "speed_factor": 1.0,
        "text_split_method": "cut5"
    },
    "sh_test": {
        "seed": -1,
        "volume": 1.0,   
        "speed_factor": 1.0,
        "text_split_method": "cut5"
    },
    "sh_94": {
        "seed": -1,
        "volume": 2.0,   # 2.0
        "speed_factor": 1.0,
        "text_split_method": "cut5"
    },
    "sh_baiying": {
        "seed": 8200,
        "volume": 1.0,
        "speed_factor": 1.0,
        "text_split_method": "cut1"
    }
}

APP = FastAPI()
class TTS_Request(BaseModel):
    text: str = None
    text_lang: str = None
    ref_audio_path: str = None
    aux_ref_audio_paths: list = None
    prompt_lang: str = None
    prompt_text: str = ""
    top_k:int = 5
    top_p:float = 1
    temperature:float = 1
    text_split_method:str = "cut5"
    batch_size:int = 1
    batch_threshold:float = 0.75
    split_bucket:bool = True
    speed_factor:float = 1.0
    fragment_interval:float = 0.3
    seed:int = -1
    media_type:str = "wav"
    streaming_mode:bool = False
    parallel_infer:bool = True
    repetition_penalty:float = 1.35

### modify from https://github.com/RVC-Boss/GPT-SoVITS/pull/894/files
def pack_ogg(io_buffer:BytesIO, data:np.ndarray, rate:int):
    with sf.SoundFile(io_buffer, mode='w', samplerate=rate, channels=1, format='ogg') as audio_file:
        audio_file.write(data)
    return io_buffer


def pack_raw(io_buffer:BytesIO, data:np.ndarray, rate:int):
    io_buffer.write(data.tobytes())
    return io_buffer


def pack_wav(io_buffer:BytesIO, data:np.ndarray, rate:int):
    io_buffer = BytesIO()
    sf.write(io_buffer, data, rate, format='wav')
    return io_buffer

def pack_aac(io_buffer:BytesIO, data:np.ndarray, rate:int):
    process = subprocess.Popen([
        'ffmpeg',
        '-f', 's16le',  # 输入16位有符号小端整数PCM
        '-ar', str(rate),  # 设置采样率
        '-ac', '1',  # 单声道
        '-i', 'pipe:0',  # 从管道读取输入
        '-c:a', 'aac',  # 音频编码器为AAC
        '-b:a', '192k',  # 比特率
        '-vn',  # 不包含视频
        '-f', 'adts',  # 输出AAC数据流格式
        'pipe:1'  # 将输出写入管道
    ], stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    out, _ = process.communicate(input=data.tobytes())
    io_buffer.write(out)
    return io_buffer

def pack_audio(io_buffer:BytesIO, data:np.ndarray, rate:int, media_type:str):
    if media_type == "ogg":
        io_buffer = pack_ogg(io_buffer, data, rate)
    elif media_type == "aac":
        io_buffer = pack_aac(io_buffer, data, rate)
    elif media_type == "wav":
        io_buffer = pack_wav(io_buffer, data, rate)
    else:
        io_buffer = pack_raw(io_buffer, data, rate)
    io_buffer.seek(0)
    return io_buffer



# from https://huggingface.co/spaces/coqui/voice-chat-with-mistral/blob/main/app.py
def wave_header_chunk(frame_input=b"", channels=1, sample_width=2, sample_rate=32000):
    # This will create a wave header then append the frame input
    # It should be first on a streaming wav file
    # Other frames better should not have it (else you will hear some artifacts each chunk start)
    wav_buf = BytesIO()
    with wave.open(wav_buf, "wb") as vfout:
        vfout.setnchannels(channels)
        vfout.setsampwidth(sample_width)
        vfout.setframerate(sample_rate)
        vfout.writeframes(frame_input)

    wav_buf.seek(0)
    return wav_buf.read()


def handle_control(command:str):
    if command == "restart":
        os.execl(sys.executable, sys.executable, *argv)
    elif command == "exit":
        os.kill(os.getpid(), signal.SIGTERM)
        exit(0)


def check_params(req:dict):
    text:str = req.get("text", "")
    text_lang:str = req.get("text_lang", "")
    ref_audio_path:str = req.get("ref_audio_path", "")
    streaming_mode:bool = req.get("streaming_mode", False)
    media_type:str = req.get("media_type", "wav")
    prompt_lang:str = req.get("prompt_lang", "")
    text_split_method:str = req.get("text_split_method", "cut5")

    if ref_audio_path in [None, ""]:
        return JSONResponse(status_code=400, content={"message": "ref_audio_path is required"})
    if text in [None, ""]:
        return JSONResponse(status_code=400, content={"message": "text is required"})
    if (text_lang in [None, ""]) :
        return JSONResponse(status_code=400, content={"message": "text_lang is required"})
    elif text_lang.lower() not in tts_config.languages:
        return JSONResponse(status_code=400, content={"message": f"text_lang: {text_lang} is not supported in version {tts_config.version}"})
    if (prompt_lang in [None, ""]) :
        return JSONResponse(status_code=400, content={"message": "prompt_lang is required"})
    elif prompt_lang.lower() not in tts_config.languages:
        return JSONResponse(status_code=400, content={"message": f"prompt_lang: {prompt_lang} is not supported in version {tts_config.version}"})
    if media_type not in ["wav", "raw", "ogg", "aac"]:
        return JSONResponse(status_code=400, content={"message": f"media_type: {media_type} is not supported"})
    elif media_type == "ogg" and  not streaming_mode:
        return JSONResponse(status_code=400, content={"message": "ogg format is not supported in non-streaming mode"})
    
    if text_split_method not in cut_method_names:
        return JSONResponse(status_code=400, content={"message": f"text_split_method:{text_split_method} is not supported"})

    return None


# def tts_process(req: dict, result_queue: multiprocessing.Queue):
#     try:
#         # This is where the GPU-intensive task runs
#         tts_result = tts_pipeline.run(req)  
#         result_queue.put(tts_result)
#     except Exception as e:
#         result_queue.put(str(e))

# class Downsampler:
#     def __init__(self, order=8):
#         self.fs_orig = 32000    # 原始采样率
#         self.fs_new = 8000      # 目标采样率
#         self.q = self.fs_orig // self.fs_new  # 降采样倍数
#         self.cutoff = 4000      # 低通截止频率
#         self.order = order      # 滤波器阶数

#         # 设计Butterworth低通滤波器
#         nyquist = 0.5 * self.fs_orig
#         self.b, self.a = butter(self.order, self.cutoff / nyquist, btype='low')
#         self.zi = lfilter_zi(self.b, self.a) * 0  # 初始状态

#     def process_chunk(self, chunk):
#         """
#         处理单个音频块，返回降采样后的数据
#         :param chunk: 输入的32kHz音频块（numpy数组）
#         :return: 降采样后的8kHz音频块
#         """
#         # 应用滤波器并更新状态
#         filtered_chunk, zo = lfilter(self.b, self.a, chunk, zi=self.zi)
#         self.zi = zo  # 保存滤波器状态

#         # 降采样
#         downsampled = filtered_chunk[::self.q]
#         return downsampled

class Downsampler:
    def __init__(self, order=8, volume=1.0):
        self.fs_orig = 32000    # 原始采样率
        self.fs_new = 8000      # 目标采样率
        self.q = self.fs_orig // self.fs_new  # 降采样倍数
        self.cutoff = 4000      # 低通截止频率
        self.order = order      # 滤波器阶数

        # 设计Butterworth低通滤波器
        nyquist = 0.5 * self.fs_orig
        self.b, self.a = butter(self.order, self.cutoff / nyquist, btype='low')
        self.zi = lfilter_zi(self.b, self.a) * 0  # 初始状态

        # 音量调节
        self.volume = volume

    def process_chunk(self, chunk):
        """
        处理单个音频块，返回降采样以及调增音量后的数据
        :param chunk: 输入的32kHz音频块（numpy数组）
        :return: 降采样后的8kHz音频块
        """
        # 应用滤波器并更新状态
        filtered_chunk, zo = lfilter(self.b, self.a, chunk, zi=self.zi)
        self.zi = zo  # 保存滤波器状态

        # 降采样
        downsampled = filtered_chunk[::self.q]

        # *** 新增：调整音量 ***
        # 将降采样后的数据乘以音量因子
        # 如果 volume > 1.0，音量会增大
        # 如果 volume < 1.0，音量会减小
        adjusted_volume_chunk = downsampled * self.volume
        return adjusted_volume_chunk

# 使用示例
# downsampler = Downsampler(order=8)



# def router_model(spk_id):
#     if spk_id=='sh_zhuning':
#         tts_pipeline.init_t2s_weights('/root/wts/GPT-SoVITS-main/GPT_weights_v2/dx-zhuning-e5.ckpt')  # Assuming spk_id maps to model weights
#         tts_pipeline.init_vits_weights('/root/wts/GPT-SoVITS-main/SoVITS_weights_v2/dx-zhuning_e4_s40.pth')
    
#     if spk_id == 'sh_test':
#         tts_pipeline.init_t2s_weights('/root/wts/GPT-SoVITS-main/GPT_weights_v2/weipeng-e5.ckpt')  # Assuming spk_id maps to model weights
#         tts_pipeline.init_vits_weights('/root/wts/GPT-SoVITS-main/SoVITS_weights_v2/weipeng_e4_s28.pth')

def router_req(req, spk_id):
    if not req.get('streaming_mode'):
        req['streaming_mode'] = True
    if not req.get('return_fragment'):
        req['return_fragment'] = True
    if not req.get('text_lang'):
        req['text_lang'] = 'zh'
    if not req.get('prompt_lang'):
        req['prompt_lang'] = 'zh'
    # if not req.get('text_split_method'):
    #     req['text_split_method'] = 'cut5'
    if not req.get('batch_size'):
        req['batch_size'] = 1
    if not req.get('media_type'):
        req['media_type'] = 'raw'

    
    # 从配置中获取默认参数并映射到内部参数名
    if spk_id in VOICE_PARAMS:
        voice_params = VOICE_PARAMS[spk_id]
        if not req.get('seed'):
            req['seed'] = voice_params['seed']
        if not req.get('volume'):
            req['volume'] = voice_params['volume']
        if not req.get('speed_factor'):
            req['speed_factor'] = voice_params['speed_factor']
        if not req.get('text_split_method'):
            req['text_split_method'] = voice_params['text_split_method']

    if spk_id=='sh_zhuning':
        if not req.get('ref_audio_path'):
            req['ref_audio_path'] = '/root/wts/GPT-SoVITS-main/data/instruct_wav/dx_zhuning_instruct.wav'
            req['prompt_text'] = '并且提前给您预估了六万一千二的额度。具体的话要看审核，结果在环呗诶批批就能操作，稍后就给您发条申请短信，您尽快申请一下，好吧。'
    if spk_id == 'sh_test':
        if not req.get('ref_audio_path'):
            req['ref_audio_path'] = '/root/wts/GPT-SoVITS-main/data/instruct_wav/sh_test.wav'
            req['prompt_text'] = '应该有自己独特的理解，简单例子'
    if spk_id == 'sh_fuyuyang':
        if not req.get('ref_audio_path'):
            req['ref_audio_path'] = '/root/wts/GPT-SoVITS-main/data/instruct_wav/sh_fuyuyang_instruct.wav'
            req['prompt_text'] = '是比您自己平常去申请额度要高，利息的话也要更加便宜嘛'
    if spk_id == 'sh_zhuying':
        if not req.get('ref_audio_path'):
            req['ref_audio_path'] = '/root/wts/GPT-SoVITS-main/data/instruct_wav/sh_zhuying_instruct.wav'
            req['prompt_text'] = '看到先生咱账户的这笔额度，现在还是一个休眠状态'
    if spk_id == 'sh_94':
        if not req.get('ref_audio_path'):
            req['ref_audio_path'] = '/root/wts/GPT-SoVITS-main/data/instruct_wav/sh_94_instruct.wav'
            req['prompt_text'] = '呃我是环贝的客户经理哈，留意到您是在网上有申请过额度嘛，由于这个放款额度有限，导致部分客户申请失败'
    if spk_id == 'sh_baiying':
        if not req.get('ref_audio_path'):
            req['ref_audio_path'] = '/root/wts/GPT-SoVITS-main/data/instruct_wav/sh_baiying_instruct.wav'
            req['prompt_text'] = '啊那审核通过基本一两分钟之后啊，您也就能看到自己具体有多少额度啦，您看好吧'
    
    return req


async def async_wrap_sync_generator(sync_generator):
    """将同步生成器包装为异步生成器"""
    while True:
        # 使用异步线程获取下一个项，避免阻塞事件循环
        item = await asyncio.to_thread(lambda g: next(g, None), sync_generator)
        if item is None:
            break
        yield item

audio_cache = {"641cd51ea89f018b380f59fd073ab5c6": None,
               "e0b217a9a132345d9d923865a7aca5e1":None,
               "29f8c6af2d85f30bf4c524f25a19f1f7":None,
               "dd14d6bd53aac9928a46faabd844940d":None,
               "61b7e4dc4200df0f81ba8f5f03e7568c":None,
               "1778198ada33330bcaca7129a4bee765":None,
               "5f3a3e7521a9791e678c939b0f77cdb3":None,
               }
               

wav_dict = {"641cd51ea89f018b380f59fd073ab5c6": {
                 "hash_text":"喂您好，我是环呗客户经理，您的注册信息后台已经预审，预计额度最高61200元，具体以系统审核为准，您下载一下还呗APP,花一分钟时间补充一下资料就可以了。",
                 "input_text":"",
                 "wav_path":"/root/wts/GPT-SoVITS-main/data/wav_cache/dfdd7cce61679f7acc8b9b368c2d5d44.wav"},

            "e0b217a9a132345d9d923865a7aca5e1": {
                 "hash_text":"嗯没关系，不是现在就让您借钱哈，我们额度申请都是免费的，放着不用也没有任何费用哈，就当一个（大额）备用金，后面需要再随用随取就好，那这次61200块的预审核额度也是申请名额有限的，具体额度以审核结果为准，您可以先登录还呗APP做一个了解的好吧？",
                 "input_text":"",
                 "wav_path":"/root/wts/GPT-SoVITS-main/data/wav_cache/e0b217a9a132345d9d923865a7aca5e1.wav"},

            "29f8c6af2d85f30bf4c524f25a19f1f7": {
                 "hash_text":"给您说下，如果现在额度申请下来，还能获得最高688元的息费减免券，额度平时不用不产生费用，您就当作备用金，什么时候需要提现，审核通过最快5分钟就能到账。稍后您注意看下短信。",
                 "input_text":"",
                 "wav_path":"/root/wts/GPT-SoVITS-main/data/wav_cache/29f8c6af2d85f30bf4c524f25a19f1f7.wav"},

            "dd14d6bd53aac9928a46faabd844940d": {
                 "hash_text":"嗯您可以先把额度申请下来，满意再用，这次我们是在还呗APP上给到您免息福利，操作简单、方便，最快5分钟就能出结果了，您先申请试试嘛？",
                 "input_text":"",
                 "wav_path":"/root/wts/GPT-SoVITS-main/data/wav_cache/dd14d6bd53aac9928a46faabd844940d.wav"},

            "61b7e4dc4200df0f81ba8f5f03e7568c": {
                 "hash_text":"嗯现在是每年借款旺季，名额比较紧张，您要赶紧把额度先申请下来，额度审核通过放着不用也不会收费，稍后您收到我们的短信，打开链接就能申请。",
                 "input_text":"",
                 "wav_path":"/root/wts/GPT-SoVITS-main/data/wav_cache/61b7e4dc4200df0f81ba8f5f03e7568c.wav"},

            "1778198ada33330bcaca7129a4bee765": {
                 "hash_text":"了解了，那不打扰您了，福利先给您保留，您再考虑一下，有需要呢尽快申请，那祝您生活愉快，再见。",
                 "input_text":"",
                 "wav_path":"/root/wts/GPT-SoVITS-main/data/wav_cache/1778198ada33330bcaca7129a4bee765.wav"},

            "5f3a3e7521a9791e678c939b0f77cdb3": {
                 "hash_text":"嗯，短信已经给您发过去了，打开短信链接，就能申请额度、获得免息券，活动时间有限，请您在今天就完成申请。这里就不打扰了，感谢您对还呗的支持，再见！",
                 "input_text":"",
                 "wav_path":"/root/wts/GPT-SoVITS-main/data/wav_cache/5f3a3e7521a9791e678c939b0f77cdb3.wav"},



            "": {
                 "hash_text":"",
                 "input_text":"",
                 "wav_path":"/root/wts/GPT-SoVITS-main/data/wav_cache/.wav"},



            "": {
                 "hash_text":"",
                 "input_text":"",
                 "wav_path":"/root/wts/GPT-SoVITS-main/data/wav_cache/.wav"},



            "": {
                 "hash_text":"",
                 "input_text":"",
                 "wav_path":"/root/wts/GPT-SoVITS-main/data/wav_cache/.wav"},



            "": {
                 "hash_text":"",
                 "input_text":"",
                 "wav_path":"/root/wts/GPT-SoVITS-main/data/wav_cache/.wav"},




            }

def put_bytes_memory(file_path):
    sample_rate, data = wavfile.read(file_path)

    return data


ROBOT_PLATFORM_SAMPLE_RATE = 8000

# NOTE: 这个缓存不包含`WrapperChunk`语音帧定长滑窗算法，只是缓存原始的推理音频
@optimize_jie_tong_script_cache  # type: ignore
@cache(
    dtype=np.int16,  # type: ignore
    keys=['text', 'speaker'],
    # OSS path: {bucket}/{prefix}/{APP_NAME}/{CACHE-NAME}/{speaker}/{sample_rate}Hz/{cache}
    ossdirs=f'{{speaker}}/{ROBOT_PLATFORM_SAMPLE_RATE}Hz',
)
def text_to_speach(*, text: str, speaker: str, extra_inputs: dict) -> Generator[np.ndarray, None, None]:
    if "return_fragment" in extra_inputs and extra_inputs["return_fragment"] is False:
        raise ValueError("TTS.run only support return_fragment=True")

    _pipeline = global_model_pipline[speaker]
    if "volume" in extra_inputs:
        downsampler = Downsampler(order=8, volume=extra_inputs["volume"])
    else:
        downsampler = Downsampler(order=8)
        
    for sr, _chunk in _pipeline.run(dict(text=text, **extra_inputs)):
        output = []
        # t_0 = time.time()
        _chunk = _chunk.astype(np.int16) / 32768.0 # 归一化用于滤波的数值稳定性
        for i in range(0, len(_chunk), 1024):
            chunk = _chunk[i:i+1024]
            downsampled_chunk = downsampler.process_chunk(chunk)
            output.extend(downsampled_chunk)
        output = np.array(output)  # 最终8kHz音频
        output = np.clip(output, -1.0, 1.0)
        output_int16 = (output * 32767).astype(np.int16)
        # t_1 = time.time()
        # print('downsample time cost:', t_1-t_0,len(output))
        yield output_int16


# noinspection PyInterpreter
async def atts_handle(req:dict, spk_id):
    if "streaming_mode" in req and req["streaming_mode"] is False:
        raise ValueError("atts_handle only support streaming_mode=True")

    print('start router_req')
    req = router_req(req, spk_id)
    media_type = req.get("media_type", "wav")

    print('tts handle receive the args: ', req)
    try:
        print('start model.run(req)...')
        text = req.pop('text', '')

        # NOTE: cache every text
        tts_generator = text_to_speach(text=text, speaker=spk_id, extra_inputs=req)
        async_tts_generator = async_wrap_sync_generator(tts_generator)

        if media_type == "wav":
            yield wave_header_chunk()
            media_type = "raw"

        async for chunk in async_tts_generator:
            yield chunk
    except Exception as e:
        print('error', e)
        yield JSONResponse(status_code=400, content={"message": f"tts failed", "Exception": str(e)})


@APP.on_event("startup")
async def preload_model():
    """
    在FastAPI应用启动时被调用，可以用来加载模型、数据库连接等。
    """
    global global_model_pipline
    # 模拟一个耗时的加载过程，例如加载机器学习模型或读取大型文件
    # zhuning_pipeline = TTS(tts_config)
    # zhuning_pipeline.init_t2s_weights('/root/wts/GPT-SoVITS-main/GPT_SoVITS/pretrained_models/GPT_weights_v2/dx-zhuning-e5.ckpt') 
    # zhuning_pipeline.init_vits_weights('/root/wts/GPT-SoVITS-main/GPT_SoVITS/pretrained_models/SoVITS_weights_v2/dx-zhuning_e4_s40.pth')

    sh_fuyuyang_pipeline = TTS(tts_config)
    sh_fuyuyang_pipeline.init_t2s_weights('/root/wts/GPT-SoVITS-main/GPT_SoVITS/pretrained_models/GPT_weights_v2/sh_fuyuyang-e15.ckpt')  
    sh_fuyuyang_pipeline.init_vits_weights('/root/wts/GPT-SoVITS-main/GPT_SoVITS/pretrained_models/SoVITS_weights_v2/sh_fuyuyang_e8_s248.pth')

    sh_zhuying_pipeline = TTS(tts_config)
    sh_zhuying_pipeline.init_t2s_weights('/root/wts/GPT-SoVITS-main/GPT_SoVITS/pretrained_models/GPT_weights_v2/sh_zhuying-e15.ckpt')  
    sh_zhuying_pipeline.init_vits_weights('/root/wts/GPT-SoVITS-main/GPT_SoVITS/pretrained_models/SoVITS_weights_v2/sh_zhuying_e8_s352.pth')

    sh_94_pipeline = TTS(tts_config)
    sh_94_pipeline.init_t2s_weights('/root/wts/GPT-SoVITS-main/GPT_SoVITS/pretrained_models/GPT_weights_v2/sh_94_v2-e15.ckpt')  
    sh_94_pipeline.init_vits_weights('/root/wts/GPT-SoVITS-main/GPT_SoVITS/pretrained_models/SoVITS_weights_v2/sh_94_v2_e8.pth')

    sh_baiying_pipeline = TTS(tts_config)
    sh_baiying_pipeline.init_t2s_weights('/root/wts/GPT-SoVITS-main/GPT_SoVITS/pretrained_models/GPT_weights_v2/sh_baiying_v2-e10.ckpt')  
    sh_baiying_pipeline.init_vits_weights('/root/wts/GPT-SoVITS-main/GPT_SoVITS/pretrained_models/SoVITS_weights_v2/sh_baiying_v2_e4_s44.pth')

    global_model_pipline = {"sh_fuyuyang": sh_fuyuyang_pipeline, "sh_zhuying": sh_zhuying_pipeline,"sh_94":sh_94_pipeline,"sh_baiying":sh_baiying_pipeline}  
    _logger.info("premodel loaded successfully.")

@APP.websocket("/gptsovits/home")
async def gptsovits_home(websocket: WebSocket):
    await websocket.accept()  # 首先接受WebSocket连接
    await websocket.send_text("OK")  # 发送文本消息"OK"

@APP.websocket("/gptsovits/ws/tts/{spk_id}")
async def tts_websocket_endpoint(websocket: WebSocket, spk_id: str):
    await websocket.accept()
    
    # 初始化状态
    websocket.state.audio_queue = None
    websocket.state.producer_task = None
    websocket.state.consumer_task = None

    # try:
    #     print('start routing')
    #     router_model(spk_id)
    # except Exception as e:
    #     await websocket.send_json({"status_code": 400, "message": str(e)})
    #     return
    global tts_pipeline
    tts_pipeline = global_model_pipline[spk_id]

    try:
        while True:
            req = await websocket.receive_json()

            if req.get("command") == "START":
                _logger.info(f'start req parm: {req}')

                 # 合并音色默认参数和请求参数，并映射到内部参数名
                if spk_id in VOICE_PARAMS:
                    voice_defaults = VOICE_PARAMS[spk_id]
                    req_data = req.get('data', {})
                    
                    # 只在请求中没有提供参数时使用默认值
                    if 'seed' not in req_data:
                        req_data['seed'] = voice_defaults['seed']
                    if 'volume' not in req_data:
                        req_data['volume'] = voice_defaults['volume']
                    if 'speed_factor' not in req_data:
                        req_data['speed_factor'] = voice_defaults['speed_factor']
                    if 'text_split_method' not in req_data:
                        req_data['text_split_method'] = voice_defaults['text_split_method']
                    
                    req['data'] = req_data
                
                await websocket.send_json({"respType": 'START', "traceToken": 'token_abcd_12345'})
                # 终止之前的任务和队列
                if websocket.state.producer_task:
                    websocket.state.producer_task.cancel()
                if websocket.state.consumer_task:
                    websocket.state.consumer_task.cancel()

                # 创建新的队列和生产任务
                websocket.state.audio_queue = asyncio.Queue()
                websocket.state.producer_task = asyncio.create_task(
                    tts_producer(req, spk_id, websocket.state.audio_queue)
                )
                # print('producer_task', type(websocket.state.producer_task))

            elif req.get("command") == "GET_AUDIO":
                _logger.info(f'get_audio req parm: {req}')
                if not websocket.state.audio_queue or websocket.state.producer_task is None:
                    await websocket.send_json({
                        "status_code": 400,
                        "message": "请先发送START命令初始化"
                    })
                    continue

                # 启动消费者任务
                if websocket.state.consumer_task:
                    websocket.state.consumer_task.cancel()
                websocket.state.consumer_task = asyncio.create_task(
                    tts_consumer(websocket, websocket.state.audio_queue)
                )

            elif req.get("command") == "CANCEL":
                try:
                    # 取消所有任务并等待它们完成
                    if websocket.state.producer_task:
                        websocket.state.producer_task.cancel()
                        try:
                            await websocket.state.producer_task
                        except asyncio.CancelledError:
                            pass

                    if websocket.state.consumer_task:
                        websocket.state.consumer_task.cancel()
                        try:
                            await websocket.state.consumer_task
                        except asyncio.CancelledError:
                            pass

                    # 清空队列
                    if websocket.state.audio_queue:
                        while not websocket.state.audio_queue.empty():
                            try:
                                websocket.state.audio_queue.get_nowait()
                            except asyncio.QueueEmpty:
                                break
                        websocket.state.audio_queue = None

                    await websocket.send_json({
                        "respType": "END", 
                        "traceToken": "token_abcd_333", 
                        "reason": "CANCEL"
                    })

                except Exception as e:
                    _logger.warning(f"Cancel operation error: {e}")
                finally:
                    if websocket.application_state == WebSocketState.CONNECTED:
                        await websocket.close()

    except asyncio.CancelledError:
        # 处理连接关闭
        pass
    except WebSocketDisconnect:
        print("客户端正常断开")
    finally:
        # 清理资源
        if websocket.state.producer_task:
            websocket.state.producer_task.cancel()
        if websocket.state.consumer_task:
            websocket.state.consumer_task.cancel()

        if websocket.application_state == WebSocketState.CONNECTED:
            await websocket.close()


async def tts_producer(req: dict, spk_id: str, queue: asyncio.Queue):
    """生产者任务：生成音频并放入队列"""
    try:
        print('start tts_producer...')
        async for chunk in atts_handle(req, spk_id):
            await queue.put(chunk)
        await queue.put('end')
    except asyncio.CancelledError:
        # 确保在取消时不会留下未完成的数据
        await queue.put('end')
        raise
    except Exception as e:
        # 错误处理
        await queue.put(JSONResponse(
            content={"status_code": 500, "message": f"生成失败: {str(e)}"},
            status_code=500
        ))


from typing import List
from _batch_buffer_queue import BatchBufferQueue, Poison
class WrapperChunk:
    def __init__(self, raw_chunk):
        self.data = raw_chunk

    def pack_chunk(self):
        # pack self.data
        # print('test buffer len:', len(self.data))
        return pack_audio(BytesIO(), self.data, 8000, 'raw').getvalue()

    def __len__(self) -> int:
        return len(self.data)
    def __getitem__(self, index) -> "WrapperChunk":
        return WrapperChunk(self.data[index])
    def __add__(self, other) -> "WrapperChunk":
        if isinstance(self.data, np.ndarray) and isinstance(other.data, np.ndarray):
            res = np.concatenate((self.data, other.data))
        else:
            _logger.error(f'__add__ err => data type: {type(self.data)}; other type: {type(other.data)}')

        return WrapperChunk(res)
    def __iadd__(self, other):
        ...

async def tts_consumer(websocket: WebSocket, queue: asyncio.Queue):
    """消费者任务：从队列读取并发送数据"""

    async def sender(fixedsize_qbuffer: BatchBufferQueue):
        try:
            while True:
                wrappered_chunks: List[WrapperChunk] = await fixedsize_qbuffer.get()
                for _chunk_data in wrappered_chunks:
                    # print('ready to pack chunk', type(_chunk_data), _chunk_data)
                    await websocket.send_bytes(_chunk_data.pack_chunk())
                fixedsize_qbuffer.task_done()
        except asyncio.CancelledError:
            print('send cancel')
            if fixedsize_qbuffer.is_buffer_empty():
                pass  # sender is cancelled, and buffer is empty
            else:
                unsized_wrappered_chunk: WrapperChunk = fixedsize_qbuffer.empty_buffer()
                # print('ready to pack chunk', type(unsized_wrappered_chunk), unsized_wrappered_chunk)
                await websocket.send_bytes(unsized_wrappered_chunk.pack_chunk())

        except Exception:
            print('send exception')
            if fixedsize_qbuffer.is_buffer_empty():
                pass  # sender is cancelled, and buffer is empty
            else:
                unsized_wrappered_chunk: WrapperChunk = fixedsize_qbuffer.empty_buffer()
                # print('ready to pack chunk', type(unsized_wrappered_chunk), unsized_wrappered_chunk)
                await websocket.send_bytes(unsized_wrappered_chunk.pack_chunk())

            await websocket.send_json({"respType": "END", "traceToken": "token_abcd_222", "reason":"NORMAL"})

    _fixedsize_qbuffer = BatchBufferQueue(1600) # 32K 对应200ms 是6400，8000/5=1600
    sender_task = asyncio.create_task(sender(_fixedsize_qbuffer))
    try:
        print('start consume...')
        while True:
            chunk = await queue.get()
            if chunk =='end':  # 结束标记
                print('触发结束标记')
                _fixedsize_qbuffer.put_nowait(Poison())
                break
            if isinstance(chunk, JSONResponse):
                # 发送错误信息
                await websocket.send_json(chunk.body)
                break
            if isinstance(chunk, bytes):
                await websocket.send_bytes(chunk)
                continue
            _fixedsize_qbuffer.put_nowait( WrapperChunk(chunk) )
    except asyncio.CancelledError:
        # 确保清理所有剩余数据
        while not queue.empty():
            try:
                queue.get_nowait()
            except asyncio.QueueEmpty:
                break
        print('consume cancel....')
        await websocket.send_json({"respType": "END", "traceToken": "token_abcd_222", "reason":"CANCEL"})
        raise
    finally:
        # 在这里添加一个延时，试图减少数据丢失的风险
        await asyncio.sleep(5)  # 等待5秒
        print('consume finally')
        sender_task.cancel()
        if websocket.application_state == WebSocketState.CONNECTED:
            await websocket.close()


class CacheInvokeRequest(BaseModel):
    texts: List[str] = Field(..., description="文本列表")
    force: bool = Field(default=True, description="是否强制重新生成音频，默认为true")
    data: Optional[dict] = Field(None, description="text之外的其它参数")

class CacheInvokeResponse(BaseModel):
    message: str = Field(..., description="返回消息")
    span_id: str = Field(default='', description="OpenTelemetry span ID")
    cache_keys: List[str] = Field(..., description="缓存键列表")


@APP.post("/gptsovits/tts/{spk_id}",)
async def invoke_cache(
    *,
    spk_id: str,
    obj_in: CacheInvokeRequest,
    background_tasks: BackgroundTasks,
):
    if len(obj_in.texts) != 1:
        return JSONResponse(status_code=400, content={"message": f"目前仅支持单个文本转语音，收到的文本数量: {len(obj_in.texts)}"})
    if spk_id not in global_model_pipline:
        return JSONResponse(status_code=400, content={"message": f"spk_id: {spk_id} is not supported"})

    text = obj_in.texts[0]

    keys = {s: None if k is PLACEHOLD else k
            for s, k in text_to_speach.cache_keys(_mark_placehold=True, text=text, speaker=spk_id)}

    segments_status = text_to_speach.exists(_mark_placehold=True, text=text, speaker=spk_id)
    is_not_exist = any([v is False for v in segments_status.values()])
    if not obj_in.force and not is_not_exist:
        return {
            "message": "Audio already exists in cache",
            "cache_keys": [keys],
        }

    # 缓存接口，成功或失败通过日志记录
    async def invoke_tts_generation(text: str, spk_id: str, extra_inputs: dict):
        logdata = {
            "text": text,            
            "speaker": spk_id,
            "keys": {s: None if k is PLACEHOLD else k
                     for s, k in text_to_speach.cache_keys(_mark_placehold=True, text=text, speaker=spk_id)},
        }
        try:
            text_to_speach.delete(text=text, speaker=spk_id)
            tts_generator = text_to_speach(text=text, speaker=spk_id, extra_inputs=router_req(extra_inputs, spk_id))
            async for chunk in async_wrap_sync_generator(tts_generator):
                pass
        except Exception:
            logdata["status"] = "failed"
            _logger.exception(json.dumps(logdata, ensure_ascii=False))
        else:
            logdata["status"] = "success"
            _logger.info(json.dumps(logdata, ensure_ascii=False))

    extra_inputs = obj_in.data or {}
    background_tasks.add_task(invoke_tts_generation, text=text, spk_id=spk_id, extra_inputs=extra_inputs)
    return {
        "message": "Audio generation started in background",
        "cache_keys": [keys],
    }


class CacheExistsResponse(BaseModel):
    message: str = Field(..., description="返回消息")
    data: bool = Field(..., description="音频是否存在于缓存中")
    cache_key: Optional[str] = Field(default=None, description="缓存键")


@APP.get("/gptsovits/tts/{spk_id}/cached",)
def check_cached_exist(
    *,
    spk_id: str,
    text: Optional[str] = Query(None, description="TTS的文本内容，必填"),
):
    if spk_id not in global_model_pipline:
        return JSONResponse(status_code=400, content={"message": f"spk_id: {spk_id} is not supported"})

    if text is None:
        return JSONResponse(status_code=400, content={"message": "text is required"})

    segments_status = text_to_speach.exists(_mark_placehold=True, text=text, speaker=spk_id)
    is_not_exist = any([v is False for v in segments_status.values()])

    rsp_segments = {s: None if v is PLACEHOLD else v for s, v in segments_status.items()}

    if is_not_exist:
        return JSONResponse(status_code=404, content={
            "message": "Audio does not exist in cache",
            "data": False,
            "segments": rsp_segments
        })

    return {
        "message": "Audio exists in cache",
        "data": True,
        "cache_key": "",  # remove next time
        "segments": rsp_segments
    }



# FIXME
# @APP.get("/gptsovits/tts/{spk_id}/cached/{key}",)  # response_model=CacheExistsResponse)
# def check_cached_exist_by_key(
#     *,
#     spk_id: str,
#     key: str,
# ):
#     if spk_id not in global_model_pipline:
#         return JSONResponse(status_code=400, content={"message": f"spk_id: {spk_id} is not supported"})

#     osspath, _ = text_to_speach._redis_get(key)
#     if osspath:
#         return {
#             "message": "Audio exists in cache",
#             "data": True,
#             "cache_key": key,
#         }
#     return JSONResponse(status_code=404, content={
#         "message": "Audio does not exist in cache", "data": False
#     })



class DeleteCachedRequest(BaseModel):
    texts: List[str] = Field(..., description="文本列表")

@APP.delete("/gptsovits/tts/{spk_id}/cached",)
def delete_cached(
    *,
    spk_id: str,
    obj_in: DeleteCachedRequest,
):
    if spk_id not in global_model_pipline:
        return JSONResponse(status_code=400, content={"message": f"spk_id: {spk_id} is not supported"})

    rets = []
    for text in obj_in.texts:
        rets.append({
            "text": text,
            "results": [{"segment": segment,
                         "key": key,
                         "result": False if isinstance(result, Exception) else result,
                         "message": str(result) if isinstance(result, Exception) else ""}
                        for segment, (key, result) in text_to_speach.delete(text=text, speaker=spk_id).items()],
        })
    return {"results": rets}

# FIXME
# @APP.delete("/gptsovits/tts/{spk_id}/cached/{key}",)
# def delete_cached_by_key(
#     *,
#     spk_id: str,
#     key: str,
# ):
#     osspath, _ = text_to_speach._redis_get(key)
#     if not osspath:
#         return {"result": None}

#     try:
#         text_to_speach._delete(key)
#         try:
#             text_to_speach._s3.rm(osspath)
#         except Exception:
#             _logger.warning(f"删除OSS文件：{osspath} 失败", exc_info=True)
#         return {"result": True}
#     except Exception:
#         _logger.exception(f"删除Redis key：{key} 失败")
#         return {"result": False}


@APP.get("/control")
async def control(command: str = None):
    if command is None:
        return JSONResponse(status_code=400, content={"message": "command is required"})
    handle_control(command)


@APP.get("/tts")
async def tts_get_endpoint(
                        text: str = None,
                        text_lang: str = None,
                        ref_audio_path: str = None,
                        aux_ref_audio_paths:list = None,
                        prompt_lang: str = None,
                        prompt_text: str = "",
                        top_k:int = 5,
                        top_p:float = 1,
                        temperature:float = 1,
                        text_split_method:str = "cut0",
                        batch_size:int = 1,
                        batch_threshold:float = 0.75,
                        split_bucket:bool = True,
                        speed_factor:float = 1.0,
                        fragment_interval:float = 0.3,
                        seed:int = -1,
                        media_type:str = "wav",
                        streaming_mode:bool = False,
                        parallel_infer:bool = True,
                        repetition_penalty:float = 1.35
                        ):
    req = {
        "text": text,
        "text_lang": text_lang.lower(),
        "ref_audio_path": ref_audio_path,
        "aux_ref_audio_paths": aux_ref_audio_paths,
        "prompt_text": prompt_text,
        "prompt_lang": prompt_lang.lower(),
        "top_k": top_k,
        "top_p": top_p,
        "temperature": temperature,
        "text_split_method": text_split_method,
        "batch_size":int(batch_size),
        "batch_threshold":float(batch_threshold),
        "speed_factor":float(speed_factor),
        "split_bucket":split_bucket,
        "fragment_interval":fragment_interval,
        "seed":seed,
        "media_type":media_type,
        "streaming_mode":streaming_mode,
        "parallel_infer":parallel_infer,
        "repetition_penalty":float(repetition_penalty)
    }
    return await atts_handle(req)
                

@APP.post("/tts")
async def tts_post_endpoint(request: TTS_Request):
    req = request.dict()
    return await atts_handle(req)


@APP.get("/set_refer_audio")
async def set_refer_aduio(refer_audio_path: str = None):
    try:
        tts_pipeline.set_ref_audio(refer_audio_path)
    except Exception as e:
        return JSONResponse(status_code=400, content={"message": f"set refer audio failed", "Exception": str(e)})
    return JSONResponse(status_code=200, content={"message": "success"})


# @APP.post("/set_refer_audio")
# async def set_refer_aduio_post(audio_file: UploadFile = File(...)):
#     try:
#         # 检查文件类型，确保是音频文件
#         if not audio_file.content_type.startswith("audio/"):
#             return JSONResponse(status_code=400, content={"message": "file type is not supported"})
        
#         os.makedirs("uploaded_audio", exist_ok=True)
#         save_path = os.path.join("uploaded_audio", audio_file.filename)
#         # 保存音频文件到服务器上的一个目录
#         with open(save_path , "wb") as buffer:
#             buffer.write(await audio_file.read())
            
#         tts_pipeline.set_ref_audio(save_path)
#     except Exception as e:
#         return JSONResponse(status_code=400, content={"message": f"set refer audio failed", "Exception": str(e)})
#     return JSONResponse(status_code=200, content={"message": "success"})

@APP.websocket("/set_gpt_weights")
async def set_gpt_weights(websocket: WebSocket):
    await websocket.accept()
    try:
        weights_path = await websocket.receive_text()
        if weights_path in ["", None]:
            await websocket.send_json({"status_code": 400, "message": "gpt weight path is required"})
        else:
            tts_pipeline.init_t2s_weights(weights_path)
            await websocket.send_json({"status_code": 200, "message": "success"})
    except WebSocketDisconnect:
        pass
    except Exception as e:
        await websocket.send_json({"status_code": 400, "message": "change gpt weight failed", "Exception": str(e)})
    finally:
        await websocket.close()

@APP.websocket("/set_sovits_weights")
async def set_sovits_weights(websocket: WebSocket):
    await websocket.accept()
    try:
        weights_path = await websocket.receive_text()
        if weights_path in ["", None]:
            await websocket.send_json({"status_code": 400, "message": "sovits weight path is required"})
        else:
            tts_pipeline.init_vits_weights(weights_path)
            await websocket.send_json({"status_code": 200, "message": "success"})
    except WebSocketDisconnect:
        pass
    except Exception as e:
        await websocket.send_json({"status_code": 400, "message": "change sovits weight failed", "Exception": str(e)})
    finally:
        await websocket.close()


try:
    from prometheus_client import make_asgi_app
except ImportError as e:
    @APP.get("/metrics")
    async def metrics_error1():
        return JSONResponse(status_code=501, content={"message": "prometheus_client 未安装，无法提供监控指标接口。"})
    @APP.get("/metrics/")
    async def metrics_error2():
        return JSONResponse(status_code=501, content={"message": "prometheus_client 未安装，无法提供监控指标接口。"})
else:
    metrics_app = make_asgi_app()
    APP.mount("/metrics", metrics_app)


if __name__ == "__main__":
    try:
        # uvicorn.run(app=APP, ... workers=4) WARNING: You must pass the application as an import string to enable 'reload' or 'workers'.
        # uvicorn.run("api_v3_ws:APP", host=host, port=port, workers=1)  # opentelemetry not support well.
        uvicorn.run(app=APP, host=host, port=port)  # pass application directly, and keep workers not set

    except Exception as e:
        traceback.print_exc()
        os.kill(os.getpid(), signal.SIGTERM)
        exit(0)
