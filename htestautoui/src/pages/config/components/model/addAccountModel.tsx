/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-新增账号
 * @Author: chenjincheng@lattebank.com
 * @Date: 2025-03-26 21:39:07
 */

import {Modal, Form, Select, Spin, Input, message as Message} from 'antd';
import React, {useState} from 'react';
import './index.less'
import {isRequired} from "@/utils";
import {
  CONF_DATASOURCE_TYPE_LABEL_ENUM,
} from "@/pages/config/constant";
import {addConfAccountInfo, addConfDataSource} from "@/service/config";
import {ERRORTEXT} from "@/pages/task/constant";

const AddAccountModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, userList, getTableList} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    const accountName = form.getFieldValue('account');
    const params = {
      ...form.getFieldsValue(),
      account: accountName.split('-')[1],
      owner: accountName.split('-')[0],
    }
    try {
      const {code, message} = await addConfAccountInfo(params);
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
    return "新增账号"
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
            label="账号"
            name="account"
            className="formItemLabelStyle"
            rules={isRequired('账号')}
          >
            {/*<Input placeholder="请输入账号"/>*/}
            <Select
              placeholder="请选择负责人"
              showSearch
              options={userList}
              optionFilterProp="owner"
              fieldNames={{label: 'owner', value: 'pinyin'}}
            />
          </Form.Item>
          <Form.Item
            label="密码"
            name="password"
            className="formItemLabelStyle"
            rules={isRequired('密码')}
          >
            <Input.Password placeholder="请输入密码"/>
          </Form.Item>
          <Form.Item
            label="密钥"
            name="key"
            className="formItemLabelStyle"
            rules={isRequired('密钥')}
          >
            <Input.Password placeholder="请输入密钥"/>
          </Form.Item>
          <Form.Item
            label="MAC"
            name="mac"
            className="formItemLabelStyle"
            rules={isRequired('MAC')}
          >
            <Input.Password placeholder="请输入MAC"/>
          </Form.Item>

        </Form>
      </Spin>
    </Modal>
  )

}
export default AddAccountModel;
