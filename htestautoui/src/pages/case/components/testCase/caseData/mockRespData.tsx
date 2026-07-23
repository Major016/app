import {Form, Input, Tag, Table, Dropdown, message as Message, Typography, Tooltip } from 'antd';
import React, {useImperativeHandle, useEffect, forwardRef, useState, useCallback} from 'react';

import type {MenuProps} from 'antd';
import '../index.less'
import {
  CASE_DATA_NAME_ROOT_LIST,
  CASE_DATA_TYPE_BASIC_LIST,
} from "@/pages/case/constant";
import {
  buildAddItems,
  buildDeleteItems,
  depthFirstConcat,
  findNodeByKey,
  mapInitTreeData,
  mapLeftTreeData,
  mapTreeDataToArray
} from "@/pages/case/utils";
import {
  batchRespSetParamKeyDefaultValue,
  batchRespSetParamKeyValue,
  batchSetParamKeyDefaultValue,
  batchSetParamKeyValue,
  getCaseDataById, getRespDataBySceneId,
  setCaseDataById,
  setReqItem, setRespAddItem, setRespDataBySceneId
} from "@/service";
import {addExpandedRowReqKeys} from "@/hooks/useExpanderRowSelect";
import BatchEditParamValueModel from "@/pages/case/components/model/batchEditParamValueModel";
import BatchEditOtherCaseParamValueModel from "@/pages/case/components/model/batchEditParamValueModel/batchEditIndex";
import {
  MOCK_RESP_DATA_RIGHT_MOUSE_BASIC_ITEM_TYPE,
  MOCK_RESP_DATA_RIGHT_MOUSE_BASIC_TYPE,
  MOCK_RESP_DATA_RIGHT_MOUSE_BODY_REFERENCE_TYPE, MOCK_RESP_DATA_RIGHT_MOUSE_REFERENCE_ITEM_TYPE,
  MOCK_RESP_DATA_RIGHT_MOUSE_REFERENCE_TYPE
} from "@/pages/mockScene/constant";
import MockRespInputValueModel from "@/pages/case/components/model/mockRespInputValueModel";

