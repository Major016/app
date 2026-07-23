"""Web base loader class."""
import asyncio
import base64
import logging
import warnings
from collections import defaultdict, deque
from concurrent.futures import ThreadPoolExecutor, as_completed
from typing import Any, Dict, Iterator, List, Literal, Optional, Sequence, Union
import aiohttp
import requests
from bs4 import BeautifulSoup
from fake_useragent import UserAgent
from langchain_community.document_loaders.base import BaseLoader
from langchain_core.documents import Document

from utils.markdown.html2markdown import html_convert

logger = logging.getLogger(__name__)
default_header_template = {
    "User-Agent": "",
    "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*"
              ";q=0.8",
    "Accept-Language": "en-US,en;q=0.5",
    "Referer": "https://www.google.com/",
    "DNT": "1",
    "Connection": "keep-alive",
    "Upgrade-Insecure-Requests": "1",
}


def _build_metadata(soup: Any, page_resp: dict, page_id: str) -> dict:
    """Build metadata from BeautifulSoup output."""
    metadata = {"page_id": page_id, "title": page_resp["title"]}
    if description := soup.find("meta", attrs={"name": "description"}):
        metadata["description"] = description.get("content", "No description found.")
    if html := soup.find("html"):
        metadata["language"] = html.get("lang", "No language found.")
    return metadata


