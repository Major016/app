/* eslint-disable import/namespace */
/* eslint-disable react-hooks/exhaustive-deps */
/* eslint-disable @typescript-eslint/no-unused-vars */
import {
  CloseOutlined,MenuOutlined
} from '@ant-design/icons';
import {
  Button,
  Col,
  message as Message,
  Switch,
  Row,
  Table,
  Tag,
  Tooltip,
  Popconfirm
} from 'antd';
import type {TablePaginationConfig} from 'antd/es/table';
import type {FilterValue} from 'antd/es/table/interface';
import moment from 'moment';
import type {SortableContainerProps, SortEnd} from 'react-sortable-hoc';
import {arrayMoveImmutable} from 'array-move';
import {SortableContainer, SortableElement, SortableHandle} from 'react-sortable-hoc';
import React, {
  forwardRef,
  useEffect,
  useImperativeHandle,
  useRef,
  useState,
} from 'react';
import {history, useModel} from 'umi';
import {DATE_FORMAT_S} from '@/common';
import {SearchIcon} from '@/components/searchIcon';
import {
  editMockScene, getListMockScene, setMockSceneSort
} from '@/service/standardMock';
import {getPreviousRoute} from '@/utils/route';

import {
  APPSOURCEKEY,
  ERRORTEXT, ISTIMEOUTKEY, SCENE_SOURCE, SCENE_SOURCE_KEY,
  SWITCHFLAG,
  SWITCHFLAGKEY
} from '../../constant';
import BeyondOmission from "@/pages/task/components/beyond-omission";
import {DataType} from "@/pages/case/type";

const DragHandle = SortableHandle(() => <MenuOutlined style={{cursor: 'grab', color: '#999'}} rev={undefined}/>);
const SortableItem = SortableElement((props: any) => <tr {...props} />);
const SortableBody = SortableContainer((props: any) => <tbody {...props} />);

