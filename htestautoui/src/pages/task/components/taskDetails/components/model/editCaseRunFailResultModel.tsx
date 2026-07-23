/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例执行-失败原因维护-Model
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-11-30 11:39:07
 */
import '../../../../../config/components/model/index.less'
import {Modal, Form, Select, Spin, message as Message, Input} from 'antd';
import React, {useState} from 'react';
import {isRequired} from "@/utils";
import {
  ERRORTEXT,
  TASK_CASE_RUN_FAIL_TYPE_ENUM
} from "@/pages/task/constant";
import {taskCaseEditFailResult} from "@/service";

const EditCaseRunFailResultModel = (props: any) => {
  const {isEditModalOpen, setIsEditModalOpen, getTableList, taskId, runIds, runAll, setSelectedRowKeys} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    const params = {
      ...form.getFieldsValue(),
      ids: runIds,
    };
    try {
      const {code, message} =  await taskCaseEditFailResult(params);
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
    setSelectedRowKeys([]);
    setIsEditModalOpen(false);
  };

  const getTitle = () => {
    return "失败原因分析"
  }

  return (
    <Modal
      className="addEntryModel"
      title={getTitle()}
      open={isEditModalOpen}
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
            label="失败原因"
            name="failType"
            className="formItemLabelStyle"
            rules={isRequired('失败原因')}
          >
            <Select
              placeholder="请选择失败原因"
              options={TASK_CASE_RUN_FAIL_TYPE_ENUM}
            />
          </Form.Item>
          <Form.Item
            label="描述"
            name="failResult"
            className="formItemLabelStyle"
            rules={isRequired('描述')}
          >
            <Input.TextArea rows={4}
                      placeholder="开发代码缺陷【需要关联一个缺陷ID】&#10;环境问题 【需要备注：一般可以重跑，当天不能重跑备注原因】&#10;制品问题
                      【需要备注：一般可以重新部署后重跑，当天不能重跑备注原因】&#10;用例需要更新【需要维护用例脚本，建议用例更新前先从执行集去掉不影响整体通过率】"
                      maxLength={256} />
          </Form.Item>
        </Form>
      </Spin>
    </Modal>
  )

}
export default EditCaseRunFailResultModel;
