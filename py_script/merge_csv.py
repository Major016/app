import pandas as pd
import os
from pathlib import Path

# --- 配置您的路径 ---
# 存放多个CSV文件的源目录
source_dir = 'C:\\Users\\mayongzhi\\Downloads\\csv_data'
# 合并后输出的新CSV文件名
output_filename = 'C:\\Users\\mayongzhi\\Downloads\\merged_data.csv'
# --- 配置结束 ---

# 使用 pathlib 寻找目录下所有的 .csv 文件
# Path.glob('*.csv') 会返回一个生成器，包含所有匹配的文件路径
source_path = Path(source_dir)
csv_files = list(source_path.glob('*.csv'))

# 检查是否找到了任何CSV文件
if not csv_files:
    print(f"在目录 '{source_dir}' 中没有找到任何CSV文件。")
else:
    # 创建一个空列表，用于存放每个CSV文件读取后的DataFrame
    all_dataframes = []

    # 遍历所有找到的CSV文件路径
    for file in csv_files:
        # 读取CSV文件到Pandas DataFrame
        df = pd.read_csv(file)
        # 将读取到的DataFrame添加到列表中
        all_dataframes.append(df)

    # 使用pd.concat()将列表中的所有DataFrame合并成一个
    # ignore_index=True 会重新生成一个从0开始的连续索引
    merged_df = pd.concat(all_dataframes, ignore_index=True)

    # 将合并后的DataFrame写入到一个新的CSV文件中
    # index=False 表示不将DataFrame的索引写入到CSV文件中
    merged_df.to_csv(output_filename, index=False)

    print(f"成功合并 {len(csv_files)} 个文件到 '{output_filename}'！")