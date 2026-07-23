/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模块-新增片段
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-21 19:39:07
 */
import {Modal, Form, Spin, Input, message as Message, Select} from 'antd';
import React, {useState, useEffect} from 'react';
import '../../../config/components/model/index.less'
import {isRequired} from "@/utils";
import {ERRORTEXT} from "@/pages/task/constant";
import {addTmplSection, editTmplSection} from "@/service/template";
import {CONF_ENTRY_STATUS_ENUM_LABEL} from "@/pages/config/constant";

const AddTmplSectionModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, entityId, getTabData, currentRecord, setCurrentRecord, nodeSelectChanged} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);

  useEffect(() => {
    if (currentRecord?.isRoot) {
      form.setFieldsValue({
        name: currentRecord?.name,
        status: currentRecord?.status,
        description: currentRecord?.description,
      });
    }
  })

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    try {
      const params = {
        id: currentRecord?.isRoot ? currentRecord?.id : undefined,
        entityId: !currentRecord?.isRoot ? entityId?.templateId : undefined,
        isRoot: true,
        ...form.getFieldsValue()
      };
      const {
        code,
        message
      } = currentRecord?.isRoot ? await editTmplSection(params) : await addTmplSection(params);
      if (Number(code) === 10000) {
        Message.success('操作成功');
        await getTabData();
        setLoading(false);
        handleCancel();
        if (params?.id) {
          nodeSelectChanged(params)
        }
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
    setCurrentRecord({})
    setIsModalOpen(false);
  };

  const getTitle = () => {
    if (currentRecord?.isRoot) {
      return '编辑片段';
    } else {
      return '新增片段';
    }
  }

  return (
    <Modal
      className="addEntryModel"
      title={getTitle()}
      open={isModalOpen}
      width={'40%'}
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
          labelCol={{span: 4}}
          wrapperCol={{span: 20}}
        >
          <Form.Item
            label="名称"
            name="name"
            className="formItemLabelStyle"
            rules={isRequired('名称')}
          >
            <Input placeholder="名称"/>
          </Form.Item>
          {currentRecord?.isRoot ? <Form.Item
            label="状态"
            name="status"
            className="formItemLabelStyle"
            rules={isRequired('状态')}
          >
            <Select
              placeholder="请选择状态"
              options={CONF_ENTRY_STATUS_ENUM_LABEL}
            />
          </Form.Item> : ''}
          <Form.Item
            label="描述"
            name="description"
            className="formItemLabelStyle"
          >
            <Input.TextArea placeholder="请输入描述"/>
          </Form.Item>
          {/*<Form.Item*/}
          {/*  label="环境"*/}
          {/*  name="env"*/}
          {/*  className="formItemLabelStyle"*/}
          {/*  rules={isRequired('环境')}*/}
          {/*>*/}
          {/*  <Select*/}
          {/*    placeholder="请选择类型"*/}
          {/*    options={CONF_DATASOURCE_ENV_TYPE_ENUM}*/}
          {/*    fieldNames={{label: 'text', value: 'value'}}*/}
          {/*  />*/}
          {/*</Form.Item>*/}
          {/*<Form.Item*/}
          {/*  label="执行方式"*/}
          {/*  name="runMode"*/}
          {/*  className="formItemLabelStyle"*/}
          {/*  rules={isRequired('执行方式')}*/}
          {/*>*/}
          {/*  <Select*/}
          {/*    placeholder="请选择执行方式"*/}
          {/*    options={TASK_CASE_RUN_MODE_ENUM}*/}
          {/*  />*/}
          {/*</Form.Item>*/}
          {/*<Form.Item*/}
          {/*  label="负责人"*/}
          {/*  name="owner"*/}
          {/*  className="formItemLabelStyle"*/}
          {/*  rules={isRequired('负责人')}*/}
          {/*>*/}
          {/*  <Select*/}
          {/*    placeholder="请选择负责人"*/}
          {/*    showSearch*/}
          {/*    options={userList}*/}
          {/*    fieldNames={{label: 'userName', value: 'userName'}}*/}
          {/*  />*/}
          {/*</Form.Item>*/}
          {/*<Form.Item*/}
          {/*  label="CICD应用"*/}
          {/*  name="appList"*/}
          {/*  className="formItemLabelStyle"*/}
          {/*>*/}
          {/*  <Select*/}
          {/*    mode="multiple"*/}
          {/*    placeholder="请选择应用"*/}
          {/*    showSearch*/}
          {/*    options={appList}*/}
          {/*  />*/}
          {/*</Form.Item>*/}
          {/*<Form.Item*/}
          {/*  label="CRON表达式"*/}
          {/*  name="cronExpress"*/}
          {/*  className="formItemLabelStyle"*/}
          {/*>*/}
          {/*  <Input placeholder="请输入CRON表达式"/>*/}
          {/*</Form.Item>*/}
        </Form>
      </Spin>
    </Modal>
  )

}
export default AddTmplSectionModel;
