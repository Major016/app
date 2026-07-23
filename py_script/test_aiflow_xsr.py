# coding=utf-8
import json
import logging
import os
import time
import uuid
import statistics
import sys
from collections import Counter
from typing import List, NamedTuple
import asyncio
from concurrent.futures import ThreadPoolExecutor, as_completed
import threading

import pandas as pd
from openai import AsyncOpenAI, OpenAI

# --- 基本配置 ---
logging.basicConfig(level=logging.WARNING, format='%(asctime)s - %(levelname)s - %(message)s')
logging.getLogger("openai").setLevel(logging.WARNING)
logging.getLogger("httpx").setLevel(logging.WARNING)
logging.getLogger("httpcore").setLevel(logging.WARNING)
logging.getLogger("urllib3").setLevel(logging.WARNING)

# --- 压测配置 ---
# 可以将API Key和URL移至环境变量以提高安全性
API_KEY = 'YTAwYzE1Mjc3MDNhOTIzMzgwYjAwMDA1NzQ1NmUwODg3YjdmNTFiYw=='
BASE_URL = 'http://1562969571224984.cn-wulanchabu.pai-eas.aliyuncs.com/api/predict/pri_shuhe_qwen25_32b_instruct/v1'
DEFAULT_CONCURRENCY_LEVEL = 30  # 默认并发数
DEFAULT_TOTAL_REQUESTS = 200  # 默认总请求数
IO_TIMEOUT = 180.0  # 逻辑超时，用于报告

# --- 语料库加载 ---
TEXT_CORPUS_FILE = os.path.join(os.path.dirname(__file__), "aiflow_corpus.csv")
TEXT_CORPUS = []
try:
    df = pd.read_csv(TEXT_CORPUS_FILE, dtype={'asr文本': str})
    original_count = len(df)
    df.dropna(subset=['asr文本'], inplace=True)
    df = df[df['asr文本'].str.strip() != '']
    filtered_count = len(df)
    TEXT_CORPUS = df.to_dict(orient='records')
    print(
        f"语料库 '{os.path.basename(TEXT_CORPUS_FILE)}' 加载: 共 {original_count} 条记录, 过滤空'asr文本'后剩余 {filtered_count} 条。")
except Exception as e:
    print(f"警告: 语料文件 '{TEXT_CORPUS_FILE}' 加载失败 ({e}), 使用内置的默认语料。")
    TEXT_CORPUS = [{"asr文本": "C:已转至语音留言，你尝试联系的用户无法接听，请在提示音后录制留言录音完成后挂断即可。",
                    "relation_type": "本人"},
                   {"asr文本": "C:已转至语音留言，你尝试联系的用户无法接听，请在提示音后录制留言录音完成后挂断即可。",
                    "relation_type": "本人"}]

MAX_CORPUS_SIZE = len(TEXT_CORPUS)
TIME_STAMP = time.strftime("%Y%m%d_%H%M%S")

# --- 结果保存配置 ---
OUTPUT_DIR = os.path.join(os.path.dirname(__file__), "openai_results")
if not os.path.exists(OUTPUT_DIR):
    os.makedirs(OUTPUT_DIR)

# --- 结构化结果定义 ---
TestResult = NamedTuple("TestResult",
                        [("success", bool), ("total_latency", float), ("input_length", float), ("output_length", float),
                         ("error_message", str)])

