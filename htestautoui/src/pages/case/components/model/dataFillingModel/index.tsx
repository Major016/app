import {Modal, Form, Select, Spin} from 'antd';
import React, {useState} from 'react';
import {DATA_FILLING_LIST, ENTITY_LIST} from "@/pages/case/constant";
import '../../../index.less'
import {isRequired} from "@/utils";

const DataFillingModel = (props: any) => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);

  const {isModalOpen, setIsModalOpen} = props;
  const [type, setType] = useState<any>(1);
  const handleOk = () => {
    setIsModalOpen(false);
  };

  const handleCancel = () => {
    form.resetFields();
    setIsModalOpen(false);
    setType(1);
  };

  const typeHandleChange = (e: any, option: any) => {
    if (option?.value) {
      setType(option?.value)
    }
  }

  return (
    <Modal
      className="addDataFillingModel"
      title="数据填充"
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
            label="填充方式"
            name="type"
            initialValue={1}
            className="formItemLabelStyle"
            rules={isRequired('填充方式')}
          >
            <Select
              onChange={(val, option) => {
                typeHandleChange(val, option);
              }}
              placeholder="请选择填充方式"
              optionFilterProp="children"
              options={DATA_FILLING_LIST}
            />
          </Form.Item>
          {type === 3 ? <Form.Item
            label="用例编号"
            name="number"
            className="formItemLabelStyle"
            rules={isRequired('用例编号')}
          >
            <Select
              placeholder="请选择用例编号"
              optionFilterProp="children"
              options={DATA_FILLING_LIST}
            />
          </Form.Item> : ''}
          {type !== 1 ?<Form.Item
            label="环境"
            name="env"
            className="formItemLabelStyle"
            rules={isRequired('环境')}
          >
            <Select
              placeholder="请选择环境"
              optionFilterProp="children"
              options={DATA_FILLING_LIST}
            />
          </Form.Item> : ''}
        </Form>
      </Spin>
    </Modal>
  )

}
export default DataFillingModel;
