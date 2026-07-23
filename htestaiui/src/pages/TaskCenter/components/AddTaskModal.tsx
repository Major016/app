/* eslint-disable no-template-curly-in-string */
/*
 * @Description: 任务中心-新增批量处理任务弹窗
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-11-17 10:00:00
 */

import { Modal, Form, Select, Input, InputNumber, message as Message, Spin, Tooltip } from 'antd';
import React, { useState, useRef, useEffect } from 'react';
import './AddTaskModal.less';
import {addTaskCenterItem, getNameByReqNo, getWikiTree} from '@/service/taskCenter';
import { getConfigByKey } from '@/service/common';
import {
  ERRORTEXT,
  ANALYSIS_TYPE_OPTIONS,
  TASK_TYPE_OPTIONS,
  DEFAULT_PROCESS_METHOD,
  DEFAULT_ANALYSIS_TYPE,
} from '../constant';
import { isRequired } from '@/utils';
import {parseConfigValue} from "@/pages/TaskCenter/utils";
import { QuestionCircleOutlined } from '@ant-design/icons';

const { Option } = Select;

interface AddTaskModalProps {
  isModalOpen: boolean;
  setIsModalOpen: (open: boolean) => void;
  getTableList: () => void;
  userList: any[];
  productList: any[];
}

