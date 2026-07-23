"""
IVR测试用例生成服务
基于现有脚本重构的服务类，用于从IVR流程图生成测试用例
"""

import json
import os
import re
import uuid
import asyncio
import threading
import concurrent.futures
from getopt import long_has_args
from typing import List, Dict, Any
from sqlalchemy import create_engine, text
from config.settings import settings
import logging
import random
from textrank4zh import TextRank4Keyword
from services.oss_file_service import oss_file_service  # 使用全局的OSS服务实例
from services.aliyun_asr_client import AliyunASRClient, ASRError  # 导入ASR客户端

from pydub import AudioSegment


def convert_mp3_to_wav(mp3_path, wav_path):
    """
    将一个MP3文件转换为WAV文件。

    参数:
    mp3_path (str): 输入的MP3文件路径。
    wav_path (str): 输出的WAV文件路径。

    返回:
    bool: 如果转换成功则返回 True，否则返回 False。
    """
    if not os.path.exists(mp3_path):
        print(f"错误：MP3文件不存在于 '{mp3_path}'")
        return False

    try:
        # 加载MP3文件
        audio = AudioSegment.from_mp3(mp3_path)

        # 导出为WAV格式
        audio.export(wav_path, format="wav")

        print(f"文件已成功从 '{mp3_path}' 转换为 '{wav_path}'")
        return True
    except Exception as e:
        print(f"转换失败: {e}")
        print("请确保FFmpeg已正确安装并配置在系统环境变量中。")
        return False

def calculate_speech_duration_with_pauses(text: str, speed: float = 6.0, pause_time: float = 0.5) -> float:
    """
    计算播报时间，并额外考虑了常见标点符号的停顿。

    Args:
        text (str): 需要计算时长的文本。
        speed (float, optional): 语速，单位：字/秒。默认为 4.0。
        pause_time (float, optional): 每个停顿符号额外增加的秒数。默认为 0.5。

    Returns:
        float: 估算出的播报秒数。
    """
    if not text or not isinstance(text, str):
        return 0.0

    text_length = len(text)
    if text_length == 0:
        return 0.0

    # 1. 计算基础的朗读时间
    base_duration = text_length / speed

    # 2. 统计需要停顿的标点符号数量
    # 我们考虑中文和英文的逗号、句号、问号、感叹号、分号
    pause_symbols = re.findall(r'[，。？！；,?!;]', text)
    num_pauses = len(pause_symbols)

    # 3. 计算额外的停顿时间
    total_pause_duration = num_pauses * pause_time

    # 4. 计算总时长
    total_duration = base_duration + total_pause_duration

    # 5. 取整，且小于5秒时取5秒
    return max(int(round(total_duration, 0)), 5)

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

logger = logging.getLogger(__name__)


