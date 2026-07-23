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
import JsonCodeMirrorCommon from "@/pages/case/common/jsonCodeMirrorCommon";
import jsonlint from "jsonlint-mod";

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

  const formatJson = (jsonValue: any) => {
    try {
      const formatted = jsonlint.parse(jsonValue);
      return JSON.stringify(formatted, null, 2)
    } catch (e) {
      return jsonValue;
    }
  }

  const onChange = (key: string) => {
    console.log(key);
  };

  // @ts-ignore
  return (
    <Modal
      className="addEntryModel"
      title="接口调用"
      open={isModalOpen}
      width={'65%'}
      maskClosable={false}
      onOk={() => handleCancel()}
      okButtonProps={{loading, disabled: loading}}
      onCancel={() => handleCancel()}
      okText="确 认"
      cancelText="取 消"
      // style={{ maxHeight: 800 }}
    >
      <Spin spinning={loading}>
        <Tabs
          defaultActiveKey="1"
          tabPosition="left"
          style={{ height: 600 }}
          items={mockInterfaceLogList.map((item: any, index: number) => {
            return {
              label: moment(item?.createdAt).format('YYYY-MM-DD HH:mm:ss'),
              key: item?.id,
              // disabled: i === 28,
              children:
              // 两个item在一行中
                <div>
                  <div style={{ marginBottom: 10, display: 'flex', justifyContent: 'space-between' }}>
                    <span>调用应用：{item?.appName}</span>
                    <span>调用时间：{moment(item?.createdAt).format('YYYY-MM-DD HH:mm:ss')}</span>
                    <span>是否命中场景：{item?.sceneId  ? '是' : '否'}</span>
                  </div>
                  <Tabs
                    defaultActiveKey="1"
                    onChange={onChange}
                    items={[
                      {
                        label: `请求信息`,
                        key: '1',
                        children: <JsonCodeMirrorCommon jsonValue={formatJson(item?.reqLog)} height={500}/>
                      },
                      {
                        label: `应答信息`,
                        key: '2',
                        children: <JsonCodeMirrorCommon jsonValue={formatJson(item?.respLog)} height={500}/>
                      }
                    ]}
                  />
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
