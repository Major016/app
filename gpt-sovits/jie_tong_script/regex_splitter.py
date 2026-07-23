from __future__ import annotations
import re
import json
from collections import deque
from pathlib import Path
from typing import List


def splitter(text: str) -> List[str]:
    segments = deque([text])
    for symbol in '，。':
        curr_seg, latest_seg = '', segments[-1]
        while curr_seg != latest_seg:
            curr_seg = segments.popleft()
            splitted = curr_seg.split(symbol)
            for i, sub in enumerate(splitted):
                segments.append(sub+symbol if i<len(splitted)-1 else sub)
    return list(segments)


def split_by_punctuation(text: str) -> List[str]:
    punctuation = '，。！？、；：'
    segments = [s for s in re.split(r'([，。！？、；：])', text) if s]
    result = []
    for seg in segments:
        if seg in punctuation and len(result) >= 1:
            result[-1] += seg
        if seg not in punctuation:
            result.append(seg)
    return result
