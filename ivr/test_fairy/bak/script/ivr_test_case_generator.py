import json
import re
# import extract_random_words

import random
from textrank4zh import TextRank4Keyword
from typing import List
def extract_random_words_by_textrank(text: str) -> List[str]:
    """
    [修正版] 使用成熟的第三方库 textrank4zh 从文本中提取关键词，并随机选择2到3个。
    修复了 'allow_speech_tags' 参数传递位置错误的bug。

    Args:
        text (str): 需要从中抽取词语的原始文本字符串。

    Returns:
        List[str]: 一个包含2到3个随机关键词的列表。
    """
    # 1. 在创建 TextRank4Keyword 对象时，通过构造函数传入词性过滤列表。
    # an‌：形容词性语素（如“非”在“非法”中）
    # i‌：习用语或成语（如“守株待兔”）
    # j‌：简称或略语（如“北大”代指“北京大学”）
    # l‌：习惯用语或固定短语（非成语，如“总而言之”）
    # n‌：普通名词（如“苹果”“桌子”）
    # nr‌：人名（如“张三”“李四”）
    # nrfg‌：音译人名或古代人名（如“爱因斯坦”“杜甫”）
    # ns‌：地名（如“北京”“长江”）
    # nt‌：机构团体名（如“联合国”“清华大学”）
    # nz‌：其他专有名词（如品牌名、专业术语）
    # t‌：时间名词（如“今天”“春季”）
    # v‌：动词（如“跑步”“阅读”）
    # vd‌：副动词（可作状语的动词，如“继续”在“继续进行”）
    # vn‌：动名词（动词作名词用，如“游泳”在“喜欢游泳”）
    # eng‌：英文单词（中文文本中嵌入的英文词汇）
    # 我们选择名词(n)、人名(nr)、地名(ns)、机构名(nt)、其他专名(nz)、动词(v)、形容词(a)、副词(d)
    # 有效地过滤掉助词、介词等无意义的词。
    tr4w = TextRank4Keyword(allow_speech_tags=['n', 'nr', 'ns', 'nt', 'nz', 'v', 'a', 'd'])

    # 2. 调用 analyze 方法时，只传入它支持的参数。
    tr4w.analyze(text=text, lower=True, window=2)

    # 3. 获取最重要的关键词列表
    keywords = [item.word for item in tr4w.get_keywords(num=20, word_min_len=2)]
    # print(keywords)

    # 4. 如果没有提取到任何关键词，返回空列表
    if not keywords:
        return []

    # 5. 确定要抽取的数量
    if len(keywords) <= 2:
        return keywords

    num_to_extract = random.randint(3, 5)
    num_to_extract = min(num_to_extract, len(keywords))

    # 6. 从关键词列表中随机抽样
    random_words = random.sample(keywords, num_to_extract)

    return random_words


