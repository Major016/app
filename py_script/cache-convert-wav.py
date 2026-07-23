"""
pip install \
    --extra-index-url http://registry.caijj.net/repository/pypi-hosted/simple \
    'shuheo-caijiajia-ai-cache[audio]==0.3.1'
"""
import os
import struct
import tempfile
import zipfile
from logging import getLogger
from pathlib import Path
from typing import List

from redis import Redis
from s3fs import S3FileSystem

# from cjjai.cache.exceptions import OSSPathNotFoundError, CachedFileReadError

_logger = getLogger(__name__)


def save_wav_file(
    filename: str,
    audio_chunks: List[bytes],
    channels: int,
    sample_rate: int,
    sample_width: int,
    is_float: bool = False
):
    """
    一个更通用的函数，用于将音频块保存为 WAV 文件。

    Args:
        filename: 要保存的文件名.
        audio_chunks: 音频数据块列表.
        channels: 通道数.
        sample_rate: 采样率.
        sample_width: 采样宽度 (字节数, 例如 2 for 16-bit, 4 for 32-bit).
        is_float: 如果是浮点数格式则为 True.
    """
    combined_audio = b''.join(audio_chunks)

    bits_per_sample = sample_width * 8
    byte_rate = sample_rate * channels * sample_width
    block_align = channels * sample_width
    audio_format = 3 if is_float else 1
    
    subchunk2_size = len(combined_audio)
    chunk_size = 36 + subchunk2_size

    with open(filename, 'wb') as f:
        f.write(b'RIFF')
        f.write(struct.pack('<I', chunk_size))
        f.write(b'WAVEfmt ')
        f.write(struct.pack('<I', 16))
        f.write(struct.pack('<H', audio_format))
        f.write(struct.pack('<H', channels))
        f.write(struct.pack('<I', sample_rate))
        f.write(struct.pack('<I', byte_rate))
        f.write(struct.pack('<H', block_align))
        f.write(struct.pack('<H', bits_per_sample))
        f.write(b'data')
        f.write(struct.pack('<I', subchunk2_size))
        f.write(combined_audio)
    return filename


def get_audio_from_cache(
    key: str,
    redis: Redis,
    s3: S3FileSystem,
    destination: Path,
    sample_rate: int = 24000,
):
    osspath = redis.get(key)
    if not osspath:
        # raise OSSPathNotFoundError(f"Not found {key}")
        raise ValueError(f"Not found {key}")
    print(f'osspath: {osspath}')
    raw_audio = []
    with tempfile.TemporaryDirectory() as tmp_dir, \
            tempfile.TemporaryDirectory() as cache_dir:
        cached_file, cachedir = Path(tmp_dir) / 'cached.zip', Path(cache_dir)
        try:
            s3.get(osspath, str(cached_file))
            with zipfile.ZipFile(cached_file, 'r') as zf:
                zf.extractall(cachedir)
        except Exception as e:
            # raise CachedFileReadError("读取缓存文件时发生错误") from e
            raise ValueError("读取缓存文件时发生错误") from e


        _logger.debug(f"Hit cache_key: {key}; Generator audio stream by cache file {osspath}")
        for bin_file in sorted(cachedir.glob("*.bin"), key=lambda file: file.name):
            raw_audio.append(bin_file.read_bytes())
    save_wav_file(destination, raw_audio, channels=1, sample_rate=sample_rate, sample_width=2, is_float=False)


if __name__ == "__main__":
    redis = Redis(host='cjjgptsovits.redis.ali-bj-bdsit01.shuheo.net', port=6379, db=2, decode_responses=True)
    kwargs  = {}
    (
        kwargs.setdefault("config_kwargs", {}) # ensure config_kwargs
        .setdefault("s3", {})  # ensure s3
        .update({"addressing_style": "virtual"})  # Aliyun OSS MUST be virtual
    )
    s3 = S3FileSystem(
        key="xxxxxxxxxxxxxxxxxxxxxxxx",
        secret="xxxxxxxxxxxxxxxxxxxxxxxx",
        endpoint_url="https://oss-cn-beijing.aliyuncs.com",
        **kwargs
    )

    get_audio_from_cache(
        # key="aitts:text_to_speach:51b2763247465b3c02a34cceae5af3633128ce87aaf02f7a5dd89f914f492829",
        # key="aitts:text_to_speach:242bb334ac3893a48d3dcf89441685bc1af5644beab40ee29f67625e5fa6021e",
        # key="aitts:text_to_speach:2f5818804200b4ef19d3aa771a46278cbd3f6fa2a7412721f770447b89dc0734",
        # key="aitts:text_to_speach:d1dc7f0b141e7131d24a7b9c519244e6c64f70121ae79c525fc7ef835fa1635f",

        # key="aitts:text_to_speach:24a4b0deb7836f8266319aa4c1982df850786cb51e05f5ca7e669134083b73f1",
        # key="aitts:text_to_speach:b8acdca3290a11904415cc2cc5fec219212a70538cb20e4deb2fb65c2151a9ba",
        # key="aitts:text_to_speach:52249b0b86b98dff39f5f5d67724862272025ed79deffc1cb583a146412f93ad",
        # key="aitts:text_to_speach:33ceeca0dd2863173533667536352d05c14eb57ea89c86ca7ff9e477e2a5565a",
        # key="aitts:text_to_speach:a2a3fc60e20e52c3051efb256a9bf9eecced7f9c620729d2b03a455e82246be1",
        key="aitts:text_to_speach:c2da5954c946f1d1bc25c3085f83ea30240abd849777170a3eff44d66500d2bd",
        redis=redis,
        s3=s3,
        destination=Path(os.path.join(os.path.dirname(__file__), "tts_shuhe_audio_output/c2da5954c946f1d1bc25c3085f83ea30240abd849777170a3eff44d66500d2bd.wav")),
        sample_rate=8000,
    )
