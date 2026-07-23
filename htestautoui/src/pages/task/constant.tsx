/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务模块-常量
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-21 11:49:07
 */
import React from 'react';
import './index.less'
import {
  FailedIcon,
  NotRunIcon, runningIcon,
  SuccessIcon, WaitAndRunningIcon
} from "@/components/caseRunIcon";


// 任务-类型-下拉框枚举
export const TASK_TYPE_ENUM = [
  {
    text: '自动化测试',
    value: 'AUTOMATED',
  },
  {
    text: '回归测试-手动触发',
    value: 'REGRESSION_MANUAL',
  },
  {
    text: '回归测试-CICD',
    value: 'REGRESSION_CICD',
  },
  {
    text: '回归测试-定时任务',
    value: 'REGRESSION_TIMED',
  },
  {
    text: '回归测试-接口变更任务',
    value: 'REGRESSION_CHANGED',
  }
];

//任务-类型-列表字段反显
export const TASK_TYPE_OBJ: Record<any, any> = {
  AUTOMATED: '自动化测试',
  REGRESSION_TIMED: '回归测试-定时任务',
  REGRESSION_CICD: '回归测试-CICD',
  REGRESSION_MANUAL: '回归测试-手动触发',
  REGRESSION_CHANGED: '回归测试-接口变更任务'
};

//任务-类型-列表字段样式
export const TASK_STATUS_STYLE_OBJ = {
  Prepare: {
    color: 'rgba(57, 159, 14, 100)',
    backgroundColor: '#f8ffee',
    borderColor: '#c2e999',
    label: '待处理'
  },
  Underway: {
    color: '#366cd5',
    backgroundColor: '#e9f4fe',
    borderColor: '#9cc9fa',
    label: '处理中'
  },
  Completed: {
    color: '#1e1e1e',
    backgroundColor: '#fafafa',
    borderColor: '#bbbbbb',
    label: '已处理'
  },
  Suspended: {
    color: '#1e1e1e',
    backgroundColor: '#fafafa',
    borderColor: '#bbbbbb',
    label: '已取消'
  }
};

//任务-状态-枚举
export const TASK_STATUS_ENUM = [
  {
    text: '待处理',
    value: 'Prepare',
  },
  {
    text: '处理中',
    value: 'Underway',
  },
  {
    text: '已处理',
    value: 'Completed',
  },
  {
    text: '已取消',
    value: 'Suspended',
  },
];

//任务-状态-列表字段反显
export const TASK_STATUS_OBJ = {
  Prepare: '待处理',
  Underway: '处理中',
  Completed: '已处理',
  Suspended: '已取消'
};

//任务-用例-类型-枚举
export const TASK_CASE_TYPE_ENUM = [
  {
    label: '单用例',
    value: 1,
  },
  {
    label: '流程用例',
    value: 2,
  },
]


//任务-用例-是否关联执行集
export const CASE_RELATED_SET_ENUM = [
  {
    label: '是',
    value: 1,
  },
  {
    label: '否',
    value: 0,
  },
]

//任务-实体-类型-枚举
export const TASK_ENTITY_STATUS_ENUM = [
  {
    label: '新建',
    value: '新建',
  },
  {
    label: '设计中',
    value: '设计中',
  },
  {
    label: '已发布',
    value: '已发布',
  },
  {
    label: '已下线',
    value: '已下线',
  },
  {
    label: '已废弃',
    value: '已废弃',
  },
]

//任务-实体-类型-枚举
export const TASK_ENTITY_STATUS_ENUM_REACT = [
  {
    text: '新建',
    value: '新建',
  },
  {
    text: '设计中',
    value: '设计中',
  },
  {
    text: '已发布',
    value: '已发布',
  },
  {
    text: '已下线',
    value: '已下线',
  },
  {
    text: '已废弃',
    value: '已废弃',
  },
]

