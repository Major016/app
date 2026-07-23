# -*- coding: utf-8 -*-
"""
PRD文档元数据分析脚本
用于分析PRD文档的chunks元数据，生成文档结构分析和分析策略建议
"""
import argparse
import json
import logging
from typing import List, Dict, Any, Optional

from langchain_openai import ChatOpenAI

# 配置日志
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

# 配置常量
DEFAULT_LLM_TYPE = "pub_qwen3-235b-a22b_bailian_0721"
chunk_list = [
  {
    "chunk_id": "0",
    "metadata": {},
    "context_path": "",
    "size": 1
  },
  {
    "chunk_id": "1",
    "metadata": {
      "Header 1": "1. 引言",
      "Header 2": "1.1. \\*基础信息"
    },
    "context_path": "1. 引言 > 1.1. \\*基础信息",
    "size": 314
  },
  {
    "chunk_id": "2",
    "metadata": {
      "Header 1": "1. 引言",
      "Header 2": "1.2. \\*版本历史"
    },
    "context_path": "1. 引言 > 1.2. \\*版本历史",
    "size": 936
  },
  {
    "chunk_id": "3",
    "metadata": {
      "Header 1": "1. 引言",
      "Header 2": "1.3. \\*业务方一致性确认"
    },
    "context_path": "1. 引言 > 1.3. \\*业务方一致性确认",
    "size": 440
  },
  {
    "chunk_id": "4",
    "metadata": {
      "Header 1": "1. 引言",
      "Header 2": "1.4. 术语与缩写解释"
    },
    "context_path": "1. 引言 > 1.4. 术语与缩写解释",
    "size": 955
  },
  {
    "chunk_id": "5",
    "metadata": {
      "Header 1": "1. 引言",
      "Header 2": "1.5. \\*需求背景"
    },
    "context_path": "1. 引言 > 1.5. \\*需求背景",
    "size": 748
  },
  {
    "chunk_id": "6",
    "metadata": {
      "Header 1": "1. 引言",
      "Header 2": "1.6. \\*业务价值"
    },
    "context_path": "1. 引言 > 1.6. \\*业务价值",
    "size": 772
  },
  {
    "chunk_id": "7",
    "metadata": {
      "Header 1": "1. 引言",
      "Header 2": "1.7. \\*范围"
    },
    "context_path": "1. 引言 > 1.7. \\*范围",
    "size": 63
  },
  {
    "chunk_id": "8",
    "metadata": {
      "Header 1": "1. 引言",
      "Header 2": "1.8. 需求概述"
    },
    "context_path": "1. 引言 > 1.8. 需求概述",
    "size": 20
  },
  {
    "chunk_id": "9",
    "metadata": {
      "Header 1": "1. 引言",
      "Header 2": "1.9. 产品架构图"
    },
    "context_path": "1. 引言 > 1.9. 产品架构图",
    "size": 391
  },
  {
    "chunk_id": "10",
    "metadata": {
      "Header 1": "1. 引言",
      "Header 2": "1.10. \\*复用性分析"
    },
    "context_path": "1. 引言 > 1.10. \\*复用性分析",
    "size": 512
  },
  {
    "chunk_id": "11",
    "metadata": {
      "Header 1": "1. 引言",
      "Header 2": "1.11. 业务流程图（请使用ARIS绘制规范）",
      "Header 3": "1.11.1. 职能/系统流程图"
    },
    "context_path": "1. 引言 > 1.11. 业务流程图（请使用ARIS绘制规范） > 1.11.1. 职能/系统流程图",
    "size": 576
  },
  {
    "chunk_id": "12",
    "metadata": {
      "Header 1": "1. 引言",
      "Header 2": "1.11. 业务流程图（请使用ARIS绘制规范）",
      "Header 3": "1.11.2. 页面流程图"
    },
    "context_path": "1. 引言 > 1.11. 业务流程图（请使用ARIS绘制规范） > 1.11.2. 页面流程图",
    "size": 621
  },
  {
    "chunk_id": "13",
    "metadata": {
      "Header 1": "1. 引言",
      "Header 2": "1.12. \\*产品功能"
    },
    "context_path": "1. 引言 > 1.12. \\*产品功能",
    "size": 863
  },
  {
    "chunk_id": "14",
    "metadata": {
      "Header 1": "1. 引言",
      "Header 2": "1.13. \\*产品角色和权限"
    },
    "context_path": "1. 引言 > 1.13. \\*产品角色和权限",
    "size": 13487
  },
  {
    "chunk_id": "15",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.1. \\*用户故事"
    },
    "context_path": "2. 功能一*AI机器人* > 2.1. \\*用户故事",
    "size": 196
  },
  {
    "chunk_id": "16",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.2. 流程图"
    },
    "context_path": "2. 功能一*AI机器人* > 2.2. 流程图",
    "size": 180
  },
  {
    "chunk_id": "17",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.3. 界面展示",
      "Header 3": "2.3.1. O端原型图"
    },
    "context_path": "2. 功能一*AI机器人* > 2.3. 界面展示 > 2.3.1. O端原型图",
    "size": 203
  },
  {
    "chunk_id": "18",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述",
    "size": 602
  },
  {
    "chunk_id": "19",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述",
      "Header 3": "2.4.1. AI机器人新增"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述 > 2.4.1. AI机器人新增",
    "size": 106
  },
  {
    "chunk_id": "20",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述",
      "Header 3": "2.4.1. AI机器人新增",
      "Header 4": "2.4.1.1. 新增表单"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述 > 2.4.1. AI机器人新增 > 2.4.1.1. 新增表单",
    "size": 4159
  },
  {
    "chunk_id": "21",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述",
      "Header 3": "2.4.1. AI机器人新增",
      "Header 4": "2.4.1.5. 角色特点系统设定逻辑和填写示例"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述 > 2.4.1. AI机器人新增 > 2.4.1.5. 角色特点系统设定逻辑和填写示例",
    "size": 10010
  },
  {
    "chunk_id": "22",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述",
      "Header 3": "2.4.2. 机器人测试"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述 > 2.4.2. 机器人测试",
    "size": 3036
  },
  {
    "chunk_id": "23",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述",
      "Header 3": "2.4.3. 机器人的上线审批"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述 > 2.4.3. 机器人的上线审批",
    "size": 1261
  },
  {
    "chunk_id": "24",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述",
      "Header 3": "2.4.4. 机器人上线的通知（优先级降低）"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述 > 2.4.4. 机器人上线的通知（优先级降低）",
    "size": 176
  },
  {
    "chunk_id": "25",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述",
      "Header 3": "2.4.5. 机器人查询和操作"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述 > 2.4.5. 机器人查询和操作",
    "size": 95
  },
  {
    "chunk_id": "26",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述",
      "Header 3": "2.4.5. 机器人查询和操作",
      "Header 4": "2.4.5.1. 机器人查询"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述 > 2.4.5. 机器人查询和操作 > 2.4.5.1. 机器人查询",
    "size": 1817
  },
  {
    "chunk_id": "27",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述",
      "Header 3": "2.4.5. 机器人查询和操作",
      "Header 4": "2.4.5.2. 机器人操作"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述 > 2.4.5. 机器人查询和操作 > 2.4.5.2. 机器人操作",
    "size": 5501
  },
  {
    "chunk_id": "28",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述",
      "Header 3": "2.4.6. 机器人版本"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述 > 2.4.6. 机器人版本",
    "size": 227
  },
  {
    "chunk_id": "29",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述",
      "Header 3": "2.4.6. 机器人版本",
      "Header 4": "2.4.6.1. 版本状态机"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述 > 2.4.6. 机器人版本 > 2.4.6.1. 版本状态机",
    "size": 843
  },
  {
    "chunk_id": "30",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述",
      "Header 3": "2.4.6. 机器人版本",
      "Header 4": "2.4.6.2. 按钮"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述 > 2.4.6. 机器人版本 > 2.4.6.2. 按钮",
    "size": 487
  },
  {
    "chunk_id": "31",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述",
      "Header 3": "2.4.6. 机器人版本",
      "Header 4": "2.4.6.3. 列表字段"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述 > 2.4.6. 机器人版本 > 2.4.6.3. 列表字段",
    "size": 318
  },
  {
    "chunk_id": "32",
    "metadata": {
      "Header 1": "2. 功能一*AI机器人*",
      "Header 2": "2.4. \\*功能描述",
      "Header 3": "2.4.6. 机器人版本",
      "Header 4": "2.4.6.4. 操作"
    },
    "context_path": "2. 功能一*AI机器人* > 2.4. \\*功能描述 > 2.4.6. 机器人版本 > 2.4.6.4. 操作",
    "size": 2691
  },
  {
    "chunk_id": "33",
    "metadata": {
      "Header 1": "3. 功能二*智能语音任务*",
      "Header 2": "3.1. \\*用户故事"
    },
    "context_path": "3. 功能二*智能语音任务* > 3.1. \\*用户故事",
    "size": 170
  },
  {
    "chunk_id": "34",
    "metadata": {
      "Header 1": "3. 功能二*智能语音任务*",
      "Header 2": "3.2. 流程图"
    },
    "context_path": "3. 功能二*智能语音任务* > 3.2. 流程图",
    "size": 175
  },
  {
    "chunk_id": "35",
    "metadata": {
      "Header 1": "3. 功能二*智能语音任务*",
      "Header 2": "3.3. 界面展示",
      "Header 3": "3.3.1. O端原型图"
    },
    "context_path": "3. 功能二*智能语音任务* > 3.3. 界面展示 > 3.3.1. O端原型图",
    "size": 240
  },
  {
    "chunk_id": "36",
    "metadata": {
      "Header 1": "3. 功能二*智能语音任务*",
      "Header 2": "3.4. \\*功能描述"
    },
    "context_path": "3. 功能二*智能语音任务* > 3.4. \\*功能描述",
    "size": 81
  },
  {
    "chunk_id": "37",
    "metadata": {
      "Header 1": "3. 功能二*智能语音任务*",
      "Header 2": "3.4. \\*功能描述",
      "Header 3": "3.4.1. 任务新建"
    },
    "context_path": "3. 功能二*智能语音任务* > 3.4. \\*功能描述 > 3.4.1. 任务新建",
    "size": 6600
  },
  {
    "chunk_id": "38",
    "metadata": {
      "Header 1": "3. 功能二*智能语音任务*",
      "Header 2": "3.4. \\*功能描述",
      "Header 3": "3.4.2. 任务查询"
    },
    "context_path": "3. 功能二*智能语音任务* > 3.4. \\*功能描述 > 3.4.2. 任务查询",
    "size": 5103
  },
  {
    "chunk_id": "39",
    "metadata": {
      "Header 1": "3. 功能二*智能语音任务*",
      "Header 2": "3.4. \\*功能描述",
      "Header 3": "3.4.3. 任务批次"
    },
    "context_path": "3. 功能二*智能语音任务* > 3.4. \\*功能描述 > 3.4.3. 任务批次",
    "size": 2268
  },
  {
    "chunk_id": "40",
    "metadata": {
      "Header 1": "3. 功能二*智能语音任务*",
      "Header 2": "3.4. \\*功能描述",
      "Header 3": "3.4.4. 任务明细"
    },
    "context_path": "3. 功能二*智能语音任务* > 3.4. \\*功能描述 > 3.4.4. 任务明细",
    "size": 3300
  },
  {
    "chunk_id": "41",
    "metadata": {
      "Header 1": "3. 功能二*智能语音任务*",
      "Header 2": "3.4. \\*功能描述",
      "Header 3": "3.4.5. 陪练对话新增任务模式"
    },
    "context_path": "3. 功能二*智能语音任务* > 3.4. \\*功能描述 > 3.4.5. 陪练对话新增任务模式",
    "size": 83
  },
  {
    "chunk_id": "42",
    "metadata": {
      "Header 1": "3. 功能二*智能语音任务*",
      "Header 2": "3.4. \\*功能描述",
      "Header 3": "3.4.5. 陪练对话新增任务模式",
      "Header 4": "3.4.5.1. 任务模式"
    },
    "context_path": "3. 功能二*智能语音任务* > 3.4. \\*功能描述 > 3.4.5. 陪练对话新增任务模式 > 3.4.5.1. 任务模式",
    "size": 926
  },
  {
    "chunk_id": "43",
    "metadata": {
      "Header 1": "3. 功能二*智能语音任务*",
      "Header 2": "3.4. \\*功能描述",
      "Header 3": "3.4.5. 陪练对话新增任务模式",
      "Header 4": "3.4.5.2. 练习模式"
    },
    "context_path": "3. 功能二*智能语音任务* > 3.4. \\*功能描述 > 3.4.5. 陪练对话新增任务模式 > 3.4.5.2. 练习模式",
    "size": 638
  },
  {
    "chunk_id": "44",
    "metadata": {
      "Header 1": "3. 功能二*智能语音任务*",
      "Header 2": "3.4. \\*功能描述",
      "Header 3": "3.4.6. 任务推送消息"
    },
    "context_path": "3. 功能二*智能语音任务* > 3.4. \\*功能描述 > 3.4.6. 任务推送消息",
    "size": 193
  },
  {
    "chunk_id": "45",
    "metadata": {
      "Header 1": "4. 功能三*陪练机器人优化*",
      "Header 2": "4.1. \\*用户故事"
    },
    "context_path": "4. 功能三*陪练机器人优化* > 4.1. \\*用户故事",
    "size": 191
  },
  {
    "chunk_id": "46",
    "metadata": {
      "Header 1": "4. 功能三*陪练机器人优化*",
      "Header 2": "4.2. 流程图"
    },
    "context_path": "4. 功能三*陪练机器人优化* > 4.2. 流程图",
    "size": 25
  },
  {
    "chunk_id": "47",
    "metadata": {
      "Header 1": "4. 功能三*陪练机器人优化*",
      "Header 2": "4.3. 界面展示",
      "Header 3": "4.3.1. O端原型图"
    },
    "context_path": "4. 功能三*陪练机器人优化* > 4.3. 界面展示 > 4.3.1. O端原型图",
    "size": 225
  },
  {
    "chunk_id": "48",
    "metadata": {
      "Header 1": "4. 功能三*陪练机器人优化*",
      "Header 2": "4.4. \\*功能描述",
      "Header 3": "4.4.1. 对话记录优化",
      "Header 4": "4.4.1.1. 筛选项新增和优化"
    },
    "context_path": "4. 功能三*陪练机器人优化* > 4.4. \\*功能描述 > 4.4.1. 对话记录优化 > 4.4.1.1. 筛选项新增和优化",
    "size": 1062
  },
  {
    "chunk_id": "49",
    "metadata": {
      "Header 1": "4. 功能三*陪练机器人优化*",
      "Header 2": "4.4. \\*功能描述",
      "Header 3": "4.4.1. 对话记录优化",
      "Header 4": "4.4.1.2. 列表新增"
    },
    "context_path": "4. 功能三*陪练机器人优化* > 4.4. \\*功能描述 > 4.4.1. 对话记录优化 > 4.4.1.2. 列表新增",
    "size": 271
  },
  {
    "chunk_id": "50",
    "metadata": {
      "Header 1": "4. 功能三*陪练机器人优化*",
      "Header 2": "4.4. \\*功能描述",
      "Header 3": "4.4.2. 评价优化"
    },
    "context_path": "4. 功能三*陪练机器人优化* > 4.4. \\*功能描述 > 4.4.2. 评价优化",
    "size": 1577
  },
  {
    "chunk_id": "51",
    "metadata": {
      "Header 1": "4. 功能三*陪练机器人优化*",
      "Header 2": "4.4. \\*功能描述",
      "Header 3": "4.4.3. 对话框交互优化"
    },
    "context_path": "4. 功能三*陪练机器人优化* > 4.4. \\*功能描述 > 4.4.3. 对话框交互优化",
    "size": 969
  },
  {
    "chunk_id": "52",
    "metadata": {
      "Header 1": "5. 功能四*模型需求*"
    },
    "context_path": "5. 功能四*模型需求*",
    "size": 116
  },
  {
    "chunk_id": "53",
    "metadata": {
      "Header 1": "6. 其他",
      "Header 2": "6.1. 用户调研"
    },
    "context_path": "6. 其他 > 6.1. 用户调研",
    "size": 195
  }
]


