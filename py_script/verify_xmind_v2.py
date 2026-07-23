"""
验证生成的XMind文件结构
"""
import xmind
import sys
import io

# 设置UTF-8输出
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

# 加载生成的XMind文件
xmind_file = "/cases/工作台剧本推荐内容展示-测试用例2.xmind"
wb = xmind.load(xmind_file)

# 获取sheet
sheet = wb.getPrimarySheet()
root = sheet.getRootTopic()

print("=" * 80)
print(f"根主题: {root.getTitle()}")
print("=" * 80)

# 获取一级节点（模块）
modules = root.getSubTopics()
print(f"\n共有 {len(modules)} 个一级节点")

# 分析第一个模块
for idx, module in enumerate(modules):
    module_title = module.getTitle()
    print(f"\n【一级节点 {idx + 1}】模块名称: {module_title}")

    # 如果是业务模块
    if "工作台" in module_title:
        # 获取二级节点（用例）
        cases = module.getSubTopics()
        print(f"  该模块下有 {len(cases)} 个用例（二级节点）")

        # 分析第一个用例
        if cases:
            case = cases[0]
            print(f"\n  【二级节点】用例名称: {case.getTitle()}")

            # 获取三级节点
            third_level = case.getSubTopics()
            print(f"\n  三级节点数: {len(third_level)}")

            for i, topic in enumerate(third_level, 1):
                title = topic.getTitle()
                # 只显示前50个字符
                display_title = title[:50] + "..." if len(title) > 50 else title
                print(f"\n    【三级节点 {i}】: {display_title}")

                # 获取四级节点
                fourth_level = topic.getSubTopics()
                if fourth_level:
                    print(f"      该节点下有 {len(fourth_level)} 个四级节点:")
                    for j, sub in enumerate(fourth_level, 1):
                        sub_title = sub.getTitle()
                        display_sub = sub_title[:50] + "..." if len(sub_title) > 50 else sub_title
                        print(f"        【四级节点 {j}】: {display_sub}")

        # 只分析第一个业务模块
        break

print("\n" + "=" * 80)
print("结构验证完成！")
print("=" * 80)

# 详细验证结构
print("\n" + "=" * 80)
print("结构要求验证：")
print("=" * 80)

module = None
for m in modules:
    if "工作台" in m.getTitle():
        module = m
        break

if module:
    cases = module.getSubTopics()
    if cases:
        case = cases[0]
        thirds = case.getSubTopics()

        print(f"\n✓ 一级节点（模块名称）: {module.getTitle()}")
        print(f"✓ 二级节点（用例名称）: {case.getTitle()}")

        if len(thirds) >= 1:
            precondition = thirds[0]
            print(f"\n✓ 三级节点1（前置条件）:")
            print(f"   标题: {precondition.getTitle()[:100]}")
            if precondition.getTitle().startswith("ps："):
                print("   ✓ 包含 ps: 前缀")
            else:
                print("   ✗ 缺少 ps: 前缀")

        if len(thirds) >= 2:
            steps = thirds[1]
            print(f"\n✓ 三级节点2（测试步骤）:")
            print(f"   标题: {steps.getTitle()[:100]}")

            # 检查四级节点
            fourths = steps.getSubTopics()
            if fourths:
                expected = fourths[0]
                print(f"\n✓ 四级节点（预期结果）:")
                print(f"   标题: {expected.getTitle()[:100]}")
            else:
                print("\n✗ 缺少四级节点（预期结果）")

print("\n" + "=" * 80)
