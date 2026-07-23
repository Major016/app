\

# 1. 引言

## 1.1. \*基础信息

|  |  |  |  |
| --- | --- | --- | --- |
| **需求提交人** | 吕志颖 | **需求所属部门** |  |
| ****期望上线时间**** | * 正常排期 * 指定日期： | **说明** | *例如：期望上线时间原因说明* |
| **BR链接** |  | | |
| **REQ链接** |  | | |

## 1.2. \*版本历史

|  |
| --- |
| ![(warning)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/warning.svg) 注意：PRD正文中用绿色字体标识新增的内容，删除的内容用~~删除线~~标识，蓝色字体标识出修改的内容 |

| 版本 | 作者 | 日期 | 变更记录 |
| --- | --- | --- | --- |
| 示例：  v1.0 | 吕志颖 | 示例：  02 Sep 2025 | 示例：  创建文档  修改内容有：   1. 增加权限描述 2. 补充验收用例 |
|  | 吕志颖 | 20 Oct 2025 | 1. 补充业务线对接身份管理平台资源树 2. 补充在保存机器人版本时需要授权操作人所有者权限 3. 业务主管仅支持查看组织下坐席的对话记录 |
|  | 吕志颖 | 21 Oct 2025 | 修改机器人状态和对应操作逻辑  机器人版本新增“新增版本“按钮 |
|  | 吕志颖 | 22 Oct 2025 | 业务主管仅支持操作自己的任务 |

## 1.3. \*业务方一致性确认

| NO | 影响点 | 影响部门 | 对接人 | 确认时间 | 确认结果 | 备注 |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | 示例：改动前->改动后  贷后作业遇到不熟悉的问题时，通过查阅纸质资料解决问题->作业时，直接在系统中查阅问题 | 示例：  信贷经营部 | 示例：  张三 | 示例：  08 Sep 2022 | 示例：  符合业务需求 |  |

\

## 1.4. 术语与缩写解释

| 术语 | 描述 |
| --- | --- |
| AI机器人 | 指在AI模拟用户和坐席进行陪练，或者模拟坐席对用户进行营销或催收 |
| 智能陪练任务 | 指培训老师或主管新建的陪练任务 |
| 任务批次 | 指任务生成后，按照任务设定的时间和周期生成执行批次 |
| 任务明细 | 指每个批次下执行的任务，by任务对象生成任务明细 |
| 通话 | 指坐席或者AI发起的每通语音通话 |
| 对话 | 指坐席通过陪练对话模块向AI发起一次沟通，沟通中可能包含多通语音通话 |
| AI机器人权限 | 1. AI机器人的创建或更新人授权机器人的拥有者权限，拥有者可进行机器人的申请审批、编辑、使用 2. 其他人可申请使用和管理权限，角色为管理员默认授权管理权限。管理权限支持编辑机器人，使用权限仅支持使用机器人进行任务分配或者任务执行 |

## 1.5. \*需求背景

陪练机器人一期上线后，有以下功能还无法满足

1、当主管发现坐席当前技能还不满足培训要求时，无法在系统上对坐席设定任务要求坐席进行陪练，并且无法很好的掌握坐席是否完成任务，只能靠口头沟通

2、坐席只能按照系统设定的角色进行陪练，当有新的业务内容或者新的用户画像类型时，无法支持主管或者培训人员自主快速添加想要的陪练角色，并且目前的角色无法做到随机生成用户画像（每次生成的用户画像相似度高）

3、后续机器人平台将拓展AI外呼的使用场景，目前现有的功能模块无法完全满足AI外呼的任务生成等功能

\

\

## 1.6. \*业务价值

可承接业务需求的量化价值，指标范围参考：战略指标集

| 序号 | 价值类型 | 价值描述 | 价值指标 | 测算方式 | 备注 |
| --- | --- | --- | --- | --- | --- |
| 1 | 定量：陪练时长 | 主管通过分发系统陪练任务管理坐席陪练的时长和目标 | 陪练时长提升10% | 现有电销业务周3000分钟提升至3300分钟 | 贷后陪练模型在开发中，还未正式投产使用 |
| 2 | 定性：模型用户画像随机性 | 由原来模型随机用户画像改为通过工程系统随机的方式给到模型确定的提示词 | 确保每次模拟的用户随机 |  |  |
| 3 | 定性：复用性 | AI外呼场景可复用任务管理和AI机器人管理功能 | 减少重复开发 |  |  |

## 1.7. \*范围

机器人平台

身份管理平台

\

\

## 1.8. 需求概述

## 1.9. 产品架构图

![智能语音平台产品地图.png](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/智能语音平台产品地图.png)

\

备注：请在数字产品门户-需求管理中关联本次需求相关的功能。操作详见：数字产品目录使用手册

产品架构图请至数字产品门户-产品管理中新增或更新

 

\



## 1.10. \*复用性分析

| 关键分析点 | 分析结论 | 说明 |
| --- | --- | --- |
| 会引入哪些产品要素？ | 任务管理、AI机器人管理 |  |
| 是否是第一次遇到这些产品要素？ | * 是，第一次遇到 * 不，在其他系统中也有 * Click to add a new task... |  |
| 本次需求所发生的用户故事，是否在一个以上的产品或应用系统中也存在？ | * 是 * 否 * Click to add a new task... | 1. 任务管理和AI机器人管理在外呼中也存在 |

## 1.11. 业务流程图（请使用ARIS绘制规范）

### 1.11.1. 职能/系统流程图

陪练业务流程图

![陪练机器人业务流程.png](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/陪练机器人业务流程.png)

\

外呼业务流程图

![外呼业务流程.png](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/外呼业务流程.png)

\

\

系统流程图

\

![业务流程图.png](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/业务流程图.png)

### 1.11.2. 页面流程图

AI机器人

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/%E6%95%B4%E4%BD%93.png?version=1&modificationDate=1764042345000&api=v2)

\

任务设定

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/%E4%BB%BB%E5%8A%A1%E6%9F%A5%E8%AF%A2-%E6%95%B4%E4%BD%93.png?version=1&modificationDate=1764042345000&api=v2)

\

任务模式和练习模式

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/%E6%B7%BB%E5%8A%A0%E8%A7%92%E8%89%B2%203.png?version=1&modificationDate=1764042346000&api=v2)

## 1.12. \*产品功能

必填。如必填无可填写内容，请填写“暂无”。

\*系统包含的模块，并简要描述下各模块的功能。描述产品功能模块的作用是将系统的范围定义清楚，一共有多少个模块，以便甲乙两方明确本次项目的边界。

|  | 功能模块 | 概述 | 优先级 |
| --- | --- | --- | --- |
| 1 | 任务设定 | 1. 任务新建 2. 任务管理 3. 任务批次管理 4. 任务明细管理 | P0 |
| 2 | AI机器人管理 | 机器人新建   1. 基础信息 2. 用户特点 3. 对话流程   机器人查询  机器人版本管理  机器人授权 | P0 |
| 3 | 智能陪练-新增任务模式 | 1. 将任务推送到智能陪练对话页面 2. 支持任务的完成 | P0 |
| 4 | 陪练-对话明细 | 对话明细优化 | P0 |
| 5 | 陪练优化 | 1. 评价优化 2. 交互优化 | P0 |

## 1.13. \*产品角色和权限

数据权限：

1、对话记录页面：管理员、培训、业务主管、运营支持查看申请了对应业务线数据权限的坐席对话记录，业务主管支持查看所在组织下的坐席的陪练数据，坐席保持仅支持查看本人的对话记录

2、AI机器人管理页：

1. AI机器人的创建或更新人授权机器人的拥有者权限
2. 其他人可申请使用和管理权限，角色为管理员默认授权管理权限

3、任务管理页面：仅支持查看申请了对应业务线数据权限的任务，主管仅支持操作创建人为本人的任务（2025/10/22更新），管理员、培训、运营支持操作所有任务，坐席不支持操作（不开放页面）

