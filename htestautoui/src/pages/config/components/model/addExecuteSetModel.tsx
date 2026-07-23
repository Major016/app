/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-新增执行集
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-05-21 19:39:07
 */

import {Modal, Form, Select, Spin, Input, message as Message} from 'antd';
import React, {useState} from 'react';
import './index.less'
import {isRequired} from "@/utils";
import {
  CONF_DATASOURCE_ENV_TYPE_ENUM
} from "@/pages/config/constant";
import {addExecuteSet, parseCron} from "@/service/config";
import {ERRORTEXT, TASK_CASE_RUN_MODE_ENUM} from "@/pages/task/constant";

const AddExecuteSetModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, appList, getTableList, userList} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);

  const cronAdd = async (params: any) => {
    try {
      const {code, message} =  await addExecuteSet(params);
      if (Number(code) === 10000) {
        Message.success('操作成功');
        await getTableList();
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

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    const params = form.getFieldsValue();
    console.log(params?.cronExpress)
    if (!params.cronExpress) {
      cronAdd(params)
    } else {
      try {
        const {code, message} =  await parseCron({text: params?.cronExpress});
        if (Number(code) === 10000) {
          cronAdd(params)
        } else {
          Message.error(message || ERRORTEXT);
          setLoading(false);
        }
      } catch (err) {
        setLoading(false);
      }
    }

  };

  const handleCancel = () => {
    form.resetFields();
    setIsModalOpen(false);
  };

  const getTitle = () => {
    return "新增执行集"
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
          <Form.Item
            label="环境"
            name="env"
            className="formItemLabelStyle"
            rules={isRequired('环境')}
          >
            <Select
              placeholder="请选择类型"
              options={CONF_DATASOURCE_ENV_TYPE_ENUM}
              fieldNames={{label: 'text', value: 'value'}}
            />
          </Form.Item>
          <Form.Item
            label="执行方式"
            name="runMode"
            className="formItemLabelStyle"
            rules={isRequired('执行方式')}
          >
            <Select
              placeholder="请选择执行方式"
              options={TASK_CASE_RUN_MODE_ENUM}
            />
          </Form.Item>
          <Form.Item
            label="负责人"
            name="owner"
            className="formItemLabelStyle"
            rules={isRequired('负责人')}
          >
            <Select
              placeholder="请选择负责人"
              showSearch
              options={userList}
              fieldNames={{label: 'userName', value: 'userName'}}
            />
          </Form.Item>
          <Form.Item
            label="CICD应用"
            name="appList"
            className="formItemLabelStyle"
          >
            <Select
              mode="multiple"
              placeholder="请选择应用"
              showSearch
              options={appList}
            />
          </Form.Item>
          <Form.Item
            label="CRON表达式"
            name="cronExpress"
            className="formItemLabelStyle"
          >
            <Input placeholder="请输入CRON表达式"/>
          </Form.Item>
        </Form>
      </Spin>
    </Modal>
  )

}
export default AddExecuteSetModel;