class WikiPageLoader(BaseLoader):
    """Load HTML pages using `urllib` and parse them with `BeautifulSoup'."""

    def __init__(
            self,
            wiki_host: str,
            wiki_username: str,
            wiki_password: str,
            scene: str,
            verify_ssl: bool = True,
            proxies: Optional[dict] = None,
            continue_on_failure: bool = False,
            autoset_encoding: bool = True,
            encoding: Optional[str] = None,
            page_ids: Sequence[str] = (),
            requests_per_second: int = 2,
            default_parser: str = "html.parser",
            raise_for_status: bool = False,
            bs_get_text_kwargs: Optional[Dict[str, Any]] = None,
            bs_kwargs: Optional[Dict[str, Any]] = None,
            session: Any = None,
            parser: Optional[Literal["BS", "MD"]] = "BS",
    ) -> None:
        """Initialize loader.
        Args:
            page_ids: Wiki page ids to load from.
            requests_per_second: Max number of concurrent requests to make.
            default_parser: Default parser to use for BeautifulSoup.
            raise_for_status: Raise an exception if http status code denotes an error.
            bs_get_text_kwargs: kwargs for beatifulsoup4 get_text
            bs_kwargs: kwargs for beatifulsoup4 web page parsing
        """
        self.wiki_host = wiki_host
        self.wiki_username = wiki_username
        self.wiki_password = wiki_password
        self.requests_per_second = requests_per_second
        self.default_parser = default_parser
        self.raise_for_status = raise_for_status
        self.bs_get_text_kwargs = bs_get_text_kwargs or {}
        self.bs_kwargs = bs_kwargs or {}
        self.page_ids = page_ids
        if session:
            self.session = session
        else:
            session = requests.Session()
            header_template = default_header_template.copy()
            header_template["Authorization"] = "Basic " + base64.b64encode(
                (wiki_username + ":" + wiki_password).encode("utf-8")
            ).decode("utf-8")
            header_template["User-Agent"] = UserAgent().random
            session.headers = dict(header_template)
            session.verify = verify_ssl
            if proxies:
                session.proxies.update(proxies)
            self.session = session
        self.continue_on_failure = continue_on_failure
        self.autoset_encoding = autoset_encoding
        self.encoding = encoding
        self.parser = parser
        self.scene = scene

    async def _fetch(
            self, page_id: str, retries: int = 3, cooldown: int = 2, backoff: float = 1.5
    ) -> dict:
        async with aiohttp.ClientSession() as session:
            url = f"{self.wiki_host}/rest/api/content/{page_id}"
            for i in range(retries):
                try:
                    async with session.get(
                            url, params={"expand": "body.storage"}
                    ) as response:
                        page_resp = await response.json()
                        html_text = page_resp["body"]["storage"]["value"]
                        soup = BeautifulSoup(
                            html_text, self.default_parser, **self.bs_kwargs
                        )
                        return {
                            "soup": soup,
                            "metadata": _build_metadata(soup, page_resp, page_id),
                        }
                except aiohttp.ClientConnectionError as e:
                    if i == retries - 1:
                        raise
                    else:
                        logger.warning(
                            f"Error fetching {url} with attempt "
                            f"{i + 1}/{retries}: {e}. Retrying..."
                        )
                        await asyncio.sleep(cooldown * backoff ** i)
        raise ValueError("retry count exceeded")

    async def _fetch_with_rate_limit(
            self, page_id: str, semaphore: asyncio.Semaphore
    ) -> dict:
        async with semaphore:
            try:
                return await self._fetch(page_id)
            except Exception as e:
                if self.continue_on_failure:
                    logger.warning(
                        f"Error fetching wiki page {page_id}, skipping due to"
                        f" continue_on_failure=True"
                    )
                    return {}
                logger.exception(
                    f"Error fetching wiki page {page_id} and aborting, use continue_on_failure=True "
                    "to continue loading urls after encountering an error."
                )
                raise e

    async def fetch_all(self, page_ids: List[str]) -> Any:
        """Fetch all urls concurrently with rate limiting."""
        semaphore = asyncio.Semaphore(self.requests_per_second)
        tasks = []
        for page_id in page_ids:
            task = asyncio.ensure_future(
                self._fetch_with_rate_limit(page_id, semaphore)
            )
            tasks.append(task)
        try:
            from tqdm.asyncio import tqdm_asyncio
            return await tqdm_asyncio.gather(
                *tasks, desc="Fetching pages", ascii=True, mininterval=1
            )
        except ImportError:
            warnings.warn("For better logging of progress, `pip install tqdm`")
            return await asyncio.gather(*tasks)

    @staticmethod
    def _check_parser(parser: str) -> None:
        """Check that parser is valid for bs4."""
        valid_parsers = ["html.parser", "lxml", "xml", "lxml-xml", "html5lib"]
        if parser not in valid_parsers:
            raise ValueError(
                "`parser` must be one of " + ", ".join(valid_parsers) + "."
            )

    def scrape_all_pages(
            self, page_ids: List[str], parser: Union[str, None] = None
    ) -> List[Any]:
        """Fetch all urls, then return soups for all results."""
        self._check_parser(parser)
        return asyncio.run(self.fetch_all(page_ids))

    def _scrape_page(
            self,
            page_id: str,
            parser: Union[str, None] = None,
            bs_kwargs: Optional[dict] = None,
    ) -> Any:
        self._check_parser(parser)
        page_resp = self.session.get(
            f"{self.wiki_host}/rest/api/content/{page_id}",
            params={"expand": "body.view"},
        )
        # logger.warning(f"Wiki page loader response => {page_resp.text}")
        if self.raise_for_status:
            page_resp.raise_for_status()
        if self.encoding is not None:
            page_resp.encoding = self.encoding
        elif self.autoset_encoding:
            page_resp.encoding = page_resp.apparent_encoding
        page_resp_json = page_resp.json()
        html_text = page_resp.json()["body"]["view"]["value"]
        soup = BeautifulSoup(html_text, self.default_parser, **(bs_kwargs or {}))
        return {
            "soup": soup,
            "html_text": html_text,
            "metadata": _build_metadata(soup, page_resp_json, page_id),
        }

    def lazy_load(self) -> Iterator[Document]:
        """Lazy load text from the url(s) in web_path."""
        for page_id in self.page_ids:
            page = self._scrape_page(
                page_id, self.default_parser, bs_kwargs=self.bs_kwargs
            )
            if self.parser == "BS":
                text = page["soup"].get_text(**self.bs_get_text_kwargs)
            elif self.parser == "MD":
                text = html_convert(
                    page["html_text"], type="wiki", page_id=page_id, scene=self.scene
                )
            else:
                text = page["html_text"]
            yield Document(page_content=text, metadata=page["metadata"])

    def load(self) -> List[Document]:
        """Load text from the url(s) in web_path."""
        return list(self.lazy_load())

    def aload(self) -> List[Document]:
        """Load text from the urls in web_path async into Documents."""
        results = self.scrape_all_pages(list(self.page_ids))
        docs = []
        for page_id, page in zip(self.page_ids, results):
            text = page["soup"].get_text(**self.bs_get_text_kwargs)
            docs.append(Document(page_content=text, metadata=page["metadata"]))
        return docs

    def get_session(self):
        return self.session

    async def check_exist(
            self, page_id: str, retries: int = 3, cooldown: int = 2, backoff: float = 1.5
    ) -> bool:
        url = f"{self.wiki_host}/rest/api/content/{page_id}"
        session = self.get_session()
        response = session.get(url)
        return response.status_code == 200

    def get_page_title(self, page_id: str) -> str:
        session = self.get_session()
        url = f"{self.wiki_host}/rest/api/content/{page_id}"
        resp = session.get(url).json()
        return resp.get("title", "")

    def get_page_tree(
            self,
            root_page_id: str,
            exist_doc_ids: set,
            max_workers: int = 4,
            max_depth: int = 3,
    ) -> dict:
        children_map = defaultdict(list)  # parent_id -> list of child nodes
        node_map = {}  # page_id -> node
        session = self.get_session()

        def fetch_children(pid: str) -> tuple:
            """分页获取子页面列表"""
            result = []
            limit = 100
            offset = 0
            while True:
                params = {"limit": str(limit), "start": str(offset)}
                url = f"{self.wiki_host}/rest/api/content/{pid}/child/page"
                try:
                    resp = session.get(url, params=params).json()
                    for child in resp.get("results", []):
                        if child["type"] == "page":
                            result.append(
                                {"id": child["id"], "title": child.get("title", "")}
                            )
                    if len(resp.get("results", [])) < limit:
                        break
                    offset += limit
                except Exception as e:
                    print(f"[WARN] 获取 {pid} 的子页面失败: {e}")
                    break
            return pid, result

        # 初始节点（深度为 0）
        root_node = {
            "id": root_page_id,
            "title": self.get_page_title(root_page_id),
            "exist": root_page_id in exist_doc_ids,
            "url": f"{self.wiki_host}/pages/viewpage.action?pageId={root_page_id}",
            "children": [],
        }
        node_map[root_page_id] = root_node
        queue = deque([(root_page_id, 0)])  # 每项为 (page_id, depth)
        while queue:
            batch = list(queue)
            queue.clear()
            with ThreadPoolExecutor(max_workers=max_workers) as executor:
                futures = {
                    executor.submit(fetch_children, pid): (pid, depth)
                    for pid, depth in batch
                    if max_depth is None or depth < max_depth
                }
                for future in as_completed(futures):
                    parent_id, parent_depth = futures[future]
                    try:
                        _, children = future.result()
                    except Exception as e:
                        print(f"[WARN] 获取 {parent_id} 的子页面失败: {e}")
                        continue
                    for child in children:
                        child_id = child["id"]
                        child_node = {
                            "id": child_id,
                            "title": child["title"],
                            "exist": child_id in exist_doc_ids,
                            "url": f"{self.wiki_host}/pages/viewpage.action?pageId={child_id}",
                            "children": [],
                        }
                        children_map[parent_id].append(child_node)
                        node_map[child_id] = child_node
                        queue.append((child_id, parent_depth + 1))
        # 构造树结构
        for parent_id, child_nodes in children_map.items():
            if parent_id in node_map:
                node_map[parent_id]["children"] = child_nodes
        return root_node
