from __future__ import annotations
import json
from pathlib import Path

import pandas as pd

from .placeholder import (
    count_char,
    has_placehold,
)
from .cache import jie_tong_script_split
from .regex_splitter import split_by_punctuation


def read_sample(sample_file = None):

    if not sample_file:
        current_folder = Path(__file__).absolute().parent
        # .
        # +- ${project}/
        # |   +- jie_tong_script/
        # |        +-- helper.py  # <= = `__file__`
        # |- samples/捷通话术样例-20250723.xlsx
        samples_folder = current_folder.parent.parent / 'samples'
        sample_file = samples_folder / '捷通话术样例-20250723.xlsx'

    assert sample_file.exists()
    return pd.read_excel(sample_file, header=None)


def text_split_with_count(row, placehold_as: int = 5):
    segments = split_by_punctuation(row.iloc[0])
    d = {count_char(seg, placehold_as): seg for seg in segments}
    return json.dumps(d, ensure_ascii=False, indent=2)


def text_split_and_merge_too_short_with_count(row, placehold_as: int = 5):
    segments = jie_tong_script_split(row.iloc[0])
    d = {count_char(seg, placehold_as): seg for seg in segments}
    return json.dumps(d, ensure_ascii=False, indent=2)


def estimate_hit_ratio(row):
    d = json.loads(row['segments'])
    total = sum(map(int, d.keys()))
    cache_cnt = sum(map(lambda t: int(t[0]), filter(lambda t: not has_placehold(t[1]), d.items())))
    return cache_cnt / total


# def display():
    # df = read_sample()
    # for i, (idx, row) in enumerate(df.iterrows()):
    #     if i > 10:
    #         break
    #     print('-'*20, f'    {row.iloc[0]}    ')
    #     for seg in split_by_punctuation(row.iloc[0]):
    #         print(f'{str(has_placehold(seg)):<6} | {seg}')
