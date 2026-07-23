import pandas as pd
import sys
import io

# 设置标准输出为UTF-8编码
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

excel_file = "F:/mayongzhi/pythonProjects/alibabacloud-nls-python-sdk-dev/cases/工作台剧本推荐内容展示-测试用例.xlsx"
df = pd.read_excel(excel_file)

print("列名:", df.columns.tolist())
print("\n数据形状:", df.shape)
print("\n前5行数据:")
for idx, row in df.head(5).iterrows():
    print(f"\n第{idx+1}条用例:")
    for col in df.columns:
        print(f"  {col}: {row[col]}")
