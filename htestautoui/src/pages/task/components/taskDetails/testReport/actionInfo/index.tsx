/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-前后置动作
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-06-25 11:11:07
 */
import React, {useState, useEffect, useImperativeHandle, forwardRef} from 'react';
import {Table, Space, Button, message, Tag} from 'antd';
import {MenuOutlined} from '@ant-design/icons';
import {
  getLogActionListReact
} from "@/service";
import {SortableContainer, SortableElement, SortableHandle} from 'react-sortable-hoc';
import BeyondOmission from "@/pages/task/components/beyond-omission";
import {
  CASE_DATA_AFTER_ACTION_TRIGGER_MODEL_OBJ, CASE_DATA_PRE_ACTION_TYPE_OBJ,
} from "@/pages/case/constant";
import AddActionModel from "@/pages/case/components/model/addActionModel";
import {RUN_STATUS_LEFT_TREE_ICON} from "@/pages/task/constant";
import FunctionIndex from "@/pages/case/components/model/addActionModel/functionIndex";
import MockActionModel from "@/pages/case/components/model/addActionModel/mockActionModel";
import {buildDatasourceName, buildReportDatasourceName} from "@/pages/case/utils";

const ActionInfo = (props: any, ref: any) => {
  const {runLogId, caseId} = props;
  const [preDataSource, setPreDataSource] = useState([]);
  const [afterDataSource, setAfterDataSource] = useState([]);
  const [currentRecord, setCurrentRecord] = useState({});
  const [actionOpen, setActionOpen] = useState<boolean>(false);
  const [clickCategory, setClickCategory] = useState('1');
  const [loading, setLoading] = useState(false);
  const [actionFunOpen, setActionFunOpen] = useState<boolean>(false);
  const [actionMockOpen, setActionMockOpen] = useState<boolean>(false);

  useEffect(() => {
    getPreTableData();
    getAfterTableData();
  }, []);

  useImperativeHandle(ref, () => {
    return {
      getPreTableData,
      getAfterTableData,
    };
  });

  // 获取前置动作数据
  const getPreTableData = async () => {
    if (runLogId) {
      setLoading(true);
      try {
        const {data, code} = await getLogActionListReact({runLogId: runLogId, category: 1});
        if (Number(code) === 10000) {
          const newList = data?.list?.map((item: any, index: any) => ({
            ...item,
            index: index,
            key: item?.id
          }));
          setPreDataSource(newList)
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  };

  // 获取后置动作数据
  const getAfterTableData = async () => {
    if (runLogId) {
      setLoading(true);
      try {
        const {data, code} = await getLogActionListReact({runLogId: runLogId, category: 2});
        if (Number(code) === 10000) {
          const newList = data?.list?.map((item: any, index: any) => ({
            ...item,
            index: index,
            key: item?.id
          }));
          setAfterDataSource(newList)
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  };

  const preColumns = [
    {
      title: '标题',
      dataIndex: 'name',
      editable: false,
      width: 220,
      render: (text: string, record: any) => text ? <BeyondOmission width={'215px'}>{text}</BeyondOmission> : '-',
    },
    {
      title: '类型',
      dataIndex: 'type',
      editable: false,
      render: (text: string, record: any) => text ? (CASE_DATA_PRE_ACTION_TYPE_OBJ[text]) : ('-'),
    },
    {
      title: '数据源/数据服务/函数/Mock',
      dataIndex: 'datasourceName',
      editable: false,
      render: (text: string, record: any) => buildReportDatasourceName(text, record),
    },
    {
      title: '执行次数',
      dataIndex: 'executeTime',
      editable: false,
      render: (text: string, record: any) => {
        if (record?.expectLogicDetail?.valueType === 2) {
          return <span style={{color: 'red'}}>{text}</span>
        } else {
          return text
        }
      }
    },
    {
      title: '结果',
      dataIndex: 'runStatus',
      editable: false,
      render: (text: string, record: any) => text ? (RUN_STATUS_LEFT_TREE_ICON[text]) : ('-'),
    },
    {
      title: '实际值',
      dataIndex: 'actualValue',
      editable: false,
      render: (text: string, record: any) => record?.type === 3 ? <BeyondOmission width={'215px'}>{record?.inputParam[0]?.actualValue}</BeyondOmission> : '-',
    },
    {
      align: 'center',
      title: '操作',
      fixed: 'right',
      width: 150,
      render: (text: string, record: any) => {
        return (
          <Space size={'small'}>
            {/* 管理员 edit 权限code */}
            <Button
              type="link"
              size="small"
              onClick={() => editRow({...record, category: 1})}
            >
              查看
            </Button>
          </Space>
        );
      },
    },
  ];
  const afterColumns = [
    {
      title: '标题',
      dataIndex: 'name',
      editable: false,
      width: 220,
      render: (text: string, record: any) => text ? <BeyondOmission width={'215px'}>{text}</BeyondOmission> : '-',
    },
    {
      title: '类型',
      dataIndex: 'type',
      editable: false,
      render: (text: string, record: any) => text ? (CASE_DATA_PRE_ACTION_TYPE_OBJ[text]) : ('-'),
    },
    {
      title: '数据源/数据服务/函数/Mock',
      dataIndex: 'datasourceName',
      editable: false,
      render: (text: string, record: any) => buildReportDatasourceName(text, record),
    },
    {
      title: '执行次数',
      dataIndex: 'executeTime',
      editable: false,
      render: (text: string, record: any) => {
        if (record?.expectLogicDetail?.valueType === 2) {
          return <span style={{color: 'red'}}>{text}</span>
        } else {
          return text
        }
      }
    },
    {
      title: '执行时机',
      dataIndex: 'triggerMode',
      editable: false,
      render: (text: string, record: any) => text ? (CASE_DATA_AFTER_ACTION_TRIGGER_MODEL_OBJ[text]) : ('-'),
    },
    {
      title: '结果',
      dataIndex: 'runStatus',
      editable: false,
      render: (text: string, record: any) => text ? (RUN_STATUS_LEFT_TREE_ICON[text]) : ('-'),
    },
    {
      title: '实际值',
      dataIndex: 'actualValue',
      editable: false,
      render: (text: string, record: any) => record?.type === 3 ? <BeyondOmission width={'215px'}>{record?.inputParam[0]?.actualValue}</BeyondOmission> : '-',
    },
    {
      align: 'center',
      title: '操作',
      fixed: 'right',
      width: 150,
      render: (text: string, record: any) => {
        return (
          <Space size={'small'}>
            {/* 管理员 edit 权限code */}
            <Button
              type="link"
              size="small"
              onClick={() => editRow({...record, category: 2})}
            >
              查看
            </Button>
          </Space>
        );
      },
    },
  ];

  // const editRow = (record: any) => {
  //   console.log(record, "record")
  //   if (record?.category === 1) {
  //     setClickCategory(record?.category);
  //     setCurrentRecord(record);
  //   } else {
  //     setClickCategory(record?.category);
  //     setCurrentRecord(record);
  //   }
  //   setActionOpen(true);
  // }

  const editRow = (record: any) => {
    console.log(record, "record")
    if (record?.category === 1 && record?.type === 1) {
      setClickCategory('1');
      setCurrentRecord(record);
      setActionOpen(true);
    } else if (record?.category === 2 && record?.type === 1) {
      setClickCategory('2');
      setCurrentRecord(record);
      setActionOpen(true);
    } else if (record?.category === 1 && record?.type === 3) {
      setClickCategory('1');
      setCurrentRecord(record);
      setActionFunOpen(true);
    } else if (record?.category === 2 && record?.type === 3) {
      setClickCategory('2');
      setCurrentRecord(record);
      setActionFunOpen(true);
    } else if (record?.category === 1 && record?.type === 4) {
      setClickCategory('1');
      setCurrentRecord(record);
      setActionMockOpen(true);
    } else if (record?.category === 2 && record?.type === 4) {
      setClickCategory('2');
      setCurrentRecord(record);
      setActionMockOpen(true);
    }
  }

  return (
    <div className='reqAndRespTableClassName'>
      <AddActionModel
        caseId={caseId}
        actionOpen={actionOpen}
        readOnly='true'
        setActionOpen={setActionOpen}
        clickCategory={clickCategory}
        currentRecord={currentRecord}
        getPreTableData={getPreTableData}
        getAfterTableData={getAfterTableData}
      />
      <FunctionIndex
        caseId={caseId}
        actionFunOpen={actionFunOpen}
        setActionFunOpen={setActionFunOpen}
        readOnly='true'
        clickCategory={clickCategory}
        currentRecord={currentRecord}
        getPreTableData={getPreTableData}
        getAfterTableData={getAfterTableData}
      />
      <MockActionModel
        actionMockOpen={actionMockOpen}
        setActionMockOpen={setActionMockOpen}
        caseId={caseId}
        readOnly='true'
        clickCategory={clickCategory}
        currentRecord={currentRecord}
        getPreTableData={getPreTableData}
        getAfterTableData={getAfterTableData}
      />
      <Tag style={{ marginBottom: 16}}>前置动作</Tag>
      <Table
        loading={loading}
        readOnly='true'
        dataSource={preDataSource}
        // @ts-ignore
        columns={preColumns}
        pagination={false}
        rowKey={'index'}
        scroll={{ y: 240 }}
      />
      <Tag style={{marginTop: 32,  marginBottom: 16}}>后置动作</Tag>
      <Table
        loading={loading}
        dataSource={afterDataSource}
        // @ts-ignore
        columns={afterColumns}
        pagination={false}
        rowKey={'index'}
        scroll={{ y: 240 }}
      />
    </div>
  );
}


export default forwardRef(ActionInfo);
