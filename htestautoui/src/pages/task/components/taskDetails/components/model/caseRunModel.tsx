/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例执行-Model
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-30 11:39:07
 */
import '../../../../../config/components/model/index.less'
import {Modal, Form, Select, Spin, message as Message, Alert} from 'antd';
import React, {useState} from 'react';
import {isRequired} from "@/utils";
import {ERRORTEXT, TASK_CASE_RUN_MODE_ENUM, TASK_CASE_RUN_TYPE_ENUM} from "@/pages/task/constant";
import {taskCaseRunAntd} from "@/service";
import Marquee from 'react-fast-marquee';

const CaseRunModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, getTableList, taskId, runIds, runAll, setSelectedRowKeys} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    const params = {
      ...form.getFieldsValue(),
      taskId: taskId,
      runIds: runAll ? undefined : runIds,
      all: runAll,
    };
    try {
      const {code, message} =  await taskCaseRunAntd(params);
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
    setIsModalOpen(false);
  };

  const getTitle = () => {
    return "执行选项"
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
          <Alert
            banner
            type="info"
            style={{marginBottom: '2px', marginLeft: '17%'}}
            message={
              <Marquee pauseOnHover gradient={false}>
                并行（并发执行选择的单用例/流程用例）；串行（顺序执行选择的单用例/流程用例）；
              </Marquee>
            }
          />
          <Form.Item
            label="执行模式"
            name="runMode"
            className="formItemLabelStyle"
            initialValue={1}
            rules={isRequired('执行模式')}
          >
            <Select
              placeholder="请选择执行模式"
              options={TASK_CASE_RUN_MODE_ENUM}
            />
          </Form.Item>
          <Alert
            banner
            type="info"
            style={{marginBottom: '2px', marginLeft: '17%'}}
            message={
              <Marquee pauseOnHover gradient={false}>
                重新执行（重新创建轮次并从首个子用例开始执行）；断点续跑（从“失败、未执行”的子用例继续执行）；
              </Marquee>
            }
          />
          <Form.Item
            label="流程用例"
            name="flowCaseMode"
            className="formItemLabelStyle"
            initialValue={1}
            rules={isRequired('流程用例')}
          >
            <Select
              placeholder="请选择流程用例"
              options={TASK_CASE_RUN_TYPE_ENUM}
            />
          </Form.Item>
        </Form>
      </Spin>
    </Modal>
  )

}
export default CaseRunModel;
