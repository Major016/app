import json


# main_flow.json
main_flow_json = """
{
  "nodes": [
    {"id": "start-node", "data": {"moduleType": "start", "moduleName": "开始"}, "ports": {"items": [{"group": "SOURCE", "id": "start-port-src"}]}},
    {"id": "end-node-main", "data": {"moduleType": "end", "moduleName": "主流程结束"}, "ports": {"items": [{"group": "TARGET", "id": "end-port-main-tgt"}]}},
    {"id": "func-time", "data": {"moduleType": "function", "moduleName": "查询用户等级"}, "ports": {"items": [{"group": "TARGET", "id": "func-time-tgt"}, {"group": "CONDITIONS", "id": "func-time-succ", "data": {"text": "调用成功"}}, {"group": "CONDITIONS", "id": "func-time-fail", "data": {"text": "调用失败"}}]}},
    {"id": "branch-level", "data": {"moduleType": "branch", "moduleName": "按等级分流"}, "ports": {"items": [{"group": "TARGET", "id": "branch-level-tgt"}, {"group": "CONDITIONS", "id": "branch-level-vip", "data": {"text": "VIP用户"}}, {"group": "CONDITIONS", "id": "branch-level-normal", "data": {"text": "普通用户"}}, {"group": "CONDITIONS", "id": "branch-level-new", "data": {"text": "新用户"}}]}},
    {"id": "collect-vip", "data": {"moduleType": "collect_digits", "moduleName": "VIP专属服务", "ttsContext": "业务咨询请按1，专属人工请按2"}, "ports": {"items": [{"group": "TARGET", "id": "collect-vip-tgt"}, {"group": "CONDITIONS", "id": "collect-vip-succ", "data": {"text": "收号成功"}}, {"group": "CONDITIONS", "id": "collect-vip-fail", "data": {"text": "收号失败"}}]}},
    {"id": "playback-new", "data": {"moduleType": "playback", "moduleName": "新用户欢迎语", "ttsContext": "欢迎致电，我们将为您提供最优质的服务。"}, "ports": {"items": [{"group": "TARGET", "id": "playback-new-tgt"}, {"group": "CONDITIONS", "id": "playback-new-succ", "data": {"text": "放音成功"}}, {"group": "CONDITIONS", "id": "playback-new-hangup", "data": {"text": "挂机"}}]}},
    {"id": "transfer-after-playback", "data": {"moduleType": "transfer", "moduleName": "转接引导专员"}, "ports": {"items": [{"group": "TARGET", "id": "transfer-apt-tgt"}, {"group": "CONDITIONS", "id": "transfer-apt-succ", "data": {"text": "转人工成功"}}, {"group": "CONDITIONS", "id": "transfer-apt-fail", "data": {"text": "转人工失败"}}]}},
    {"id": "subflow-node-1", "data": {"moduleType": "sub_flow", "moduleName": "VIP业务咨询", "functionObj": "sub_flow_1"}, "ports": {"items": [{"group": "TARGET", "id": "subflow-1-tgt"}, {"group": "CONDITIONS", "id": "subflow-1-normal", "data": {"text": "正常结束"}}, {"group": "CONDITIONS", "id": "subflow-1-jump", "data": {"text": "跳出结束"}}]}},
    {"id": "subflow-node-2", "data": {"moduleType": "sub_flow", "moduleName": "普通用户验证", "functionObj": "sub_flow_2"}, "ports": {"items": [{"group": "TARGET", "id": "subflow-2-tgt"}, {"group": "CONDITIONS", "id": "subflow-2-succ", "data": {"text": "验证通过"}}, {"group": "CONDITIONS", "id": "subflow-2-fail", "data": {"text": "验证失败"}}]}}
  ],
  "edges": [
    {"id": "edge-1", "source": {"cell": "start-node", "port": "start-port-src"}, "target": {"cell": "func-time", "port": "func-time-tgt"}},
    {"id": "edge-2", "source": {"cell": "func-time", "port": "func-time-succ"}, "target": {"cell": "branch-level", "port": "branch-level-tgt"}},
    {"id": "edge-3", "source": {"cell": "func-time", "port": "func-time-fail"}, "target": {"cell": "end-node-main", "port": "end-port-main-tgt"}},
    {"id": "edge-4", "source": {"cell": "branch-level", "port": "branch-level-vip"}, "target": {"cell": "collect-vip", "port": "collect-vip-tgt"}},
    {"id": "edge-5", "source": {"cell": "branch-level", "port": "branch-level-normal"}, "target": {"cell": "subflow-node-2", "port": "subflow-2-tgt"}},
    {"id": "edge-6", "source": {"cell": "branch-level", "port": "branch-level-new"}, "target": {"cell": "playback-new", "port": "playback-new-tgt"}},
    {"id": "edge-7", "source": {"cell": "collect-vip", "port": "collect-vip-succ"}, "target": {"cell": "subflow-node-1", "port": "subflow-1-tgt"}},
    {"id": "edge-8", "source": {"cell": "collect-vip", "port": "collect-vip-fail"}, "target": {"cell": "end-node-main", "port": "end-port-main-tgt"}},
    {"id": "edge-9", "source": {"cell": "playback-new", "port": "playback-new-succ"}, "target": {"cell": "transfer-after-playback", "port": "transfer-apt-tgt"}},
    {"id": "edge-10", "source": {"cell": "playback-new", "port": "playback-new-hangup"}, "target": {"cell": "end-node-main", "port": "end-port-main-tgt"}},
    {"id": "edge-11", "source": {"cell": "transfer-after-playback", "port": "transfer-apt-succ"}, "target": {"cell": "end-node-main", "port": "end-port-main-tgt"}},
    {"id": "edge-12", "source": {"cell": "transfer-after-playback", "port": "transfer-apt-fail"}, "target": {"cell": "end-node-main", "port": "end-port-main-tgt"}},
    {"id": "edge-13", "source": {"cell": "subflow-node-1", "port": "subflow-1-normal"}, "target": {"cell": "end-node-main", "port": "end-port-main-tgt"}},
    {"id": "edge-14", "source": {"cell": "subflow-node-1", "port": "subflow-1-jump"}, "target": {"cell": "end-node-main", "port": "end-port-main-tgt"}},
    {"id": "edge-15", "source": {"cell": "subflow-node-2", "port": "subflow-2-succ"}, "target": {"cell": "end-node-main", "port": "end-port-main-tgt"}},
    {"id": "edge-16", "source": {"cell": "subflow-node-2", "port": "subflow-2-fail"}, "target": {"cell": "end-node-main", "port": "end-port-main-tgt"}}
  ]
}
"""

