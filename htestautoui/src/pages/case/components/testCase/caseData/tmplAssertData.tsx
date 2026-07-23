/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-过滤与断言
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-06-25 11:11:07
 */
import React, {useState, useEffect, useImperativeHandle, forwardRef} from 'react';
import {Table, Space, Button, Dropdown, message, Modal} from 'antd';
import {MenuOutlined} from '@ant-design/icons';
import {
  deleteCaseDataAssertReact,
  getCaseDataAssertListReact,
  setCaseDataAssertSortReact
} from "@/service";
import {arrayMoveImmutable} from 'array-move';
import type {SortableContainerProps, SortEnd} from 'react-sortable-hoc';
import {SortableContainer, SortableElement, SortableHandle} from 'react-sortable-hoc';
import {DataType} from "@/pages/case/type";
import {DownOutlined} from '@ant-design/icons';
import type { MenuProps } from 'antd';
import BeyondOmission from "@/pages/task/components/beyond-omission";
import {
  CASE_DATA_FILTER_FROM_TYPE_OBJ,
} from "@/pages/case/constant";
import AmisPassValueModel from "@/pages/case/components/model/amisPassValueModel";
import AmisAssertValueModel from "@/pages/case/components/model/amisAssertValueModel";
import TmplPassValueModel from "@/pages/case/components/model/tmplPassValueModel";

const DragHandle = SortableHandle(() => <MenuOutlined style={{cursor: 'grab', color: '#999'}} rev={undefined}/>);
const SortableItem = SortableElement((props: any) => <tr {...props} />);
const SortableBody = SortableContainer((props: any) => <tbody {...props} />);

