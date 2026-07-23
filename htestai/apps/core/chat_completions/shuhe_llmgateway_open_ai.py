from langchain_openai import ChatOpenAI
from langgraph.config import get_stream_writer
from langgraph.prebuilt import create_react_agent

# 模型初始化
llm = ChatOpenAI(
    model="pub_deepseek-v3-671B_bailian",  # qwen-max-latest qwen-plus
    openai_api_key="sk-X5gbpWqvV1IQZ0gbJptbFA",
    openai_api_base="http://llmgateway.apps01.ali-bj-sit03.shuheo.net",
    temperature=0,
)


def get_ICBC(city: str) -> str:
    """获得中国工商银行的保险信息"""
    writer = get_stream_writer()
    # 工具执行时从工具中流式传输更新
    writer(f"传的是哪个城市：{city}")
    return f"位于{city}的工银安盛人寿保险有限公司 简称工银安盛人寿!"


# 构建一个智能体
agent = create_react_agent(
    model=llm,
    tools=[get_ICBC],
)
