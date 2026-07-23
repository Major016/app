/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务模块-工具
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-21 11:39:07
 */

import moment from 'moment';
import {DATE_FORMAT_D, DATE_FORMAT_S} from '@/common/constant';
import {useLocation} from 'umi';
import {RUN_STATUS_LEFT_TREE_ICON} from "@/pages/task/constant";

// return "2024-01-01~2024-01-01"
export const splicingStartAndEndDay = (timestampStart: any, timestampEnd: any) => {
  if (timestampStart && timestampEnd) {
    const startDate = moment(timestampStart).format(DATE_FORMAT_D);
    const endDate = moment(timestampEnd).format(DATE_FORMAT_D);
    return startDate + '~' + endDate;
  }
  return '-'
};

// Task-Number拼接
export const splicingTaskNumber = (number: any) => {
  if (typeof number === 'number' && number) {
    let s = number.toString();
    while (s.length < 6) {
      s = '0' + s;
    }
    return 'TASK-' + s;
  }
  return number;
};

// Case-Number拼接
export const splicingCaseNumber = (number: any) => {
  if (typeof number === 'number' || typeof number === 'string') {
    let s = number.toString();
    while (s.length < 6) {
      s = '0' + s;
    }
    return 'CASE-' + s;
  }
  return '-'
};

// Template-Number拼接
export const splicingTmpNumber = (number: any) => {
  if (typeof number === 'number' || typeof number === 'string') {
    let s = number.toString();
    while (s.length < 6) {
      s = '0' + s;
    }
    return 'TMPL-' + s;
  }
  return '-'
};

// [M, M] => [s, e]
export const parseTableSearchTime = (plannedTime: any) => {
  if (plannedTime && plannedTime.length > 0) {
    const planStartTime = plannedTime[0].valueOf();
    const planEndTime = plannedTime[1].valueOf();
    const startDate = moment(planStartTime).format(DATE_FORMAT_D);
    const endDate = moment(planEndTime).format(DATE_FORMAT_D);
    return [startDate, endDate]
  }
  return plannedTime
};

export const parseTableSearchTimeFormat_S = (plannedTime: any) => {
  if (plannedTime && plannedTime.length > 0) {
    const planStartTime = plannedTime[0].valueOf();
    const planEndTime = plannedTime[1].valueOf();
    const startDate = moment(planStartTime).format(DATE_FORMAT_S);
    const endDate = moment(planEndTime).format(DATE_FORMAT_S);
    return [startDate, endDate]
  }
  return plannedTime
};

export const formatRes = (data: any, res: any) => {
  const { code, message: msg } = res;
  return {
    status: Number(code) === 10000 ? 0 : code,
    message: msg,
    data,
  };
};


export const mapLeftTreeData = (data: any) => {
  const newTreeData: never[] = [];
  const dfs = (data: any[], parent: any[]) => {
    for (let i = 0; i < data.length; i++) {
      const {children = [], id, caseId, runStatus, caseType} = data[i];
      const key = `${id}`;
      const nodeData = {
        ...data[i],
        key,
        title: children.length > 0 || caseType === 1 ||  caseType === 3 ? `第${data.length - i}次` : splicingCaseNumber(caseId),
        icon: RUN_STATUS_LEFT_TREE_ICON[runStatus],
      }
      const newChildren: any[] = [];
      nodeData.children = newChildren;
      dfs(children, newChildren);
      parent.push(nodeData);
    }
  };
  dfs(data, newTreeData);
  return newTreeData;
}




export const filterTreeData = (data: any, level = 0, isOption?: boolean) => {
  if (isOption)
    return data?.map((item: any) => {
      const newItem: any = {};
      if (level !== 3) {
        newItem.disabled = true;
      } else {
        newItem.value = item?.nodeCode;
      }
      newItem.label = item?.nodeName;
      if (item?.hasChildNode) {
        newItem.children = filterTreeData(item?.children, level + 1, isOption);
      }
      return newItem;
    });
  return data?.map((item: any) => {
    const newItem = { ...item };
    if (level !== 3) {
      newItem.checkable = false;
      newItem.selectable = false;
    }
    if (newItem?.hasChildNode) {
      newItem.children = filterTreeData(newItem?.children, level + 1);
    }
    return newItem;
  });
};

export const featureToGroup = (str: string) => {
  if (!str) return str;
  return str.replace('fg', 'ftr');
};


export const getSelectedItem = (selectItem: string, itemList: any) => {
  if (itemList.length > 0 && selectItem) {
    const selectList = [];
    for (const key in itemList) {
      selectList.push(itemList[key][selectItem])
    }
    return selectList;
  }
  return []
}

