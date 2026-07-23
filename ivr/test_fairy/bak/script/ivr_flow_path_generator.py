import json
import re  # 引入正则表达式模块


class IvrPathFinder:
    def __init__(self, definitions):
        self.flows = {}
        self.TTS_NODE_TYPES = {'playback', 'collect_digits', 'transfer'}

        for key, json_str in definitions.items():
            if json_str and isinstance(json_str, str):
                try:
                    self.flows[key] = self._parse_flow(json_str)
                except (json.JSONDecodeError, KeyError) as e:
                    print(f"  - 错误: 解析流程 '{key}' 时失败: {e}。请检查JSON结构。")
            else:
                print(f"  - 警告: 流程 '{key}' 的定义为空或格式不正确，已跳过。")

    def _parse_flow(self, json_str):
        # 这个函数保持不变
        data = json.loads(json_str)
        nodes = {}
        for node in data.get('nodes', []):
            node_id = node['id']
            node_data = node.get('data', {})
            name = (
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
                'functionObj': node_data.get('functionObj'),
                'data': node_data,
                'ports': ports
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
                continue
        start_node_id = next((nid for nid, n in nodes.items() if n['type'] == 'start'), None)
        return {"nodes": nodes, "adj": adj, "start_node_id": start_node_id}

    # --- 【新增】生成概要路径的辅助函数 ---
    def _generate_summary_path(self, full_path_str: str) -> str:
        """
        根据一条完整的路径字符串，生成其概要路径。
        规则：遍历路径中的所有branch节点，截取出口内容，并通过“→”连接。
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

    def generate_all_paths(self):
        """
        [新] 生成主流程的所有路径，并返回一个结果列表，每个结果包含
        完整路径、播报内容列表和概要路径。
        返回格式: [{"path": "...", "tts_contexts": [...], "summary_path": "..."}, ...]
        """
        if "main_flow" not in self.flows or not self.flows["main_flow"]["start_node_id"]:
            return [
                {"path": "错误: 未找到'main_flow'或主流程中缺少'start'节点。", "tts_contexts": [], "summary_path": ""}]

        main_flow = self.flows["main_flow"]
        start_node_id = main_flow['start_node_id']
        start_node = main_flow['nodes'][start_node_id]

        initial_path = f"{start_node['type']}({start_node['name']})"
        initial_tts_list = []
        if start_node['type'] in self.TTS_NODE_TYPES:
            tts = start_node.get('data', {}).get('ttsContext')
            if not tts: tts = start_node.get('data', {}).get('voiceAddress')
            if tts:  # 只有当tts不为空时才添加
                initial_tts_list.append(tts)

        # 1. 首先，生成包含完整路径和TTS列表的原始结果
        raw_path_results = self._find_paths_recursive(main_flow, start_node_id, initial_path, initial_tts_list, set())

        # 2. 然后，遍历原始结果，为每一个结果追加概要路径
        final_results = []
        for path_str, tts_list in raw_path_results:
            summary_path = self._generate_summary_path(path_str)
            final_results.append({
                "path": path_str,
                "tts_contexts": tts_list,
                "summary_path": summary_path
            })

        return final_results

    def _find_paths_recursive(self, flow, current_node_id, current_path, current_tts, visited_nodes):
        # 这个函数保持不变，它的职责仍然是返回 (path_str, tts_list)
        node = flow['nodes'].get(current_node_id)
        if not node: return []

        if current_node_id in visited_nodes:
            return [(f"{current_path}→<回路至({node.get('name', '')})>", current_tts)]

        new_visited = visited_nodes.copy()
        new_visited.add(current_node_id)

        node_type = node.get('type')
        edges = flow['adj'].get(current_node_id, [])

        if node_type in ['end', 'normal_end', 'goto']:
            return [(current_path, current_tts)]

        all_paths_results = []

        if node_type == 'sub_flow':
            sub_flow_id = node.get('functionObj')
            if not sub_flow_id or sub_flow_id not in self.flows or not self.flows[sub_flow_id]['start_node_id']:
                return [(f"{current_path}→<错误:子流程'{sub_flow_id}'不存在或无效>", current_tts)]

            sub_flow_data = self.flows[sub_flow_id]
            sub_results = self._find_sub_flow_paths(sub_flow_data)

            if not sub_results:
                return [(f"{current_path}→<{node['name']}>→<警告:子流程'{sub_flow_id}'内部无有效路径>", current_tts)]

            if not edges:
                for sub_path_str, sub_tts_list, _ in sub_results:
                    new_path = f"{current_path}→<{sub_path_str}>"
                    new_tts = current_tts + sub_tts_list
                    all_paths_results.append((new_path, new_tts))
                return all_paths_results

            for sub_path_str, sub_tts_list, sub_end_name in sub_results:
                found_match = False
                for edge in edges:
                    source_port_id = edge['source_port_id']
                    next_node_id = edge['target_node_id']
                    main_exit_condition = node['ports'].get(source_port_id)

                    if str(main_exit_condition).strip().lower() == str(sub_end_name).strip().lower():
                        found_match = True
                        next_node = flow['nodes'][next_node_id]
                        new_path = f"{current_path}→<{sub_path_str}>.{main_exit_condition}→{next_node['type']}({next_node['name']})"
                        new_tts = current_tts + sub_tts_list
                        if next_node['type'] in self.TTS_NODE_TYPES:
                            tts = next_node.get('data', {}).get('ttsContext')
                            if not tts: tts = next_node.get('data', {}).get('voiceAddress')
                            if tts: new_tts.append(tts)
                        paths_from_here = self._find_paths_recursive(flow, next_node_id, new_path, new_tts, new_visited)
                        all_paths_results.extend(paths_from_here)

                if not found_match:
                    new_path = f"{current_path}→<{sub_path_str}>→<警告:未找到匹配出口'{sub_end_name}'>"
                    new_tts = current_tts + sub_tts_list
                    all_paths_results.append((new_path, new_tts))
            return all_paths_results

        if not edges:
            return [(current_path, current_tts)]

        for edge in edges:
            source_port_id = edge['source_port_id']
            next_node_id = edge['target_node_id']
            next_node = flow['nodes'][next_node_id]
            exit_condition = node['ports'].get(source_port_id)

            new_path = current_path
            if exit_condition:
                new_path += f".{exit_condition}"
            new_path += f"→{next_node['type']}({next_node['name']})"

            new_tts = list(current_tts)
            if next_node['type'] in self.TTS_NODE_TYPES:
                tts = next_node.get('data', {}).get('ttsContext')
                if not tts: tts = next_node.get('data', {}).get('voiceAddress')
                if tts: new_tts.append(tts)

            paths_from_here = self._find_paths_recursive(flow, next_node_id, new_path, new_tts, new_visited)
            all_paths_results.extend(paths_from_here)

        return all_paths_results

    def _find_sub_flow_paths(self, flow):
        # 这个函数保持不变
        if not flow['start_node_id']: return []
        start_node_id = flow['start_node_id']
        start_node = flow['nodes'][start_node_id]
        initial_path = f"{start_node['type']}({start_node['name']})"
        initial_tts = []
        if start_node['type'] in self.TTS_NODE_TYPES:
            tts = start_node.get('data', {}).get('ttsContext')
            if not tts: tts = start_node.get('data', {}).get('voiceAddress')
            if tts: initial_tts.append(tts)
        memo = {}

        def dfs(node_id, path, tts_list, visited):
            if node_id in visited:
                return [(f"{path}→<回路至({flow['nodes'][node_id]['name']})>", tts_list, "回路")]
            if node_id in memo: return memo[node_id]
            node = flow['nodes'][node_id]
            new_visited = visited.copy()
            new_visited.add(node_id)
            node_type = node.get('type')
            edges = flow['adj'].get(node_id, [])
            if node_type in ['end', 'normal_end', 'goto'] or not edges:
                return [(path, tts_list, node['name'])]
            results = []
            for edge in edges:
                exit_condition = node['ports'].get(edge['source_port_id'])
                next_node = flow['nodes'][edge['target_node_id']]
                new_path = path
                if exit_condition:
                    new_path += f".{exit_condition}"
                new_path += f"→{next_node['type']}({next_node['name']})"
                new_tts = list(tts_list)
                if next_node['type'] in self.TTS_NODE_TYPES:
                    tts = next_node.get('data', {}).get('ttsContext')
                    if not tts: tts = next_node.get('data', {}).get('voiceAddress')
                    if tts: new_tts.append(tts)
                paths_from_next = dfs(edge['target_node_id'], new_path, new_tts, new_visited)
                results.extend(paths_from_next)
            memo[node_id] = results
            return results

        return dfs(start_node_id, initial_path, initial_tts, set())


# --- 执行 ---
if __name__ == "__main__":
    # 您的主脚本（generate_ivr_paths_from_db.py）的 main 函数需要做如下调整

    # ... (数据库连接和数据获取部分保持不变) ...

    # try:
    #     path_finder = IvrPathFinder(ivr_definitions)
    #     # 【新】接收新的返回格式
    #     final_results = path_finder.generate_all_paths()

    #     print("\n--- IVR流程全路径 (包含概要路径和播报内容) ---")
    #     if final_results:
    #         for i, result in enumerate(final_results, 1):
    #             print(f"路径 {i}: {result['path']}")
    #             print(f"  概要: {result['summary_path']}")
    #             print(f"  播报内容: {result['tts_contexts']}")
    #             print("-" * 20)
    #     else:
    #         print("未能生成任何路径。")
    # except Exception as e:
    #     # ...
    pass