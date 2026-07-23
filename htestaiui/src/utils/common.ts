/* eslint-disable no-debugger */
/* 一些通用方法 */

import {ScopedContext} from '@dataseed/amis';

/**
 * 给Input添加Enter事件， 为了可以拿到amis的input, 所以选择用name获取组件， name需保持唯一
 * @param name
 * @param callBack
 * @returns
 */
const enterListeners = new Map<string, any>();

export const addEnterEventListener = (name: string, callBack: () => void) => {
  const inputs = document.getElementsByName(name);
  if (inputs.length) {
    const key = `${name}-enterListener`;
    let listener = enterListeners.get(key);
    if (listener) {
      inputs[0].removeEventListener('keypress', listener);
      enterListeners.delete(key);
    }
    listener = inputs[0].addEventListener('keypress', (event) => {
      if (event.key === 'Enter') {
        event.preventDefault();
        callBack();
      }
    });
    enterListeners.set(key, listener);
  }
};

// 获取amis组件实例
export const getComponentInstance = (componentId: string) => {
  const scopedContext: any = ScopedContext;
  return scopedContext?._currentValue?.getComponentById(componentId);
};

// 重载amis组件
export const reloadComponent = (componentId: string) =>
  getComponentInstance(componentId)?.reload?.();

// amis组件 setData
export const setComponentData = (
  componentId: string,
  data?: { [key: string]: any },
) => getComponentInstance(componentId)?.props?.store?.updateData?.(data); // <data,tag,replace>

// amis组件 getData
// 更新后获取最新数据用setTimeout包裹
export const getComponentData = (componentId: string, name?: any) =>
  getComponentInstance(componentId)?.props?.data?.[name];

export const getKeyByValue = (object: any, value: any) => {
  for (const key in object) {
    if (Object.prototype.hasOwnProperty.call(object, key)) {
      if (object[key] === value) {
        return key;
      }
    }
  }
  return null;
};


export const isRequired = (label: string) => [
  {
    required: true,
    message: `${label}必填`,
  },
];


export const timestampFormatDate = (timestamp: any) => {
  if (!timestamp) {
    return timestamp
  }

  let date = new Date(timestamp);

  let y = date.getFullYear();

  let MM: string | number = date.getMonth() + 1;
  MM = MM < 10 ? ('0' + MM) : MM;

  let d: string | number = date.getDate();
  d = d < 10 ? ('0' + d) : d;

  let h: string | number = date.getHours();
  h = h < 10 ? ('0' + h) : h;

  let m: string | number = date.getMinutes();
  m = m < 10 ? ('0' + m) : m;

  let s: string | number = date.getSeconds();
  s = s < 10 ? ('0' + s) : s;

  return y + '-' + MM + '-' + d + ' ' + h + ':' + m + ':' + s
};

// 字符串截取函数，封装了 slice 方法
export function stringSlice(str: string, start: number, end?: number): string {
  return str.slice(start, end);
}

// 格式化 Amis API 响应
export const formatRes = (data: any, res: any) => {
  const { code, message: msg } = res;
  return {
    status: Number(code) === 10000 ? 0 : code,
    message: msg,
    data,
  };
};
