# apps/services.py
class ChatService:
    _instance = None
    _llm = None
    _graph = None

    def __new__(cls):
        if cls._instance is None:
            cls._instance = super().__new__(cls)
        return cls._instance

    @classmethod
    def initialize(cls, llm, graph):
        """初始化服务"""
        cls._llm = llm
        cls._graph = graph

    @classmethod
    def get_graph(cls):
        """获取graph实例"""
        return cls._graph

    @classmethod
    def get_llm(cls):
        """获取llm实例"""
        return cls._llm

    def chat(self, messages, config=None):
        """聊天方法"""
        if not self._graph:
            raise RuntimeError("服务未初始化")

        if config is None:
            config = {"configurable": {"thread_id": "default"}}

        events = self._graph.stream({"messages": messages}, config)

        result = None
        for event in events:
            for value in event.values():
                result = value["messages"][-1].content

        return result
