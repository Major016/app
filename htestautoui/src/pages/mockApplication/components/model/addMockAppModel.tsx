/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  Mock-新增/编辑应用
 * @Author: chenjincheng
 * @Date: 2025-04-02 21:39:07
 */

import {Modal, Form, Select, Spin, Input, message as Message} from 'antd';
import React, {useState, useEffect} from 'react';
import './index.less'
import {isRequired} from "@/utils";
import {ERRORTEXT} from "@/pages/task/constant";
import {APPSOURCE} from "@/pages/mockApplication/constant";
import {addMockApplication, editMockApplication} from "@/service";

const AddMockAppModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, appList, getTableList, mockEnv, rowRecord} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);
  const [appSource, setAppSource] = useState<number>(0);

  useEffect(() => {
    if (rowRecord?.id) {
      form?.setFieldsValue({...rowRecord});
    } else {
      form?.resetFields()
    }
  }, [rowRecord]);

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    const params = {
      ...form.getFieldsValue(),
      env: mockEnv,
    };
    try {
      const {code, message} =  rowRecord?.id ? await editMockApplication(params) : await addMockApplication(params);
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
    // setAppSource(0);
    setIsModalOpen(false);
  };

  const getTitle = () => {
    return rowRecord?.id ? "编辑应用" : "新增应用"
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
            label="标题"
            name="name"
            className="formItemLabelStyle"
            rules={isRequired('标题')}
          >
            <Input placeholder="请输入标题"/>
          </Form.Item>
          <Form.Item
            label="应用来源"
            name="source"
            className="formItemLabelStyle"
            initialValue={0}
            rules={isRequired('应用来源')}
          >
            <Select
              placeholder="请选择应用来源"
              options={APPSOURCE}
              disabled={rowRecord?.id}
              onChange={(val) => setAppSource(val)}
              fieldNames={{ label: 'text', value: 'value' }}
            />
          </Form.Item>
          <Form.Item
            label="应用"
            name="appName"
            className="formItemLabelStyle"
            rules={isRequired('应用')}
          >
            { appSource === 0 ? <Select
              placeholder="请选择应用"
              showSearch
              options={appList}
              disabled={rowRecord?.id}
            /> : <Input placeholder="请输入应用" disabled={rowRecord?.id}/>}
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
export default AddMockAppModel;
