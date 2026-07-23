/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-新增变量
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-26 21:39:07
 */

import {Modal, Form, Select, Spin, Input, message as Message, Switch} from 'antd';
import React, {useState, useEffect} from 'react';
import './index.less'
import {isRequired} from "@/utils";
import {
  CONF_VARIABLE_NATURE_ENUM, CONF_VARIABLE_TYPE_ENUM,
} from "@/pages/config/constant";
import {addConfVariable, updateConfVariable} from "@/service/config";
import {ERRORTEXT} from "@/pages/task/constant";

const AddVariableModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, getTableList, rowRecord} = props;
  const [modelForm] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);

  useEffect(() => {
    if (rowRecord?.id) {
      modelForm?.setFieldsValue({...rowRecord, status: rowRecord?.status === 1});
    } else {
      modelForm?.resetFields()
    }
  }, [rowRecord]);

  const handleOk = async () => {
    await modelForm?.validateFields();
    setLoading(true);
    const params = modelForm?.getFieldsValue();
    try {
      const {code, message} =  rowRecord?.id ? await updateConfVariable(params) : await addConfVariable(params);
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
    setIsModalOpen(false);
  };

  const getTitle = () => {
    return rowRecord?.id ? "编辑变量" : "新增变量"
  }

  const onChange = (checked: boolean) => {
    modelForm?.setFieldValue('status', checked ? 1 : 0)
  };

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
      forceRender
    >
      <Spin spinning={loading}>
        <Form
          form={modelForm}
          labelCol={{span: 4}}
          wrapperCol={{span: 20}}
        >
          <Form.Item
            label="变量名"
            name="name"
            className="formItemLabelStyle"
            rules={isRequired('变量名')}
          >
            <Input placeholder="请输入变量名"/>
          </Form.Item>
          <Form.Item
            label="功能"
            name="functionName"
            className="formItemLabelStyle"
            rules={isRequired('功能')}
          >
            <Input placeholder="请输入功能"/>
          </Form.Item>
          <Form.Item
            label="性质"
            name="nature"
            className="formItemLabelStyle"
            rules={isRequired('性质')}
          >
            <Select
              placeholder="请选择性质"
              options={CONF_VARIABLE_NATURE_ENUM}
              fieldNames={{label: 'text', value: 'value'}}
              disabled={rowRecord?.id}
            />
          </Form.Item>
          <Form.Item
            label="类型"
            name="type"
            className="formItemLabelStyle"
            rules={isRequired('类型')}
          >
            <Select
              placeholder="请选择类型"
              options={CONF_VARIABLE_TYPE_ENUM}
              fieldNames={{label: 'text', value: 'value'}}
              disabled={rowRecord?.id}
            />
          </Form.Item>
          <Form.Item
            label="变量值"
            name="value"
            className="formItemLabelStyle"
            rules={isRequired('变量值')}
          >
            <Input placeholder="请输入变量值。如果类型为枚举，请用英文逗号分隔！"/>
          </Form.Item>
          <Form.Item
            label="描述"
            name="description"
            className="formItemLabelStyle"
          >
            <Input.TextArea placeholder="请输入描述"/>
          </Form.Item>
          <Form.Item
            label="状态"
            name="status"
            valuePropName="checked"
            className="formItemLabelStyle"
            initialValue={1}
          >
            <Switch checkedChildren="启用" unCheckedChildren="停用" defaultChecked onChange={onChange}/>
          </Form.Item>
          <Form.Item
            label="id"
            name="id"
            hidden
            className="formItemLabelStyle"
          >
            <Input placeholder="请输入ID"/>
          </Form.Item>
        </Form>
      </Spin>
    </Modal>
  )

}
export default AddVariableModel;