export const TASK_ENTITY_STATUS_ENUM_REACT_AMIS = [
  {
    label: '新建',
    value: '新建',
  },
  {
    label: '设计中',
    value: '设计中',
  },
  {
    label: '已发布',
    value: '已发布',
  },
  {
    label: '已下线',
    value: '已下线',
  },
  {
    label: '已废弃',
    value: '已废弃',
  },
]

//任务-实体-状态-列表字段反显
export const TASK_ENTITY_STATUS_OBJ: Record<any, any> = {
  "新建": "新建",
  "设计中": "设计中",
  "已发布": "已发布",
  "已下线": "已下线",
  "已废弃": "已废弃",
};

//任务-实体-类型-列表字段反显
export const TASK_ENTITY_SOURCE_TYPE_OBJ = {
  1: "新增",
  2: "复用",
  3: "复制"
};

// 添加模板
export const ADD_ENTITY_LIST_ENUM = [
  {
    label: 'WEB',
    value: 2,
  },
  {
    label: 'JOB',
    value: 3,
  },
  {
    label: 'DATA',
    value: 4,
  }
]

// 执行引擎
export const ADD_ENTITY_EXEC_ENGINE_ENUM = [
  {
    label: 'selenium',
    value: 'selenium',
  },
  {
    label: 'playwright',
    value: 'playwright',
  },
  {
    label: 'python',
    value: 'python',
  }
]
// 执行引擎
export const ADD_ENTITY_EXEC_ENGINE_ENUM_TEXT = [
  {
    value: 'selenium',
    text: 'selenium',
  },
  {
    value: 'playwright',
    text: 'playwright',
  },
  {
    value: 'python',
    text: 'python',
  }
]

// 执行引擎
export const ENTITY_EXEC_ENGINE_OBJ: Record<any, any>= {
  'selenium': 'selenium',
  'playwright': 'playwright',
  'python': 'python'
}

// 脚本语言
export const ADD_ENTITY_SCRIPT_TYPE_ENUM = [
  {
    label: 'python',
    value: 'python',
  },
  {
    label: 'sql',
    value: 'sql',
  }
]

//任务-用例-类型-字段反显
export const TASK_CASE_TYPE_OBJ = {
  1: '单用例',
  2: '流程用例'
};

export const TASK_CASE_ENTITY_TYPE_OBJ = {
  1: 'API',
  2: 'WEB',
  3: 'JOB',
  4: 'DATA'
};

export const EntityCaseType = [2, 3, 4]

//任务-用例-状态-枚举
export const TASK_CASE_STATUS_ENUM = [
  {
    label: '初始化',
    value: 0,
  },
  {
    label: '待维护',
    value: 1,
  },
  {
    label: '已维护',
    value: 2,
  },
  {
    label: '废弃',
    value: 3,
  },
]

//任务-用例-状态-字段反显
export const TASK_CASE_STATUS_OBJ: Record<any, any> = {
  0: '初始化',
  1: '待维护',
  2: '已维护',
  3: '废弃',
};

//任务-用例-性质-枚举
export const TASK_CASE_NATURE_ENUM = [
  {
    label: '正例',
    value: 1,
  },
  {
    label: '反例',
    value: 2,
  },
]

//任务-用例-性质-字段反显
export const TASK_CASE_NATURE_OBJ = {
  1: '正例',
  2: '反例'
};

//任务-用例-优先级-枚举
export const TASK_CASE_PRIORITY_ENUM = [
  {
    label: 'P0',
    value: 'P0',
  },
  {
    label: 'P1',
    value: 'P1',
  },
  {
    label: 'P2',
    value: 'P2',
  },
  {
    label: 'P3',
    value: 'P3',
  },
]

//任务-用例-优先级-字段反显
export const TASK_CASE_PRIORITY_OBJ = {
  P0: 'P0',
  P1: 'P1',
  P2: 'P2',
  P3: 'P3',
};

//任务-用例-浏览器模式-字段反显
export const TASK_CASE_BROWSER_MODE_OBJ = {
  PRIVATE: '独占模式',
  REUSE: '复用模式'
};