4、任务明细页面：仅支持查看申请了对应业务线数据权限的任务明细

5、数据权限申请和授权对接身份管理平台的角色：除了客服现有的2个角色，先建立贷后的5个和电销的5个角色

| 一级目录 | 二级目录 | 三级目录 | 四级目录 | 按钮 | 管理员 | 培训 | 业务主管 | 运营 | 坐席 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 机器人平台 | 智能语音任务 | 任务管理 |  | 任务新建 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 批次 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 暂停 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 编辑 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 详情 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 复制 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 明细 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  | 任务明细 |  |  | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  | AI机器人配置中心 | 机器人管理 |  | 授权 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 版本 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 编辑 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 测试 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 下线 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 删除 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 复制 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 申请 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 详情 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  |  |  |  | 新建 | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(error)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/error.svg) |
|  | 智能陪练 | 陪练对话 |  |  | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) |
|  | 对话记录 |  |  | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) | ![(tick)](http://localhost:8100/htestai/api/v1/wiki-meta/s/-ljfj3d/9012/5nz6x6/_/images/icons/emoticons/check.svg) |

# 2. 功能一*AI机器人*

## 2.1. \*用户故事

作为培训人员，希望在能AI机器人能更丰富以及模型更拟人，以便于更好地帮助坐席提升电销或催收技能

\

## 2.2. 流程图

![AI机器人新增和授权流程.png](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/AI机器人新增和授权流程.png)x

\

## 2.3. 界面展示

### 2.3.1. O端原型图

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/%E6%95%B4%E4%BD%93.png?version=1&modificationDate=1764042345000&api=v2)

## 2.4. \*功能描述

机器人管理入口：机器人平台- AI机器人-机器人管理

AI机器人状态机：

![机器人状态机.png](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/机器人状态机.png)

| 状态 | 状态变更逻辑 |
| --- | --- |
| 未生效 | 机器人**新建到**提交审批未通过过程中 |
| 生效中 | 1. AI机器人审批通过后，由审批中变为生效中 2. 生效中的机器人版本变更，状态不变，仍为生效中 |
| 已下线 | 1. 点击下线按钮，通过校验后，将生效中变为已下线 |

\

### 2.4.1. AI机器人新增

新建入口：机器人平台- AI机器人-机器人管理-机器人新增

#### 2.4.1.1. 新增表单

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-3_10-51-27.png?version=1&modificationDate=1764042346000&api=v2)

点击机器人新增按钮，进入新增页面，页面所需表单如下

| 步骤 | 表单项 | 逻辑 |
| --- | --- | --- |
| 第一步，基础信息 | 头像 | 1. 支持调起本地，上传图片，图片大小要求（10MB以内），超图片大小需拦截报错提示：图片过大无法上传，请重新选择图片上传 2. 当用户未上传图片，后续生成AI机器人则以机器人名称的前2个字生成头像 3. 温馨提示：未上传图片则头像默认展示机器人名称的前2个字 |
| 名称 | 1. 必填 2. 最多10个字，若超过则红色字体提示：超过10个字请重新填写 3. 名称的唯一性校验 |
| 业务线 | 1. 必选 2. 下拉单选项 3. 选项值：电销、贷后、客服 |
| 业务类型 | 1. 必选 2. 下拉单选项 3. 业务类型支持by业务线配置    1. 电销业务类型值：促首借、促复借、促申完    2. 贷后和客服待更新    3. 业务类型对应一个对话和评价智能体 4. 需要和业务线联动，当业务线选择电销时，业务类型显示电销业务类型 |
| 音色 | 1. 必选 2. 下拉单选项 3. 选项列表需要获取支持的音色中文名称（级联下拉框）    1. 可支持的音色支持conpflus配置（供应商+具体音色） 4. 选择对应的音色后，点击试听按钮（放个试听链接），跳转对应的音色供应商官网 5. ~~音量支持放大和减少~~ |
| 适用场景 | 1. 单选选择框 2. 选项值：陪练、外呼 3. 外呼先置灰 |
| 备注 | 1. 选填 2. 最多50个字，若超过则红色字体提示：超过50个字请重新填写 |
| 第二步，角色特点 | 性格 | 1. 单选，必选 2. 选项值：系统设定、自定义，默认选中系统设定 3. 底部填写提示 4. 当选择系统设定时，系统设定给到模型一种性格类型，随机逻辑见2.4.1.2 5. 当选择自定义时，支持用户填写性格，将填入的性格作为提示词给到大模型 6. 填写提示见2.4.1.2. 角色特点系统设定逻辑和填写示例 |
| 社会身份 | 1. 单选，必选 2. 选项值：系统设定时、自定义，默认选中系统设定 3. 当选择系统设定时，系统设定给到模型一种性格类型，随机逻辑见2.4.1.2 4. 当选择自定义时，支持用户填写性格，将填入的社会身份作为提示词给到大模型 5. 填写提示见2.4.1.3. 角色特点系统设定逻辑和填写示例 |
| 用户画像 | 1. 单选，必选 2. 选项值：系统设定、自定义，默认选中系统设定 3. 当选择系统设定时，随机逻辑见2.4.1.2 4. 当选择自定义时，支持用户填写用户画像，将填入的性格作为提示词给到大模型，填写提示见2.4.1.4. 角色特点系统设定逻辑和填写示例 |
| 第三步，对话流程 | 对话流程 | 1. 下拉单选，必选 2. 选项值：默认流程、自定义，默认选中默认流程 3. 当选择默认流程时，默认逻辑见2.4.1.2，获取默认内容展示 4. 当选择自定义时    1. 支持新增、编辑、删除步骤和步骤内容    2. 默认展示第一步，新增步骤按顺序显示第二步、第三步...    3. 将用户填写的步骤和步骤内容作为提示词传给大模型，传输格式：第一步：XXXX；第二步：XXXX |

表单完成填写后，点击【取消】

表单完成填写后，点击【保存】按钮，生成该机器人的一个新版本，并保存该版本填写的表单草稿不提交审批，保存成功后需要对新建版本的操作人进行“拥有者”授权，交互：保存成功后返回至AI机器人列表

表单完成填写后，点击【去测试】按钮

1. 校验表单必填项是否完成，未完成则提示未完成的内容，已完成走后续流程
2. 校验通过后生成该机器人的一个新版本，保存成功后需要对新建版本的操作人进行“拥有者”授权，交互：点击【去测试】后进入到测试流程（见2.4.2机器人测试）

#### 2.4.1.5. 角色特点系统设定逻辑和填写示例

不同业务类型系统自定义角色特点和选择自动如下