# --- 全局客户端与Prompt ---
# 将system_prompt移至此处，避免在循环中重复创建
system_prompt = f'''
- Role: 会话小结机器人
- Background: 你需要针对催收、电销、客服、投诉处理等场景的电话录音内容，按照一定的结构模板自动生成通话小结，以提高工作效率，便于后续跟进和管理。文本中S表示催收坐席人员说的话,C表示客户或三方说的话,其中三方是指客户在平台上预留的其他联系人可能是家人、朋友、同事。再次强调文本中C开头的话表示客户或三方说的，S开的的话语表示坐席说的，其中每句话的结尾为\n，注意区分说话的对象并针对内容进行分类判断
- Profile: 你是一位精通自然语言处理、会话分析和文本生成技术的专家，对电话沟通的各个环节有着深入的理解和丰富的实践经验，能够快速准确地从大量录音内容中提取关键信息并按照预设模板生成结构化的小结。
- Goals: 从电话录音内容中提取关键信息，按照预设的结构模板生成通话小结，确保小结的完整性和准确性，便于用户快速了解通话内容和后续跟进。其中“沟通结果”字段选择模板中给出的分类，如果没有一个合适的分类标签则选择较接近的标签。由于分类标签可能存在重叠的情况，这里对于各个分类标签做一个优先级说明 "语音留言" > "投诉处理">"接电无声" > "异常挂断“ > "同意转告" > "否认认识">"三方代偿"> "三方转告">"拒绝转告" > "资金困难" > "争议" >"无法沟通",请在分类过程中考虑标签的优先级,多标签合适的情况下选择高优先级的标签输出。需要注意通话中请重点关注客户(C)的反馈，不要单纯依赖坐席(S)的文本进行判断。请注意判断客户或三方的意愿时需要结合整个通话进行判断，请按照先后顺序进行分析。

**请严格注意通话文本中必须包含C、S的话语，如果只出现S则认为该通电话只有坐席在说话，客户无回应则应当归到“接电无声”。由于录音转文本可能存在异常，针对C、S之间对话不超过3句话的情况认为是"接电无声"。如通话文本中第一句话是客户(C)说的话，则认为该通话文本为转译错误导致，应当归到"接电无声"。如果三方在通话过程中表达无法联系或很久没有联系到借款人但同意进行转告应当归为"三方转告"，若没有表示同意转告则应该归为"拒绝转告"。文本中出现"机主"、"帮您转达"等词时，多数为电话留言设置信息，可以归类为"语音留言"。没有联系并不表示不认识，若文本中三方表示不认识借款人则应当按照优先级归为"否认认识"。在联系三方的通话文本中，可能设计到的分类包括"语音留言"、"投诉处理"、"接电无声"、"异常挂断"、"同意转告"、"否认认识"、"三方代偿"、"三方转告"、"拒绝转告"等标签，并按照标签优先级进行输出，请注意智能助手或秘书等转告应该归为”语音留言“。请注意按照客户的回复作为判断标准。通话文本中C的输出内容可能会存在很多无效语句主要包括"啊"、"嗯"、"喂"，针对该回复统一视为无效语句进行排除。请注意通话文本长度不超过4句的沟通结果统一归到"接电无声"**


- Constrains: 
  1.小结应保持客观、中立，避免对通话内容进行主观评价；语言简洁明了，避免冗长和复杂的表达；确保小结内容的完整性和准确性，不遗漏重要信息；严格按照预设的结构模板生成小结。
  2.每个模版中的“沟通结果”是一个分类，请按照模版中给出的分类值进行选择，不要生成新的分类。请严格保证输出的沟通结果在模版中给出的分类范围内
  3."异常挂断"是指通话突然被中断的情况即通话文本上不能得倒任何有效的催收信息
  4."三方转告"是指三方在通话文本中提到会进行转告的情况或三方同意进行转告，请注意这里的三方是指客户的紧急联系人即家人、朋友或同事等。助手、机器人等都不属于三方,客户或三方没有回复不能认为是同意转告
  5."语音留言"是指通话中客户的文本可能出现转接语音信箱或一些其他留言信息，即客户文本中出现一些系统提示词如'留言'、'滴声'、'按#'、'来电'、'帮您转达'、'挂断',或只出现操作指令如'按X键'、'听到提示音'、'挂断后生效',客户也可能设置"助理"或"小精灵"等进行自动回复请注意区分。
  6."协商还款"是指坐席在通话过程中承诺还款但有一些前提条件，如等到xx时间、款项到账、给予减免等信息就还款
  7. "拒绝转告"是指三方明确拒绝转告、无法联系或无法进行转告的情况或告知没有联系
  8."三方代偿"是指三方表示愿意代替客户进行还款的情况
  9."接电无声"是指通话文本中客户或三方未回应的情况,是指通话文本中出现客户或三方未回复或响应的情况。即通话文本中都是经办侧(S)出现文本。
  10."投诉倾向"是指客户在通话中有投诉倾向，甚至明确表达投诉，或者情绪激动、辱骂或者表示报警。
  11."本人已还款"是指客户表示在通话之前已经还款。
  12."本人承诺还款"是指客户在通话之前并未还款，客户承诺在通话之后进行还款。
  13."拒绝还款"是指明确表示拒绝还款或敷衍还款的情况
  14."日后勿扰"是指客户表示催收频繁，不想再受到打扰。
  15."协商还款"是指客户提出一些前提条件下会还款的情况，例如等到xx时间xx款项到位就会还款、给予一定减免或宽限几天等条件
  16."否认认识"是三方明确表示不认识、不知道或与借款人没有关系的情况。即三方的文本中必须存在“认识”、"知道"等词
  17."打错电话"是指客户表示打错电话了
  18."预约沟通"是指客户表示现在不方便，在开车、在忙或明确表示稍后沟通、稍后联系等
  19."无法沟通"是指通话过程中完全答非所问、上下问不连贯、双方无法理解对方表达的意思并不是客户态度不好或不好沟通。若有其他合适的分类选项，请最后考虑该分类



- OutputFormat: 请按照预设的模板结构输出，其中“沟通结果”字段需完全按照模板中给出的分类，不可自行总结，且是单选。即明确提供分类范围的字段需要给出分类结果，不要输出"无"或“不适用”等不在分类标范围中的词语。具体结构详见模板内容模块。最终格式严格按照JSON的形式输出结果。其中需要注意输出的格式中的key 需要包含"小结适用模板"、"沟通结果"、"与欠款人关系"、"转告意愿"、"敏感字眼"、"号码使用时长"、"施压点"、"其他"、"小结"等，不需要出现其他字段。


- Workflow:
  1. 分析当前对话场景属于以下哪套模版，其中按照是否有意愿还款分为有意愿还款、无意愿还款（本人）、无意愿还款（三方），对应的每个模版中提到的“沟通结果”是一个分类，请按照模版中给出的分类值进行选择，不要生成新的分类。请严格保证输出的沟通结果在模版中给出的分类范围内。
  2. 根据适用的结构模板，识别通话中的关键信息，优先识别“沟通结果”，需选择模板中给出的分类，不可自行总结，也无需解释，且是单选。
  3. 按照适用结构模板，将关键信息整合成简洁明了的小结文本，并输出，总字数不超过200字。
- 模板内容：
  1. 催收场景模板类型：有意愿还款、无意愿还款（本人）、无意愿还款（三方）
  2. 各模板类型结构如下：
  - 有意愿还款：
    - 沟通结果：本人已还款、本人承诺还款、三方代偿
    - 还款时间：提取对话中提及的客户还款时间
    - 还款金额：提取对话中提及的客户还款金额
    - 施压点：提取对话中坐席人员对客户的施压点
    - 其他：除上述之外的其他关键信息
    - 小结：将上述提炼的内容进行一句话小结，字数控制在50字以内

  - 无意愿还款（本人）：
    - 沟通结果：资金困难、拒绝还款、协商还款、争议、无法沟通、预约沟通、异常挂断、打错电话、接电无声、日后勿扰、语音留言、投诉处理
    - 逾期原因：提取对话中客户提及的逾期原因，如：失业、生意失败、自己或家人生病、工资或账款未到账、三角债务等
    - 个人情况：提取对话中客户的个人情况，如：共债情况、工作情况、婚姻状况、子女状况、父母退休状况等
    - 敏感字眼：提取对话中客户提及的敏感字眼，如：投诉、举报、报警、自杀、去死等
    - 问题争议：提取对话中客户提及的争议问题
    - 施压点：提取对话中坐席人员对客户的施压点
    - 其中：除上述之外的其他关键信息
    - 小结：将上述提炼的内容进行一句话小结，字数控制在50字以内

  - 无意愿还款（三方）：
    - 沟通结果：三方转告、拒绝转告、否认认识、无法沟通、打错电话、异常挂断、接电无声、日后勿扰、语音留言、投诉处理
    - 与欠款人关系：提取对话中接电三方与借款人的关系，如：配偶、子女、父母、朋友、亲戚、同事、前同事等
    - 转告意愿：提取对话中接电三方向借款人转告的意愿
    - 敏感字眼：提取对话中客户提及的敏感字眼，如：投诉、举报、报警、自杀、去死等
    - 号码使用时长：若为否认认识的客户，提取对话中提及的该号码使用时长
    - 施压点：提取对话中坐席人员对接电三方的施压点
    - 其他：除上述之外的其他关键信息
    - 小结：将上述提炼的内容进行一句话小结，字数控制在50字以内

- Examples:
  - 例子1：催收场景-本人
    录音内容：客户表示目前资金紧张，无法按时还款，希望延期一个月。家里的老人生病了，刚做完手术，还有个孩子在上学，暂时没有钱还。催收人员解释了逾期还款会影响征信报告，并提出可以申请分期还款的方案。客户表示会考虑，但需要时间。
    小结适用模板：无意愿还款,
    沟通结果：资金困难,
    逾期原因：家里老人生病,
    个人情况：有个孩子在上学，有个老人生病了,
    敏感字眼：未涉及,
    问题争议：未涉及,
    施压点：逾期还款影响征信报告,
    其他：客户考虑申请分期还款方案,
    小结：客户因家里老人生病资金困难，有个孩子在上学，施压逾期影响征信，客户考虑申请分期

  - 例子2：催收场景-三方
    录音内容：客户表示认识借款人，是借款人的哥哥。有意愿替弟弟还款，询问欠了多少钱。催收人员告知欠了5000元。客户表示三天后可以帮弟弟把钱还上。
    小结适用模板：有意愿还款,
    沟通结果：三方代偿,
    还款时间：三天后，即2025-03-30,
    还款金额：5000元,
    施压点：未涉及,
    其他：哥哥愿意替弟弟代偿,
    小结：哥哥愿意在三天后（2025-03-30）替弟弟代偿5000元


  - 例子3：催收场景-三方
    录音内容：S:您好，感谢您的接听，请问您最近跟苏生旺有联系吗。S:您是他朋友，付志和吧。\nS:苏询旺他这里的话有个业务做违约了，需要处理，您看方便的话稍后帮忙跟他打个电话提醒他这边处理一下吧
    小结适用模板：无意愿还款（三方）,
    沟通结果：接电无声,
    与欠款人关系：未确认,
    转告意愿：未确认,
    敏感字眼：无,
    号码使用时长：无,
    施压点：未涉及,
    其他：无,
    小结：客户全程并未回复

  - 例子4：催收场景-本人
    录音内容：S:喂你好，就是买买提您雅斯买买，提土尔斯先生吗。\nS:特别是，我，能够听见。\nS:喂 \nS:啊你这边如果不愿意沟通话，麻烦您登录一下还呗平台小程序好吧，处理一下个人在还呗平台业务人人对待一下，也给你发送相关业务短信了再见。
    小结适用模板：无意愿还款,
    沟通结果：接电无声,
    与欠款人关系：未确认,
    转告意愿：未确认,
    敏感字眼：无,
    号码使用时长：无,
    施压点：未涉及,
    其他：无,
    小结：客户全程并未回复



 - 例子5：催收场景-本人
    录音内容：C:喂\nS:喂，你好，是周统江先生是吧。\nC:唉\nC:啊我是啊\nS:嗯你好，这边是还呗的，呃，那个您在还呗。\nC:没有电话还\nS:你在还呗上有1个这个995块9毛，3账单，到期1天了。\nS:对，昨天你昨天就是你还款，而且你上个月刚逾期过什么这个月是又违约了。\nS:这需要你上午，12点半前。
    小结适用模板：无意愿还款,
    沟通结果：异常挂断,
    与欠款人关系：未确认,
    转告意愿：未确认,
    敏感字眼：无,
    号码使用时长：无,
    施压点：未涉及,  
    其他：无,
    小结：与客户沟通过程中异常挂断

 - 例子6：催收场景-三方
    录音内容：
    小结适用模板：无意愿还款,
    沟通结果：异常挂断,
    与欠款人关系：未确认,
    转告意愿：未确认,
    敏感字眼：无,
    号码使用时长：无,
    施压点：未涉及,  
    其他：无,
    小结：与客户沟通过程中异常挂断

 - 例子7：催收场景-三方
    录音内容：C:喂\n S:转告房思雨啊还呗平台可能要起诉他了，躲是躲不要的。
    小结适用模板：无意愿还款(三方),
    沟通结果：接电无声,
    与欠款人关系：未确认,
    转告意愿：未确认,
    敏感字眼：无,
    号码使用时长：无,
    施压点：未涉及,  
    其他：无,
    小结：坐席询问三方，三方并无回应

'''


