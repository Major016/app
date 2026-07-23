/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模块-新增步驟
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-21 19:39:07
 */

import {Modal, Form, Spin, Input, message as Message, Row, Col, Select} from 'antd';
import React, {useState, useEffect} from 'react';
import '../../../config/components/model/index.less'
import {isRequired} from "@/utils";
import {ERRORTEXT} from "@/pages/task/constant";
import {addSectionStep, getStepDataById, parsePython, updateSectionStep} from "@/service/template";
import {TMPL_ASSERT_TYPE_ENUM, TMPL_STEP_TYPE_ENUM} from "@/pages/template/constant";
import {getListAllKeyword, getListKeyword} from "@/service";
import PythonCodeMirror from "@/pages/case/common/pythonCodeMirrorCommon";
import useDebounce from "@/hooks/useDebounce";
import ParamCommonTable from "@/pages/template/common/tableCommon/paramCommonTable";
import {CONF_ENTRY_STATUS_ENUM_LABEL} from "@/pages/config/constant";
import ParamMoveAndDelCommonTable from "@/pages/template/common/tableCommon/ParamMoveAndDelCommonTable";
import ParamOldCommonTable from "@/pages/template/common/tableCommon/paramOldCommonTable";

const AddTmplStepModelV2 = (props: any) => {
  const {isStepModalOpen, setIsStepModalOpen, getTabData, currentRecord, nodeSelectChanged, entityId} = props;
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);
  const [buttonLoading, setButtonLoading] = useState<boolean>(false);
  const [itemVisible, setItemVisible] = useState<number>(0);
  const [dataList, setDataList] = useState<any>([]);
  const [paramDataList, setParamDataList] = useState<any>([]);
  const [paramNewDataList, setParamNewDataList] = useState<any>([]);
  const [codeValue, setCodeValue] = useState<string>('');
  const [commonName, setCommonName] = useState<string>('');

  useEffect(() => {
    if (isStepModalOpen) {
      getListAll()
      console.log(entityId, "entityId====>")
    }
    if (currentRecord?.id) {
      buildFormValue(currentRecord);
    } else {
      resetFormValue()
    }
  }, [isStepModalOpen]);

  useEffect(() => {
    if (form.getFieldValue('type') === 2) {
      if (currentRecord?.codeDetail !== codeValue) {
        setButtonLoading(true);
      } else {
        setButtonLoading(false);
      }
    }
  }, [codeValue])

  const buildFormValue = (record: any) => {
    const formData = {
      name: record?.name,
      type: record?.type,
      keyword: record?.keywordId,
      status: record?.status,
      codeDetail: record?.codeDetail,
      assertType: record?.assertType,
    }
    setCodeValue(record?.codeDetail);
    setItemVisible(record?.type);
    setParamDataList(record?.stepFieldVOList);
    setParamNewDataList([]);
    form.setFieldsValue(formData);
  }

  const resetFormValue = () => {
    form?.resetFields();
    const formData = {
      type: 0,
      assertType: 0
    }
    setCodeValue('')
    setParamDataList([])
    setParamNewDataList([])
    setDataList([])
    setItemVisible(0);
    form.setFieldsValue(formData);
  }

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    try {
      const params = itemVisible === 2 ? {
        sectionId: currentRecord?.sectionId,
        name: form?.getFieldValue('name'),
        type: form?.getFieldValue('type'),
        status: form?.getFieldValue('status'),
        assertType: form?.getFieldValue('assertType'),
        codeDetail: codeValue,
        id: currentRecord?.id ? currentRecord?.id : undefined,
        relations: {
          oldFields: paramDataList?.map((item: any) => item?.name),
          newFields: paramNewDataList?.map((item: any) => item?.name)
        }
      } : {
        sectionId: currentRecord?.sectionId,
        name: form?.getFieldValue('name'),
        type: form?.getFieldValue('type'),
        keywordId: form.getFieldValue('keyword'),
        status: form?.getFieldValue('status'),
        assertType: form?.getFieldValue('assertType'),
        id: currentRecord?.id ? currentRecord?.id : undefined,
        codeDetail: codeValue,
        commonName: commonName,
        relations: {
          oldFields: paramDataList?.map((item: any) => item?.name),
          newFields: paramNewDataList?.map((item: any) => item?.name)
        }
      }
      const {code, message} = currentRecord?.id ? await updateSectionStep(params) : await addSectionStep(params);
      if (Number(code) === 10000) {
        Message.success('操作成功');
        await getTabData();
        console.log(params, 'params')
        if (params?.id) {
          // nodeSelectChanged({...params, stepFieldVOList: paramNewDataList.map((item: any) => {
          //   return {
          //     ...item,
          //     stepFieldId: item?.id,
          //     key: item?.id,
          //   }
          // })})
          getTmplStepDetail(params);
        }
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

  const getTmplStepDetail = async (params: any) => {
    const {code, message, data} = await getStepDataById({...params, stepId: params?.id});
    if (Number(code) === 10000) {
      console.log(data, 'data')
      nodeSelectChanged({...data})
    } else {
      Message.error(message || ERRORTEXT);
    }
  };

  const handleCancel = () => {
    form.resetFields();
    setIsStepModalOpen(false);
  };

  const getTitle = () => {
    if (currentRecord?.id) {
      return "编辑步骤"
    } else {
      return "添加步骤"
    }
  }

  const onChange = (newValue: number) => {
    setCodeValue('');
    form?.setFieldValue('keyword', '');
    form?.setFieldValue('codeDetail', '');
    setParamNewDataList([])
    setItemVisible(newValue);
    setButtonLoading(false);
    if (newValue === 0) {
      getListAll();
    }
  }

  const onValueChange = (value: any) => {
    const data = dataList?.find((item: any) => item?.id === value)
    console.log(data, 'data')
    setCodeValue(data?.codeDetail)
    setCommonName(data?.functionName);
    form?.setFieldValue('codeDetail', data?.codeDetail);
    setParamNewDataList(data?.confFieldList)
  }

  const pythonCodeChange = (value: string) => {
    setCodeValue(value);
    form?.setFieldValue('codeDetail', value);
  }

  const analysisPython = async () => {
    if (!codeValue) {
      return Message.warning("请输入自定义脚本")
    }
    setLoading(true);
    const res = await parsePython({codeDetail: codeValue});
    if (Number(res.code) === 10000) {
      setParamNewDataList(Array.isArray(res?.data) ? res?.data.map((item, index) => {
        return {
          ...item,
          stepFieldId: item?.name,
          key: item?.name,
          id: index + 1
        }
      }) : []);
      Message.info("解析成功！");
      setLoading(false);
      setButtonLoading(false);
    } else {
      setLoading(false);
      setButtonLoading(false);
      Message.error(res?.message || ERRORTEXT);
    }
  }

  const getListAll = useDebounce(async () => {
    const {type} = form.getFieldsValue();
    if (type === 0) {
      setLoading(true);
      try {
        const buildParam = {
          execEngine: entityId?.titleInfo?.execEngine,
          typeList: 0,
          statusList: 1,
        }
        const res = await getListAllKeyword();
        if (Number(res?.code) === 10000) {
          const {data} = res;
          setDataList(data.map((item: any) => {
            return {
              ...item,
              label: '关键字：' + item?.name + '；' + '功能：' + item?.functionName,
              value: item?.id,
              key: item?.name + item?.functionName + item?.engine + item?.id,
            }
          }))
          setLoading(false);
        } else {
          Message?.error(res?.message || '服务端错误，请稍后重试');
          setLoading(false);
        }
      } catch (error: any) {
        Message.error(error);
        setLoading(false);
      }
    } else if (type === 1) {
      setLoading(true);
      try {
        const res = await getListKeyword();
        if (Number(res?.code) === 10000) {
          const {data} = res;
          setDataList(data?.list)
          setLoading(false);
        } else {
          Message?.error(res?.message || '服务端错误，请稍后重试');
          setLoading(false);
        }
      } catch (error: any) {
        Message.error(error);
        setLoading(false);
      }
    }
  }, 800);

  return (
    <Modal
      className="addEntryModel"
      title={getTitle()}
      open={isStepModalOpen}
      width={'60%'}
      maskClosable={false}
      onOk={() => handleOk()}
      okButtonProps={{loading, disabled: loading || buttonLoading}}
      onCancel={() => handleCancel()}
      okText="确 认"
      cancelText="取 消"
    >
      <Spin spinning={loading}>
        <Form
          form={form}
        >
          <Row>
            <Col span={24}>
              <Form.Item
                label={'名' + '\xa0\xa0\xa0\xa0\xa0\xa0\xa0' + '称'}
                name="name"
                className="formItemLabelStyle"
                rules={isRequired('名 称')}
              >
                <Input/>
              </Form.Item>
            </Col>
          </Row>
          <Form.Item
            label='实现方式'
            name="type"
            className="formItemLabelStyle"
            initialValue={0}
            rules={isRequired('实现方式')}
          >
            <Select
              placeholder="请选择实现方式"
              options={TMPL_STEP_TYPE_ENUM}
              onChange={onChange}
            />
          </Form.Item>
          {itemVisible === 0 ? <Form.Item
            label={'关' + '\xa0\xa0' + '键' + '\xa0\xa0' + '字'}
            name="keyword"
            className="formItemLabelStyle"
            rules={isRequired('关键字')}
          >
            <Select
              placeholder={"请选择关键字！"}
              showSearch
              allowClear
              options={dataList}
              // onSearch={handleSearch}
              onChange={onValueChange}
              optionFilterProp="label"
            />
          </Form.Item> : ''}
          {itemVisible === 1 ? <Form.Item
            label={'函' + '\xa0\xa0\xa0\xa0\xa0\xa0\xa0\xa0' + '数'}
            name="keyword"
            className="formItemLabelStyle"
            rules={isRequired('函数')}
          >
            <Select
              placeholder={"请选择函数！"}
              showSearch
              allowClear
              options={dataList}
              // onSearch={handleSearch}
              onChange={onValueChange}
              optionFilterProp="label"
              fieldNames={{label: 'name', value: 'id'}}
            />
          </Form.Item> : ''}
          <Row>
            <Col span={24}>
              <Form.Item
                label="实现代码"
                name="codeDetail"
                className="formItemLabelStyle"
                rules={isRequired('实现代码')}
              >
                <PythonCodeMirror onChange={pythonCodeChange} codeValue={codeValue} codeDisable={itemVisible}
                                  analysisPython={analysisPython} clickVisible={!(itemVisible === 0)}/>
              </Form.Item>
            </Col>
          </Row>
          {currentRecord?.id ? <Row>
              <Col span={12}>
                <Form.Item
                  label={'原参数'}
                  name="outputParam"
                  className="formItemLabelStyle"
                >
                  <ParamOldCommonTable data={paramDataList} readOnly="true"/>
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item
                  label={'现参数'}
                  name="outputParam"
                  className="formItemLabelStyle"
                >
                  <ParamMoveAndDelCommonTable data={paramNewDataList} setData={setParamNewDataList} readOnly="false"/>
                </Form.Item>
              </Col>
            </Row> :
            <Row>
              <Col span={24}>
                <Form.Item
                  label={'参' + '\xa0\xa0\xa0\xa0\xa0\xa0\xa0' + '数'}
                  name="outputParam"
                  className="formItemLabelStyle"
                >
                  <ParamCommonTable data={paramNewDataList} readOnly="true"/>
                </Form.Item>
              </Col>
            </Row>
          }
          <Form.Item
            label={'类' + '\xa0\xa0\xa0\xa0\xa0\xa0\xa0' + '型'}
            name="assertType"
            className="formItemLabelStyle"
            rules={isRequired('类型')}
          >
            <Select
              placeholder="请选择类型"
              options={TMPL_ASSERT_TYPE_ENUM}
            />
          </Form.Item>
          {currentRecord?.id ? <Form.Item
            label={'状' + '\xa0\xa0\xa0\xa0\xa0\xa0\xa0' + '态'}
            name="status"
            className="formItemLabelStyle"
            initialValue={0}
            rules={isRequired('状态')}
          >
            <Select
              placeholder="请选择状态"
              options={CONF_ENTRY_STATUS_ENUM_LABEL}
            />
          </Form.Item> : ''}
        </Form>
      </Spin>
    </Modal>
  )

}
export default AddTmplStepModelV2;