//任务-用例-优先级-枚举
export const TASK_CASE_BROWSER_MODE_ENUM = [
  {
    label: '独占模式',
    value: 'PRIVATE',
  },
  {
    label: '复用模式',
    value: 'REUSE',
  },
]

//任务-用例执行-执行环境-枚举
export const TASK_CASE_RUN_ENV_ENUM = [
  {
    label: 'SIT',
    value: 'SIT',
  },
  {
    label: 'DEV',
    value: 'DEV',
  },
]

//任务-用例执行-执行环境-枚举
export const TASK_CASE_RUN_ENV_ENUM_TEXT = [
  {
    text: 'SIT',
    value: 'SIT',
  },
  {
    text: 'DEV',
    value: 'DEV',
  },
]

//任务-用例执行-执行环境-反显
export const TASK_CASE_RUN_ENV_OBJ: Record<any, any> = {
  'SIT': 'SIT',
  'DEV': 'DEV'
}

//任务-用例执行-执行状态-枚举
export const TASK_CASE_RUN_STATUS_ENUM = [
  {
    label: '未执行',
    value: 1,
  },
  {
    label: '排队中',
    value: 2,
  },
  {
    label: '执行中',
    value: 3,
  },
  {
    label: '成功',
    value: 4,
  },
  {
    label: '失败',
    value: 5,
  },
]

//任务-用例执行-执行状态-枚举
export const TASK_CASE_RUN_STATUS_ENUM_TEXT = [
  {
    text: '未执行',
    value: 1,
  },
  {
    text: '排队中',
    value: 2,
  },
  {
    text: '执行中',
    value: 3,
  },
  {
    text: '成功',
    value: 4,
  },
  {
    text: '失败',
    value: 5,
  },
]

//任务-用例执行-执行状态-字段反显
export const TASK_CASE_RUN_STATUS_OBJ: Record<any, any> = {
  // 1: ConfBasicIcon() + '未执行',
  1: <span>{NotRunIcon()}未执行</span>,
  2: <span>{WaitAndRunningIcon()}排队中</span>,
  3: <span>{runningIcon()}执行中</span>,
  4: <span>{SuccessIcon()}成功</span>,
  5: <span>{FailedIcon()}失败</span>
};

//任务-用例执行-执行状态-字段反显
export const TASK_CASE_RUN_FAIL_TYPE_OBJ: Record<any, any> = {
  0: '开发编码问题',
  1: '环境问题',
  2: '制品问题',
  3: '用例需要更新',
};

//任务-用例执行-执行模式-枚举
export const TASK_CASE_RUN_FAIL_TYPE_ENUM = [
  {
    label: '开发编码问题',
    value: 0,
  },
  {
    label: '环境问题',
    value: 1,
  },
  {
    label: '制品问题',
    value: 2,
  },
  {
    label: '用例需要更新',
    value: 3,
  }
]

//任务-用例执行-执行模式-枚举
export const TASK_CASE_RUN_MODE_ENUM = [
  {
    label: '并行',
    value: 1,
  },
  {
    label: '串行',
    value: 2,
  }
]

export const TASK_CASE_RUN_MODE_ENUM_REACT = [
  {
    text: '并行',
    value: 1,
  },
  {
    text: '串行',
    value: 2,
  }
]

//任务-用例执行-执行类别-枚举
export const TASK_CASE_RUN_TYPE_ENUM = [
  {
    label: '重新执行',
    value: 1,
  },
  {
    label: '断点续跑',
    value: 2,
  }
]


export const ERRORTEXT = '服务端错误，请稍后重试';


export const OPTIONTYPE = {
  SINGLE: '单选',
  MULTI: '多选',
};

export const btnStyle = {
  maxWidth: `${window.innerWidth > 1600 ? window.innerWidth * 0.15 : 270}px`,
  minWidth: `${window.innerWidth > 1600 ? '90%' : 'unset'}`,
  textOverflow: 'ellipsis',
  display: 'inline-block',
  overflow: 'hidden',
  whiteSpace: 'nowrap',
  marginTop: '0px',
  textAlign: 'left',
};