def format_chunk_list_for_prompt(chunk_list: List[Dict[str, Any]]) -> str:
    """
    将chunk_list格式化为JSON字符串，用于提示词
    
    参数:
        chunk_list: chunk元数据列表
        
    返回:
        格式化后的JSON字符串
    """
    try:
        return json.dumps(chunk_list, ensure_ascii=False, indent=2)
    except Exception as e:
        logger.error(f"格式化chunk_list失败: {str(e)}")
        raise


def build_analysis_prompt(chunk_list: List[Dict[str, Any]]) -> str:
    """
    构建PRD文档分析的系统提示词
    
    参数:
        chunk_list: chunk元数据列表
        
    返回:
        完整的系统提示词
    """
    formatted_chunks = format_chunk_list_for_prompt(chunk_list)
    
    prompt_template = """【系统提示词】
你是一个资深的产品分析专家。请分析以下PRD文档的元数据，快速了解文档结构。

【任务】
1. 识别文档类型（功能型/优化型/技术型/流程型）
2. 识别主要模块和章节结构
3. 识别超大chunks和重点主题

【输入】
chunks元数据列表（不含content）：

{chunk_list}

【分析要点】
1. 文档类型判断：
   - 功能型：包含多个新功能模块（如"功能一"、"功能二"）
   - 优化型：主要是现有功能的改进（如"优化"、"改进"）
   - 技术型：侧重技术方案和架构（如"技术方案"、"接口设计"）
   - 流程型：侧重业务流程（如"流程优化"、"审批流程"）

2. 模块识别：
   - 根据context_path的一级标题识别主要模块
   - 统计每个模块的chunks数量
   - 评估模块重要性（chunks数量多=重要性高）

3. 超大chunks识别：
   - size > 3000字节：需要特别关注，可能包含大量配置或表格
   - size > 5000字节：建议分段分析

【输出格式】
```json
{{
  "documentProfile": {{
    "totalChunks": 65,
    "documentType": "功能型需求",
    "typeReason": "文档包含'功能一'、'功能二'等多个功能模块",
    "mainModules": [
      {{
        "name": "引言",
        "chunkRange": "0-16",
        "chunkCount": 17,
        "importance": "medium",
        "topics": ["需求背景", "业务价值", "权限体系"]
      }},
      {{
        "name": "功能一：XX功能",
        "chunkRange": "17-36",
        "chunkCount": 20,
        "importance": "high",
        "topics": ["任务流程", "数据模型", "消息通知", "模式设计"]
      }}
    ],
    "largeChunks": [
      {{
        "chunkId": "16",
        "size": 13480,
        "topic": "权限配置表格",
        "analysisNote": "建议分段分析，重点关注权限一致性"
      }}
    ]
  }}
}}
```"""
    
    return prompt_template.format(chunk_list=formatted_chunks)