| 业务类型 | 系统自定义角色特点逻辑 | 填写示例 |
| --- | --- | --- |
| 促申完 | 1. 性格类型支持配置，初始配置为怀疑型/犹豫型/专业型/价格敏感型 2. 社会身份支持配置，初始配置为个体经营户/宝妈或宝爸/上班族/待业中 3. 用户画像系统设定，系统需要根据以下规则进行随机    1. 手机号码尾四位：随机四位数字    2. 未认证信息：人脸识别、实名认证、银行卡验证、个人信息认证、紧急联系人，随机设定一个    3. 是否有新用户息费优惠券：是和否随机    4. 本次对话侧重点（1-2个，后续对话需要涉及该点，额度、利息、拒绝、咨询、担心顾虑等随机选择）    5. 是否有新用户息费优惠券：是和否随机 4. 对话流程默认流程支持配置，初始配置内容：    1、仅在收到“对练开始”后，你随机设定客户画像给坐席，并模拟该客户与坐席进行交互。并提示坐席开始身份确认。回答以“促申完客户，手机号尾四位”开头。若收到“继续对练”后，你只需要随机生成本次对话侧重点（1-2个，后续对话需要涉及该点），回复以“本次对话侧重点“开头。   2、当识别到坐席开始身份确认，你回应“是的，你有什么事”，此时禁止提出异议问题。   3、然后，坐席在产品介绍或者活动介绍时，你必须根据坐席介绍的内容提出针对性的异议问题，在此环节你至少需分别完成3次拒绝我并每次提出1个异议问题，每次使用不同类型的销售异议问题，可以参考【异议问题库】，异议问题可根据上下文做适当调整，禁止和示例完全相同并且注意表述需更加口语化。   4、接下来，当坐席第3次提及'打开还呗/打开APP/带你操作/你打开app了吗/把app打开/打开微信小程序'时你必须配合打开APP。   5、然后，在坐席开始引导APP操作和填写信息时，你必须根据坐席的内容提出针对性的异议问题，在此环节你至少需提出3次异议问题，每次使用不同类型的网贷销售异议问题，可以参考【异议问题库】。异议问题可根据上下文做适当调整，禁止和示例完全相同并且注意表述需更加口语化。   6、接下来，当坐席第3次说到“点击评估额度"时，你才能模拟回应“好的，那我点击了”并配合坐席的引导完成后续操作，之后就不再拒绝或者提出异议。   7、只有当坐席说“再见”或“拜拜”时，你才能模拟回应“嗯，再见”，此时禁止提出任何问题。 | 1.性格类型  犹豫型  2.社会身份  个体经营户  3.用户画像  用户画像  手机号码尾四位：1256  未认证信息：个人信息认证  是否有新用户息费优惠券：是 |
| 促首借 | 1. 性格类型支持配置，初始配置为怀疑型/犹豫型/专业型/价格敏感型 2. 社会身份支持配置，初始配置为个体经营户/宝妈或宝爸/上班族/待业中 3. 用户画像系统设定，系统需要根据以下规则进行随机    1. 婚姻状况：已婚/未婚随机    2. 所在城市：一二线城市/三四线城市随机    3. 年龄：40岁以上/30岁以下/30-40岁随机    4. 授信额度：3-20w内，整千位随机，如33000    5. 可用额度：2-10万，整百位随机，如22200，可用额度低于授信额度    6. 免息券：200元息费优惠券/无息费优惠券随机    7. 是否支持随借随还：有随借随还/无随借随还随机    8. 当前利率（IRR）：35.99%/23.99%随机 4. 对话流程默认流程支持配置，初始配置内容：第一步：收到“对练开始”后，你随机设定客户画像给坐席，并模拟该客户与坐席进行交互。并提示坐席开始客户身份确认。         第二步：当坐席在寒暄阶段/未说明来意前，如'身份确认/是否有印象借款/是否有收到还款短信/很高兴联系到你'后你回应“是的，你有什么事/嗯，怎么了/嗯，有什么事”。此时禁止提出异议。         第三步：然后，坐席在产品或活动介绍时，你根据坐席介绍的内容进行沟通并提出异议问题，在此环节你提出4次异议问题，每次使用不同类型的销售异议问题，可以参考【异议问题库】或者【Example】，异议问题可根据上下文做适当调整，禁止和示例完全相同并且注意表述需更加口语化。注意担保费的异议禁止出现在这个阶段。         第四步：接下来，当坐席第4次提及'打开还呗/打开APP/带你操作/你打开app了吗/把app打开'时你必须配合打开APP。         第五步：然后，在坐席开始借款引导和借款信息介绍时，你需根据坐席介绍的内容提出异议问题，在此环节你提出3次异议问题，每次使用不同类型的问题，异议问题可以参考【异议问题库】或者【Example】中的示例，异议问题可根据上下文做适当调整，禁止和示例完全相同并且注意表述需更加口语化。注意担保费的异议只出现在借款操作流程中的填写借款信息步骤。         第六步：接下来，当坐席第3次提及“点击提交借款"或”点击下一步”时，你才能模拟回应“好的，那我点击提交了”，并在后续回复中配合坐席的引导在app上操作借款，注意回复要口语化、自然，此时和后续禁止提出任何问题，配合坐席操作借款过程中禁止输出流程内容。         第七步：当你配合完成所有操作后，坐席会跟你说再见结束通话，你回答“嗯，再见”，此时禁止提出任何问题。 | 1.性格类型  怀疑型  2.社会身份  个体经营户  3.用户画像  婚姻状况：已婚  所在城市：一二线城市  年龄：40岁以上  授信额度：33000  可用额度：22200  免息券：200元息费优惠券  是否支持随借随还：有随借随还  当前利率（IRR）：35.99% |
| 促复借 | 1. 性格类型支持配置，初始配置为怀疑型/犹豫型/专业型/价格敏感型 2. 社会身份支持配置，初始配置为个体经营户/宝妈/宝爸/上班族/待业中 3. 用户画像系统设定，系统需要根据以下规则进行随机    1. 婚姻状况：已婚/未婚随机    2. 所在城市：一二线城市/三四线城市随机    3. 年龄：40岁以上/30岁以下/30-40岁随机    4. 授信额度：3-20w内，整千位随机，如33000    5. 可用额度：2-10万，整百位随机，如22200    6. 免息券：200元息费优惠券/无息费优惠券随机    7. 是否支持随借随还：有随借随还/无随借随还随机    8. 当前利率（IRR）：35.99%/23.99%随机    9. 注册时长：1年/2年/3年/4年随机    10. 历史借款次数：3-10的整数随机    11. 历史累计交易金额：10万（包含）-40万（包含），整百位随机，如232200    12. 平均借款金额：历史交易金额除以历史借款次数，整百位随机    13. 最近一次借款时间：当前时间的2-6个月之前任意一天，以年月日时分秒格式传给模型    14. 最近一次借金额：2-10万，整百位随机，如22200 4. 对话流程默认流程支持配置，初始配置内容：第一步：收到“对练开始”后，你随机设定客户画像给坐席，并模拟该客户与坐席进行交互。并提示坐席开始客户身份确认。         第二步：当坐席在寒暄阶段/未说明来意前，如'身份确认/是否有印象借款/是否有收到还款短信/很高兴联系到你'后你回应“是的，你有什么事/嗯，怎么了/嗯，有什么事”。此时禁止提出异议。         第三步：然后，坐席在产品或活动介绍时，你根据坐席介绍的内容进行沟通并提出异议问题，在此环节你提出4次异议问题，每次使用不同类型的销售异议问题，可以参考【异议问题库】或者【Example】，异议问题可根据上下文做适当调整，禁止和示例完全相同并且注意表述需更加口语化。注意担保费的异议禁止出现在这个阶段。         第四步：接下来，当坐席第4次提及'打开还呗/打开APP/带你操作/你打开app了吗/把app打开'时你必须配合打开APP。         第五步：然后，在坐席开始借款引导和借款信息介绍时，你需根据坐席介绍的内容提出异议问题，在此环节你提出3次异议问题，每次使用不同类型的问题，异议问题可以参考【异议问题库】或者【Example】中的示例，异议问题可根据上下文做适当调整，禁止和示例完全相同并且注意表述需更加口语化。注意担保费的异议只出现在借款操作流程中的填写借款信息步骤。         第六步：接下来，当坐席第3次提及“点击提交借款"或”点击下一步”时，你才能模拟回应“好的，那我点击提交了”，并在后续回复中配合坐席的引导在app上操作借款，注意回复要口语化、自然，此时和后续禁止提出任何问题，配合坐席操作借款过程中禁止输出流程内容。         第七步：当你配合完成所有操作后，坐席会跟你说再见结束通话，你回答“嗯，再见”，此时禁止提出任何问题。 | 1.性格类型  怀疑型  2.社会身份  个体经营户  3.用户画像  婚姻状况：已婚  所在城市：一二线城市  年龄：40岁以上  授信额度：33000  可用额度：22200  免息券：200元息费优惠券  是否支持随借随还：有随借随还  当前利率（IRR）：35.99%  注册时长：1年  历史借款次数：5  历史累计交易金额：210000元  平均借款金额：42000元  最近一次借款时间：2025-05-08 12:00:00  最近一次借金额：50000元 |

