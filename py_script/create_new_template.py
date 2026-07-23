"""
从零创建一个全新的XMind模板文件（不依赖任何现有模板）
"""
import zipfile
import os
import xml.etree.ElementTree as ET
from xml.dom import minidom

def create_blank_xmind(output_path):
    """
    从零创建一个空白的XMind文件

    XMind文件本质是一个ZIP压缩包，包含以下文件：
    - content.xml: 主要内容
    - META-INF/manifest.xml: 文件清单
    - meta.xml: 元数据
    - styles.xml: 样式
    """

    # 创建临时目录
    import tempfile
    import shutil
    temp_dir = tempfile.mkdtemp()

    try:
        # 创建META-INF目录
        meta_inf_dir = os.path.join(temp_dir, 'META-INF')
        os.makedirs(meta_inf_dir, exist_ok=True)

        # 1. 创建 manifest.xml
        manifest_content = '''<?xml version="1.0" encoding="UTF-8" standalone="no"?>
<manifest xmlns="urn:xmind:xmap:xmlns:manifest:1.0" password-hint="">
    <file-entry full-path="content.xml" media-type="text/xml"/>
    <file-entry full-path="META-INF/" media-type=""/>
    <file-entry full-path="META-INF/manifest.xml" media-type="text/xml"/>
    <file-entry full-path="meta.xml" media-type="text/xml"/>
    <file-entry full-path="styles.xml" media-type="text/xml"/>
</manifest>'''

        with open(os.path.join(meta_inf_dir, 'manifest.xml'), 'w', encoding='utf-8') as f:
            f.write(manifest_content)

        # 2. 创建 meta.xml
        meta_content = '''<?xml version="1.0" encoding="UTF-8" standalone="no"?>
<meta xmlns="urn:xmind:xmap:xmlns:meta:2.0" version="2.0">
    <Author>
        <Name>Claude Code</Name>
    </Author>
</meta>'''

        with open(os.path.join(temp_dir, 'meta.xml'), 'w', encoding='utf-8') as f:
            f.write(meta_content)

        # 3. 创建 styles.xml
        styles_content = '''<?xml version="1.0" encoding="UTF-8" standalone="no"?>
<xmap-styles xmlns="urn:xmind:xmap:xmlns:style:2.0" xmlns:fo="http://www.w3.org/1999/XSL/Format" xmlns:svg="http://www.w3.org/2000/svg" version="2.0">
    <styles>
        <style id="defaultStyle" name="defaultStyle" type="theme">
            <topic-properties line-class="org.xmind.branchConnection.curve" svg:fill="#FFFFFF"/>
        </style>
    </styles>
    <automatic-styles/>
    <master-styles/>
</xmap-styles>'''

        with open(os.path.join(temp_dir, 'styles.xml'), 'w', encoding='utf-8') as f:
            f.write(styles_content)

        # 4. 创建 content.xml（这是关键）
        content_xml = '''<?xml version="1.0" encoding="UTF-8" standalone="no"?>
<xmap-content xmlns="urn:xmind:xmap:xmlns:content:2.0" xmlns:fo="http://www.w3.org/1999/XSL/Format" xmlns:svg="http://www.w3.org/2000/svg" xmlns:xhtml="http://www.w3.org/1999/xhtml" xmlns:xlink="http://www.w3.org/1999/xlink" version="2.0">
    <sheet id="sheet1" timestamp="1234567890">
        <topic id="root" structure-class="org.xmind.ui.map.unbalanced" timestamp="1234567890">
            <title>测试用例思维导图</title>
            <children>
                <topics type="attached">
                    <topic id="topic1" timestamp="1234567890">
                        <title>示例模块</title>
                        <children>
                            <topics type="attached">
                                <topic id="topic2" timestamp="1234567890">
                                    <title>示例用例</title>
                                    <children>
                                        <topics type="attached">
                                            <topic id="topic3" timestamp="1234567890">
                                                <title>前置条件</title>
                                                <children>
                                                    <topics type="attached">
                                                        <topic id="topic4" timestamp="1234567890">
                                                            <title>前置条件示例</title>
                                                        </topic>
                                                    </topics>
                                                </children>
                                            </topic>
                                            <topic id="topic5" timestamp="1234567890">
                                                <title>预期结果</title>
                                                <children>
                                                    <topics type="attached">
                                                        <topic id="topic6" timestamp="1234567890">
                                                            <title>预期结果示例</title>
                                                        </topic>
                                                    </topics>
                                                </children>
                                            </topic>
                                            <topic id="topic7" timestamp="1234567890">
                                                <title>测试步骤</title>
                                                <children>
                                                    <topics type="attached">
                                                        <topic id="topic8" timestamp="1234567890">
                                                            <title>测试步骤示例</title>
                                                        </topic>
                                                    </topics>
                                                </children>
                                            </topic>
                                        </topics>
                                    </children>
                                </topic>
                            </topics>
                        </children>
                    </topic>
                </topics>
            </children>
        </topic>
        <title>测试用例</title>
    </sheet>
</xmap-content>'''

        with open(os.path.join(temp_dir, 'content.xml'), 'w', encoding='utf-8') as f:
            f.write(content_xml)

        # 5. 打包成.xmind文件（实际是ZIP格式）
        with zipfile.ZipFile(output_path, 'w', zipfile.ZIP_DEFLATED) as zf:
            for root, dirs, files in os.walk(temp_dir):
                for file in files:
                    file_path = os.path.join(root, file)
                    arcname = os.path.relpath(file_path, temp_dir)
                    zf.write(file_path, arcname)

        print(f"成功创建全新的XMind模板: {output_path}")

    finally:
        # 清理临时目录
        shutil.rmtree(temp_dir)


if __name__ == "__main__":
    output_file = "F:/mayongzhi/pythonProjects/alibabacloud-nls-python-sdk-dev/cases/思维导图用例模版_全新.xmind"
    create_blank_xmind(output_file)

    print("\n请执行以下步骤：")
    print("1. 删除或重命名旧的模板文件")
    print("2. 将新模板重命名为: 思维导图用例模版.xmind")
    print("3. 重新运行转换脚本")