# sub_flow_1.json
sub_flow_1_json = """
{
  "nodes": [
    {"id": "sub1-start", "data": {"moduleType": "start", "moduleName": "开始"}, "ports": {"items": [{"group": "SOURCE", "id": "sub1-start-src"}]}},
    {"id": "sub1-end-normal", "data": {"moduleType": "end", "moduleName": "正常结束"}, "ports": {"items": [{"group": "TARGET", "id": "sub1-end-normal-tgt"}]}},
    {"id": "sub1-end-jump", "data": {"moduleType": "end", "moduleName": "跳出结束"}, "ports": {"items": [{"group": "TARGET", "id": "sub1-end-jump-tgt"}]}},
    {"id": "sub1-playback", "data": {"moduleType": "playback", "moduleName": "账单查询引导", "ttsContext": "正在为您查询账单"}, "ports": {"items": [{"group": "TARGET", "id": "sub1-playback-tgt"}, {"group": "CONDITIONS", "id": "sub1-playback-succ", "data": {"text": "放音成功"}}]}},
    {"id": "sub1-func", "data": {"moduleType": "function", "moduleName": "查询账单"}, "ports": {"items": [{"group": "TARGET", "id": "sub1-func-tgt"}, {"group": "CONDITIONS", "id": "sub1-func-succ", "data": {"text": "查询成功"}}, {"group": "CONDITIONS", "id": "sub1-func-fail", "data": {"text": "查询失败"}}]}}
  ],
  "edges": [
    {"id": "sub1-edge-1", "source": {"cell": "sub1-start", "port": "sub1-start-src"}, "target": {"cell": "sub1-playback", "port": "sub1-playback-tgt"}},
    {"id": "sub1-edge-2", "source": {"cell": "sub1-playback", "port": "sub1-playback-succ"}, "target": {"cell": "sub1-func", "port": "sub1-func-tgt"}},
    {"id": "sub1-edge-3", "source": {"cell": "sub1-func", "port": "sub1-func-succ"}, "target": {"cell": "sub1-end-normal", "port": "sub1-end-normal-tgt"}},
    {"id": "sub1-edge-4", "source": {"cell": "sub1-func", "port": "sub1-func-fail"}, "target": {"cell": "sub1-end-jump", "port": "sub1-end-jump-tgt"}}
  ]
}
"""