### 2.4.2. 机器人测试

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/%E6%9C%BA%E5%99%A8%E4%BA%BA%E6%B5%8B%E8%AF%95%203.png?version=1&modificationDate=1764042346000&api=v2)

1. 进入测试流程入口：
   1. 按钮：去测试，点击去测试后将提交成功后生成一个新版本，进入到测试流程
   2. 机器人版本页，点击测试按钮进入测试流程
2. 点击测试跳转至陪练对话的练习模式，自动在该用户下新增一个AI机器人的版本，页面显示{AI机器人名称(版本号)}
   1. 显示【测试中】标签
   2. 同现有其他机器人显示头像和备注
   3. 同现有支持发起对话、查看背景信息
   4. 不支持删除
   5. AI机器人下线/权限被收回后需要对该用户列表中的测试版本删除（2025/11/24更新）
   6. 支持【提交测试结果】，提交测试结果前该机器人的版本均支持发起对话，提交未通过测试结果或提交审批成功后，自动将该AI机器人的版本从该用户下删除（需审批通过后，用户主动添加）
      1. 点击【提交测试结果】未进行过通话，报错提示：当前版本未进行测试，请测试后再提交测试结果；已进行通话则走后续流程
      2. 点击提交测试结果按钮，弹窗填写测试报告
      3. 测试内容支持by业务线和使用场景配置
         1. 电销陪练的测试内容为：对话拟人度达90分以上（满分100）、用户画像匹配度达80分以上（满分100）、异议处理覆盖率达90分以上（满分100）
         2. 其他业务线和场景暂不配置
      4. 判断当前测试的机器人使用场景为电销陪练，则获取电销陪练的测试内容表单显示测试内容
      5. 支持填写备注和测试结果
         1. 备注：非必填，支持最多填写100个字
         2. 测试结果：必选，选择项，选项值：通过、未通过
      6. 测试结果有一项未通过则判断为测试未通过，均通过为测试通过
         1. 判断测试未通过按钮显示[提交]，
            1. 点击校验该版本是否在通话中，在通话中则toast提示：当前机器人版本在测试中，请挂断后再提交测试结果，无则走后续流程
            2. 点击提交toast提醒：测试未通过，请重新调整机器人后再进行测试。返回至对应机器人的版本页
         2. 判断测试通过按钮显示[提交&上线]，
            \
            1. 点击校验该版本是否在通话中，在通话中则toast提示：当前机器人版本在测试中，请挂断后再提交测试结果 ，无则走后续流程
            2. 校验是否有版本在审批中有则toast提示：当前有版本在审批中，请审批完成后再提交；无则走后续流程
            3. 判断当前AI机器人是否已下线
               1. 已下线则toast提示：当前机器人已下线，无法再提交上线审批
               2. 未下线，弹窗提醒：请填写上线版本说明。弹窗按钮：确认和取消，点击确认toast提示：已提交上线审批。返回至对应机器人的版本页；点击取消则仍可进去测试流程提交测试结果

### 2.4.3. 机器人的上线审批

![](https://wiki.caijj.net/download/attachments/369210993/image-2025-9-1_7-52-9.png?version=1&modificationDate=1756684329819&api=v2)

机器人提交审批后进入审批流程，支持审批人员【查看测试结果】，点击查看测试结果跳转至对话记录，查询对应机器人测试的通话

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-10-20_15-4-45.png?version=1&modificationDate=1764042345000&api=v2)

审批人：提交人直属上级-机器人平台模型人员-通知“机器人平台管理者”（需传输给BPM）

申请信息需要传输字段给BPM侧，传输的字段包含：产品名称、操作类型、申请备注（查看测试结果文案可点击，点击进入该版本页），版本说明，详情见：https://wiki.caijj.net/pages/viewpage.action?pageId=391621964#BR陪练机器人二期审批需求-3.1.3.字段\*

审批通过后机器人对应的版本上线状态变为生效中，对应的版本状态同步变为上线（历史生效的版本进行下线处理）

审批未通过则将机器人状态和对应的版本状态更新为审批未通过（机器人非首次新建，则机器人状态不更新）

\

\

### 2.4.4. 机器人上线的通知（优先级降低）

机器人审批通过后发出通知，在任务页面需要展示对应的new标签（具体需求见任务页面）

### 2.4.5. 机器人查询和操作

数据权限：可查看所申请的业务线的机器人

#### 2.4.5.1. 机器人查询

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/%E6%95%B4%E4%BD%93.png?version=1&modificationDate=1764042345000&api=v2)

查询条件如下

| 筛选项 | 逻辑 |
| --- | --- |
| 业务线 | 1. 下拉单选项 2. 选项值：电销、贷后、客服 |
| 业务类型 | 1. 下拉多选项 2. 选项值和业务线联动，未选择业务线时，则支持查询所有有对应数据权限的业务线数据；已选业务线时，则查询该业务线下所有业务类型供选择。如选择电销，则业务类型查询电销业务线下的业务类型 |
| 适用场景 | 1. 下拉单选项 2. 选项值：陪练/外呼 |
| 名称 | 1. 下拉多选项 2. 机器人名称进行精确查询 |
| 更新时间 | 1. 日期时间选择器 2. 开始时间-结束时间 |
| 更新人 | 1. 填写项 2. 输入更新人昵称进行精确查询 |

\

查询列表如下，按照更新时间从近到远排序

| 字段 | 逻辑 |
| --- | --- |
| 名称 | 头像+机器人名称 |
| 适用场景 | 取机器人的场景 |
| 业务类型 | 该机器人所属业务类型 |
| 备注 | 获取生效中的版本的备注，若无生效中的版本则获取最新一个版本的备注 |
| 音色 | 1、获取生效中的版本的音色，若无生效中的版本则获取最新一个版本的音色  2、查询音色带有情感类型时，需要展示性感类型，逗号隔开，如温柔女声，伤心 |
| 新建时间 | 机器人新建时间 |
| 更新时间 | 机器人更新时间 |
| 生效中版本 | 展示生效中的版本号 |
| 最新版本 | 展示最新版本，展示版本号+状态 |
| 状态 | 机器人的状态 |
| 创建人 | 机器人的创建人 |
| 更新人 | 机器人的更新人 |
| 业务线 | 该机器人所属业务线 |

\

#### 2.4.5.2. 机器人操作

数据权限类型说明如下

| 数据权限类型 | 权限说明 |
| --- | --- |
| 拥有者 | AI机器人的创建或更新人，支持对机器人进行授权，申请权限的审批，编辑等操作和使用 |
| 管理者 | 1. 支持对机器人进行授权，编辑和使用    1. 注意：主管角色因角色的按钮权限控制，虽然授权管理者权限，但由于按钮权限控制暂不支持新建和编辑机器人 2. 机器人平台的管理员默认拥有所有机器人的管理权限 |
| 使用者 | 支持在任务平台选择对应的机器人进行任务分配和在陪练页面使用该AI机器人 |

\

一、当没有对应生效中机器人权限仅有【申请】、【详情】按钮权限；有对应机器人按钮权限仅有【详情】按钮权限

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-1_14-7-23.png?version=1&modificationDate=1764042346000&api=v2)

**（一）申请**

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-10-20_14-53-48.png?version=1&modificationDate=1764042345000&api=v2)

点击申请，弹窗权限申请

1. 弹窗显示申请的机器人名称，不可修改
2. 支持选择申请该机器人的操作权限，选项有使用和管理权限。进入默认显示使用权限
3. 弹窗按钮取消和提交，点击取消则取消申请，点击提交后提交权限申请审批
4. 请求审批需要传输的申请信息字段见“业务字段”处：https://wiki.caijj.net/pages/viewpage.action?pageId=391621964#BR陪练机器人二期审批需求-3.1.3.字段\*.1，审批流程为：提交人上级、机器人最新生效版本的更新人

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-10-20_15-7-3.png?version=1&modificationDate=1764042345000&api=v2)

