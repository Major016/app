/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-右键Model
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-21 12:39:07
 */
import {Modal, Form, Tabs, Spin, Input, Button, message, Tooltip, Select, Row, Col} from 'antd';
import React, {useState, useEffect} from 'react';
import '../../../index.less'
import InputValueTreeLeft from "@/pages/case/components/model/inputValueModel/inputValueTreeLeft";
import ConfFunTable from "@/pages/case/common/editInputValueModel/confFunTable";
import {ERRORTEXT} from "@/pages/task/constant";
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
  ConfVarIcon,
} from "@/components/testCaseConfIcon/confModelIcon";
import {buildLeftTreeNode, buildReqDataLeftTreeNode, depthFirstConcat} from "@/pages/case/utils";
import {addCasePassValue, addSubCase, setCaseDataById} from "@/service";
import {isRequired} from "@/utils";
import {CASE_DATA_FROM_TYPE, CASE_DATA_OPERATOR_TYPE} from "@/pages/case/constant";
import InputValueCommon from "@/pages/case/common/inputValueCommon";

const InputValueModel = (props: any) => {

  const {
    inputValueOpen,
    setInputValueOpen,
    caseId,
    leftTreeData,
    setLeftTreeData,
    modelType,
    rightClickRecord,
    topInputValue,
    setTopInputValue,
    reqData,
    clickKey,
    modelForm,
    setEditInputValue,
    editInputValue,
    handleModelSave
  } = props;

  const [basicInfo, setBasicInfo] = useState<any>({});
  const [keys, setKeys] = useState('1');
  const [loading, setLoading] = useState<boolean>(false);

  const [basicInput, setBasicInput] = useState('');
  const [rowSelectRecord, setRowSelectRecord] = useState<any>({});
  const [rowSelectId, setRowSelectId] = useState<any>([]);
  const [leftTreeSelect, setLeftTreeSelect] = useState<string[]>([]);

  // const handleOk = async () => {
  //   if (clickKey === '1') {
  //     if (leftTreeData.length < 1) {
  //       return message.warning("请编辑复合型参数~")
  //     }
  //     const buildParam = {
  //       caseId: rightClickRecord?.caseId,
  //       paramKey: rightClickRecord?.paramKey,
  //       paramValue: modelForm.getFieldValue('value'),
  //       valueDetail: leftTreeData[0]
  //     }
  //     const res = await setCaseDataById(buildParam);
  //     if (Number(res.code) === 10000) {
  //       // setUserList(res?.data);
  //       await handleCancel();
  //       await getCaseData()
  //     } else {
  //       message.error(res?.message || ERRORTEXT);
  //     }
  //   } else if (clickKey === '8') {
  //     await modelForm.validateFields();
  //     setLoading(true);
  //     const params = {
  //       ...modelForm.getFieldsValue(),
  //       caseId: rightClickRecord?.caseId,
  //       paramKey: rightClickRecord?.paramKey,
  //       valueDetail: leftTreeData[0] ? leftTreeData[0] : undefined
  //     };
  //     try {
  //       const {code} = await addCasePassValue(params);
  //       if (Number(code) === 10000) {
  //         message.success('新增成功');
  //         await handleCancel();
  //       }
  //     } catch (err) {
  //       setLoading(false);
  //     }
  //     setLoading(false);
  //   }
  // };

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
    ];
    if (modelType === 'RespData') {
      return [
        //@ts-ignore
        ...reqDataColumn,
        {
          label: '请求参数', key: '7', children: <ConfReqData
            caseId={caseId}
            setRowSelectRecord={setRowSelectRecord}
            rowSelectId={rowSelectId}
            setRowSelectId={setRowSelectId}
          />, icon: ConfReqDataIcon()
        },
        {
          label: '应答参数', key: '8', children: <ConfRespData
            caseId={caseId}
            setRowSelectRecord={setRowSelectRecord}
            rowSelectId={rowSelectId}
            setRowSelectId={setRowSelectId}
          />, icon: ConfRespDataIcon()
        },
      ];
    } else if (modelType === 'ReqData')  {
      return [
        //@ts-ignore
        ...reqDataColumn,
        {
          label: '请求参数', key: '7', children: <ConfReqData
            caseId={caseId}
            setRowSelectRecord={setRowSelectRecord}
            rowSelectId={rowSelectId}
            setRowSelectId={setRowSelectId}
          />, icon: ConfReqDataIcon()
        },
      ];
    }else if (modelType === 'actionData') {
      return reqDataColumn
    }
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

  const handleOk = async () => {
    if (clickKey === '1') {
      const paramValue = modelForm.getFieldValue('value')
      handleModelSave(rightClickRecord, 'paramValue', paramValue, leftTreeData[0], 2)
      setInputValueOpen(false);
    }else if (clickKey === '8') {
      await modelForm.validateFields();
      setLoading(true);
      const params = {
        ...modelForm.getFieldsValue(),
        caseId: rightClickRecord?.caseId,
        paramKey: rightClickRecord?.paramKey,
        valueDetail: leftTreeData[0] ? leftTreeData[0] : undefined
      };
      try {
        const {code} = await addCasePassValue(params);
        if (Number(code) === 10000) {
          message.success('新增成功');
          handleCancel();
        }
      } catch (err) {
        setLoading(false);
      }
      setLoading(false);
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
                // disabled={!(clickKey === '8')}
                disabled
                placeholder="请选择来源"
                options={CASE_DATA_FROM_TYPE}
              />
            </Form.Item>
          </Col>
        </Row>
        <Row>
          <Col span={24}>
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
export default InputValueModel;
