/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模块-新增步驟
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-21 19:39:07
 */

import {Modal, Form, Spin, Input, message as Message, Row, Col, Select} from 'antd';
import React, {useState, useEffect} from 'react';
import '../../../config/components/model/index.less'
import {isRequired} from "@/utils";
import {ERRORTEXT} from "@/pages/task/constant";
import {addSectionStep, updateSectionStep} from "@/service/template";
import {TMPL_STEP_TYPE_ENUM} from "@/pages/template/constant";
import {getListAllKeyword, getListKeyword} from "@/service";
import PythonCodeMirror from "@/pages/case/common/pythonCodeMirrorCommon";
import useDebounce from "@/hooks/useDebounce";
import ParamCommonTable from "@/pages/template/common/tableCommon/paramCommonTable";
import {CONF_ENTRY_STATUS_ENUM_LABEL} from "@/pages/config/constant";

const AddTmplStepModel = (props: any) => {
  const {isStepModalOpen, setIsStepModalOpen, getTabData, currentRecord, nodeSelectChanged} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);
  const [itemVisible, setItemVisible] = useState<number>(0);
  const [dataList, setDataList] = useState<any>([]);
  const [paramDataList, setParamDataList] = useState<any>([]);
  const [codeValue, setCodeValue] = useState<string>('');

  useEffect(() => {
    if (isStepModalOpen) {
      getListAll()
    }
    if (currentRecord?.id) {
      buildFormValue(currentRecord);
    } else {
      resetFormValue()
    }
  }, [isStepModalOpen]);

  const buildFormValue = (record: any) => {
    const formData = {
      name: record?.name,
      type: record?.type,
      keyword: record?.keywordId,
      status: record?.status,
      codeDetail: record?.codeDetail
    }
    setCodeValue(record?.codeDetail);
    setItemVisible(record?.type);
    setParamDataList(record?.stepFieldVOList)
    form.setFieldsValue(formData);
  }

  const resetFormValue = () => {
    form?.resetFields();
    const formData = {
      type: 0,
    }
    setCodeValue('')
    setParamDataList([])
    setDataList([])
    setItemVisible(0);
    form.setFieldsValue(formData);
  }

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    try {
      const params = itemVisible === 2 ? {
        sectionId: currentRecord?.sectionId,
        name: form?.getFieldValue('name'),
        type: form?.getFieldValue('type'),
        status: form?.getFieldValue('status'),
        codeDetail: codeValue,
        id: currentRecord?.id ? currentRecord?.id : undefined
      } : {
        sectionId: currentRecord?.sectionId,
        name: form?.getFieldValue('name'),
        type: form?.getFieldValue('type'),
        keywordId: form.getFieldValue('keyword'),
        status: form?.getFieldValue('status'),
        id: currentRecord?.id ? currentRecord?.id : undefined
      }
      const {code, message} = currentRecord?.id ? await updateSectionStep(params) : await addSectionStep(params) ;
      if (Number(code) === 10000) {
        Message.success('操作成功');
        await getTabData();
        if (params?.id) {
          nodeSelectChanged({...params, stepFieldVOList: paramDataList})
        }
        setLoading(false);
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
    form.resetFields();
    setIsStepModalOpen(false);
  };

  const getTitle = () => {
    if (currentRecord?.id) {
      return "编辑步骤"
    } else {
      return "添加步骤"
    }
  }

  const onChange = (newValue: number) => {
    setCodeValue('');
    form?.setFieldValue('keyword', '');
    setParamDataList([])
    setItemVisible(newValue);
    if (newValue === 0) {
      getListAll();
    }
  }

  const onValueChange = (value: any) => {
    const data = dataList?.find((item: any) => item?.id === value)
    setCodeValue(data?.codeDetail)
    form?.setFieldValue('codeDetail', data?.codeDetail);
    setParamDataList(data?.confFieldList)
  }

  const pythonCodeChange = (value: string) => {
      setCodeValue(value);
      form?.setFieldValue('codeDetail', value);
  }

  const getListAll = useDebounce(async () => {
    const {type} = form.getFieldsValue();
    if (type===0) {
      setLoading(true);
      try {
        const res = await getListAllKeyword();
        if (Number(res?.code) === 10000) {
          const {data} = res;
          setDataList(data)
          setLoading(false);
        } else {
          Message?.error(res?.message || '服务端错误，请稍后重试');
          setLoading(false);
        }
      } catch (error: any) {
        Message.error(error);
        setLoading(false);
      }
    } else if (type === 1)  {
      setLoading(true);
      try {
        const res = await getListKeyword();
        if (Number(res?.code) === 10000) {
          const {data} = res;
          setDataList(data?.list)
          setLoading(false);
        } else {
          Message?.error(res?.message || '服务端错误，请稍后重试');
          setLoading(false);
        }
      } catch (error: any) {
        Message.error(error);
        setLoading(false);
      }
    }}, 800);

  return (
    <Modal
      className="addEntryModel"
      title={getTitle()}
      open={isStepModalOpen}
      width={'60%'}
      maskClosable={false}
      onOk={() => handleOk()}
      okButtonProps={{loading, disabled: loading}}
      onCancel={() => handleCancel()}
      okText="确 认"
      cancelText="取 消"
    >
      <Spin spinning={loading}>
        <Form
          form={form}
        >
          <Row>
            <Col span={24}>
              <Form.Item
                label={'名' + '\xa0\xa0\xa0\xa0\xa0\xa0\xa0' + '称'}
                name="name"
                className="formItemLabelStyle"
                rules={isRequired('名 称')}
              >
                <Input/>
              </Form.Item>
            </Col>
          </Row>
          <Form.Item
            label='实现方式'
            name="type"
            className="formItemLabelStyle"
            initialValue={0}
            rules={isRequired('实现方式')}
          >
            <Select
              placeholder="请选择实现方式"
              options={TMPL_STEP_TYPE_ENUM}
              onChange={onChange}
            />
          </Form.Item>
          {itemVisible === 0 ? <Form.Item
            label={'关' + '\xa0\xa0' + '键' + '\xa0\xa0' + '字'}
            name="keyword"
            className="formItemLabelStyle"
            rules={isRequired('关键字')}
          >
            <Select
              placeholder={"请选择关键字！"}
              showSearch
              allowClear
              options={dataList}
              // onSearch={handleSearch}
              onChange={onValueChange}
              optionFilterProp="name"
              fieldNames={{label: 'name', value: 'id'}}
            />
          </Form.Item> : ''}
          {itemVisible === 1 ? <Form.Item
            label={'函' + '\xa0\xa0\xa0\xa0\xa0\xa0\xa0\xa0' + '数'}
            name="keyword"
            className="formItemLabelStyle"
            rules={isRequired('函数')}
          >
            <Select
              placeholder={"请选择函数！"}
              showSearch
              allowClear
              options={dataList}
              // onSearch={handleSearch}
              onChange={onValueChange}
              optionFilterProp="name"
              fieldNames={{label: 'name', value: 'id'}}
            />
          </Form.Item> : ''}
          <Row>
            <Col span={24}>
              <Form.Item
                label="实现代码"
                name="codeDetail"
                className="formItemLabelStyle"
                rules={isRequired('实现代码')}
              >
                <PythonCodeMirror onChange={pythonCodeChange} codeValue={codeValue} codeDisable={itemVisible}/>
              </Form.Item>
            </Col>
          </Row>
          {itemVisible !== 2 ? <Row>
            <Col span={24}>
              <Form.Item
                label={'参' + '\xa0\xa0\xa0\xa0\xa0\xa0\xa0' + '数'}
                name="outputParam"
                className="formItemLabelStyle"
              >
                <ParamCommonTable data={paramDataList} readOnly="true"/>
              </Form.Item>
            </Col>
          </Row> : ''}
          {currentRecord?.id ? <Form.Item
            label={'状' + '\xa0\xa0\xa0\xa0\xa0\xa0\xa0' + '态'}
            name="status"
            className="formItemLabelStyle"
            rules={isRequired('状态')}
          >
            <Select
              placeholder="请选择状态"
              options={CONF_ENTRY_STATUS_ENUM_LABEL}
            />
          </Form.Item> : ''}
        </Form>
      </Spin>
    </Modal>
  )

}
export default AddTmplStepModel;
