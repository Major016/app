/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-工具
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-05 09:39:07
 */

// @ts-ignore
import {splicingCaseNumber} from "@/pages/task/utils";
import {CASE_DATA_LEFT_TREE_ICON, CASE_DATA_TYPE_BASIC_LIST} from "@/pages/case/constant";
import {message} from 'antd';
import {TreeNode} from "@/pages/case/type";

// @ts-ignore
export const findNodeByKey = (data: any, key: any) => {
  for (let i = 0; i < data.length; i++) {
    const item = data[i];
    if (item.key === key) {
      return item;
    }
    if (item.children) {
      // @ts-ignore
      const found = findNodeByKey(item.children, key);
      if (found) return found;
    }
  }
  return null;
};

// @ts-ignore
export const findNodeByParamName = (data: any, key: any) => {
  for (let i = 0; i < data.length; i++) {
    const item = data[i];
    if (item.paramName === key) {
      return item;
    }
    if (item.children) {
      // @ts-ignore
      const found = findNodeByParamName(item.children, key);
      if (found) return found;
    }
  }
  return null;
};

// @ts-ignore
export const findNodeByName = (data: any, key: any) => {
  for (let i = 0; i < data.length; i++) {
    const item = data[i];
    if (item.name === key) {
      return item;
    }
    if (item.children) {
      // @ts-ignore
      const found = findNodeByParamName(item.children, key);
      if (found) return found;
    }
  }
  return null;
};

export const mapLeftTreeData = (data: any) => {
  const newTreeData: never[] = [];
  if (data instanceof Object) {
    data = [data]
  }
  const dfs = (data: any[], parent: any[]) => {
    for (let i = 0; i < data.length; i++) {
      const {children = [], id, name, type} = data[i];
      const key = generateRandom();
      const nodeData = {
        ...data[i],
        key,
        title: type === 'Aa' ? truncateText(name, 10) : name,
        icon: CASE_DATA_LEFT_TREE_ICON[type],
      };
      const newChildren: any[] = [];
      nodeData.children = newChildren;
      dfs(children, newChildren);
      parent.push(nodeData);
    }
  };
  dfs(data, newTreeData);
  return newTreeData;
}

export const mapInitTreeData = (data: any) => {
  const newTreeData: never[] = [];
  const dfs = (data: any[], parent: any[]) => {
    for (let i = 0; i < data.length; i++) {
      const {children = [], id, name, type, paramKey, paramSeq} = data[i];
      const key = paramSeq ? paramKey + paramSeq : paramKey
      const nodeData = {
        ...data[i],
        key,
      };
      const newChildren: any[] = [];
      children?.length > 0 ? nodeData.children = newChildren : undefined;
      dfs(children, newChildren);
      parent.push(nodeData);
    }
  };
  dfs(data, newTreeData);
  return newTreeData;
}

export const mapInitTmplTreeData = (data: any) => {
  const newTreeData: any[] = [];

  for (let i = 0; i < data.length; i++) {
    const {children = [], id, name} = data[i];

    const newChildren: any[] = [];
    for (let j = 0; j < children.length; j++) {
      const {stepFieldVOList = [], id, name} = children[j];

      const newStepData: any[] = [];
      for (let k = 0; k < stepFieldVOList.length; k++) {
        const {name} = stepFieldVOList[k];
        newStepData.push({
          ...stepFieldVOList[k],
          id: name,
          key: generateRandom(),
        })
      }
      newChildren.push({
        ...children[j],
        key: generateRandom(),
        children: newStepData
      })
    }
    newTreeData.push(
      {
        ...data[i],
        key: generateRandom(),
        children: newChildren
      }
    )
  }
  return newTreeData;
}

// const dfs = (data: any[], parent: any[]) => {
//   for (let i = 0; i < data.length; i++) {
//     const {children = [], stepFieldVOList = [], id, name } = data[i];
//     const key = generateRandom();
//     const nodeData = {
//       ...data[i],
//       key,
//     };
//     const newChildren: any[] = [];
//     if (children) {
//       children?.length > 0 ? nodeData.children = newChildren : undefined;
//     } else {
//       stepFieldVOList?.length > 0 ? nodeData.children = newChildren : undefined;
//     }
//     dfs(children, newChildren);
//     parent.push(nodeData);
//   }
// };
// dfs(data, newTreeData);
// return newTreeData;


