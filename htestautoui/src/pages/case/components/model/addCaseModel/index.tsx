/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-子用例执列表-新增子用例
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-14 11:39:07
 */
import '../../../index.less'
import React, {useState, useEffect, useCallback} from 'react';
import {Modal, Spin, Form, message, Select, Input} from 'antd';
import useDebounce from '@/hooks/useDebounce';

import { ScopedContext } from '@dataseed/amis';
import {AddCaseModalProps} from "@/pages/case/type";
import {CASE_API_STATUS_OBJ, CASE_ENTITY_TYPE_PLA_OBJ, CASE_NEW_BROWSER, ENTITY_LIST} from "@/pages/case/constant";
import {isRequired} from "@/utils";
import {addSubCase, getListAllEntry, getListApp, getListEntity} from "@/service";
import BeyondOmission from '@/pages/task/components/beyond-omission';
import {APICOLOR} from "@/pages/task/constant";

export default ({
                  open,
                  setOpen,
                  caseId
                }: AddCaseModalProps) => {

  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);

  const [entityTypePla, setEntityTypePla] = useState<any>('API');
  const [appList, setAppList] = useState<any[]>([]);
  const [entryList, setEntryList] = useState<any[]>([]);
  const [entityList, setEntityList] = useState<any[]>([]);
  const [entityVersion, setEntityVersion] = useState<any>(null);

  const initRequest = useCallback(() => {
    getAppList();
    getEntryList();
    handleSearch();
  }, []);

  // 初始化请求
  useEffect(() => {
    initRequest();
  }, [initRequest]);


  // 应用列表
  const getAppList = async () => {
    if (open) {
      try {
        const {data, code} = await getListApp();
        if (Number(code) === 10000)
          setAppList(
            data?.map((item: any) => ({
              label: item,
              value: item,
            })),
          );
      } catch (error) {
      }
    }
  };

  // 请求入口列表
  const getEntryList = async () => {
    if (open) {
      try {
        const {data, code} = await getListAllEntry({type: form.getFieldValue('entityType')});
        if (Number(code) === 10000)
          setEntryList(
            data?.map((item: any) => ({
              entryName: item?.name,
              entryId: item?.id,
            })),
          );
      } catch (error) {
      }
    }
  };

  // 测试对象列表
  const getEntityList = async () => {
    const {entityApp, entityType} = form.getFieldsValue();
    if (entityApp && entityType) {
      try {
        const {data, code} = await getListEntity({
          type: entityType,
          app: entityApp,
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
    }
  };

  // 提交
  const submit = async () => {
    await form.validateFields();
    setLoading(true);
    const params = {
      ...form.getFieldsValue(),
      entityVersion: entityVersion,
      id: caseId
    };
    try {
      const {code} = await addSubCase(params);
      if (Number(code) === 10000) {
        message.success('新增成功');
        const scopedContext: any = ScopedContext;
        scopedContext?._currentValue
          ?.getComponentById('sub_case_list_service')
          ?.reload?.();
        await cancelModal();
      }
    } catch (err) {
      setLoading(false);
    }
    setLoading(false);
  };

  const handleSearch = useDebounce(async (newValue: string) => {

    const {entityApp, entityType} = form.getFieldsValue();

    if (entityApp && newValue) {
      try {
        const res = await getListEntity({
          type: entityType,
          app: entityApp,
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
          message?.error(res?.message || '服务端错误，请稍后重试');
        }
      } catch (error: any) {
        message.error(error);
      }
    }
  }, 800);

  const cancelModal = async () => {
    form.resetFields();
    setEntityVersion('');
    setEntryList([]);
    setEntityList([]);
    setAppList([]);
    setOpen(false);
  }

  const entityTypeHandleChange = () => {
    const entityTypePla = CASE_ENTITY_TYPE_PLA_OBJ[form.getFieldValue('entityType')]
    setEntityTypePla(entityTypePla);
    form.setFieldValue('entryId', '')
    form.setFieldValue('entityId', '')
    form.setFieldValue('entityApp', '')
    form.setFieldValue('browserMode', 'PRIVATE')
    setEntityVersion('')
    setEntityList([]);
    getEntryList();
    getEntityList();
  }

  const entityAppHandleChange = () => {
    form.setFieldValue('entityId', '')
    setEntityVersion('')
    getEntityList();
  }

  const entityIdHandleChange = (e: any, option: any) => {
    if (option?.key) {
      form.setFieldValue('entityId', option?.key?.split('#')?.[0])
      setEntityVersion(option?.key?.split('#')?.[1])
    }
  }

  const setColor = (searchVal: string, str: string) => {
    console.log(searchVal, "searchVal")
    console.log(str, "strstr")
    if (searchVal === undefined || searchVal === null) return str;
    if (searchVal === '') return str;
    // FIXME: 搜索包含大小写
    const searchVal_low = String(searchVal)?.toLocaleLowerCase?.() || '';
    const str_low = String(str)?.toLocaleLowerCase?.() || '';
    const index = str_low.indexOf(searchVal_low);
    const newStr0 = str.substring(0, index);
    const newSearchVal = str.substring(index, index + searchVal.length);
    const newStr1 = str.substring(index + searchVal.length, str.length);

    return (
      <div>
        {newStr0 || ''}
        <span style={{ color: '#5e8ddd' }}>
          {str_low?.includes(searchVal_low) && newSearchVal}
        </span>
        {newStr1 || ''}
      </div>
    );
  };

  // const getVersion = (value: any) => {
  //   console.log(value, 'value')
  // };


  return (
    <Modal
      className="addCaseModel"
      title="新增流程子用例"
      open={open}
      width={'70%'}
      maskClosable={false}
      onOk={() => submit()}
      okButtonProps={{loading, disabled: loading}}
      onCancel={() => cancelModal()}
      okText="确 认"
      cancelText="取 消"
    >
      <Spin spinning={loading}>
        <Form
          form={form}
          labelCol={{span: 3}}
          wrapperCol={{span: 21}}
        >
          <Form.Item
            name="name"
            label="用例名称"
            rules={isRequired('用例名称')}
            style={{display: 'inline-block', width: 'calc(100% - 8px)'}}
          >
            <Input placeholder="请输入用例名称" maxLength={120}/>
          </Form.Item>

          <Form.Item label="测试对象" required style={{marginBottom: 0}}>
            <Form.Item
              name="entityType"
              initialValue={1}
              style={{display: 'inline-block', width: 'calc(20%)', margin: '0 8px'}}
            >
              <Select
                onChange={entityTypeHandleChange}
                options={ENTITY_LIST}
              />
            </Form.Item>

            <Form.Item
              name="entityApp"
              rules={[{required: true, message: '请选择应用'}]}
              style={{display: 'inline-block', width: 'calc(20%)', margin: '0 8px'}}
            >
              <Select
                placeholder="请选择应用"
                showSearch
                allowClear
                onChange={entityAppHandleChange}
                options={appList}
              />
            </Form.Item>

            {entityTypePla === 'API' ? <Form.Item
              name="entityId"
              rules={[{ required: true, message: '请选择API路径' }]}
              style={{display: 'inline-block', width: 'calc(50%)'}}
            >
              <Select
                loading={loading}
                showSearch
                optionLabelProp="label"
                placeholder="选择API路径"
                onChange={(val, option) =>
                  // @ts-ignore
                  setEntityVersion(option?.key.split('#')[1])
                }
                onSelect={(v, e) => {
                  // setEntityVersion(e?.key.split('#')[1])
                }}
                onSearch={handleSearch}
                filterOption={false}
              >
                {entityList?.length
                  ? entityList.map((item: any) => (
                    <Select.Option
                      label={item.apiPath}
                      key={`${item.entityId}#${item?.entityVersion}`}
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
                        <p style={{backgroundColor: '#93f52b'}}>
                          {item?.entityVersion}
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
            </Form.Item> :
              <Form.Item
                name="entityId"
                rules={[{ required: true, message: '请选择WEB模版' }]}
                style={{display: 'inline-block', width: 'calc(50%)'}}
              >
                  <Select
                    placeholder="请选择模板"
                    options={entityList}
                    showSearch
                    onSearch={handleSearch}
                    onChange={(val, option) =>
                      // @ts-ignore
                      setEntityVersion(option?.entityVersion)
                    }
                    filterOption={false}
                    // fieldNames={{label: 'entityName', value: 'entityId'}}
                  />
              </Form.Item>
            }

          </Form.Item>

          {entityTypePla === 'WEB' && <Form.Item
            name="browserMode"
            label="浏览器模式"
            initialValue={'PRIVATE'}
            rules={[{required: true, message: '请选择浏览器模式'}]}
            style={{display: 'inline-block', width: 'calc(100% - 8px)'}}
          >
            <Select
              placeholder="请选择浏览器模式"
              showSearch
              allowClear
              options={CASE_NEW_BROWSER}
            />
          </Form.Item>}

          {entityTypePla === 'API' && <Form.Item
            name="entryId"
            label="执行入口"
            rules={[{required: true, message: '请选择执行入口'}]}
            style={{display: 'inline-block', width: 'calc(100% - 8px)'}}
          >
            <Select
              placeholder="请选择执行入口"
              showSearch
              allowClear
              options={entryList}
              optionFilterProp="entryName"
              fieldNames={{
                label: 'entryName',
                value: 'entryId',
              }}
            />
          </Form.Item>}

          <Form.Item
            name="description"
            label="描述"
            style={{display: 'inline-block', width: 'calc(100% - 8px)'}}
          >
            <Input.TextArea
              maxLength={200}
            />
          </Form.Item>
        </Form>
      </Spin>
    </Modal>
  )
}
