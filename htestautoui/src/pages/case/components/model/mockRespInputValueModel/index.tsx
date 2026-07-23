/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-右键Model
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-21 12:39:07
 */
import {Col, Form, Input, InputNumber, message, Modal, Row, Select} from 'antd';
import React, {useState} from 'react';
import '../../../index.less'
import {ERRORTEXT} from "@/pages/task/constant";
import BasicInput from "@/pages/case/common/editInputValueModel/basicInput";
import {ConfBasicIcon, ConfFunIcon, ConfVarIcon,} from "@/components/testCaseConfIcon/confModelIcon";
import {buildMockRespDataLeftTreeNode, buildReqDataLeftTreeNode, depthFirstConcat} from "@/pages/case/utils";
import {setRespDataBySceneId} from "@/service";
import {isRequired} from "@/utils";
import {CASE_DATA_FROM_TYPE, CASE_DATA_OPERATOR_TYPE} from "@/pages/case/constant";
import InputValueCommon from "@/pages/case/common/inputValueCommon";
import MockRespConfVarTable from "@/pages/case/common/editInputValueModel/mockRespConfVarTable";
import MockRespConfFunTable from "@/pages/case/common/editInputValueModel/mockRespConfFunTable";

const MockRespInputValueModel = (props: any) => {

  const {
    inputValueOpen,
    setInputValueOpen,
    sceneId,
    leftTreeData,
    setLeftTreeData,
    modelType,
    rightClickRecord,
    setTopInputValue,
    getCaseData,
    clickKey,
    modelForm,
    setEditInputValue,
    editInputValue,
    dataSource
  } = props;

  const [basicInfo, setBasicInfo] = useState<any>({});
  const [keys, setKeys] = useState('1');
  const [loading, setLoading] = useState<boolean>(false);

  const [basicInput, setBasicInput] = useState('');
  const [rowSelectRecord, setRowSelectRecord] = useState<any>({});
  const [rowSelectId, setRowSelectId] = useState<any>([]);
  const [leftTreeSelect, setLeftTreeSelect] = useState<string[]>([]);

  const handleOk = async () => {
    if (clickKey === '1') {
      if (leftTreeData.length < 1) {
        return message.warning("请编辑复合型参数~")
      }
      const buildParam = {
        sceneId: rightClickRecord?.sceneId,
        paramKey: rightClickRecord?.paramKey,
        paramSeq: rightClickRecord?.paramSeq,
        parentKey: rightClickRecord?.parentKey,
        paramValue: leftTreeData[0].type === 'Aa' ? leftTreeData[0].name : modelForm.getFieldValue('value'),
        valueDetail: leftTreeData[0].type === 'Aa' ? undefined : leftTreeData[0],
      }
      const res = await setRespDataBySceneId(buildParam);
      if (Number(res.code) === 10000) {
        // setUserList(res?.data);
        handleCancel();
        await getCaseData()
      } else {
        message.error(res?.message || ERRORTEXT);
      }
    }
  };

  const handleCancel = () => {
    setKeys('1')
    setBasicInput('')
    setLeftTreeData([])
    setLeftTreeSelect([])
    setRowSelectId([])
    setRowSelectRecord({})
    setTopInputValue('')
    modelForm.resetFields();
    setInputValueOpen(false);
  };

  const onChange = (key: string) => {
    setKeys(key);
    // setBasicInput('')
    setRowSelectId([])
    setRowSelectRecord({})
  };

  const nodeSelectChanged = (reportInfo: any) => {
    setBasicInfo(reportInfo);
  };

  const addIdToLeftTree = () => {
    const record = keys === '1' ? {tableType: 'Aa', name: basicInput} : rowSelectRecord
    const newLeftTreeData = buildMockRespDataLeftTreeNode(leftTreeSelect, record, leftTreeData, dataSource)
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
    return [
      //@ts-ignore
      {
        label: '常值',
        key: '1',
        children: <BasicInput basicInput={basicInput} setBasicInput={setBasicInput}/>,
        icon: ConfBasicIcon()
      },
      //@ts-ignore
      {
        label: '变量', key: '2', children: <MockRespConfVarTable
          setRowSelectRecord={setRowSelectRecord}
          rowSelectId={rowSelectId}
          setRowSelectId={setRowSelectId}
        />, icon: ConfVarIcon()
      },
      //@ts-ignore
      {
        label: '函数', key: '3', children: <MockRespConfFunTable
          setRowSelectRecord={setRowSelectRecord}
          rowSelectId={rowSelectId}
          setRowSelectId={setRowSelectId}
        />, icon: ConfFunIcon()
      },
    ];
  }

  const getButtonDisabled = () => {
    if (keys === '1') {
      return !(basicInput);
    } else {
      return rowSelectId.length !== 1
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
      modelForm.setFieldValue('value', '传值')
      setEditInputValue(false)
      setLeftTreeData([])
    }
  }

  return (
    <Modal
      className="addDataFillingModel"
      title={getModalTitle(clickKey)}
      open={inputValueOpen}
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
          <Col span={12}>
            <Form.Item
              label={'标' + '\xa0\xa0\xa0' + '题'}
              name="title"
              className="formItemLabelStyle"
              hidden={!(clickKey === '8')}
              rules={isRequired('标题')}
            >
              <Input disabled/>
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              label="来源"
              name="fromType"
              className="formItemLabelStyle"
              hidden={!(clickKey === '8')}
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
              hidden={!(clickKey === '8')}
              rules={isRequired('传值名')}
            >
              <Input/>
            </Form.Item>
          </Col>
            <Col span={12}>
              <Form.Item
                label="最大超时(s)"
                name="timeout"
                className="formItemLabelStyle"
                hidden={!(clickKey === '8')}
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
              label="运算符"
              name="valueType"
              className="formItemLabelStyle"
              rules={isRequired('运算符')}
            >
              <Select
                disabled={!(clickKey === '8')}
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
export default MockRespInputValueModel;