# sub_flow_2.json
sub_flow_2_json = """
{
  "nodes": [
    {"id": "sub2-start", "data": {"moduleType": "start", "moduleName": "开始"}, "ports": {"items": [{"group": "SOURCE", "id": "sub2-start-src"}]}},
    {"id": "sub2-end-succ", "data": {"moduleType": "end", "moduleName": "验证通过"}, "ports": {"items": [{"group": "TARGET", "id": "sub2-end-succ-tgt"}]}},
    {"id": "sub2-end-fail", "data": {"moduleType": "end", "moduleName": "验证失败"}, "ports": {"items": [{"group": "TARGET", "id": "sub2-end-fail-tgt"}]}},
    {"id": "sub2-collect", "data": {"moduleType": "collect_digits", "moduleName": "输入验证码", "ttsContext": "请输入6位验证码"}, "ports": {"items": [{"group": "TARGET", "id": "sub2-collect-tgt"}, {"group": "CONDITIONS", "id": "sub2-collect-succ", "data": {"text": "收号成功"}}, {"group": "CONDITIONS", "id": "sub2-collect-fail", "data": {"text": "收号失败"}}, {"group": "CONDITIONS", "id": "sub2-collect-timeout", "data": {"text": "收号超时"}}]}},
    {"id": "sub2-branch", "data": {"moduleType": "branch", "moduleName": "校验验证码"}, "ports": {"items": [{"group": "TARGET", "id": "sub2-branch-tgt"}, {"group": "CONDITIONS", "id": "sub2-branch-ok", "data": {"text": "正确"}}, {"group": "CONDITIONS", "id": "sub2-branch-err", "data": {"text": "错误"}}]}}
  ],
  "edges": [
    {"id": "sub2-edge-1", "source": {"cell": "sub2-start", "port": "sub2-start-src"}, "target": {"cell": "sub2-collect", "port": "sub2-collect-tgt"}},
    {"id": "sub2-edge-2", "source": {"cell": "sub2-collect", "port": "sub2-collect-succ"}, "target": {"cell": "sub2-branch", "port": "sub2-branch-tgt"}},
    {"id": "sub2-edge-3", "source": {"cell": "sub2-collect", "port": "sub2-collect-fail"}, "target": {"cell": "sub2-end-fail", "port": "sub2-end-fail-tgt"}},
    {"id": "sub2-edge-4", "source": {"cell": "sub2-collect", "port": "sub2-collect-timeout"}, "target": {"cell": "sub2-end-fail", "port": "sub2-end-fail-tgt"}},
    {"id": "sub2-edge-5", "source": {"cell": "sub2-branch", "port": "sub2-branch-ok"}, "target": {"cell": "sub2-end-succ", "port": "sub2-end-succ-tgt"}},
    {"id": "sub2-edge-6", "source": {"cell": "sub2-branch", "port": "sub2-branch-err"}, "target": {"cell": "sub2-end-fail", "port": "sub2-end-fail-tgt"}}
  ]
}
"""

# For the script, we'll store these in a dictionary.
IVR_DEFINITIONS = {
    "main_flow": main_flow_json,
    "sub_flow_1": sub_flow_1_json,
    "sub_flow_2": sub_flow_2_json
}

