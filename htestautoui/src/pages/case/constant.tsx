/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-常量
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-05 10:39:07
 */
import React from 'react';
import type {MenuProps} from 'antd';
import './index.less'
import {
  ConfBasicIcon,
  ConfDataSourceIcon,
  ConfFunIcon, ConfPreActionIcon, ConfReqDataIcon, ConfRespDataIcon, ConfTmplDataIcon,
  ConfTransferIcon,
  ConfVarIcon
} from "@/components/testCaseConfIcon/confModelIcon";

// amis Select公共配置
export const SELECT_OPTIONS = {
  popOverContainerSelector: 'body',
};

// 用例-状态-字段反显
export const CASE_STATUS_STYLE_OBJ: Record<any, any> = {
  0: {
    color: 'rgba(145,125,125,0.51)',
    backgroundColor: '#f8ffee',
    borderColor: '#c2e999',
    label: '初始化'
  },
  1: {
    color: 'rgba(57, 159, 14, 100)',
    backgroundColor: '#f8ffee',
    borderColor: '#c2e999',
    label: '待维护'
  },
  2: {
    color: '#366cd5',
    backgroundColor: '#e9f4fe',
    borderColor: '#9cc9fa',
    label: '已维护'
  },
  3: {
    color: '#1e1e1e',
    backgroundColor: '#fafafa',
    borderColor: '#bbbbbb',
    label: '废弃'
  },
}

//用例-状态-枚举
export const CASE_STATUS_ENUM = [
  {
    text: '初始化',
    value: 0,
  },
  {
    text: '待维护',
    value: 1,
  },
  {
    text: '已维护',
    value: 2,
  },
  {
    text: '废弃',
    value: 3,
  },
]

// 用例-环境-字段反显
export const CASE_ENV_STYLE_OBJ = {
  'SIT': {
    color: 'rgb(253 220 196)',
    backgroundColor: '#f8ffee',
    borderColor: '#c2e999',
    label: 'SIT'
  },
  'DEV': {
    color: '#366cd5',
    backgroundColor: '#e9f4fe',
    borderColor: '#9cc9fa',
    label: 'DEV'
  },
}

export const CASE_ENV_ENUM = [
  {
    text: 'SIT',
    value: 'SIT'
  },
  {
    text: 'DEV',
    value: 'DEV'
  },
];

//用例-类型-字段反显
export const CASE_TYPE_OBJ: Record<any, any> = {
  1: '单用例',
  2: '流程用例',
  3: '流程子用例'
};

//用例-类型-枚举
export const CASE_TYPE_ENUM = [
  {
    label: '单用例',
    value: 1
  },
  {
    label: '流程用例',
    value: 2
  },
  {
    label: '流程子用例',
    value: 3
  },
];

//用例-类型-枚举
export const CASE_TYPE_EDIT_ENUM = [
  {
    label: '单用例',
    value: 1
  },
  {
    label: '流程用例',
    value: 2
  }
];

//用例-类型-枚举
export const CASE_TYPE_EDIT_ENUM_TEXT = [
  {
    text: '单用例',
    value: 1
  },
  {
    text: '流程用例',
    value: 2
  }
];

//用例-用例用途-字段反显
export const CASE_PURPOSE_OBJ: Record<any, any> = {
  1: '功能测试',
  2: '冒烟测试',
  3: '验收测试',
  4: 'UED验收',
  5: '性能测试',
  6: '安全测试',
  7: '验证测试',
  8: '冒烟&验证',
};

//用例-用例用途-枚举
export const CASE_PURPOSE_ENUM = [
  {
    label: '功能测试',
    value: 1
  },
  {
    label: '冒烟测试',
    value: 2
  },
  {
    label: '验收测试',
    value: 3
  },
  {
    label: 'UED验收',
    value: 4
  },
  {
    label: '验证测试',
    value: 5
  },
  {
    label: '安全测试',
    value: 6
  },
  {
    label: '冒烟测试',
    value: 7
  },
  {
    label: '冒烟&验证',
    value: 8
  },
];