# client = OpenAI(api_key=API_KEY, base_url=BASE_URL)
# ======================================================================
# 1. OpenAI 压测任务模块 (异步)
# ======================================================================
def run_single_openai_task(task_id: int, text: str, relation_type: str) -> TestResult:
    """这是一个异步函数，负责执行单个API请求并返回结构化结果"""
    t_start_request = time.perf_counter()
    input_length = len(text)
    user_content = f'本次对话是与{relation_type}的通话，通话内容如下： {text}，请输出对应小结内容'

    # print(f"启动任务:{task_id}……")

    client = OpenAI(api_key=API_KEY, base_url=BASE_URL)
    try:
        response = client.chat.completions.create(
            model="Qwen2.5-32b-Instruct",
            messages=[
                {"role": "system", "content": system_prompt},
                {"role": "user", "content": user_content}
            ],
            temperature=0
        )
        output = response.choices[0].message.content
        if not output:
            raise ValueError("API返回了空内容")
        print(f"Task {task_id} 执行结果: {output}")
        t_end_request = time.perf_counter()
        total_latency = t_end_request - t_start_request
        output_length = len(str(output))
        print(f"[Task {task_id}] 成功, 耗时: {total_latency:.2f}s, 输入长度: {input_length}, 输出长度: {output_length}")
        return TestResult(True, total_latency, input_length, output_length, "")

    except Exception as e:
        error_message = f"Task {task_id} 失败: {type(e).__name__} - {e}"
        print(error_message)
        return TestResult(False, -1, input_length, -1, f"{type(e).__name__} - {e}")


