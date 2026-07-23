/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-新增函数
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-05-10 19:39:07
 */

import {Modal, Form, Select, Spin, Input, message as Message} from 'antd';
import React, {useState} from 'react';
import './index.less'
import {isRequired} from "@/utils";
import {
  CONF_FUNCTION_CODE_TYPE_ENUM,
  CONF_FUNCTION_NATURE_ENUM,
  CONF_VARIABLE_NATURE_ENUM, CONF_VARIABLE_TYPE_ENUM,
} from "@/pages/config/constant";
import {addConfDataSource, addConfFunction} from "@/service/config";
import {ERRORTEXT} from "@/pages/task/constant";

const AddFunctionModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, appList, getTableList} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    const params = {
      ...form.getFieldsValue(),
      codeDetail: ""
    }
    try {
      const {code, message} =  await addConfFunction(params);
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

  const handleCancel = () => {
    form.resetFields();
    setIsModalOpen(false);
  };

  const getTitle = () => {
    return "新增函数组"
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
            label="函数组"
            name="functionName"
            className="formItemLabelStyle"
            rules={isRequired('函数组')}
          >
            <Input placeholder="函数组"/>
          </Form.Item>
          <Form.Item
            label="功能"
            name="name"
            className="formItemLabelStyle"
            rules={isRequired('功能')}
          >
            <Input placeholder="请输入功能"/>
          </Form.Item>
          <Form.Item
            label="类型"
            name="codeType"
            className="formItemLabelStyle"
            rules={isRequired('类型')}
          >
            <Select
              placeholder="请选择类型"
              options={CONF_FUNCTION_CODE_TYPE_ENUM}
              fieldNames={{label: 'text', value: 'value'}}
            />
          </Form.Item>
          <Form.Item
            label="性质"
            name="type"
            className="formItemLabelStyle"
            initialValue={2}
            rules={isRequired('性质')}
          >
            <Select
              placeholder="请选择性质"
              options={CONF_FUNCTION_NATURE_ENUM}
              fieldNames={{label: 'text', value: 'value'}}
            />
          </Form.Item>
          <Form.Item
            label="描述"
            name="description"
            className="formItemLabelStyle"
          >
            <Input.TextArea placeholder="请输入描述"/>
          </Form.Item>
        </Form>
      </Spin>
    </Modal>
  )

}
export default AddFunctionModel;
