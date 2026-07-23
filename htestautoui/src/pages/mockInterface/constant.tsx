/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  Mock平台-接口管理-常量
 * @Author: chenjincheng@lattebank.com
 * @Date: 2025-04-01 11:49:07
 */
import React from 'react';
import './index.less'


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


export const INTERFACE_SOURCE = [
  {
    text: 'API平台',
    value: 0,
  },
  {
    text: '其他',
    value: 1,
  }
];

export const INTERFACESOURCEKEY: any = {
  0: 'API平台',
  1: '其他',
};


export const ERRORTEXT = '服务端错误，请稍后重试';
