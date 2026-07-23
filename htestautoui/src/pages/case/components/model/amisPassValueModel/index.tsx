/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-右键Model
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-21 12:39:07
 */
import {Modal, Form, InputNumber, Input, message, Select, Row, Col} from 'antd';
import React, {useState, useEffect} from 'react';
import '../../../index.less'
import ConfFunTable from "@/pages/case/common/editInputValueModel/confFunTable";
import BasicInput from "@/pages/case/common/editInputValueModel/basicInput";
import ConfVarTable from "@/pages/case/common/editInputValueModel/confVarTable";
import ConfDataSourceTable from "@/pages/case/common/editInputValueModel/confDataSourceTable";
import ConfTransferTable from "@/pages/case/common/editInputValueModel/confTransferTable";
import ConfPreActionTable from "@/pages/case/common/editInputValueModel/confPreActionTable";
import ConfReqData from "@/pages/case/common/editInputValueModel/confReqData";
import ConfRespData from "@/pages/case/common/editInputValueModel/confRespData";
import {
  ConfBasicIcon,
  ConfDataSourceIcon,
  ConfFunIcon, ConfPreActionIcon, ConfReqDataIcon, ConfRespDataIcon,
  ConfTransferIcon,
  ConfVarIcon
} from "@/components/testCaseConfIcon/confModelIcon";
import {buildReqDataLeftTreeNode, depthFirstConcat, mapLeftTreeData} from "@/pages/case/utils";
import {addCasePassValue, updateCasePassValue} from "@/service";
import {isRequired} from "@/utils";
import {CASE_DATA_FROM_TYPE, CASE_DATA_OPERATOR_TYPE} from "@/pages/case/constant";
import InputValueCommon from "@/pages/case/common/inputValueCommon";