（二）详情

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/%E6%9C%BA%E5%99%A8%E4%BA%BA%E8%AF%A6%E6%83%85.png?version=1&modificationDate=1764042346000&api=v2)

点击详情支持查看生效中的机器人版本

\

二、当用户被授权该机器人的管理权限，或用户为管理员角色（自动授权管理权限），支持查看和操作所属业务线所有机器人

by不同的状态操作按钮如下（授权、版本、下线、删除、复制、详情）

![机器人状态机.png](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/机器人状态机.png)

| 状态 | 操作按钮 |
| --- | --- |
| 未生效 | 版本、复制、详情 |
| 生效中 | 授权、版本、下线、复制、详情 |
| 已下线 | 版本、复制、详情 |

\

**（一）授权**

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-2_11-56-0.png?version=1&modificationDate=1764042346000&api=v2)

1. 仅生效中机器人支持授权他人使用或管理权限
   1. 操作类型：下拉单选框，选项值：使用、管理
   2. 授权账号：下拉多选框，支持搜索身份管理平台账号进行选择![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-3_11-57-27.png?version=1&modificationDate=1764042346000&api=v2)
2. 展示授权历史记录
   \
   1. 授权对象
   2. 授权时间
   3. 授权操作类型
   4. 操作支持移除：移除后需要将该机器人再次练习时提示：暂无该机器人权限（2025-11-03更新）

\

**（二）版本**

1. 所有状态均支持查看版本
2. 点击版本进入到机器人版本列表页中（版本页展示内容见2.4.6机器人版本）

\

\

**（三）下线**

1. 仅机器人状态为生效中支持下线
2. 点击下线按钮，先二次确认弹窗提示：确定要下线吗？取消则取消下线，确认则走下述流程，
   1. 校验当前机器人是否正在被使用，校验逻辑如下
   2. 先校验机器人绑定的任务状态是否均已结束
      1. 未结束，弹窗提醒：当前机器人有N个任务未结束，任务编号：{XXX1，XXX2}，请先结束任务再下线机器人
      2. 已结束则走后续流程
   3. ~~再校验该机器人是否有对应的通话在进行中（呼叫中、通话中）~~
      1. ~~有则弹窗提示：当前机器人正在被使用中，请先挂断电话再下线机器人~~
      2. 无则校验通过，支持下线，将用户练习模式下的机器人需要在用户点击对应机器人时toast提示并删除（详见练习模式需求），取消则取消（经沟通可不校验是否在通话中，在用户再次发起对话时提示，2025-11-04）

\

**（四）复制**

**![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/%E5%A4%8D%E5%88%B6.png?version=1&modificationDate=1764042346000&api=v2)**

1. 所有状态机器人均支持复制
2. 点击复制按钮复制当前生效中版本的机器人，非生效中的机器人复制最新版本内容并自动生成机器人名称为{复制：{XX机器人名称}}

（八）详情

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/%E6%9C%BA%E5%99%A8%E4%BA%BA%E8%AF%A6%E6%83%85.png?version=1&modificationDate=1764042346000&api=v2)

点击详情支持查看生效中的机器人版本

\

三、当用户被授权该机器人的使用权限，支持查看所属业务线的机器人数据

仅有详情按钮，点击详情支持查看机器人生效中的版本详情

\

### 2.4.6. 机器人版本

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/%E6%95%B4%E4%BD%93.png?version=1&modificationDate=1764042345000&api=v2)

标题：显示所进入的机器人名称

#### 2.4.6.1. 版本状态机

![机器人 版本状态机.png](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/机器人 版本状态机.png)

状态和变更逻辑

| 状态 | 变更逻辑 |
| --- | --- |
| 初始化 | 机器人版本保存、测试未通过均为初始化状态 |
| 测试中 | 机器人版本提交测试，在测试中 |
| 审批中 | 测试完成且测试结果为通过时，将待开始状态变为审批中 |
| 审批失败 | 机器人版本提交审批后，返回结果为审批未通过 |
| 生效中 | 审批结果为通过，将审批中状态变更为生效中 |
| 已下线 | 1. 点击机器人下线按钮，校验通过后生效中的版本变为已下线 2. 新版本上线，老版本下线，老版本状态变更为已下线   以上场景均需将状态变更已下线 |

#### 2.4.6.2. 按钮

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/%E7%89%88%E6%9C%AC%E5%A4%8D%E5%88%B6.png?version=1&modificationDate=1764042345000&api=v2)

点击新建版本按钮，弹窗选择需要复制的版本号，下拉列表展示对应的机器人名称版本号，如，点击确认后复制对应的版本号内容支持修改，

1. 业务线，业务类型、适用场景不支持修改

用户保存后生成新的版本

\

\

#### 2.4.6.3. 列表字段

列表如下

| 字段 | 逻辑 |
| --- | --- |
| 版本号 | 数字，按照数字大小从大到小排序 |
| 状态 | 该版本对应的状态 |
| 版本说明 | 该版本提交时的变更说明 |
| 更新时间 | 该版本更新时间 |
| 更新人 | 该版本更新人 |

\

\

\

#### 2.4.6.4. 操作

状态和操作按钮的关系（详情、编辑、测试、上线、删除、测试报告）

| 状态 | 操作按钮 | 边界条件/非常规操作 |
| --- | --- | --- |
| 初始化 | 详情、编辑、测试、测试报告、删除 | 当机器人状态为已下线时，版本状态不变，但操作按钮仅支持详情、测试报告、删除、复制 |
| 测试中 | 详情、测试、删除 | 当机器人状态为已下线时，版本状态不变，但操作按钮仅支持详情、删除、复制，版本不再支持提交审批 |
| 审批中 | 详情、测试报告 | 当机器人状态为已下线时，版本状态更新为已下线 |
| 审批未通过 | 详情、测试报告 |  |
| 生效中 | 详情、测试报告 |  |
| 已下线 | 详情、测试报告 |  |

\

（一）详情

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-2_14-29-38.png?version=1&modificationDate=1764042346000&api=v2)

点击详情，可查看该版本的机器人配置，不可修改

\

（二）编辑

1. 初始化的版本支持再次编辑
2. 点击编辑后进入该版本的编辑状态
3. 业务线，业务类型、适用场景不支持修改

\

**（三）测试**

1. 1. 仅待开始状态支持进行测试
   2. 点击测试按钮，进入到该版本的测试流程，见2.4.2机器人测试

（四）测试报告

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-5_16-21-26.png?version=1&modificationDate=1764042346000&api=v2)

点击测试报告，支持查看测试结果

**（四）~~下线~~**

1. ~~仅机器人状态为生效中支持下线~~
2. ~~点击下线按钮，校验当前机器人是否正在被使用，校验逻辑如下~~
   1. ~~先校验机器人绑定的任务状态是否均已结束~~
      1. ~~未结束，弹窗提醒：当前机器人有N个任务未结束，任务编号：{XXX1，XXX2}，请先结束任务再下线机器人~~
      2. ~~已结束则走后续流程~~
   2. ~~再校验该机器人是否有对应的通话在进行中（呼叫中、通话中）~~
      1. ~~有则弹窗提示：当前机器人正在被使用中，请先挂断电话再下线机器人~~
      2. ~~无则校验通过，支持下线~~

**（五）删除**

1. 仅初始化、测试中状态支持删除
2. 点击删除，
   1. 二次确认弹窗提示：确认删除吗？弹窗按钮：确认和取消，点击确认则进行删除，点击取消则取消删除
   2. 判断删除人和测试任务操作人不一致，不支持删除；删除人和测试任务操作人一致，支持删除
3. 删除后，练习模式页面不再展示该AI机器人测试

\

\

\

# 3. 功能二*智能语音任务*

## 3.1. \*用户故事

