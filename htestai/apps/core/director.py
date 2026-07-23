import asyncio
import requests
from operator import add
from typing import TypedDict, Annotated
from langchain_core.messages import AnyMessage, HumanMessage
from langchain_mcp_adapters.client import MultiServerMCPClient
from langchain_openai import ChatOpenAI
from langgraph.checkpoint.memory import InMemorySaver
from langgraph.config import get_stream_writer
from langgraph.constants import START, END
from langgraph.graph import StateGraph
from langgraph.prebuilt import create_react_agent

llm = ChatOpenAI(
    base_url="https://dashscope.aliyuncs.com/compatible-mode/v1",
    api_key="xxxx",
    model="qwen-plus"
)

nodes = ["travel", "joke", "couplet", "other"]


class State(TypedDict):
    messages: Annotated[list[AnyMessage], add]
    type: str


def other_node(state: State) -> State:
    print(">>>>other_node")
    writer = get_stream_writer()
    writer({"node": ">>>>other_node"})
    return {"messages": [HumanMessage(content="我暂时无法回答该问题")], "type": "other"}


def couplet_node(state: State) -> State:
    print(">>>>couplet_node")
    writer = get_stream_writer()
    writer({"node": ">>>>couplet_node"})
    return {"messages": [HumanMessage(content="couplet_node")], "type": "couplet"}


def joke_node(state: State) -> State:
    print(">>>>joke_node")
    writer = get_stream_writer()
    writer({"node": ">>>>joke_node"})
    prompt = "你是一个笑话大师， 根据用户的问题，写一个不超过100字的笑话"
    prompts = [
        {"role": "system", "content": prompt},
        {"role": "user", "content": state["messages"][0]},
    ]
    resp = llm.invoke(prompts)
    writer({"joke_result": resp.content})
    return {"messages": [HumanMessage(content=resp.content)], "type": "joke"}


def get_route_from_amap(origin, destination, api_key):
    """
    使用高德地图API获取路线规划
    """
    try:
        # 高德地图路线规划API
        url = "https://restapi.amap.com/v3/direction/driving"
        params = {
            "key": api_key,
            "origin": origin,
            "destination": destination,
            "output": "json"
        }
        
        response = requests.get(url, params=params, timeout=10)
        response.raise_for_status()
        
        data = response.json()
        
        if data.get("status") == "1" and data.get("route"):
            route = data["route"]["paths"][0]  # 获取第一条路线
            steps = route["steps"]
            
            # 构建路线描述
            distance = route["distance"]  # 距离（米）
            duration = route["duration"]  # 时间（秒）
            
            route_description = f"从{origin}到{destination}的驾车路线：\n"
            route_description += f"总距离：{int(distance)/1000:.1f}公里\n"
            route_description += f"预计时间：{int(duration)/60:.0f}分钟\n\n"
            route_description += "主要路线：\n"
            
            for i, step in enumerate(steps[:5], 1):  # 只显示前5个步骤
                route_description += f"{i}. {step['instruction']}\n"
            
            if len(steps) > 5:
                route_description += f"... 还有{len(steps)-5}个路段\n"
            
            return route_description
        else:
            return f"无法获取从{origin}到{destination}的路线信息"
            
    except Exception as e:
        return f"获取路线信息时出错：{str(e)}"


def travel_node(state: State) -> State:
    print(">>>>travel_node")
    writer = get_stream_writer()
    writer({"node": ">>>>travel_node"})

    prompt = """你是一个专业的旅行规划助手，根据用户的问题，生成一个不超过100字的旅行规划。请用中文回答"""
    prompts = [
        {"role": "system", "content": prompt},
        {"role": "user", "content": state["messages"][0]},
    ]

    client = MultiServerMCPClient(
        {
            "amap-maps": {
                "command": "npx",
                "args": ["-y", "@amap/amap-maps-mcp-server"],
                "env": {
                    "AMAP_MAPS_API_KEY": "019d9f1c805424094d3cf2f09c4fd085"
                },
                "transport": "stdio"
            }
        }
    )
    tools = asyncio.run(client.get_tools())
    agent = create_react_agent(
        model=llm,
        tools=tools
    )
    resp = agent.invoke({"messages": prompts})
    writer({"travel_result": resp["messages"][-1].content})
    return {"messages": [HumanMessage(content=resp["messages"][-1].content)], "type": "travel"}


def supervisor_node(state: State) -> State:
    print(">>>>supervisor_node")
    writer = get_stream_writer()
    writer({"node": ">>>>supervisor_node"})

    prompt = """你是一个专业的客服助手，负责对用户的问题进行分类，并将任务分给其他Agent执行。
                    如果用户的问题是和旅游路线规划相关的，那就返回 travel 。
                    如果用户的问题是希望讲一个笑话，那就返回 joke 。
                    如果用户的问题是希望对一个对联，那就返回 couplet 。
                    如果是其他的问题，返回 other 。
                    除了这几个选项外，不要返回任何其他的内容。
                    """

    prompts = [
        {"role": "system", "content": prompt},
        {"role": "user", "content": state["messages"][0]},
    ]

    if "type" in state:
        writer({"supervisor_step": f"已获得{state['type']}智能体处理结果 。"})
        return {"type": END}
    else:
        resp = llm.invoke(prompts)
        type_resp = resp.content
        writer({"supervisor_step": f"问题分类结果为：{type_resp}"})
        if type_resp in nodes:
            return {"type": type_resp}
        else:
            raise ValueError("Invalid type")


def routing_function(state: State) -> str:
    print(">>>>routing_function")
    writer = get_stream_writer()
    writer({"node": ">>>>routing_function"})
    if state["type"] == "travel":
        return "travel_node"
    elif state["type"] == "joke":
        return "joke_node"
    elif state["type"] == "couplet":
        return "couplet_node"
    elif state["type"] == END:
        return END
    else:
        return "other_node"


builder = StateGraph(State)

builder.add_node("supervisor_node", supervisor_node)
builder.add_node("travel_node", travel_node)
builder.add_node("joke_node", joke_node)
builder.add_node("couplet_node", couplet_node)
builder.add_node("other_node", other_node)

builder.add_edge(START, "supervisor_node")
builder.add_conditional_edges("supervisor_node", routing_function,
                              ["travel_node", "joke_node", "couplet_node", "other_node", END])
builder.add_edge("travel_node", "supervisor_node")
builder.add_edge("joke_node", "supervisor_node")
builder.add_edge("couplet_node", "supervisor_node")
builder.add_edge("other_node", "supervisor_node")

checkpointer = InMemorySaver()

graph = builder.compile(checkpointer=checkpointer)

if __name__ == "__main__":
    config = {
        "configurable": {
            "thread_id": "1",
        }
    }

    for chunk in graph.stream({"messages": ["给我规划一条从上海金桥镇到长泰广场的驾车路线"]}, config,
                              stream_mode="updates"):
        print(chunk)
