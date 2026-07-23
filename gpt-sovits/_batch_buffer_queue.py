from __future__ import annotations

import asyncio
import operator
import functools
from typing import List, Protocol, Iterable, Sequence


class ChunkData(Protocol):
    def __len__(self) -> int:
        ...
    def __getitem__(self, index) -> "ChunkData":
        ...
    def __add__(self, other) -> "ChunkData":
        ...
    def __iadd__(self, other):
        ...

class Poison(Exception):
    ...

class BatchBufferQueue(asyncio.Queue):
    def __init__(self, size: int, *args, **kwargs):
        super().__init__(*args, **kwargs)

        self._size = size
        self._buffer: List[ChunkData] = []
        self._cnt = 0

    async def get(self) -> List[ChunkData]:
        result = []

        chunk_data: ChunkData = await super().get()
        if isinstance(chunk_data, Poison):
            raise Exception()
        while self._cnt + len(chunk_data) >= self._size:
            fillin, chunk_data = chunk_data[:self._size - self._cnt], chunk_data[self._size - self._cnt:]
            self._buffer.append(fillin)
            result.append(functools.reduce(lambda x, y: x + y, self._buffer))
            # Reset
            self._buffer, self._cnt = [], 0
        # Remain
        self._buffer.append(chunk_data)
        self._cnt += len(chunk_data)
        return result

    def is_buffer_empty(self):
        return not self._cnt

    def empty_buffer(self) -> ChunkData:
        if self.is_buffer_empty():
            raise asyncio.QueueEmpty
        unsized_chunk = functools.reduce(lambda x, y: x+y, self._buffer)
        self._buffer, self._cnt = [], 0
        return unsized_chunk


# Basic Algorithm
def fixed_size_buffer(
    iterable: Iterable[ChunkData],
    size: int,
    *,
    padding_value: ChunkData = None
) -> Iterable[ChunkData]:
    _buffer: List[ChunkData]
    _buffer, _cnt = [], 0
    for chunk_data in iterable:
        while _cnt + len(chunk_data) >= size:
            fillin, chunk_data = chunk_data[:size - _cnt], chunk_data[size - _cnt:]
            _buffer.append(fillin)
            yield functools.reduce(lambda x, y: x + y, _buffer)
            # Reset
            _buffer, _cnt = [], 0

        _buffer.append(chunk_data)
        _cnt += len(chunk_data)

    if padding_value is None:
        yield functools.reduce(lambda x, y: x + y, _buffer)
    # Padding
    else:
        yield functools.reduce(lambda x, y: x + y, _buffer) + \
            functools.reduce(lambda x, y: x + y, [padding_value] * ((size - _cnt) // len(padding_value)))


if __name__ == "__main__":
    from pprint import pprint
    # Simple test
    data = ['a' * 50, 'b' * 5, 'c' * 20, 'd' * 11]
    pprint(data)
    for i in fixed_size_buffer(data, 20, padding_value='_'):
        print(len(i), i)

    print("=" * 80)

    # Asyncio test
    import time

    async def worker(name, buffer_queue: BatchBufferQueue):
        try:
            while True:
                # Get a "work item" out of the queue.
                fixed_size_data = await buffer_queue.get()
                for i in fixed_size_data:
                    print("Fixed chunk result: ", len(i), i)
                buffer_queue.task_done()  # Notify the queue that the "work item" has been processed.
        except asyncio.CancelledError as e:
            print(f"[DEBUG] ******** CancelledError {e}")
            if buffer_queue.is_buffer_empty():
                print("Cancel and buffer is empty")
            else:
                last_one_is_unsized_data = buffer_queue.empty_buffer()
                print("Cancel unsized chunk:", len(last_one_is_unsized_data), last_one_is_unsized_data)
        else:
            print(f"[DEBUG] &&&&&&&& worker {name} done")

    async def main():
        data = ['a' * 50, 'b' * 5, 'c' * 20, 'd' * 11]
        pprint(data)

        queue = BatchBufferQueue(20)
        for unsized_data in data:
            queue.put_nowait(unsized_data)

        single_task = asyncio.create_task(worker(f'worker-{i}', queue))

        # Wait until the queue is fully processed.
        started_at = time.monotonic()
        await queue.join()
        total_slept_for = time.monotonic() - started_at

        # Cancel our worker tasks.
        single_task.cancel()
        # Wait until all worker tasks are cancelled.
        await asyncio.gather(single_task, return_exceptions=True)
        await asyncio.sleep(1)
        print('====')
        print(f'3 workers slept in parallel for {total_slept_for:.2f} seconds')

    asyncio.run(main())