export const mapTreeDataToArray = (data: TreeNode | TreeNode[]) => {
  const newTreeData: any[] = [];
  const dfs = (node: TreeNode) => {
    if (CASE_DATA_TYPE_BASIC_LIST.includes(node?.type)) {
      newTreeData.push(node);
    }
    if (node.children) {
      for (const child of node.children) {
        dfs(child);
      }
    }
  };

  if (Array.isArray(data)) {
    for (const node of data) {
      dfs(node);
    }
  } else {
    dfs(data);
  }
  return newTreeData;
};

// 文本超长...显示
const truncateText = (text: string, len: number) => {
  return text.length > 10 ? (text.substring(0, len) + '...') : text
}

// 生成随机字符串
export const generateRandom = () => {
  return new Date().getTime() + Math.random().toString(16).slice(2);
}

const setBuildNameNodeName = (target: any) => {
  if (target?.tableType === 'Fx') {
    return target?.parentName + '.' + target?.funcName
  } else if (target?.tableType === 'Pr') {
    return target?.name + '.' + target?.paramName
  } else if (target?.tableType === 'Tv') {
    return target?.name
  } else if (target?.tableType === 'Aa') {
    return target?.name
  } else {
    return target?.name
  }
}

const setBuildMockRespNameNodeName = (target: any) => {
  if (target?.tableType === 'Fx') {
    return target?.functionName
  } else if (target?.tableType === 'Pr') {
    return target?.name + '.' + target?.paramName
  } else if (target?.tableType === 'Tv') {
    return target?.name
  } else if (target?.tableType === 'Aa') {
    return target?.name
  } else {
    return target?.name
  }
}

const setBuildTitleNodeName = (target: any) => {
  if (target?.tableType === 'Fx') {
    return target?.parentName + '.' + target?.funcName
  } else if (target?.tableType === 'Pr') {
    return target?.name + '.' + target?.paramName
  } else if (target?.tableType === 'Tv') {
    return target?.name
  } else if (target?.tableType === 'Aa') {
    return truncateText(target?.name, 10)
  } else {
    return target?.name
  }
}
const setBuildNodeId = (target: any, treeUuid: string) => {
  if (target?.tableType === 'Aa' || target?.tableType === 'Tv') {
    return ''
  } else if (target?.tableType === 'Rq') {
    return target?.paramSeq ? target?.paramKey + '_' + target?.paramSeq : target?.paramKey
  } else if (target?.tableType === 'Rp') {
    return target?.paramKey
  } else if (target?.tableType === 'Pr') {
    return target?.actionKey
  } else if (target?.tableType === 'Fx') {
    return target?.parentId
  } else if (target?.tableType === 'Tl') {
    return target?.stepFieldId
  } else {
    return target?.id
  }
}

const setBuildMockRespNodeId = (target: any, treeUuid: string) => {
  if (target?.tableType === 'Aa' || target?.tableType === 'Tv') {
    return ''
  } else if (target?.tableType === 'Rq') {
    return target?.paramSeq ? target?.paramKey + '_' + target?.paramSeq : target?.paramKey
  } else if (target?.tableType === 'Rp') {
    return target?.paramKey
  } else if (target?.tableType === 'Pr') {
    return target?.actionKey
  }else if (target?.tableType === 'Tl') {
    return target?.stepFieldId
  } else {
    return target?.id
  }
}
const buildNodeFromName = (target: any) => {
  if (target.tableType === 'Pr') {
    return target?.paramName
  } else if (target.tableType === 'Fx') {
    return target?.funcName
  } else {
    return undefined;
  }
}

const buildMockRespNodeFromName = (target: any) => {
  if (target.tableType === 'Pr') {
    return target?.paramName
  } else if (target.tableType === 'Fx') {
    return target?.functionName
  } else {
    return undefined;
  }
}

