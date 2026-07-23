/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板模块-工具
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 11:39:07
 */

import {message as Message} from 'antd';

/**
 * 数组转树形结构
 * @param arrayList
 */
export const recurseArrayToTreeNode = (arrayList: any[]) => {
  // 用于存储处理后的数据
  const result: any[] = [];
  // 用于跟踪当前处理的根节点的 key
  let rootKey = "";

  // 1. 遍历数据，确定根节点并标记子节点的父节点
  arrayList.forEach(item => {
    if (item?.isRoot) {
      // 如果是根节点，更新 rootKey 并将其添加到 result 中，同时初始化 children 数组
      rootKey = item.key;
      result.push({...item, children: []});
    } else {
      // 如果是子节点，将其 parentKey 设置为当前的 rootKey，并添加到 result 中
      result.push({...item, parentKey: rootKey});
    }
  });

  // 2. 过滤出所有的根节点
  const rootTreeNode = arrayList.filter((item) => item?.isRoot);

  // 3. 用于存储最终结果的树形结构
  const newTreeNode: any[] = [];

  // 遍历所有根节点
  rootTreeNode.forEach((rootNode: any) => {
    // 初始化当前根节点的子节点数组
    const childTreeNode: any[] = [];
    // 遍历 result，找到并收集所有与当前根节点匹配的子节点
    result.forEach((node: any) => {
      if (node?.parentKey === rootNode?.key) {
        childTreeNode.push(node);
      }
    });
    // 将当前根节点及其子节点添加到 newTreeNode 中
    newTreeNode.push({
      ...rootNode,
      children: childTreeNode
    });
  });

  // 返回最终的树形结构
  return newTreeNode;
}

/**
 * 树形结构转数组
 * @param activeId
 * @param prevState
 */
export const treeNodeRecurseToArray = (activeId: any, prevState: any) => {
  const nodeList: any[] = []
  let isLength = 0
  const recurse = (active: any, nodes: any) => {
    nodes.forEach((node: any) => {
      if (node?.key === active && nodes?.length === 1) {
        Message.warning("片段下必须保留一个步骤！")
        isLength = 1
      }
      if (node?.key) {
        nodeList.push(node);
      }
      if (node?.children && Array.isArray(node?.children)) {
        recurse(active, node?.children)
      }
    })
  }
  recurse(activeId, prevState)
  return isLength === 1 ? null : nodeList;
}

export const collectItems = (data: any[]) => {
  const items: string[] = [];
  if (!data?.length) return []
  const recurse = (keys: any[]) => {
    keys.forEach((item) => {
      if (item?.key) {
        items.push(item.key);
      }
      if (item?.children && Array.isArray(item?.children)) {
        recurse(item?.children)
      }
    });
  }
  recurse(data)
  return items;
}

export const buildTmplParam = (templateId: any, data: any) => {

  const sections: any[] = [];
  if (data?.length > 0) {
    data.forEach((item: any) => {
      const child: any = [];
      if (item?.children && item?.children.length > 0) {
        item?.children?.forEach((childItem: any) => {
          child.push(childItem?.id)
        })
      }
      sections.push({
        sectionId: item?.id,
        stepIds: child
      })
    })
  }

  return {
    entityId: templateId,
    sections: sections
  }
}


export const replaceStepFieldValue = (item: any, datasource: any) => {
  const newDatasource: any[] = []

  datasource.forEach((data: any) => {
    if (data?.children && data?.children.length > 0) {
      const newChildren: any[] = []
      data?.children?.forEach((childItem: any)=> {
        if (childItem?.stepFieldVOList && childItem?.stepFieldVOList.length > 0) {
          const newStepFieldVOList: any[] = []
          childItem?.stepFieldVOList?.forEach((stepFieldVO: any) => {
            if (item?.stepFieldId === stepFieldVO?.stepFieldId) {
              newStepFieldVOList.push(item)
            } else {
              newStepFieldVOList.push(stepFieldVO)
            }
          })
          newChildren.push({
            ...childItem,
            stepFieldVOList: newStepFieldVOList
          })
        } else {
          newChildren.push(childItem)
        }
      })
      newDatasource.push({
        ...data,
        children: newChildren
      })
    } else {
      newDatasource.push(data)
    }
  })
  return newDatasource;
}

// const newStepFieldVOList: any[] = []
// data?.stepFieldVOList?.forEach((stepFieldVO: any) => {
//   if (item?.stepFieldId === stepFieldVO?.stepFieldId) {
//     newStepFieldVOList.push(item)
//   } else {
//     newStepFieldVOList.push(stepFieldVO)
//   }
// })
// newDatasource.push({
//   ...data,
//   stepFieldVOList: newStepFieldVOList
// })
