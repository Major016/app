import base64
import os
import requests


host = "https://openspeech.bytedance.com"


def train(appid, token, audio_path, spk_id):
    url = host + "/api/v1/mega_tts/audio/upload"
    headers = {
        "Content-Type": "application/json",
        "Authorization": "Bearer;" + token,
        "Resource-Id": "volc.megatts.voiceclone",
    }
    encoded_data, audio_format = encode_audio_file(audio_path)
    audios = [{"audio_bytes": encoded_data, "audio_format": audio_format}]
    data = {"appid": appid, "speaker_id": spk_id, "audios": audios, "source": 2,"language": 0, "model_type": 1}
    response = requests.post(url, json=data, headers=headers)
    print("status code = ", response.status_code)
    if response.status_code != 200:
        raise Exception("train请求错误:" + response.text)
    print("headers = ", response.headers)
    print(response.json())


def get_status(appid, token, spk_id):
    url = host + "/api/v1/mega_tts/status"
    headers = {
        "Content-Type": "application/json",
        "Authorization": "Bearer;" + token,
        "Resource-Id": "volc.megatts.voiceclone",
    }
    body = {"appid": appid, "speaker_id": spk_id}
    response = requests.post(url, headers=headers, json=body)
    print(response.json())


def encode_audio_file(file_path):
    with open(file_path, 'rb') as audio_file:
        audio_data = audio_file.read()
        encoded_data = str(base64.b64encode(audio_data), "utf-8")
        audio_format = os.path.splitext(file_path)[1][1:]  # 获取文件扩展名作为音频格式
        return encoded_data, audio_format


if __name__ == "__main__":
    appid = "8902794614"
    token = "kIzbxNCvZSCQ8RZxNHmQcpyktaqOgkO4"
    spk_id = "S_ZS5WLC7n1"
    audio_path = "C:\\Users\\mayongzhi\\Desktop\\shuhe_zhuning\\shuhe_zhuning_25.wav"
    # audio_path = "C:\\Users\\mayongzhi\\Desktop\\20250729_090020.m4a"
    train(appid=appid, token=token, audio_path=audio_path, spk_id=spk_id)
    get_status(appid=appid, token=token, spk_id=spk_id)

    # headers = {'Server': 'Tengine', 'Content-Type': 'application/json; charset=utf-8', 'Content-Length': '75',
    #            'Connection': 'keep-alive', 'Date': 'Mon, 28 Jul 2025 10:30:15 GMT',
    #            'X-Tt-Logid': '20250728183001C39C679B2F6D8C4197D1', 'Api-Service-Host': '10.148.20.29',
    #            'server-timing': 'inner; dur=9357, cdn-cache;desc=MISS,edge;dur=4,origin;dur=14002',
    #            'x-tt-trace-host': '015ba6faa2ce8fcfb42f0c19096ee19745424fffd8a4cb39257c2d6d9e206219941cb6023fc8ee4d72b2f176d31945334063a7f601f4c6d3d7af0dae10f9d4e7d7b0784f8d70521aa927bce0232532f9aec6083823188c09cf69768c148eb8db50',
    #            'x-tt-trace-tag': 'id=03;cdn-cache=miss;type=dyn',
    #            'x-tt-trace-id': '00-250728183001C39C679B2F6D8C4197D1-5AA9F84C266FC0C7-00',
    #            'Via': 'ens-cache8.l2em21-5[14002,0], dynamic1.cn4092[14006,0]', 'Timing-Allow-Origin': '*',
    #            'EagleId': '7ae1d8b717536986010141581e'}
    # {'BaseResp': {'StatusCode': 0, 'StatusMessage': ''}, 'speaker_id': 'S_ZS5WLC7n1'}
    # {'BaseResp': {'StatusCode': 0, 'StatusMessage': ''}, 'create_time': 1753698615000,
    #  'icl_speaker_id': 'ICL_c855169570fe', 'language': 0, 'speaker_id': 'S_ZS5WLC7n1', 'status': 1}

    # status
    # code = 200
    # headers = {'Server': 'Tengine', 'Content-Type': 'application/json; charset=utf-8', 'Content-Length': '75',
    #            'Connection': 'keep-alive', 'Date': 'Fri, 05 Sep 2025 09:44:08 GMT',
    #            'X-Tt-Logid': '2025090517435691B03C7BFE5C6BC8A1E6', 'Api-Service-Host': '10.148.20.26',
    #            'server-timing': 'inner; dur=8198, cdn-cache;desc=MISS,edge;dur=0,origin;dur=12869',
    #            'x-tt-trace-host': '015ba6faa2ce8fcfb42f0c19096ee19745b510e77202e2dd1fb546d75378f24c76f5b3884e74e27b096d41cc7de68e7be48d54ae2dfb33c0a1ac2dd34eb650dc1fa4deba291991ef79baa787e29844b077dc21167417a1a72d6d56df4226b842ec',
    #            'x-tt-trace-tag': 'id=03;cdn-cache=miss;type=dyn',
    #            'x-tt-trace-id': '00-25090517435691B03C7BFE5C6BC8A1E6-667A8CC519FB4874-00',
    #            'Via': 'dynamic8.cn1402[12869,0]', 'Timing-Allow-Origin': '*', 'EagleId': '65597d2c17570654359496194e'}
    # {'BaseResp': {'StatusCode': 0, 'StatusMessage': ''}, 'speaker_id': 'S_ZS5WLC7n1'}
    # {'BaseResp': {'StatusCode': 0, 'StatusMessage': ''}, 'create_time': 1753698615000,
    #  'icl_speaker_id': 'ICL_ca68226d40fc', 'language': 0, 'speaker_id': 'S_ZS5WLC7n1', 'status': 1}