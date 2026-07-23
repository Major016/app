import '../../../../task/components/taskDetails/index.less';

import {
  DownOutlined,
} from '@ant-design/icons';
import { Tree} from 'antd';
import React, {
  forwardRef,
  useEffect,
  useState,useImperativeHandle
} from 'react';
import {getTestReportDetail, getTestReportStepsDetail} from "@/service/task";


const SortTreeLeft = (props: any, ref: any) => {
  const {setLoading, leftTreeData, lastLogId, count} = props;
  const [expandedKeys, setExpandedKeys] = useState<any>([]);
  const [checkedKeys, setCheckedKeys] = useState<any>([]);

  useEffect(() => {
    getTreeData(lastLogId,count,leftTreeData)
  }, [leftTreeData, lastLogId, count]);


  useImperativeHandle(ref, () => {
    return {
      getReportDetailData
      // reloadTree,
    };
  });

  const onSelect = (selectedKeys: any) => {
    if (selectedKeys && selectedKeys.length > 0) {
      setLoading(true);
      setCheckedKeys(selectedKeys);
      getReportDetailData(selectedKeys[0])
      getTableStepsData(selectedKeys[0])
    } else {
      setCheckedKeys(selectedKeys);
    }
  };

  const getReportDetailData = async (runLogId: any) => {
    if (runLogId) {
      try {
        const {data, code} = await getTestReportDetail({runLogId});
        if (Number(code) === 10000) {
          props.nodeDetailChanged(data);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  };

  const getTableStepsData = async (runLogId: any) => {
    if (runLogId) {
      try {
        const {data, code} = await getTestReportStepsDetail({runLogId});
        if (Number(code) === 10000) {
          props.nodeDetailStepsChanged(data);
          setLoading(false);
        } else {
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  };

  const getTreeData = (lastLogId: string, count: number, leftTreeData: any) => {
    if (leftTreeData) {
      try {
        setExpandedKeys([lastLogId])
        if (count === 0 && lastLogId) {
          setCheckedKeys([lastLogId]);
          onSelect([lastLogId]);
        }
      } catch (error) {
      }
    }

  };

  return (
    <div className="sortTreeLeft">
      <Tree
        className={'ant-tree-height'}
        showLine
        showIcon
        switcherIcon={<DownOutlined rev={undefined}/>}
        expandedKeys={expandedKeys}
        onSelect={(e) => {
          onSelect(e);
        }}
        treeData={leftTreeData}
        selectedKeys={checkedKeys}
        onExpand={(newExpandedKeys: any) => {
          setExpandedKeys(newExpandedKeys);
        }}
      />
    </div>
  );
};

export default forwardRef(SortTreeLeft);