const EditableCell = ({
                        title,
                        editable,
                        children,
                        dataIndex,
                        record,
                        handleSave,
                        ...restProps
                      }: any) => {
  const [editing, setEditing] = useState(false);
  const [inputValue, setInputValue] = useState(children);
  editable = CASE_DATA_TYPE_BASIC_LIST.includes(record?.type) && title === '输入值'
  const colorAble = CASE_DATA_TYPE_BASIC_LIST.includes(record?.type) && title === '输入值' && record?.valueType == 2
  const requiredAble = title === '类型' && record?.required
  const maxLengthAble = title === '类型' ? (record?.maxValue ? '(' + record?.maxValue + ')' : '()') : ''

  const toggleEdit = () => {
    setEditing(!editing);
    setInputValue(record[dataIndex]);
  };

  const toggleNotEdit = () => {
  };

  const handleChange = (e: any) => {
    setInputValue(e?.target?.value);
  };

  const save = () => {
    handleSave(record, dataIndex, inputValue);
    setEditing(false);
  };

  let childNode = children;

  if (editable) {
    childNode = editing ? (
      <Form onFinish={save}>
        <Form.Item initialValue={children} style={{margin: 0}}>
          <Input value={inputValue} onChange={handleChange} onBlur={save} autoFocus/>
        </Form.Item>
      </Form>
    ) : (
      <div
        className={colorAble ? "editable-cell-value-wrap-fun" : "editable-cell-value-wrap"}
        style={{paddingRight: 24}}
        onClick={colorAble ? toggleNotEdit : toggleEdit}
      >
        {children}
      </div>
    );
  }
  // style={{color: colorAble ? '#f0f0f0' : ''}}
  return <td {...restProps} style={{color: colorAble ? '#ff6262' : ''}}>
    {requiredAble ? <a style={{ color: 'rgb(255 119 119)' }}>*</a> : ''}
    {childNode}
    {maxLengthAble}
  </td>;
};
const MockRespData = ({sceneId, setLoading, setReqData}: any, ref: any) => {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isParamEditModalOpen, setIsParamEditModalOpen] = useState(false);
  const [inputValueOpen, setInputValueOpen] = useState(false);
  const [dataSource, setDataSource] = useState([]);
  const [menuItems, setMenuItems] = useState([]);
  const [leftTreeData, setLeftTreeData] = useState<any>([]);
  const [rightClickRecord, setRightClickRecord] = useState<any>({});
  const [modelType, setModelType] = useState('ReqData');
  const [topInputValue, setTopInputValue] = useState<string>('');
  const [copyValue, setCopyValue] = useState<any>({});
  const [clickKey, setClickKey] = useState<string>('');
  const [form] = Form.useForm();
  const [editInputValue, setEditInputValue] = useState(false);
  const [expandedRowKeys, setExpandedRowKeys] = useState<string[]>([]);
  // const {expandedRowKeys, onExpand} = useExpanderRowReqSelect(dataSource);

  const initRequest = useCallback(() => {
    getCaseData();
  }, []);

  useImperativeHandle(ref, () => {
    return {
      getCaseData,
    };
  });

  // 初始化请求
  useEffect(() => {
    initRequest();
  }, [initRequest]);

  const onExpand = (expanded: boolean, record: Record<string, any>) => {
    if (expandedRowKeys.includes(record.key)) {
      setExpandedRowKeys(expandedRowKeys.filter((item) => item !== record.key));
      return;
    }
    setExpandedRowKeys([...expandedRowKeys, record.key]);
  };

  // 获取用例数据
  const getCaseData = async () => {
    if (sceneId) {
      setLoading(true);
      try {
        const {data, code} = await getRespDataBySceneId(sceneId);
        if (Number(code) === 10000) {
          const newData= mapInitTreeData(data)
          setExpandedRowKeys(addExpandedRowReqKeys(newData, []));
          setDataSource(newData);
          setReqData(newData);
          setLoading(false);
        } else {
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  };

  // 获取用例数据
  const getCaseDataNotExpand = async () => {
    if (sceneId) {
      setLoading(true);
      try {
        const {data, code} = await getRespDataBySceneId(sceneId);
        if (Number(code) === 10000) {
          const newData= mapInitTreeData(data)
          setDataSource(newData);
          setReqData(newData);
          setLoading(false);
        } else {
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  };

  const getNameToolTip = (record: any) => {
    if (record?.diffList && record?.diffList?.length > 0) {
      const newToolTip = record?.diffList.map((item: any) => {
        console.log(item)
        return <span>{item?.attr + '：'}{item?.oldValue ? item?.oldValue : '空'}{'->'}{item?.newValue ? item?.newValue : '空'}
          <br/>
        </span>
      })
      return <div>{newToolTip}</div>
    } else {
      return record?.name
    }
  }

  const defaultColumns = [
    // {
    //   title: 'paramKey',
    //   dataIndex: 'paramKey',
    //   editable: false,
    //   width: '10%'
    // },
    // {
    //   title: 'paramSeq',
    //   dataIndex: 'paramSeq',
    //   editable: false,
    //   width: '10%'
    // },
    // {
    //   title: 'parentKey',
    //   dataIndex: 'parentKey',
    //   editable: false,
    //   width: '10%'
    // },
    {
      title: '参数名',
      dataIndex: 'name',
      editable: false,
      width: '25%',
      render: (text: any, record: any) => {
        if (record?.op === 'ADD') {
          return <div>{text}
            <Tag color="#52c41a" style={{marginLeft: 5}}>增</Tag>
          </div>
        } else if (record?.op === 'CHG') {
          return <div><Tooltip title={getNameToolTip(record)}>{text}</Tooltip>
            <Tag color="#faad14" style={{marginLeft: 5}}>改</Tag>
          </div>
        } else if (record?.op === 'DEL') {
          return <div>
            <Typography.Text delete>
              {text}
            </Typography.Text>
            <Tag color="#ff4d4f" style={{marginLeft: 5}}>删</Tag>
          </div>
        } else {
          return text
        }
      }
    },
    {
      title: '类型',
      dataIndex: 'type',
      editable: true,
      width: '10%'
    },
    {
      title: '输入值',
      dataIndex: 'paramValue',
      editable: true,
      width: '30%'
    },
    {
      title: '默认值',
      dataIndex: 'defaultValue',
      editable: false,
      width: '10%'
    },
    {
      title: '描述',
      dataIndex: 'description',
      editable: false,
      width: '25%'
    },
  ];

  const buildSaveParam = (record: any, dataIndex: any, value: any, params: any, key: string) => {
    if (key === '3') {
      return {
        ...params
      }
    } else {
      return {
        ...record,
        paramValue: value
      }
    }
  }

  const handleSave = async (record: any, dataIndex: any, value: any, params: any, key: string) => {
    const newData = dataSource.map((item: any) => ({...item}));
    const target = findNodeByKey(newData, record?.key);
    const saveParam = buildSaveParam(record, dataIndex, value, params, key)
    if (record?.key) {
      try {
        const {data, code} = await setRespDataBySceneId(saveParam);
        if (Number(code) === 10000)
          if (target) {
            target[dataIndex] = value;
            // @ts-ignore
            setDataSource(newData);
          }
      } catch (error) {
      }
    }
  };

  const buildFormFields = (val: any, concatName: string, key: string) => {
    const param = {
      title: val.description ? val?.name + '(' + val.description + ')' : val?.name + '()',
      fromType: val?.fromType,
      name: val?.description,
      /** 运算符
       * 1-内置；2-自定义
       * */
      valueType: key === '1' ? 2 : 1,
      /** value
       * valueType=1,则value=传值；
       * valueType=2,则value=组装后的字符串形式
       * */
      value: key === '1' ? concatName : '传值',
      fromId: val?.paramKey
    }
    setEditInputValue(key === '1')
    form.setFieldsValue(param)
  }

  const clickOnModel = (record: any, key: string) => {
    setInputValueOpen(true);
    if (record?.valueType === 2) {
      const newData = mapLeftTreeData(record?.valueDetail)
      const concatName = depthFirstConcat(newData);
      buildFormFields(record, concatName, key)
      setLeftTreeData(newData);
    } else {
      buildFormFields(record, '', key)
      setLeftTreeData([]);
    }
  }

  const clickBuildParams = (key: string) => {
    if (key === '3') {
      return {
        sceneId: rightClickRecord?.sceneId,
        paramKey: rightClickRecord?.paramKey,
        paramSeq: rightClickRecord?.paramSeq,
        parentKey: rightClickRecord?.parentKey,
        paramValue: copyValue?.paramValue,
        valueType: copyValue?.valueType,
        valueDetail: copyValue?.valueDetail,
      }
    } else {
      return {
        sceneId: rightClickRecord?.sceneId,
        paramKey: rightClickRecord?.paramKey,
        paramSeq: rightClickRecord?.paramSeq,
        parentKey: rightClickRecord?.parentKey,
        paramValue: rightClickRecord?.paramValue,
        valueType: rightClickRecord?.valueType,
        valueDetail: rightClickRecord?.valueDetail,
      }
    }
  }

  const buildParamValue = (key: string)=> {
    if (key === '4') {
      return undefined;
    } else if (key === '5') {
      return '[NULL]';
    } else if (key === '7') {
      return '[EMPTY]';
    }
  }
  const cleanParamValue = async (record: any, key: string) => {
    if (record?.paramKey) {
      setLoading(true);
      try {
        const buildParams = {
          sceneId: record?.sceneId,
          param: mapTreeDataToArray(record),
          paramSeq: record?.paramSeq,
          parentKey: record?.parentKey,
          paramValue: buildParamValue(key),
          valueType: 1
        }
        const {message, code} = await batchRespSetParamKeyValue(buildParams);
        if (Number(code) === 10000) {
          getCaseDataNotExpand()
        } else {
          Message.warning(message)
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  }

  const setParamValueDefault = async (record: any, key: string) => {
    if (record?.paramKey) {
      setLoading(true);
      try {
        const {message, code} = await batchRespSetParamKeyDefaultValue(record);
        if (Number(code) === 10000) {
          await getCaseDataNotExpand()
        } else {
          Message.warning(message)
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  }

  const reqItemAction = async (param: any, type: any) => {
    if (param) {
      setLoading(true);
      try {
        const {data, code, message} = await setRespAddItem({operateType: type, setItemsValueReqs: param});
        if (Number(code) === 10000) {
          await getCaseDataNotExpand()
          Message.info('操作成功！')
        } else {
          Message.warning(message)
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  }

  const onClick: MenuProps['onClick'] = ({key}) => {
    const buildParams = clickBuildParams(key)
    if (key === '1' || key === '8') {
      setModelType("ReqData")
      setClickKey(key)
      clickOnModel(rightClickRecord, key);
    } else if (key === '2') {
      setCopyValue(rightClickRecord)
      Message.info('复制成功！')
    } else if (key === '3') {
      handleSave(rightClickRecord, 'paramValue', copyValue?.paramValue, buildParams, key);
      Message.info('粘贴成功！')
    } else if (key === '4') {
      cleanParamValue(rightClickRecord, key);
      Message.info('清空输入值成功！')
    } else if (key === '5') {
      cleanParamValue(rightClickRecord, key);
      Message.info('设置输入值为NULL成功！')
    } else if (key === '6') {
      setParamValueDefault(rightClickRecord, key)
      Message.info('恢复输入值为默认值成功！')
    } else if (key === '7') {
      cleanParamValue(rightClickRecord, key);
      Message.info('设置输入值为EMPTY成功！')
    } else if (key === '12') {
      setIsModalOpen(true);
    } else if (key === '10') {
      const param = buildAddItems(rightClickRecord)
      reqItemAction(param, 1);
    } else if (key === '13') {
      const param = buildDeleteItems(rightClickRecord)
      reqItemAction(param, 2);
    } else if (key === '9') {
      setIsParamEditModalOpen(true);
    }
  };

  const items: MenuProps['items'] = menuItems;
  const onRow = (record: any) => {
    return {
      onContextMenu: (event: { preventDefault: () => void; }) => {
        event.preventDefault();
        // 在这里显示下拉菜单
        if (CASE_DATA_TYPE_BASIC_LIST.includes(record?.type) && record?.name !== 'ITEMS') {
          // @ts-ignore
          setMenuItems(MOCK_RESP_DATA_RIGHT_MOUSE_BASIC_TYPE);
        }
        if (CASE_DATA_TYPE_BASIC_LIST.includes(record?.type) && record?.name === 'ITEMS') {
          // @ts-ignore
          setMenuItems(MOCK_RESP_DATA_RIGHT_MOUSE_BASIC_ITEM_TYPE);
        }
        if (!CASE_DATA_TYPE_BASIC_LIST.includes(record?.type) && CASE_DATA_NAME_ROOT_LIST.includes(record?.name)) {
          // @ts-ignore
          setMenuItems(MOCK_RESP_DATA_RIGHT_MOUSE_BODY_REFERENCE_TYPE);
        }
        if (!CASE_DATA_TYPE_BASIC_LIST.includes(record?.type) && record?.name !== 'ITEMS' && !CASE_DATA_NAME_ROOT_LIST.includes(record?.name)) {
          // @ts-ignore
          setMenuItems(MOCK_RESP_DATA_RIGHT_MOUSE_REFERENCE_TYPE);
        }
        if (!CASE_DATA_TYPE_BASIC_LIST.includes(record?.type) && record?.name === 'ITEMS') {
          // @ts-ignore
          setMenuItems(MOCK_RESP_DATA_RIGHT_MOUSE_REFERENCE_ITEM_TYPE);
        }

        setRightClickRecord(record);
      },
    };
  };

  const columns = defaultColumns.map((col) => {
    if (!col.editable) {
      return col;
    }
    return {
      ...col,
      onCell: (record: any) => ({
        record,
        editable: col.editable,
        dataIndex: col.dataIndex,
        title: col.title,
        handleSave
      })
    };
  });

  const components = {
    body: {
      cell: EditableCell
    }
  };
  const reloadTab = (record: any) => {

  }
  const handleModelSave = (record: any) => {

  }

  return (
    <div>
      <BatchEditParamValueModel
        isModalOpen={isModalOpen}
        setIsModalOpen={setIsModalOpen}
        rightClickRecord={rightClickRecord}
        dataSource={dataSource}
        getCaseData={getCaseDataNotExpand}
      />
      <BatchEditOtherCaseParamValueModel
        isModalOpen={isParamEditModalOpen}
        setIsModalOpen={setIsParamEditModalOpen}
        rightClickRecord={rightClickRecord}
        getCaseData={getCaseData}
        reloadTab={reloadTab}
        handleModelSave={handleModelSave}
      />
      <MockRespInputValueModel
        inputValueOpen={inputValueOpen}
        setInputValueOpen={setInputValueOpen}
        sceneId={sceneId}
        leftTreeData={leftTreeData}
        setLeftTreeData={setLeftTreeData}
        rightClickRecord={rightClickRecord}
        setTopInputValue={setTopInputValue}
        topInputValue={topInputValue}
        modelType={modelType}
        getCaseData={getCaseDataNotExpand}
        clickKey={clickKey}
        modelForm={form}
        editInputValue={editInputValue}
        setEditInputValue={setEditInputValue}
        dataSource={dataSource}
      />
      <Dropdown menu={{items, onClick}} trigger={['contextMenu']}>
        <div>
          {dataSource.length > 0 ? <Table
            components={components}
            rowClassName={() => 'editable-row'}
            defaultExpandAllRows
            expandedRowKeys={expandedRowKeys}
            onExpand={onExpand}
            dataSource={dataSource}
            columns={columns}
            onRow={onRow}
            rowKey={'key'}
            pagination={false}
            scroll={{y: 'calc(100vh - 100px)'}}
          /> : ''}
        </div>
      </Dropdown>
    </div>
  );
};

export default forwardRef(MockRespData);
