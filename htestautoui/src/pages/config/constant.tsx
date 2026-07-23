/**
 * 配置-执行入口-状态-枚举
 */
export const CONF_ENTRY_STATUS_ENUM = [
  {
    text: '停用',
    value: 0,
  },
  {
    text: '启用',
    value: 1,
  },
];

export const CONF_ENTRY_STATUS_ENUM_LABEL = [
  {
    label: '停用',
    value: 0,
  },
  {
    label: '启用',
    value: 1,
  },
];

/**
 * 配置-执行入口-状态-字段反显
 */
export const CONF_ENTRY_STATUS_OBJ: Record<string, any> = {
  '0': '停用',
  '1': '启用',
};

/**
 * 配置-执行入口-状态-样式
 */
export const CONF_ENTRY_STATUS_STYLE_OBJ: Record<string, any> = {
  '0': {
    color: '#ff4d4f',
    backgroundColor: '#fff',
    borderColor: '#ff4d4f',
    label: '停用'
  },
  '1': {
    color: '#52c41a',
    backgroundColor: '#fff',
    borderColor: '#52c41a',
    label: '启用'
  },
};

/**
 * 配置-执行入口-类型-枚举
 */
export const CONF_ENTRY_TYPE_ENUM = [
  {
    text: 'API',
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
    value: 3,
  },
]

/**
 * 配置-执行入口-类型-枚举
 */
export const CONF_ENTRY_TYPE_OBJ = {
  1: 'API接口'
  // {
  //   label: 'DB数据源',
  //   value: 2,
  // },
  // {
  //   label: 'WEB模板',
  //   value: 3,
  // },
}


/**
 * 配置-执行入口-组装适配器-枚举
 */
export const CONF_ASSEMBLE_ADAPTER_ENUM = [
  {
    label: 'JSONBuilder',
    value: 'JSONBuilder',
  },
]

/**
 * 配置-执行入口-组装适配器-反显
 */
export const CONF_ASSEMBLE_ADAPTER_OBJ = {
  'JSONBuilder': 'JSONBuilder'
}

/**
 * 配置-执行入口-通讯适配器-枚举
 */
export const CONF_PROTOCOL_ADAPTER_ENUM = [
  {
    label: 'HTTPTransceiver',
    value: 'HTTPTransceiver',
  },
]

/**
 * 配置-执行入口-通讯适配器-反显
 */
export const CONF_PROTOCOL_ADAPTER_OBJ = {
  'HTTPTransceiver': 'HTTPTransceiver'
}

/**
 * 配置-执行入口-解析适配器-枚举
 */
export const CONF_PARSE_ADAPTER_ENUM = [
  {
    label: 'JSONParser',
    value: 'JSONParser',
  },
]

/**
 * 配置-执行入口-解析适配器-反显
 */
export const CONF_PARSE_ADAPTER_OBJ = {
  'JSONParser': 'JSONParser'
}

/**
 * 配置-执行入口-执行参数-类型-枚举
 */
export const CONF_ENTRY_PARAM_TYPE_ENUM = [
  {
    label: 'req_header',
    value: 'req_header'
  },
  {
    label: 'req_cookie',
    value: 'req_cookie'
  },
  {
    label: 'req_query',
    value: 'req_query'
  },
  {
    label: 'rsp_header',
    value: 'rsp_header'
  },
  {
    label: 'rsp_cookie',
    value: 'rsp_cookie'
  }
]


/**
 * 配置-执行入口-执行参数-类型-反显
 */
export const CONF_ENTRY_PARAM_TYPE_OBJ = {
  'req_header': 'req_header',
  'req_cookie': 'req_cookie',
  'req_query': 'req_query',
  'rsp_header': 'rsp_header',
  'rsp_cookie': 'rsp_cookie',
}

/**
 * 配置-执行入口-执行参数-是否参数化-枚举
 */
export const CONF_ENTRY_PARAMETERIZED_TYPE_ENUM = [
  {
    label: '否',
    value: 0
  },
  {
    label: '是',
    value: 1
  }
]


/**
 * 配置-执行入口-执行参数-是否参数化-反显
 */
export const CONF_ENTRY_PARAMETERIZED_TYPE_OBJ : Record<any, any> = {
  0: '否',
  1: '是',
}


/**
 * 配置-执行入口-类型-枚举
 */
export const CONF_DATASOURCE_TYPE_ENUM = [
  {
    text: 'mysql',
    value: 'mysql',
  },
  {
    text: 'tidb',
    value: 'tidb',
  },
  // {
  //   label: 'DB数据源',
  //   value: 2,
  // },
  // {
  //   label: 'WEB模板',
  //   value: 3,
  // },
]

/**
 * 配置-数据源-类型-反显
 */
export const CASE_DATASOURCE_TYPE_OBJ: Record<string, string> = {
  'mysql': 'mysql',
  'tidb': 'tidb'
};


/**
 * 配置-执行入口-类型-枚举
 */
export const CONF_DATASOURCE_TYPE_LABEL_ENUM = [
  {
    label: 'mysql',
    value: 'mysql',
  },
  {
    label: 'tidb',
    value: 'tidb',
  },
]

/**
 * 配置-数据源-环境-类型-枚举
 */
export const CONF_DATASOURCE_ENV_TYPE_ENUM = [
  {
    label: 'SIT',
    value: 'SIT',
  },
  {
    label: 'DEV',
    value: 'DEV',
  },
]

export const CONF_DATASOURCE_ENV_TYPE_ENUM_REACT = [
  {
    text: 'SIT',
    value: 'SIT',
  },
  {
    text: 'DEV',
    value: 'DEV',
  },
]

/**
 * 配置-数据源-环境-类型-反显
 */
