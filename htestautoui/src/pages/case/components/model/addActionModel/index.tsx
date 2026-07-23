import {Modal, Form, InputNumber, Spin, Input, Button, message as Message, Tooltip, Select, Row, Col} from 'antd';
import React, {useState, useEffect, useCallback} from 'react';
import {ScopedContext} from '@dataseed/amis';
import '../../../index.less'
import {
  addCaseAction,
  getDataSourceAllList, parseSql, updateCaseAction,
} from "@/service";
import {isRequired} from "@/utils";
import EditInputValueCommon from "@/pages/case/common/editInputValueCommon";
import VarCommonTable from "@/pages/case/common/varCommonTable";
import SqlCodeMirror from "@/pages/case/common/sqlCodeMirrorCommon";
import {ERRORTEXT} from "@/pages/task/constant";
import {CASE_DATA_AFTER_ACTION_TRIGGER_MODEL_ENUM} from "@/pages/case/constant";

const AddActionModel = (props: any) => {
  const {
    caseId,
    actionOpen,
    setActionOpen,
    currentRecord,
    clickCategory,
    readOnly,
    getPreTableData,
    getAfterTableData,
    reqData
  } = props;

  const [loading, setLoading] = useState<boolean>(false);
  const [form] = Form.useForm();
  const [dataSourceList, setDataSourceList] = useState<any>([]);
  const [sqlValue, setSqlValue] = useState('');
  const [updateSqlValue, setUpdateSqlValue] = useState('');
  const [outputParam, setOutputParam] = useState<any>([]);
  const [inputParam, setInputParam] = useState<any>([]);
  const [buttonEditable, setButtonEditable] = useState<boolean>(false);

  useEffect(() => {
    if (currentRecord?.id) {
      buildFormValue(currentRecord);
    } else {
      resetFormValue()
    }
    getDatasourceList();
  }, [currentRecord]);

  const resetFormValue = () => {
    form?.resetFields();
    const formData = {
      executeTime: 1,
    }
    setSqlValue('')
    setInputParam([])
    setOutputParam([])
    form.setFieldsValue(formData);
  }

  // 数据源列表
  const getDatasourceList = async () => {
    if (actionOpen) {
      try {
        const {data, code} = await getDataSourceAllList({typeList: ['mysql', 'tidb']});
        if (Number(code) === 10000)
          setDataSourceList(
            data?.map((item: any) => ({
              label: "数据库名：" + item?.name + '；' + "类型：" +item?.type,
              value: item?.id,
            })),
          );
      } catch (error) {
      }
    }
  };

  const validateInputParam = () => {
    if (inputParam && inputParam.length > 0) {
      inputParam.forEach((item: any) => {
          if (item.paramValue === "") {
             Message.warning("参数值必填！")
          }
        },
      )
    }
  }

  const handleOk = async () => {
    await form.validateFields();
    validateInputParam()
    setLoading(true);
    const params = {
      ...form.getFieldsValue(),
      caseId: caseId,
      type: 1,
      category: clickCategory,
      content: sqlValue,
      inputParam: inputParam,
      outputParam: outputParam,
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

  const handleReload = () => {
    if (clickCategory === '1') {
      getPreTableData()
    } else {
      getAfterTableData()
    }
  }


  const buildFormValue = (record: any) => {
    const formData = {
      name: record?.name,
      category: record?.category,
      executeTime: record?.executeTime,
      datasourceId: record?.datasourceId,
      triggerMode: record?.triggerMode,
      content: record?.content
    }
    form.setFieldsValue(formData);
    setSqlValue(record?.content)
    setUpdateSqlValue(record?.content)
    setInputParam(record?.inputParam)
    setOutputParam(record?.outputParam)
  }

  const resetRecord = () => {
  }

  const handleCancel = () => {
    resetRecord();
    setActionOpen(false);
  };

  const getModalTitle = (current: any) => {
    if (readOnly && clickCategory === '1') {
      return '查看前置数据源'
    } else if (readOnly && clickCategory === '2') {
      return '查看后置数据源'
    } else if (current?.id && clickCategory === '1') {
      return '编辑前置数据源'
    } else if (current?.id && clickCategory === '2') {
      return '编辑后置数据源'
    } else if (clickCategory === '1') {
      return '新增前置数据源'
    } else if (clickCategory === '2') {
      return '新增后置数据源'
    }
  }

  const onSqlChange = (sql: any) => {
    if (sql !== updateSqlValue) {
      setButtonEditable(true)
    } else {
      setButtonEditable(false)
    }
    setSqlValue(sql);
  }

  const updateInputParam = (newInputValue: any, oldInputValue: any) => {
    if (newInputValue && newInputValue.length > 0 && oldInputValue && oldInputValue.length >0) {
      const result: any[] = [];
      // 找出新解析出来的结果，如果新结果里面的name在旧数据中存在，则result中新增name相同的老数据
      oldInputValue.forEach((itemA: any) => {
        const correspondingB = newInputValue.find((itemB: any) => itemA.paramName === itemB.paramName);
        if (correspondingB) {
          result.push(itemA);
        }
      });
      // 新解析出来的数据，如果在老数据中没找到，则result中新增新解析出来的数据
      newInputValue.forEach((itemB: any) => {
        const existingA = oldInputValue.find((itemA: any) => itemA.paramName === itemB.paramName);
        if (!existingA) {
          result.push(itemB);
        }
      });
      // oldInputValue.splice(0, inputParam.length, ...result);
      return result;
    } else {
      return newInputValue
    }
  }

  const analysisSql = async () => {
    if (!sqlValue) {
      return Message.warning("请输入SQL脚本")
    }
    setLoading(true);
    const res = await parseSql({sql: sqlValue});
    if (Number(res.code) === 10000) {
      // setInputParam(res?.data?.inputParam)
      const newInputParam = updateInputParam(res?.data?.inputParam, inputParam)
      setInputParam(newInputParam);
      setOutputParam(res?.data?.outputParam)
      Message.info("解析成功！");
      setUpdateSqlValue(sqlValue)
      setButtonEditable(false)
      setLoading(false);
    } else {
      setLoading(false);
      Message.error(res?.message || ERRORTEXT);
    }
  }

  return (
    <Modal
      className="addDataFillingModel"
      title={getModalTitle(currentRecord)}
      open={actionOpen}
      width={'60%'}
      maskClosable={false}
      onOk={() => handleOk()}
      okButtonProps={{loading, disabled: loading || buttonEditable || readOnly}}
      onCancel={() => handleCancel()}
      closable={false}
      okText="确 认"
      cancelText="取 消"
      forceRender
    >
      <Form
        form={form}
      >
        <Row>
          <Col span={24}>
            <Form.Item
              label={'标' + '\xa0\xa0\xa0\xa0\xa0\xa0\xa0' + '题'}
              name="name"
              className="formItemLabelStyle"
              rules={isRequired('标 题')}
            >
              <Input/>
            </Form.Item>
          </Col>
        </Row>
        <Row>
          <Col span={24}>
            <Form.Item
              label={'数' + '\xa0\xa0' + '据' + '\xa0\xa0' + '源'}
              name="datasourceId"
              className="formItemLabelStyle"
              rules={isRequired('数据源')}
            >
              <Select
                placeholder="请选择数据源"
                options={dataSourceList}
                showSearch
                optionFilterProp="label"
              />
            </Form.Item>
          </Col>
        </Row>
        <Row>
          <Col span={24}>
            <Form.Item
              label="SQL脚本"
              name="content"
              className="formItemLabelStyle"
              rules={isRequired('SQL脚本')}
            >
              <SqlCodeMirror onChange={onSqlChange} analysisSql={analysisSql} sqlValue={sqlValue}/>
            </Form.Item>
          </Col>
        </Row>
        <Row>
          <Col span={24}>
            <Form.Item
              label="输入参数"
              name="inputParam"
              className="formItemLabelStyle"
              required
              rules={[
                // { required: true, message: '输入参数的值不能为空！' },
                {
                  validator: (_, value) => {
                    const paramNameList = inputParam.filter((child: any) => !child.paramValue || child.paramValue === '')
                    if (paramNameList?.length > 0) {
                      return Promise.reject(
                        new Error('输入参数的参数值不能为空！'),
                      );
                    } else {
                      return Promise.resolve();
                    }
                  },
                },
              ]}
            >
              <EditInputValueCommon dataSource={inputParam} setDataSource={setInputParam} caseId={caseId} readOnly={readOnly} clickCategory={clickCategory} reqData={reqData}/>
            </Form.Item>
          </Col>
        </Row>
        <Row>
          <Col span={24}>
            <Form.Item
              label="输出参数"
              name="outputParam"
              className="formItemLabelStyle"
            >
              <VarCommonTable data={outputParam} readOnly={readOnly}/>
            </Form.Item>
          </Col>
        </Row>
        <Row>
          <Col span={24}>
            <Form.Item
              label="执行次数"
              name="executeTime"
              initialValue={1}
              className="formItemLabelStyle"
              rules={isRequired('执行次数')}
            >
              <InputNumber min={1} style={{ width: '100%' }}/>
            </Form.Item>
          </Col>
        </Row>
        {clickCategory === '2' ? <Row>
          <Col span={24}>
            <Form.Item
              label="执行时机"
              name="triggerMode"
              className="formItemLabelStyle"
              rules={isRequired('执行时机')}
            >
              <Select
                placeholder="请选择执行时机"
                options={CASE_DATA_AFTER_ACTION_TRIGGER_MODEL_ENUM}
              />
            </Form.Item>
          </Col>
        </Row> : ''}
      </Form>
    </Modal>
  )

}
export default AddActionModel;