const MockSceneTable = (props: any, ref: any) => {
  const configRef = useRef<any>();
  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setPageSize] = useState<number>(10);
  const [switchFlagFilter, setSwitchFlagFilter] = useState<any>(null);
  const [switchFlagFilters, setSwitchFlagFilters] = useState<any>(SWITCHFLAG);
  const [sourceFilter, setSourceFilter] = useState<any>(null);
  const [sourceFilters, setSourceFilters] = useState<any>(SCENE_SOURCE);


  const [domainCodeFilter, setDomainCodeFilter] = useState<any>(null);

  const [scrollX, setScrollX] = useState<number>(0);
  const [sorter, setSorter] = useState<any>({});
  const [queryType, setQueryType] = useState<string>('ALL');


  const {mockSceneListData, setMockSceneListData} = useModel(
    'useMockSceneListData',
    (model) => {
      const fromBackPages = [
        '/standard/mock/interface/list/:appId'
      ];
      const path = getPreviousRoute()?.path;
      return {
        mockSceneListData: model.mockSceneListData,
        setMockSceneListData: model.setMockSceneListData,
      };
    },
  );

  const getTableList = async (params: any) => {
    setLoading(true);
    if (params?.pageNum === 1) setCurrents(1);
    try {
      const res = await getListMockScene(
        params?.sortBy ? {...params, env: props?.mockEnv, interfaceId: props?.interfaceId}
          : {...params, sortBy: 'priority', direct: 'asc', env: props?.mockEnv, interfaceId: props?.interfaceId}
      );
      if (Number(res.code) === 10000) {
        setDatasource(res?.data?.list || []);
        setTotals(res?.data?.total);
      } else {
        Message.error(res?.message || ERRORTEXT);
      }
    } catch (error) {
      /* empty */
    } finally {
      setLoading(false);
    }
  };
  const onChange = (e: any, type?: string) => {
    if (type === 'delAll') return;
    const params = {
      ...getParams(),
      favoriteFlag: e?.target?.checked || undefined,
    };
    getTableList(params);
  };

  const pageChange = (
    page: React.SetStateAction<number>,
    pageSizes: number,
  ) => {
    if (currents === page && pageSize === pageSizes) return;
    const params = getParams();
    setCurrents(page);
    setPageSize(pageSizes);
    getTableList({...params, pageSize: pageSizes, pageNum: page});
  };

  const handleTableChange: any = (
    pagination: TablePaginationConfig,
    filters: Record<string, FilterValue>,
    newSorter: any,
    extra: any,
  ) => {
    if (extra.action === 'filter') {
      const param = {
        ...getParams(),
        switchFlag: filters?.switchFlag?.length
          ? filters.switchFlag.join(',')
          : undefined,
        source: filters?.source?.length
          ? filters.source.join(',')
          : undefined,
      };
      setSwitchFlagFilter(filters?.switchFlag);
      setSourceFilter(filters?.source);
      getTableList(param);
    } else if (extra.action === 'sort') {
      let dateType = null;
      if (newSorter.order === 'ascend') {
        dateType = 'ASC';
      } else if (newSorter.order === 'descend') {
        dateType = 'DESC';
      } else {
        dateType = undefined;
      }
      const mapSorter = {
        direct: dateType,
        sortBy: dateType ? newSorter?.columnKey : undefined,
      };
      const param = {
        ...getParams(),
        ...mapSorter,
      };
      setSorter(mapSorter);
      getTableList(param);
    }
  };

  const delData = (type: string) => {
    if (type === 'switchFlag') {
      setSwitchFlagFilter([]);
      const params = {
        ...getParams(),
        switchFlag: undefined,
      };
      getTableList(params);
    }
    if (type === 'source') {
      setSourceFilter([]);
      const params = {
        ...getParams(),
        source: undefined,
      };
      getTableList(params);
    }
  };
  const delAll = () => {
    setSwitchFlagFilter([]);
    setSourceFilter([]);
    onChange({target: {checked: false}}, 'delAll');
    const params = {
      ...getParams(),
      switchFlag: undefined,
      source: undefined,
    };
    getTableList(params);
  };
  const selectList = (dataList: any, objKey: string) => {
    if (!dataList?.length) return '';
    return (
      <Tag className="tag" color="#e9f0fe">
        {objKey === 'switchFlag' ? '开关' : ''}
        {objKey === 'source' ? '来源' : ''}：
        {dataList
          .map((item: string) => {
            if (objKey === 'switchFlag') return SWITCHFLAGKEY[item];
            if (objKey === 'source') return APPSOURCEKEY[item];
            return '';
          })
          .join('、')}
        <CloseOutlined
          className="delIcon"
          onClick={() => {
            delData(objKey);
          }}
          rev={undefined}
        />
      </Tag>
    );
  };
  const isEmpty = () => {
    return !(!switchFlagFilter?.length && !sourceFilter?.length);
  };

  const getParams = () => {
    const formValues = props.searchForm?.getFieldsValue();
    return {
      scene: formValues?.scene?.trim() || undefined,
      statusCode: formValues?.statusCode?.trim() || undefined,
      owner: formValues?.owner || undefined,
      source: sourceFilter?.length ? sourceFilter.join(',') : undefined,
      switchFlag: switchFlagFilter?.length ? switchFlagFilter.join(',') : undefined,
      pageSize: pageSize || 10,
      pageNum: 1,
      direct: sorter.direct,
      sortBy: sorter.sortBy,
      queryType,
    };
  };

  const onQuery = (params = {}) => {
    const param = {
      ...getParams(),
      ...params,
    };
    getTableList({...param});
  };

  const onRefresh = () => {
    getTableList({...getParams(), pageNum: currents});
  };

  useImperativeHandle(ref, () => ({
    onQuery,
    onRefresh,
    cacheQueryParams,
  }));


  useEffect(() => {
    if (mockSceneListData) {
      props.searchForm?.setFieldsValue(mockSceneListData);
      setSwitchFlagFilter(mockSceneListData.switchFlag?.split(','));
      setSourceFilter(mockSceneListData.source?.split(','));
      setSorter({
        direct: mockSceneListData.direct,
        sortBy: mockSceneListData.sortBy,
      });
      setCurrents(mockSceneListData.pageNum || 1);
      setPageSize(mockSceneListData.pageSize || 10);
      setQueryType(mockSceneListData.queryType || 'ALL');
    }
    getTableList(mockSceneListData?.pageNum ? mockSceneListData : getParams());
  }, [mockSceneListData]);

  const handleDataSort = (value: any, columnKey: string) => {
    if (value.sortBy === columnKey) {
      if (value.direct === 'ASC') {
        return 'ascend';
      } else if (value.direct === 'DESC') {
        return 'descend';
      } else {
        return undefined;
      }
    }
    return undefined;
  };

  const switchMockScene = (params: any) => {
    const buildParams = {
      id: params?.id,
      switchFlag: params?.switchFlag === 1 ? 0 : 1,
      interfaceId: props?.interfaceId
    }
    onActionChange(buildParams)
  }

  const onActionChange = async (params: any) => {
    try {
      const {code, message} = await editMockScene(params)
      if (Number(code) === 10000) {
        Message.success('操作成功');
        onRefresh();
      } else {
        Message.error(message || ERRORTEXT);
      }
    } catch (err) {
    }
  };

  const editMockApp = (record: any) => {
    props?.setIsModalOpen(true);
    console.log(record);
    props?.setRowRecord(record);
  }

  const delMockScene = (params: any) => {
    const buildParams = {
      id: params?.id,
      interfaceId: props?.interfaceId,
      isDel: 1
    }
    onActionChange(buildParams)
  };

  const goToDetail = (record: any, activeTab = 'tab1') => {
    cacheQueryParams();
    history.push(
      props?.activeTabKey ? `/standard/mock/scene/detail/${record?.applicationId}/${record?.interfaceId}/${record.id}/${props?.mockEnv}?env=${props?.mockEnv}&appName=${record?.appName}&source=${record?.source}&activeTabKey=${props?.activeTabKey}` :
        `/standard/mock/scene/detail/${record?.applicationId}/${record?.interfaceId}/${record.id}/${props?.mockEnv}?env=${props?.mockEnv}&appName=${record?.appName}&source=${record?.source}`
    );
  };

  const clickMockInterfaceAddrModel = (record: any) => {
    props?.setIsInterfaceAddrModelOpen(true);
    props?.setRowRecord(record);
  }


  const clickMockSceneDetailModel = (record: any) => {
    props?.setIsMockSceneDetailModelOpen(true);
    props?.setCurrentRecord(record);
  }

  const cacheQueryParams = () => {
    setMockSceneListData({
      ...getParams(),
      pageNum: currents,
      domainCodeFilter,
      queryType,
    });
  };


  const columns: any = [
    {
      title: '排序',
      dataIndex: 'sort',
      width: 80,
      className: 'drag-visible',
      render: () => <DragHandle/>,
    },
    {
      title: '优先级',
      key: 'priority',
      dataIndex: 'priority',
      width: '80px',
    },
    {
      title: '使用场景',
      key: 'scene',
      width: '200px',
      dataIndex: 'scene',
    },
    {
      title: '状态码',
      key: 'statusCode',
      width: '100px',
      dataIndex: 'statusCode',
      // render: (text: string) =>
      //   text ? <BeyondOmission width={220}>{text}</BeyondOmission> : '-',
    },
    {
      title: '是否超时',
      key: 'isTimeout',
      dataIndex: 'isTimeout',
      width: '100px',
      render: (text: any) => <div>{ISTIMEOUTKEY[text]}</div>,
    },
    {
      title: '等待时间(s)',
      key: 'timeout',
      dataIndex: 'timeout',
      width: '120px',
      render: (text: any, record: any) =>
      text >= 0 ? <div>{text}</div> : '-',
    },
    {
      title: (
        // @ts-ignore
        <div style={{display: 'flex', align: 'center'}}>
          <span>开关</span>
        </div>
      ),
      key: 'switchFlag',
      width: '80px',
      filters: switchFlagFilters,
      filteredValue: switchFlagFilter,
      dataIndex: 'switchFlag',
      filterIcon: SearchIcon,
      render: (text: string, record: any) => <Switch checkedChildren="开启" unCheckedChildren="关闭"
                                                     checked={record?.switchFlag === 1}
                                                     onChange={() => switchMockScene(record)}/>,
    },
    {
      title: (
        // @ts-ignore
        <div style={{display: 'flex', align: 'center'}}>
          <span>应答来源</span>
        </div>
      ),
      key: 'source',
      width: '120px',
      filters: sourceFilters,
      filteredValue: sourceFilter,
      dataIndex: 'source',
      filterIcon: SearchIcon,
      render: (text: any) => <div>{SCENE_SOURCE_KEY[text]}</div>,
    },
    {
      title: '场景配置',
      key: 'method',
      width: '100px',
      dataIndex: 'method',
      render: (text: string, record: any) => <div>
        <Button
          type="dashed" className="operation-button" size="small"
          onClick={() => clickMockSceneDetailModel(record)}
        >
          场景配置
        </Button>
      </div>,
    },
    {
      title: '所属应用',
      key: 'appName',
      width: '100px',
      dataIndex: 'appName',
      render: (text: any) =>
        text ? <BeyondOmission width={98}>{text}</BeyondOmission> : '-',
    },
    {
      title: '所属接口',
      key: 'interfaceName',
      width: '100px',
      dataIndex: 'interfaceName',
      render: (text: any) =>
        text ? <BeyondOmission width={98}>{text}</BeyondOmission> : '-',
    },
    {
      title: '负责人',
      key: 'owner',
      width: '110px',
      dataIndex: 'owner',
      render: (text: string) => <div>{text}</div>,
    },
    {
      title: '更新人',
      key: 'updatedBy',
      width: '110px',
      dataIndex: 'updatedBy',
      render: (text: string) => <div>{text}</div>,
    },
    {
      title: '更新时间',
      key: 'updatedAt',
      dataIndex: 'updatedAt',
      width: '180px',
      sorter: true,
      sortOrder: handleDataSort(sorter, 'updatedAt'),
      render: (text: moment.MomentInput) => {
        const createdAt = text ? moment(text).format(DATE_FORMAT_S) : '';
        return <span>{createdAt}</span>;
      },
    },
    {
      title: '操作',
      key: 'operation',
      fixed: 'right',
      width: '150px',
      render: (record: any) => (
        <div style={{display: 'flex'}}>
          {/*<Tooltip*/}
          {/*  title="编辑"*/}
          {/*  open={false}*/}
          {/*  getPopupContainer={() => configRef.current || document.body}*/}
          {/*  destroyTooltipOnHide*/}
          {/*>*/}
          {/*  <Button*/}
          {/*    type="link"*/}
          {/*    className="operation-button"*/}
          {/*    onClick={() => editMockApp(record)}*/}
          {/*  >*/}
          {/*    <span*/}
          {/*      style={{*/}
          {/*        color: '#1d78f8',*/}
          {/*        cursor: 'pointer',*/}
          {/*      }}*/}
          {/*    >*/}
          {/*      编辑*/}
          {/*    </span>*/}
          {/*  </Button>*/}
          {/*</Tooltip>*/}
          <Tooltip
            title="详情"
            open={false}
            getPopupContainer={() => configRef.current || document.body}
            destroyTooltipOnHide
          >
            <Button
              type="link"
              className="operation-button"
              onClick={() => {
                goToDetail(record);
              }}
            >
              <span
                style={{
                  color: '#1d78f8',
                  cursor: 'pointer',
                }}
              >
                详情
              </span>
            </Button>
          </Tooltip>
          <Popconfirm
            onConfirm={() => delMockScene(record)}
            title="确认要删除吗？"
          >
            <Button
              type="link"
              className="operation-button"
            >
              <span
                style={{
                  color: '#1d78f8',
                  cursor: 'pointer',
                }}
              >
                删除
              </span>
            </Button>
          </Popconfirm>
        </div>
      ),
    },
  ];

  // 更新排序
  const updateTableDataSort = async (data: any) => {
    if (props?.interfaceId) {
      setLoading(true);
      const buildParam = data.map((item: any) => item?.id)
      try {
        const {data, code} = await setMockSceneSort(buildParam);
        if (Number(code) === 10000) {
          Message.success('请求成功！');
          onRefresh();
        }
      } catch (error) {
        setLoading(false);
      }
    }
  };

  const DraggableBodyRow: React.FC<any> = ({className, style, ...restProps}) => {
    // function findIndex base on Table rowKey props and should always be a right array index
    const index = datasource.findIndex((x: any) => x.id === restProps['data-row-key']);
    return <SortableItem index={index} {...restProps} />;
  };

  const onSortEnd = ({oldIndex, newIndex}: SortEnd) => {
    if (oldIndex !== newIndex) {
      const newData = arrayMoveImmutable(datasource.slice(), oldIndex, newIndex).filter(
        (el: DataType) => !!el,
      );
      console.log('Sorted items: ', newData);
      updateTableDataSort(newData)
      setDatasource(newData)
    }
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

  return (
    <div className="dataSource sample-table" ref={configRef}>
      {isEmpty() ? (
        <Row
          className="selectCondition"
          justify="space-between"
          style={{
            fontSize: '14px',
            alignItems: 'center',
            padding: '15px 0',
          }}
        >
          <Col className="formItemLabelInitStyle">已选条件：</Col>
          <Col flex={1}>
            {selectList(switchFlagFilter, 'switchFlag')}
            {selectList(sourceFilter, 'source')}
          </Col>
          <Col style={{cursor: 'pointer', color: '#000'}}>
            <div
              style={{cursor: 'pointer'}}
              onClick={() => {
                delAll();
              }}
            >
              <i
                className="fa fa-refresh"
                aria-hidden="true"
                style={{marginRight: 5}}
              />
              清空
            </div>
          </Col>
        </Row>
      ) : (
        ''
      )}
      <Table
        dataSource={datasource || []}
        columns={columns}
        loading={loading}
        className="tableStyle tableSearchIconStyle"
        scroll={{
          x: scrollX,
        }}
        onChange={handleTableChange}
        rowKey={'id'}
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
          showTotal: (total) => `共 ${total} 条`,
          onChange: (page, pageSizes) => {
            pageChange(page, pageSizes);
          },
          pageSizeOptions: [10, 20, 50, 100],
          showQuickJumper: true,
        }}
      />
    </div>
  );
};

export default forwardRef(MockSceneTable);