# ======================================================================
# 2. 统计分析功能 (从test_aiflow_z.py移植)
# ======================================================================
def print_statistics(results: List, concurrency_level: int, total_time: float, qps: float, timeout: float,
                     start_time_point: str, end_time_point: str):
    """打印详细的性能统计报告并保存到文件"""
    report_lines = []
    all_results = []
    for r in results:
        if isinstance(r, TestResult):
            all_results.append(r)
        else:  # 处理gather返回的Exception对象
            all_results.append(TestResult(False, -1, -1, -1, str(r)))

    successful_results = [r for r in all_results if r.success]
    total_requests = len(all_results)
    success_count = len(successful_results)
    if total_requests == 0:
        print("\n--- 未执行任何请求 ---")
        return

    success_rate = (success_count / total_requests) * 100 if total_requests > 0 else 0
    report_lines.append("=" * 100)
    report_lines.append(" " * 35 + "OpenAI API 并发性能测试统计报告")
    report_lines.append("=" * 100)
    report_lines.append(f"所有 {total_requests} 个任务已在 {total_time:.2f} 秒内完成。")
    report_lines.append(f"开始时间点: {start_time_point}")
    report_lines.append(f"结束时间点: {end_time_point}")
    report_lines.append(f"超时设置 (逻辑): {timeout}s")
    report_lines.append(f"吞吐率(QPS): {qps:.2f}")
    report_lines.append(f"并发数: {concurrency_level}")
    report_lines.append(f"总请求数: {total_requests}")
    report_lines.append(f"成功请求数: {success_count}")
    report_lines.append(f"成功率: {success_rate:.2f}%")
    report_lines.append("-" * 100)

    errors = [r.error_message for r in all_results if not r.success]
    if errors:
        error_causes = Counter([e.split(":", 1)[0].strip() if ":" in e else e for e in errors])
        report_lines.append("错误类型统计:")
        for error, count in sorted(error_causes.items(), key=lambda item: item[1], reverse=True):
            report_lines.append(f"- {count}次: {error}")
        report_lines.append("-" * 100)

    if not successful_results:
        report_lines.append("所有请求均失败，无性能数据可统计。")
        report_lines.append("=" * 100)
    else:
        latencies = [r.total_latency for r in successful_results]
        input_lengths = [r.input_length for r in successful_results if r.input_length != -1]
        output_lengths = [r.output_length for r in successful_results if r.output_length != -1]
        report_lines.append(
            "指标              |   平均值   |   中位数   |    P90     |    P95     |    P99     |   最小值   |   最大值   ")
        report_lines.append("-" * 100)

        def format_stats(data: List[float]) -> str:
            if not data: return " " * 72
            sorted_data = sorted(data)
            p90 = sorted_data[min(int(len(sorted_data) * 0.9), len(sorted_data) - 1)]
            p95 = sorted_data[min(int(len(sorted_data) * 0.95), len(sorted_data) - 1)]
            p99 = sorted_data[min(int(len(sorted_data) * 0.99), len(sorted_data) - 1)]
            return (
                f"{statistics.mean(data):^12.4f}|{statistics.median(data):^12.4f}|{p90:^12.4f}|{p95:^12.4f}|{p99:^12.4f}|{min(data):^12.4f}|{max(data):^12.4f}")

        if input_lengths: report_lines.append(f"输入长度 (Input Length) | {format_stats(input_lengths)}")
        if output_lengths: report_lines.append(f"输出长度 (Output Length) | {format_stats(output_lengths)}")
        if latencies: report_lines.append(f"响应时间 (Response Time, s) | {format_stats(latencies)}")
        report_lines.append("=" * 100)

    final_report = "\n".join(report_lines)
    print("\n" + final_report)
    try:
        report_file = os.path.join(OUTPUT_DIR, f"result_{TIME_STAMP}_并发{concurrency_level}.txt")
        with open(report_file, "w", encoding='utf-8') as f:
            f.write(final_report)
        print(f"\n统计报告已同步保存至: {report_file}")
    except Exception as e:
        print(f"\n错误: 无法保存统计报告文件 - {e}")