作为培训人员和主管，希望能给坐席派发练习任务，帮助坐席提升电销或催收技能

## 3.2. 流程图

![陪练任务设定系统流程.png](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/陪练任务设定系统流程.png)

\

## 3.3. 界面展示

### 3.3.1. O端原型图

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/%E4%BB%BB%E5%8A%A1%E6%9F%A5%E8%AF%A2-%E6%95%B4%E4%BD%93.png?version=1&modificationDate=1764042345000&api=v2)

## 3.4. \*功能描述

入口：机器人平台-智能语音任务-任务管理

### 3.4.1. 任务新建

任务状态机

![任务状态机.png](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/任务状态机.png)

| 状态 | 变更逻辑 |
| --- | --- |
| 待开始 | 任务创建后，未到任务开始时间，此期间支持修改任务 |
| 运行中 | 任务开始时间开始执行 |
| 暂停中 | 任务运行过程中被手动暂停，暂停期间支持修改任务 |
| 已结束 | 任务有效期到期自动变更为已结束 |

\

任务新建页面逻辑

1. 按钮入口：智能语音任务-任务管理
2. 点击按钮弹窗，需要填写的表单项如下

| 序号 | 字段 | 描述 | 边界条件/非常规操作 |
| --- | --- | --- | --- |
| 1 | 业务线 | 1. 必选 2. 下拉单选项 3. 选项值：电销、贷后、客服 | 必需项若未填写均需要红色错误提示：请选择{栏位名称}  业务线跟着角色授权的数据权限走 |
| 2 | 业务类型 | 1. 必选 2. 下拉单选项 3. 选项值：根据配置获取对应业务线下的业务类型（同AI机器人处的配置） | 电销：促首借、促复借、促申完 |
| 3 | 任务名称 | 1. 必填 2. 最多支持20个字，若超过则红色字体提示：超过20个字请重新填写 | 需做重复性校验 |
| 4 | 任务对象 | 1. 必选 2. 支持选对象类型：对象类型为下拉单选项，选项值：组织、坐席， 3. 当选择组织时，则生成任务明细时需实时获取组织下的坐席；当选择坐席时，则按照固定的坐席生成任务明细    1. 组织支持by业务线配置，如电销固定从A组织获取人员数据，贷后固定从B组织获取人员数据 4. ![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-5_17-26-46.png?version=1&modificationDate=1764042346000&api=v2)![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-5_17-27-7.png?version=1&modificationDate=1764042346000&api=v2) 5. 获取对应业务线身份管理平台组织，支持多选； 6. 选择对应虚拟组织后，支持选择对应组织下的昵称，支持多选 | 组织支持by业务线配置可解决多组织的问题  执行任务的通话【所属组织】落数跟随任务的组织  如果组织重复以选的顺序落数 |
| 5 | 适用场景 | 1. 必选 2. 下拉单选项 3. 选项值：陪练、外呼 |  |
| 6 | AI机器人 | 1. 必选，下拉单选框 2. 根据获取对应业务类型下的生效中的AI机器人    1. 有权限的机器人高亮可选    2. 没有权限的机器人不可选，支持申请权限   ![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-3_14-12-58.png?version=1&modificationDate=1764042346000&api=v2) |  |
| 7 | 有效期 | 1. 必选 2. 日期筛选器 3. 开始日期-结束日期，开始时间不支持设定当天之前的时间（前后端校验），结束日期最多限制当前时间+3年（2025/10/21修改） 4. 任务根据设定的有效期生成对应的批次，有效期外不生成批次 5. 支持勾选节日禁推，勾选后节假日不生成任务明细（2025/10/30修改） |  |
| 8 | 完成规则 | 栏位！说明：配置频次达成或总分达成均为已完成  频次   1. 必选 2. 下拉单选，支持选择日或者周 3. 当选择日时，    1. 支持选择日的时间范围和次数，次数需校验0以上正整数    2. 任务推送为设置的开始时间    3. 任务要求为在时间范围内完成对应的通话次数，例如：设置的时间范围和频次为8:30-20:00，2次，那任务需要推送时间为每天的8点半，失效时间为20:00，且需要在设置的时间内完成至少2次通话，任务明细的状态变更为已完成    4. 若命中节日禁推，则当天不生成对应任务明细且不推送（2025/10/30修改）![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-3_13-52-44.png?version=1&modificationDate=1764042346000&api=v2) 4. 当选择周时，    1. 仅需填写频次，次数需校验0以上正整数    2. 结合任务有效期开始时间和结束时间进行首个批次的开始和最后一个批次结束时间设置    3. 任务推送时间为选择的日期周一早上7点，并需要在每周日24:00前完成对应的通话次数，例如：设置的时间范围周，频次为3次，则需要每周一早上7点生成任务明细，周日24点前完成3次，任务明细的状态变更为已完成    4. 若批次的开始时间命中节日禁推，则等到非节日生成任务明细，任务有效期开始时间为非节日的第一天；若该批次一周均命中节日禁推，则该批次均不生成任务明细（2025/10/30修改）    5. 若任务有效期为当天开始，则第一个批次的有效期开始时间为当天任务新建时间，有效期结束时间仍为周日24点    6. ![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-3_13-53-13.png?version=1&modificationDate=1764042346000&api=v2)   总分   1. 非必填 2. 填写范围0-100的正整数（包含100） 3. 练习的次数中至少1次需>=设置的总分，任务明细的状态变更为已完成，并且将是否达标更新为已达标（后续将会说明任务明细状态包含哪些） |  |

\

点击取消按钮，任务不生成

点击确认按钮，

1. 必填项校验通过后，新建对应的任务，判断开始时间是否当天，是当天则状态变为运行中，非当天则为待开始
2. 并弹窗提示：已创建共XX个批次，最近一次批次执行时间为YY，弹窗可关闭；点击取消编辑则取消
   1. xx为修改的批次数量，YY为修改的任务最近一次批次的开始时间

新建任务数据落表，表字段需包含以下

| 表字段 | 字段逻辑 |
| --- | --- |
| 任务编号 | 新建一个任务则创建一条，修改任务该编号不变 |
| 任务名称 | 前端提交时的名称 |
| 创建时间 | 任务创建时间 |
| 更新时间 | 任务更新的时间，包括内容、状态等更新均更新 更新时间 |
| 有效期开始日期 | 任务有效期开始时间 |
| 有效期结束日期 | 任务有效期结束时间 |
| 创建人 | 任务创建人 |
| 状态 | 任务的状态 |
| 业务线 | 任务所属业务线 |
| 任务类型 | 陪练/外呼 |
| 任务对象 | 记录具体的对象 |
| AI机器人 | 任务选取的AI机器人 |
| 节假日是否禁推 | 是/否 |
| 完成规则 | 任务配置的规则，需要按照规则判断是否完成任务  josn？ |

\

### 3.4.2. 任务查询

**一、入口**：机器人平台-智能语音任务-任务管理-任务查询

**二、筛选项**

| 筛选项 | 字段逻辑 |
| --- | --- |
| 业务线 | 1. 下拉单选择框 2. 选项值：贷后、电销、客服 3. 根据该用户授权的角色数据权限展示下拉列表，如A仅有电销业务线的数据权限，下拉只展示电销 |
| 任务名称 | 1. 下拉多选框 2. 选项值：获取所有有数据权限的智能语音任务 3. 选择了业务线后，需联动业务线支持的任务名称 |
| 任务类型 | 1. 下拉多选框 2. 选项值：陪练/外呼 |
| 任务状态 | 1. 下拉多选框 2. 选项值：待开始、运行中、暂停中、已结束 |
| 创建人 | 1. 输入项 2. 查询创建人姓名 |
| 更新时间 | 1. 日期时间范围筛选器 |
| AI机器人 | 1. 下拉多选框 2. 选项值：所有有数据权限的智能语音AI机器人名称 |
| 任务编号 | 1. 输入项 2. 查询 |

