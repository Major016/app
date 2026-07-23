/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-前后置动作
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-06-25 11:11:07
 */
import React, {useState, useEffect, useImperativeHandle, forwardRef} from 'react';
import {Table, Space, Button, message, Modal, Dropdown, Tag} from 'antd';
import type {MenuProps} from 'antd';
import {MenuOutlined, DownOutlined} from '@ant-design/icons';
import {
  deleteCaseDataActionReact, getCaseDataActionListReact, setCaseDataActionSortReact,
} from "@/service";
import {arrayMoveImmutable} from 'array-move';
import type {SortableContainerProps, SortEnd} from 'react-sortable-hoc';
import {SortableContainer, SortableElement, SortableHandle} from 'react-sortable-hoc';
import {DataType} from "@/pages/case/type";
import BeyondOmission from "@/pages/task/components/beyond-omission";
import {
  CASE_DATA_AFTER_ACTION_TRIGGER_MODEL_OBJ, CASE_DATA_PRE_ACTION_TYPE_OBJ,
} from "@/pages/case/constant";
import AddActionModel from "@/pages/case/components/model/addActionModel";
import FunctionIndex from "@/pages/case/components/model/addActionModel/functionIndex";
import TmplFunctionIndex from "@/pages/case/components/model/addActionModel/tmplFunctionIndex";
import AddTmplActionModel from "@/pages/case/components/model/addActionModel/addTmplActionModel";
import MockActionModel from "@/pages/case/components/model/addActionModel/mockActionModel";
import {buildDatasourceName} from "@/pages/case/utils";

const DragHandle = SortableHandle(() => <MenuOutlined style={{cursor: 'grab', color: '#999'}} rev={undefined}/>);
const SortableItem = SortableElement((props: any) => <tr {...props} />);
const SortableBody = SortableContainer((props: any) => <tbody {...props} />);

