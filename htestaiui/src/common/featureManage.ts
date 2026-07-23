// 特征管理-脚本类型
export const FEATURE_SCRIPT_TYPE: { [key: string]: any } = {
  SQL: 'SQL',
  PYTHON: 'PYTHON',
};

// 特征管理-特征或特征逻辑等相关状态
export const FEATURE_STATUS_EEM: { [key: string]: any } = {
  HIS: '历史',
  NOW: '正式',
  DRAFT: '草稿',
};

// 特征组类型
export const FEATURE_GROUP_TYPE_ENUM: { [key: string]: any } = {
  OFFLINE: '离线',
  NEARBY: '准实时',
  REALTIME: '强实时',
};

// 特征组注册方式
export const REGISTER_TYPE_ENUM: { [key: string]: any } = {
  TABLE: '宽表',
  MINING: '挖掘',
  MANUAL: '手工',
};

// 特征组状态
export const GROUP_STATE_ENUM: { [key: string]: any } = {
  INIT: '初始化',
  MINING: '挖掘',
  MANUAL: '手工',
};

// 主题域
export const DOMAIN_NAME_ENUM: { [key: string]: any } = {
  UID: '用户',
  DEV_ID: '设备',
  ACT_NO: '账户',
  STG_ORD_NO: '订单',
  STG_PLN_NO: '重资产分期计划',
  LAW_ID: '案件',
  DATA_ID: '报告',
  TABLE_NAME: '报告',
  ARRAY_INDEX: '报告',
  AST_ID: '资金计划',
  IP: 'IP地址',
  ADV_PLN_ID: '广告计划',
  ADV_MTR_ID: '广告素材',
  ADV_ACT_ID: '广告账户',
  CRD_ID: '银行卡',
  BHV_ID: '信息采集',
  // STG_PLN_NO: '轻资产分期计划',
  ADV_CMP_ID: '广告组',
};

// 模型特征类型
export const MODEL_FEATURE_TYPE_ENUM: { [key: string]: any } = {
  NUMBER: '数值型',
  TIME: '时间型',
  DISORDERED: '无序类别',
  ORDERED: '有序类别',
};

export const MODEL_FEATURE_TYPE_OPTIONS = [
  {
    text: '数值型',
    label: '数值型',
    value: 'NUMBER',
  },
  {
    text: '时间型',
    label: '时间型',
    value: 'TIME',
  },
  {
    text: '无序类别',
    label: '无序类别',
    value: 'DISORDERED',
  },
  {
    text: '有序类别',
    label: '有序类别',
    value: 'ORDERED',
  },
];

// 特征组状态
export const FEATURE_STATE_EUNM: { [key: string]: string } = {
  INIT: '初始化',
  ONLINE: '已注册',
  OFFLINE: '已注销',
  LOGOUT: '已注销',
  REGISTER: '已注册',
};

export const FEATURE_STATE_OPTIONS = [
  {
    text: '初始化',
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

// 线上特征key 过滤
export const SERVERKEY_FILTER_ENUM = {
  OFFLINE: '已上线',
  ONLINE: '已下线',
};
export const SERVERKEY_FILTER_OPTIONS = [
  {
    label: '已上线',
    text: '已上线',
    value: 'ONLINE',
  },
  {
    text: '已下线',
    label: '已下线',
    value: 'OFFLINE',
  },
];

// 特征组状态样式
export const FEATURE_STATE_STYLE: {
  [key: string]: {
    color: string;
    backgroundColor: string;
    borderColor: string;
  };
} = {
  INIT: {
    color: 'rgba(57, 159, 14, 100)',
    backgroundColor: '#f8ffee',
    borderColor: '#c2e999',
  },
  ONLINE: {
    color: '#366cd5',
    backgroundColor: '#e9f4fe',
    borderColor: '#9cc9fa',
  },
  REGISTER: {
    color: '#366cd5',
    backgroundColor: '#e9f4fe',
    borderColor: '#9cc9fa',
  },
  OFFLINE: {
    color: '#1e1e1e',
    backgroundColor: '#fafafa',
    borderColor: '#bbbbbb',
  },
  LOGOUT: {
    color: '#1e1e1e',
    backgroundColor: '#fafafa',
    borderColor: '#bbbbbb',
  },
  LOCK: {
    color: '#c7702b',
    backgroundColor: '#fef7e8',
    borderColor: '#fadca7',
  },
};

// 特征补录任务状态
export const SUPPLEMENT_TASK_STATUS: {
  [key: string]: {
    value: number;
    label: string;
  };
} = {
  INIT: {
    value: 1,
    label: '初始化',
  },
  AUDITING: {
    value: 2,
    label: '审核中',
  },
  RUNNING: {
    value: 3,
    label: '运行中',
  },
  SUCCESS: {
    value: 4,
    label: '执行成功',
  },
  ERROR: {
    value: 5,
    label: '异常',
  },
  REJECTED: {
    value: 6,
    label: '审核拒绝',
  },
};

export const FEATURE_STATE_ENUM: { [key: string]: string } = {
  INIT: '初始化',
  REGISTER: '已注册',
  LOGOUT: '已注销',
};

export const SAFE_LEVEL_OPTIONS = [
  {
    label: 'L1',
    value: 'L1',
  },
  {
    label: 'L2',
    value: 'L2',
  },
  {
    label: 'L3',
    value: 'L3',
  },
  {
    label: 'L4',
    value: 'L4',
  },
  {
    label: 'L5',
    value: 'L5',
  },
];

// amis Select公共配置
export const SELECT_OPTIONS = {
  popOverContainerSelector: 'body',
};
