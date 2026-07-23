#!/usr/bin/env python
# -*- encoding=utf8 -*-
from utils.common_utils import get_conf_value
from utils.wiki.wiki_page_loader import WikiPageLoader


def load_wiki(page_ids, wiki_conf, scene: str = 'embedding'):
    """
    将wiki页面拆分为多个文档片段。
    参数：
    wiki_url (str): wiki页面的URL。
    返回：
    List[Document]: 拆分后的文档片段列表。
    """
    host = get_conf_value(wiki_conf, "host")
    username = get_conf_value(wiki_conf, "username")
    password = get_conf_value(wiki_conf, "password")
    loader = WikiPageLoader(wiki_host=host,
                            wiki_username=username,
                            wiki_password=password,
                            page_ids=page_ids,
                            raise_for_status=True,
                            parser="MD",
                            scene=scene)
    return loader.load()


def get_wiki_session(wiki_conf):
    host = get_conf_value(wiki_conf, "host")
    username = get_conf_value(wiki_conf, "username")
    password = get_conf_value(wiki_conf, "password")
    loader = WikiPageLoader(wiki_host=host,
                            wiki_username=username,
                            wiki_password=password,
                            page_ids=[],
                            raise_for_status=True,
                            parser="MD",
                            scene='embedding')
    return loader.session