export const CASE_PURPOSE_ENUM_TEXT = [
  {
    text: '功能测试',
    value: 1
  },
  {
    text: '冒烟测试',
    value: 2
  },
  {
    text: '验收测试',
    value: 3
  },
  {
    text: 'UED验收',
    value: 4
  },
  {
    text: '验证测试',
    value: 5
  },
  {
    text: '安全测试',
    value: 6
  },
  {
    text: '冒烟测试',
    value: 7
  },
  {
    text: '冒烟&验证',
    value: 8
  },
];

//用例-用例性质-字段反显
export const CASE_NATURE_OBJ: Record<any, any> = {
  1: '正例',
  2: '反例'
};

//用例-用例性质-枚举
export const CASE_NATURE_ENUM = [
  {
    label: '正例',
    value: 1
  },
  {
    label: '反例',
    value: 2
  },
];

export const CASE_NATURE_ENUM_TEXT = [
  {
    text: '正例',
    value: 1
  },
  {
    text: '反例',
    value: 2
  },
];

//用例-用例等级-字段反显
export const CASE_PRIORITY_OBJ: Record<any, any> = {
  P0: 'P0',
  P1: 'P1',
  P2: 'P2',
  P3: 'P3'
};

//用例-用例等级-字段反显
export const CASE_PRIORITY_ENUM = [
  {
    text: 'P0',
    value: 'P0'
  },
  {
    text: 'P1',
    value: 'P1'
  },
  {
    text: 'P2',
    value: 'P2'
  },
  {
    text: 'P3',
    value: 'P3'
  },
];

//用例-测试对象类型
export const CASE_ENTITY_TYPE_OBJ: Record<number, string> = {
  1: 'API',
  2: 'WEB',
  3: 'JOB',
  4: 'DATA',
};


export const ENTITY_LIST = [
  {
    label: 'API',
    value: 1,
  },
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


export const ENTITY_TYPE = [
  {
    text: 'WEB',
    value: 2,
  },
  {
    text: 'JOB',
    value: 3,
  },
  {
    text: 'DATA',
    value: 4,
  },
]

export const ENTITY_TYPE_AMIS = [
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
  },
]

export const ENTITY_TYPE_API = [
  {
    text: 'API',
    value: 1,
  },
  {
    text: 'WEB',
    value: 2,
  },
  {
    text: 'JOB',
    value: 3,
  },
  {
    text: 'DATA',
    value: 4,
  },
]

export const ENTITY_TYPE_API_AMIS = [
  {
    label: 'API',
    value: 1,
  },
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
  },
]

//用例-测试对象类型
export const CASE_ENTITY_TYPE_PLA_OBJ: Record<string, string> = {
  '1': 'API',
  '2': 'WEB',
  '3': 'JOB',
  '4': 'DATA',
};


//用例-测试对象类型
export const CASE_ENTRY_STATUS_TYPE_OBJ: Record<number, string> = {
  0: '未启用',
  1: '启用',
};


//用例-用例数据-右键-基本类型
export const CASE_DATA_RIGHT_MOUSE_BASIC_TYPE = [
  {
    key: '1',
    label: '编辑输入值',
  },
  {
    key: '2',
    label: '复制输入值',
  },
  {
    key: '3',
    label: '粘贴输入值',
  },
  {
    key: '4',
    label: '清空输入值',
  },
  {
    key: '5',
    label: '设置输入值为NULL',
  },
  {
    key: '7',
    label: '设置输入值为EMPTY',
  },
  {
    key: '6',
    label: '恢复输入值为默认值',
  },
  // {
  //   key: '7',
  //   label: '批量维护关联用例输入值',
  // },
  {
    key: '8',
    label: '将参数设置为传值',
  },
  {
    key: '9',
    label: '批量维护相关用例输入值',
  },
];

//用例-用例数据-右键-基本类型+itemReference
export const CASE_DATA_RIGHT_MOUSE_BASIC_ITEM_TYPE = [
  ...CASE_DATA_RIGHT_MOUSE_BASIC_TYPE,
  {
    key: '10',
    label: '新增Item',
  },
  {
    key: '13',
    label: '删除Item',
  },
];