const buildNode = (target: any, parMap: any) => {
  const treeUuid = generateRandom();
  return {
    id: setBuildNodeId(target, treeUuid),
    type: target?.tableType,
    name: setBuildNameNodeName(target),
    key: treeUuid,
    title: setBuildTitleNodeName(target),
    icon: CASE_DATA_LEFT_TREE_ICON[target?.tableType],
    children: undefined,
    source: target?.tableType === 'Pr' ? target?.paramType : undefined,
    fromName: buildNodeFromName(target),
    paramMap: parMap ? parMap : undefined
  }
}

const buildMockRespNode = (target: any, parMap: any) => {
  const treeUuid = generateRandom();
  return {
    id: setBuildMockRespNodeId(target, treeUuid),
    type: target?.tableType,
    name: setBuildMockRespNameNodeName(target),
    key: treeUuid,
    title: setBuildMockRespNameNodeName(target),
    icon: CASE_DATA_LEFT_TREE_ICON[target?.tableType],
    children: undefined,
    source: target?.tableType === 'Pr' ? target?.paramType : undefined,
    fromName: buildMockRespNodeFromName(target),
    paramMap: parMap ? parMap : undefined
  }
}

const buildChildrenNode = (target: any, parMap: any) => {
  console.log(target, "target")
  if (target.tableType === 'Fx' || target.tableType === 'Ds') {
    const number = target?.paramNum >= 0 ? target?.paramNum : 1;
    const parentNode = buildNode(target, null);
    const childrenList: any[] = [];
    if (target?.tableType === 'Fx') {
      Object.keys(target?.paramMap).forEach(key => {
        childrenList.push(buildNode({
          tableType: 'Aa',
          name: target?.paramMap[key] ? target?.paramMap[key] : ('参数：' + key)
        }, null))
      });
    } else {
      childrenList.push(buildNode({tableType: 'Aa', name: 'SQL脚本'}, null))
    }
    // @ts-ignore
    parentNode.children = childrenList;
    return parentNode;
  } else {
    return buildNode(target, parMap);
  }

}

const buildMockRespChildrenNode = (target: any, parMap: any) => {
  console.log(target, "target")
  if (target.tableType === 'Fx' || target.tableType === 'Ds') {
    const number = target?.paramNum >= 0 ? target?.paramNum : 1;
    const parentNode = buildMockRespNode(target, null);
    const childrenList: any[] = [];
    console.log(parentNode, "ttttt")
    if (target?.tableType === 'Fx') {
      Object.keys(target?.paramMap).forEach(key => {
        childrenList.push(buildMockRespNode({
          tableType: 'Aa',
          name: target?.paramMap[key] ? target?.paramMap[key] : ('参数：' + key)
        }, null))
      });
    } else {
      childrenList.push(buildMockRespNode({tableType: 'Aa', name: 'SQL脚本'}, null))
    }
    // @ts-ignore
    parentNode.children = childrenList;
    return parentNode;
  } else {
    return buildMockRespNode(target, parMap);
  }

}

// 构造复合型函数Tree
export const buildLeftTreeNode = (source: any, target: any, leftTreeData: any) => {
  console.log(leftTreeData, "leftTreeData")
  // 1、Tree上有数据， 但是没有选择节点进行替换
  if (leftTreeData.length > 0 && source.length < 1) {
    message.warning("请选择一个节点进行替换")
  }

  // 2、Tree上没有数据，并且目标类型为常值时，提示
  // if (leftTreeData.length < 1 && target?.tableType === 'Aa') {
  //   message.warning("常值不能作为根节点")
  // }

  // 3、Tree上没有节点，并且目标值中的ID不为空，则添加根节点
  if (leftTreeData.length < 1) {
    const newTarget = buildChildrenNode(target, null);
    return [newTarget];
  }

  // 4、Tree上有节点，source不为空，target不为空，则替换
  if (source.length > 0 && target?.tableType) {
    const sourceId = source[0]
    const newTarget = buildChildrenNode(target, null);
    return replaceData(leftTreeData, sourceId, newTarget);
  }
}

