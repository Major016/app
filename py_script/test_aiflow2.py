import time
import os
import concurrent.futures

from aiflow import AiFlowExecutor, GraphRunParams
from aiflow.constants import TriggerType

# ------------------- 1. 初始化设置 (与原脚本相同) -------------------
# 设置环境变量 (只需执行一次)
os.environ['VAULT_ADDR'] = 'ali-bj-sit'
os.environ['caijiajia.invoke.configservice.url'] = 'http://configservice.apps01.ali-bj-sit03.shuheo.net:80/'

# 创建执行器实例 (全局共享一个实例)
# AiFlowExecutor 通常是线程安全的，可以在多个线程中复用
executor = AiFlowExecutor()
WORKFLOW_ID = "0500a4352d3c4c7f823997c253df290f"


# ------------------- 2. 将单次调用封装成一个函数 -------------------
def run_aiflow_task(task_input: dict):
    """
    执行单次 AiFlow 图的函数。
    :param task_input: 一个包含 'user_input' 和 'relation_type' 的字典。
    :return: 一个元组，包含输入和执行结果或错误信息。
    """
    user_input = task_input.get("user_input", "")
    relation_type = task_input.get("relation_type", "本人")

    try:
        # 构建执行参数
        params = GraphRunParams(
            workflowId=WORKFLOW_ID,
            workflowInputs={
                "user_input": user_input,
                "relation_type": relation_type
            },
            triggerType=TriggerType.API,
        )

        # 执行调用
        results = executor.invoke(params)

        # 处理结果
        for result in results:
            if hasattr(result, 'type_') and result.type_ == 'variables':
                output = getattr(result, 'variables').get('output', 'N/A')
                # 返回成功结果
                return user_input, f"成功: {output}"

        # 如果没有找到有效的 'variables' 结果
        return user_input, f"执行未返回有效结果: {results}"

    except Exception as e:
        # 返回异常信息
        return user_input, f"执行失败: {e}"


# ------------------- 3. 准备并发任务数据 -------------------
# 在这里定义所有需要并发执行的任务
tasks_to_run = [
    {"user_input": "C:已转至语音留言，你尝试联系的用户无法接听，请在提示音后录制留言录音完成后挂断即可。",
     "relation_type": "本人"},
    {"user_input": "你好，请问是哪位？有什么事吗？", "relation_type": "朋友"},
    {"user_input": "这个电话暂时无人接听，请稍后再拨。", "relation_type": "陌生人"},
    {"user_input": "您好，您的快递已放在门口，请及时取件。", "relation_type": "快递员"},
    {"user_input": "喂，听得到吗？信号不太好。", "relation_type": "本人"},
]

# 设置最大并发数 (可以根据服务器承受能力和需求调整)
MAX_CONCURRENT_CALLS = 5

# ------------------- 4. 使用 ThreadPoolExecutor 执行并发调用 -------------------
print(f"准备执行 {len(tasks_to_run)} 个任务，最大并发数: {MAX_CONCURRENT_CALLS}...")
t_start_total = time.perf_counter()

all_results = {}

# 使用线程池执行器
with concurrent.futures.ThreadPoolExecutor(max_workers=MAX_CONCURRENT_CALLS) as pool:
    # 提交所有任务到线程池
    # pool.map 会按照输入任务的顺序返回结果
    future_results = pool.map(run_aiflow_task, tasks_to_run)

    # 收集结果
    for user_input, result in future_results:
        all_results[user_input] = result

t_end_total = time.perf_counter()
total_latency = t_end_total - t_start_total

print("\n----------- 所有任务执行完毕 -----------")
for user_input, result_str in all_results.items():
    print(f"输入: '{user_input[:30]}...'")
    print(f"  -> 输出: {result_str}\n")

print(f"成功完成 {len(tasks_to_run)} 个任务, 总耗时: {total_latency:.4f}s")
average_time_per_task = total_latency / len(tasks_to_run)
print(f"平均每个任务耗时: {average_time_per_task:.4f}s")