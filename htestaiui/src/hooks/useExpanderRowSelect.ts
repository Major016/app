import { useEffect, useState } from 'react';

/**
 * 根据key 更新匹配对象中的 匹配字段的值 返回更新后的结果
 * @param props
 * @returns
 */
export const updateSpecifiedKeyValue = (
  list: any[],
  key: string,
  updateObj: Object,
): any[] => {
  return list.map((item) => {
    if (item.key === key) {
      return {
        ...item,
        ...updateObj,
      };
    }
    const obj = item;
    if (item?.childParams?.length > 0) {
      obj.childParams = updateSpecifiedKeyValue(
        item.childParams,
        key,
        updateObj,
      );
    }
    return obj;
  });
};

/**
 * 初始化捞出需要展开的行key
 * @param lines
 * @param arr
 * @returns
 */
export const addExpandedRowKeys = (
  lines: any[] = [],
  arr: string[],
): string[] =>
  lines.reduce((pre, next) => {
    if ((next.children?.length || 0) > 0) {
      pre.push(next?.paramKey as string);
      addExpandedRowKeys(next.children, pre);
    }
    return pre;
  }, arr);

export const addExpandedRowReqKeys = (
  lines: any[] = [],
  arr: string[],
): string[] =>
  lines.reduce((pre, next) => {
    if ((next.children?.length || 0) > 0) {
      pre.push(next?.key as string);
      addExpandedRowReqKeys(next.children, pre);
    }
    return pre;
  }, arr);

/**
 * 组件默认展开控制 多级嵌套场景
 * @param list
 * @returns
 */
const useExpanderRowSelect = (list: any[]): Record<string, any> => {
  const [expandedRowKeys, setExpandedRowKeys] = useState<string[]>([]);
  useEffect(() => {
    setExpandedRowKeys(addExpandedRowKeys(list, []));
  }, [list]);

  const onExpand = (expanded: boolean, record: Record<string, any>) => {
    if (expandedRowKeys.includes(record.paramKey)) {
      setExpandedRowKeys(expandedRowKeys.filter((item) => item !== record.paramKey));
      return;
    }
    setExpandedRowKeys([...expandedRowKeys, record.paramKey]);
  };

  return { expandedRowKeys, onExpand, updateSpecifiedKeyValue };
};

export const useExpanderRowReqSelect = (list: any[]): Record<string, any> => {
  const [expandedRowKeys, setExpandedRowKeys] = useState<string[]>([]);
  useEffect(() => {
    setExpandedRowKeys(addExpandedRowReqKeys(list, []));
  }, [list]);

  const onExpand = (expanded: boolean, record: Record<string, any>) => {
    if (expandedRowKeys.includes(record.key)) {
      setExpandedRowKeys(expandedRowKeys.filter((item) => item !== record.key));
      return;
    }
    setExpandedRowKeys([...expandedRowKeys, record.key]);
  };

  return { expandedRowKeys, onExpand, updateSpecifiedKeyValue };
};

export default useExpanderRowSelect;
