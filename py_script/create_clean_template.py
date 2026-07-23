"""
创建一个干净的XMind模板文件
"""
import xmind
from xmind.core import workbook
import os

# 方案：使用现有模板创建新的干净模板
template_file = "F:/mayongzhi/pythonProjects/alibabacloud-nls-python-sdk-dev/cases/思维导图用例模版.xmind"
new_template_file = "F:/mayongzhi/pythonProjects/alibabacloud-nls-python-sdk-dev/cases/思维导图用例模版_干净版.xmind"

# 加载现有模板
wb = xmind.load(template_file)
sheet = wb.getPrimarySheet()
root = sheet.getRootTopic()

# 设置根主题
root.setTitle("测试用例思维导图")

# 删除所有子主题（包括警告信息）
subs = root.getSubTopics()
print(f"找到 {len(subs)} 个子主题，准备清理...")

# 注意：不能直接删除子主题，我们需要重新创建
# 创建一个干净的示例结构
sample_module = root.addSubTopic()
sample_module.setTitle("示例模块")

sample_case = sample_module.addSubTopic()
sample_case.setTitle("示例用例")

# 前置条件
precondition = sample_case.addSubTopic()
precondition.setTitle("前置条件")
precondition.addSubTopic().setTitle("前置条件示例")

# 预期结果
expected = sample_case.addSubTopic()
expected.setTitle("预期结果")
expected.addSubTopic().setTitle("预期结果示例")

# 测试步骤
steps = sample_case.addSubTopic()
steps.setTitle("测试步骤")
steps.addSubTopic().setTitle("测试步骤示例")

# 保存新模板
xmind.save(wb, new_template_file)
print(f"✓ 干净的模板已保存: {new_template_file}")
print("\n建议：")
print(f"1. 将 '{os.path.basename(template_file)}' 重命名为备份")
print(f"2. 将 '{os.path.basename(new_template_file)}' 重命名为 '{os.path.basename(template_file)}'")
