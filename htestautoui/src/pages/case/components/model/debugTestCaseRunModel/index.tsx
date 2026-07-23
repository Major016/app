import {Modal, Spin, message} from 'antd';
import React, {useState, useEffect} from 'react';
import '../debugTestCaseRunModel/index.less'
import {debugTestCaseRunLog} from "@/service";
import DebugTestReport from "@/pages/case/components/model/debugTestCaseRunModel/debugTestReport";
import {ERRORTEXT} from "@/pages/task/constant";
import {mapLeftTreeData} from "@/pages/task/utils";

const DebugTestCaseRunModel = (props: any) => {
  const [loading, setLoading] = useState<boolean>(false);
  const {isModalOpen, setIsModalOpen, record, parentCaseId, subCaseId} = props;
  const [leftTreeData, setLeftTreeData] = useState<any>([]);
  const [lastLogId, setLastLogId] = useState<string>("");
  const [count, setCount] = useState<number>(0);


  // 定时刷新数据
  useEffect(() => {
    if (isModalOpen) {
      const intervalId = setInterval(() => {
        getLeftTreeData(record)
      }, 2000); // 每2秒刷新一次
      return () => {
        clearInterval(intervalId)
      };
    }
  }, [isModalOpen, count]);

  // ModelLoading
  useEffect(() => {
    if (isModalOpen) {
      setLoading(true)
    }
  }, [isModalOpen]);
  const handleOk = () => {
    setCount(0);
    setIsModalOpen(false);
  };

  const getLeftTreeData = async (data: any) => {
    if (data?.runLogId) {
      const res = await debugTestCaseRunLog({runLogId: data?.runLogId, caseType: data?.caseType, subCaseId: parentCaseId ? subCaseId : undefined})
      if (Number(res.code) === 10000) {
        setLeftTreeData(mapLeftTreeData(res?.data?.runLogList))
        setLastLogId(res?.data?.lastLogId.toString());
        setLoading(false);
        if (count < 5) {
          setCount(count + 1);
        }
      } else {
        message.error(res?.message || ERRORTEXT);
      }
    }
  }

  const handleCancel = () => {
    setCount(0);
    setIsModalOpen(false);
  };

  return (
    <Modal
      className="debugTestCaseRunModel"
      title="执行结果"
      open={isModalOpen}
      width={'90%'}
      maskClosable={false}
      onOk={() => handleOk()}
      onCancel={() => handleCancel()}
      okText="确 认"
      cancelText="取 消"
    >
      <Spin spinning={loading}>
        <DebugTestReport leftTreeData={leftTreeData} lastLogId={lastLogId} count={count}/>
      </Spin>
    </Modal>
  )

}
export default DebugTestCaseRunModel;