const regexMatchReq = (text: any) => {
  const regex = /\${(REQ)\.(\w+)}/g;
  let match;
  const regexText = [];
  while ((match = regex.exec(text)) !== null) {
    regexText.push(match[2]);
  }
  return [...new Set(regexText)];
}

const buildParamMap = (caseData: any, regexMatchReqList: any) => {
  const newParamMap = new Map();
  const dfs = (node: TreeNode) => {
    if (regexMatchReqList.includes(node?.name) && !newParamMap.has(node?.name)) {
      newParamMap.set(node?.name, node?.paramSeq ? node?.paramKey + '_' + node?.paramSeq : node?.paramKey);
    }
    if (node.children) {
      for (const child of node.children) {
        dfs(child);
      }
    }
  };

  if (Array.isArray(caseData)) {
    for (const node of caseData) {
      dfs(node);
    }
  } else {
    dfs(caseData);
  }
  return Object.fromEntries(newParamMap);
}

// 构造复合型函数Tree
export const buildReqDataLeftTreeNode = (source: any, target: any, leftTreeData: any, dataSource: any) => {
  // 1、Tree上有数据， 但是没有选择节点进行替换
  if (leftTreeData.length > 0 && source.length < 1) {
    message.warning("请选择一个节点进行替换")
  }

  // 2、Tree上没有节点，并且目标值中的ID不为空，则添加根节点
  if (leftTreeData.length < 1) {
    const newTarget = buildChildrenNode(target, null);
    return [newTarget];
  }

  // 3、Tree上有节点，source不为空，target不为空，则替换
  if (source.length > 0 && target?.tableType !== 'Aa') {
    const sourceId = source[0]
    const newTarget = buildChildrenNode(target, null);
    return replaceData(leftTreeData, sourceId, newTarget);
  } else {
    const regexMatchReqList = regexMatchReq(target?.name);
    const sourceId = source[0]
    if (regexMatchReqList?.length > 0) {
      let newParamMap = buildParamMap(dataSource, regexMatchReqList)
      let unRegexMatch = regexMatchReqList.filter(item => !(item in newParamMap));
      if (unRegexMatch && unRegexMatch.length > 0) {
        // @ts-ignore
        message.error("未匹配到参数: " + unRegexMatch.toString())
        return;
      }
      return replaceData(leftTreeData, sourceId, buildChildrenNode(target, newParamMap));
    } else {
      const newTarget = buildChildrenNode(target, null);
      return replaceData(leftTreeData, sourceId, newTarget);
    }
  }
}


// 构造复合型函数Tree
export const buildMockRespDataLeftTreeNode = (source: any, target: any, leftTreeData: any, dataSource: any) => {
  // 1、Tree上有数据， 但是没有选择节点进行替换
  if (leftTreeData.length > 0 && source.length < 1) {
    message.warning("请选择一个节点进行替换")
  }

  // 2、Tree上没有节点，并且目标值中的ID不为空，则添加根节点
  if (leftTreeData.length < 1) {
    const newTarget = buildMockRespChildrenNode(target, null);
    return [newTarget];
  }

  // 3、Tree上有节点，source不为空，target不为空，则替换
  if (source.length > 0 && target?.tableType !== 'Aa') {
    const sourceId = source[0]
    const newTarget = buildMockRespChildrenNode(target, null);
    return replaceData(leftTreeData, sourceId, newTarget);
  } else {
    const regexMatchReqList = regexMatchReq(target?.name);
    const sourceId = source[0]
    if (regexMatchReqList?.length > 0) {
      let newParamMap = buildParamMap(dataSource, regexMatchReqList)
      let unRegexMatch = regexMatchReqList.filter(item => !(item in newParamMap));
      if (unRegexMatch && unRegexMatch.length > 0) {
        // @ts-ignore
        message.error("未匹配到参数: " + unRegexMatch.toString())
        return;
      }
      return replaceData(leftTreeData, sourceId, buildMockRespChildrenNode(target, newParamMap));
    } else {
      const newTarget = buildMockRespChildrenNode(target, null);
      return replaceData(leftTreeData, sourceId, newTarget);
    }
  }
}

