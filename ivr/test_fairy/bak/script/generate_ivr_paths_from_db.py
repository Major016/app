import json
from sqlalchemy import create_engine, text

# 导入您提供的路径生成器类和用例生成器类
from ivr_flow_path_generator import IvrPathFinder
from ivr_test_case_generator import TestCaseGenerator

# ==============================================================================
# 1. 配置信息
# ==============================================================================

# IVR流程图MySQL数据库配置
DB_HOST = 'cjjcommon.db.ali-bj-sit01.shuheo.net'
DB_USER = 'test'
DB_PASSWORD = 'test'
DB_PORT = 3306
DB_NAME = 'callcenterivr'

# 当前要分析的IVR主流程信息
MAIN_FLOW_KEY = 'F-CS-2445180247147053057'
MAIN_FLOW_VERSION = 66

# 构建数据库连接字符串
# 我们使用 pymysql 作为驱动
DATABASE_URL = f"mysql+pymysql://{DB_USER}:{DB_PASSWORD}@{DB_HOST}:{DB_PORT}/{DB_NAME}"


# ==============================================================================
# 2. 数据库交互与数据获取
# ==============================================================================

class IvrFlowDataFetcher:
    def __init__(self, db_url):
        """初始化，创建数据库引擎。"""
        try:
            self.engine = create_engine(db_url)
            print("数据库连接引擎创建成功。")
        except Exception as e:
            print(f"数据库连接失败: {e}")
            self.engine = None

    def get_main_flow_raw_info(self, flow_key, version):
        """获取指定版本的主流程 raw_info。"""
        if not self.engine:
            return None

        query = text("""
                     SELECT raw_info, flow_version_key
                     FROM ivr_flow_version
                     WHERE flow_key = :flow_key
                       AND version = :version
                       AND status = 'RUNNING'
                       AND deleted_flag = 0
                     """)

        with self.engine.connect() as connection:
            result = connection.execute(query, {"flow_key": flow_key, "version": version}).fetchone()

        if result:
            print(f"成功获取主流程 '{flow_key}' v{version} 的 raw_info。")
            # result[0] is raw_info, result[1] is flow_version_key
            return result[0], result[1]
        else:
            print(f"错误: 未能找到主流程 '{flow_key}' v{version} 的可用版本。")
            return None, None

    def extract_sub_flow_keys(self, raw_info_json):
        """从主流程的 raw_info 中解析出所有子流程的 functionObj (即 sub_flow_key)。"""
        if not raw_info_json:
            return []

        try:
            data = json.loads(raw_info_json)
            sub_flow_keys = []
            for node in data.get('nodes', []):
                node_data = node.get('data', {})
                if node_data.get('moduleType') == 'sub_flow':
                    sub_flow_key = node_data.get('functionObj')
                    if sub_flow_key:
                        sub_flow_keys.append(sub_flow_key)

            unique_keys = list(set(sub_flow_keys))
            print(f"从主流程中解析出 {len(unique_keys)} 个唯一的子流程: {unique_keys}")
            return unique_keys
        except json.JSONDecodeError:
            print("错误: 解析主流程 raw_info JSON 失败。")
            return []

    def get_sub_flows_definitions(self, sub_flow_key_list):
        """根据子流程key列表，获取它们最新的可用版本的 raw_info。"""
        if not self.engine or not sub_flow_key_list:
            return {}

        # 1. 先从 ivr_flows 表获取每个子流程的 last_version
        flow_versions = {}
        query_flows = text("SELECT flow_key, last_version FROM ivr_flows WHERE flow_key IN :flow_keys")

        with self.engine.connect() as connection:
            results = connection.execute(query_flows, {"flow_keys": tuple(sub_flow_key_list)}).fetchall()
            for row in results:
                flow_versions[row[0]] = row[1]

        print(f"获取到子流程的最新版本信息: {flow_versions}")

        # 2. 再根据 flow_key 和 version 去 ivr_flow_version 表查询 raw_info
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
                    print(f"  - 成功获取子流程 '{key}' v{version} 的 raw_info。")
                else:
                    print(f"  - 警告: 未能找到子流程 '{key}' v{version} 的可用版本，已跳过。")

        return sub_flow_definitions


