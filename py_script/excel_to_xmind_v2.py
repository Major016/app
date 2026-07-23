"""
Excel测试用例转XMind思维导图工具 - V2版本
按照新的结构要求转换

结构:
- 一级节点: 模块名称
- 二级节点: 用例名称
- 三级节点: 前置条件(ps:前缀) + 测试步骤
- 四级节点: 预期结果

作者: Claude Code
创建时间: 2025-11-21
"""

import pandas as pd
import xmind
import os
import shutil
import sys
import io
from datetime import datetime


class ExcelToXMindConverterV2:
    """Excel测试用例转XMind思维导图转换器 V2"""

    def __init__(self, excel_path: str, template_path: str, output_path: str):
        """
        初始化转换器

        Args:
            excel_path: Excel文件路径
            template_path: XMind模板文件路径
            output_path: 输出文件路径
        """
        self.excel_path = excel_path
        self.template_path = template_path
        self.output_path = output_path
        self.workbook = None
        self.root_topic = None

    def read_excel(self) -> pd.DataFrame:
        """
        读取Excel文件

        Returns:
            DataFrame: Excel数据
        """
        try:
            # 读取Excel文件
            df = pd.read_excel(self.excel_path)
            print(f"✓ 成功读取Excel文件")
            print(f"  共 {len(df)} 条用例")
            print(f"  列名: {df.columns.tolist()}")

            # 验证必需的列
            required_columns = ['模块', '用例', '前置条件', '测试步骤', '预期结果']
            missing_columns = [col for col in required_columns if col not in df.columns]

            if missing_columns:
                raise ValueError(f"Excel文件缺少必需的列: {missing_columns}")

            return df
        except Exception as e:
            print(f"✗ 读取Excel文件失败: {e}")
            raise

    def create_xmind_structure(self, df: pd.DataFrame):
        """
        根据DataFrame创建XMind思维导图结构

        Args:
            df: 测试用例数据
        """
        # 检查模板文件
        if not os.path.exists(self.template_path):
            raise FileNotFoundError(f"模板文件不存在: {self.template_path}")

        # 复制模板文件到输出路径
        print(f"✓ 使用模板文件: {os.path.basename(self.template_path)}")
        shutil.copy(self.template_path, self.output_path)

        # 加载XMind文件
        self.workbook = xmind.load(self.output_path)

        # 获取工作簿
        sheet = self.workbook.getPrimarySheet()
        sheet.setTitle("测试用例")

        # 获取根主题（保持不变）
        self.root_topic = sheet.getRootTopic()
        # 不修改根主题标题，保持模板原样

        # 按模块分组处理用例
        modules = df.groupby('模块')
        print(f"✓ 找到 {len(modules)} 个模块")

        for module_name, module_cases in modules:
            # 创建一级节点：模块名称
            module_topic = self.root_topic.addSubTopic()
            module_topic.setTitle(str(module_name))

            # 处理该模块下的每个用例
            for _, case in module_cases.iterrows():
                self._add_case_to_module(module_topic, case)

            print(f"  - {module_name}: {len(module_cases)} 个用例")

    def _add_case_to_module(self, module_topic, case):
        """
        将单个测试用例添加到模块节点下

        Args:
            module_topic: 模块主题节点
            case: 测试用例数据（Series）
        """
        # 创建二级节点：用例名称
        case_topic = module_topic.addSubTopic()
        case_title = str(case.get('用例', '未命名用例'))
        case_topic.setTitle(case_title)

        # 创建三级节点1："前置条件"（添加ps:前缀）
        precondition_topic = case_topic.addSubTopic()

        precondition_content = str(case.get('前置条件', ''))
        if pd.notna(precondition_content) and precondition_content.strip() and precondition_content != 'nan':
            # 添加ps:前缀
            precondition_text = f"ps：{precondition_content}"
            precondition_topic.setTitle(precondition_text)
        else:
            precondition_topic.setTitle("ps：无")

        # 创建三级节点2："测试步骤"
        steps_topic = case_topic.addSubTopic()

        steps_content = str(case.get('测试步骤', ''))
        if pd.notna(steps_content) and steps_content.strip() and steps_content != 'nan':
            steps_topic.setTitle(steps_content)
        else:
            steps_topic.setTitle("无")

        # 在测试步骤下创建四级节点："预期结果"
        expected_topic = steps_topic.addSubTopic()

        expected_content = str(case.get('预期结果', ''))
        if pd.notna(expected_content) and expected_content.strip() and expected_content != 'nan':
            expected_topic.setTitle(expected_content)
        else:
            expected_topic.setTitle("无")

    def save_xmind(self):
        """保存XMind文件"""
        if not self.workbook:
            raise ValueError("XMind工作簿未创建")

        # 保存文件
        try:
            xmind.save(self.workbook, self.output_path)

            # 验证文件是否存在
            if os.path.exists(self.output_path):
                file_size = os.path.getsize(self.output_path)
                print(f"✓ XMind文件已保存: {os.path.basename(self.output_path)}")
                print(f"  完整路径: {self.output_path}")
                print(f"  文件大小: {file_size} 字节")
            else:
                raise Exception("文件保存失败：文件未创建")
        except Exception as e:
            print(f"✗ 保存文件时出错: {e}")
            raise

    def convert(self):
        """执行完整的转换流程"""
        print("=" * 80)
        print("Excel测试用例 → XMind思维导图 转换工具 V2")
        print("=" * 80)

        # 读取Excel
        df = self.read_excel()

        # 创建XMind结构
        print("\n创建XMind思维导图结构...")
        self.create_xmind_structure(df)

        # 保存文件
        print("\n保存XMind文件...")
        self.save_xmind()

        print("=" * 80)
        print("✓ 转换完成！")
        print("=" * 80)


def main():
    """主函数"""
    # 设置标准输出为UTF-8编码
    try:
        sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    except:
        pass

    try:
        # 文件路径（按照要求固定）
        excel_file = "F:/mayongzhi/pythonProjects/alibabacloud-nls-python-sdk-dev/cases/工作台剧本推荐内容展示-测试用例.xlsx"
        template_file = "F:/mayongzhi/pythonProjects/alibabacloud-nls-python-sdk-dev/cases/思维导图用例模版_最简.xmind"
        output_file = "/cases/工作台剧本推荐内容展示-测试用例2.xmind"

        # 检查文件是否存在
        if not os.path.exists(excel_file):
            print(f"✗ 错误：Excel文件不存在 - {excel_file}")
            return

        if not os.path.exists(template_file):
            print(f"✗ 错误：模板文件不存在 - {template_file}")
            return

        # 创建转换器并执行转换
        converter = ExcelToXMindConverterV2(excel_file, template_file, output_file)
        converter.convert()

        print(f"\n✓ 成功！思维导图已生成")
        print(f"\n可以使用XMind打开查看: {output_file}")

    except Exception as e:
        print(f"\n✗ 转换失败: {e}")
        import traceback
        traceback.print_exc()


if __name__ == "__main__":
    main()
