export const ERRORTEXT = '服务端错误，请稍后重试';



export const MOCK_SESSION_LIST = [
  {
    key: '5',
    label: 'New session',
    group: 'Today',
  },
  {
    key: '4',
    label: 'What has Ant Design X upgraded?',
    group: 'Today',
  },
  {
    key: '3',
    label: 'New AGI Hybrid Interface',
    group: 'Today',
  },
  {
    key: '2',
    label: 'How to quickly install and import components?',
    group: 'Yesterday',
  },
  {
    key: '1',
    label: 'What is Ant Design X?',
    group: 'Yesterday',
  },
];

export const MOCK_SUGGESTIONS = [
  { label: '生成用例', value: 'case' },
  // { label: 'Draw a picture', value: 'draw' },
  // {
  //   label: 'Check some knowledge',
  //   value: 'knowledge',
  //   icon: <OpenAIFilled />,
  //   children: [
  //     { label: 'About React', value: 'react' },
  //     { label: 'About Ant Design', value: 'antd' },
  //   ],
  // },
];
export const MOCK_QUESTIONS = [
  '输入 PRD、需求文档或用户故事，我将自动提取关键流程并生成对应测试用例',
  '基于 Swagger/OpenAPI/YAPI 数据自动生成 API 测试用例',
  '上传现有用例，我帮你找出冗余、缺失和边界场景，进行结构优化',
];
export const AGENT_PLACEHOLDER = 'Generating content, please wait...';



export const RULE_TYPE_ENUM = [
  {text: '界面交互', value: '界面交互'}
  ,{text: '字段校验', value: '字段校验'}
  ,{text: '多元素联动', value: '多元素联动'}
  ,{text: '状态流转', value: '状态流转'}
  ,{text: '逻辑处理', value: '逻辑处理'}
  ,{text: '权限控制', value: '权限控制'}
  ,{text: '反馈提示', value: '反馈提示'}
  ,{text: '数据安全', value: '数据安全'}
  ,{text: '跨模块协同', value: '跨模块协同'}
  ,{text: '兼容与性能', value: '兼容与性能'}
];

export const RULE_TYPE_OBJ: any = {
  "界面交互": "界面交互",
  "字段校验": "字段校验",
  "多元素联动": "多元素联动",
  "状态流转": "状态流转",
  "逻辑处理": "逻辑处理",
  "权限控制": "权限控制",
  "反馈提示": "反馈提示",
  "数据安全": "数据安全",
  "跨模块协同": "跨模块协同",
  "兼容与性能": "兼容与性能",
};

export const RULE_PRIORITY_ENUM = [
  {
    text: 'P0',
    value: 0,
  },
  {
    text: 'P1',
    value: 1,
  },
  {
    text: 'P2',
    value: 2,
  },
];

export const RULE_PRIORITY_OBJ: any = {
  0: 'P0',
  1: 'P1',
  2: 'P2'
};

export const RULE_ACCEPT_ENUM = [
  {
    text: '我采纳的',
    value: 1,
  },
];

export const RULE_ACCEPT_OBJ: any = {
  1: '我采纳的'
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
