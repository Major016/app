"""
Excel测试用例转XMind思维导图工具 - 通用版
可以转换任意符合格式的Excel测试用例文件

使用方法:
1. 直接运行脚本，会提示选择Excel文件
2. 或者使用命令行参数: python excel_to_xmind.py <excel文件路径>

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


class ExcelToXMindConverter:
    """Excel测试用例转XMind思维导图转换器"""

    def __init__(self, excel_path: str, template_path: str = None):
        """
        初始化转换器

        Args:
            excel_path: Excel文件路径
            template_path: XMind模板文件路径，如果为None则自动寻找
        """
        self.excel_path = excel_path
        self.template_path = template_path or self._find_template()
        self.workbook = None
        self.root_topic = None
        self.temp_output_path = None

    def _find_template(self) -> str:
        """
        自动查找XMind模板文件

        Returns:
            str: 模板文件路径
        """
        # 优先在Excel文件同目录查找
        same_dir_template = os.path.join(
            os.path.dirname(self.excel_path),
            "思维导图用例模版.xmind"
        )
        if os.path.exists(same_dir_template):
            return same_dir_template

        # 在当前脚本目录查找
        script_dir_template = os.path.join(
            os.path.dirname(__file__),
            "思维导图用例模版.xmind"
        )
        if os.path.exists(script_dir_template):
            return script_dir_template

        # 在上级目录的cases文件夹查找
        cases_template = os.path.join(
            os.path.dirname(os.path.dirname(__file__)),
            "cases",
            "思维导图用例模版.xmind"
        )
        if os.path.exists(cases_template):
            return cases_template

        return None

    def read_excel(self) -> pd.DataFrame:
        """
        读取Excel文件

        Returns:
            DataFrame: Excel数据
        """
        try:
            # 读取Excel文件
            df = pd.read_excel(self.excel_path)
            print(f"✓ 成功读取Excel文件: {os.path.basename(self.excel_path)}")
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

    def create_xmind_structure(self, df: pd.DataFrame) -> xmind.load:
        """
        根据DataFrame创建XMind思维导图结构

        Args:
            df: 测试用例数据

        Returns:
            xmind.load: XMind工作簿对象
        """
        # 生成临时输出文件名
        base_name = os.path.splitext(os.path.basename(self.excel_path))[0]
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
        output_dir = os.path.dirname(self.excel_path) or "."
        self.temp_output_path = os.path.join(
            output_dir,
            f"{base_name}_思维导图_{timestamp}.xmind"
        )

        # 如果有模板文件，复制模板；否则创建基本结构
        if self.template_path and os.path.exists(self.template_path):
            print(f"✓ 使用模板文件: {os.path.basename(self.template_path)}")
            shutil.copy(self.template_path, self.temp_output_path)
            self.workbook = xmind.load(self.temp_output_path)
        else:
            raise FileNotFoundError(
                "未找到XMind模板文件！\n"
                "请将 '思维导图用例模版.xmind' 放置在以下任一位置:\n"
                f"  1. Excel文件所在目录: {os.path.dirname(self.excel_path)}\n"
                f"  2. 脚本所在目录: {os.path.dirname(__file__)}\n"
                f"  3. cases目录: {os.path.join(os.path.dirname(os.path.dirname(__file__)), 'cases')}"
            )

        # 获取工作簿
        sheet = self.workbook.getPrimarySheet()
        sheet.setTitle("测试用例")

        # 获取根主题
        self.root_topic = sheet.getRootTopic()
        self.root_topic.setTitle("测试用例思维导图")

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

        return self.workbook

    def _add_case_to_module(self, module_topic, case):
        """
        将单个测试用例添加到模块节点下

        Args:
            module_topic: 模块主题节点
            case: 测试用例数据（Series）
        """
        # 创建二级节点：用例标题（使用"用例"列）
        case_topic = module_topic.addSubTopic()
        case_title = str(case.get('用例', '未命名用例'))
        case_topic.setTitle(case_title)

        # 创建三级节点："前置条件"
        precondition_topic = case_topic.addSubTopic()
        precondition_topic.setTitle("前置条件")

        # 创建四级节点：具体前置条件内容（按行分割）
        precondition_content = str(case.get('前置条件', ''))
        if pd.notna(precondition_content) and precondition_content.strip() and precondition_content != 'nan':
            # 按换行符分割前置条件
            precondition_lines = [line.strip() for line in precondition_content.split('\n') if line.strip()]
            for line in precondition_lines:
                precondition_detail = precondition_topic.addSubTopic()
                precondition_detail.setTitle(line)

        # 创建三级节点："预期结果"（位于测试步骤上方）
        expected_topic = case_topic.addSubTopic()
        expected_topic.setTitle("预期结果")

        # 创建四级节点:期结果内容（按行分割）
        expected_content = str(case.get('预期结果', ''))
        if pd.notna(expected_content) and expected_content.strip() and expected_content != 'nan':
            # 按换行符分割预期结果
            expected_lines = [line.strip() for line in expected_content.split('\n') if line.strip()]
            for line in expected_lines:
                expected_detail = expected_topic.addSubTopic()
                expected_detail.setTitle(line)

        # 创建三级节点："测试步骤"
        steps_topic = case_topic.addSubTopic()
        steps_topic.setTitle("测试步骤")

        # 创建四级节点：具体测试步骤（按行分割）
        steps_content = str(case.get('测试步骤', ''))
        if pd.notna(steps_content) and steps_content.strip() and steps_content != 'nan':
            # 按换行符分割测试步骤
            step_lines = [line.strip() for line in steps_content.split('\n') if line.strip()]
            for line in step_lines:
                step_detail = steps_topic.addSubTopic()
                step_detail.setTitle(line)

    def save_xmind(self, output_path: str = None):
        """
        保存XMind文件

        Args:
            output_path: 输出文件路径，如果为None则使用临时路径
        """
        if not self.workbook:
            raise ValueError("XMind工作簿未创建，请先调用create_xmind_structure方法")

        # 使用临时输出路径或指定路径
        final_output = output_path or self.temp_output_path

        # 保存文件
        xmind.save(self.workbook, final_output)
        print(f"✓ XMind文件已保存: {os.path.basename(final_output)}")
        print(f"  完整路径: {final_output}")
        return final_output

    def convert(self, output_path: str = None) -> str:
        """
        执行完整的转换流程

        Args:
            output_path: 输出文件路径

        Returns:
            str: 输出文件路径
        """
        print("=" * 80)
        print("Excel测试用例 → XMind思维导图 转换工具")
        print("=" * 80)

        # 读取Excel
        df = self.read_excel()

        # 创建XMind结构
        print("\n创建XMind思维导图结构...")
        self.create_xmind_structure(df)

        # 保存文件
        print("\n保存XMind文件...")
        output_path = self.save_xmind(output_path)

        print("=" * 80)
        print("✓ 转换完成！")
        print("=" * 80)

        return output_path


def select_excel_file():
    """
    让用户选择Excel文件（简单的命令行方式）

    Returns:
        str: 选择的文件路径
    """
    print("请输入Excel测试用例文件的路径:")
    print("（可以直接拖拽文件到命令行窗口）")
    file_path = input("> ").strip().strip('"').strip("'")

    if not os.path.exists(file_path):
        raise FileNotFoundError(f"文件不存在: {file_path}")

    if not file_path.endswith(('.xlsx', '.xls')):
        raise ValueError("请选择Excel文件（.xlsx 或 .xls）")

    return file_path


def main():
    """主函数"""
    # 设置标准输出为UTF-8编码（解决Windows控制台中文显示问题）
    try:
        sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    except:
        pass

    try:
        # 获取Excel文件路径
        if len(sys.argv) > 1:
            # 从命令行参数获取
            excel_file = sys.argv[1]
        else:
            # 交互式选择
            excel_file = select_excel_file()

        # 检查文件是否存在
        if not os.path.exists(excel_file):
            print(f"✗ 错误：文件不存在 - {excel_file}")
            return

        # 创建转换器并执行转换
        converter = ExcelToXMindConverter(excel_file)
        output_file = converter.convert()

        print(f"\n✓ 成功！思维导图已生成")
        print(f"\n可以使用XMind打开查看: {output_file}")

    except Exception as e:
        print(f"\n✗ 转换失败: {e}")
        import traceback
        traceback.print_exc()
        input("\n按回车键退出...")


if __name__ == "__main__":
    main()
