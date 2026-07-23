# apps/globals.py
# 全局变量存储
_llm = None
_graph = None


def set_llm(llm):
    global _llm
    _llm = llm


def get_llm():
    return _llm


def set_graph(graph):
    global _graph
    _graph = graph


def get_graph():
    return _graph
