import random
import math


def generate_call_duration_data():
    """
    根据指定的分布规则，生成通话秒数数据。

    规则：
    1. 生成N行秒数数据。
    2. 每行秒数为对应区间的随机值。
    3. 每个秒数区间的数据行数符合对应占比。
    4. 所有行秒数总和为4小时（14400秒）左右。
    """

    # 目标总时长（秒）
    TARGET_TOTAL_SECONDS = 4 * 60 * 60  # 4小时

    # 定义秒数区间及其占比
    # 结构: {'min': 秒数下限, 'max': 秒数上限, 'percentage': 占比}
    intervals_data = [
        {'min': 1, 'max': 5, 'percentage': 0.247},
        {'min': 5, 'max': 10, 'percentage': 0.215},
        {'min': 10, 'max': 15, 'percentage': 0.114},
        {'min': 15, 'max': 20, 'percentage': 0.075},
        {'min': 20, 'max': 25, 'percentage': 0.046},
        {'min': 25, 'max': 30, 'percentage': 0.036},
        {'min': 30, 'max': 60, 'percentage': 0.119},
        {'min': 60, 'max': 120, 'percentage': 0.089},
        {'min': 120, 'max': 180, 'percentage': 0.055},
    ]

    # --- 步骤 1: 估算生成数据的总行数 N ---
    # 通过计算加权平均值来估算
    weighted_avg = sum(
        ((interval['min'] + interval['max']) / 2) * interval['percentage']
        for interval in intervals_data
    )

    # 估算总行数 N
    # 注意：提供的百分比总和为99.6%，我们基于此进行计算
    total_percentage = sum(i['percentage'] for i in intervals_data)
    estimated_total_lines = int(TARGET_TOTAL_SECONDS / (weighted_avg / total_percentage))

    print(f"信息：根据加权平均值估算，为达到约4小时总时长，需要生成约 {estimated_total_lines} 行数据。")
    print("-" * 30)

    # --- 步骤 2 & 3: 为每个区间生成随机秒数 ---
    all_seconds_data = []
    lines_distribution = {}  # 用于验证各区间行数

    for interval in intervals_data:
        # 根据总行数和占比，计算当前区间应生成的行数
        num_lines_for_interval = math.ceil(estimated_total_lines * interval['percentage'])

        lines_distribution[f"{interval['min']}-{interval['max']}"] = num_lines_for_interval

        # 为当前区间生成指定数量的随机秒数
        for _ in range(num_lines_for_interval):
            # 生成一个在 [min, max] 范围内的随机浮点数，并保留两位小数
            random_second = int(round(random.uniform(interval['min'], interval['max']), 1))
            all_seconds_data.append(random_second)

    # --- 步骤 4: 打乱数据 ---
    random.shuffle(all_seconds_data)

    # --- 步骤 5: 输出结果与验证 ---
    actual_total_lines = len(all_seconds_data)
    actual_total_seconds = sum(all_seconds_data)
    actual_total_hours = actual_total_seconds / 3600

    print("数据生成完毕！\n")
    print(f"抽样查看前20条生成的秒数数据：\n{all_seconds_data[:20]}\n")

    print("=" * 30)
    print("最终结果验证:")
    print("=" * 30)
    print(f"生成的总行数: {actual_total_lines}")
    print(f"所有秒数总和: {actual_total_seconds:.2f} 秒")
    print(f"相当于: {actual_total_hours:.2f} 小时")
    print("\n各区间的行数分布情况:")
    for interval_range, count in lines_distribution.items():
        print(f"  - 区间 {interval_range.ljust(9)}: {count} 行")
    print("=" * 30)

    print("数据明细：\n")
    print(all_seconds_data)

# --- 运行脚本 ---
if __name__ == "__main__":
    generate_call_duration_data()