# ==============================================================================
# 3. 主执行逻辑
# ==============================================================================

def main():
    """主函数，协调整个流程。"""
    print("--- 开始从数据库生成IVR流程路径 ---")

    # 1. 初始化数据库抓取器
    fetcher = IvrFlowDataFetcher(DATABASE_URL)
    if not fetcher.engine:
        return

    # 2. 获取主流程定义
    main_raw_info, main_flow_version_key = fetcher.get_main_flow_raw_info(MAIN_FLOW_KEY, MAIN_FLOW_VERSION)
    if not main_raw_info:
        return

    # 3. 解析出子流程的Keys
    sub_flow_keys = fetcher.extract_sub_flow_keys(main_raw_info)

    # 4. 获取所有子流程的定义
    sub_flow_definitions = fetcher.get_sub_flows_definitions(sub_flow_keys)

    # 5. 构造最终的IVR定义字典，用于传递给路径生成器
    #    主流程的 key 是固定的 "main_flow"
    #    子流程的 key 是它们的 functionObj/flow_key
    ivr_definitions = {
        "main_flow": main_raw_info,
        **sub_flow_definitions
    }

    # print(f"===请求参数: \n{ivr_definitions}")
    # 检查是否有遗漏的子流程定义
    for key in sub_flow_keys:
        if key not in ivr_definitions:
            print(f"严重警告: 子流程 '{key}' 在主流程中被引用，但未能从数据库中获取其有效的流程定义！")

    print("\n--- 准备调用路径生成器 ---")

    # 6. 创建路径生成器实例并生成所有路径
    try:
        path_finder = IvrPathFinder(ivr_definitions)
        all_paths = path_finder.generate_all_paths()

        print("\n--- IVR流程全路径 ---")
        if all_paths:
            for i, path in enumerate(all_paths, 1):
                print(f"{i}: {path}")
        else:
            print("未能生成任何路径。请检查流程图逻辑是否完整（例如，是否存在未连接到结束节点的路径）。")
    except Exception as e:
        print(f"\n在生成路径时发生错误: {e}")
        print("请检查从数据库获取的 raw_info JSON 格式是否与 ivr_flow_path_generator.py 脚本期望的格式一致。")

    # 生成用例
    try:
        path_finder = IvrPathFinder(ivr_definitions)
        # generate_all_paths 现在返回一个字典列表
        path_results = path_finder.generate_all_paths()

        print("\n--- IVR流程全路径 (包含播报内容) ---")
        if path_results:
            # --- 【新增】调用测试用例生成器 ---
            print("\n--- 开始生成测试用例 ---")
            case_generator = TestCaseGenerator(path_results)
            generated_test_cases = case_generator.generate_test_cases()

            print("\n--- 测试用例生成完毕 ---\n")
            print(generated_test_cases)

            # 在这里，您可以选择将 generated_test_cases 存入数据库或写入文件
            # 下面是打印输出的示例
            print(f"\n--- 成功生成 {len(generated_test_cases)} 个测试用例 ---")
            for i, test_case in enumerate(generated_test_cases, 1):
                print(f"\n--- 用例 {i} ---")
                print(f"用例名称: {test_case['name']}")
                print(f"用例描述: {test_case['description']}")
                print("测试步骤:")
                # 使用json.dumps可以更美观地打印步骤
                for step in test_case['steps']:
                    print(f"  {json.dumps(step, ensure_ascii=False)}")
        else:
            print("未能生成任何路径。")
    except Exception as e:
        print(f"\n在生成路径或用例时发生错误: {e}")


if __name__ == "__main__":
    main()