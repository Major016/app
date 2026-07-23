/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-右键Model
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-21 12:39:07
 */
import {Modal, Form, Tabs, InputNumber, Input, Button, message, Tooltip, Select, Row, Col} from 'antd';
import React, {useState, useRef} from 'react';
import '../../../index.less'
import {buildLeftTreeNode, buildReqDataLeftTreeNode, depthFirstConcat} from "@/pages/case/utils";
import {addCaseAssertValue, addCasePassValue, addSubCase, setCaseDataById} from "@/service";
import {isRequired} from "@/utils";
import {
  CASE_DATA_ASSERT_OPERATOR_TYPE,
  CASE_DATA_EXPECT_LOGIC_TYPE,
  CASE_DATA_FROM_TYPE,
  CASE_DATA_OPERATOR_TYPE
} from "@/pages/case/constant";
import InputValueCommon from "@/pages/case/common/inputValueCommon";
import modelItemCommon from "@/pages/case/common/modelItemCommon";
import { ScopedContext } from '@dataseed/amis';

const AssertValueModel = (props: any) => {

  const {
    assertValueOpen,
    setAssertValueOpen,
    caseId,
    leftTreeData,
    setLeftTreeData,
    modelType,
    rightClickRecord,
    topInputValue,
    setTopInputValue,
    getCaseData,
    clickKey,
    modelForm,
    setEditInputValue,
    editInputValue,
    editAssertValue,
    setEditAssertValue,
    setAssertLeftTreeData,
    assertLeftTreeData,
    reqData
  } = props;

  const [basicInfo, setBasicInfo] = useState<any>({});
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


  const handleOk = async () => {
    if (clickKey === '11') {
      await modelForm.validateFields();
      setLoading(true);
      const params = {
        ...modelForm.getFieldsValue(),
        caseId: caseId,
        paramKey: rightClickRecord?.paramKey,
        fromId: rightClickRecord?.paramKey,
        // 预期值
        expectLogic: {
          valueType: modelForm.getFieldValue('assertValueType'),
          value: modelForm.getFieldValue('assertValue'),
          valueDetail: assertLeftTreeData[0] ? assertLeftTreeData[0] : undefined
        },
        operatorLogic: {
          valueType: modelForm.getFieldValue('valueType'),
          value: modelForm.getFieldValue('value'),
          valueDetail: leftTreeData[0] ? leftTreeData[0] : undefined
        }
      };
      try {
        const {code} = await addCaseAssertValue(params);
        if (Number(code) === 10000) {
          const scopedContext: any = ScopedContext;
          scopedContext?._currentValue
            ?.getComponentById('case_data_assert_service')
            ?.reload?.();
          message.success('新增成功');
          handleCancel();
        }
      } catch (err) {
        setLoading(false);
      }
      setLoading(false);
    }
  };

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
    setTopInputValue('')
    modelForm.resetFields();
    setEditInputValue(false)
    setEditAssertValue(false)
    setAssertValueOpen(false);
  };

  const onChange = (key: string) => {
    setKeys(key);
    // setBasicInput('')
    setRowSelectId([])
    setRowSelectRecord({})
  };

  const onAssertChange = (key: string) => {
    setAssertKeys(key);
    // setBasicInput('')
    setAssertRowSelectId([])
    setAssertRowSelectRecord({})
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

  const addIdToAssertLeftTree = () => {
    const record = assertKeys === '1' ? {tableType: 'Aa', name: assertBasicInput} : assertRowSelectRecord
    const newLeftTreeData = buildLeftTreeNode(assertLeftTreeSelect, record, assertLeftTreeData)
    if (newLeftTreeData) {
      const concatName = depthFirstConcat(newLeftTreeData);
      modelForm.setFieldValue('assertValue', concatName)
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

  const getModalTitle = (key: any) => {
    if (key === '1') {
      return '输入值维护'
    } else if (key === '8') {
      return '新增传值'
    } else if (key === '11') {
      return '新增检查点'
    }
  }

  const valueTypeHandleChange = (e: any, option: any) => {
    if (option?.value === 2) {
      modelForm.setFieldValue('value', '')
      setEditInputValue(true)
    } else {
      modelForm.setFieldValue('value', '等于')
      setEditInputValue(false)
      setLeftTreeData([])
    }
  }
  const assertValueTypeHandleChange = (e: any, option: any) => {
    if (option?.value === 2) {
      modelForm.setFieldValue('assertValue', '')
      setEditAssertValue(true)
    } else {
      modelForm.setFieldValue('assertValue', '')
      setEditAssertValue(false)
      setLeftTreeData([])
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
      title={getModalTitle(clickKey)}
      open={assertValueOpen}
      width={'70%'}
      maskClosable={false}
      onOk={() => handleOk()}
      okButtonProps={{loading, disabled: loading}}
      onCancel={() => handleCancel()}
      okText="确 认"
      cancelText="取 消"
    >
      <Form
        form={modelForm}
      >
        <Row>
          <Col span={8}>
            <Form.Item
              label={'标' + '\xa0\xa0\xa0' + '题'}
              name="title"
              className="formItemLabelStyle"
              rules={isRequired('标题')}
            >
              <Input disabled/>
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item
              label="来源"
              name="fromType"
              className="formItemLabelStyle"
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
              label="预期值"
              name="assertValueType"
              className="formItemLabelStyle"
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
      </Form>

    </Modal>
  )

}
export default AssertValueModel;