def create_prompts(chunk_list: List[Dict[str, Any]], user_query: str = "帮我分析一下") -> List[Dict[str, str]]:
    """
    创建LLM提示词列表
    
    参数:
        chunk_list: chunk元数据列表
        user_query: 用户查询内容，默认为"帮我分析一下"
        
    返回:
        提示词列表，包含system和user角色
    """
    system_prompt = build_analysis_prompt(chunk_list)
    
    return [
        {"role": "system", "content": system_prompt},
        {"role": "user", "content": user_query},
    ]


def analyze_prd_chunks(
    chunk_list: List[Dict[str, Any]],
    user_query: str = "帮我分析一下"
) -> Optional[str]:
    """
    分析PRD文档的chunks元数据
    
    参数:
        chunk_list: chunk元数据列表
        llm_type: LLM类型，默认为DEFAULT_LLM_TYPE
        user_query: 用户查询内容
        
    返回:
        LLM返回的分析结果，如果失败则返回None
    """
    try:
        logger.info(f"开始分析PRD文档，chunks数量: {len(chunk_list)}")
        
        # 初始化LLM
        llm = ChatOpenAI(
            base_url="http://llmgateway.apps01.ali-bj-sit03.shuheo.net",
            api_key="sk-2lIH5_HtQeiXdtkE1UwCoQ",
            model="pub_qwen3-235b-a22b_bailian_0721",
            temperature=0.7,
            timeout=1200,  # 添加超时配置（秒）
            max_retries=1  # 添加重试次数
        )
        
        # 创建提示词
        prompts = create_prompts(chunk_list, user_query)
        
        # 调用LLM - 使用完整的提示词列表
        logger.info("调用LLM进行分析...")
        # 注意：根据LLM接口，可能需要使用messages参数
        # 这里先使用简单的invoke方式，如果需要可以改为使用messages
        system_prompt = prompts[0]["content"]
        user_prompt = prompts[1]["content"]
        full_prompt = f"{system_prompt}\n\n{user_prompt}"
        response = llm.invoke(full_prompt)
        
        if response and hasattr(response, 'content'):
            logger.info("分析完成")
            return response.content
        else:
            logger.warning("LLM返回结果格式异常")
            return None
            
    except Exception as e:
        logger.error(f"分析PRD文档失败: {str(e)}", exc_info=True)
        return None


def main():
    """主函数"""
    # 解析命令行参数
    # 分析PRD文档
    logger.info(f"开始分析PRD文档chunks (共{len(chunk_list)}个chunks)...")
    result = analyze_prd_chunks(
        chunk_list
    )
    
    if result:
        print("\n" + "="*80)
        print("分析结果:")
        print("="*80)
        print(result)
        print("="*80)
    else:
        logger.error("分析失败，未获得结果")
        print("✗ 分析失败，请查看日志获取详细信息")


if __name__ == "__main__":
    main()