const TmplActionData = ({caseId, reqData}: any, ref: any) => {
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setPageSize] = useState(10);

  const [afterCurrents, setAfterCurrents] = useState(1); // 当前页码
  const [afterTotals, setAfterTotals] = useState(0); // 总条数
  const [afterPageSize, setAfterPageSize] = useState(10);

  const [preDataSource, setPreDataSource] = useState([]);
  const [afterDataSource, setAfterDataSource] = useState([]);
  const [currentRecord, setCurrentRecord] = useState({});
  const [actionOpen, setActionOpen] = useState<boolean>(false);
  const [actionFunOpen, setActionFunOpen] = useState<boolean>(false);
  const [actionMockOpen, setActionMockOpen] = useState<boolean>(false);
  const [clickCategory, setClickCategory] = useState('1');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    pageChange(currents, pageSize);
  }, [currents, pageSize]);

  useEffect(() => {
    afterPageChange(afterCurrents, afterPageSize);
  }, [afterCurrents, afterPageSize]);

  useImperativeHandle(ref, () => {
    return {
      getPreTableData,
      getAfterTableData,
    };
  });

  // 获取前置动作数据
  const getPreTableData = async (params: any) => {
    if (caseId) {
      setLoading(true);
      if (params?.pageNum === 1) setCurrents(1);
      if (params?.pageSize === 10) setPageSize(10);
      try {
        const {data, code} = await getCaseDataActionListReact({...params, caseId: caseId, category: 1});
        if (Number(code) === 10000) {
          const newList = data?.list?.map((item: any, index: any) => ({
            ...item,
            index: index,
            key: item?.id
          }));
          setPreDataSource(newList)
          setTotals(data?.total);
          setCurrents(data?.pageNum);
          setPageSize(data?.pageSize);
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  };

  // 获取后置动作数据
  const getAfterTableData = async (params: any) => {
    if (caseId) {
      setLoading(true);
      if (params?.afterPageNum === 1) setAfterCurrents(1);
      if (params?.afterPageSize === 10) setAfterPageSize(10);
      try {
        const {data, code} = await getCaseDataActionListReact({
          pageNum: params?.afterPageNum,
          pageSize: params?.afterPageSize,
          caseId: caseId,
          category: 2
        });
        if (Number(code) === 10000) {
          const newList = data?.list?.map((item: any, index: any) => ({
            ...item,
            index: index,
            key: item?.id
          }));
          setAfterDataSource(newList)
          setAfterTotals(data?.total);
          setAfterCurrents(data?.pageNum);
          setAfterPageSize(data?.pageSize);
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  };

  // 更新排序
  const updateTableDataSort = async (data: any) => {
    if (caseId) {
      setLoading(true);
      const buildParam = {
        caseId: caseId,
        ids: data.map((item: any) => item?.id)
      }
      try {
        const {data, code} = await setCaseDataActionSortReact(buildParam);
        if (Number(code) === 10000) {
          message.success('请求成功！');
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  };

  // 删除数据
  const deleteTableData = async (record: any) => {
    if (record?.id) {
      setLoading(true);
      try {
        const {data, code} = await deleteCaseDataActionReact(record?.id);
        if (Number(code) === 10000) {
          message.success('删除成功！');
          record?.category === 1 ? await getPreTableData({...getParams()}) : await getAfterTableData({...getAfterParams()})
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  };

  const preColumns = [
    {
      title: '排序',
      dataIndex: 'sort',
      width: 80,
      className: 'drag-visible',
      render: () => <DragHandle/>,
    },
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
      render: (text: string, record: any) => buildDatasourceName(text, record),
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
              onClick={() => editRow(record)}
            >
              编辑
            </Button>
            <Button
              type="link"
              size="small"
              onClick={() => deleteRow(record)}
            >
              删除
            </Button>
          </Space>
        );
      },
    },
  ];
  const afterColumns = [
    {
      title: '排序',
      dataIndex: 'sort',
      width: 80,
      className: 'drag-visible',
      render: () => <DragHandle/>,
    },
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
      render: (text: string, record: any) => buildDatasourceName(text, record),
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
              onClick={() => editRow(record)}
            >
              编辑
            </Button>
            <Button
              type="link"
              size="small"
              onClick={() => deleteRow(record)}
            >
              删除
            </Button>
          </Space>
        );
      },
    },
  ];

  const deleteRow = (record: any) => {
    Modal.confirm({
      title: '提示',
      content: '是否确认删除该条数据！',
      okText: '确认',
      cancelText: '取消',
      onOk: () => deleteTableData(record),
    });
  }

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

  const preDraggableBodyRow: React.FC<any> = ({className, style, ...restProps}) => {
    // function findIndex base on Table rowKey props and should always be a right array index
    const index = preDataSource.findIndex((x: any) => x.index === restProps['data-row-key']);
    return <SortableItem index={index} {...restProps} />;
  };

  const preDraggableContainer = (props: SortableContainerProps) => (
    <SortableBody
      useDragHandle
      disableAutoscroll
      helperClass="row-dragging"
      onSortEnd={onPreSortEnd}
      {...props}
    />
  );

  const onPreSortEnd = ({oldIndex, newIndex}: SortEnd) => {
    if (oldIndex !== newIndex) {
      const newData = arrayMoveImmutable(preDataSource.slice(), oldIndex, newIndex).filter(
        (el: DataType) => !!el,
      );
      console.log('Sorted items: ', newData);
      updateTableDataSort(newData)
      setPreDataSource(newData)
    }
  };

  const afterDraggableBodyRow: React.FC<any> = ({className, style, ...restProps}) => {
    // function findIndex base on Table rowKey props and should always be a right array index
    const index = afterDataSource.findIndex((x: any) => x.index === restProps['data-row-key']);
    return <SortableItem index={index} {...restProps} />;
  };

  const afterDraggableContainer = (props: SortableContainerProps) => (
    <SortableBody
      useDragHandle
      disableAutoscroll
      helperClass="row-dragging"
      onSortEnd={onAfterSortEnd}
      {...props}
    />
  );

  const onAfterSortEnd = ({oldIndex, newIndex}: SortEnd) => {
    if (oldIndex !== newIndex) {
      const newData = arrayMoveImmutable(afterDataSource.slice(), oldIndex, newIndex).filter(
        (el: DataType) => !!el,
      );
      console.log('Sorted items: ', newData);
      updateTableDataSort(newData)
      setAfterDataSource(newData)
    }
  };

  const items = [
    {label: '前置数据源', key: '1'}, // 菜单项务必填写 key
    {label: '前置函数', key: '2'},
    {label: '前置Mock', key: '5'},
    {label: '后置数据源', key: '3'},
    {label: '后置函数', key: '4'},
    {label: '后置Mock', key: '15'},
  ];

  const onClick: MenuProps['onClick'] = ({key}) => {
    setCurrentRecord({});
    if (key === '1') {
      setClickCategory('1');
      setActionOpen(true);
    } else if (key === '2') {
      setClickCategory('1');
      setActionFunOpen(true)
    } else if (key === '3') {
      setClickCategory('2');
      setActionOpen(true)
    } else if (key === '4') {
      setClickCategory('2');
      setActionFunOpen(true)
    } else if (key === '5') {
      setClickCategory('1');
      setActionMockOpen(true)
    } else if (key === '15') {
      setClickCategory('2');
      setActionMockOpen(true)
    }
  };

  const getParams = () => {
    return {
      pageSize,
      pageNum: 1,
    };
  };

  const getAfterParams = () => {
    return {
      afterPageSize,
      afterPageNum: 1,
    };
  };

  const pageChange: any = (page: any, pageSize: any) => {
    const params = getParams();
    setCurrents(page);
    setPageSize(pageSize);
    getPreTableData({
      ...params,
      pageNum: page,
      pageSize: pageSize,
    });
  };

  const afterPageChange: any = (page: any, pageSize: any) => {
    const params = getAfterParams();
    setAfterCurrents(page);
    setAfterPageSize(pageSize);
    getAfterTableData({
      ...params,
      afterPageNum: page,
      afterPageSize: pageSize,
    });
  };

  return (
    <div>
      <AddTmplActionModel
        actionOpen={actionOpen}
        caseId={caseId}
        setActionOpen={setActionOpen}
        clickCategory={clickCategory}
        currentRecord={currentRecord}
        getPreTableData={getPreTableData}
        getAfterTableData={getAfterTableData}
        reqData={reqData}
      />
      <TmplFunctionIndex
        actionFunOpen={actionFunOpen}
        setActionFunOpen={setActionFunOpen}
        caseId={caseId}
        clickCategory={clickCategory}
        currentRecord={currentRecord}
        getPreTableData={getPreTableData}
        getAfterTableData={getAfterTableData}
        reqData={reqData}
      />
      <MockActionModel
        actionMockOpen={actionMockOpen}
        setActionMockOpen={setActionMockOpen}
        caseId={caseId}
        clickCategory={clickCategory}
        currentRecord={currentRecord}
        getPreTableData={getPreTableData}
        getAfterTableData={getAfterTableData}
        reqData={reqData}
      />
      {/*<Button type="primary" style={{marginBottom: 16}} onClick={() => onClick(1)}>*/}
      {/*  新增前置*/}
      {/*</Button>*/}
      <Tag style={{ marginBottom: 16}}>前置动作</Tag>
      <Dropdown menu={{items, onClick}} placement="bottomLeft">
        <a onClick={e => e.preventDefault()}>
          <Button type="primary" style={{marginBottom: 16}}>
            <Space>
              新 增
              <DownOutlined rev={undefined}/>
            </Space>
          </Button>
        </a>
      </Dropdown>
      <Table
        loading={loading}
        dataSource={preDataSource}
        // @ts-ignore
        columns={preColumns}
        scroll={{y: 240}}
        rowKey={'index'}
        components={{
          body: {
            wrapper: preDraggableContainer,
            row: preDraggableBodyRow,
          },
        }}
        pagination={{
          total: totals,
          current: currents,
          pageSize,
          showSizeChanger: true,
          showQuickJumper: true,
          showTotal: (total) => `共 ${total} 条`,
          onChange: (page, pageSizes) => {
            pageChange(page, pageSizes);
          },
        }}
      />

      <Space>
        <Tag style={{marginTop: 32,  marginBottom: 16}}>后置动作</Tag>
      </Space>
      <Table
        loading={loading}
        dataSource={afterDataSource}
        // @ts-ignore
        columns={afterColumns}
        scroll={{y: 240}}
        rowKey={'index'}
        components={{
          body: {
            wrapper: afterDraggableContainer,
            row: afterDraggableBodyRow,
          },
        }}
        pagination={{
          total: afterTotals,
          current: afterCurrents,
          pageSize: afterPageSize,
          showSizeChanger: true,
          showQuickJumper: true,
          showTotal: (total) => `共 ${total} 条`,
          onChange: (page, pageSizes) => {
            afterPageChange(page, pageSizes);
          },
        }}
      />
    </div>
  );
}


export default forwardRef(TmplActionData);