//用例-用例数据-右键-引用类型
export const CASE_DATA_RIGHT_MOUSE_REFERENCE_TYPE = [
  {
    key: '1',
    label: '编辑输入值',
  },
  {
    key: '4',
    label: '清空输入值',
  },
  {
    key: '5',
    label: '设置输入值为NULL',
  },
  {
    key: '7',
    label: '设置输入值为EMPTY',
  },
  {
    key: '6',
    label: '恢复输入值为默认值',
  },
  {
    key: '8',
    label: '将参数设置为传值',
  },
  // {
  //   key: '9',
  //   label: '将参数设置为过滤参数',
  // },
  {
    key: '12',
    label: '批量维护输入值(JSON导入)',
  },
]

//用例-用例数据-右键-引用类型
export const CASE_DATA_RIGHT_MOUSE_BODY_REFERENCE_TYPE = [
  {
    key: '1',
    label: '编辑输入值',
  },
  {
    key: '4',
    label: '清空输入值',
  },
  {
    key: '5',
    label: '设置输入值为NULL',
  },
  {
    key: '7',
    label: '设置输入值为EMPTY',
  },
  {
    key: '6',
    label: '恢复输入值为默认值',
  },
]

//用例-用例数据-右键-引用类型+item
export const CASE_DATA_RIGHT_MOUSE_REFERENCE_ITEM_TYPE = [
  ...CASE_DATA_RIGHT_MOUSE_REFERENCE_TYPE,
  {
    key: '10',
    label: '新增Item',
  },
  {
    key: '13',
    label: '删除Item',
  },
  {
    key: '12',
    label: '批量维护输入值(JSON导入)',
  },
]

//用例-用例数据-响应-右键
export const CASE_RESP_DATA_RIGHT_MOUSE_ITEM_TYPE = [
  {
    key: '8',
    label: '将参数设置为传值',
  },
  {
    key: '11',
    label: '将参数设置为检查点',
  },
]

//用例-用例数据-响应-右键
export const CASE_RESP_DATA_RIGHT_MOUSE_ITEM_INT_TYPE = [
  {
    key: '11',
    label: '将参数设置为检查点',
  },
]


// 用例模块-用例数据-基本类型
export const CASE_DATA_TYPE_BASIC_LIST: any = [
  'string', 'integer', 'number', 'boolean', 'long', 'float', 'double', 'decimal', 'date-time', 'date'
]

// 用例模块-用例数据-根节点（不包含body）
export const CASE_DATA_NAME_ROOT_LIST: any = [
  'header', 'cookie', 'path', 'query'
]

export const CASE_DATA_TYPE_INT: any = [
  'int'
]

// 用例模块-用例数据-Object类型
export const CASE_DATA_TYPE_OBJECT_LIST = [
  'object'
]

// 用例模块-用例数据-Array类型
export const CASE_DATA_TYPE_ARRAY_LIST = [
  'array'
]

export const DATA_FILLING_LIST = [
  {
    label: '以接口/模板定义中的默认值进行覆盖填充',
    value: 1,
  },
  {
    label: '以本用例的其他环境数据进行覆盖填充',
    value: 2,
  },
  {
    label: '以其他用例选定的环境数据进行覆盖填充',
    value: 3,
  },
]

// 配置-函数-函数类型Type枚举
export const CONF_FUN_TYPE_ENUM = [
  {
    text: 'python',
    value: 1,
  },
];


// 配置-函数-函数类型Type
export const CONF_FUN_TYPE_OBJ = {
  1: 'python'
};

export const TABLE_CONFIG = {
  pageSize: 10,
  pageNum: 1,
};

// 配置-变量-变量性质-枚举
export const CONF_VAR_NATURE_ENUM = [
  {
    text: '内置',
    value: 1,
  },
  {
    text: '用户自定义',
    value: 2,
  },
];

