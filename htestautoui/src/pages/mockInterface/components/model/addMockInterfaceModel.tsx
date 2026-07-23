/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  Mock-新增/编辑接口
 * @Author: chenjincheng
 * @Date: 2025-04-02 21:39:07
 */

import {Modal, Form, Select, Spin, Input, message as Message} from 'antd';
import React, {useState, useEffect} from 'react';
import './index.less'
import {isRequired} from "@/utils";
import {APICOLOR, ERRORTEXT} from "@/pages/task/constant";
import {
  addMockInterface,
  editMockInterface,
  getListApi
} from "@/service";
import {INTERFACE_SOURCE} from "@/pages/mockInterface/constant";
import BeyondOmission from "@/pages/task/components/beyond-omission";
import {CASE_API_STATUS_OBJ} from "@/pages/case/constant";
import useDebounce from "@/hooks/useDebounce";

const AddMockInterfaceModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, getTableList, appName, applicationId, rowRecord} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);
  const [appSource, setAppSource] = useState<number>(0);
  const [entityList, setEntityList] = useState<any[]>([]);

  useEffect(() => {
    if (rowRecord?.id) {
      form?.setFieldsValue({...rowRecord});
      setAppSource(rowRecord?.source);
      rowRecord?.source === 0 ? getEntityList(rowRecord) : ''
    } else {
      form?.resetFields();
      setAppSource(0);
      getEntityList(null);
    }
  }, [rowRecord]);

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    const params = {
      ...form.getFieldsValue(),
      applicationId: rowRecord?.applicationId ? rowRecord?.applicationId : applicationId,
      appName: appName,
    };
    try {
      const {code, message} = rowRecord?.id ? await editMockInterface(params) : await addMockInterface(params);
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

  // 测试对象列表
  const getEntityList = async (params: any) => {
    try {
      const {data, code} = await getListApi({
        type: 1,
        app: appName,
        apiId: params?.entityId
      });
      if (Number(code) === 10000)
        setEntityList(
          data?.list?.map((item: any) => ({
            entityName: item?.entityName,
            entityId: item?.entityId,
            entityVersion: item?.entityVersion,
            apiMethod: item?.apiMethod,
            apiPath: item?.apiPath,
            apiStatus: item?.apiStatus,
            label: item?.entityName,
            value: item?.entityId,
          })),
        )
    } catch (error) {
    }
  };

  const handleSearch = useDebounce(async (newValue: string) => {
    try {
      const res = await getListApi({
        type: 1,
        app: appName,
        name: newValue,
        pageSize: 100,
      });
      if (Number(res?.code) === 10000) {
        const {data} = res;
        setEntityList(
          data?.list?.map((item: any) => ({
            entityName: item?.entityName,
            entityId: item?.entityId,
            entityVersion: item?.entityVersion,
            apiMethod: item?.apiMethod,
            apiPath: item?.apiPath,
            apiStatus: item?.apiStatus,
            label: item?.entityName,
            value: item?.entityId,
          })),
        )
      } else {
        Message?.error(res?.message || '服务端错误，请稍后重试');
      }
    } catch (error: any) {
      Message.error(error);
    }
  }, 800);

  const getTitle = () => {
    return rowRecord?.id ? "编辑接口" : "新增接口"
  }

  const changInterfaceSource = (val: number) => {
    form?.resetFields();
    form?.setFieldValue('source', val)
    setAppSource(val);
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
          labelCol={{span: 3}}
          wrapperCol={{span: 20}}
        >
          <Form.Item
            label="接口来源"
            name="source"
            className="formItemLabelStyle"
            initialValue={0}
            rules={isRequired('接口来源')}
          >
            <Select
              placeholder="请选择接口来源"
              options={INTERFACE_SOURCE}
              disabled={rowRecord?.id}
              onChange={(val) => changInterfaceSource(val)}
              fieldNames={{label: 'text', value: 'value'}}
            />
          </Form.Item>
          {appSource === 0 ? <Form.Item
              label="接口"
              name="entityId"
              className="formItemLabelStyle"
              rules={[{required: true, message: '请选择接口'}]}
              style={{display: 'inline-block', width: 'calc(100%)'}}
            >
              <Select
                loading={loading}
                showSearch
                optionLabelProp="label"
                placeholder="请选择接口，支持名称/路径模糊搜索"
                onChange={(val, option) =>
                  // @ts-ignore
                  // setEntityVersion(option?.key.split('#')[1])form?.setFieldValue('name', option?.key.split('#')[3])
                  form?.setFieldsValue({
                    // @ts-ignore
                    name: option?.key?.split('#')[3],
                    // @ts-ignore
                    method: option?.key?.split('#')[2],
                    // @ts-ignore
                    url: option?.label,
                  })
                }
                onSearch={handleSearch}
                filterOption={false}
              >
                {entityList?.length
                  ? entityList.map((item: any) => (
                    <Select.Option
                      label={item.apiPath}
                      key={`${item.entityId}#${item?.entityVersion}#${item?.apiMethod}#${item?.entityName}`}
                      value={`${item.entityId}`}
                    >
                      <div className="userName">
                        <BeyondOmission width={'100%'}>
                          {item?.apiPath}
                        </BeyondOmission>
                      </div>
                      <div className="itemStyle">
                        <p style={APICOLOR[item?.apiMethod]}>
                          {item?.apiMethod}
                        </p>
                        <p style={{backgroundColor: '#2be4f5'}}>
                          {CASE_API_STATUS_OBJ[item?.apiStatus]}
                        </p>
                        <div>
                          <BeyondOmission width={'100%'}>
                            {item?.entityName}
                          </BeyondOmission>
                        </div>
                      </div>
                    </Select.Option>
                  ))
                  : ''}
              </Select>
            </Form.Item>
            : ''}
          <Form.Item
            label="名称"
            name="name"
            className="formItemLabelStyle"
            rules={isRequired('接口名称')}
          >
            <Input placeholder="请输入接口名称"/>
          </Form.Item>
          <Form.Item
            label="方法"
            name="method"
            hidden={appSource === 0}
            className="formItemLabelStyle"
            rules={isRequired('接口方法')}
          >
            <Input placeholder="请输入接口METHOD"/>
          </Form.Item>
          <Form.Item
            label="路径"
            name="url"
            hidden={appSource === 0}
            className="formItemLabelStyle"
            rules={isRequired('接口路径URL')}
          >
            <Input placeholder="请输入接口URL"/>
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
export default AddMockInterfaceModel;
