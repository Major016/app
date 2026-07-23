/* eslint-disable no-template-curly-in-string */
/*
 * @Description: 任务中心-工具函数
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-11-17 10:00:00
 */

import moment from 'moment';
import { DATE_FORMAT_S } from '@/common/constant';
import {TASK_TYPE_DETAIL_COLOR_MAP} from "@/pages/TaskCenter/constant";

/**
 * 格式化时间为标准格式
 */
export const formatDateTime = (timestamp: any) => {
  if (!timestamp) return '-';
  return moment(timestamp).format(DATE_FORMAT_S);
};

/**
 * 计算耗时
 * @param startTime 开始时间
 * @param endTime 结束时间
 * @returns 耗时字符串，格式如 "2h 30m" 或 "45m" 或 "30s"
 */
export const calculateDuration = (startTime: any, endTime: any) => {
  if (!startTime || !endTime) return '-';

  const start = moment(startTime);
  const end = moment(endTime);
  const duration = moment.duration(end.diff(start));

  const hours = Math.floor(duration.asHours());
  const minutes = Math.floor(duration.asMinutes()) % 60;
  const seconds = Math.floor(duration.asSeconds()) % 60;

  if (hours > 0) {
    return `${hours}h ${minutes}m`;
  } else if (minutes > 0) {
    return `${minutes}m ${seconds}s`;
  } else {
    return `${seconds}s`;
  }
};

/**
 * REQ编号格式化
 */
export const formatReqId = (reqId: string | number) => {
  if (!reqId) return '-';
  return `REQ-${reqId}`;
};

/**
 * 格式化响应结果
 */
export const formatRes = (data: any, res: any) => {
  const { code, message: msg } = res;
  return {
    status: Number(code) === 10000 ? 0 : code,
    message: msg,
    data,
  };
};


/**
 * 将任务类型字符串转换为对象数组
 * @param data 任务类型字符串，例如 "需求分析,规则提取"
 * @returns 对象数组，格式: [{type: string, color: string}, ...]
 */
export const getTaskType = (data: any): Array<{ type: string; color: string }> => {
  if (!data || typeof data !== 'string') {
    return [];
  }

  // 按逗号分割并去除空格
  const typeList = data.split(',').map((item: string) => item.trim()).filter(Boolean);

  // 转换为对象数组
  return typeList.map((type: string) => ({
    type,
    color: TASK_TYPE_DETAIL_COLOR_MAP[type] || '#666666', // 默认颜色
  }));
}

// 解析配置值字符串为数组
export const parseConfigValue = (configValue: string): any[] => {
  try {
    // 先尝试直接 JSON.parse（如果已经是标准 JSON）
    return JSON.parse(configValue);
  } catch (e) {
    // 如果不是标准 JSON，尝试将 JavaScript 对象字面量转换为 JSON
    try {
      // 移除换行符和多余空格
      let cleanedStr = configValue.trim().replace(/\n/g, '').replace(/\s+/g, ' ');
      // 将属性名加上双引号：{ value:  -> { "value":
      cleanedStr = cleanedStr.replace(/([{,]\s*)([a-zA-Z_$][a-zA-Z0-9_$]*)\s*:/g, '$1"$2":');
      // 将单引号字符串值改为双引号：'xxx' -> "xxx"
      cleanedStr = cleanedStr.replace(/'([^']*)'/g, '"$1"');
      return JSON.parse(cleanedStr);
    } catch (e2) {
      // 如果还是失败，使用 Function 构造函数（相对安全）
      try {
        // eslint-disable-next-line no-new-func
        const parsed = new Function('return ' + configValue)();
        return Array.isArray(parsed) ? parsed : [];
      } catch (e3) {
        console.error('解析配置值失败:', e3);
        return [];
      }
    }
  }
};