class IvrTestCaseGenService:
    """IVR测试用例生成服务"""
    
    def __init__(self):
        """初始化服务"""
        self.engine = None
        self._init_database()
        self.TTS_NODE_TYPES = {'playback', 'collect_digits', 'transfer'}
    
    def _init_database(self):
        """初始化IVR数据库连接"""
        try:
            self.engine = create_engine(settings.ivr_database_url)
            logger.info("IVR数据库连接初始化成功")
        except Exception as e:
            logger.error(f"IVR数据库连接初始化失败: {e}")
            self.engine = None
    
    async def generate_cases_from_flow(self, flow_key: str, raw_info: dict, sub_flow_list: List[str],
                                caller_number: str, callee_number: str) -> List[Dict]:
        """
        从IVR流程生成测试用例

        Args:
            flow_key: 主流程Key
            raw_info: 主流程的raw_info JSON数据
            sub_flow_list: 子流程Key列表
            caller_number: 主叫号码
            callee_number: 被叫号码

        Returns:
            生成的测试用例列表
        """
        try:
            # 1. 获取所有子流程的定义
            sub_flow_definitions = self._get_sub_flows_definitions(sub_flow_list)
            
            # 2. 构造IVR定义字典
            ivr_definitions = {
                "main_flow": json.dumps(raw_info) if isinstance(raw_info, dict) else raw_info,
                **sub_flow_definitions
            }
            
            # 3. 生成路径
            path_finder = IvrPathFinder(ivr_definitions)
            path_results = path_finder.generate_all_paths()
            
            # 4. 生成测试用例
            case_generator = TestCaseGenerator(path_results, caller_number, callee_number)
            test_cases = case_generator.generate_test_cases()
            
            logger.info(f"成功生成 {len(test_cases)} 个测试用例")
            return test_cases
            
        except Exception as e:
            logger.error(f"生成测试用例失败: {e}")
            raise
    
    def _get_sub_flows_definitions(self, sub_flow_key_list: List[str]) -> Dict[str, str]:
        """获取子流程定义"""
        if not self.engine or not sub_flow_key_list:
            return {}
        
        try:
            # 1. 获取每个子流程的最新版本
            flow_versions = {}
            query_flows = text("SELECT flow_key, last_version FROM ivr_flows WHERE flow_key IN :flow_keys")
            
            with self.engine.connect() as connection:
                results = connection.execute(query_flows, {"flow_keys": tuple(sub_flow_key_list)}).fetchall()
                for row in results:
                    flow_versions[row[0]] = row[1]
            
            # 2. 获取子流程的raw_info
            sub_flow_definitions = {}
            query_version = text("""
                SELECT flow_key, raw_info
                FROM ivr_flow_version
                WHERE flow_key = :flow_key
                  AND version = :version
                  AND status = 'RUNNING'
                  AND deleted_flag = 0
            """)
            
            with self.engine.connect() as connection:
                for key, version in flow_versions.items():
                    result = connection.execute(query_version, {"flow_key": key, "version": version}).fetchone()
                    if result:
                        sub_flow_definitions[key] = result[1]  # raw_info
                        logger.info(f"成功获取子流程 '{key}' v{version} 的定义")
                    else:
                        logger.warning(f"未能找到子流程 '{key}' v{version} 的定义")
            
            return sub_flow_definitions
            
        except Exception as e:
            logger.error(f"获取子流程定义失败: {e}")
            return {}


