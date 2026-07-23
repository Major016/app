import '../sortTreeLeft/index.less';

import {
  DownOutlined,
} from '@ant-design/icons';
import { Tree} from 'antd';
import {useParams} from 'umi';
import React, {
  forwardRef,
  useEffect,
  useState,useImperativeHandle
} from 'react';
import {getTestReportDetail, getTestReportStepsDetail, getTestReportTreeList} from "@/service/task";
import {mapLeftTreeData} from "@/pages/task/utils";


const Index = (props: any, ref: any) => {
  const {setLoading} = props;
  const [treeData, setTreeData] = useState([]);
  const [expandedKeys, setExpandedKeys] = useState<any>([]);
  const [checkedKeys, setCheckedKeys] = useState<string[]>([]);
  // @ts-ignore
  const routeParams: { taskId: number, caseId: number, parentRunLogId: number} = useParams();
  const {taskId, caseId, parentRunLogId} = routeParams;

  useEffect(() => {
    getTreeData()
  }, []);

  useImperativeHandle(ref, () => {
    return {
      getReportDetailData
      // reloadTree,
    };
  });

  const onSelect = (selectedKeys: any, root?: any) => {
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
        if (Number(code) === 10000)
        props.nodeDetailChanged(data);
      } catch (error) {
        setLoading(false);
      }
    }
  };

  const getTableStepsData = async (runLogId: any) => {
    if (runLogId) {
      try {
        const {data, code} = await getTestReportStepsDetail({runLogId});
        if (Number(code) === 10000)
          props.nodeDetailStepsChanged(data);
          setLoading(false);
      } catch (error) {
        setLoading(false);
      }
    }
  };

  const getTreeData = async () => {
    if (taskId) {
      setLoading(true);
      try {
        const {data, code} = await getTestReportTreeList({taskId, caseId, parentLogId: parentRunLogId});
        if (Number(code) === 10000)
        setExpandedKeys([data?.lastLogId?.toString()])
        setCheckedKeys([data?.lastLogId.toString()])
        setTreeData(mapLeftTreeData(data?.runLogList))
        getReportDetailData(data?.lastLogId)
        getTableStepsData(data?.lastLogId)
      } catch (error) {
        setLoading(false);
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
        treeData={treeData}
        // titleRender={(nodeData) => titleRender(nodeData)}
        selectedKeys={checkedKeys}
        onExpand={(newExpandedKeys: any) => {
          setExpandedKeys(newExpandedKeys);
        }}
      />
    </div>
  );
};

export default forwardRef(Index);