class TestCaseGenerator:
    """
    [最终版] 根据生成的IVR路径和播报内容，自动生成结构化的测试用例。
    严格按照您的规则生成用例名称和测试步骤预期值。
    """

    def __init__(self, path_results):
        self.path_results = path_results
        self.TTS_NODE_TYPES = {'playback', 'collect_digits', 'transfer'}

    def generate_test_cases(self):
        test_cases = []
        for result in self.path_results:
            path_str = result['path']

            if "<错误" in path_str or "<警告" in path_str:
                continue

            # name = self._generate_case_name(path_str)
            name = result['summary_path']
            description = path_str
            steps = self._generate_steps(path_str, result['tts_contexts'])

            test_cases.append({
                "name": name,
                "description": description,
                "steps": steps
            })
        return test_cases

    def _generate_case_name(self, path_str):
        """
        [修正版] 严格按照您的逻辑生成用例名称。
        1. 遍历路径中的所有branch节点。
        2. 截取节点的出口内容。
        3. 通过“→”连接。
        """
        conditions = []
        # 以 "→" 分割路径，得到每个节点的描述
        nodes = path_str.split('→')
        for node_str in nodes:
            # 检查这是否是一个带出口条件的分支节点
            if node_str.startswith('branch(') and '.' in node_str:
                # 从第一个 "." 之后的部分就是出口内容
                condition = node_str.split('.', 1)[1]
                conditions.append(condition)

        if not conditions:
            # 如果没有分支，用路径的最后一部分作为名称
            return path_str.split('→')[-1]

        return "→".join(conditions)

    def _generate_steps(self, path_str, tts_contexts):
        """
        [修正版] 严格按照您的逻辑生成测试步骤，特别是按键步骤的预期值。
        """
        steps = []
        step_order_counter = 1
        has_dialed = False

        nodes = path_str.split('→')

        # --- 预处理：建立节点与TTS内容的映射 ---
        # 统计路径中有多少个需要播报的节点
        tts_node_indices = [
            i for i, node_str in enumerate(nodes)
            if node_str.split('(')[0] in self.TTS_NODE_TYPES
        ]

        # 创建一个从节点索引到TTS内容的字典
        node_to_tts_map = {index: tts for index, tts in zip(tts_node_indices, tts_contexts)}

        # 遍历路径中的每一个节点
        for i, node_str in enumerate(nodes):
            node_type = node_str.split('(')[0]

            # --- 2.1 生成拨号步骤 ---
            if not has_dialed and node_type in self.TTS_NODE_TYPES:
            # if not has_dialed and node_type == 'collect_digits':
                # 获取当前节点的播报内容作为预期值
                expected_value = node_to_tts_map.get(i, "")
                # expected_value = ','.join(extract_random_words_by_textrank(expected_value))
                steps.append({
                    "step_order": step_order_counter,
                    "action": "0",
                    "value": "",
                    "wait_duration": 10,
                    "expected_value": expected_value
                })
                step_order_counter += 1
                has_dialed = True

            # --- 2.2 生成按键步骤 ---
            if has_dialed and node_type == 'branch':
                parts = node_str.split('.', 1)
                if len(parts) > 1:
                    condition = parts[1]
                    match = re.search(r'按(\d+)', condition)
                    # 判断conditio中包含“按数字"字眼
                    if match:
                        digit_to_press = match.group(1)
                        # 【关键修复】寻找下一个可播报节点的播报内容作为预期值
                        next_expected_value = ""
                        # 从当前节点的下一个节点(i+1)开始查找
                        for j in range(i + 1, len(nodes)):
                            # 检查后续节点 j 是否在我们的TTS节点索引列表中
                            if j in tts_node_indices:
                                next_expected_value = node_to_tts_map.get(j, "")
                                # next_expected_value = ','.join(extract_random_words_by_textrank(next_expected_value))
                                break  # 找到第一个就停止

                        steps.append({
                            "step_order": step_order_counter,
                            "action": "1",
                            "value": digit_to_press,
                            "wait_duration": 10,
                            "expected_value": next_expected_value
                        })
                        step_order_counter += 1
                    # 判断conditio中同时包含“核身”字眼
                    elif '核身' in condition:
                        digit_to_press = "身份证号"
                        # 【关键修复】寻找下一个可播报节点的播报内容作为预期值
                        next_expected_value = ""
                        # 从当前节点的下一个节点(i+1)开始查找
                        for j in range(i + 1, len(nodes)):
                            # 检查后续节点 j 是否在我们的TTS节点索引列表中
                            if j in tts_node_indices:
                                next_expected_value = node_to_tts_map.get(j, "")
                                # next_expected_value = ','.join(extract_random_words_by_textrank(next_expected_value))
                                break  # 找到第一个就停止

                        steps.append({
                            "step_order": step_order_counter,
                            "action": "1",
                            "value": digit_to_press,
                            "wait_duration": 10,
                            "expected_value": next_expected_value
                        })
                        step_order_counter += 1

        # --- 2.4 生成挂断步骤 ---
        steps.append({
            "step_order": step_order_counter,
            "action": "2",
            "value": "",
            "wait_duration": 0,
            "expected_value": ""
        })

        return steps


# --- 主执行逻辑 ---
if __name__ == '__main__':
    # 这是一个示例，您需要用 IvrPathFinder 的真实输出来替换 path_results
    sample_path_results = [
        {
            "path": "start(开始)→function(当前时间段).调用成功→branch(分支).还款问题请按1→collect_digits(1.还款问题).收号成功→branch(分支).提前还款咨询请按3→sub_flow(1-3提前还款咨询)",
            "tts_contexts": ["欢迎致电，还款问题请按1，借款问题请按2。", "请输入您的身份证号码。",
                             "提前还款将产生手续费，确认请按1。"]
        },
        {
            "path": "start(开始)→function(当前时间段).调用成功→branch(分支).借款问题请按2→playback(借款引导)",
            "tts_contexts": ["欢迎致电，还款问题请按1，借款问题请按2。", "我们将为您转接借款专员。"]
        }
    ]

    case_generator = TestCaseGenerator(sample_path_results)
    generated_test_cases = case_generator.generate_test_cases()

    print("--- 生成的测试用例 ---")
    for i, test_case in enumerate(generated_test_cases, 1):
        print(f"\n--- 用例 {i} ---")
        print(f"用例名称: {test_case['name']}")
        print(f"用例描述: {test_case['description']}")
        print("测试步骤:")
        for step in test_case['steps']:
            print(f"  {json.dumps(step, ensure_ascii=False)}")