class IvrPathFinder:
    ################## V1.0 #######################
    # def __init__(self, definitions):
    #     self.flows = {}
    #     for key, json_str in definitions.items():
    #         self.flows[key] = self._parse_flow(json_str)
    #
    # def _parse_flow(self, json_str):
    #     """解析单个JSON字符串，构建易于遍历的数据结构。"""
    #     data = json.loads(json_str)
    #     nodes = {node['id']: node for node in data['nodes']}
    #     # 创建一个从 port_id 到 node_id 和 port_data 的映射
    #     ports = {
    #         port['id']: {'node_id': node['id'], 'data': port}
    #         for node in nodes.values()
    #         for port in node.get('ports', {}).get('items', [])
    #     }
    #     # 创建一个邻接表：{source_node_id: [(edge, target_node_id), ...]}
    #     adj = {node_id: [] for node_id in nodes}
    #     for edge in data['edges']:
    #         source_node_id = ports[edge['source']['port']]['node_id']
    #         target_node_id = ports[edge['target']['port']]['node_id']
    #         adj[source_node_id].append((edge, target_node_id))
    #
    #     start_node_id = next(
    #         (nid for nid, n in nodes.items() if n['data']['moduleType'] == 'start'), None
    #     )
    #
    #     return {"nodes": nodes, "ports": ports, "adj": adj, "start_node_id": start_node_id}
    #
    # def generate_all_paths(self):
    #     """生成主流程的所有路径。"""
    #     if "main_flow" not in self.flows:
    #         return ["Error: 'main_flow' not found in definitions."]
    #
    #     main_flow = self.flows["main_flow"]
    #     return self._find_paths_recursive(main_flow, main_flow['start_node_id'], "")
    #
    # def _find_paths_recursive(self, flow, current_node_id, current_path):
    #     """递归查找并构建路径字符串。"""
    #     node = flow['nodes'][current_node_id]
    #     node_type = node['data']['moduleType']
    #     node_name = node['data']['moduleName']
    #
    #     # 1. 构建当前节点的路径部分
    #     if not current_path:  # 开始节点
    #         path_segment = f"{node_type}({node_name})"
    #     else:  # 后续节点，格式在处理边时构建
    #         path_segment = current_path
    #
    #     # 2. 基本情况：到达结束节点
    #     if node_type == 'end':
    #         return [path_segment]
    #
    #     # 3. 递归步骤：遍历所有出口
    #     all_paths = []
    #
    #     # 特殊处理：子流程节点
    #     if node_type == 'sub_flow':
    #         sub_flow_id = node['data'].get('functionObj')
    #         if not sub_flow_id or sub_flow_id not in self.flows:
    #             # 如果子流程定义不存在，则将路径在此中断
    #             all_paths.append(f"{path_segment}.<ERROR: Sub-flow '{sub_flow_id}' not found>")
    #             return all_paths
    #
    #         sub_flow_data = self.flows[sub_flow_id]
    #         # 生成该子流程的所有内部路径
    #         sub_paths = self._find_paths_recursive(sub_flow_data, sub_flow_data['start_node_id'], "")
    #
    #         for sub_p in sub_paths:
    #             # 获取子流程的结束节点名称
    #             sub_end_node_name = sub_p.split('→')[-1].split('(')[1][:-1]
    #
    #             # 在主流程中找到匹配的出口
    #             for edge, next_node_id in flow['adj'].get(current_node_id, []):
    #                 exit_port_id = edge['source']['port']
    #                 exit_port_text = flow['ports'][exit_port_id]['data'].get('data', {}).get('text')
    #
    #                 if exit_port_text == sub_end_node_name:
    #                     # 找到了匹配的出口，构建完整的路径段并继续递归
    #                     nested_path = f"{path_segment}<{sub_p}>.{exit_port_text}"
    #                     paths_from_here = self._find_paths_recursive(flow, next_node_id, nested_path)
    #                     all_paths.extend(paths_from_here)
    #         return all_paths
    #
    #     # 对于所有其他类型的节点
    #     for edge, next_node_id in flow['adj'].get(current_node_id, []):
    #         source_port_id = edge['source']['port']
    #         # 开始节点没有入口条件文本
    #         if node_type == 'start':
    #             path_prefix = path_segment
    #         else:
    #             source_port_text = flow['ports'][source_port_id]['data'].get('data', {}).get('text', '')
    #             path_prefix = f"{path_segment}.{source_port_text}"
    #
    #         next_node = flow['nodes'][next_node_id]
    #         next_node_type = next_node['data']['moduleType']
    #         next_node_name = next_node['data']['moduleName']
    #
    #         # 准备下一段递归的路径
    #         full_prefix = f"{path_prefix}→{next_node_type}({next_node_name})"
    #
    #         paths_from_here = self._find_paths_recursive(flow, next_node_id, full_prefix)
    #         all_paths.extend(paths_from_here)
    #
    #     return all_paths

    ################## V2.0 包含回路路径 #######################
    # def __init__(self, definitions):
    #     """
    #     初始化路径查找器。
    #
    #     Args:
    #         definitions (dict): 一个字典，包含了主流程和所有子流程的定义。
    #                             格式如: {"main_flow": "...", "sub_flow_key_1": "..."}
    #     """
    #     self.flows = {}
    #     for key, json_str in definitions.items():
    #         # 增加对空JSON字符串的健壮性处理
    #         if json_str and isinstance(json_str, str):
    #             self.flows[key] = self._parse_flow(json_str)
    #         else:
    #             print(f"  - 警告: 流程 '{key}' 的定义为空或格式不正确，已跳过。")
    #
    # def _parse_flow(self, json_str):
    #     """
    #     解析单个JSON字符串，构建易于遍历的数据结构。
    #     包括节点、端口和邻接表。
    #     """
    #     data = json.loads(json_str)
    #     nodes = {node['id']: node for node in data.get('nodes', [])}
    #
    #     ports = {
    #         port['id']: {'node_id': node['id'], 'data': port}
    #         for node in nodes.values()
    #         for port in node.get('ports', {}).get('items', [])
    #     }
    #
    #     adj = {node_id: [] for node_id in nodes}
    #     for edge in data.get('edges', []):
    #         # 增加对边定义不完整的健壮性检查
    #         if 'source' in edge and 'target' in edge and \
    #                 'port' in edge['source'] and 'port' in edge['target'] and \
    #                 edge['source']['port'] in ports and edge['target']['port'] in ports:
    #             source_node_id = ports[edge['source']['port']]['node_id']
    #             target_node_id = ports[edge['target']['port']]['node_id']
    #             adj[source_node_id].append((edge, target_node_id))
    #         else:
    #             print(f"  - 警告: 发现一条格式不完整的边，已忽略: {edge.get('id', 'N/A')}")
    #
    #     start_node_id = next(
    #         (nid for nid, n in nodes.items() if n.get('data', {}).get('moduleType') == 'start'), None
    #     )
    #
    #     return {"nodes": nodes, "ports": ports, "adj": adj, "start_node_id": start_node_id}
    #
    # def generate_all_paths(self):
    #     """
    #     生成主流程的所有可能路径。
    #     这是外部调用的主入口。
    #     """
    #     if "main_flow" not in self.flows or not self.flows["main_flow"]["start_node_id"]:
    #         return ["错误: 未找到'main_flow'或主流程中缺少'start'节点。"]
    #
    #     main_flow = self.flows["main_flow"]
    #     # 初始调用时，传递一个空的已访问节点集合 set() 用于循环检测
    #     return self._find_paths_recursive(main_flow, main_flow['start_node_id'], "", set())
    #
    # def _find_paths_recursive(self, flow, current_node_id, current_path, visited_nodes):
    #     """
    #     [最终修正版] 递归查找并构建路径字符串。
    #     增加了对无限循环和子流程路径格式错误的健壮性检查。
    #
    #     Args:
    #         flow (dict): 当前正在遍历的流程的数据结构。
    #         current_node_id (str): 当前节点的ID。
    #         current_path (str): 从开始节点到当前节点已经形成的路径字符串。
    #         visited_nodes (set): 在当前递归路径上已经访问过的节点ID集合，用于检测循环。
    #     """
    #     # --- 1. 无限循环检测 ---
    #     if current_node_id in visited_nodes:
    #         # 如果当前节点已在本次路径中被访问过，说明存在循环
    #         return [f"{current_path}→<错误: 检测到无限循环，流程回到节点 '{current_node_id}'>"]
    #
    #     # 将当前节点加入已访问集合。使用 copy() 确保每个递归分支有独立的访问历史
    #     new_visited_nodes = visited_nodes.copy()
    #     new_visited_nodes.add(current_node_id)
    #
    #     node = flow['nodes'].get(current_node_id)
    #     if not node:
    #         return [f"{current_path}→<错误: 节点ID '{current_node_id}' 未在流程定义中找到>"]
    #
    #     node_data = node.get('data', {})
    #     node_type = node_data.get('moduleType', '未知类型')
    #     node_name = node_data.get('moduleName', '无名节点')
    #
    #     # 2. 构建当前节点的路径片段
    #     if not current_path:  # 开始节点
    #         path_segment = f"{node_type}({node_name})"
    #     else:
    #         path_segment = current_path
    #
    #     # 3. 基本情况：到达结束节点，递归终止
    #     if node_type == 'end':
    #         return [path_segment]
    #
    #     all_paths = []
    #
    #     # 4. 特殊处理：子流程节点
    #     if node_type == 'sub_flow':
    #         sub_flow_id = node_data.get('functionObj')
    #         if not sub_flow_id or sub_flow_id not in self.flows:
    #             all_paths.append(f"{path_segment}→<错误: 引用的子流程 '{sub_flow_id}' 未提供定义>")
    #             return all_paths
    #
    #         sub_flow_data = self.flows[sub_flow_id]
    #         if not sub_flow_data['start_node_id']:
    #             all_paths.append(f"{path_segment}→<错误: 子流程 '{sub_flow_id}' 中缺少'start'节点>")
    #             return all_paths
    #
    #         # 递归生成该子流程的所有内部路径
    #         # 子流程的路径是独立的，所以给它一个全新的、空的 visited_nodes 集合
    #         sub_paths = self._find_paths_recursive(sub_flow_data, sub_flow_data['start_node_id'], "", set())
    #
    #         for sub_p in sub_paths:
    #             # --- 4.1. 健壮性检查：确保子路径格式正确 ---
    #             try:
    #                 last_segment = sub_p.rsplit('→', 1)[-1]
    #                 if '(' not in last_segment or not last_segment.endswith(')'):
    #                     raise IndexError  # 格式不符，手动触发IndexError
    #
    #                 sub_end_node_name = last_segment.split('(', 1)[1][:-1]
    #             except IndexError:
    #                 # 如果分割或索引失败，说明子路径格式有问题，记录错误并跳过
    #                 warning_path = f"{path_segment}<{sub_p}>→<警告: 无法解析子流程的结束状态，路径中断>"
    #                 all_paths.append(warning_path)
    #                 continue
    #
    #             # 4.2. 在主流程中找到匹配的出口，并继续递归
    #             found_match = False
    #             for edge, next_node_id in flow['adj'].get(current_node_id, []):
    #                 exit_port_id = edge['source']['port']
    #                 exit_port_text = flow['ports'][exit_port_id]['data'].get('data', {}).get('text')
    #
    #                 if exit_port_text == sub_end_node_name:
    #                     found_match = True
    #                     nested_path = f"{path_segment}<{sub_p}>.{exit_port_text}"
    #                     # 继续主流程递归时，传递更新后的访问集合
    #                     paths_from_here = self._find_paths_recursive(flow, next_node_id, nested_path, new_visited_nodes)
    #                     all_paths.extend(paths_from_here)
    #
    #             if not found_match:
    #                 # 如果子流程的某个结束状态在主流程中没有对应的出口连线
    #                 all_paths.append(
    #                     f"{path_segment}<{sub_p}>→<警告: 主流程中未找到与子流程结束状态 '{sub_end_node_name}' 匹配的出口>")
    #
    #         return all_paths
    #
    #     # 5. 对于所有其他类型的节点
    #     if not flow['adj'].get(current_node_id):
    #         # 如果一个非结束节点没有任何出口连线，它就是一条断头路
    #         all_paths.append(f"{path_segment}→<警告: 节点无出口，路径中断>")
    #
    #     for edge, next_node_id in flow['adj'].get(current_node_id, []):
    #         source_port_id = edge['source']['port']
    #
    #         if node_type == 'start':
    #             path_prefix = path_segment
    #         else:
    #             source_port_text = flow['ports'][source_port_id]['data'].get('data', {}).get('text', '')
    #             path_prefix = f"{path_segment}.{source_port_text}"
    #
    #         next_node = flow['nodes'].get(next_node_id, {})
    #         next_node_data = next_node.get('data', {})
    #         next_node_type = next_node_data.get('moduleType', '未知类型')
    #         next_node_name = next_node_data.get('moduleName', '无名节点')
    #
    #         full_prefix = f"{path_prefix}→{next_node_type}({next_node_name})"
    #
    #         # 继续递归，传递更新后的访问集合
    #         paths_from_here = self._find_paths_recursive(flow, next_node_id, full_prefix, new_visited_nodes)
    #         all_paths.extend(paths_from_here)
    #
    #     return all_paths

    # ################## V3.0 只生成正向路径 #######################
    # def __init__(self, definitions):
    #     """
    #     初始化路径查找器。
    #
    #     Args:
    #         definitions (dict): 一个字典，包含了主流程和所有子流程的定义。
    #                             格式如: {"main_flow": "...", "sub_flow_key_1": "..."}
    #     """
    #     self.flows = {}
    #     for key, json_str in definitions.items():
    #         if json_str and isinstance(json_str, str):
    #             self.flows[key] = self._parse_flow(json_str)
    #         else:
    #             print(f"  - 警告: 流程 '{key}' 的定义为空或格式不正确，已跳过。")
    #
    # def _parse_flow(self, json_str):
    #     """
    #     解析单个JSON字符串，构建易于遍历的数据结构。
    #     """
    #     data = json.loads(json_str)
    #     nodes = {node['id']: node for node in data.get('nodes', [])}
    #
    #     ports = {
    #         port['id']: {'node_id': node['id'], 'data': port}
    #         for node in nodes.values()
    #         for port in node.get('ports', {}).get('items', [])
    #     }
    #
    #     adj = {node_id: [] for node_id in nodes}
    #     for edge in data.get('edges', []):
    #         if 'source' in edge and 'target' in edge and \
    #                 'port' in edge['source'] and 'port' in edge['target'] and \
    #                 edge['source']['port'] in ports and edge['target']['port'] in ports:
    #             source_node_id = ports[edge['source']['port']]['node_id']
    #             target_node_id = ports[edge['target']['port']]['node_id']
    #             adj[source_node_id].append((edge, target_node_id))
    #         else:
    #             print(f"  - 警告: 发现一条格式不完整的边，已忽略: {edge.get('id', 'N/A')}")
    #
    #     start_node_id = next(
    #         (nid for nid, n in nodes.items() if n.get('data', {}).get('moduleType') == 'start'), None
    #     )
    #
    #     return {"nodes": nodes, "ports": ports, "adj": adj, "start_node_id": start_node_id}
    #
    # def generate_all_paths(self):
    #     """
    #     生成主流程的所有正向路径。
    #     """
    #     if "main_flow" not in self.flows or not self.flows["main_flow"]["start_node_id"]:
    #         return ["错误: 未找到'main_flow'或主流程中缺少'start'节点。"]
    #
    #     main_flow = self.flows["main_flow"]
    #     return self._find_paths_recursive(main_flow, main_flow['start_node_id'], "", set())
    #
    # def _find_paths_recursive(self, flow, current_node_id, current_path, visited_nodes):
    #     """
    #     [调试版] 增加详细的日志输出，以帮助定位路径中断的原因。
    #     """
    #     # 1. 无限循环检测
    #     if current_node_id in visited_nodes:
    #         print(f"  [DEBUG] 路径中断: 在节点 '{current_node_id}' 检测到循环。路径: {current_path}")
    #         return []
    #
    #     new_visited_nodes = visited_nodes.copy()
    #     new_visited_nodes.add(current_node_id)
    #
    #     node = flow['nodes'].get(current_node_id)
    #     if not node:
    #         print(f"  [DEBUG] 路径中断: 节点ID '{current_node_id}' 无效。路径: {current_path}")
    #         return []
    #
    #     node_data = node.get('data', {})
    #     node_type = node_data.get('moduleType', '未知类型')
    #     node_name = node_data.get('moduleName', '无名节点')
    #
    #     if not current_path:
    #         path_segment = f"{node_type}({node_name})"
    #     else:
    #         path_segment = current_path
    #
    #     if node_type == 'end':
    #         return [path_segment]
    #
    #     all_paths = []
    #
    #     if node_type == 'sub_flow':
    #         sub_flow_id = node_data.get('functionObj')
    #         if not sub_flow_id or sub_flow_id not in self.flows or not self.flows[sub_flow_id]['start_node_id']:
    #             print(f"  [DEBUG] 路径中断: 子流程 '{sub_flow_id}' 未定义或无开始节点。路径: {path_segment}")
    #             return []
    #
    #         sub_flow_data = self.flows[sub_flow_id]
    #         sub_paths = self._find_paths_recursive(sub_flow_data, sub_flow_data['start_node_id'], "", set())
    #
    #         if not sub_paths:
    #             print(f"  [DEBUG] 路径中断: 子流程 '{sub_flow_id}' 内部没有任何有效路径。路径: {path_segment}")
    #
    #         for sub_p in sub_paths:
    #             # ... (内部逻辑保持不变) ...
    #             try:
    #                 # ...
    #                 found_match = False
    #                 for edge, next_node_id in flow['adj'].get(current_node_id, []):
    #                     # ...
    #                     if exit_port_text == sub_end_node_name:
    #                         found_match = True
    #                         # ... (递归调用)
    #
    #                 if not found_match:
    #                     print(
    #                         f"  [DEBUG] 路径中断: 子流程结束状态 '{sub_end_node_name}' 在主流程中找不到匹配出口。路径: {path_segment}<{sub_p}>")
    #             except IndexError:
    #                 continue
    #
    #         return all_paths
    #
    #     # 检查非结束、非子流程节点是否有出口
    #     if not flow['adj'].get(current_node_id):
    #         print(f"  [DEBUG] 路径中断: 节点 '{node_name}' 无任何出口连线。路径: {path_segment}")
    #         return []
    #
    #     for edge, next_node_id in flow['adj'].get(current_node_id, []):
    #         # ... (后续的递归调用逻辑保持不变) ...
    #         source_port_id = edge['source']['port']
    #         if node_type == 'start':
    #             path_prefix = path_segment
    #         else:
    #             source_port_text = flow['ports'][source_port_id]['data'].get('data', {}).get('text', '')
    #             path_prefix = f"{path_segment}.{source_port_text}"
    #         next_node = flow['nodes'].get(next_node_id, {})
    #         next_node_data = next_node.get('data', {})
    #         next_node_type = next_node_data.get('moduleType', '未知类型')
    #         next_node_name = next_node_data.get('moduleName', '无名节点')
    #         full_prefix = f"{path_prefix}→{next_node_type}({node_name})"
    #         paths_from_here = self._find_paths_recursive(flow, next_node_id, full_prefix, new_visited_nodes)
    #         all_paths.extend(paths_from_here)
    #
    #     return all_paths

    # ################## V4.0 #######################
    # “无出口连线”视为正常结束: 当一个非end类型的节点（如放音）没有出口时，不再将其视为“断头路”并丢弃，而是认为这条路径到此正常结束，并将其输出。
    # “检测到循环”也视为正常结束: 当检测到路径即将进入一个已经访问过的节点时，不再丢弃路径，而是将当前已形成的路径视为一条有效的、在循环点结束的路径，并将其输出。
    # “子流程无内部路径”保留提示: 当一个子流程因为内部是“死路”而无法生成任何路径时，保留我们之前的行为，输出一条包含明确提示信息的路径。
    def __init__(self, definitions):
        self.flows = {}
        for key, json_str in definitions.items():
            if json_str and isinstance(json_str, str):
                try:
                    self.flows[key] = self._parse_flow(json_str)
                except (json.JSONDecodeError, KeyError) as e:
                    print(f"  - 错误: 解析流程 '{key}' 时失败: {e}。请检查JSON结构。")
            else:
                print(f"  - 警告: 流程 '{key}' 的定义为空或格式不正确，已跳过。")

    def _parse_flow(self, json_str):
        data = json.loads(json_str)
        nodes = {}
        for node in data.get('nodes', []):
            node_id = node['id']
            node_data = node.get('data', {})
            name = (
                    # node.get('label') or
                    # node.get('attrs', {}).get('text', {}).get('text') or
                    node_data.get('moduleName') or
                    "无名节点"
            )
            ports = {}
            for p in node.get('ports', {}).get('items', []):
                port_id = p.get('data', {}).get('portId') or p.get('id')
                if not port_id: continue
                port_text = p.get('data', {}).get('text')
                ports[port_id] = port_text
            nodes[node_id] = {
                'id': node_id, 'name': name, 'type': node_data.get('moduleType', 'unknown'),
                'functionObj': node_data.get('functionObj'), 'ports': ports
            }
        adj = {node_id: [] for node_id in nodes}
        for edge in data.get('edges', []):
            try:
                source_node_id = edge['source']['cell']
                source_port_id = edge['source']['port']
                target_node_id = edge['target']['cell']
                if source_node_id in nodes and target_node_id in nodes and source_port_id:
                    adj[source_node_id].append({
                        "source_port_id": source_port_id,
                        "target_node_id": target_node_id
                    })
            except (KeyError, TypeError):
                print(f"  - 警告: 发现一条格式无法解析的边，已忽略: {edge}")
                continue
        start_node_id = next((nid for nid, n in nodes.items() if n['type'] == 'start'), None)
        return {"nodes": nodes, "adj": adj, "start_node_id": start_node_id}

    def generate_all_paths(self):
        if "main_flow" not in self.flows or not self.flows["main_flow"]["start_node_id"]:
            return ["错误: 未找到'main_flow'或主流程中缺少'start'节点。"]
        main_flow = self.flows["main_flow"]
        start_node_id = main_flow['start_node_id']
        start_node = main_flow['nodes'][start_node_id]
        initial_path = f"{start_node['type']}({start_node['name']})"
        return self._find_paths_recursive(main_flow, start_node_id, initial_path, set())

    def _find_paths_recursive(self, flow, current_node_id, current_path, visited_nodes):
        """
        [最终版] 修复子流程节点无出口时的处理逻辑。
        """
        node = flow['nodes'].get(current_node_id)
        if not node: return []

        if current_node_id in visited_nodes:
            return [f"{current_path}→<回路至({node.get('name', '')})>"]

        new_visited = visited_nodes.copy()
        new_visited.add(current_node_id)

        node_type = node.get('type')
        edges = flow['adj'].get(current_node_id, [])

        # 结束条件1：节点类型是结束类型
        if node_type in ['end', 'normal_end', 'goto']:
            return [current_path]

        all_paths = []

        # --- 子流程节点的处理逻辑 ---
        if node_type == 'sub_flow':
            sub_flow_id = node.get('functionObj')
            if not sub_flow_id or sub_flow_id not in self.flows or not self.flows[sub_flow_id]['start_node_id']:
                return [f"{current_path}→<错误:子流程'{sub_flow_id}'不存在或无效>"]

            sub_flow_data = self.flows[sub_flow_id]
            sub_results = self._find_sub_flow_paths(sub_flow_data)

            if not sub_results:
                return [f"{current_path}→<{node['name']}>→<警告:子流程'{sub_flow_id}'内部无有效路径>"]

            # 【关键修复】如果子流程节点本身就没有出口连线，则将展开后的子流程路径直接作为终点
            if not edges:
                for sub_path_str, _ in sub_results:
                    all_paths.append(f"{current_path}→<{sub_path_str}>")
                return all_paths

            # 如果有出口连线，则进行匹配
            for sub_path_str, sub_end_name in sub_results:
                found_match = False
                for edge in edges:
                    source_port_id = edge['source_port_id']
                    next_node_id = edge['target_node_id']
                    main_exit_condition = node['ports'].get(source_port_id)

                    if str(main_exit_condition).strip().lower() == str(sub_end_name).strip().lower():
                        found_match = True
                        next_node = flow['nodes'][next_node_id]
                        new_path = f"{current_path}→<{sub_path_str}>.{main_exit_condition}→{next_node['type']}({next_node['name']})"
                        paths_from_here = self._find_paths_recursive(flow, next_node_id, new_path, new_visited)
                        all_paths.extend(paths_from_here)

                if not found_match:
                    all_paths.append(f"{current_path}→<{sub_path_str}>→<警告:未找到匹配出口'{sub_end_name}'>")
            return all_paths

        # --- 其他类型节点的处理逻辑 ---
        # 结束条件2：对于非结束、非子流程节点，如果没有任何出口，视为路径终点
        if not edges:
            return [current_path]

        for edge in edges:
            source_port_id = edge['source_port_id']
            next_node_id = edge['target_node_id']
            next_node = flow['nodes'][next_node_id]
            exit_condition = node['ports'].get(source_port_id)

            new_path = current_path
            if exit_condition:
                new_path += f".{exit_condition}"
            new_path += f"→{next_node['type']}({next_node['name']})"

            paths_from_here = self._find_paths_recursive(flow, next_node_id, new_path, new_visited)
            all_paths.extend(paths_from_here)

        return all_paths

    def _find_sub_flow_paths(self, flow):
        """
        辅助函数：递归查找子流程的所有路径及其结束状态。
        返回一个元组列表: [(path_string, end_node_name), ...]
        """
        if not flow['start_node_id']: return []

        start_node_id = flow['start_node_id']
        start_node = flow['nodes'][start_node_id]
        initial_path = f"{start_node['type']}({start_node['name']})"

        memo = {}

        def dfs(node_id, path, visited):
            if node_id in visited:
                return [(f"{path}→<回路至({flow['nodes'][node_id]['name']})>", "回路")]

            if node_id in memo: return memo[node_id]

            node = flow['nodes'][node_id]
            new_visited = visited.copy()
            new_visited.add(node_id)

            node_type = node.get('type')
            edges = flow['adj'].get(node_id, [])

            if node_type in ['end', 'normal_end', 'goto'] or not edges:
                return [(path, node['name'])]

            results = []
            for edge in edges:
                exit_condition = node['ports'].get(edge['source_port_id'])
                next_node = flow['nodes'][edge['target_node_id']]

                new_path = path
                if exit_condition:
                    new_path += f".{exit_condition}"
                new_path += f"→{next_node['type']}({next_node['name']})"

                paths_from_next = dfs(edge['target_node_id'], new_path, new_visited)
                results.extend(paths_from_next)

            memo[node_id] = results
            return results

        return dfs(start_node_id, initial_path, set())


# --- 执行 ---
if __name__ == "__main__":
    finder = IvrPathFinder(IVR_DEFINITIONS)
    paths = finder.generate_all_paths()

    print("--- IVR流程全路径 ---")
    if paths:
        for i, path in enumerate(paths, 1):
            print(f"{i}: {path}")
    else:
        print("未能生成任何路径。")