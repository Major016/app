import xmind
import sys
import io

# 设置UTF-8输出
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

# 加载生成的XMind文件
xmind_file = "F:/mayongzhi/pythonProjects/alibabacloud-nls-python-sdk-dev/cases/工作台剧本推荐内容展示-测试用例_思维导图_20251121_130105.xmind"
wb = xmind.load(xmind_file)

# 获取第一个sheet
sheet = wb.getPrimarySheet()
root = sheet.getRootTopic()

print("=" * 80)
print(f"根主题: {root.getTitle()}")
print("=" * 80)

# 获取一级主题（模块）
modules = root.getSubTopics()
print(f"\n共有 {len(modules)} 个一级节点")

# 查找真正的模块节点（跳过模板警告）
actual_modules = []
for idx, module in enumerate(modules):
    module_title = module.getTitle()
    print(f"第 {idx + 1} 个一级节点: {module_title}")

    # 收集所有包含"工作台"的模块
    if "工作台" in module_title:
        actual_modules.append(module)

print(f"\n找到 {len(actual_modules)} 个实际的业务模块")

# 分析第一个实际的业务模块
if actual_modules:
    module = actual_modules[0]
    print(f"\n【分析模块】: {module.getTitle()}")

    # 获取二级主题（用例）
    cases = module.getSubTopics()
    print(f"  该模块下有 {len(cases)} 个用例")

    # 显示第一个用例的详细结构
    if cases:
        case = cases[0]
        print(f"\n  【二级节点 - 用例】: {case.getTitle()}")

        # 获取三级主题
        third_level = case.getSubTopics()
        print(f"    该用例下有 {len(third_level)} 个三级节点:")

        for i, topic in enumerate(third_level, 1):
            title = topic.getTitle()
            print(f"\n    【三级节点 {i}】: {title}")

            # 获取四级主题
            fourth_level = topic.getSubTopics()
            if fourth_level:
                print(f"      该三级节点下有 {len(fourth_level)} 个四级节点:")
                for j, sub in enumerate(fourth_level[:3], 1):  # 只显示前3个
                    print(f"        【四级节点 {j}】: {sub.getTitle()}")
                if len(fourth_level) > 3:
                    print(f"        ... 还有 {len(fourth_level) - 3} 个四级节点")

print("\n" + "=" * 80)
print("文件结构验证完成！")
print("=" * 80)