//用例-复合型参数编辑器-左边树结构-icon
export const RUN_STATUS_LEFT_TREE_ICON: Record<any, any> = {
  1: NotRunIcon(),
  2: WaitAndRunningIcon(),
  3: WaitAndRunningIcon(),
  4: SuccessIcon(),
  5: FailedIcon()
};


export const EDITLABEL = [
  'sourceCode',
  'sourceName',
  'sourceLevelEnum',
  'sourceDesc',
  'sourceOwner',
  'sourceOrg',
  'sourceTypeEnum',
  'dataLayer',
  'writeType',
  'sourceClassify',
  'sourceStateEnum',
  'relateSource',
  'relateBizObject',
  'relateBizProcess',
];

// amis Select公共配置
export const SELECT_OPTIONS = {
  popOverContainerSelector: 'body',
};

export const DEPENDENCY_TYPE_MAP = {
  CALL_VARIABLE: '请求参数',
  FEATURE_KEY: '特征KEY',
};

// 推荐类型枚举
export const SUGGEST_TYPE = {
  FEATURE_SUGGEST: '推荐特征',
  GROUP_SUGGEST: '推荐特征组',
};
type taskTypeObject = {
  "1": string;
  "2": string;
  "3": string;
  // 添加索引签名
  [key: string]: string;
};
export const taskType: taskTypeObject = {
  "1": "手动触发任务",
  "2": "CICD任务",
  "3": "定时任务"
}

export const SEND_TYPE_OPTION = [
  {
    label: '立即推送',
    value: 'SEND_NOW',
  },
  {
    label: '定时推送',
    value: 'SEND_DELAYED',
  },
];

export const SUGGEST_TYPE_OPTION = [
  {
    label: '推荐特征',
    value: 'FEATURE_SUGGEST',
  },
  {
    label: '推荐特征组',
    value: 'GROUP_SUGGEST',
  },
];

export const H_TEST_ONE_BASE_URL = 'http://metersphere.dmz.prod.caijj.net/#'

export const ADD_LIST_TYPE = [
  {
    id: 0,
    type: 'title',
    title: '离线特征组',
  },
  {
    id: 1,
    type: 'item',
    title: '特征宽表注册',
    content: [
      '基于特征宽表创建离线特征组，支持全量分区和增量分区的特征宽表。', // 此文案在6.2期优化中改过，这个为最新
    ],
    // headIcon: addListIcon,
  },
  {
    id: 2,
    title: '回溯SQL注册',
    content: ['使用SQL编写特征组回溯逻辑，可用于特征线下回溯。'], // 此文案在6.2期优化中改过，这个为最新
    type: 'item',
    // headIcon: addListIcon,
  },
  {
    id: 3,
    type: 'title',
    title: '强实时特征组',
  },
  {
    id: 4,
    type: 'item',
    title: 'Groovy取值特征',
    content: [
      '从强实时数据源以Groovy方式取值，特征值可以是简单数据类型，也可以是对象或列表。',
    ],
    // headIcon: addListIcon,
  },
];

export const SOUCRESTATEKEY = {
  INIT: '初始化',
  REGISTER: '已注册',
  LOGOUT: '已注销',
};


export const APIRELATIONBIZDATAECTNUM = [
  {
    text: '无关联特征组',
    value: 0,
  },
  {
    text: '有关联特征组',
    value: 1,
  },
];

export const SOUCRESTATE = [
  {
    text: '初始化1111',
    value: 'INIT',
  },
  {
    text: '已注册',
    value: 'REGISTER',
  },
  {
    text: '已注销',
    value: 'LOGOUT',
  },
];

export const SOUCRESTATESTYLE = {
  INIT: {
    color: 'rgba(57, 159, 14, 100)',
    backgroundColor: '#f8ffee',
    borderColor: '#c2e999',
  },
  REGISTER: {
    color: '#366cd5',
    backgroundColor: '#e9f4fe',
    borderColor: '#9cc9fa',
  },
  LOGOUT: {
    color: '#1e1e1e',
    backgroundColor: '#fafafa',
    borderColor: '#bbbbbb',
  },
};

