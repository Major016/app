/* eslint-disable no-template-curly-in-string */
/*
 * @Description: 任务中心-常量
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-11-17 10:00:00
 */
import React from 'react';
import './index.less';

// 任务类型-下拉框枚举（字符串类型）
export const TASK_CENTER_TYPE_ENUM = [
  {
    text: '需求分析',
    value: '需求分析',
  },
  {
    text: '规则提取',
    value: '规则提取',
  },
  {
    text: '用例生成',
    value: '用例生成',
  },
];

// 任务类型-列表字段反显（字符串类型）
export const TASK_CENTER_TYPE_OBJ: Record<string, string> = {
  需求分析: '需求分析',
  规则提取: '规则提取',
  用例生成: '用例生成',
};

// 处理方式-下拉框枚举（数字类型）
export const TASK_CENTER_PROCESS_METHOD_ENUM = [
  {
    text: '批量处理',
    value: 1,
  },
  {
    text: '即时聊天',
    value: 2,
  },
];

// 处理方式-列表字段反显（数字类型）
export const TASK_CENTER_PROCESS_METHOD_OBJ: Record<number, string> = {
  1: '批量处理',
  2: '即时聊天',
};

// 缓存-列表字段反显（数字类型）
export const TASK_CENTER_IS_CACHE_OBJ: Record<number, string> = {
  1: '使用',
  0: '不使用',
};

// 处理状态-下拉框枚举（字符串类型）
export const TASK_CENTER_STATUS_ENUM = [
  {
    text: '待处理',
    value: '待处理',
  },
  {
    text: '处理中',
    value: '处理中',
  },
  {
    text: '处理完成',
    value: '处理完成',
  },
];

// 处理状态-列表字段反显（字符串类型）
export const TASK_CENTER_STATUS_OBJ: Record<string, string> = {
  待处理: '待处理',
  处理中: '处理中',
  处理完成: '处理完成',
};


// 处理状态-样式对象
export const TASK_CENTER_STATUS_STYLE_OBJ: Record<string, any> = {
  待处理: {
    color: 'rgba(57, 159, 14, 100)',
    backgroundColor: '#f8ffee',
    borderColor: '#c2e999',
    label: '待处理'
  },
  处理中: {
    color: '#366cd5',
    backgroundColor: '#e9f4fe',
    borderColor: '#9cc9fa',
    label: '处理中'
  },
  处理完成: {
    color: '#1e1e1e',
    backgroundColor: '#fafafa',
    borderColor: '#bbbbbb',
    label: '处理完成'
  },
};

// 分析方式-列表字段反显（数字类型）
export const ANALYSIS_TYPE_OBJ: Record<number, string> = {
  1: '全文',
  2: '切片',
};

export const ERRORTEXT = '服务端错误，请稍后重试';

// REQ 列表
export const REQ_LIST = ['REQ-1008', 'REQ-1009', 'REQ-1010', 'REQ-1011', 'REQ-1012'];


// 分析方式选项（数字类型，用于提交）
export const ANALYSIS_TYPE_OPTIONS = [
  { value: 1, label: '全文' },
  { value: 2, label: '切片' },
];

// 默认分析方式（数字类型）
export const DEFAULT_ANALYSIS_TYPE = 1;

// 任务类型选项（用于表单下拉框）
export const TASK_TYPE_OPTIONS = [
  { value: '需求分析', label: '需求分析' },
  // { value: '规则提取', label: '规则提取' },
  // { value: '用例生成', label: '用例生成' },
];

// 默认处理方式（数字类型）
export const DEFAULT_PROCESS_METHOD = 1;

// 默认状态（字符串类型）
export const DEFAULT_STATUS = '待处理';

// 默认分析方式（字符串，已废弃，使用 DEFAULT_ANALYSIS_TYPE）
export const DEFAULT_ANALYSIS_METHOD = '不切片';

export const TASK_TYPE_TABLE_COLOR_MAP: Record<string, string> = {
  '需求分析': 'blue',
  '规则提取': 'green',
  '用例生成': 'orange',
};

export const TASK_TYPE_DETAIL_COLOR_MAP: Record<string, string> = {
  '需求分析': 'rgb(93 178 244)',
  '规则提取': '#73c873',
  '用例生成': '#edb54f',
};


//任务-类型-列表字段样式
export const MOCK_LOG_IS_CURRENT_OBJ = {
  true: {
    color: 'rgb(57,159,14)',
    backgroundColor: '#f8ffee',
    borderColor: '#c2e999',
    label: '是'
  },
  false: {
    label: '否'
  }
};

export const MOCK_LOG_IS_CURRENT_ENUM: any = {
  1: '是',
};

// 处理类型-列表字段反显（数字类型）
export const PROCESS_TYPE_OBJ: Record<number, string> = {
  1: '文档预处理',
  2: '图片预处理',
  21: '图片预处理过程数据',
  3: '文档切片',
  4: '需求分析',
  41: '需求分析结果汇总',
  42: '需求分析结果解析',
  5: '规则提取',
  6: '用例生成',
};

// 处理结果-列表字段反显（数字类型）
export const PROCESS_RESULT_OBJ: Record<number, string> = {
  0: '处理中',
  1: '成功',
  2: '失败',
};

// 处理结果-样式对象
export const PROCESS_RESULT_STYLE_OBJ: Record<number, any> = {
  0: {
    color: '#366cd5',
    backgroundColor: '#e9f4fe',
    borderColor: '#9cc9fa',
    label: '处理中'
  },
  1: {
    color: 'rgba(57, 159, 14, 100)',
    backgroundColor: '#f8ffee',
    borderColor: '#c2e999',
    label: '成功'
  },
  2: {
    color: '#ff4d4f',
    backgroundColor: '#fff1f0',
    borderColor: '#ffccc7',
    label: '失败'
  },
};
