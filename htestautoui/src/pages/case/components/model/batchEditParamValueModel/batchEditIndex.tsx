import {Modal, Form, Spin, Table, message as Message, Button } from 'antd';
import React, {useState, useEffect} from 'react';
import '../../../index.less'
import { caseDataBatchEdit, getObtainRelatedCase} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";
import {isRequired} from "@/utils";
import {CASE_TESTING_CASE_TYPE} from "@/pages/case/type";
import {CASE_TYPE_OBJ} from "@/pages/case/constant";
import {splicingCaseNumber} from "@/pages/task/utils";

import {cleanAllParamValue, cleanParamValue, replaceAllParamValue, replaceParamValue} from "@/pages/case/utils";

const BatchEditOtherCaseParamValueModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, rightClickRecord, getCaseData, reloadTab, handleModelSave} = props;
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
    const res = await getObtainRelatedCase({caseId: rightClickRecord?.caseId,  paramKey: rightClickRecord?.paramKey});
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
      const {code, message} =  await caseDataBatchEdit(dataSource);
      if (Number(code) === 10000) {
        Message.success('操作成功');
        setLoading(false);
        getCaseData()
        const leftTreeData = dataSource.filter((item: any) => rightClickRecord?.caseId === item?.id?.toString())[0];
        handleModelSave({
          ...rightClickRecord,
          stepFieldId: rightClickRecord?.paramKey,
          stepId: rightClickRecord?.stepId,
        }, 'paramValue', leftTreeData?.paramValue, leftTreeData?.valueDetail, leftTreeData?.valueType)
        reloadTab({...leftTreeData, paramValue: leftTreeData?.paramValue})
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
    return "批量维护相关用例输入值(资源填充方式)"
  }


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
      title: '输入值',
      dataIndex: 'paramValue',
      key: 'paramValue',
      className: 'value-background-style',
      width: '30%',
      render: (text: string, record: any) => (
        record?.valueType === 2 ?  <span style={{color: 'red'}}>{text}</span> : text
      ),
    },
  ];

  const onSelectChange = (newSelectedRowKeys: React.Key[]) => {
    console.log('selectedRowKeys changed: ', newSelectedRowKeys);
    setSelectedRowKeys(newSelectedRowKeys);
  };

  const rowSelection = {
    selectedRowKeys,
    columnWidth: 50,
    onChange: onSelectChange,
  };
  const allTypeClick = (type: any) => {
    switch (type) {
      case 1:
        // 复制
        if (selectedRowKeys.length === 0) {
          Message.warning('请选择要复制的用例');
        } else if (selectedRowKeys.length > 1) {
          Message.warning('请选择单个用例');
        } else {
          setSelectRecord(dataSource.filter((item: any) => selectedRowKeys.includes(item?.id)))
          setSelectedRowKeys([]);
          Message.info('复制成功!');
        }
        break;
      case 2:
        if (selectedRowKeys.length === 0) {
          Message.warning('请选择要粘贴的用例');
        } else if (selectRecord.length === 0) {
          Message.warning('请先复制用例！');
        } else {
          const replaceDataSource = replaceParamValue(selectedRowKeys, selectRecord, dataSource);
          setDataSource(replaceDataSource);
          setSelectedRowKeys([]);
          Message.info('粘贴成功!');
        }
        break;
      case 3:
        if (selectedRowKeys.length === 0) {
          Message.warning('请选择需要清空输入值的用例！');
        } else {
          const cleanDataSource = cleanParamValue(selectedRowKeys, dataSource);
          setDataSource(cleanDataSource);
          setSelectedRowKeys([]);
          Message.info('清空成功!');
        }
        break;
      case 4:
        if (selectRecord.length === 0) {
          Message.warning('请先复制用例！');
        } else {
          const replaceAllDataSource = replaceAllParamValue(selectRecord, dataSource);
          setDataSource(replaceAllDataSource);
          setSelectedRowKeys([]);
          Message.info('全量粘贴成功!');
        }
        break;
      case 5:
        const cleanAllDataSource = cleanAllParamValue(dataSource);
        setDataSource(cleanAllDataSource);
        Message.info('全量清空成功!');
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
        <Form layout="inline" className="table-demo-control-bar" style={{ marginBottom: 16 }}>
          <Form.Item >
            <Button type="primary" onClick={() => allTypeClick(1)}>复制</Button>
          </Form.Item>
          <Form.Item >
            <Button type="primary" onClick={() => allTypeClick(2)}>粘贴</Button>
          </Form.Item>
          <Form.Item >
            <Button type="primary" onClick={() => allTypeClick(3)}>清空</Button>
          </Form.Item>
          <Form.Item >
            <Button type="primary" onClick={() => allTypeClick(4)}>全量粘贴</Button>
          </Form.Item>
          <Form.Item >
            <Button type="primary" onClick={() => allTypeClick(5)}>全量清空</Button>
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
          rowSelection={rowSelection}
          rowKey='id'
          scroll={{y: 500}}
        />
      </Spin>
    </Modal>
  )

}
export default BatchEditOtherCaseParamValueModel;
