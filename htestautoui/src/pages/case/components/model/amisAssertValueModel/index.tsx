/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-右键Model
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-21 12:39:07
 */
import {Modal, Form, InputNumber, Spin, Input, Button, message, Tooltip, Select, Row, Col} from 'antd';
import React, {useState, useEffect} from 'react';
import {ScopedContext} from '@dataseed/amis';
import '../../../index.less'
import {buildLeftTreeNode, buildReqDataLeftTreeNode, depthFirstConcat, mapLeftTreeData} from "@/pages/case/utils";
import {addCaseAssertValue, addCasePassValue, addSubCase, setCaseDataById, updateCaseAssertValue} from "@/service";
import {isRequired} from "@/utils";
import {
  CASE_DATA_ASSERT_OPERATOR_TYPE,
  CASE_DATA_EXPECT_LOGIC_TYPE,
  CASE_DATA_FROM_TYPE,
  CASE_DATA_OPERATOR_TYPE
} from "@/pages/case/constant";
import InputValueCommon from "@/pages/case/common/inputValueCommon";
import modelItemCommon from "@/pages/case/common/modelItemCommon";

const AmisAssertValueModel = (props: any) => {
  const {
    caseId,
    assertValueOpen,
    setAssertValueOpen,
    currentRecord,
    readOnly,
    getTableData,
    reqData
  } = props;

  const [keys, setKeys] = useState('1');
  const [assertKeys, setAssertKeys] = useState('1');
  const [loading, setLoading] = useState<boolean>(false);
  const [basicInput, setBasicInput] = useState('');
  const [assertBasicInput, setAssertBasicInput] = useState('');
  const [rowSelectRecord, setRowSelectRecord] = useState<any>({});
  const [assertRowSelectRecord, setAssertRowSelectRecord] = useState<any>({});
  const [rowSelectId, setRowSelectId] = useState<any>([]);
  const [assertRowSelectId, setAssertRowSelectId] = useState<any>([]);
  const [leftTreeSelect, setLeftTreeSelect] = useState<string[]>([]);
  const [assertLeftTreeSelect, setAssertLeftTreeSelect] = useState<string[]>([]);
  const [form] = Form.useForm();
  const [editInputValue, setEditInputValue] = useState(false);
  const [editAssertValue, setEditAssertValue] = useState(false);
  const [leftTreeData, setLeftTreeData] = useState<any>([]);
  const [assertLeftTreeData, setAssertLeftTreeData] = useState<any>([]);
  const [modelType, setModelType] = useState('RespData');

  useEffect(() => {
    if (currentRecord?.id) {
      buildFormValue(currentRecord);
    } else {
      resetFormValue()
    }
  }, [assertValueOpen]);

  const resetFormValue = () => {
    form?.resetFields();
    const formData = {
      fromType: 1,
      timeout: 0,
      valueType: 1,
      value: '等于',
      assertValueType: 1
    }
    setEditAssertValue(false);
    setEditInputValue(false);
    form.setFieldsValue(formData);
  }

  const handleOk = async () => {
    console.log(caseId, "case")
    await form.validateFields();
    setLoading(true);
    const params = {
      ...form.getFieldsValue(),
      caseId: caseId,
      paramKey: undefined,
      fromId: currentRecord?.fromId,
      // 预期值
      expectLogic: {
        valueType: form.getFieldValue('assertValueType'),
        value: form.getFieldValue('assertValue'),
        valueDetail: assertLeftTreeData[0] ? assertLeftTreeData[0] : undefined
      },
      operatorLogic: {
        valueType: form.getFieldValue('valueType'),
        value: form.getFieldValue('value'),
        valueDetail: leftTreeData[0] ? leftTreeData[0] : undefined
      }
    };
    try {
      const {code} = currentRecord?.id ? await updateCaseAssertValue({
        ...params,
        id: currentRecord?.id
      }) : await addCaseAssertValue(params);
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

  const buildFormValue = (record: any) => {
    const operatorValueType = record?.operatorLogicDetail?.valueType;
    const operatorValueDetail = record?.operatorLogicDetail?.valueDetail;
    const expectValueType = record?.expectLogicDetail?.valueType;
    const expectValueDetail = record?.expectLogicDetail?.valueDetail;
    if (operatorValueType === 2) {
      const operatorData = mapLeftTreeData(operatorValueDetail)
      setEditInputValue(true)
      setLeftTreeData(operatorData)
    } else {
      setEditInputValue(false)
      setLeftTreeData([])
    }
    if (expectValueType === 2) {
      const expectData = mapLeftTreeData(expectValueDetail)
      setEditAssertValue(true)
      setAssertLeftTreeData(expectData)
    } else {
      setEditAssertValue(false)
      setAssertLeftTreeData([])
    }
    const formData = {
      title: record?.title,
      fromType: record?.fromType,
      name: record?.name,
      assertValueType: expectValueType,
      assertValue: record?.expectLogicDetail?.value,
      valueType: operatorValueType,
      value: record?.operatorLogicDetail?.value,
    }
    form.setFieldsValue(formData);
  }

  const resetRecord = () => {
    if (currentRecord?.id) {
      // const scopedContext: any = ScopedContext;
      // const service = scopedContext?._currentValue?.getComponentById(
      //   'custom_assert_model',
      // );
      // service?.handleChange({}, 'assertCurrentRecord');
    }
  }

  const handleCancel = () => {
    setKeys('1')
    setAssertKeys('1')
    setBasicInput('')
    setAssertBasicInput('')
    setLeftTreeData([])
    setLeftTreeSelect([])
    setRowSelectId([])
    setRowSelectRecord({})
    setAssertLeftTreeData([])
    setAssertLeftTreeSelect([])
    setAssertRowSelectId([])
    setAssertRowSelectRecord({})
    // form.resetFields();
    resetRecord();
    setEditInputValue(false)
    setEditAssertValue(false)
    setAssertValueOpen(false);
  };

  const onChange = (key: string) => {
    setKeys(key);
    setBasicInput('')
    setRowSelectId([])
    setRowSelectRecord({})
  };

  const onAssertChange = (key: string) => {
    setAssertKeys(key);
    setAssertBasicInput('')
    setAssertRowSelectId([])
    setAssertRowSelectRecord({})
  };

  const addIdToLeftTree = () => {
    const record = keys === '1' ? {tableType: 'Aa', name: basicInput} : rowSelectRecord
    const newLeftTreeData = buildReqDataLeftTreeNode(leftTreeSelect, record, leftTreeData, reqData)
    if (newLeftTreeData) {
      const concatName = depthFirstConcat(newLeftTreeData);
      form.setFieldValue('value', concatName)
      setLeftTreeData(newLeftTreeData)
      setBasicInput('')
      setLeftTreeSelect([])
      setRowSelectId([])
      setRowSelectRecord({})
    }
  }

  const addIdToAssertLeftTree = () => {
    const record = assertKeys === '1' ? {tableType: 'Aa', name: assertBasicInput} : assertRowSelectRecord
    const newLeftTreeData = buildReqDataLeftTreeNode(assertLeftTreeSelect, record, assertLeftTreeData, reqData)
    if (newLeftTreeData) {
      const concatName = depthFirstConcat(newLeftTreeData);
      form.setFieldValue('assertValue', concatName)
      setAssertLeftTreeData(newLeftTreeData)
      setAssertBasicInput('')
      setAssertLeftTreeSelect([])
      setAssertRowSelectId([])
      setAssertRowSelectRecord({})
    }
  }

  const getButtonDisabled = () => {
    if (keys === '1') {
      return !(basicInput);
    } else {
      return rowSelectId.length !== 1
    }
  }

  const getAssertButtonDisabled = () => {
    if (assertKeys === '1') {
      return !(assertBasicInput);
    } else {
      return assertRowSelectId.length !== 1
    }
  }

  const getModalTitle = (currentRecord: any) => {
    if (readOnly) {
      return '查看检查点'
    } else if(currentRecord?.id) {
      return '编辑检查点'
    } else {
      return '新增检查点'
    }

  }

  const valueTypeHandleChange = (e: any, option: any) => {
    if (option?.value === 2) {
      form.setFieldValue('value', '')
      setEditInputValue(true)
    } else {
      form.setFieldValue('value', '等于')
      setEditInputValue(false)
      setLeftTreeData([])
    }
  }
  const assertValueTypeHandleChange = (e: any, option: any) => {
    console.log(option, 'option')
    if (option?.value === 2) {
      form.setFieldValue('assertValue', '')
      setEditAssertValue(true)
    } else {
      form.setFieldValue('assertValue', '')
      setEditAssertValue(false)
      setAssertLeftTreeData([])
    }
  }

  const getModelItem = () => {
    return modelItemCommon({
      basicInput,
      setBasicInput,
      setRowSelectRecord,
      rowSelectId,
      setRowSelectId,
      caseId,
      modelType
    })
  }

  const getAssertModelItem = () => {
    return modelItemCommon({
      basicInput: assertBasicInput,
      setBasicInput: setAssertBasicInput,
      setRowSelectRecord: setAssertRowSelectRecord,
      rowSelectId: assertRowSelectId,
      setRowSelectId: setAssertRowSelectId,
      caseId: caseId,
      modelType: modelType
    })
  }

  return (
    <Modal
      className="addDataFillingModel"
      title={getModalTitle(currentRecord)}
      open={assertValueOpen}
      width={'70%'}
      maskClosable={false}
      onOk={() => handleOk()}
      okButtonProps={{loading, disabled: loading || readOnly}}
      onCancel={() => handleCancel()}
      closable
      okText="确 认"
      cancelText="取 消"
      forceRender
    >
      <Form
        form={form}
      >
        <Row>
          <Col span={8}>
            <Form.Item
              label={'标' + '\xa0\xa0\xa0' + '题'}
              name="title"
              className="formItemLabelStyle"
              rules={isRequired('标 题')}
            >
              <Input/>
            </Form.Item>
          </Col>
          <Col span={8}>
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
          <Col span={8}>
            <Form.Item
              label="最大超时(s)"
              name="timeout"
              className="formItemLabelStyle"
              initialValue={0}
              rules={isRequired('最大超时')}
            >
              <InputNumber min={0} style={{ width: '100%' }}/>
            </Form.Item>
          </Col>
        </Row>
        <Row>
          <Col span={5}>
            <Form.Item
              label="预期值"
              name="assertValueType"
              className="formItemLabelStyle"
              initialValue={1}
              rules={isRequired('预期值')}
            >
              <Select
                placeholder="请选择预期值"
                options={CASE_DATA_EXPECT_LOGIC_TYPE}
                onChange={(val, option) => {
                  assertValueTypeHandleChange(val, option);
                }}
              />
            </Form.Item>
          </Col>
          <Col span={19}>
            <Form.Item
              label=""
              name="assertValue"
              className="formItemLabelStyle"
              rules={isRequired('预期值')}
            >
              <Input disabled={editAssertValue}/>
            </Form.Item>
          </Col>
        </Row>
        {editAssertValue ?
          <InputValueCommon
            leftTreeData={assertLeftTreeData}
            loading={loading}
            leftTreeSelect={assertLeftTreeSelect}
            setLeftTreeSelect={setAssertLeftTreeSelect}
            setBasicInput={setAssertBasicInput}
            addIdToLeftTree={addIdToAssertLeftTree}
            getButtonDisabled={getAssertButtonDisabled}
            getModelItem={getAssertModelItem}
            keys={assertKeys}
            onChange={onAssertChange}
          /> : ''}
        <Row>
          <Col span={5}>
            <Form.Item
              label="运算符"
              name="valueType"
              className="formItemLabelStyle"
              rules={isRequired('运算符')}
              initialValue={1}
              style={{marginTop: editAssertValue ? '20px' : ''}}
            >
              <Select
                placeholder="请选择运算符"
                options={CASE_DATA_OPERATOR_TYPE}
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
              className="formItemLabelStyle"
              rules={isRequired('value')}
              initialValue={'等于'}
              style={{marginTop: editAssertValue ? '20px' : ''}}
            >
              {editInputValue ? <Input disabled/> :
                <Select
                  placeholder="请选择运算符"
                  options={CASE_DATA_ASSERT_OPERATOR_TYPE}
                />}
            </Form.Item>
          </Col>
        </Row>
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
        {
          readOnly ? <Row>
            <Col span={24}>
              <Form.Item
                label={'\xa0\xa0' + '实际值'}
                name="actualValue"
                className="formItemLabelStyle"
              >
                <Input/>
              </Form.Item>
            </Col>
          </Row> : ''
        }
      </Form>
    </Modal>
  )

}
export default AmisAssertValueModel;