const PassValueModel = (props: any) => {

  const {
    inputValueOpen,
    setInputValueOpen,
    caseId,
    currentRecord,
    readOnly,
    getTableData,
    reqData
  } = props;

  const [keys, setKeys] = useState('1');
  const [loading, setLoading] = useState<boolean>(false);
  const [modelForm] = Form.useForm();

  const [basicInput, setBasicInput] = useState('');
  const [rowSelectRecord, setRowSelectRecord] = useState<any>({});
  const [rowSelectId, setRowSelectId] = useState<any>([]);
  const [leftTreeSelect, setLeftTreeSelect] = useState<string[]>([]);
  const [leftTreeData, setLeftTreeData] = useState<any>([]);
  const [modelType, setModelType] = useState('RespData');
  const [editInputValue, setEditInputValue] = useState(false);

  useEffect(() => {
    if (currentRecord?.id) {
      buildFormValue(currentRecord);
    } else {
      resetFormValue()
    }
  }, [inputValueOpen]);

  const resetFormValue = () => {
    modelForm?.resetFields();
    const formData = {
      fromType: 1,
      timeout: 0,
      valueType: 1,
      value: '传值',
    }
    setEditInputValue(false);
    modelForm.setFieldsValue(formData);
  }
  const buildFormValue = (record: any) => {
    const valueType = record?.operatorLogicDetail?.valueType;
    const valueDetail = record?.operatorLogicDetail?.valueDetail;
    if (valueType === 2) {
      const newData = mapLeftTreeData(valueDetail)
      setEditInputValue(true)
      setLeftTreeData(newData)
    } else {
      setEditInputValue(false)
    }
    const formData = {
      title: record?.title,
      fromType: record?.fromType,
      name: record?.name,
      valueType: valueType,
      value: record?.operatorLogicDetail?.value,
    }
    modelForm.setFieldsValue(formData);
  }

  const handleOk = async () => {

    await modelForm.validateFields();
    setLoading(true);
    const params = {
      ...modelForm.getFieldsValue(),
      caseId: caseId,
      paramKey: undefined,
      fromId: currentRecord?.fromId,
      valueDetail: leftTreeData[0] ? leftTreeData[0] : undefined
    };
    try {
      const {code} = currentRecord?.id ? await updateCasePassValue({...params, id: currentRecord?.id}): await addCasePassValue(params)
      if (Number(code) === 10000) {
        message.success('操作成功');
        getTableData();
        handleCancel();
      }
    } catch (err) {
      setLoading(false);
    }
    setLoading(false);
  };


  const resetRecord = () => {
    if (currentRecord?.id) {
      // const scopedContext: any = ScopedContext;
      // const service = scopedContext?._currentValue?.getComponentById(
      //   'custom_pass_value_model',
      // );
      // service?.handleChange({}, 'passCurrentRecord');
    }
  }

  const handleCancel = () => {
    setKeys('1')
    setBasicInput('')
    setLeftTreeData([])
    setLeftTreeSelect([])
    setRowSelectId([])
    setRowSelectRecord({})
    // modelForm.resetFields();
    resetRecord();
    setInputValueOpen(false);
  };

  const onChange = (key: string) => {
    setKeys(key);
    // setBasicInput('')
    setRowSelectId([])
    setRowSelectRecord({})
  };

  const addIdToLeftTree = () => {
    const record = keys === '1' ? {tableType: 'Aa', name: basicInput} : rowSelectRecord
    const newLeftTreeData = buildReqDataLeftTreeNode(leftTreeSelect, record, leftTreeData, reqData)
    if (newLeftTreeData) {
      const concatName = depthFirstConcat(newLeftTreeData);
      modelForm.setFieldValue('value', concatName)
      setLeftTreeData(newLeftTreeData)
      setBasicInput('')
      setLeftTreeSelect([])
      setRowSelectId([])
      setRowSelectRecord({})
    }
  }

  const getModelItem = () => {
    const reqDataColumn = [
      //@ts-ignore
      {
        label: '常值',
        key: '1',
        children: <BasicInput basicInput={basicInput} setBasicInput={setBasicInput}/>,
        icon: ConfBasicIcon()
      },
      //@ts-ignore
      {
        label: '变量', key: '2', children: <ConfVarTable
          setRowSelectRecord={setRowSelectRecord}
          rowSelectId={rowSelectId}
          setRowSelectId={setRowSelectId}
        />, icon: ConfVarIcon()
      },
      //@ts-ignore
      {
        label: '函数', key: '3', children: <ConfFunTable
          setRowSelectRecord={setRowSelectRecord}
          rowSelectId={rowSelectId}
          setRowSelectId={setRowSelectId}
        />, icon: ConfFunIcon()
      },
      //@ts-ignore
      {
        label: '数据源', key: '4', children: <ConfDataSourceTable
          setRowSelectRecord={setRowSelectRecord}
          rowSelectId={rowSelectId}
          setRowSelectId={setRowSelectId}
        />, icon: ConfDataSourceIcon()
      },
      //@ts-ignore
      {
        label: '用例传值', key: '5', children: <ConfTransferTable
          caseId={caseId}
          setRowSelectRecord={setRowSelectRecord}
          rowSelectId={rowSelectId}
          setRowSelectId={setRowSelectId}
        />, icon: ConfTransferIcon()
      },
      //@ts-ignore
      {
        label: '前置动作', key: '6', children: <ConfPreActionTable
          caseId={caseId}
          setRowSelectRecord={setRowSelectRecord}
          rowSelectId={rowSelectId}
          setRowSelectId={setRowSelectId}
        />, icon: ConfPreActionIcon()
      },
      //@ts-ignore
      {
        label: '请求参数', key: '7', children: <ConfReqData
          caseId={caseId}
          setRowSelectRecord={setRowSelectRecord}
          rowSelectId={rowSelectId}
          setRowSelectId={setRowSelectId}
        />, icon: ConfReqDataIcon()
      },
    ];
    if (modelType === 'RespData') {
      return [
        //@ts-ignore
        ...reqDataColumn,
        {
          label: '应答参数', key: '8', children: <ConfRespData
            caseId={caseId}
            setRowSelectRecord={setRowSelectRecord}
            rowSelectId={rowSelectId}
            setRowSelectId={setRowSelectId}
          />, icon: ConfRespDataIcon()
        },
      ];
    } else {
      return reqDataColumn;
    }
  }

  const getButtonDisabled = () => {
    if (keys === '1') {
      return !(basicInput);
    } else {
      return rowSelectId.length !== 1
    }
  }

  const getModalTitle = (currentRecord: any) => {
    if (readOnly) {
      return '查看传值'
    } else if(currentRecord?.id) {
      return '编辑传值'
    } else {
      return '新增传值'
    }
  }

  const valueTypeHandleChange = (e: any, option: any) => {
    if (option?.value === 2) {
      modelForm.setFieldValue('value', '')
      setEditInputValue(true)
    } else {
      modelForm.setFieldValue('value', '传值')
      setEditInputValue(false)
      setLeftTreeData([])
    }
  }

  return (
    <Modal
      className="addDataFillingModel"
      title={getModalTitle(currentRecord)}
      open={inputValueOpen}
      width={'70%'}
      maskClosable={false}
      onOk={() => handleOk()}
      okButtonProps={{loading, disabled: loading || readOnly}}
      onCancel={() => handleCancel()}
      okText="确 认"
      cancelText="取 消"
      forceRender
    >
      <Form
        form={modelForm}
      >
        <Row>
          <Col span={12}>
            <Form.Item
              label={'标' + '\xa0\xa0\xa0' + '题'}
              name="title"
              className="formItemLabelStyle"
              rules={isRequired('标题')}
            >
              <Input/>
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              label="来源"
              name="fromType"
              className="formItemLabelStyle"
              initialValue={1}
              rules={isRequired('来源')}
            >
              <Select
                disabled
                placeholder="请选择来源"
                options={CASE_DATA_FROM_TYPE}
              />
            </Form.Item>
          </Col>
        </Row>
        <Row>
          <Col span={12}>
            <Form.Item
              label="传值名"
              name="name"
              className="formItemLabelStyle"
              rules={isRequired('传值名')}
            >
              <Input disabled={currentRecord?.fromType === 12}/>
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              label="最大超时(s)"
              name="timeout"
              initialValue={0}
              className="formItemLabelStyle"
              rules={isRequired('最大超时')}
            >
              <InputNumber min={0} style={{ width: '100%' }}/>
            </Form.Item>
          </Col>
        </Row>
        <Row>
          <Col span={5}>
            <Form.Item
              label="运算符"
              name="valueType"
              initialValue={1}
              className="formItemLabelStyle"
              rules={isRequired('运算符')}
            >
              <Select
                placeholder="请选择运算符"
                options={CASE_DATA_OPERATOR_TYPE}
                disabled={currentRecord?.fromType === 12}
                onChange={(val, option) => {
                  valueTypeHandleChange(val, option);
                }}
              />
            </Form.Item>
          </Col>
          <Col span={19}>
            <Form.Item
              label=""
              name="value"
              initialValue={'传值'}
              className="formItemLabelStyle"
              rules={isRequired('value')}
            >
              <Input disabled/>
            </Form.Item>
          </Col>
        </Row>
      </Form>

      {editInputValue ?
        <InputValueCommon
          leftTreeData={leftTreeData}
          loading={loading}
          leftTreeSelect={leftTreeSelect}
          setLeftTreeSelect={setLeftTreeSelect}
          setBasicInput={setBasicInput}
          addIdToLeftTree={addIdToLeftTree}
          getButtonDisabled={getButtonDisabled}
          getModelItem={getModelItem}
          keys={keys}
          onChange={onChange}
        /> : ''}
    </Modal>
  )

}
export default PassValueModel;
