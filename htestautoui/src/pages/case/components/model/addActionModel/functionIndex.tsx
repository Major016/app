/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-前后置动作-新增函数
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-07-10 11:11:07
 */


import {Modal, Form, InputNumber, Input, message as Message, Select, Row, Col} from 'antd';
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
import {addCaseAction, addCasePassValue, updateCaseAction, updateCasePassValue} from "@/service";
import {isRequired} from "@/utils";
import {
  CASE_DATA_ACTION_FUN_TYPE,
  CASE_DATA_AFTER_ACTION_TRIGGER_MODEL_ENUM,
  CASE_DATA_FROM_TYPE,
  CASE_DATA_OPERATOR_TYPE
} from "@/pages/case/constant";
import InputValueCommon from "@/pages/case/common/inputValueCommon";
import {ERRORTEXT} from "@/pages/task/constant";

const FunctionIndex = (props: any) => {

  const {
    actionFunOpen,
    setActionFunOpen,
    caseId,
    currentRecord,
    readOnly,
    clickCategory,
    getPreTableData,
    getAfterTableData,
    reqData
  } = props;

  const [basicInfo, setBasicInfo] = useState<any>({});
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
  }, [actionFunOpen]);

  const resetFormValue = () => {
    modelForm?.resetFields();
    const formData = {
      type: 3,
      executeTime: 1,
    }
    setLeftTreeData([]);
    modelForm.setFieldsValue(formData);
  }
  const buildFormValue = (record: any) => {
    const formData = {
      ...record,
      value: record?.content,
    }
    const newData = mapLeftTreeData(record?.inputParam[0]?.valueDetail);
    setLeftTreeData(newData)
    modelForm.setFieldsValue(formData);
  }

  const handleOk = async () => {
    await modelForm.validateFields();
    if (leftTreeData && leftTreeData.length > 0) {
      if (leftTreeData[0]?.type != 'Fx') {
        Message.error("根节点必须为函数！")
        return;
      }
    }
    setLoading(true);
    const params = {
      ...modelForm.getFieldsValue(),
      caseId: caseId,
      type: 3,
      category: clickCategory,
      content:  modelForm.getFieldValue('value'),
      inputParam: [
        {
          paramName: modelForm.getFieldValue('name'),
          valueType: 2,
          valueDetail: leftTreeData[0] ? leftTreeData[0] : []
        }
      ],
      datasourceId: 0
    };
    try {
      const {code, message} = currentRecord?.id ? await updateCaseAction({
        ...params,
        id: currentRecord?.id
      }) : await addCaseAction(params);
      if (Number(code) === 10000) {
        Message.success('操作成功');
        await handleReload();
        handleCancel();
      } else {
        Message.error(message || ERRORTEXT);
        setLoading(false);
      }
    } catch (err) {
      setLoading(false);
    }
    setLoading(false);
  };

  const handleReload = () => {
    if (clickCategory === '1') {
      getPreTableData()
    } else {
      getAfterTableData()
    }
  }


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
    setActionFunOpen(false);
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
    ];
    if (clickCategory === '2') {
      return [
        //@ts-ignore
        ...reqDataColumn,
        //@ts-ignore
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

  // const getModalTitle = (currentRecord: any) => {
  //   if (readOnly) {
  //     return '查看函数'
  //   } else if(currentRecord?.id) {
  //     return '编辑函数'
  //   } else {
  //     return '新增函数'
  //   }
  // }
  const getModalTitle = (current: any) => {
    if (readOnly && clickCategory === '1') {
      return '查看前置函数'
    } else if (readOnly && clickCategory === '2') {
      return '查看后置函数'
    } else if (current?.id && clickCategory === '1') {
      return '编辑前置函数'
    } else if (current?.id && clickCategory === '2') {
      return '编辑后置函数'
    } else if (clickCategory === '1') {
      return '新增前置函数'
    } else if (clickCategory === '2') {
      return '新增后置函数'
    }
  }

  const valueTypeHandleChange = (e: any, option: any) => {
    if (option?.value === 2) {
      modelForm.setFieldValue('value', '')
      setEditInputValue(true)
    } else {
      modelForm.setFieldValue('value', '')
      setEditInputValue(false)
      setLeftTreeData([])
    }
  }

  return (
    <Modal
      className="addDataFillingModel"
      title={getModalTitle(currentRecord)}
      open={actionFunOpen}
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
              name="name"
              className="formItemLabelStyle"
              rules={isRequired('标题')}
            >
              <Input/>
            </Form.Item>
          </Col>
          <Col span={clickCategory === '2' ? 6 : 12}>
            <Form.Item
              label="执行次数"
              name="executeTime"
              initialValue={1}
              className="formItemLabelStyle"
              rules={isRequired('执行次数')}
            >
              <InputNumber min={1} style={{ width: '100%' }}/>
            </Form.Item>
          </Col>
          {clickCategory === '2' ? <Col span={6}>
            <Form.Item
              label="执行时机"
              name="triggerMode"
              className="formItemLabelStyle"
              initialValue={1}
              rules={isRequired('执行时机')}
            >
              <Select
                placeholder="请选择执行时机"
                options={CASE_DATA_AFTER_ACTION_TRIGGER_MODEL_ENUM}
              />
            </Form.Item>
          </Col> : ''}
        </Row>
        <Row>
          <Col span={5}>
            <Form.Item
              label={'类' + '\xa0\xa0\xa0' + '型'}
              name="type"
              initialValue={3}
              className="formItemLabelStyle"
              rules={isRequired('类型')}
            >
              <Select
                placeholder="请选择类型"
                options={CASE_DATA_ACTION_FUN_TYPE}
                // onChange={(val, option) => {
                //   valueTypeHandleChange(val, option);
                // }}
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
      />
    </Modal>
  )

}
export default FunctionIndex;
