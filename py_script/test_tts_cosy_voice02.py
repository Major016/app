# !/usr/bin/env python3
# Copyright (C) Alibaba Group. All Rights Reserved.
# MIT License (https://opensource.org/licenses/MIT)

import os
import sys
import threading
import wave

import dashscope
from dashscope.audio.tts_v2 import *

# sys.path.append(
#     os.path.join(os.path.dirname(os.path.abspath(__file__)),
#                  '../../../utils/python'))

from RealtimeMp3Player import RealtimeMp3Player

text_to_synthesize = '想不到时间过得这么快！昨天和你视频聊天，看到你那自豪又满意的笑容，我的心里呀，就如同喝了一瓶蜜一样甜呢！真心为你开心呢！'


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


def synthesis_text_to_speech_and_play_by_streaming_mode(text):
    '''
    Synthesize speech with given text by streaming mode, async call and play the synthesized audio in real-time.
    for more information, please refer to https://help.aliyun.com/document_detail/2712523.html
    '''
    player = RealtimeMp3Player()
    # start player
    player.start()

    complete_event = threading.Event()

    # Define a callback to handle the result

    class Callback(ResultCallback):
        def on_open(self):
            self.file = open('result2.wav', 'wb')
            print('websocket is open.')

            self.file2 = wave.open('result3.wav', 'wb')
            self.file2.setnchannels(1)  # 单声道
            self.file2.setsampwidth(2)  # 16-bit
            self.file2.setframerate(8000)

        def on_complete(self):
            print('speech synthesis task complete successfully.')
            complete_event.set()

        def on_error(self, message: str):
            print(f'speech synthesis task failed, {message}')

        def on_close(self):
            print('websocket is closed.')

        def on_event(self, message):
            # print(f'recv speech synthsis message {message}')
            pass

        def on_data(self, data: bytes) -> None:
            # send to player
            player.write(data)
            # save audio to file
            self.file.write(data)
            self.file2.writeframes(data)

    # Call the speech synthesizer callback
    synthesizer_callback = Callback()

    # Initialize the speech synthesizer
    # you can customize the synthesis parameters, like voice, format, sample_rate or other parameters
    speech_synthesizer = SpeechSynthesizer(model='cosyvoice-v2',
                                           voice='longhua_v2',
                                           format=AudioFormat.PCM_8000HZ_MONO_16BIT,
                                           # format=AudioFormat.WAV_8000HZ_MONO_16BIT,
                                           callback=synthesizer_callback)

    speech_synthesizer.call(text)
    print('Synthesized text: {}'.format(text))
    complete_event.wait()
    player.stop()
    print('[Metric] requestId: {}, first package delay ms: {}'.format(
        speech_synthesizer.get_last_request_id(),
        speech_synthesizer.get_first_package_delay()))




# main function
if __name__ == '__main__':
    init_dashscope_api_key()
    synthesis_text_to_speech_and_play_by_streaming_mode(
        text=text_to_synthesize)