// 替换节点
const replaceData = (data: any, targetId: any, newData: any) => {
  const replaceRecursive = (arr: any) => {
    return arr.map((item: any) => {
      if (item.key === targetId) {
        return newData;
      }
      if (item.children) {
        item.children = replaceRecursive(item.children);
      }
      return item;
    });
  };

  return replaceRecursive(data);
}


export const depthFirstConcat = (data: any) => {
  let result = "";
  const dfs = (node: any) => {
    if (node.type === "Fx" || node.type === "Ds") {
      result += node.title + "(";
      if (node.children) {
        for (let i = 0; i < node.children.length; i++) {
          if (i > 0) {
            result += ",";
          }
          dfs(node.children[i]);
        }
      }
      result += ")";
    } else {
      result += getNodeName(node);
    }
  }
  for (let item of data) {
    dfs(item);
  }
  return result.trim(); // 移除末尾空格
}

const getNodeName = (node: any) => {
  if (node?.type === 'Vr') {
    return '%' + node?.title
  } else if (node?.type === 'Tv') {
    return '@' + node?.title
  } else if (node?.type === 'Pr') {
    return '#' + node?.title
  } else if (node?.type === 'Rq' || node?.type === 'Rp' || node?.type === 'Tl') {
    return '&' + node?.title
  } else {
    return node?.title
  }
}

const splitParentKey = (node: TreeNode, current: any, parent: any): any => {
  if (typeof node?.parentKey !== 'string') {
    return '';
  }
  const underscoreIndex = node?.parentKey.indexOf('_');
  if (node?.name !== 'ITEMS' || parent.type === 'array') {
    return underscoreIndex !== -1 ? node?.parentKey.substring(0, underscoreIndex) + '_' + current : node?.parentKey;
  } else {
    return node?.parentKey
  }
};

export const buildAddItems = (data: any): any[] => {
  const newItemsData: any[] = [];
  const dfs = (node: TreeNode, current: any, parent: any) => {
    const parentKey = splitParentKey(node, current, parent);
    const newNode = {
      ...node,
      paramSeq: current,
      parentKey: parentKey,
      children: undefined,
      paramValue: undefined,
      valueType: 1,
      valueDetail: undefined
    };
    newItemsData.push(newNode);

    if (node.children) {
      if (node.type !== 'array') {
        node.children.forEach((child: TreeNode) => dfs(child, current, node));
      } else {
        const child = node.children[0];
        dfs(child, current, node);
      }
    }
  };

  if (data?.name === 'ITEMS') {
    const current = new Date().getTime();
    if (CASE_DATA_TYPE_BASIC_LIST.includes(data?.type)) {
      newItemsData.push({
        ...data,
        paramSeq: current,
        parentKey: data?.parentKey,
        paramValue: undefined,
        valueType: 1,
        valueDetail: undefined
      });
    } else {
      dfs(data, current, '');
    }
  } else {
    message.warning("当前节点不是Item");
  }
  return newItemsData;
};

export const buildDeleteItems = (data: any): any[] => {
  const newItemsData: any[] = [];

  const dfs = (node: TreeNode) => {

    newItemsData.push(node);

    if (node.children) {
      if (node.type !== 'array') {
        node.children.forEach((child: TreeNode) => dfs(child));
      } else {
        const child = node.children.length === 1 ? node.children[0] : node.children;
        dfs(child);
      }
    }
  };

  if (data?.name === 'ITEMS') {
    if (CASE_DATA_TYPE_BASIC_LIST.includes(data?.type)) {
      newItemsData.push({...data});
    } else {
      dfs(data);
    }
  } else {
    message.warning("当前节点不是Item");
  }
  return newItemsData;
};

export const buildSubCaseIds = (data: any) => {
  console.log(data, "dataaaa====>")
  return data.map((item: any) => item?.id)
}
const buildFunChild = (parent: any, children: any) => {
  if (children && children.length > 0) {
    return children.map((item: any) => {
      return {
        ...item,
        id: generateRandom(),
        parentId: parent?.id,
        parentName: parent?.functionName,
        functionName: item?.func
      }
    })
  }
  return []
}

