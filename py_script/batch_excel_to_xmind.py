"""
批量Excel测试用例转XMind思维导图工具

功能：批量转换指定目录下的所有Excel测试用例文件

使用方法：
1. python batch_excel_to_xmind.py <目录路径>
2. python batch_excel_to_xmind.py  # 默认转换当前目录

作者: Claude Code
创建时间: 2025-11-21
"""

import os
import sys
import io
from excel_to_xmind import ExcelToXMindConverter


def find_excel_files(directory: str) -> list:
    """
    在指定目录查找所有Excel文件

    Args:
        directory: 要搜索的目录路径

    Returns:
        list: Excel文件路径列表
    """
    excel_files = []
    for root, dirs, files in os.walk(directory):
        for file in files:
            if file.endswith(('.xlsx', '.xls')) and not file.startswith('~'):
                excel_files.append(os.path.join(root, file))

    return excel_files


def batch_convert(directory: str = "."):
    """
    批量转换目录下的所有Excel文件

    Args:
        directory: 要处理的目录路径
    """
    # 设置UTF-8输出
    try:
        sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    except:
        pass

    print("=" * 80)
    print("批量Excel测试用例 → XMind思维导图 转换工具")
    print("=" * 80)

    # 查找Excel文件
    print(f"\n正在搜索目录: {os.path.abspath(directory)}")
    excel_files = find_excel_files(directory)

    if not excel_files:
        print("\n✗ 未找到Excel文件")
        return

    print(f"\n找到 {len(excel_files)} 个Excel文件:")
    for i, file in enumerate(excel_files, 1):
        print(f"  {i}. {os.path.basename(file)}")

    # 询问是否继续
    print("\n是否开始转换？(y/n)")
    choice = input("> ").strip().lower()

    if choice != 'y':
        print("已取消")
        return

    # 批量转换
    success_count = 0
    failed_files = []

    print("\n" + "=" * 80)
    print("开始批量转换...")
    print("=" * 80)

    for i, excel_file in enumerate(excel_files, 1):
        print(f"\n[{i}/{len(excel_files)}] 正在转换: {os.path.basename(excel_file)}")
        print("-" * 80)

        try:
            converter = ExcelToXMindConverter(excel_file)
            output_file = converter.convert()
            success_count += 1
        except Exception as e:
            print(f"✗ 转换失败: {e}")
            failed_files.append((excel_file, str(e)))

    # 输出统计信息
    print("\n" + "=" * 80)
    print("批量转换完成！")
    print("=" * 80)
    print(f"\n成功: {success_count} 个文件")
    print(f"失败: {len(failed_files)} 个文件")

    if failed_files:
        print("\n失败的文件:")
        for file, error in failed_files:
            print(f"  ✗ {os.path.basename(file)}")
            print(f"    原因: {error}")


def main():
    """主函数"""
    # 获取目录路径
    if len(sys.argv) > 1:
        directory = sys.argv[1]
    else:
        print("请输入要转换的目录路径（默认为当前目录）:")
        directory = input("> ").strip() or "."

    # 检查目录是否存在
    if not os.path.isdir(directory):
        print(f"✗ 错误：目录不存在 - {directory}")
        return

    # 执行批量转换
    batch_convert(directory)

    input("\n按回车键退出...")


if __name__ == "__main__":
    main()
