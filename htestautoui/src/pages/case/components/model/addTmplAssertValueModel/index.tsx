/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例-添加模板传值
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-11-07 21:39:07
 */

import {Modal, Form, Select, Spin, Input, message as Message} from 'antd';
import React, {useState} from 'react';
import '@/pages/config/components/model/index.less'
import {isRequired} from "@/utils";
import {
  CONF_DATASOURCE_TYPE_LABEL_ENUM,
} from "@/pages/config/constant";
import {addConfDataSource} from "@/service/config";
import {ERRORTEXT} from "@/pages/task/constant";

const AddTmplAssertValueModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, appList, getTableList} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    const params = form.getFieldsValue();
    try {
      const {code, message} =  await addConfDataSource(params);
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
    return "新增传值"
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
            label="数据库"
            name="name"
            className="formItemLabelStyle"
            rules={isRequired('数据库')}
          >
            <Input placeholder="请输入数据库"/>
          </Form.Item>
          <Form.Item
            label="类型"
            name="type"
            className="formItemLabelStyle"
            initialValue={'mysql'}
            rules={isRequired('类型')}
          >
            <Select
              placeholder="请选择类型"
              options={CONF_DATASOURCE_TYPE_LABEL_ENUM}
            />
          </Form.Item>
          <Form.Item
            label="应用"
            name="app"
            className="formItemLabelStyle"
            rules={isRequired('应用')}
          >
            <Select
              placeholder="请选择应用"
              showSearch
              options={appList}
            />
          </Form.Item>
        </Form>
      </Spin>
    </Modal>
  )

}
export default AddTmplAssertValueModel;