export const buildNewFunctionList = (data: any) => {
  if (data && data.length > 0) {
    return data.map((item: any) => {
      return {
        ...item,
        children: buildFunChild(item, item?.children)
      }
    })
  }
  return []
}

export const replaceParamValue = (selectedRowKeys: any, selectRecord: any, dataSource: any) => {
  if (dataSource && dataSource.length === 0) {
    return []
  }
  if (selectRecord && selectRecord.length !== 1) {
    message.warning("请选择一个用例");
    return [];
  } else {
    const buildParam = {
      paramValue: selectRecord[0]?.paramValue,
      source: selectRecord[0]?.source,
      valueType: selectRecord[0]?.valueType,
      valueDetail: selectRecord[0]?.valueDetail
    }

    return dataSource.map((item: any) => {
      if (selectedRowKeys.includes(item?.id)) {
        return {
          ...item,
          ...buildParam,
        }
      } else {
        return {...item}
      }
    })
  }
}

export const cleanParamValue = (selectedRowKeys: any, dataSource: any) => {
  if (dataSource && dataSource.length === 0) {
    return dataSource
  }
  return dataSource.map((item: any) => {
    if (selectedRowKeys.includes(item?.id)) {
      return {
        ...item,
        paramValue: undefined,
        source: undefined,
        valueType: undefined,
        valueDetail: undefined
      }
    } else {
      return {...item}
    }
  })
}

export const replaceAllParamValue = (selectRecord: any, dataSource: any) => {
  if (dataSource && dataSource.length === 0) {
    return dataSource
  }
  if (selectRecord && selectRecord.length !== 1) {
    message.warning("请选择一个用例");
    return dataSource;
  }
  const buildParam = {
    paramValue: selectRecord[0]?.paramValue,
    source: selectRecord[0]?.source,
    valueType: selectRecord[0]?.valueType,
    valueDetail: selectRecord[0]?.valueDetail
  }

  return dataSource.map((item: any) => {
    return {
      ...item,
      ...buildParam,
    }
  })
}

export const replaceAllStepValue = (type: any, record: any, dataSource: any) => {
  if (dataSource && dataSource.length === 0) {
    return dataSource
  }
  if (record) {
    return dataSource.map((item: any) => {
      if (record?.id === item?.id) {
        return {
          ...item,
          paramValue: type === 1 ? 'ON' : 'OFF',
        }
      } else {
        return {...item}
      }
    })
  } else {
    return dataSource.map((item: any) => {
      return {
        ...item,
        paramValue: type === 1 ? 'ON' : 'OFF',
      }
    })
  }
}

export const cleanAllParamValue = (dataSource: any) => {
  if (dataSource && dataSource.length === 0) {
    return dataSource
  }
  return dataSource.map((item: any) => {
    return {
      ...item,
      paramValue: undefined,
      source: undefined,
      valueType: undefined,
      valueDetail: undefined
    }
  })
}


export const buildDatasourceName = (text:any, record: any) => {
  if (record?.type === 3) {
    return record?.content
  } else if (record?.type === 4 && record?.datasourceId === 1) {
    return "开启" + text
  } else if (record?.type === 4 && record?.datasourceId === 0) {
    return "关闭" + text
  } else {
    return text
  }
}

export const buildReportDatasourceName = (text: any, record: any) => {
  if (record?.type === 3) {
    return record?.content;
  }
  if (record?.type === 4) {
    const paramName =
      Array.isArray(record?.inputParam) && record.inputParam.length > 0
        ? record.inputParam[0]?.paramName || ""
        : "";
    if (record?.datasourceId === 1) {
      return "开启" + paramName;
    }
    if (record?.datasourceId === 0) {
      return "关闭" + paramName;
    }
    // 兜底：type=4但datasourceId不是0/1
    return paramName || text;
  }
  // 兜底
  return text;
};
