import {Modal, Form, Spin, Table, message as Message, Button, Switch} from 'antd';
import React, {useState, useEffect} from 'react';
import '../../../index.less'
import {caseDataBatchEdit, getObtainRelatedCase} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";
import {isRequired} from "@/utils";
import {CASE_TESTING_CASE_TYPE} from "@/pages/case/type";
import {CASE_TYPE_OBJ} from "@/pages/case/constant";
import {splicingCaseNumber} from "@/pages/task/utils";

import {
  replaceAllStepValue,
} from "@/pages/case/utils";
import {batchTurnSectionAndStepStatus, turnSectionAndStepStatus} from "@/service/template";

const BatchEditOtherCaseParamStepModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, rightClickRecord, getCaseData, reloadTab, handleModelSave, templateId} = props;
  const [modelForm] = Form.useForm();
  const [dataSource, setDataSource] = useState<any>([]);
  const [loading, setLoading] = useState<boolean>(false);
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [selectRecord, setSelectRecord] = useState<any>([]);

  useEffect(() => {
    if (isModalOpen) {
      getTableList()
      setSelectRecord([])
      setSelectedRowKeys([]);
    }
  }, [isModalOpen]);

  const getTableList = async () => {
    setLoading(true);
    console.log('rightClickRecord', rightClickRecord)
    const res = await getObtainRelatedCase({caseId: templateId?.templateId, paramKey: rightClickRecord?.key});
    if (Number(res.code) === 10000) {
      setDataSource(res?.data?.map((item: any, index: any) => {
        return {
          ...item,
          indexNum: index + 1,
        }
      }) || []);
      setLoading(false);
    } else {
      setLoading(false);
      Message.error(res?.message || ERRORTEXT);
    }
  };

  const handleOk = async () => {
    setLoading(true);
    try {
      const {code, message} = rightClickRecord?.isRoot ? await batchTurnSectionAndStepStatus(
        dataSource.map((item: any) => {
          return {
            caseId: item?.id,
            curStatus: item?.paramValue === 'ON' ? 'OFF' : 'ON',
            isRoot: true,
            id: rightClickRecord?.id,
          }
        })
      ) :  await caseDataBatchEdit(dataSource);
      if (Number(code) === 10000) {
        Message.success('操作成功');
        setLoading(false);
        getCaseData()
        handleCancel();
      } else {
        Message.error(message || ERRORTEXT);
        setLoading(false);
      }
    } catch (err) {
      setLoading(false);
    }
  };

  const handleCancel = () => {
    setIsModalOpen(false);
  };

  const getTitle = () => {
    return "批量维护相关用例步骤/片段"
  }

  const onActionChange = (record: any) => {
    const {paramValue} = record;
    const replaceAllDataSource = replaceAllStepValue(paramValue === 'ON' ? 2 : 1, record, dataSource);
    setDataSource(replaceAllDataSource);
  };


  const columns = [
    {
      title: '序号',
      dataIndex: 'indexNum',
      key: 'indexNum',
      width: '10%',
      // render: (text: any, record: any, index: any) => index + 1,
    },
    {
      title: '编号',
      dataIndex: 'id',
      key: 'id',
      width: '15%',
      render: (text: string, record: any) => (
        text ? splicingCaseNumber(text) : '-'
      )
    },
    {
      title: '名称',
      dataIndex: 'name',
      key: 'name',
      width: '30%',
    },
    {
      title: '类型',
      dataIndex: 'type',
      key: 'type',
      width: '15%',
      render: (text: CASE_TESTING_CASE_TYPE) =>
        text >= 0 ? (
          <div className="sourceState">
            <div className="sourceStateBox">
              {CASE_TYPE_OBJ[text]}
            </div>
          </div>
        ) : (
          '-'
        ),
    },
    {
      title: '操作',
      dataIndex: 'paramValue',
      key: 'paramValue',
      className: 'value-background-style',
      width: '30%',
      render: (text: string, record: any) => <Switch size="small" checked={record?.paramValue === 'ON'}
                                                     onChange={() => onActionChange(record)}/>,
    },
  ];

  const allTypeClick = (type: any) => {
    // 启用禁用
    const replaceAllDataSource = replaceAllStepValue(type, null, dataSource);
    setDataSource(replaceAllDataSource);
    setSelectedRowKeys([]);

    switch (type) {
      case 1:
        Message.info('全部启用成功!');
        break;
      case 2:
        Message.info('全部禁用成功!');
        break;
    }
  };

  return (
    <Modal
      className="addEntryModel"
      title={getTitle()}
      open={isModalOpen}
      width={'75%'}
      maskClosable={false}
      onOk={() => handleOk()}
      okButtonProps={{loading, disabled: loading}}
      onCancel={() => handleCancel()}
      okText="确 认"
      cancelText="取 消"
      forceRender
    >
      <Spin spinning={loading}>
        <Form layout="inline" className="table-demo-control-bar" style={{marginBottom: 16}}>
          <Form.Item>
            <Button type="primary" onClick={() => allTypeClick(1)}>全部启用</Button>
          </Form.Item>
          <Form.Item>
            <Button type="primary" onClick={() => allTypeClick(2)}>全部禁用</Button>
          </Form.Item>
          <Form.Item
            name="name"
            className="formItemLabelStyle"
            rules={isRequired('变量名')}
          >
          </Form.Item>
        </Form>
        <Table
          dataSource={dataSource}
          columns={columns}
          rowKey='id'
          scroll={{y: 500}}
        />
      </Spin>
    </Modal>
  )

}
export default BatchEditOtherCaseParamStepModel;