// 配置-函数-变量性质-反显
export const CONF_VAR_NATURE_OBJ = {
  0: '内置',
  1: '用户自定义'
};

// 配置-变量-变量性质-枚举
export const CONF_DATABASE_TYPE_ENUM = [
  {
    text: 'mysql',
    value: 1,
  },
];

// 配置-函数-变量性质-反显
export const CONF_DATABASE_TYPE_OBJ = {
  1: 'mysql',
};

//用例-前置动作-类型-字段反显
export const CASE_DATA_PRE_ACTION_TYPE_OBJ: Record<any, any> = {
  1: '数据源',
  2: '数据服务',
  3: '函数',
  4: 'Mock'
};

//用例-前置动作-类型-字段反显
export const CASE_DATA_PRE_ACTION_VAR_TYPE_OBJ: Record<any, any> = {
  1: '输入',
  2: '输出'
};

//用例-后置动作-类型-字段反显
export const CASE_DATA_AFTER_ACTION_TRIGGER_MODEL_OBJ: Record<any, any> = {
  1: '总是执行',
  2: '成功时执行',
  3: '失败时执行'
};

//用例-后置动作-类型-字段反显
export const CASE_DATA_AFTER_ACTION_TRIGGER_MODEL_ENUM = [
  {
    label: '总是执行',
    value: 1,
  },
  {
    label: '成功时执行',
    value: 2,
  },
  {
    label: '失败时执行',
    value: 3,
  },
];

//用例-消息过滤参数-来源-字段反显
export const CASE_DATA_FILTER_FROM_TYPE_OBJ : Record<any, any> = {
  1: '自定义',
  2: '执行入口参数',
  3: '请求head',
  4: '请求path',
  5: '请求query',
  6: '请求body',
  7: '应答head',
  8: '应答body',
  9: '应答code',
  11: '一般步骤参数',
  12: '传值步骤参数',
  13: '断言步骤参数',
};

//用例-消息过滤参数-来源-字段反显
export const CASE_DATA_ASSERT_TYPE_OBJ = {
  1: '传值',
  2: '检查点',
};

//用例-复合型参数编辑器-左边树结构-icon
export const CASE_DATA_LEFT_TREE_ICON: Record<string, any> = {
  'Aa': ConfBasicIcon(),
  'Vr': ConfVarIcon(),
  'Fx': ConfFunIcon(),
  'Ds': ConfDataSourceIcon(),
  'Tv': ConfTransferIcon(),
  'Pr': ConfPreActionIcon(),
  'Rq': ConfReqDataIcon(),
  'Rp': ConfRespDataIcon(),
  'Tl': ConfTmplDataIcon()
};
// 用例-复合型参数编辑器-运算符-枚举
export const CASE_DATA_OPERATOR_TYPE = [
  {
    label: '内置',
    value: 1,
  },
  {
    label: '自定义',
    value: 2,
  },
];

// 用例-前后置动作-函数类型-枚举
export const CASE_DATA_ACTION_FUN_TYPE = [
  {
    label: '复合型引用',
    value: 3,
  },
  // {
  //   label: '自定义',
  //   value: 2,
  // },
];

// 用例-设置检查点-预期值-枚举
export const CASE_DATA_EXPECT_LOGIC_TYPE = [
  {
    label: '常值',
    value: 1,
  },
  {
    label: '复合型',
    value: 2,
  },
];

// 用例-复合型参数编辑器-来源
export const CASE_DATA_FROM_TYPE = [
  {
    label: '自定义',
    value: 1,
  },
  {
    label: '执行入口参数',
    value: 2,
  },
  {
    label: '请求head',
    value: 3,
  },
  {
    label: '请求path',
    value: 4,
  },
  {
    label: '请求query',
    value: 5,
  },
  {
    label: '请求body',
    value: 6,
  },
  {
    label: '应答head',
    value: 7,
  },
  {
    label: '应答body',
    value: 8,
  },
  {
    label: '应答code',
    value: 9
  },
  {
    label: '一般步骤参数',
    value: 11,
  },
  {
    label: '传值步骤参数',
    value: 12,
  },
  {
    label: '断言步骤参数',
    value: 13,
  }
];

