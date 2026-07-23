import {Form, Input, Table, Dropdown, message} from 'antd';
import React, {useState} from 'react';

const EditableContext = React.createContext(null);
import type {MenuProps} from 'antd';
import '../index.less'
import {
  CASE_DATA_ACTION_RIGHT_MOUSE_BASIC_TYPE, CASE_TMPL_RIGHT_MOUSE_BASIC_TYPE, CASE_TMPL_RIGHT_MOUSE_T_TYPE,
} from "@/pages/case/constant";
import {depthFirstConcat, findNodeByName, mapLeftTreeData} from "@/pages/case/utils";
import CaseDataValueModel from "@/pages/case/components/model/caseDataValueModel";
import {setCaseDataById} from "@/service";
import BeyondOmission from "@/pages/task/components/beyond-omission";
import AddTmplAssertValueModel from "@/pages/case/components/model/addTmplAssertValueModel";
import BatchEditOtherCaseParamValueModel from "@/pages/case/components/model/batchEditParamValueModel/batchEditIndex";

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
const EditCaseDataCommon = (props: any) => {

  const {caseId, dataSource, setDataSource, readOnly, clickCategory, reqData, reloadTab, setParameterizedDataList} = props;
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [inputValueOpen,setInputValueOpen] = useState(false);
  const [isParamEditModalOpen, setIsParamEditModalOpen] = useState(false);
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
      width: '10%',
      render: (text: any, record: any, index: any) => index + 1,
    },
    {
      title: '参数名',
      dataIndex: 'name',
      width: '20%',
      editable: false,
    },
      readOnly ? {
      title: '参数值',
      dataIndex: 'paramValue',
      width: '35%',
      editable: !readOnly,
      render: (text: string, record: any) => text ? <BeyondOmission width={'115px'}>{text}</BeyondOmission> : '-',
    } : {
        title: '参数值',
        dataIndex: 'paramValue',
        width: '70%',
        editable: !readOnly,
      },
      readOnly ? {
        title: '实际值',
        width: '35%',
        dataIndex: 'actualValue',
        render: (text: string, record: any) => text ? <BeyondOmission width={'115px'}>{text}</BeyondOmission> : '-',
      } : {},
  ];

  const buildSaveParam = (record: any, dataIndex: any, value: any, params: any, key: string) => {
    if (key === '3') {
      return {
        ...record,
        caseId: caseId?.templateId,
        paramKey: record?.stepFieldId,
        paramValue: value,
        valueType: params?.valueType,
        valueDetail: params?.valueDetail
      }
    } else {
      return {
        caseId: caseId?.templateId,
        paramKey: record?.stepFieldId,
        paramValue: value,
        stepId: record?.stepId
      }
    }
  }

  const handleSave = async (record: any, dataIndex: any, value: any, cValue: any, key: any) => {
    const newData = key === '3' ? dataSource.map((item:any) => {
      if (item?.stepFieldId === record?.stepFieldId) {
        return {
          ...record,
          caseId: caseId?.templateId,
          paramKey: record?.stepFieldId,
          paramValue: value,
          valueType: cValue?.valueType,
          valueDetail: cValue?.valueDetail
        };
      } else {
        return item;
      }
    }) : dataSource.map((item:any) => {
      if (item?.stepFieldId === record?.stepFieldId) {
        return {
          ...record
        };
      } else {
        return item;
      }
    });
    const target = findNodeByName(newData, record?.name);
    const saveParam = buildSaveParam(record, dataIndex, value, cValue, key)
    if (record?.stepFieldId) {
      try {
        const {data, code} = await setCaseDataById(saveParam);
        if (Number(code) === 10000)
          if (target) {
            target[dataIndex] = value;
            // @ts-ignore
            setDataSource(newData);
            setParameterizedDataList(newData)
            if (key === '3') {
              reloadTab(
                {
                  ...record,
                  paramValue: value,
                  valueType: cValue?.valueType,
                  valueDetail: cValue?.valueDetail
                }
              );
            } else {
              reloadTab({
                ...record,
                paramValue: value,
              });
            }
          }
      } catch (error) {
      }
    }
  };

  const handleModelSave = async (record: any, dataIndex: any, value: any, valueDetail: any, valueType: any) => {
    const newData = dataSource.map((item:any) => {
      if (item?.stepFieldId === record?.stepFieldId) {
        return {
          ...record,
          caseId: record?.caseId?.templateId
        };
      } else {
        return item;
      }
    });
    const target = findNodeByName(newData, record?.name);
    target[dataIndex] = value;
    target['valueDetail'] = valueDetail
    target['valueType'] = valueType
    // @ts-ignore
    setDataSource(newData);
    setParameterizedDataList(newData)
    reloadTab({
      ...record,
      paramValue: value,
    });
  };

  const getFromType = (assertType: any) => {
    if (assertType === 0) {
      return 11
    } else if (assertType === 1) {
      return 12
    }  else if (assertType === 2) {
      return 13
    }
  }

  const buildFormFields = (val: any, concatName: string, key: string) => {
    const param = {
      title: key === '1' ? val?.paramName :  '==<' + val?.stepName + '>==<' + val?.name + '>==',
      fromType: key === '1' ? 1 : getFromType(val?.assertType),
      name: key === '1' ? val?.description : val?.name,
      /** 运算符
       * 1-内置；2-自定义
       * */
      valueType: key === '1' ? 2 : 1,
      /** value
       * valueType=1,则value=传值；
       * valueType=2,则value=组装后的字符串形式
       * */
      value: key === '1' ? concatName : '传值',
      fromId: key === '1' ? val?.paramKey : val?.stepFieldId
    }
    setEditInputValue(key === '1')
    form.setFieldsValue(param)
  }

  const clickOnModel = (record: any, key: string) => {
    setInputValueOpen(true);
    if (record?.valueType === 2 && key === '1') {
      const newData = mapLeftTreeData(record?.valueDetail)
      const concatName = depthFirstConcat(newData);
      buildFormFields(record, concatName, key)
      setLeftTreeData(newData);
    } else {
      buildFormFields(record, '', key)
      setLeftTreeData([]);
    }
  }

  const getCaseData = (record: any) => {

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

  const onClick: MenuProps['onClick'] = ({key}) => {
    if (key === '1' || key === '8') {
      setModelType("ReqData")
      setClickKey(key)
      clickOnModel(rightClickRecord, key);
    } else if (key === '2') {
      setCopyValue(rightClickRecord)
      message.info('复制成功！')
    } else if (key === '3') {
      handleSave(rightClickRecord, 'paramValue', copyValue?.paramValue, copyValue, key);
      message.info('粘贴成功！')
    } else if (key === '4' || key === '5' || key === '7') {
      const buildParam = {...rightClickRecord, valueType: 1, valueDetail: '', paramValue: buildParamValue(key)}
      handleSave(buildParam, 'paramValue', buildParamValue(key), {}, key);
      message.info('设置输入值为NULL成功！')
      getCaseData(buildParam);
    } else if (key === '9') {
      setIsParamEditModalOpen(true);
    }
  };

  const items: MenuProps['items'] = menuItems;
  const onRow = (record: any) => {
    return {
      onContextMenu: (event: { preventDefault: () => void; }) => {
        event.preventDefault();
        console.log(caseId, "cccccccccccccc====")
        // 在这里显示下拉菜单
        if (!readOnly && record?.assertType === 1) {
          // @ts-ignore
          setMenuItems(CASE_TMPL_RIGHT_MOUSE_BASIC_TYPE);
          setRightClickRecord({...record, caseId: caseId?.templateId,
            paramKey: record?.stepFieldId});
        } else {
          // @ts-ignore
          setMenuItems(CASE_TMPL_RIGHT_MOUSE_T_TYPE);
          setRightClickRecord({...record, caseId: caseId?.templateId,
            paramKey: record?.stepFieldId});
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
      <CaseDataValueModel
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
        reloadTab={reloadTab}
      />
      <AddTmplAssertValueModel
        isModalOpen={isModalOpen}
        setIsModalOpen={setIsModalOpen}
      />
      <BatchEditOtherCaseParamValueModel
        isModalOpen={isParamEditModalOpen}
        setIsModalOpen={setIsParamEditModalOpen}
        rightClickRecord={rightClickRecord}
        reloadTab={reloadTab}
        handleModelSave={handleModelSave}
        getCaseData={getCaseData}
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

export default EditCaseDataCommon;