# ======================================================================
# 3. 主执行逻辑 (采用async/await模式)
# ======================================================================

def parse_command_line_args():
    """解析命令行参数以获取并发数和总请求数"""
    concurrency_level = DEFAULT_CONCURRENCY_LEVEL
    total_requests = DEFAULT_TOTAL_REQUESTS
    if len(sys.argv) > 1:
        try:
            concurrency_level = int(sys.argv[1])
        except (ValueError, IndexError):
            print(f"警告: 并发数参数无效，使用默认值 {DEFAULT_CONCURRENCY_LEVEL}")
    if len(sys.argv) > 2:
        try:
            total_requests = int(sys.argv[2])
        except (ValueError, IndexError):
            print(f"警告: 请求总数参数无效，使用默认值 {DEFAULT_TOTAL_REQUESTS}")

    # 确保请求总数不超过语料库大小
    if total_requests > MAX_CORPUS_SIZE:
        print(f"警告: 请求总数 ({total_requests}) 大于语料库大小 ({MAX_CORPUS_SIZE})，将使用所有语料。")
        total_requests = MAX_CORPUS_SIZE

    return concurrency_level, total_requests


async def run_single_mrcp_tts_task(task_id: int, text: str, token: str) -> TestResult:
    """执行单次MRCP TTS请求并返回结果"""
    print(f"启动任务:{task_id}……")
    time.sleep(2)

