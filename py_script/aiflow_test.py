import time

from aiflow import AiFlowExecutor, GraphRunParams
from aiflow.config import AiFlowConfig
from aiflow.constants import TriggerType
from aiflow.exceptions import AiFlowExecuteException
from aiflow.models import (
    GraphRunParams,
    GraphRunRequest,
    GraphRunResponse,
    GraphRunResult,
)
import os

# 设置环境变量
os.environ['VAULT_ADDR'] = 'ali-bj-sit'
os.environ['caijiajia.invoke.configservice.url'] = 'http://configservice.apps01.ali-bj-sit03.shuheo.net:80/'

# # 创建执行器
# executor = AiFlowExecutor()
#
# t_start_request = time.perf_counter()
# # 构建执行参数
# # sit 4cfaf5e339b2420faa19594e7e54610c
# params = GraphRunParams(
#     workflowId="0500a4352d3c4c7f823997c253df290f",
#     workflowInputs={
#         "user_input": "C:已转至语音留言，你尝试联系的用户无法接听，请在提示音后录制留言录音完成后挂断即可。",
#         "relation_type": "本人"
#     },
#     triggerType=TriggerType.API,
# )
#
# try:
#     results = executor.invoke(params)
#     for result in results:
#         print(f"执行结果: {result}")
#         if hasattr(result, 'type_') and result.type_ == 'variables':
#             output = getattr(result, 'variables')['output']
#             print(f"执行结果: {output}")
#             break
#         else:
#             print(f"执行失败: {result}")
#     t_end_request = time.perf_counter()
#     total_latency = t_end_request - t_start_request
#     print(f"成功完成, Total Latency: {total_latency:.4f}s")
# except Exception as e:
#     print(f"执行失败: {e}")


aiflow_executor = AiFlowExecutor()

import asyncio
async def run_concurrent(n: int = 60):
    loop = asyncio.get_running_loop()

    def call_once():
        # 将生成器彻底消费，转为列表，避免跨线程/协程重复使用同一生成器
        params = GraphRunParams(
            workflowId="0500a4352d3c4c7f823997c253df290f",
            workflowInputs={
                "user_input": " C:我现在有事不方便接听电话，请你留言。 C:在不在，听不到你的声音了。 C:在听，呢请继续说，呢。 C:没有其他事的话我就先挂电话了，再见。",
                "relation_type": "本人",
            },
            triggerType=TriggerType.API,
        )
        return list(aiflow_executor.invoke(params))

    tasks = [loop.run_in_executor(None, call_once) for _ in range(n)]
    results = await asyncio.gather(*tasks, return_exceptions=True)

    for i, r in enumerate(results):
        if isinstance(r, Exception):
            print(f"[{i}] 请求失败: {r}")
        else:
            print(f"[{i}] 请求成功，结果条数: {len(r)}, 结果: {r}")

    return results


asyncio.run(run_concurrent(60))