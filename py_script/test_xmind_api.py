import xmind
import shutil
import os

# 使用已有的模板文件
template_file = "F:/mayongzhi/pythonProjects/alibabacloud-nls-python-sdk-dev/cases/思维导图用例模版.xmind"
output_path = "F:/mayongzhi/pythonProjects/alibabacloud-nls-python-sdk-dev/tests/test_output.xmind"

# 复制模板文件
shutil.copy(template_file, output_path)

# 加载复制的文件
wb = xmind.load(output_path)

# 获取第一个sheet
sheet1 = wb.getPrimarySheet()
sheet1.setTitle("测试Sheet")

# 获取根主题
root_topic = sheet1.getRootTopic()
root_topic.setTitle("中心主题")

# 添加子主题
sub_topic1 = root_topic.addSubTopic()
sub_topic1.setTitle("子主题1")

sub_topic2 = root_topic.addSubTopic()
sub_topic2.setTitle("子主题2")

# 给子主题添加更深层级的主题
sub_sub_topic1 = sub_topic1.addSubTopic()
sub_sub_topic1.setTitle("子主题1-1")

# 保存文件
xmind.save(wb, output_path)
print(f"测试XMind文件创建成功！{output_path}")