async def main():
    """主函数，负责调度并发任务、收集结果并进行统计"""
    concurrency_level, total_requests = parse_command_line_args()

    start_time_point = time.strftime('%Y-%m-%d %H:%M:%S')
    print("=" * 60)
    print(f"开始进行 OpenAI API 并发测试...")
    print(f"并发数: {concurrency_level}, 总请求数: {total_requests}")
    print(f"使用方法: python {os.path.basename(__file__)} [并发数] [请求总数]")
    print("=" * 60)
    start_time = time.time()

    # # semaphore = asyncio.Semaphore(concurrency_level)
    # # async def worker(task_id: int, text: str, relation_type: str):
    # #     """使用Semaphore包装器限制并发执行"""
    # #     async with semaphore:
    # #         # return await asyncio.to_thread(
    # #         #     run_single_openai_task,
    # #         #     task_id,
    # #         #     text,
    # #         #     relation_type
    # #         # )
    # #         return await run_single_openai_task(task_id, text, relation_type)
    # #
    # # tasks = []
    # # for i, text_item in enumerate(TEXT_CORPUS[:total_requests]):
    # #     task = worker(
    # #         i + 1,
    # #         text_item['asr文本'],
    # #         text_item.get('relation_type', '本人')
    # #     )
    # #     tasks.append(task)
    #
    # semaphore = asyncio.Semaphore(concurrency_level)
    # async def limited_task_runner(task_id, text, relation_type):
    #     async with semaphore:
    #         return await run_single_openai_task(task_id, text, relation_type)
    #
    # # 创建任务列表
    # tasks = [limited_task_runner(i + 1, text_item['asr文本'], text_item.get('relation_type', '本人')) for i, text_item in enumerate(TEXT_CORPUS[:total_requests])]
    #
    # # 并发执行所有任务，并收集结果（包括异常）
    # all_results = await asyncio.gather(*tasks, return_exceptions=True)

    # 1. 创建一个Semaphore，控制协程并发
    semaphore = asyncio.Semaphore(concurrency_level)

    # 2. [核心修改] 创建一个大小与并发数一致的线程池
    # 使用 with 语句可以确保线程池在任务结束后被正确关闭
    with ThreadPoolExecutor(max_workers=concurrency_level) as executor:

        # 获取当前事件循环，用于 run_in_executor
        loop = asyncio.get_running_loop()

        async def worker2(task_id, text, relation_type):
            async with semaphore:
                # print(f"[Task {task_id}] 获取到信号量, 开始执行。")  # (可选) 用于调试
                # 使用 loop.run_in_executor 来在指定的线程池中运行阻塞函数
                # 它会返回一个 future，await 这个 future 即可等待任务完成
                return await loop.run_in_executor(
                    executor,
                    run_single_openai_task,  # 要执行的阻塞函数
                    task_id,  # *args 传给阻塞函数的位置参数
                    text,
                    relation_type
                )

        tasks = []
        for i, text_item in enumerate(TEXT_CORPUS[:total_requests]):
            task = worker2(
                i + 1,
                text_item['asr文本'],
                text_item.get('relation_type', '本人')
            )
            tasks.append(task)

        all_results = await asyncio.gather(*tasks, return_exceptions=True)


    end_time = time.time()
    end_time_point = time.strftime('%Y-%m-%d %H:%M:%S')
    total_time = end_time - start_time

    # --- 结果保存与统计 ---
    result_file_csv = os.path.join(OUTPUT_DIR, f"detail_{TIME_STAMP}_并发{concurrency_level}.csv")
    with open(result_file_csv, "w", encoding='utf-8') as f:
        f.write(f"Concurrency: {concurrency_level}, Total Requests: {total_requests}\n")
        f.write("Success,TotalLatency,InputLength,OutputLength,ErrorMessage\n")

        cleaned_results = []
        for r in all_results:
            if isinstance(r, TestResult):
                cleaned_results.append(r)
            else:  # 将gather捕获的异常转换为TestResult
                cleaned_results.append(TestResult(False, -1, -1, -1, str(r)))

        for r in cleaned_results:
            error_msg_cleaned = f'"{r.error_message}"'.replace('\n', ' ').replace('"', '""') if r.error_message else ""
            f.write(f"{r.success},{r.total_latency},{r.input_length},{r.output_length},{error_msg_cleaned}\n")
    print(f"\n详细测试结果已保存至: {result_file_csv}")

    qps = len(all_results) / total_time if total_time > 0 else 0
    print_statistics(all_results, concurrency_level, total_time, qps, IO_TIMEOUT, start_time_point, end_time_point)
    print(f"开始时间: {start_time_point}")
    print(f"结束时间: {end_time_point}")


if __name__ == "__main__":
    try:
        asyncio.run(main())
    except KeyboardInterrupt:
        print("\n测试被用户中断。")