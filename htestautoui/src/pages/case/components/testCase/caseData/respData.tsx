import {Button, Form, Input, Tag, Table, Dropdown, Typography, Tooltip} from 'antd';
import React, {useImperativeHandle, useEffect, forwardRef, useState, useCallback} from 'react';

const EditableContext = React.createContext(null);
import type {MenuProps} from 'antd';
import '../index.less'
import {
  CASE_DATA_NAME_ROOT_LIST,
  CASE_DATA_TYPE_BASIC_LIST,
  CASE_DATA_TYPE_INT,
  CASE_RESP_DATA_RIGHT_MOUSE_ITEM_INT_TYPE,
  CASE_RESP_DATA_RIGHT_MOUSE_ITEM_TYPE,
} from "@/pages/case/constant";
import {findNodeByKey} from "@/pages/case/utils";
import {getCaseRespDataById, setCaseDataById} from "@/service";
import PassValueModel from "@/pages/case/components/model/passValueModel";
import AssertValueModel from "@/pages/case/components/model/assertValueModel";
import useExpanderRowSelect from "@/hooks/useExpanderRowSelect";
import BeyondOmission from "@/pages/task/components/beyond-omission";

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
    console.log(record, dataIndex, inputValue)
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
const RespData = ({caseId, setLoading, reqData}: any, ref: any) => {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [inputValueOpen,setInputValueOpen] = useState(false);
  const [assertValueOpen,setAssertValueOpen] = useState(false);

  const [dataSource, setDataSource] = useState([]);
  const [menuItems, setMenuItems] = useState([]);
  const [leftTreeData, setLeftTreeData] = useState<any>([]);
  const [assertLeftTreeData, setAssertLeftTreeData] = useState<any>([]);
  const [rightClickRecord, setRightClickRecord] = useState<any>({});
  const [modelType, setModelType] = useState('RespData');
  const [topInputValue, setTopInputValue] = useState<string>('');
  const [clickKey, setClickKey] = useState<string>('');
  const [form] = Form.useForm();
  const [assertForm] = Form.useForm();
  const [editInputValue, setEditInputValue] = useState(false);
  const [editAssertValue, setEditAssertValue] = useState(false);

  const { expandedRowKeys, onExpand } = useExpanderRowSelect(dataSource);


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

  // 获取用例数据
  const getCaseData = async () => {
    if (caseId) {
      setLoading(true);
      try {
        const {data, code} = await getCaseRespDataById(caseId);
        if (Number(code) === 10000)
          setDataSource(data)
          setLoading(false)
      } catch (error) {
        setLoading(false)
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
      width: '25%'
    },
    // {
    //   title: '输入值',
    //   dataIndex: 'paramValue',
    //   editable: false,
    //   width: '40%'
    // },
    {
      title: '默认值',
      dataIndex: 'defaultValue',
      editable: false,
      width: '25%'
    },
    {
      title: '描述',
      dataIndex: 'description',
      editable: false,
      width: '25%'
    },
  ];

  const handleSave = async (record: any, dataIndex: any, value: any) => {
    const newData = dataSource.map((item:any) => ({...item}));
    const target = findNodeByKey(newData, record?.paramKey);
    const params = {
      caseId: record?.caseId,
      paramKey: record?.paramKey,
      paramValue: value,
    };
    if (record?.paramKey) {
      try {
        const {data, code} = await setCaseDataById(params);
        if (Number(code) === 10000)
          if (target) {
            target[dataIndex] = value;
            // @ts-ignore
            setDataSource(newData);
          }
        // setDataSource(data)
      } catch (error) {
      }
    }
  };

  const buildPassValueFormFields = (val: any, key: string) => {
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
      value: '传值',
      fromId: val?.paramKey
    }
    setEditInputValue(key === '1')
    form.setFieldsValue(param)
  }

  const buildAssertValueFormFields = (val: any, key: string) => {
    const param = {
      title: val.description ? val?.name + '(' + val.description + ')' : val?.name + '()',
      fromType: val?.fromType,
      name: val?.description,
      assertValueType: 1,
      assertValue: val?.paramValue,
      valueType: 1,
      value: '等于',
      fromId: val?.paramKey
    }
    setEditInputValue(false)
    setEditAssertValue(false)
    assertForm.setFieldsValue(param)
  }

  const clickOnModel = (record: any, key: string) => {

    if (key === '8') {
      // const newData = mapLeftTreeData(record?.valueDetail)
      // const concatName = depthFirstConcat(newData);
      setInputValueOpen(true);
      buildPassValueFormFields(record, key)
      // setLeftTreeData(newData);
    } else {
      setAssertValueOpen(true);
      buildAssertValueFormFields(record, key)
      // setLeftTreeData([]);
    }
  }

  const onClick: MenuProps['onClick'] = ({key}) => {
    if (key === '8' || key === '11') {
      setModelType("RespData")
      setClickKey(key)
      clickOnModel(rightClickRecord, key);
    }
  };
  const DataFillingHandle = () => {
    // 延迟打开模态框，避免阻塞页面
    setTimeout(() => {
      setIsModalOpen(true);
    }, 0);
  }

  const items: MenuProps['items'] = menuItems;
  const onRow = (record: any) => {
    return {
      onContextMenu: (event: { preventDefault: () => void; }) => {
        event.preventDefault();
        // 在这里显示下拉菜单
        console.log(record, "record=====?")
        // // @ts-ignore
        if (record?.name === 'httpCode') {
          // @ts-ignore
          setMenuItems(CASE_RESP_DATA_RIGHT_MOUSE_ITEM_INT_TYPE);
        } else if (!CASE_DATA_NAME_ROOT_LIST.includes(record?.name)) {
          // @ts-ignore
          setMenuItems(CASE_RESP_DATA_RIGHT_MOUSE_ITEM_TYPE);
        } else {
          setMenuItems([])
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

  return (
    <div>
      <PassValueModel
        inputValueOpen={inputValueOpen}
        setInputValueOpen={setInputValueOpen}
        caseId={caseId}
        leftTreeData={leftTreeData}
        setLeftTreeData={setLeftTreeData}
        rightClickRecord={rightClickRecord}
        setTopInputValue={setTopInputValue}
        topInputValue={topInputValue}
        modelType={modelType}
        getCaseData={getCaseData}
        clickKey={clickKey}
        modelForm={form}
        editInputValue={editInputValue}
        setEditInputValue={setEditInputValue}
        reqData={reqData}
      />
      <AssertValueModel
        assertValueOpen={assertValueOpen}
        setAssertValueOpen={setAssertValueOpen}
        caseId={caseId}
        leftTreeData={leftTreeData}
        setLeftTreeData={setLeftTreeData}
        rightClickRecord={rightClickRecord}
        setTopInputValue={setTopInputValue}
        topInputValue={topInputValue}
        modelType={modelType}
        getCaseData={getCaseData}
        clickKey={clickKey}
        modelForm={assertForm}
        editInputValue={editInputValue}
        setEditInputValue={setEditInputValue}
        editAssertValue={editAssertValue}
        setEditAssertValue={setEditAssertValue}
        setAssertLeftTreeData={setAssertLeftTreeData}
        assertLeftTreeData={assertLeftTreeData}
        reqData={reqData}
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
            rowKey={'paramKey'}
            pagination={false}
          /> : ''}
        </div>
      </Dropdown>
    </div>
  );
};

export default forwardRef(RespData);