class IvrPathFinder:
    """IVR路径查找器（基于现有脚本重构）"""
    
    def __init__(self, definitions):
        # --- 依赖注入：在初始化时创建客户端实例 ---
        logger.info("正在初始化 ASR 客户端...")
        self.asr_client = AliyunASRClient(
            appkey=settings.APPKEY,
            access_key_id=settings.ACCESS_KEY_ID,
            access_key_secret=settings.ACCESS_KEY_SECRET
        )
        logger.info("ASR 客户端初始化完成。")

        # OSS服务已经是全局单例，直接使用
        self.oss_service = oss_file_service
        logger.info("OSS 文件服务已准备就绪。")

        self.flows = {}
        self.TTS_NODE_TYPES = {'playback', 'collect_digits', 'transfer'}

        for key, json_str in definitions.items():
            if json_str and isinstance(json_str, str):
                try:
                    self.flows[key] = self._parse_flow(json_str)
                except (json.JSONDecodeError, KeyError) as e:
                    logger.error(f"解析流程 '{key}' 时失败: {e}")
            else:
                logger.warning(f"流程 '{key}' 的定义为空或格式不正确")

    def _parse_flow(self, json_str):
        """解析流程JSON"""
        data = json.loads(json_str)
        nodes = {node['id']: node for node in data.get('nodes', [])}
        
        # 构建节点信息
        parsed_nodes = {}
        start_node_id = None
        tts_context = ''
        for node_id, node in nodes.items():
            module_type = node.get('data', {}).get('moduleType', '')
            module_name = node.get('data', {}).get('moduleName', '')

            if module_type in self.TTS_NODE_TYPES:
                playback_type = node.get('data', {}).get('playbackType', '')
                if playback_type == 'TTS':
                    tts_context = node.get('data', {}).get('ttsContext', '')
                    # logger.info(f"IVR流程节点 {module_name}: =======TTS放音文本: {tts_context}")
                elif playback_type == 'AUDIO':
                    voice_address = node.get('data', {}).get('voiceAddress', '')
                    # voice_address路径中截取文件名
                    temp_filename = os.path.basename(voice_address)
                    ivr_voice_path = os.path.join(settings.RECORDINGS_DIR, temp_filename)
                    try:
                        # 根据语音地址从OSS下载
                        self.oss_service.download_file(
                            bucket_name=settings.IVR_OSS_BUCKET_NAME,
                            oss_file_path=voice_address,
                            local_file_path=ivr_voice_path
                        )
                        # 判断文件扩展名是否为.mp3
                        if temp_filename.endswith('.mp3'):
                            if convert_mp3_to_wav(ivr_voice_path, ivr_voice_path + '.wav'):
                                ivr_voice_path = ivr_voice_path + '.wav'
                                logger.info(f"IVR流程节点 {module_name}: 语音文件已转换为WAV格式")
                            else:
                                logger.error(f"IVR流程节点 {module_name}: 语音文件转换失败")
                        # 调用阿里ASR语音识别
                        logger.info(f"IVR流程节点 {module_name}: 开始ASR语音识别...")
                        try:
                            tts_context = self.asr_client.recognize(audio_filepath=ivr_voice_path)
                            logger.info(f"IVR流程节点 {module_name}: ASR识别结果: '{tts_context}'")
                        except ASRError as asr_err:
                            # ASR语音识别失败: Audio sending failed: file does not start with RIFF id
                            tts_context = ''
                            logger.error(f"IVR流程节点 {module_name}: {asr_err}")
                        except Exception as err:
                            tts_context = ''
                            logger.error(f"IVR流程节点 {module_name}: ASR识别异常: {err}")
                    except Exception as e:
                        tts_context = ''
                        logger.error(f"从OSS下载语音文件失败: {e}")
                    logger.info(f"IVR流程节点 {module_name}: =======AUDIO放音文本: {tts_context}")
                    # 清理本地临时IVR语音文件
                    try:
                        os.remove(ivr_voice_path)
                        logger.info(f"IVR流程节点 {module_name}: 已清理本地临时IVR语音文件: {ivr_voice_path}")
                    except OSError as e:
                        logger.warning(f"清理本地临时IVR语音文件失败: {e}")
                else:
                    tts_context = ''

            parsed_nodes[node_id] = {
                'type': module_type,
                'name': module_name,
                'ports': {},
                'function_obj': node.get('data', {}).get('functionObj', ''),
                # 'tts_context': node.get('data', {}).get('ttsContext', '')
                'tts_context': tts_context
            }
            
            if module_type == 'start':
                start_node_id = node_id
            
            # 解析端口信息
            for port in node.get('ports', {}).get('items', []):
                port_id = port.get('id', '')
                port_text = port.get('data', {}).get('text', '')
                parsed_nodes[node_id]['ports'][port_id] = port_text
        
        # 构建边信息
        edges = []
        for edge in data.get('edges', []):
            edges.append({
                'source_node_id': edge.get('source', {}).get('cell', ''),
                'source_port_id': edge.get('source', {}).get('port', ''),
                'target_node_id': edge.get('target', {}).get('cell', ''),
                'target_port_id': edge.get('target', {}).get('port', '')
            })
        
        return {
            'nodes': parsed_nodes,
            'edges': edges,
            'start_node_id': start_node_id
        }

    def generate_all_paths(self):
        """生成所有路径"""
        if "main_flow" not in self.flows or not self.flows["main_flow"]["start_node_id"]:
            return [{"path": "错误: 未找到'main_flow'或主流程中缺少'start'节点。", "tts_contexts": [], "summary_path": ""}]
        
        main_flow = self.flows["main_flow"]
        start_node_id = main_flow['start_node_id']
        start_node = main_flow['nodes'][start_node_id]
        initial_path = f"{start_node['type']}({start_node['name']})"
        
        paths = self._find_paths_recursive(main_flow, start_node_id, initial_path, set(), [])
        
        # 转换为包含TTS内容的结果格式
        results = []
        for path_info in paths:
            if isinstance(path_info, dict):
                # 如果已经是字典格式（包含TTS信息）
                summary_path = self._generate_summary_path(path_info['path'])
                path_info['summary_path'] = summary_path
                results.append(path_info)
            elif isinstance(path_info, str):
                # 如果是字符串格式，提取TTS内容
                tts_contexts = self._extract_tts_contexts_from_path(path_info)
                summary_path = self._generate_summary_path(path_info)
                results.append({
                    "path": path_info,
                    "tts_contexts": tts_contexts,
                    "summary_path": summary_path
                })
        
        return results

    def _find_paths_recursive(self, flow, node_id, path, visited, tts_contexts):
        """递归查找路径"""
        if node_id in visited:
            return [{
                "path": path + " (循环结束)",
                "tts_contexts": tts_contexts.copy()
            }]

        node = flow['nodes'].get(node_id)
        if not node:
            return [{
                "path": path + " (节点不存在)",
                "tts_contexts": tts_contexts.copy()
            }]

        # 收集当前节点的TTS内容
        current_tts = tts_contexts.copy()
        if node['type'] in self.TTS_NODE_TYPES:
            tts_content = node.get('tts_context', '') # or node.get('name', '')
            # if tts_content:
            current_tts.append(tts_content)

        if node['type'] == 'end':
            return [{
                "path": path,
                "tts_contexts": current_tts
            }]

        # 查找出边
        edges = [e for e in flow['edges'] if e['source_node_id'] == node_id]

        if not edges:
            return [{
                "path": path + " (无出口)",
                "tts_contexts": current_tts
            }]

        new_visited = visited.copy()
        new_visited.add(node_id)

        results = []
        for edge in edges:
            exit_condition = node['ports'].get(edge['source_port_id'], '')
            next_node = flow['nodes'].get(edge['target_node_id'])

            if not next_node:
                continue

            new_path = path
            if exit_condition:
                new_path += f".{exit_condition}"
            new_path += f"→{next_node['type']}({next_node['name']})"

            # 处理子流程
            if next_node['type'] == 'sub_flow':
                sub_flow_key = next_node['function_obj']
                if sub_flow_key in self.flows:
                    sub_flow = self.flows[sub_flow_key]
                    sub_start_id = sub_flow['start_node_id']
                    if sub_start_id:
                        sub_paths = self._find_paths_recursive(sub_flow, sub_start_id, new_path, new_visited, current_tts)
                        results.extend(sub_paths)
                else:
                    results.append({
                        "path": new_path + " (子流程未找到)",
                        "tts_contexts": current_tts
                    })
            else:
                paths_from_next = self._find_paths_recursive(flow, edge['target_node_id'], new_path, new_visited, current_tts)
                results.extend(paths_from_next)

        return results

    def _extract_tts_contexts_from_path(self, path_str):
        """从路径字符串中提取TTS内容（备用方法）"""
        tts_contexts = []
        nodes = path_str.split('→')

        for node_str in nodes:
            node_type = node_str.split('(')[0]
            if node_type in self.TTS_NODE_TYPES:
                # 从节点字符串中提取节点ID，然后查找对应的TTS内容
                # 格式通常是: node_type(node_name)
                if '(' in node_str and ')' in node_str:
                    node_name = node_str.split('(')[1].split(')')[0]
                    # 这里需要根据节点名称查找对应的TTS内容
                    # 由于我们在路径生成时没有保存节点ID到TTS的映射，这里使用节点名称作为TTS内容
                    tts_contexts.append(node_name)

        return tts_contexts

    def _generate_summary_path(self, full_path_str: str) -> str:
        """
        根据一条完整的路径字符串，生成其概要路径。
        规则：遍历路径中的所有branch节点，截取出口内容，并通过"→"连接。
        """
        # 正则表达式查找 ".任意字符→" 或 ".任意字符结尾" 的模式
        # 这能匹配出所有 branch 节点的出口条件
        pattern = r"branch\(.+?\)\.([^→]+)"
        matches = re.findall(pattern, full_path_str)

        if not matches:
            # 如果没有找到任何分支，可以返回一个默认值或最后一部分
            last_part = full_path_str.split('→')[-1]
            return last_part.split('(')[0]  # 返回最后的节点类型

        return "→".join(matches)


