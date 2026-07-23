# -*- coding: utf-8 -*-
import json
import time


def chunk_to_event_stream(message_key, message_chunk, metadata):
    created = int(time.time())
    chunk_id = metadata.get("checkpoint_ns", "unknown")
    delta = {
        "content": message_chunk.content,
        "messageKey": message_key,
        "role": "assistant"
    }

    # 如果 deepseek 返回了 finish_reason，要兼容
    finish_reason = message_chunk.response_metadata.get("finish_reason")

    obj = {
        "id": chunk_id,
        "object": "chat.completion.chunk",
        "created": created,
        "model": metadata.get("ls_model_name", "unknown-model"),
        "choices": [
            {
                "index": 0,
                "delta": delta,
                "finish_reason": finish_reason
            }
        ]
    }

    return "data: {}\n\n".format(json.dumps(obj, ensure_ascii=False))


def chunk_to_event_stream_done(message_key):
    obj = {
        "event": "[DONE]",
        "messageKey": message_key
    }

    return "data: {}\n\n".format(json.dumps(obj, ensure_ascii=False))