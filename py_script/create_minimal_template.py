"""
创建一个最简单的XMind模板，不包含任何额外内容
"""
import zipfile
import os
import shutil
import tempfile

def create_minimal_xmind_template(output_path):
    """创建最小化的XMind模板"""

    temp_dir = tempfile.mkdtemp()

    try:
        # 创建META-INF目录
        meta_inf_dir = os.path.join(temp_dir, 'META-INF')
        os.makedirs(meta_inf_dir, exist_ok=True)

        # 1. manifest.xml
        manifest = '''<?xml version="1.0" encoding="UTF-8" standalone="no"?>
<manifest xmlns="urn:xmind:xmap:xmlns:manifest:1.0">
    <file-entry full-path="content.xml" media-type="text/xml"/>
    <file-entry full-path="META-INF/" media-type=""/>
    <file-entry full-path="META-INF/manifest.xml" media-type="text/xml"/>
    <file-entry full-path="meta.xml" media-type="text/xml"/>
    <file-entry full-path="styles.xml" media-type="text/xml"/>
</manifest>'''

        with open(os.path.join(meta_inf_dir, 'manifest.xml'), 'w', encoding='utf-8') as f:
            f.write(manifest)

        # 2. meta.xml
        meta = '''<?xml version="1.0" encoding="UTF-8" standalone="no"?>
<meta xmlns="urn:xmind:xmap:xmlns:meta:2.0" version="2.0"/>'''

        with open(os.path.join(temp_dir, 'meta.xml'), 'w', encoding='utf-8') as f:
            f.write(meta)

        # 3. styles.xml
        styles = '''<?xml version="1.0" encoding="UTF-8" standalone="no"?>
<xmap-styles xmlns="urn:xmind:xmap:xmlns:style:2.0" xmlns:fo="http://www.w3.org/1999/XSL/Format" xmlns:svg="http://www.w3.org/2000/svg" version="2.0">
    <styles/>
</xmap-styles>'''

        with open(os.path.join(temp_dir, 'styles.xml'), 'w', encoding='utf-8') as f:
            f.write(styles)

        # 4. content.xml - 只包含根节点
        content = '''<?xml version="1.0" encoding="UTF-8" standalone="no"?>
<xmap-content xmlns="urn:xmind:xmap:xmlns:content:2.0" xmlns:fo="http://www.w3.org/1999/XSL/Format" xmlns:svg="http://www.w3.org/2000/svg" version="2.0">
    <sheet id="sheet1" timestamp="0">
        <topic id="root" structure-class="org.xmind.ui.map.unbalanced" timestamp="0">
            <title>测试用例</title>
        </topic>
        <title>Sheet 1</title>
    </sheet>
</xmap-content>'''

        with open(os.path.join(temp_dir, 'content.xml'), 'w', encoding='utf-8') as f:
            f.write(content)

        # 5. 打包成.xmind文件
        with zipfile.ZipFile(output_path, 'w', zipfile.ZIP_DEFLATED) as zf:
            for root, dirs, files in os.walk(temp_dir):
                for file in files:
                    file_path = os.path.join(root, file)
                    arcname = os.path.relpath(file_path, temp_dir)
                    zf.write(file_path, arcname)

        print(f"成功创建最小化XMind模板: {output_path}")
        print(f"文件大小: {os.path.getsize(output_path)} 字节")

    finally:
        shutil.rmtree(temp_dir)


if __name__ == "__main__":
    output_file = "F:/mayongzhi/pythonProjects/alibabacloud-nls-python-sdk-dev/cases/思维导图用例模版_最简.xmind"
    create_minimal_xmind_template(output_file)
