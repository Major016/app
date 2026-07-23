/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  Mock-新增/编辑场景
 * @Author: chenjincheng
 * @Date: 2025-04-02 21:39:07
 */

import {Modal, Form, Select, Spin, Input, message as Message, InputNumber} from 'antd';
import React, {useState, useEffect} from 'react';
import './index.less'
import {isRequired} from "@/utils";
import {ERRORTEXT} from "@/pages/task/constant";
import {addMockScene, editMockScene,
} from "@/service";
import {SCENE_IS_TIMEOUT, SCENE_SOURCE, SCENE_SOURCE_KEY} from "@/pages/mockScene/constant";
import IconComponent from "@/components/IconComponent";

const AddMockSceneModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, getTableList, interfaceId, rowRecord} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);

  useEffect(() => {
    if (rowRecord?.id) {
      form?.setFieldsValue({...rowRecord});
    } else {
      form?.resetFields();
    }
  }, [rowRecord]);

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    const params = {
      ...form.getFieldsValue(),
      interfaceId: interfaceId,
    };
    try {
      const {code, message} = rowRecord?.id ? await editMockScene(params) : await addMockScene(params);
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
    return rowRecord?.id ? "编辑场景" : "新增场景"
  }

  const changeSceneIsTimeout = (val: number) => {
    form?.setFieldValue('isTimeout', val)
    form?.setFieldValue('timeout', null)
  }

  // @ts-ignore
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
          labelCol={{span: 5}}
          wrapperCol={{span: 18}}
        >
          <Form.Item
            label={
              // @ts-ignore
              <div style={{ display: 'flex', align: 'center' }}>
                <span>来源</span>
                <IconComponent
                  content="自定义：应答报文手动添加生成。  API平台：应答报文的定义来源于API平台"
                  isTooltip
                  style={{ marginTop: 1 }}
                />
              </div>
            }
            name="source"
            className="formItemLabelStyle"
            initialValue={1}
            rules={isRequired('来源')}
          >
            <Select
              placeholder="请选择来源"
              options={SCENE_SOURCE}
              fieldNames={{label: 'text', value: 'value'}}
            />
          </Form.Item>
          <Form.Item
            label="使用场景"
            name="scene"
            className="formItemLabelStyle"
            rules={isRequired('使用场景')}
          >
            <Input placeholder="请输入使用场景"/>
          </Form.Item>
          {/*<Form.Item*/}
          {/*  label="优先级"*/}
          {/*  name="priority"*/}
          {/*  className="formItemLabelStyle"*/}
          {/*  rules={isRequired('优先级')}*/}
          {/*>*/}
          {/*  <InputNumber placeholder="请输入优先级" min={1} style={{ width: '100%' }}/>*/}
          {/*</Form.Item>*/}
          <Form.Item
            label="状态码"
            name="statusCode"
            className="formItemLabelStyle"
            rules={isRequired('状态码')}
            initialValue={200}
          >
            <InputNumber placeholder="请输入状态码" min={1} style={{ width: '100%' }}/>
          </Form.Item>
          <Form.Item
            label="是否超时"
            name="isTimeout"
            className="formItemLabelStyle"
            initialValue={0}
            rules={isRequired('是否超时')}
          >
            <Select
              placeholder="请选择是否超时"
              options={SCENE_IS_TIMEOUT}
              onChange={(val) => changeSceneIsTimeout(val)}
            />
          </Form.Item>
          <Form.Item
            label="等待时间(s)"
            name="timeout"
            className="formItemLabelStyle"
            initialValue={0}
            rules={isRequired('等待时间')}
          >
            <InputNumber placeholder="请输入等待时间" min={0} style={{ width: '100%' }}/>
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
export default AddMockSceneModel;