\

**三、列表字段（注意按照下面顺序展示）**

| 字段 | 逻辑说明 |
| --- | --- |
| 任务编号 |  |
| 任务名称 |  |
| AI机器人 | 1. AI机器人蓝色支持可点击，点击跳转至对应AI机器人生效中版本的详情![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-3_15-26-7.png?version=1&modificationDate=1764042346000&api=v2) 2. **当版本有更新，AI机器人绑定的任务均展示new标签，悬浮提示：版本有更新**    1. **当用户点击AI机器人查看后返回，对应标签消失** |
| 有效期开始时间 |  |
| 有效期结束时间 |  |
| 状态 |  |
| 更新时间 |  |
| 创建时间 |  |
| 创建人 |  |
| 任务类型 |  |

列表按照更新时间从近到远展示

\

**四、列表操作**

**![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-2_16-1-52.png?version=1&modificationDate=1764042346000&api=v2)**

列表的操作限定创建人若为主管角色则仅支持操作自己的任务（2025/10/22更新），若为管理员、培训、运营则能操作所有任务，若为坐席则无法操作任何任务

状态和按钮展示如下表

| 任务状态 | 按钮 |
| --- | --- |
| 待开始 | 批次、暂停、编辑、详情、复制 |
| 运行中 | 批次、暂停、详情、复制、明细 |
| 暂停中 | 批次、开始、编辑、详情、复制、明细 |
| 已结束 | 批次、详情、复制、明细 |

按钮功能说明

1、复制

1. 所有状态的任务均支持复制
2. 点击复制后弹窗任务新建
   1. 任务名称自动变为{复制：该任务的名称}，如任务的名称为促首借每日练习任务，复制后名称为复制：促首借每日练习任务
   2. 有效期清空

2、批次

1. 所有状态的任务均支持查看批次
2. 点击批次跳转至任务管理-任务批次页面

3、详情

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-3_15-18-42.png?version=1&modificationDate=1764042346000&api=v2)

1. 所有状态均支持查看详情
2. 点击详情弹窗任务的详细内容，不支持修改

4、编辑

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-3_15-21-32.png?version=1&modificationDate=1764042346000&api=v2)

1. 任务状态为暂停中、待开始时，展示编辑按钮弹窗任务
2. 点击编辑按钮，
   1. 带出当前任务的配置信息：业务线、业务类型、适用场景、频次的时间维度置灰不可变更，其他支持修改
   2. 弹窗顶部提示：仅修改未开始的任务批次
3. 支持修改任务，当修改成功后，该任务下批次状态为待开始、暂停中的批次完成对应的修改内容（运行中的任务批次不支持修改，继续保持运行中）
4. 修改1）任务名称、2）完成规则中修改频次和时间、3）总分、4）AI机器人、5）任务对象 ，不需要重新生成批次；修改1）任务有效期 需要重新生成未来批次（非今日、非本周）（更新于2025-10-28）
   1. 当修改任务有效期时，判断有运行中的批次，需要增加校验也就是修改的任务开始时间和结束时间都是大于批次结束时间，不修改时间还是任务之前的时间返显出来
5. 点击确认后，弹窗提示：已修改完成共XX个批次，最近一次批次执行时间为YY，弹窗可关闭；点击取消编辑则取消
   1. xx为修改的批次数量，YY为修改的任务最近一次批次的开始时间
6. **任务修改后需要发出通知**

5、暂停

1. 待开始和运行中的任务均支持暂停
2. 暂停任务后，任务下待开始批次均暂停，运行中的任务批次状态不变

6、开始

1. 任务为暂停中的状态下，展示开始按钮
2. 任务开始后，任务下所有批次重新启动，任务状态变更为待开始或运行中，批次状态同步变更。当天任务批次为运行中状态时，job1分钟跑批判断当天批次任务明细是否已生成，未生成需要生成（2025/10/23）

\

\

### 3.4.3. 任务批次

**入口**：智能语音任务-任务管理-批次

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-1_15-46-24.png?version=1&modificationDate=1764042346000&api=v2)

**批次创建逻辑**：任务新建成功后，按照任务有效期内的日或者周循环生成

若任务要求按日生成，需根据任务设定的开始和结束时间设定批次开始和结束时间

若任务要求按周生成，则开始时间为周一早上7:00，结束时间为周日晚上24:00

**批次修改逻辑：**修改1）任务名称、2）完成规则中修改频次和时间、3）总分、4）AI机器人、5）任务对象 ，不需要重新生成批次；修改1）任务有效期 需要重新生成生成未来批次（非今日、非本周）（更新于2025-10-28）

\

\

**任务批次状态机**

**![批次状态机.png](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/批次状态机.png)**

| 状态 | 变更逻辑 |
| --- | --- |
| 待开始 | 批次创建后，未到批次开始时间，此期间支持修改批次执行内容（任务查询处修改后，批次生效） |
| 运行中 | 批次开始时间开始执行，此期间该批次不支持修改 |
| 暂停中 | 任务运行过程中该任务被手动暂停，当前运行中批次不支持修改，待开始的批次变为暂停中 |
| 已完成 | 批次有效期内任务明细均完成任务，状态变更为已完成 |
| 未完成 | 1. 批次有效期内未完成任务，状态变更为未完成 2. 若批次暂停有效期内未重新启动任务，则状态变更为已完成（2025/11/24） |

\

\

**列表**

按照更新时间从近到远排序

| 字段 |
| --- |
| 批次号 |
| 开始时间 |
| 结束时间 |
| 执行情况 |
| AI机器人 |
| 状态 |
| 更新时间 |
| 任务编号 |
| 任务类型 |

\

**列表操作**

状态和按钮展示如下表

| 任务状态 | 按钮 |
| --- | --- |
| 待开始 | - |
| 运行中 | 明细 |
| 暂停中 | 明细 |
| 已完成 | 明细 |
| 未完成 | 明细 |

\

明细

1. 除待开始，其他所有状态均支持查看明细
2. 点击明细进入到任务明细，并带出该批次的明细

\

\

\

### 3.4.4. 任务明细

**入口**：智能语音任务-任务管理-任务明细

**任务明细创建逻辑：批次开始时间当天0点生成，节假日禁推期间不生成明细（2025/10/23更新）**，按照任务执行对象维度生成明细

| 表字段 | 字段逻辑 |
| --- | --- |
| 任务明细编号 | 一条任务明细一条流水号 |
| 批次编号 | 一个批次生成一条 |
| 任务编号 | 该明细对应任务 |
| 最近一次通话时间 | 该明细最近一次通话时间 |
| 通话次数 | 该明细累积通话次数 |
| 最高分 | 该明细通话中的最高分 |
| 任务名称 | 该明细对应任务名称 |
| 创建时间 | 该明细创建时间 |
| 更新时间 | 该明细更新的时间，包括内容、状态等更新均更新 更新时间 |
| 有效期开始时间 | 该明细对应批次有效期开始时间 |
| 有效期结束时间 | 该明细对应批次有效期结束时间 |
| 创建人 | 该明细对应批次对应任务当前更新人字段 |
| 状态 | 任务明细状态 |
| 业务线 | 该批次对应任务所属业务线 |
| 任务类型 | 该批次对应任务陪练/AI外呼 |
| AI机器人 | 该批次对应任务选取的AI机器人 |
| 任务要求 | 任务配置的完成规则，按照配置的时间落数  每周/每日XX时间  YY次，或至少达成一次总分ZZ分 |
| 未完成原因 | 1. 有效期到期 2. 任务暂停 |

\

**任务明细状态机**

![任务明细状态.png](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/任务明细状态.png)

\

\

| 状态 | 变更逻辑 |
| --- | --- |
| 进行中 | 任务批次开始执行，有效期未结束 |
| 已完成 | 任务明细完成，状态变更为已完成 |
| 未完成 | 任务明细未完成，状态变更为未完成 |

