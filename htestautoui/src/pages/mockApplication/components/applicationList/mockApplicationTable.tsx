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
import type { TablePaginationConfig } from 'antd/es/table';
import type { FilterValue } from 'antd/es/table/interface';
import moment from 'moment';
import React, {
  forwardRef,
  useEffect,
  useImperativeHandle,
  useRef,
  useState,
} from 'react';
import { history, useModel } from 'umi';

import { DATE_FORMAT_S } from '@/common';
import { SearchIcon } from '@/components/searchIcon';
import {
  addMockApplication,
  editMockApplication,
  getListMockApplication
} from '@/service/standardMock';
import { getPreviousRoute } from '@/utils/route';

import {
  APPSOURCE,
  APPSOURCEKEY,
  ERRORTEXT,
  SWITCHFLAG,
  SWITCHFLAGKEY
} from '../../constant';

const MockApplicationTable = (props: any, ref: any) => {
  const configRef = useRef<any>();
  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setPageSize] = useState<number>(10);
  const [switchFlagFilter, setSwitchFlagFilter] = useState<any>(null);
  const [switchFlagFilters, setSwitchFlagFilters] = useState<any>(SWITCHFLAG);
  const [sourceFilter, setSourceFilter] = useState<any>(null);
  const [sourceFilters, setSourceFilters] = useState<any>(APPSOURCE);

  const [scrollX, setScrollX] = useState<number>(0);
  const [sorter, setSorter] = useState<any>({});
  const [queryType, setQueryType] = useState<string>('ALL');

  const { mockAppListData, setMockAppListData } = useModel(
    'useMockApplicationListData',
    (model) => {
      const fromBackPages = [
        '/standard/mock/interface/list/:appId'
      ];
      const path = getPreviousRoute()?.path;
      return {
        mockAppListData: model.mockAppListData,
        setMockAppListData: model.setMockAppListData,
      };
    },
  );

  const getTableList = async (params: any) => {
    setLoading(true);
    if (params?.pageNum === 1) setCurrents(1);
    try {
      const res = await getListMockApplication({ ...params, env: props?.mockEnv });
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
    getTableList({ ...params, pageSize: pageSizes, pageNum: page });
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
    onChange({ target: { checked: false } }, 'delAll');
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
      appNameList: formValues?.appNameList || undefined,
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
    getTableList({ ...param });
  };

  const onRefresh = () => {
    getTableList({ ...getParams(), pageNum: currents });
  };

  useImperativeHandle(ref, () => ({
    onQuery,
    onRefresh,
    cacheQueryParams,
  }));


  useEffect(() => {
    if (mockAppListData) {
      props.searchForm?.setFieldsValue(mockAppListData);
      setSwitchFlagFilter(mockAppListData.switchFlag?.split(','));
      setSourceFilter(mockAppListData.source?.split(','));
      setSorter({
        direct: mockAppListData.direct,
        sortBy: mockAppListData.sortBy,
      });
      setCurrents(mockAppListData.pageNum || 1);
      setPageSize(mockAppListData.pageSize || 10);
      setQueryType(mockAppListData.queryType || 'ALL');
    }
    getTableList(mockAppListData?.pageNum ? mockAppListData : getParams());
  }, [mockAppListData]);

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

  const switchMockApp = (params: any) => {
    const buildParams = {
      id: params?.id,
      switchFlag: params?.switchFlag === 1 ? 0 : 1,
      env:  params?.env,
    }
    onActionChange(buildParams)
  }

  const onActionChange = async (params: any) => {
    try {
      const {code, message} = await editMockApplication(params)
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

  const delMockApp = (params: any) => {
    const buildParams = {
      id: params?.id,
      env:  params?.env,
      isDel: 1
    }
    onActionChange(buildParams)
  };

  const goToDetail = (record: any, activeTab = 'tab1') => {
    cacheQueryParams();
    console.log(mockAppListData, "aaaaaa")
    history.push(
      `/standard/mock/interface/list/${record.id}?env=${record?.env}&appName=${record?.appName}`,
    );
  };

  const cacheQueryParams = () => {
    console.log(getParams(), "aaaaaa")
    setMockAppListData({
      ...getParams(),
      pageNum: currents,
      switchFlagFilter,
      sourceFilter,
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
      title: '标题',
      key: 'name',
      width: '250px',
      dataIndex: 'name',
    },
    {
      title: '应用名',
      key: 'appName',
      width: '200px',
      dataIndex: 'appName',
    },
    {
      title: '环境',
      key: 'env',
      width: '80px',
      dataIndex: 'env',
    },
    {
      title: (
        // @ts-ignore
        <div style={{ display: 'flex', align: 'center' }}>
          <span>开关</span>
        </div>
      ),
      key: 'switchFlag',
      width: '80px',
      filters: switchFlagFilters,
      filteredValue: switchFlagFilter,
      dataIndex: 'switchFlag',
      filterIcon: SearchIcon,
      render: (text: string, record: any) => <Switch checkedChildren="开启" unCheckedChildren="关闭" checked={record?.switchFlag === 1} onChange={() => switchMockApp(record)}/>,
    },
    {
      title: (
        // @ts-ignore
        <div style={{ display: 'flex', align: 'center' }}>
          <span>应用来源</span>
        </div>
      ),
      key: 'source',
      width: '120px',
      filters: sourceFilters,
      filteredValue: sourceFilter,
      dataIndex: 'source',
      filterIcon: SearchIcon,
      render: (text: any) => <div>{APPSOURCEKEY[text]}</div>,
    },
    {
      title: '更新人',
      key: 'updatedBy',
      width: '110px',
      dataIndex: 'updatedBy',
      render: (text: string) => <div>{text}</div>,
    },
    {
      title: '创建时间',
      key: 'createdAt',
      dataIndex: 'createdAt',
      width: '180px',
      sorter: true,
      sortOrder: handleDataSort(sorter, 'createdAt'),
      render: (text: moment.MomentInput) => {
        const createdAt = text ? moment(text).format(DATE_FORMAT_S) : '';
        return <span>{createdAt}</span>;
      },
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
        <div style={{ display: 'flex' }}>
          <Tooltip
            title="编辑"
            open={false}
            getPopupContainer={() => configRef.current || document.body}
            destroyTooltipOnHide
          >
            <Button
              type="link"
              className="operation-button"
              onClick={()=> editMockApp(record)}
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
            onConfirm={() => delMockApp(record)}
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
          <Col style={{ cursor: 'pointer', color: '#000' }}>
            <div
              style={{ cursor: 'pointer' }}
              onClick={() => {
                delAll();
              }}
            >
              <i
                className="fa fa-refresh"
                aria-hidden="true"
                style={{ marginRight: 5 }}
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

export default forwardRef(MockApplicationTable);
