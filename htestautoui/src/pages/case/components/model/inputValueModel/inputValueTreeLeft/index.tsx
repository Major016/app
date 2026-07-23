import './index.less';
import {Tree} from 'antd';
import React, {
  forwardRef,
  useState,
  useEffect
} from 'react';
import { DownOutlined } from '@ant-design/icons';
import {expandedTreeKeysFn} from "@/hooks/useExpanderTreeRowSelect";


const Index = (props: any, ref: any) => {
  const [expandedKeys, setExpandedKeys] = useState<any>([]);
  const { leftTreeData, leftTreeSelect, setLeftTreeSelect, setBasicInput} = props;

  useEffect(() => {
    if (leftTreeData) {
      const arr =  expandedTreeKeysFn(leftTreeData)
      setExpandedKeys(arr)
    }
  }, [leftTreeData]);

  const onSelect = (selectedKeys: any, e?: any) => {
    if (e?.node?.type === 'Aa') {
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
        expandedKeys={expandedKeys}
        onExpand={(newExpandedKeys: any) => {
          setExpandedKeys(newExpandedKeys);
        }}
      /> : ''}
    </div>
  );
};

export default forwardRef(Index);