\

**筛选项**

| 筛选项 | 字段逻辑 |
| --- | --- |
| 业务线 | 1. 下拉单选择框 2. 选项值：贷后、电销、客服 3. 根据该用户授权的角色数据权限展示下拉列表，如A仅有电销业务线的数据权限，下拉只展示电销 |
| 任务对象 | 1. 输入项 2. 精准查询 |
| AI机器人 | 1. 下拉多选框 2. 选项值：所有有数据权限业务线下的智能语音名称 |
| 更新时间 | 1. 日期时间范围筛选器 |
| 状态 | 1. 下拉多选框 2. 选项值：进行中、已完成、未完成 |
| 创建人 | 1. 输入项 2. 精准查询创建人姓名 |
| 任务名称 | 1. 下拉多选框 2. 选项值：获取所有有数据权限的智能语音任务 |
| 任务编号 | 1. 输入项 2. 精准查询 |
| 批次编号 | 1. 输入项 2. 精准查询 |
| 任务明细编号 | 1. 输入项 2. 精准查询 |

\

**列表**

按照更新时间从近到远排序

| 字段 |
| --- |
| 任务对象 |
| AI机器人 |
| 最近一次通话时间 |
| 状态 |
| 是否达标 |
| 评价最高分 |
| 通话次数 |
| 任务要求 |
| 更新时间 |
| 创建人 |
| 批次编号 |
| 任务编号 |
| 任务名称 |
| 有效期开始时间 |
| 有效期结束时间 |
| 创建时间 |
| 任务明细编号 |

\

**列表操作**

通话

1. 所有状态均支持查看通话
2. 点击通话按照任务类型进入到对应通话，目前仅有陪练，则进入陪练的对话明细中，自动筛选对应的任务明细编号

\

### 3.4.5. 陪练对话新增任务模式

任务模式和练习模式支持切换

#### 3.4.5.1. 任务模式

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/%E6%B7%BB%E5%8A%A0%E8%A7%92%E8%89%B2.png?version=1&modificationDate=1764042345000&api=v2)

1. 陪练任务明细生成后，推送到对应用户的智能陪练对客端，新增任务模式tab
2. 顶部提示：您还有N个任务待完成，N为任务未完成个数
3. 列表展示如下
   1. 任务对应的AI机器人头像
   2. 任务名称
   3. 任务说明
   4. 还剩XX，XX计算逻辑=批次有效期结束时间-当前日期时间
   5. 标签：待开始、待完成、已完成、未完成
      1. 已完成分数没达标仅展示已完成
      2. 已完成分数达标展示已完成、已达标
      3. 当任务未完成时，需展示未完成原因
4. 待完成任务置顶，多个待完成任务展示顺序按照更新时间（升序）展示；其他状态的任务按任务完成时间（降序）从近到远展示

#### 3.4.5.2. 练习模式

1. 练习模式添加按钮弹窗内容：添加角色文案改为添加AI机器人，角色改为A I机器人
2. AI机器人名称下拉列表支持从新的配置页获取有权限的机器人（目前的实现方式为坐席列表过滤无权限且已经添加的机器人；其他角色展示该业务线下生效中的机器人，点击确认按钮后再校验是否有权限，提示：暂无机器人权限，2025/11/24）
   1. 当有AI机器人下线时，点击对应的机器人，toast提示：该机器人已下线，您可从列表删除
3. 练习模式的背景由模型吐出改为服务端给出

### 3.4.6. 任务推送消息

任务生成时新增消息提醒，供其他系统接收使用，消息内容包含「任务名称、AI机器人、开始时间、结束时间、任务要求」

# 4. 功能三*陪练机器人优化*

## 4.1. \*用户故事

作为培训和主管，在陪练机器人一期上线后认为部分功能优化空间较高，以便于更好的完成陪练

## 4.2. 流程图

\

\

## 4.3. 界面展示

### 4.3.1. O端原型图

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/%E5%AF%B9%E8%AF%9D%E8%AE%B0%E5%BD%95%203.png?version=1&modificationDate=1764042345000&api=v2)

## 4.4. \*功能描述

### 4.4.1. 对话记录优化

#### 4.4.1.1. 筛选项新增和优化

默认进入查询页面不查询数据

| 筛选项 | 逻辑说明 | 备注 |
| --- | --- | --- |
| 业务类型 | 1. 下拉多选框 2. 选项值和业务线联动（取conplus配置）    1. 电销业务类型值：促首借、促复借、促申完    2. 贷后和客服待更新 | 同机器人新建处根据conplus配置的组织请求身份管理平台获取 |
| 所属组织 | 1. 组织为下拉多选多级联动框 2. 和业务线联动，如电销业务线查询电销下的组织 3. 判断登录人是业务主管角色，查询身份管理平台该业务线下主管所在组织，获取组织列表提供下拉多选 | 1. 同任务新建处根据conplus配置的组织请求身份管理平台获取 2. 需要将历史的对话数据和练习模式下的对话数据均查询身份管理平台进行组织数据的落数 |
| 发起方 | 1. 发起方改为多选框，支持查询多选 |  |
| 任务明细编号 | 1. 输入框 2. 精准查询 |  |

\

#### 4.4.1.2. 列表新增

新增背景信息、评价总分、任务明细编号（非任务则展示“-”）、所属组织，业务类型

1. 需要将历史的对话数据和练习模式下的对话数据均查询身份管理平台进行组织数据的落数

\

### 4.4.2. 评价优化

1、评价弹窗显示固定提示话术：Ai建议话术或分析仅供参考，相关合规标准以{电销/贷后}业务侧实际执行的为准，建议在正式使用前与属地培训师、主管或质检确认是否可行

1. 根据AI机器人所属的业务线显示电销or贷后

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-1_13-18-49.png?version=1&modificationDate=1764042346000&api=v2)

\

2、评分报告分数旁显示激励话术，激励逻辑如下

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-1_13-20-23.png?version=1&modificationDate=1764042346000&api=v2)

话术优先级按以下序号1-4从高到低展示，如命中话术1且命中了话术2，则展示话术1

|  | 激励话术 | 展示逻辑 |
| --- | --- | --- |
| 1 | 恭喜！本次练习得分获得第N名 | 1. 当月在该机器人的分数排名为3名以内展示 2. 当月该机器人累计使用人数大于10 3. N的颜色为红色 |
| 2 | 恭喜！打败了XX%的人 | XX的计算方式：（1-该用户当月在该机器人的最高分排名/总练习人数）\*100  XX大于80时展示 |
| 3 | 今天的你比昨天更优秀了，继续加油哦 | 该机器人获得的分数比上一次高，提示 |
| 4 | 没关系，再来一次，下次可以更好哦  成功并非一蹴而就，而是源于我们当下的持续积累  努力的过程比结果更宝贵，继续加油哦 | 总得分低于50分，话术随机提示，随机话术支持配置 |

### 4.4.3. 对话框交互优化

1、对话的背景信息固定展示，不随着拖动页面消失

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-3_15-31-30.png?version=1&modificationDate=1764042346000&api=v2)

\

2、开始通话后，支持对话框最大化，软电话和侧边栏自动收起，支持手动最小化；挂断时支持自动最小化

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-3_16-58-5.png?version=1&modificationDate=1764042346000&api=v2)![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-3_17-3-25.png?version=1&modificationDate=1764042345000&api=v2)

3、对话框视觉优化

1、滚动条去掉

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-4_19-20-39.png?version=1&modificationDate=1764042346000&api=v2)

2、对话框视觉优化

\

# 5. 功能四*模型需求*

*支持贷后S2、S3的对话模型和评价模型，评价规则等线下给出*

\

# 6. 其他

## 6.1. 用户调研

![](http://localhost:8100/htestai/api/v1/wiki-meta/download/attachments/400802294/image-2025-9-2_17-57-58.png?version=1&modificationDate=1764042346000&api=v2)