// 用例-复合型参数编辑器--设置检查点-运算符-枚举
export const CASE_DATA_ASSERT_OPERATOR_TYPE = [
  {
    label: '等于',
    value: '等于',
  },
  {
    label: '不等于',
    value: '不等于',
  },
  {
    label: '大于',
    value: '大于',
  },
  {
    label: '小于',
    value: '小于',
  },
  {
    label: '大于等于',
    value: '大于等于',
  },
  {
    label: '小于等于',
    value: '小于等于',
  },
  {
    label: '包含',
    value: '包含'
  },
  {
    label: '不包含',
    value: '不包含'
  },
  {
    label: '以...开头',
    value: '以...开头'
  },
  {
    label: '不以...开头',
    value: '不以...开头'
  },
  {
    label: '以...结尾',
    value: '以...结尾'
  },
  {
    label: '不以...结尾',
    value: '不以...结尾'
  },
  {
    label: '正则匹配',
    value: '正则匹配'
  },
  {
    label: '正则不匹配',
    value: '正则不匹配'
  }
];

//用例-前后置动作-请求参数右键
// export const CASE_DATA_ACTION_RIGHT_MOUSE_BASIC_TYPE = [
//   {
//     key: '1',
//     label: '编辑输入值',
//   },
//   {
//     key: '2',
//     label: '复制输入值',
//   },
//   {
//     key: '3',
//     label: '粘贴输入值',
//   },
//   {
//     key: '4',
//     label: '清空输入值',
//   },
//   {
//     key: '5',
//     label: '设置输入值为NULL',
//   },
//   {
//     key: '7',
//     label: '设置输入值为EMPTY',
//   },
//   {
//     key: '8',
//     label: '将参数设置为传值',
//   },
// ];

export const CASE_DATA_ACTION_RIGHT_MOUSE_BASIC_TYPE = [
  {
    key: '1',
    label: '编辑输入值',
  },
  {
    key: '2',
    label: '复制输入值',
  },
  {
    key: '3',
    label: '粘贴输入值',
  },
  {
    key: '5',
    label: '设置输入值为NULL',
  },
];

export const CASE_TMPL_RIGHT_MOUSE_BASIC_TYPE = [
  {
    key: '1',
    label: '编辑输入值',
  },
  {
    key: '2',
    label: '复制输入值',
  },
  {
    key: '3',
    label: '粘贴输入值',
  },
  {
    key: '4',
    label: '清空输入值',
  },
  {
    key: '5',
    label: '设置输入值为NULL',
  },
  {
    key: '7',
    label: '设置输入值为EMPTY',
  },
  {
    key: '9',
    label: '批量维护相关用例输入值',
  },
];

export const CASE_TMPL_RIGHT_MOUSE_T_TYPE = [
  ...CASE_TMPL_RIGHT_MOUSE_BASIC_TYPE,
  {
    key: '8',
    label: '将参数设置为传值',
  },
];

/**
 * 用例-接口-状态
 */
export const CASE_API_STATUS_OBJ: Record<string, string> = {
  'DESIGN': '设计中',
  'ONLINE': '已上线',
  'PENDING_REVIEW': '待评审',
  'REVIEW_PASS': '评审通过',
  'REVIEW_DENY': '评审不通过',
  'DEPRECATED': '将废弃',
  'OFFLINE': '已下线',
  'DESIGN_COMPLEMENT': '已完成',
  'DESIGN_DEPRECATED': '已废弃',
};


/**
 * 用例-是否新开浏览器
 */
export const CASE_NEW_BROWSER = [
  {
    label: '独占模式',
    value: 'PRIVATE',
  },
  {
    label: '复用模式',
    value: 'REUSE',
  },
];

/**
 * 用例-执行机状态
 */
export const TEST_AGENT_STATUS_OBJ: Record<any, any> = {
  0: '离线',
  1: '空闲',
  2: '忙碌'
};
