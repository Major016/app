import './index.less';
import {Tree} from 'antd';
import React, {
  forwardRef,
  useState,
} from 'react';
import { DownOutlined } from '@ant-design/icons';
import dataSource from "@/api/dataSource";


const Index = (props: any, ref: any) => {
  const [expandedKeys, setExpandedKeys] = useState<any>([]);
  const { leftTreeData, leftTreeSelect, setLeftTreeSelect, setBasicInput} = props;

  const onSelect = (selectedKeys: any, e?: any) => {
    if (e?.node?.type === 'Aa') {
      console.log(e?.node, "noddeedde")
      setBasicInput(e?.node?.name)
    }
    setLeftTreeSelect(selectedKeys)
  };

  return (
    <div className="sortTreeLeft">
      {leftTreeData.length > 0 ? <Tree
        className={'ant-tree-height'}
        showLine
        showIcon
        switcherIcon={<DownOutlined rev={undefined}/>}
        // expandedKeys={expandedKeys}
        // defaultExpandAllRows
        // @ts-ignore
        // defaultExpandAll
        // expandedKeys={expandedKeys}
        // onExpand={(newExpandedKeys: any) => {
        //   setExpandedKeys(newExpandedKeys);
        // }}
        defaultExpandAll
        onSelect={(selectedKeys, e) => {
          onSelect(selectedKeys, e);
        }}
        treeData={leftTreeData}
        selectedKeys={leftTreeSelect}
        // onExpand={(newExpandedKeys: any) => {
        //   setExpandedKeys(newExpandedKeys);
        // }}
      /> : ''}
    </div>
  );
};

export default forwardRef(Index);
