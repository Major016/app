/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例-选择机器执行用例
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-21 19:39:07
 */
import {Modal, Form, Spin, Select, message} from 'antd';
import React, {useState, useEffect} from 'react';
import '../../../config/components/model/index.less'
import {isRequired} from "@/utils";
import {CASE_NEW_BROWSER, TEST_AGENT_STATUS_OBJ} from "@/pages/case/constant";
import {listAllTestAgent} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";

const RunWebCaseModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, runWebCase} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);
  const [testAgentList, setTestAgentList] = useState<any>([]);

  useEffect(() => {
    if (isModalOpen) {
      testAgentListAll()
    }
  }, [isModalOpen])

  const testAgentListAll = async () => {
    setLoading(true);
    const res = await listAllTestAgent();
    if (Number(res.code) === 10000) {
      setTestAgentList(res?.data?.map((item: any) => ({
        label: item?.loginName + '-' + TEST_AGENT_STATUS_OBJ[item?.status],
        value: item?.ipAddress + '-' + item?.ipPort,
      })) || []);
      setLoading(false);
    } else {
      setLoading(false);
      message.error(res?.message || ERRORTEXT);
    }
  }

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    try {
      runWebCase(form.getFieldsValue())
      form.resetFields();
      setLoading(false);
    } catch (err) {
      setLoading(false);
    }
  };

  const handleCancel = () => {
    form.resetFields();
    setIsModalOpen(false);
  };

  return (
    <Modal
      className="addEntryModel"
      title="选择机器执行用例"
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
            label="机器列表"
            name="ipAddress"
            className="formItemLabelStyle"
            rules={isRequired('机器列表')}
          >
            <Select
              placeholder="请选择机器"
              options={testAgentList}
            />
          </Form.Item>
          {/*<Form.Item*/}
          {/*  label="浏览器模式"*/}
          {/*  name="browserMode"*/}
          {/*  className="formItemLabelStyle"*/}
          {/*  initialValue={'PRIVATE'}*/}
          {/*  rules={isRequired('请选择浏览器模式')}*/}
          {/*>*/}
          {/*  <Select*/}
          {/*    placeholder="请选择浏览器模式"*/}
          {/*    options={CASE_NEW_BROWSER}*/}
          {/*  />*/}
          {/*</Form.Item>*/}
        </Form>
      </Spin>
    </Modal>
  )

}
export default RunWebCaseModel;
