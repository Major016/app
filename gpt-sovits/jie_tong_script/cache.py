from __future__ import annotations
import functools
from logging import getLogger
from typing import Dict, Generator, Tuple, Union

from opentelemetry.metrics import CallbackOptions, Observation, get_meter
from cjjai.cache.audio import AudioGeneratorCacheWrapper

from .placeholder import has_placehold, PLACEHOLD
from .regex_splitter import split_by_punctuation

_logger = getLogger(__name__)


def jie_tong_script_split(text: str, too_short_length: int = 3):
    """
    Args:
        too_short_length (int): 默认值3， 长度3认为至少包含一个标点符号。
    """
    new_splited = []
    segments = split_by_punctuation(text)
    if len(segments) < 2:
        return segments

    for j in range(1, len(segments), 2):
        i = j - 1
        if len(segments[i]) <= too_short_length or len(segments[j]) <= too_short_length:
            new_segment = segments[i] + segments[j]
            new_splited.append(new_segment)
        else:
            new_splited.append(segments[i])
            new_splited.append(segments[j])
    if j < len(segments) - 1:
        assert j == len(segments) - 2
        if len(segments[j+1]) <= too_short_length:
            new_splited[-1] = new_splited[-1] + segments[j+1]
        else:
            new_splited.append(segments[j+1])
    return new_splited


class optimize_jie_tong_script_cache:
    def __init__(self, wrapped_instance: AudioGeneratorCacheWrapper):
        self.wrapped_instance = wrapped_instance
        functools.update_wrapper(self, self.wrapped_instance.__call__)

        self._hit_length = 0
        self._miss_length = 0

        self._meter = get_meter(self.wrapped_instance.func.__name__)

        def _get_hit_length(options: CallbackOptions):
            yield Observation(self._hit_length, {"type": self.__class__.__name__, "name": self.wrapped_instance.func.__name__})

        def _get_miss_length(options: CallbackOptions):
            yield Observation(self._miss_length, {"type": self.__class__.__name__, "name": self.wrapped_instance.func.__name__})

        self.cache_info_hit_length_counter = self._meter.create_observable_counter(
            name=f"cache_info.hit_length",
            callbacks=[_get_hit_length],
        )
        self.cache_info_miss_length_counter = self._meter.create_observable_counter(
            name=f"cache_info.miss_length",
            callbacks=[_get_miss_length],
        )

    def __call__(self, *args, text: str, **kwargs):
        """
        Examples:

          - 这件事对[MTAwMDAxBBEQfstpTIElOoc98vaVeM][MTAwMDAxxlkY0wrFSpYj1FBBdvqYCw]本人很重要，希望您能转告他今天尽快处理在环呗的业务，打扰您了，再见！
            这件事对李超先生本人很重要，希望您能转告他今天尽快处理在环呗的业务，打扰您了，再见！
        """
        for segment, key in self.cache_keys(_mark_placehold=True, text=text, **kwargs):
            last_cinfo = self.wrapped_instance.cache_info()
            if key is PLACEHOLD:
                _logger.debug(f"{'Skip placehold':<16}: {segment}")
            else:
                _logger.debug(f"{'TTS-with-cache':<16}: {segment}")
                yield from self.wrapped_instance.__call__(*args, text=segment, **kwargs)
            new_cinfo = self.wrapped_instance.cache_info()
            if new_cinfo.hits == last_cinfo.hits and new_cinfo.misses - last_cinfo.misses == 1:
                self._miss_length += len(segment)
            elif new_cinfo.misses == last_cinfo.misses and new_cinfo.hits - last_cinfo.hits == 1:
                self._hit_length += len(segment)
            else:
                pass  # ignore other cases

    def __getattr__(self, name):
        return getattr(self.wrapped_instance, name)

    def cache_keys(
        self, *, text: str, _mark_placehold=True, **kwargs
    ) -> Generator[Tuple[str, Union[str, object]], None, None]:
        if _mark_placehold:
            for segment in jie_tong_script_split(text):
                if has_placehold(segment):
                    yield segment, PLACEHOLD
                else:
                    yield segment, self.wrapped_instance.cache_key(text=segment, **kwargs)
            return
        else:
            for segment in jie_tong_script_split(text):
                yield segment, self.wrapped_instance.cache_key(text=segment, **kwargs)
            return

    # Override delete biz logic
    def delete(
        self, *, text: str, **kwargs
    ) -> Dict[str, Tuple[str, Union[bool, None, Exception]]]:
        result = {}
        # try delete the placehold segment anyway
        for segment, k in self.cache_keys(_mark_placehold=False, text=text, **kwargs):
            try:
                r = self.wrapped_instance.cache.delete(k)
            except Exception as e:
                r = e
            result[segment] = (k, r)
        return result

    def exists(
        self, *, text: str, _mark_placehold: bool = True, **kwargs
    ) -> Dict[str, Union[bool, object]]:
        """
        Examples:

          - 这件事对[MTAwMDAxBBEQfstpTIElOoc98vaVeM][MTAwMDAxxlkY0wrFSpYj1FBBdvqYCw]本人很重要，希望您能转告他今天尽快处理在环呗的业务，打扰您了，再见！
            这件事对李超先生本人很重要，希望您能转告他今天尽快处理在环呗的业务，打扰您了，再见！
        """
        if not _mark_placehold:
            return {segment: bool(self.wrapped_instance.cache.redis.get(key))
                    for segment, key in self.cache_keys(_mark_placehold=False, text=text, **kwargs)}
        return {s: PLACEHOLD if k is PLACEHOLD else bool(self.wrapped_instance.cache.redis.get(k))
                for s, k in self.cache_keys(_mark_placehold=True, text=text, **kwargs)}
