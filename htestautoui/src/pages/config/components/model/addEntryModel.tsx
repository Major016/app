/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-新增请求入口
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-18 21:39:07
 */

import {Modal, Form, Select, Spin, Input, message as Message} from 'antd';
import React, {useState} from 'react';
import {ENTITY_LIST} from "@/pages/case/constant";
import './index.less'
import {isRequired} from "@/utils";
import {CONF_ASSEMBLE_ADAPTER_ENUM, CONF_PARSE_ADAPTER_ENUM, CONF_PROTOCOL_ADAPTER_ENUM} from "@/pages/config/constant";
import {addConfEntry} from "@/service/config";
import {ERRORTEXT} from "@/pages/task/constant";

const AddEntryModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, appList, getTableList} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    const params = form.getFieldsValue();
    try {
      const {code, message} =  await addConfEntry(params);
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
    return "新增执行入口"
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
            <Input placeholder="请输入执行入口名称"/>
          </Form.Item>
          <Form.Item
            label="类型"
            name="type"
            className="formItemLabelStyle"
            initialValue={1}
            rules={isRequired('类型')}
          >
            <Select
              placeholder="请选择类型"
              options={ENTITY_LIST}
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
          <Form.Item
            label="组装适配器"
            name="assembleAdapter"
            className="formItemLabelStyle"
            initialValue={'JSONBuilder'}
            rules={isRequired('组装适配器')}
          >
            <Select
              placeholder="请选择组装适配器"
              options={CONF_ASSEMBLE_ADAPTER_ENUM}
            />
          </Form.Item>
          <Form.Item
            label="通讯适配器"
            name="protocolAdapter"
            className="formItemLabelStyle"
            initialValue={'HTTPTransceiver'}
            rules={isRequired('通讯适配器')}
          >
            <Select
              placeholder="请选择通讯适配器"
              options={CONF_PROTOCOL_ADAPTER_ENUM}
            />
          </Form.Item>
          <Form.Item
            label="解析适配器"
            name="parseAdapter"
            className="formItemLabelStyle"
            initialValue={'JSONParser'}
            rules={isRequired('解析适配器')}
          >
            <Select
              placeholder="请选择解析适配器"
              options={CONF_PARSE_ADAPTER_ENUM}
            />
          </Form.Item>
        </Form>
      </Spin>
    </Modal>
  )

}
export default AddEntryModel;
