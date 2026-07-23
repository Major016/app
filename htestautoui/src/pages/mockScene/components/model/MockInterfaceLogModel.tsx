/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  Mock-接口日志
 * @Author: chenjincheng
 * @Date: 2025-04-02 21:39:07
 */
import {Modal, Spin, Tabs, message as Message} from 'antd';
import React, {useState, useEffect} from 'react';
import moment from 'moment';
import './index.less'
import {getListMockInterfaceLog} from "@/service";
import {ERRORTEXT} from "@/pages/mockInterface/constant";
import PythonCodeMirror from "@/pages/case/common/pythonCodeMirrorCommon";

const MockInterfaceLogModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, currentRecord} = props;
  const [loading, setLoading] = useState<boolean>(false);
  const [mockInterfaceLogList, setMockInterfaceLogList] = useState<any>([]);

  useEffect(() => {
    if (isModalOpen) {
      getMockInterfaceLog()
    }
  }, [isModalOpen]);

  const getMockInterfaceLog = async () => {
    setLoading(true);
    try {
      const res = await getListMockInterfaceLog({id: currentRecord?.id});
      if (Number(res.code) === 10000) {
        console.log(res)
        setMockInterfaceLogList(res?.data?.list || []);
      } else {
        Message.error(res?.message || ERRORTEXT);
      }
    } catch (error) {
      /* empty */
    } finally {
      setLoading(false);
    }
  };

  const handleCancel = () => {
    setIsModalOpen(false);
  };
  // @ts-ignore
  return (
    <Modal
      className="addEntryModel"
      title="接口调用"
      open={isModalOpen}
      width={'50%'}
      maskClosable={false}
      onOk={() => handleCancel()}
      okButtonProps={{loading, disabled: loading}}
      onCancel={() => handleCancel()}
      okText="确 认"
      cancelText="取 消"
    >
      <Spin spinning={loading}>
        <Tabs
          defaultActiveKey="1"
          tabPosition="left"
          style={{height: 350}}
          items={mockInterfaceLogList.map((item: any, index: number) => {
            return {
              label: moment(item?.createdAt).format('YYYY-MM-DD HH:mm:ss'),
              key: item?.id,
              // disabled: i === 28,
              children:
              // 两个item在一行中
                <div>
                  <div style={{ marginBottom: 10, display: 'flex', justifyContent: 'space-between' }}>
                    <span>调用应用：ares</span>
                    <span>调用时间：{moment(item?.createdAt).format('YYYY-MM-DD HH:mm:ss')}</span>
                  </div>
                  <PythonCodeMirror codeValue={item?.log}/>
                </div>,
            };
          })}
          // items={Array.from({ length: 30 }, (_, i) => {
          //   const id = String(i);
          //   return {
          //     label: `Tab-${id}`,
          //     key: id,
          //     disabled: i === 28,
          //     children: `Content of tab ${id}`,
          //   };
          // })}
        />
      </Spin>
    </Modal>
  )

}
export default MockInterfaceLogModel;