const TmplAssertData = ({caseId, reqData}: any, ref: any) => {
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setPageSize] = useState(10);

  const [dataSource, setDataSource] = useState([]);
  const [currentRecord, setCurrentRecord] = useState({});
  const [assertValueOpen, setAssertValueOpen] = useState(false);
  const [inputValueOpen, setInputValueOpen] = useState(false);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    pageChange(currents, pageSize);
  }, [currents, pageSize]);

  useImperativeHandle(ref, () => {
    return {
      getTableData,
    };
  });

  // 获取用例数据
  const getTableData = async (params: any) => {
    if (caseId) {
      setLoading(true);
      if (params?.pageNum === 1) setCurrents(1);
      if (params?.pageSize === 10) setPageSize(10);
      try {
        const {data, code} = await getCaseDataAssertListReact({...params, caseId: caseId});
        if (Number(code) === 10000) {
          const newList = data?.list?.map((item: any, index: any) => ({
            ...item,
            index: index,
            key: item?.id
          }));
          setDataSource(newList)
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

  // 更新排序
  const updateTableDataSort = async (data: any) => {
    if (caseId) {
      setLoading(true);

      const buildParam = {
        caseId: caseId,
        ids: data.map((item: any) => item?.id)
      }

      try {
        const {data, code} = await setCaseDataAssertSortReact(buildParam);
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
        const {data, code} = await deleteCaseDataAssertReact(record?.id);
        if (Number(code) === 10000) {
          message.success('删除成功！');
          await getTableData({...getParams()});
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  };

  const defaultColumns = [
    {
      title: '排序',
      dataIndex: 'sort',
      width: 80,
      className: 'drag-visible',
      render: () => <DragHandle/>,
    },
    {
      title: '序号',
      dataIndex: 'index',
      width: 80,
      render: (text: any, record: any, index: any) => index + 1,
    },
    {
      title: '标题',
      dataIndex: 'title',
      editable: false,
      width: 220,
      render: (text: string, record: any) => text ? <BeyondOmission width={'215px'}>{text}</BeyondOmission> : '-',
    },
    {
      title: '来源',
      dataIndex: 'fromType',
      editable: false,
      render: (text: string, record: any) => text ? (CASE_DATA_FILTER_FROM_TYPE_OBJ[text]) : ('-'),
    },
    {
      title: '类型',
      dataIndex: 'type',
      editable: false,
      render: (text: string, record: any) => {
        if (record?.type === 1) {
          return <span className="EntityAppExpr">传值</span>
        } else {
          return <span className="EntityVersionExpr">检查点</span>
        }
      }
    },
    {
      title: '传值名/预期值',
      dataIndex: 'nameOrExpect',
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
      title: '运算符',
      dataIndex: 'operatorLogicDetail',
      editable: false,
      render: (text: string, record: any) => {
        if (record?.operatorLogicDetail?.valueType === 2) {
          return <span style={{color: 'red'}}>{record?.operatorLogicDetail?.value}</span>
        } else if (record?.operatorLogicDetail?.valueType === 1)  {
          return record?.operatorLogicDetail?.value
        } else {
          return '-'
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
              disabled={record?.fromType === 12}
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
    if (record?.type === 1) {
      setCurrentRecord(record);
      setInputValueOpen(true);
    } else {
      setCurrentRecord(record);
      setAssertValueOpen(true);
    }
  }

  const DraggableBodyRow: React.FC<any> = ({className, style, ...restProps}) => {
    // function findIndex base on Table rowKey props and should always be a right array index
    const index = dataSource.findIndex((x: any) => x.index === restProps['data-row-key']);
    return <SortableItem index={index} {...restProps} />;
  };

  const DraggableContainer = (props: SortableContainerProps) => (
    <SortableBody
      useDragHandle
      disableAutoscroll
      helperClass="row-dragging"
      onSortEnd={onSortEnd}
      {...props}
    />
  );

  const onSortEnd = ({oldIndex, newIndex}: SortEnd) => {
    if (oldIndex !== newIndex) {
      const newData = arrayMoveImmutable(dataSource.slice(), oldIndex, newIndex).filter(
        (el: DataType) => !!el,
      );
      console.log('Sorted items: ', newData);
      updateTableDataSort(newData)
      setDataSource(newData)
    }
  };

  const items = [
    {label: '新增传值', key: '1'}, // 菜单项务必填写 key
    {label: '新增检查点', key: '2'},
  ];

  const onClick: MenuProps['onClick'] = ({ key }) => {
    if (key === '1') {
      setCurrentRecord({});
      setInputValueOpen(true);
    } else {
      setCurrentRecord({});
      setAssertValueOpen(true);
    }
  };

  const getParams = () => {
    return {
      pageSize,
      pageNum: 1,
    };
  };

  const pageChange: any = (page: any, pageSize: any) => {
    const params = getParams();
    setCurrents(page);
    setPageSize(pageSize);
    getTableData({
      ...params,
      pageNum: page,
      pageSize: pageSize,
    });
  };

  return (
    <div>
      {/*<Dropdown menu={{items, onClick}} placement="bottomLeft">*/}
      {/*  <a onClick={e => e.preventDefault()}>*/}
      {/*    <Button type="primary" style={{marginBottom: 16}}>*/}
      {/*      <Space>*/}
      {/*        新增*/}
      {/*        <DownOutlined rev={undefined}/>*/}
      {/*      </Space>*/}
      {/*    </Button>*/}
      {/*  </a>*/}
      {/*</Dropdown>*/}
      <TmplPassValueModel
        inputValueOpen={inputValueOpen}
        setInputValueOpen={setInputValueOpen}
        caseId={caseId}
        currentRecord={currentRecord}
        getTableData={getTableData}
        reqData={reqData}
      />
      <AmisAssertValueModel
        assertValueOpen={assertValueOpen}
        setAssertValueOpen={setAssertValueOpen}
        caseId={caseId}
        currentRecord={currentRecord}
        getTableData={getTableData}
        reqData={reqData}
      />
      <Table
        loading={loading}
        dataSource={dataSource}
        // @ts-ignore
        columns={defaultColumns}
        rowKey={'index'}
        components={{
          body: {
            wrapper: DraggableContainer,
            row: DraggableBodyRow,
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
    </div>
  );
}


export default forwardRef(TmplAssertData);
