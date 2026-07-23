/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  Mock平台-场景管理-常量
 * @Author: chenjincheng@lattebank.com
 * @Date: 2025-04-01 11:49:07
 */
import React from 'react';
import './index.less'
import {CASE_DATA_RIGHT_MOUSE_BASIC_TYPE} from "@/pages/case/constant";


export const SWITCHFLAG = [
  {
    text: '开',
    value: 1,
  },
  {
    text: '关',
    value:  0,
  }
];

export const APPSOURCE = [
  {
    text: '应用中心',
    value: 0,
  },
  {
    text: '其他',
    value: 1,
  }
];

export const SWITCHFLAGKEY: any = {
  0: '关',
  1: '开',
};

export const APPSOURCEKEY: any = {
  0: '应用中心',
  1: '其他',
};


export const SCENE_IS_TIMEOUT = [
  {
    label: '否',
    value: 0,
  },
  {
    label: '是',
    value: 1,
  }
];

export const SCENE_SOURCE = [
  {
    text: 'API平台',
    value: 0,
  },
  {
    text: '自定义',
    value: 1,
  }
];

export const SCENE_SOURCE_KEY: any = {
  0: 'API平台',
  1: '自定义',
};


export const ISTIMEOUTKEY: any = {
  0: '否',
  1: '是',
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


//Mock-应答数据-右键-基本类型
export const MOCK_RESP_DATA_RIGHT_MOUSE_BASIC_TYPE = [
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
];

//Mock-应答数据-右键-基本类型+itemReference
export const MOCK_RESP_DATA_RIGHT_MOUSE_BASIC_ITEM_TYPE = [
  ...MOCK_RESP_DATA_RIGHT_MOUSE_BASIC_TYPE,
  {
    key: '10',
    label: '新增Item',
  },
  {
    key: '13',
    label: '删除Item',
  },
];

//Mock-应答数据-右键-引用类型
export const MOCK_RESP_DATA_RIGHT_MOUSE_BODY_REFERENCE_TYPE = [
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


//Mock-应答数据-右键-引用类型
export const MOCK_RESP_DATA_RIGHT_MOUSE_REFERENCE_TYPE = [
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

//Mock-应答数据-右键-引用类型+item
export const MOCK_RESP_DATA_RIGHT_MOUSE_REFERENCE_ITEM_TYPE = [
  ...MOCK_RESP_DATA_RIGHT_MOUSE_REFERENCE_TYPE,
  {
    key: '10',
    label: '新增Item',
  },
  {
    key: '13',
    label: '删除Item',
  },
]







export const ERRORTEXT = '服务端错误，请稍后重试';
