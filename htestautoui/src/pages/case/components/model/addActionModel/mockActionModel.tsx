import React, {useEffect, useState} from "react";
import {Modal, Form, Input, Select, Button, Spin, message as Message, Divider, Checkbox, Switch} from "antd";
import {addCaseAction, getListMockScene, updateCaseAction} from "@/service";
import './mockActionModel.less';
import {ERRORTEXT} from "@/pages/mockScene/constant";
import BeyondOmission from "@/pages/task/components/beyond-omission";
import {APICOLOR} from "@/pages/task/constant";
import {CASE_API_STATUS_OBJ} from "@/pages/case/constant";
import sceneList from "@/pages/mockScene/components/sceneList";

const MockActionModel = (props: any) => {
  const {
    actionMockOpen,
    setActionMockOpen,
    caseId,
    currentRecord,
    readOnly,
    clickCategory,
    getPreTableData,
    getAfterTableData,
    reqData
  } = props;

  const [loading, setLoading] = useState(false);
  const [form] = Form.useForm();
  const [sceneOptions, setSceneOptions] = useState<any[]>([]);

  // 防抖定时器
  let sceneListTimeout: any = null;

  useEffect(() => {
    if (actionMockOpen && !currentRecord?.id) {
      getSceneList({})
    }
    if (currentRecord?.id) {
      buildFormValue(currentRecord);
    } else {
      resetFormValue()
    }
  }, [actionMockOpen]);

  const buildFormValue = (record: any) => {
    const formData = {
      ...record,
    };
    form.setFieldsValue(formData);
    getSceneList({ids: [record?.content]})
  }

  const resetFormValue = () => {
    form?.resetFields();
    const formData = {
      executeTime: 1,
    }

    form.setFieldsValue(formData);
  }

  const getSceneList = (params: any) => {
    if (sceneListTimeout) {
      clearTimeout(sceneListTimeout);
    }
    sceneListTimeout = setTimeout(async () => {
      setLoading(true);
      try {
        const res = await getListMockScene({...params, env: 'sit', interfaceId: props?.interfaceId});
        if (Number(res.code) === 10000) {
          // setSceneOptions(res.data?.list || []);
          setSceneOptions((res.data?.list || []).map((item: any) => ({
            ...item,
            label: item.scene,
            value: item.id
          })));
        } else {
          Message.error(res?.message || ERRORTEXT);
        }
      } catch (error) {
        /* empty */
      } finally {
        setLoading(false);
      }
    }, 800); // 800ms 防抖
  };

  const handleCancel = () => {
    setActionMockOpen(false);
    form.resetFields();
  };

  const handleReload = () => {
    getPreTableData()
    getAfterTableData()
  }

  const buildParamName = (value: any) => {
    if (value) {
      const selectOption = sceneOptions.find(map => map?.id.toString() === value);
      if (selectOption) {
        return "场景：" + selectOption.scene + "-【" + selectOption.appName + "-" + selectOption.interfaceName + "】";
      }
    }
    return "";
  }

  const handleOk = async () => {
    await form.validateFields();
    setLoading(true);
    const params = {
      ...form.getFieldsValue(),
      caseId: caseId,
      type: 4,
      category: clickCategory,
      inputParam: [
        {
          paramName: buildParamName(form.getFieldValue('content')),
          valueType: 1,
          valueDetail: null,
        }
      ],
    };
    try {
      const {code, message} = currentRecord?.id ? await updateCaseAction({
        ...params,
        id: currentRecord?.id
      }) : await addCaseAction(params);
      if (Number(code) === 10000) {
        Message.success('操作成功');
        await handleReload();
        handleCancel();
      } else {
        Message.error(message || ERRORTEXT);
        setLoading(false);
      }
    } catch (err) {
      setLoading(false);
    }
    setLoading(false);
  };

  const getModalTitle = (current: any) => {
    if (readOnly && clickCategory === '1') {
      return '查看前置Mock'
    } else if (readOnly && clickCategory === '2') {
      return '查看后置Mock'
    } else if (current?.id && clickCategory === '1') {
      return '编辑前置Mock'
    } else if (current?.id && clickCategory === '2') {
      return '编辑后置Mock'
    } else if (clickCategory === '1') {
      return '新增前置Mock'
    } else if (clickCategory === '2') {
      return '新增后置Mock'
    }
  }

  return (
    <Modal
      title={getModalTitle(currentRecord)}
      open={actionMockOpen}
      style={{width: '80vw', maxWidth: 1400, margin: '0 auto'}}
      onCancel={handleCancel}
      footer={[
        <Button key="cancel" onClick={handleCancel}>取消</Button>,
        <Button key="save" type="primary" onClick={handleOk} disabled={readOnly}>保存</Button>,
      ]}
      maskClosable={false}
    >
      <Divider style={{margin: '0 0 16px 0'}}/>
      <Spin spinning={loading}>
        <Form
          form={form}
          layout="horizontal"
          initialValues={{
            executeCount: 1,
          }}
        >
          <Form.Item
            label="标题"
            name="name"
            rules={[{required: true, message: '请输入标题'}]}
          >
            <Input placeholder="请输入标题"/>
          </Form.Item>
          {/*<Form.Item*/}
          {/*  label="场景"*/}
          {/*  name="content"*/}
          {/*  rules={[{required: true, message: '请选择Mock场景'}]}*/}
          {/*>*/}
          {/*  <Select*/}
          {/*    placeholder="请选择Mock场景,支持场景名称模糊搜索"*/}
          {/*    mode="multiple"*/}
          {/*    // options={sceneOptions}*/}
          {/*    loading={loading}*/}
          {/*    allowClear*/}
          {/*    disabled={readOnly}*/}
          {/*    showSearch*/}
          {/*    filterOption={false}*/}
          {/*    onSearch={(value) => getSceneList({scene: value})}*/}
          {/*    // onFocus={() => getSceneList({})} // 聚焦时拉一次全部*/}
          {/*  >*/}
          {/*    {sceneOptions?.length*/}
          {/*      ? sceneOptions.map((item: any) => (*/}
          {/*        <Select.Option*/}
          {/*          label={`${item.scene}`}*/}
          {/*          key={`${item.id}`}*/}
          {/*          value={`${item.id}`}*/}
          {/*        >*/}
          {/*          <div className="userName">*/}
          {/*            <BeyondOmission width={'100%'}>*/}
          {/*              {item?.scene}*/}
          {/*            </BeyondOmission>*/}
          {/*          </div>*/}
          {/*          <div className="itemStyle">*/}
          {/*            <p style={APICOLOR[item?.appName]}>*/}
          {/*              {item?.appName}*/}
          {/*            </p>*/}
          {/*            <p style={{backgroundColor: '#8d8d8c'}}>*/}
          {/*              {item?.interfaceName}*/}
          {/*            </p>*/}
          {/*          </div>*/}
          {/*        </Select.Option>*/}
          {/*      ))*/}
          {/*      : ''}*/}
          {/*  </Select>*/}
          {/*</Form.Item>*/}
          <Form.Item
            label="场景"
            name="content"
            rules={[{required: true, message: '请选择Mock场景'}]}
            // style={{display: 'inline-block', width: 'calc(50%)'}}
          >
            <Select
              loading={loading}
              showSearch
              optionLabelProp="label"
              placeholder="请选择Mock场景,支持场景名称模糊搜索"
              onSelect={(v, e) => {
                // setEntityVersion(e?.key.split('#')[1])
              }}
              onSearch={(value) => getSceneList({scene: value})}
              filterOption={false}
            >
              {sceneOptions?.length
                ? sceneOptions.map((item: any) => (
                  <Select.Option
                    label={item.scene}
                    key={`${item.id}`}
                    value={`${item.id}`}
                  >
                    <div className="userName">
                      <BeyondOmission width={'100%'}>
                        {item?.scene}
                      </BeyondOmission>
                    </div>
                    <div className="itemStyle">
                      <p style={APICOLOR[item?.appName]}>
                        {item?.appName}
                      </p>
                      <p style={{backgroundColor: '#989a96'}}>
                        {item?.interfaceName}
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
          <Form.Item label="开关" required>
            <div style={{display: 'flex', alignItems: 'center', justifyContent: 'space-between'}}>
              <Form.Item
                name="datasourceId"
                valuePropName="checked"
                initialValue={true}
                noStyle
                rules={[{required: true}]}
              >
                <Switch checkedChildren="开" unCheckedChildren="关"/>
              </Form.Item>
              {(!currentRecord?.id && (clickCategory === '1')) && (
                <Form.Item
                  name="syncAfterMock"
                  valuePropName="checked"
                  initialValue={false}
                  noStyle
                >
                  <Checkbox>同步创建后置Mock</Checkbox>
                </Form.Item>
              )}
            </div>
          </Form.Item>
          <Form.Item
            label="执行次数"
            name="executeCount"
            rules={[{required: true, message: '请输入执行次数'}]}
            hidden
          >
            <Input type="number" min={1} placeholder="请输入执行次数"/>
          </Form.Item>
        </Form>
      </Spin>
    </Modal>
  );
};

export default MockActionModel;