export const CASE_DATASOURCE_ENV_TYPE_OBJ: Record<string, string> = {
  'SIT': 'SIT',
  'DEV': 'DEV',
};


/**
 * 配置-变量-类型-枚举
 */
export const CONF_VARIABLE_TYPE_ENUM = [
  {
    text: '字符型',
    value: 0,
  },
  {
    text: '枚举型',
    value: 1,
  },
  // {
  //   text: '文件型',
  //   value: 2,
  // },
]

/**
 * 配置-变量-类型-反显
 */
export const CONF_VARIABLE_TYPE_OBJ: Record<any, any> = {
  0: '字符型',
  1: '枚举型',
  2: '文件型',
};


/**
 * 配置-变量-性质-枚举
 */
export const CONF_VARIABLE_NATURE_ENUM = [
  {
    text: '系统内置',
    value: 0,
  },
  {
    text: '用户自定义',
    value: 1,
  },
]

/**
 * 配置-变量-性质-反显
 */
export const CONF_VARIABLE_NATURE_OBJ: Record<any, any> = {
  0: '系统内置',
  1: '用户自定义',
};

/**
 * 配置-函数-类型-枚举
 */
export const CONF_FUNCTION_CODE_TYPE_ENUM = [
  {
    text: 'Python',
    value: 'Python'
  },
  {
    text: 'JavaScript',
    value: 'JavaScript'
  },
  {
    text: 'Java',
    value: 'Java'
  },
]


/**
 * 配置-函数-类型-枚举-LABEL
 */
export const CONF_FUNCTION_CODE_TYPE_LABEL = [
  {
    label: 'Python',
    value: 'Python'
  },
  {
    label: 'JavaScript',
    value: 'JavaScript'
  },
  {
    label: 'Java',
    value: 'Java'
  },
]

/**
 * 配置-函数-类型-反显
 */
export const CONF_FUNCTION_CODE_TYPE_OBJ: Record<any, any> = {
  Python: 'Python',
  Java: 'Java',
  JavaScript: 'JavaScript',
};


/**
 * 配置-函数-性质-枚举
 */
export const CONF_FUNCTION_NATURE_ENUM = [
  {
    text: '系统内置',
    value: 1,
  },
  {
    text: '用户自定义',
    value: 2,
  },
]


/**
 * 配置-函数-性质-枚举
 */
export const CONF_FUNCTION_NATURE_ENUM_LABEL = [
  {
    label: '系统内置',
    value: 1,
  },
  {
    label: '用户自定义',
    value: 2,
  },
]

/**
 * 配置-关键字-类型-枚举
 */
export const CONF_KEYWORD_TYPE_ENUM = [
  {
    text: '方法',
    value: 0,
  },
  {
    text: '框架',
    value: 1,
  },
]

/**
 * 配置-关键字-类型-枚举
 */
export const CONF_KEYWORD_TYPE_ENUM_LABEL = [
  {
    label: '方法',
    value: 0,
  },
  {
    label: '框架',
    value: 1,
  },
]

/**
 * 配置-函数-性质-反显
 */
export const CONF_FUNCTION_NATURE_OBJ: Record<any, any> = {
  1: '系统内置',
  2: '用户自定义',
};

/**
 * 配置-函数-性质-反显
 */
export const CONF_KEYWORD_TYPE_OBJ: Record<any, any> = {
  0: '方法',
  1: '框架',
};

// 对话框默认配置
export const DIALOG_DEFAULT_OPTIONS = {
  showErrorMsg: false,
  showLoading: false,
};

/**
 * 配置-执行集-执行方式-反显
 */
export const CONF_EXECUTE_RUN_MODE_OBJ: Record<any, any> = {
  1: '并行',
  2: '串行',
};

//执行集-任务-状态-枚举
export const CASE_SET_TASK_STATUS_ENUM = [
  {
    label: '待处理',
    value: 'Prepare',
  },
  {
    label: '处理中',
    value: 'Underway',
  },
  {
    label: '已处理',
    value: 'Completed',
  },
];


//任务-类型-列表字段样式
export const CASE_SET_RUN_STATUS_STYLE_OBJ = {
  0: {
    color: 'rgb(57,159,14)',
    backgroundColor: '#f8ffee',
    borderColor: '#c2e999',
    label: '待处理'
  },
  1: {
    color: '#366cd5',
    backgroundColor: '#e9f4fe',
    borderColor: '#9cc9fa',
    label: '处理中'
  },
  2: {
    color: '#3bbbd2',
    backgroundColor: '#fafafa',
    borderColor: '#bbbbbb',
    label: '成功'
  },
  3: {
    color: '#f17b7b',
    backgroundColor: '#fafafa',
    borderColor: '#bbbbbb',
    label: '失败'
  }
};

//执行集-任务-状态-枚举
export const CASE_SET_RUN_STATUS_ENUM = [
  {
    label: '待处理',
    value: 0,
  },
  {
    label: '处理中',
    value: 1,
  },
  {
    label: '成功',
    value: 2,
  },
  {
    label: '失败',
    value: 3,
  },
];

// 任务-类型-下拉框枚举
export const TASK_TYPE_AMIS_ENUM = [
  {
    label: '自动化测试',
    value: 'AUTOMATED',
  },
  {
    label: '回归测试-手动触发',
    value: 'REGRESSION_MANUAL',
  },
  {
    label: '回归测试-CICD',
    value: 'REGRESSION_CICD',
  },
  {
    label: '回归测试-定时任务',
    value: 'REGRESSION_TIMED',
  },
  {
    label: '回归测试-接口变更任务',
    value: 'REGRESSION_CHANGED',
  }
];
