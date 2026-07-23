import React, {useEffect, useState} from 'react';
import {Form, Input, Modal, Select, Spin, message as Message} from 'antd';
import {ERRORTEXT, RULE_PRIORITY_ENUM, RULE_TYPE_ENUM} from '@/pages/aiassistant/constant';
import {updateGenerateRuleById} from '@/service/aiassistant';
import '../../index.less';

interface Props {
  isModalOpen: boolean;
  setIsModalOpen: (v: boolean) => void;
  appName?: string;
  applicationId?: number | string;
  rowRecord: any;
  getTableList: () => void;
}

const EditRuleModal = (props: Props) => {
  const { isModalOpen, setIsModalOpen, rowRecord, getTableList } = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (rowRecord && (rowRecord as any)?.id) {
      form.setFieldsValue({
        id: (rowRecord as any)?.id,
        ruleDesc: (rowRecord as any)?.ruleDesc,
        ruleType: (rowRecord as any)?.ruleType,
        rulePriority: (rowRecord as any)?.rulePriority,
      });
    } else {
      form.resetFields();
    }
  }, [rowRecord]);

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    const values = form.getFieldsValue();
    const params = {
      id: values.id,
      ruleDesc: values.ruleDesc,
      ruleType: values.ruleType,
      rulePriority: values.rulePriority,
    };
    try {
      const { code, message } = await updateGenerateRuleById(params);
      if (Number(code) === 200) {
        Message.success('操作成功');
        await getTableList();
        setLoading(false);
        handleCancel();
      } else {
        Message.error(message || ERRORTEXT);
        setLoading(false);
      }
    } catch (e) {
      setLoading(false);
    }
  };

  const handleCancel = () => {
    setIsModalOpen(false);
  };

  return (
    <Modal
      className="editRuleModal"
      title={'编辑规则'}
      open={isModalOpen}
      width={'40%'}
      maskClosable={false}
      onOk={handleOk}
      okButtonProps={{ loading, disabled: loading }}
      onCancel={handleCancel}
      okText="确 认"
      cancelText="取 消"
    >
      <Spin spinning={loading}>
        <Form form={form} labelCol={{ span: 4 }} wrapperCol={{ span: 19 }}>
          <Form.Item label="规则描述" name="ruleDesc" rules={[{ required: true, message: '请输入规则描述' }]}>
            <Input.TextArea placeholder="请输入规则描述" autoSize={{ minRows: 3 }} />
          </Form.Item>
          <Form.Item label="规则类型" name="ruleType" rules={[{ required: true, message: '请选择规则类型' }]}>
            <Select placeholder="请选择规则类型" options={RULE_TYPE_ENUM} fieldNames={{ label: 'text', value: 'value' }} />
          </Form.Item>
          <Form.Item label="优先级" name="rulePriority" rules={[{ required: true, message: '请选择优先级' }]}>
            <Select placeholder="请选择优先级" options={RULE_PRIORITY_ENUM} fieldNames={{ label: 'text', value: 'value' }} />
          </Form.Item>
          <Form.Item label="id" name="id" hidden>
            <Input />
          </Form.Item>
        </Form>
      </Spin>
    </Modal>
  );
};

export default EditRuleModal;