export const FEATUREKEY = [
  {
    text: '已上线',
    value: true,
  },
  {
    text: '已下线',
    value: false,
  },
];

export const SOURCETYPR = [
  {
    text: '离线',
    value: 'OFFLINE',
  },
  {
    text: '准实时',
    value: 'NEARBY',
  },
  {
    text: '强实时',
    value: 'REALTIME',
  },
];

export const SOURCETYPRKEY = {
  OFFLINE: '离线',
  NEARBY: '准实时',
  REALTIME: '强实时',
};

export const FEATUREGROUPTYPE = [
  {
    text: '离线-特征宽表',
    value: 'OFFLINE-TABLE',
  },
  {
    text: '离线-回溯SQL',
    value: 'OFFLINE-MANUAL',
  },
  {
    text: '强实时-API',
    value: 'REALTIME-GROOVY',
  },
  {
    text: '强实时-资信',
    value: 'REALTIME-CREDIT_ATOM',
  },
  {
    text: '强实时-人行',
    value: 'REALTIME-PEOPLE_BANK',
  },
];

export const FEATUREGROUPKEY = {
  'OFFLINE-TABLE': '离线-特征宽表',
  'OFFLINE-MANUAL': '离线-回溯SQL',
  'REALTIME-GROOVY': '强实时-API',
  'REALTIME-CREDIT_ATOM': '强实时-资信',
  'REALTIME-PEOPLE_BANK': '强实时-人行',
};

export const APIRELATIONBIZOBJ = {
  0: '等于0',
  1: '大于0',
};


export const APICOLOR: any = {
  GET: {
    backgroundColor: '#2BB7F5',
  },
  POST: {
    backgroundColor: '#86CF68',
  },
  PUT: {
    backgroundColor: '#f59e0b',
  },
  DELETE: {
    backgroundColor: 'red',
  },
};


export const ERRMEG = {
  NOT_RECOMMEND_USE: {
    type: 'warning',
    showIcon: true,
    message: '数据源存在以下问题，不建议使用！',
  },
  NOT_AVAILABLE: {
    type: 'error',
    showIcon: true,
    message: '数据源存在以下问题，不可用！',
  },
  NOT: {
    type: 'error',
    showIcon: true,
    message: '数据源存在以下问题，不可用！',
  },
};

// api来源
export const APISOURCE: any = {
  SELF_DEVELOP: '自研系统',
  NOT_SELF_DEVELOP: '非自研系统',
};
// 数据源状态
export const DATASOURCE_STATUS = {
  INIT: '初始化',
  ONLINE: '已上线',
  OFFLINE: '已下线',
  LOCK: '已锁定',
  REGISTER: '已注册',
  LOGOUT: '已注销',
};
export const YLABELSTATEKEY: any = {
  INIT: '初始化',
  REGISTER: '已注册',
  LOGOUT: '已注销',
};
// 变更日志枚举映射
export const EUIMMAP: any = {
  default: {},
  apiSource: APISOURCE,
  apiStatus: DATASOURCE_STATUS,
  groupState: YLABELSTATEKEY,
  ylabelStatus: YLABELSTATEKEY,
};
export const MODIFYTYPEENUM = [
  {value: 'DF', label: 'DF（全量分区）'},
  {value: 'DI', label: 'DI（增量分区）'},
  {value: 'CHAIN', label: 'CHAIN（拉链分区)'},
  {value: 'NP', label: 'NP（无分区）'},
];
export const BIZTYPE = 'SOURCE';

export const CONFIGSUCCESSMEG = {
  DELETE: '删除成功',
};

export const GROUPSTATEMESSAGE = {
  DELETE: '删除成功',
  ONLINE: '注册成功',
  OFFLINE: '注销成功',
};

export const FEATURECONFIGALERT =
  '特征宽表中所有字段，默认注册为特征；如果某些字段无需注册成特征，可取消勾选。';

export const GROOVYURL =
  'http://moka.dmz.prod.caijj.net/productportalui/#/prod-doc/P0190?key=2137';