const AddTaskModal: React.FC<AddTaskModalProps> = (props) => {
  const { isModalOpen, setIsModalOpen, getTableList, userList, productList } = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);
  const [wikiLoading, setWikiLoading] = useState<boolean>(false);
  const [textModelList, setTextModelList] = useState<any[]>([]);
  const [vlModelList, setVlModelList] = useState<any[]>([]);

  const handleOk = async () => {
    try {
      await form.validateFields();
      setLoading(true);
      const values = form.getFieldsValue();

      const params = {
        sourceKey: values.sourceKey,  // Wiki页面ID
        sourceName: values.sourceName,  // Wiki页面title名称
        title: values.title,
        reqNo: values.reqNo,  // REQ编号
        reqName: values.reqName,  // REQ名称
        productName: values.productName,  // 产品名称
        requester: values.requester,  // 需求提出人
        taskType: values.taskType,  // 任务类型（单选）
        textModel: values.textModel,
        vlModel: values.vlModel,  // 视觉语言模型
        analysisType: values.analysisType,  // 数字类型：1-全文|2-切片
        processMode: DEFAULT_PROCESS_METHOD,
        isCache: values.isCache ?? 1,
      };

      const { code, message } = await addTaskCenterItem(params);
      if (Number(code) === 200) {
        Message.success('新增成功');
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

  const wikiIdTimerRef = useRef<NodeJS.Timeout | null>(null);
  const reqNoTimerRef = useRef<NodeJS.Timeout | null>(null);

  // 组件卸载时清理定时器
  useEffect(() => {
    return () => {
      if (wikiIdTimerRef.current) {
        clearTimeout(wikiIdTimerRef.current);
      }
      if (reqNoTimerRef.current) {
        clearTimeout(reqNoTimerRef.current);
      }
    };
  }, []);

  // 获取模型列表
  useEffect(() => {
    const fetchModelLists = async () => {
      try {
        // 获取文字处理模型列表
        const textModelResponse: any = await getConfigByKey('text_model');
        if (textModelResponse?.code === 10000 && textModelResponse?.data?.configValue) {
          const parsedList = parseConfigValue(textModelResponse.data.configValue);
          if (Array.isArray(parsedList) && parsedList.length > 0) {
            setTextModelList(parsedList);
          }
        }

        // 获取视觉语言模型列表
        const vlModelResponse: any = await getConfigByKey('vl_model');
        if (vlModelResponse?.code === 10000 && vlModelResponse?.data?.configValue) {
          const parsedList = parseConfigValue(vlModelResponse.data.configValue);
          if (Array.isArray(parsedList) && parsedList.length > 0) {
            setVlModelList(parsedList);
          }
        }
      } catch (error: any) {
        console.error('获取模型列表失败:', error);
      }
    };

    if (isModalOpen) {
      fetchModelLists();
    }
  }, [isModalOpen]);

  const handleWikiIdChange = async (value: number | null) => {
    if (wikiIdTimerRef.current) {
      clearTimeout(wikiIdTimerRef.current);
    }
    wikiIdTimerRef.current = setTimeout(async () => {
      if (!value) {
        form.setFieldsValue({ sourceName: '' });
        return;
      }
      try {
        setWikiLoading(true);
        const response: any = await getWikiTree(String(value));
        if (response?.code === 10000 && response?.data?.title) {
          form.setFieldsValue({ sourceName: response.data.title });
        } else {
          form.setFieldsValue({ sourceName: '' });
        }
      } catch (error: any) {
        form.setFieldsValue({ sourceName: '' });
        const errorMsg = error?.developerMessage || error?.message || '获取WIKI信息失败，请稍后重试';
        Message.error(errorMsg);
      } finally {
        setWikiLoading(false);
      }
    }, 1000);
  };

  const handleReqNoChange = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const reqNo = e.target.value?.trim();

    if (reqNoTimerRef.current) {
      clearTimeout(reqNoTimerRef.current);
    }

    if (!reqNo) {
      form.setFieldsValue({ reqName: '' });
      return;
    }

    reqNoTimerRef.current = setTimeout(async () => {
      try {
        setWikiLoading(true);
        const response: any = await getNameByReqNo(reqNo);

        // 正常返回：有title字段
        if (response?.code === 10000 && response?.data) {
          form.setFieldsValue({ reqName: response.data });
        } else {
          // 异常返回：有code字段
          form.setFieldsValue({ reqName: '' });
        }
      } catch (error: any) {
        form.setFieldsValue({ reqName: '' });
        const errorMsg = error?.developerMessage || error?.message || '获取REQ信息失败，请稍后重试';
        Message.error(errorMsg);
      } finally {
        setWikiLoading(false);
      }
    }, 1000);
  };

  return (
    <Modal
      className="addTaskModal"
      title="新增批量处理任务"
      open={isModalOpen}
      width={'50%'}
      maskClosable={false}
      onOk={() => handleOk()}
      okButtonProps={{ loading, disabled: loading }}
      onCancel={() => handleCancel()}
      okText="确 认"
      cancelText="取 消"
    >
      <Spin spinning={loading || wikiLoading}>
        <Form
          form={form}
          labelCol={{ span: 4}}
          wrapperCol={{ span: 18 }}
        >
          <Form.Item
            label="WIKI ID"
            name="sourceKey"
            className="formItemLabelStyle"
            rules={isRequired('WIKI ID')}
          >
            <InputNumber
              placeholder="请输入WIKI ID"
              style={{ width: '100%' }}
              controls={false}
              onChange={handleWikiIdChange}
            />
          </Form.Item>

          <Form.Item
            label="WIKI标题"
            name="sourceName"
            className="formItemLabelStyle"
            rules={isRequired('WIKI标题')}
          >
            <Input placeholder="WIKI页面名称" disabled />
          </Form.Item>

          <Form.Item
            label="标题"
            name="title"
            className="formItemLabelStyle"
            rules={isRequired('标题')}
          >
            <Input placeholder="请输入标题" />
          </Form.Item>

          <Form.Item
            label="REQ编号"
            name="reqNo"
            className="formItemLabelStyle"
          >
            <Input
              placeholder="请输入REQ编号"
              style={{ width: '100%' }}
              onChange={handleReqNoChange}
            />
          </Form.Item>

          <Form.Item
            label="REQ名称"
            name="reqName"
            className="formItemLabelStyle"
          >
            <Input placeholder="请输入REQ名称" disabled />
          </Form.Item>

          <Form.Item
            label="产品"
            name="productName"
            className="formItemLabelStyle"
            rules={isRequired('产品')}
          >
            <Select placeholder="请选择产品" allowClear showSearch>
              {productList.map((item: any) => (
                <Option key={item?.id || item?.productId || item} value={item?.productName || item?.name || item}>
                  {item?.productName || item?.name || item}
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            label="需求提交人"
            name="requester"
            className="formItemLabelStyle"
            rules={isRequired('需求提交人')}
          >
            <Select
              placeholder="请选择需求提交人"
              allowClear
              showSearch
              options={userList}
              optionFilterProp="owner"
              fieldNames={{label: 'owner', value: 'owner'}}
            />
          </Form.Item>

          <Form.Item
            label="任务类型"
            name="taskType"
            className="formItemLabelStyle"
            rules={isRequired('任务类型')}
          >
            <Select
              mode="multiple"
              placeholder="请选择任务类型"
              allowClear
            >
              {TASK_TYPE_OPTIONS.map((item) => (
                <Option key={item.value} value={item.value}>
                  {item.label}
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            label="文字处理模型"
            name="textModel"
            className="formItemLabelStyle"
            rules={isRequired('文字处理模型')}
          >
            <Select placeholder="请选择文字处理模型" allowClear>
              {textModelList.map((item) => (
                <Option key={item.value} value={item.value}>
                  {item.label}
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            label="视觉语言模型"
            name="vlModel"
            className="formItemLabelStyle"
            rules={isRequired('视觉语言模型')}
          >
            <Select placeholder="请选择视觉语言模型" allowClear>
              {vlModelList.map((item) => (
                <Option key={item.value} value={item.value}>
                  {item.label}
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            label="分析方式"
            name="analysisType"
            className="formItemLabelStyle"
            initialValue={DEFAULT_ANALYSIS_TYPE}
            rules={isRequired('分析方式')}
          >
            <Select placeholder="请选择分析方式" allowClear>
              {ANALYSIS_TYPE_OPTIONS.map((item) => (
                <Option key={item.value} value={item.value}>
                  {item.label}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item
            label={(
              <span>
                缓存
                <Tooltip
                  title={
                    <>
                      使用：当 需求文档内容未发生变化 时，系统会自动复用上一次分析生成的中间数据，加快分析速度、减少重复计算。
                      <br />
                      不使用：不使用缓存，将重新进行完整分析。适用于 文档内容有较大调整 或需要强制重新生成分析结果的场景
                    </>
                  }
                >
                  <QuestionCircleOutlined style={{ marginLeft: 4 }} />
                </Tooltip>
              </span>
            )}
            name="isCache"
            className="formItemLabelStyle"
            initialValue={1}
          >
            <Select placeholder="请选择是否使用缓存">
              <Option value={1}>使用</Option>
              <Option value={0}>不使用</Option>
            </Select>
          </Form.Item>
        </Form>
      </Spin>
    </Modal>
  );
};

export default AddTaskModal;

