/* eslint-disable import/namespace */
/* eslint-disable react-hooks/exhaustive-deps */
/* eslint-disable @typescript-eslint/no-unused-vars */
import {
  CloseOutlined,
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
  editMockInterface,
  getListMockInterface
} from '@/service/standardMock';

import {
  APPSOURCE,
  APPSOURCEKEY,
  ERRORTEXT, INTERFACE_SOURCE, INTERFACESOURCEKEY,
  SWITCHFLAG,
  SWITCHFLAGKEY
} from '../../constant';
import {APICOLOR} from "@/pages/task/constant";
import BeyondOmission from "@/pages/task/components/beyond-omission";
import {splicingCaseNumber} from "@/pages/task/utils";

const MockInterfaceTable = (props: any, ref: any) => {
  const configRef = useRef<any>();
  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setPageSize] = useState<number>(10);
  const [switchFlagFilter, setSwitchFlagFilter] = useState<any>(null);
  const [switchFlagFilters, setSwitchFlagFilters] = useState<any>(SWITCHFLAG);
  const [sourceFilter, setSourceFilter] = useState<any>(null);
  const [sourceFilters, setSourceFilters] = useState<any>(INTERFACE_SOURCE);


  const [domainCodeFilter, setDomainCodeFilter] = useState<any>(null);

  const [scrollX, setScrollX] = useState<number>(0);
  const [sorter, setSorter] = useState<any>({});
  const [queryType, setQueryType] = useState<string>('ALL');


  const {mockInterfaceListData, setMockInterfaceListData} = useModel(
    'useMockInterfaceListData',
    (model) => {
      const fromBackPages = [
        '/standard/mock/interface/list/:appId'
      ];
      // const path = getPreviousRoute()?.path;
      return {
        mockInterfaceListData: model.mockInterfaceListData,
        setMockInterfaceListData: model.setMockInterfaceListData,
      };
    },
  );

  const getTableList = async (params: any) => {
    setLoading(true);
    if (params?.pageNum === 1) setCurrents(1);
    try {
      const res = await getListMockInterface({...params, env: props?.mockEnv, applicationId: props?.applicationId});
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
      name: formValues?.name?.trim() || undefined,
      url: formValues?.url?.trim() || undefined,
      updatedBy: formValues?.updatedBy || undefined,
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
    if (mockInterfaceListData) {
      props.searchForm?.setFieldsValue(mockInterfaceListData);
      setSwitchFlagFilter(mockInterfaceListData.switchFlag?.split(','));
      setSourceFilter(mockInterfaceListData.source?.split(','));
      setSorter({
        direct: mockInterfaceListData.direct,
        sortBy: mockInterfaceListData.sortBy,
      });
      setCurrents(mockInterfaceListData.pageNum || 1);
      setPageSize(mockInterfaceListData.pageSize || 10);
      setQueryType(mockInterfaceListData.queryType || 'ALL');
    }
    getTableList(mockInterfaceListData?.pageNum ? mockInterfaceListData : getParams());
  }, [mockInterfaceListData]);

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

  const switchMockInterface = (params: any) => {
    const buildParams = {
      id: params?.id,
      switchFlag: params?.switchFlag === 1 ? 0 : 1,
      applicationId: params?.applicationId
    }
    onActionChange(buildParams)
  }

  const onActionChange = async (params: any) => {
    try {
      const {code, message} = await editMockInterface(params)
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
    props?.setRowRecord(record);
  }

  const delMockInterface = (params: any) => {
    const buildParams = {
      id: params?.id,
      applicationId: params?.applicationId,
      isDel: 1
    }
    onActionChange(buildParams)
  };

  const goToDetail = (record: any, activeTab = 'tab1') => {
    cacheQueryParams();
    history.push(
      props?.activeTabKey ? `/standard/mock/scene/list/${record?.applicationId}/${record.id}?env=${props?.mockEnv}&appName=${record?.appName}&activeTabKey=${props?.activeTabKey}`
      : `/standard/mock/scene/list/${record?.applicationId}/${record.id}?env=${props?.mockEnv}&appName=${record?.appName}`
    );
  };

  const clickMockInterfaceAddrModel = (record: any) => {
    props?.setIsInterfaceAddrModelOpen(true);
    props?.setRowRecord(record);
  }

  const clickMockInterfaceLogModel = (record: any) => {
    props?.setIsInterfaceLogModelOpen(true);
    props?.setCurrentRecord(record);
  }

  const cacheQueryParams = () => {
    setMockInterfaceListData({
      ...getParams(),
      pageNum: currents,
      domainCodeFilter,
      queryType,
    });
  };


  const columns: any = [
    {
      title: '序号',
      key: 'index',
      dataIndex: 'index',
      width: '80px',
      render: (text: any, record: any, index: any) => index + 1,
    },
    {
      title: '接口名称',
      key: 'name',
      width: '200px',
      dataIndex: 'name',
    },
    {
      title: '路径',
      key: 'url',
      width: '240px',
      dataIndex: 'url',
      // render: (text: string) =>
      //   text ? <BeyondOmission width={220}>{text}</BeyondOmission> : '-',
    },
    {
      title: '方法',
      key: 'method',
      width: '100px',
      dataIndex: 'method',
      render: (text: string, record: any) => <Tag style={APICOLOR[record?.method]}>{record?.method}</Tag>,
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
                                                     onChange={() => switchMockInterface(record)}/>,
    },
    {
      title: (
        // @ts-ignore
        <div style={{display: 'flex', align: 'center'}}>
          <span>接口来源</span>
        </div>
      ),
      key: 'source',
      width: '120px',
      filters: sourceFilters,
      filteredValue: sourceFilter,
      dataIndex: 'source',
      filterIcon: SearchIcon,
      render: (text: any) => <div>{INTERFACESOURCEKEY[text]}</div>,
    },
    {
      title: '日志',
      key: 'method',
      width: '100px',
      dataIndex: 'method',
      render: (text: string, record: any) => <div>
        <Button
          type="dashed" className="operation-button" size="small"
          onClick={() => clickMockInterfaceLogModel(record)}
        >
          接口日志
        </Button>
      </div>,
    },
    // {
    //   title: 'Mock地址',
    //   key: 'method',
    //   width: '100px',
    //   dataIndex: 'method',
    //   render: (text: string, record: any) => <div>
    //     <Button
    //       type="dashed" className="operation-button" size="small"
    //       onClick={() => clickMockInterfaceAddrModel(record)}
    //     >
    //       Mock地址
    //     </Button>
    //   </div>,
    // },
    {
      title: '所属应用',
      key: 'appName',
      width: '100px',
      dataIndex: 'appName',
      render: (text: any) =>
        text ? <BeyondOmission width={98}>{text}</BeyondOmission> : '-',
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
          <Tooltip
            title="编辑"
            open={false}
            getPopupContainer={() => configRef.current || document.body}
            destroyTooltipOnHide
          >
            <Button
              type="link"
              className="operation-button"
              onClick={() => editMockApp(record)}
            >
              <span
                style={{
                  color: '#1d78f8',
                  cursor: 'pointer',
                }}
              >
                编辑
              </span>
            </Button>
          </Tooltip>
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
            onConfirm={() => delMockInterface(record)}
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

export default forwardRef(MockInterfaceTable);
