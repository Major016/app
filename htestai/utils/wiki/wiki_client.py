#!/usr/bin/env python
# -*- encoding=utf8 -*-
import base64
import requests
from utils.common_utils import get_conf_value


def build_wiki_session(wiki_conf, verify_ssl: bool = True, proxies: dict | None = None) -> requests.Session:
    host = get_conf_value(wiki_conf, "host")
    username = get_conf_value(wiki_conf, "username")
    password = get_conf_value(wiki_conf, "password")

    session = requests.Session()
    headers = {
        "Authorization": "Basic "
        + base64.b64encode((username + ":" + password).encode("utf-8")).decode("utf-8"),
        "User-Agent": "Mozilla/5.0",
        "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8",
        "Accept-Language": "en-US,en;q=0.5",
        "Connection": "keep-alive",
        "Upgrade-Insecure-Requests": "1",
    }
    session.headers.update(headers)
    session.verify = verify_ssl
    if proxies:
        session.proxies.update(proxies)
    return session


def fetch_wiki_resource(full_path: str, wiki, method: str = "GET", params=None, headers=None, body=None):
    session = build_wiki_session(wiki_conf=wiki)
    confluence_base_url = get_conf_value(wiki, "host").rstrip("/")
    target_url = f"{confluence_base_url}/{full_path.lstrip('/')}"
    if headers is None:
        headers = {}
    response = session.request(
        method=method,
        url=target_url,
        headers=headers,
        params=params or {},
        data=body,
    )
    response.raise_for_status()
    return response


