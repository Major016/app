/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模块-复制片段
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-21 19:39:07
 */
import {Modal, Form, Spin, Select, message as Message} from 'antd';
import React, {useState} from 'react';
import '../../../config/components/model/index.less'
import {isRequired} from "@/utils";
import {ERRORTEXT} from "@/pages/task/constant";
import {addTmplSection, getListTmplEntity, getTmplAllSection} from "@/service/template";
import useDebounce from "@/hooks/useDebounce";

const CopyTmplSectionModel = (props: any) => {
  const {isCopyModalOpen, setIsCopyModalOpen, entityId, getTabData} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);
  const [tmplData, setTmplData] = useState<any>([]);
  const [sectionData, setSectionData] = useState<any>([]);

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    try {
      const params = {
        entityId: entityId?.templateId,
        type: 2, //复制2,
        copySectionId: form.getFieldValue('copySectionId')
      };
      const {code, message} = await addTmplSection(params);
      if (Number(code) === 10000) {
        Message.success('操作成功');
        await getTabData();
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
    setIsCopyModalOpen(false);
  };

  const getTitle = () => {
    return '复制片段';
  }

  const getSectionByTmpl = useDebounce(async (newValue: string) => {
    try {
      setLoading(true);
      const res = await getTmplAllSection({templateId: newValue});
      if (Number(res?.code) === 10000) {
        const {data} = res;
        setSectionData(
          data?.testSectionVOList?.map((item: any) => ({
            label: item?.name,
            value: item?.id
          })),)
        setLoading(false);
      } else {
        Message?.error(res?.message || '服务端错误，请稍后重试');
        setLoading(false);
      }
    } catch (error: any) {
      Message.error(error);
      setLoading(false);
    }
  }, 800);

  const handleSearch = useDebounce(async (newValue: string) => {
    try {
      const res = await getListTmplEntity({name: newValue});
      if (Number(res?.code) === 10000) {
        const {data} = res;
        setTmplData(
          data?.list?.map((item: any) => ({
            label: item?.name,
            value: item?.id
          })),
        );
      } else {
        Message?.error(res?.message || '服务端错误，请稍后重试');
      }
    } catch (error: any) {
      Message.error(error);
    }
  }, 800);

  return (
    <Modal
      className="addEntryModel"
      title={getTitle()}
      open={isCopyModalOpen}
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
            label="模板"
            name="name"
            className="formItemLabelStyle"
            rules={isRequired('模板')}
          >
            <Select
              placeholder="请选择模板"
              options={tmplData}
              showSearch
              onSearch={handleSearch}
              onChange={getSectionByTmpl}
              optionFilterProp="label"
            />
          </Form.Item>
          <Form.Item
            label="片段"
            name="copySectionId"
            className="formItemLabelStyle"
            rules={isRequired('片段')}
          >
            <Select
              placeholder="请选择片段"
              options={sectionData}
              optionFilterProp="label"
            />
          </Form.Item>
        </Form>
      </Spin>
    </Modal>
  )

}
export default CopyTmplSectionModel;
