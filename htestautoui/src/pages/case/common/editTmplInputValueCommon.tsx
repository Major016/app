import {Button, Form, Input, Popconfirm, Table, Dropdown, message, Menu} from 'antd';
import React, {useContext, useEffect, useRef, useState, useCallback} from 'react';

const EditableContext = React.createContext(null);
import type {MenuProps} from 'antd';
import '../index.less'
import {
  CASE_DATA_ACTION_RIGHT_MOUSE_BASIC_TYPE,
} from "@/pages/case/constant";
import {depthFirstConcat, findNodeByParamName, mapLeftTreeData} from "@/pages/case/utils";
import ActionInputValueModel from "@/pages/case/components/model/actionInputValueModel";
import TmplActionInputValueModel from "@/pages/case/components/model/actionInputValueModel/tmplActionInputValueModel";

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
  // editable = CASE_DATA_TYPE_BASIC_LIST.includes(record?.type) && title === '输入值'
  const colorAble = title === '参数值' && record?.valueType == 2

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
  return <td {...restProps} style={{color: colorAble ? '#ff6262' : ''}}>{childNode}</td>;
};
const EditTmplInputValueCommon = (props: any) => {

  const {caseId, dataSource, setDataSource, readOnly, clickCategory, reqData} = props;

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [inputValueOpen,setInputValueOpen] = useState(false);
  // const [dataSource, setDataSource] = useState([]);
  const [menuItems, setMenuItems] = useState([]);
  const [leftTreeData, setLeftTreeData] = useState<any>([]);
  const [rightClickRecord, setRightClickRecord] = useState<any>({});
  const [modelType, setModelType] = useState('ReqData');
  const [topInputValue, setTopInputValue] = useState<string>('');
  const [copyValue, setCopyValue] =  useState<any>({});
  const [clickKey, setClickKey] = useState<string>('');
  const [form] = Form.useForm();
  const [editInputValue, setEditInputValue] = useState(false);

    const defaultColumns = [
    {
      title: '序号',
      dataIndex: 'index',
      editable: false,
      render: (text: any, record: any, index: any) => index + 1,
    },
    {
      title: '参数名',
      dataIndex: 'paramName',
      editable: false,
    },
    {
      title: '参数值',
      dataIndex: 'paramValue',
      editable: !readOnly,
    },
      readOnly ? {
        title: '实际值',
        dataIndex: 'actualValue',
      } : {},
  ];

  const handleSave = async (record: any, dataIndex: any, value: any, cValue: any) => {
    const newData = dataSource.map((item:any) => ({...item}));
    const target = findNodeByParamName(newData, record?.paramName);
    console.log(cValue, "cvalue--->")
    if (cValue?.paramName)  {
      target[dataIndex] = value;
      target['valueDetail'] = cValue?.valueDetail;
      target['valueType'] =  cValue?.valueType;
    } else {
      target[dataIndex] = value;
      target['valueDetail'] = undefined;
      target['valueType'] = 1
    }
    // @ts-ignore
    setDataSource(newData);
  };

  const handleModelSave = async (record: any, dataIndex: any, value: any, valueDetail: any, valueType: any) => {
    const newData = dataSource.map((item:any) => ({...item}));
    const target = findNodeByParamName(newData, record?.paramName);
    target[dataIndex] = value;
    target['valueDetail'] = valueDetail;
    target['valueType'] = valueType;
    // @ts-ignore
    setDataSource(newData);
  };

  const buildFormFields = (val: any, concatName: string, key: string) => {
    const param = {
      title: val?.paramName,
      fromType: 1,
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

  const getCaseData = () => {

  }

  const onClick: MenuProps['onClick'] = ({key}) => {
    if (key === '1' || key === '8') {
      console.log(clickCategory)
      clickCategory === '2' ? setModelType("RespData") : setModelType("actionData")
      setClickKey(key)
      clickOnModel(rightClickRecord, key);
    } else if (key === '2') {
      setCopyValue(rightClickRecord)
      message.info('复制成功！')
    } else if (key === '3') {
      handleSave(rightClickRecord, 'paramValue', copyValue?.paramValue, copyValue);
      message.info('粘贴成功！')
    } else if (key === '5') {
      handleSave(rightClickRecord, 'paramValue', '[NULL]', {});
      message.info('设置输入值为NULL成功！')
      getCaseData();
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
        if (!readOnly) {
          // @ts-ignore
          setMenuItems(CASE_DATA_ACTION_RIGHT_MOUSE_BASIC_TYPE);
          setRightClickRecord({...record, caseId: caseId});
        }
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
      <TmplActionInputValueModel
        inputValueOpen={inputValueOpen}
        setInputValueOpen={setInputValueOpen}
        caseId={caseId?.caseId ? caseId?.caseId : caseId}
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
        handleModelSave={handleModelSave}
        reqData={reqData}
      />
      <Dropdown menu={{items, onClick}} trigger={['contextMenu']}>
        <div>
          <Table
            components={components}
            pagination={false}
            rowClassName={() => 'editable-row'}
            defaultExpandAllRows
            dataSource={dataSource}
            columns={columns}
            onRow={onRow}
            rowKey={(record) => record.paramName}
          />
        </div>
      </Dropdown>
    </div>
  );
};

export default EditTmplInputValueCommon;
