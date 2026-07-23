#!/usr/bin/env python3
# Copyright (C) Alibaba Group. All Rights Reserved.
# MIT License (https://opensource.org/licenses/MIT)

import os
import wave

import dashscope
from dashscope.audio.tts_v2 import SpeechSynthesizer, AudioFormat

text_to_synthesize = '想不到时间过得这么快！昨天和你视频聊天，看到你那自豪又满意的笑容，我的心里呀，就如同喝了一瓶蜜一样甜呢！真心为你开心呢！'
file_to_save = 'result.mp3'
file_to_save2 = 'result2.mp3'

def init_dashscope_api_key():
    '''
    Set your DashScope API-key. More information:
    https://github.com/aliyun/alibabacloud-bailian-speech-demo/blob/master/PREREQUISITES.md
    '''
    if 'DASHSCOPE_API_KEY' in os.environ:
        dashscope.api_key = os.environ[
            'DASHSCOPE_API_KEY']  # load API-key from environment variable DASHSCOPE_API_KEY
    else:
        # dashscope.api_key = '<your-dashscope-api-key>'  # set API-key manually
        os.environ['TML_ENV'] = 'SIT'
        from tmlpatch.keeper import keeper
        # 使用dashscope 中的api key，如 sk-3ggggxxxxxxxxxxxxx
        print(keeper['dashscope.api_key'])
        print(keeper['dashscope.base_url'])
        dashscope.api_key = keeper['dashscope.api_key']
        dashscope.base_url = keeper['dashscope.base_url']


def synthesize_speech_from_text(text, file_path):
    '''
    Synthesize speech with given text, sync call and save the audio data into file_path
    For more information, please refer to https://help.aliyun.com/document_detail/2712523.html
    '''
    # Initialize the speech synthesizer
    # you can customize the synthesis parameters, like voice, format, sample_rate or other parameters
    speech_synthesizer = SpeechSynthesizer(model='cosyvoice-v2',
                                           voice='longhua_v2',
                                           format=AudioFormat.PCM_8000HZ_MONO_16BIT,
                                           callback=None)
    audio = speech_synthesizer.call(text)

    # Save the synthesized audio to a file
    # with open(file_path, 'wb') as f:
    #     f.write(audio)

    with wave.open(file_path, 'wb') as wf:
        wf.setnchannels(1)  # 单声道
        wf.setsampwidth(2)  # 16-bit
        wf.setframerate(8000)
        wf.writeframes(audio)

    print(f'Synthesized text {text} to file : {file_path}')
    print('[Metric] requestId: {}, first package delay ms: {}'.format(
        speech_synthesizer.get_last_request_id(),
        speech_synthesizer.get_first_package_delay()))






# main function
if __name__ == '__main__':
    init_dashscope_api_key()
    for i in range(3):
        synthesize_speech_from_text(text=text_to_synthesize, file_path=file_to_save)
