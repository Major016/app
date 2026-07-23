import base64
import json
from abc import ABC, abstractmethod
from logging import getLogger
from markdownify import MarkdownConverter
from django.conf import settings

from utils.common_utils import get_conf_value
from utils.oss_utils import get_oss_client

from utils.wiki.wiki_client import fetch_wiki_resource


oss_client = get_oss_client()
logger = getLogger(__name__)
wiki_conf = getattr(settings, "WIKI_CONFIG", None)
htestai_base_url = getattr(settings, "HTESTAI_BASE_URL", None)


class ConfluenceMarkdownConverter(MarkdownConverter):
    def __init__(self, page_id=None, **options):
        super().__init__(**options)
        self.scene = None
        self.page_id = page_id

    def convert_ac_image(self, el, text, parent_tags):
        # 查找 <ri:attachment> 标签中的文件名
        attachment = el.find("ri:attachment")
        if attachment and attachment.has_attr("ri:filename"):
            filename = attachment["ri:filename"]
            # 构建图片URL
            image_url = f"{htestai_base_url}/htestai/api/v1/wiki-meta/download/attachments/{self.page_id}/{filename}"
            return f"![{filename}]({image_url})"
        return ""  # 没找到就返回空字符串

    def convert_img(self, el, text, parent_tags):
        src = el.get("src")
        alt = el.get("alt", "")
        wiki_host = get_conf_value(wiki_conf, "host")
        if src and src.startswith(wiki_host):
            src = src.replace(wiki_host, "")
        if (
                src
                and any(x in src for x in ("/download/temp/", "/download/export/"))
                and self.scene == "embedding"
        ):
            file_key = src.rsplit("?", 1)[0]  # plantuml1603316964355809670
            # 上传到oss
            file = fetch_wiki_resource(src.lstrip("/"), wiki=wiki_conf)
            if "/download/export/" in src:
                src = src.replace("/download/export/", "/download/temp/")
                file_key = file_key.replace("/download/export/", "/download/temp/")
            # 拼接 OSS 路径
            oss_path = f"wiki/{self.page_id}{file_key}"
            oss_client.put_object(oss_path, file.content, headers=file.headers)
            src = f"/wiki/{self.page_id}{src}"
        if src and "/download/thumbnails/" in src:
            src = src.replace("/download/thumbnails/", "/download/attachments/")
        # 如果 src 是相对路径，需要补全域名
        if src and src.startswith("/"):
            src = f"{htestai_base_url}/htestai/api/v1/wiki-meta{src}"
        return f"![{alt}]({src})" if src else ""

    def _extract_create_viewer_ast(self, script_content):
        import esprima
        """使用 AST 解析 createViewer 函数调用"""
        try:
            # 清理脚本内容，移除 CDATA
            clean_content = (
                script_content.replace("//<![CDATA[", "").replace("//]]>", "").strip()
            )
            # 解析 JavaScript 代码
            parsed = esprima.parseScript(clean_content)
            # print(parsed)
            # 遍历 AST 查找函数调用
            node = parsed.body[0]
            if (
                    node.type == "ExpressionStatement"
                    and node.expression.type == "CallExpression"
                    and node.expression.callee.name == "createViewer"
            ):
                args = node.expression.arguments
                # print(args)
                if len(args) == 5:
                    return [
                        arg.quasis[0].value.raw
                        if arg.type == "TemplateLiteral"
                        else arg.value
                        for arg in args
                    ]
        except Exception as e:
            print(f"AST 解析错误: {e}")
            return []

    def convert_script(self, el, text, parent_tags):
        import html
        # sudo apt-get install libcairo2-dev libpango1.0-dev libgdk-pixbuf2.0-dev libffi-dev
        args = self._extract_create_viewer_ast(text)
        if args:
            div_id, name, _, _, svg_content = args
            # clean_svg = html.unescape(svg_content)
            svg_code = html.unescape(svg_content)  # 转义HTML特殊字符
            svg_base64 = base64.b64encode(svg_code.encode("utf-8")).decode("utf-8")
            return f"![{name}](data:image/svg+xml;base64,{svg_base64})"
        return super().convert_script(el, text, parent_tags)

    def convert_div(self, el, text, parent_tags):
        # 处理 SVG 查看器内容 (如 Mermaid 图表等)
        # 处理 Draw.io 图表
        if el.name == "div" and "drawio" in el.attrs.get("id", "") and text:
            try:
                # 1. base64 decode
                decoded_bytes = base64.b64decode(text)
                diagram_meta = json.loads(decoded_bytes.decode("utf-8"))
                # 2. 提取图片信息
                # att_id = diagram_meta.get("attId")
                filename = diagram_meta.get("previewName")
                page_id = diagram_meta.get("owningPageId")
                if filename and page_id:
                    file_key = f"/htestai/api/v1/wiki-meta/download/attachments/{page_id}/{filename}"
                    image_url = f"{htestai_base_url}{file_key}"
                    link_text = f"![{filename}]({image_url})"
                    return link_text
            except Exception as e:
                logger.warning(f"转换div异常,e:{e}", exc_info=True)
                return text
        return text


# 定义HTML转换策略接口
class HtmlConverterStrategy(ABC):
    @abstractmethod
    def convert(self, html: str, **kwargs) -> str:
        pass


# Wiki类型的HTML转换策略
class WikiHtmlConverterStrategy(HtmlConverterStrategy):
    def convert(self, html: str, **kwargs) -> str:
        if not html:
            return html
        strip_tags = [
            "a",
            "video",
            "audio",
            "source",
            "track",
            "iframe",
            "embed",
            "object",
            "canvas",
            "svg",
            "picture",
        ]
        converter_options = {
            "strip": strip_tags,
            "heading_style": "atx",
            "autolinks": False,
            "bullets": "*",
            "strong_em_symbol": "*",
            "sub_symbol": "",
            "sup_symbol": "",
            "newline_style": "backslash",
            "scene": kwargs.get("scene"),
        }
        converter = ConfluenceMarkdownConverter(
            page_id=kwargs.get("page_id"), **converter_options
        )
        converter.scene = kwargs.get("scene")
        return converter.convert(html)


# 搜索类型的HTML转换策略
class SearchHtmlConverterStrategy(HtmlConverterStrategy):
    def convert(self, html: str, **kwargs) -> str:
        if not html:
            return html
        strip_tags = [
            # 基础过滤项
            "a",
            "img",
            # 新增多媒体过滤 ↓
            "video",
            "audio",
            "source",
            "track",
            "iframe",
            "embed",
            # 可选扩展过滤 ↓
            "object",
            "canvas",
            "svg",
            "picture",
        ]
        # 使用普通的MarkdownConverter
        converter_options = {
            "strip": strip_tags,
            "heading_style": "atx",
            "autolinks": False,
            "bullets": "*",
            "strong_em_symbol": "*",
            "sub_symbol": "",
            "sup_symbol": "",
            "newline_style": "backslash",
            "scene": "",
        }
        return MarkdownConverter(**converter_options).convert(html)


# 策略上下文类
class HtmlConverterContext:
    def __init__(self):
        self._strategies = {
            "wiki": WikiHtmlConverterStrategy(),
            "search": SearchHtmlConverterStrategy(),
        }

    def convert(self, html: str, type: str, **kwargs) -> str:
        if type not in self._strategies:
            raise ValueError(f"不支持的转换类型: {type}")
        return self._strategies[type].convert(html, **kwargs)


# 主转换函数，使用策略模式
def html_convert(html: str, type: str, **kwargs):
    converter_context = HtmlConverterContext()
    return converter_context.convert(html, type, **kwargs)