class TestCaseGenerator:
    """测试用例生成器（基于现有脚本重构）"""

    def __init__(self, path_results, caller_number: str, callee_number: str):
        self.path_results = path_results
        self.caller_number = caller_number
        self.callee_number = callee_number
        self.TTS_NODE_TYPES = {'playback', 'collect_digits', 'transfer'}

    def generate_test_cases(self):
        """生成测试用例"""
        test_cases = []
        for result in self.path_results:
            path_str = result['path']

            if "<错误" in path_str or "<警告" in path_str:
                continue

            name = result['summary_path']
            description = path_str
            steps = self._generate_steps(path_str, result['tts_contexts'])

            test_cases.append({
                "name": name,
                "description": description,
                "steps": steps
            })
        return test_cases

    def _generate_steps(self, path_str, tts_contexts):
        """生成测试步骤"""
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

            # --- 生成拨号步骤 ---
            # 当遇到collect_digits节点时生成拨号步骤
            if not has_dialed and node_type in self.TTS_NODE_TYPES:
            # if not has_dialed and node_type == 'collect_digits':
                # 获取当前节点的播报内容作为预期值
                expected_value = node_to_tts_map.get(i, "")
                wait_duration = calculate_speech_duration_with_pauses(expected_value)
                if expected_value:
                    try:
                        expected_value = ','.join(extract_random_words_by_textrank(expected_value))
                    except:
                        # 如果关键词提取失败，使用原始内容的前5个字符
                        expected_value = expected_value[:5]  if len(expected_value) > 5 else expected_value

                # 将主叫号码和被叫号码以逗号分割的方式设置到value中
                dial_value = f"{self.caller_number},{self.callee_number}"


                steps.append({
                    "step_order": step_order_counter,
                    "action": 0,  # 拨号 - 使用整数类型
                    "value": dial_value,
                    "wait_duration": wait_duration,
                    "expected_value": expected_value
                })
                step_order_counter += 1
                has_dialed = True

            # --- 生成按键步骤 ---
            if has_dialed and node_type == 'branch':
                parts = node_str.split('.', 1)
                if len(parts) > 1:
                    condition = parts[1]
                    match = re.search(r'按(\d+)', condition)
                    if match:
                        digit_to_press = match.group(1)
                        # 【关键修复】寻找下一个可播报节点的播报内容作为预期值
                        next_expected_value = ""
                        # 从当前节点的下一个节点(i+1)开始查找
                        for j in range(i + 1, len(nodes)):
                            # 检查后续节点 j 是否在我们的TTS节点索引列表中
                            if j in tts_node_indices:
                                next_expected_value = node_to_tts_map.get(j, "")
                                next_wait_duration = calculate_speech_duration_with_pauses(next_expected_value)
                                if next_expected_value:
                                    try:
                                        next_expected_value = ','.join(extract_random_words_by_textrank(next_expected_value))
                                    except:
                                        # 如果关键词提取失败，使用原始内容的前20个字符
                                        next_expected_value = next_expected_value[:5] if len(next_expected_value) > 5 else next_expected_value
                                break  # 找到第一个就停止

                        steps.append({
                            "step_order": step_order_counter,
                            "action": 1,  # 按键 - 使用整数类型
                            "value": digit_to_press,
                            "wait_duration": next_wait_duration,
                            "expected_value": next_expected_value
                        })
                        step_order_counter += 1
                    elif '核身' in condition:
                        digit_to_press = "31002119991228027*#"
                        # 【关键修复】寻找下一个可播报节点的播报内容作为预期值
                        next_expected_value = ""
                        # 从当前节点的下一个节点(i+1)开始查找
                        for j in range(i + 1, len(nodes)):
                            # 检查后续节点 j 是否在我们的TTS节点索引列表中
                            if j in tts_node_indices:
                                next_expected_value = node_to_tts_map.get(j, "")
                                next_wait_duration = calculate_speech_duration_with_pauses(next_expected_value)
                                if next_expected_value:
                                    try:
                                        next_expected_value = ','.join(extract_random_words_by_textrank(next_expected_value))
                                    except:
                                        # 如果关键词提取失败，使用原始内容的前20个字符
                                        next_expected_value = next_expected_value[:5] if len(next_expected_value) > 5 else next_expected_value
                                break  # 找到第一个就停止

                        steps.append({
                            "step_order": step_order_counter,
                            "action": 1,  # 按键 - 使用整数类型
                            "value": digit_to_press,
                            "wait_duration": next_wait_duration,
                            "expected_value": next_expected_value
                        })
                        step_order_counter += 1

        # --- 生成挂断步骤 ---
        steps.append({
            "step_order": step_order_counter,
            "action": 2,  # 挂断 - 使用整数类型
            "value": "",
            "wait_duration": 0,
            "expected_value": ""
        })

        return steps