export const ALTEROBJ = {
  FEATURE:
    '以下所有字段，默认注册为特征；如果某些字段无需注册成特征，可取消勾选。',
  GROOVY: (
    <div>
      数据源返回参数将以对象形式保存到Groovy内置变量`RESPONSE`中，可以基于`RESPONSE`编写Groovy脚本开发特征逻辑，并以return语句返回最终的特征值，如果返回的是对象，将自动进行JSON序列化。例如：return
      RESPONSE.field1。
      <a
        href="http://moka.dmz.prod.caijj.net/productportalui/#/prod-doc/P0190?key=2137"
        target="_black"
      >
        Groovy常用语法指南
      </a>
    </div>
  ),
};

export const APIERROEOPTION = [
  {value: true, label: '抛出异常'},
  {value: false, label: '设置返回值'},
];

export const MODELFEATURETYPELIST = [
  {value: 'NUMBER', label: '数值型'},
  {value: 'TIME', label: '时间型'},
  {value: 'DISORDERED', label: '无序类别'},
  {value: 'ORDERED', label: '有序类别'},
];

export const ALTERCONFIG = {
  type: 'alert',
  className: 'alertBox',
  iconClassName: 'alertIcon',
  level: 'warning',
  showIcon: true,
};
export const ALERTERROR = {
  type: 'alert',
  className: 'alertError',
  iconClassName: 'alertIcon',
  level: 'warning',
  showIcon: true,
};

export const successPattern = /SUCCESS/g;
export const failedPattern = /FAILED/g;
export const exceptionPattern = /Exception/g;
export const linkPattern = /(https?:\/\/\S+)/g;

export const DATATYPE = [
  {label: 'string', value: 'string'},
  {label: 'bigint', value: 'bigint'},
  {label: 'double', value: 'double'},
  {label: 'datetime', value: 'datetime'},
  {label: 'boolean', value: 'boolean'},
];

export const featureKeyRegExp = new RegExp('^[a-z0-9_]+$');

export const featureCodeExp = new RegExp('^[0-9a-z._]+$');

export const APPROVALSTATUS: any = {
  REGISTER_SUBMITTED: '(注册审批中)',
  LOGOUT_SUBMITTED: '(注销审批中)',
  ONLINE_SUBMITTED: '（上线审批中）',
  OFFLINE_SUBMITTED: '(下线审批中)',
};

export const FEATUREGROUP_TYPE: any = {
  OFFLINE: '离线',
  REALTIME: '强实时',
  NEARBY: '准实时',
};
export const FEATURETYPE_OPTION: any = [
  {
    label: '离线',
    value: 'OFFLINE',
  },
  {
    label: '强实时',
    value: 'REALTIME',
  },
  {
    label: '准实时',
    value: 'NEARBY',
  },
];

export const REGISTER_TYPE: any = {
  MINING: '特征挖掘',
  TABLE: '特征宽表',
  MANUAL: '回溯SQL注册', // 手动
  GROOVY: 'Groovy取值特征', // groovy脚本
  CREDIT_ATOM: '资信原子特征',
  PEOPLE_BANK: '人行原子特征',
};

export const ASSIGNMENT_TYPE: any = {
  CONSTANT: '常量',
  INNER_VARIABLE: '内置变量',
  CALL_VARIABLE: 'API',
  NO_ASSIGN: '不赋值(NULL)',
  CALL_VARIABLE_API: '内置变量、API',
};

export const TrafficSource = [
  {label: 'CDP', value: 'CDP_CUSTOMER'},
  {label: '样本', value: 'SAMPLE'},
  {label: '手动输入', value: 'MANUAL_INPUT'},
  {label: '正式运行版本', value: 'RELEASE_VERSION'},
];

export const TrafficSourceVersion1 = [
  {label: 'CDP', value: 'CDP_CUSTOMER'},
  {label: '样本', value: 'SAMPLE'},
  {label: '手动输入', value: 'MANUAL_INPUT'},
];
