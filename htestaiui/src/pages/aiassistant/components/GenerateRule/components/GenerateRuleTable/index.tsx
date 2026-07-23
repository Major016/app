import {CloseOutlined, LikeOutlined, DislikeOutlined, LikeFilled, DislikeFilled} from '@ant-design/icons';
import {Button, Col, message as Message, Row, Table, Tag, Tooltip, Popconfirm} from 'antd';
import type {TablePaginationConfig} from 'antd/es/table';
import type {FilterValue} from 'antd/es/table/interface';
import moment from 'moment';
import React, {forwardRef, useEffect, useImperativeHandle, useRef, useState} from 'react';
import {useModel} from 'umi';
import {DATE_FORMAT_S} from '@/common';
import {
  acceptGenerateRuleById,
  delGenerateRuleById,
  editMockInterface,
  getListGenerateRuleList
} from '@/service/aiassistant';
import {
  ERRORTEXT,
  RULE_ACCEPT_ENUM, RULE_ACCEPT_OBJ,
  RULE_PRIORITY_ENUM,
  RULE_PRIORITY_OBJ,
  RULE_TYPE_ENUM,
  RULE_TYPE_OBJ
} from "@/pages/aiassistant/constant";
import BeyondOmission from "@/components/beyond-omission";
import {SearchIcon} from "@/components/searchIcon";


const GenerateRuleTable = (props: any, ref: any) => {
  const configRef = useRef<any>();
  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setPageSize] = useState<number>(10);

  const [ruleTypeFilter, setRuleTypeFilter] = useState<any>(null);
  const [ruleTypeFilters, setRuleTypeFilters] = useState<any>(RULE_TYPE_ENUM);

  const [rulePriorityFilter, setRulePriorityFilter] = useState<any>(null);
  const [rulePriorityFilters, setRulePriorityFilters] = useState<any>(RULE_PRIORITY_ENUM);

  const [ruleAcceptFilter, setRuleAcceptFilter] = useState<any>(null);
  const [ruleAcceptFilters, setRuleAcceptFilters] = useState<any>(RULE_ACCEPT_ENUM);


  const [scrollX, setScrollX] = useState<number>(0);
  const [sorter, setSorter] = useState<any>({});
  const [queryType, setQueryType] = useState<string>('ALL');


  const {chatGenerateRuleListData, setChatGenerateRuleListData} = useModel(
    'useChatGenerateRuleListData',
    (model) => {
      return {
        chatGenerateRuleListData: model.chatGenerateRuleListData,
        setChatGenerateRuleListData: model.setChatGenerateRuleListData,
      };
    },
  );

  const getTableList = async (params: any) => {
    setLoading(true);
    if (params?.pageNum === 1) setCurrents(1);
    try {
      const res = await getListGenerateRuleList({...params});
      if (Number(res.code) === 200) {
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
        ruleType: filters?.ruleType?.length
          ? filters.ruleType.join(',')
          : undefined,
        rulePriority: filters?.rulePriority?.length
          ? filters.rulePriority.join(',')
          : undefined,
        ruleAccept: filters?.ruleAccept?.length
          ? filters.ruleAccept.join(',')
          : undefined,
      };
      setRuleTypeFilter(filters?.ruleType);
      setRulePriorityFilter(filters?.rulePriority);
      setRuleAcceptFilter(filters?.ruleAccept)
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
    if (type === 'rulePriority') {
      setRulePriorityFilter([]);
      const params = {
        ...getParams(),
        rulePriority: undefined,
      };
      getTableList(params);
    }
    if (type === 'ruleType') {
      setRuleTypeFilter([]);
      const params = {
        ...getParams(),
        ruleType: undefined,
      };
      getTableList(params);
    }
    if (type === 'ruleAccept') {
      setRuleAcceptFilter([]);
      const params = {
        ...getParams(),
        ruleAccept: undefined,
      };
      getTableList(params);
    }
  };
  const delAll = () => {
    setRuleTypeFilter([]);
    setRulePriorityFilter([]);
    setRuleAcceptFilter([]);
    onChange({target: {checked: false}}, 'delAll');
    const params = {
      ...getParams(),
      ruleType: undefined,
      rulePriority: undefined,
      ruleAccept: undefined,
    };
    getTableList(params);
  };
  const selectList = (dataList: any, objKey: string) => {
    console.log(objKey, "ooooo")
    if (!dataList?.length) return '';

    return (
      <Tag className="tag" color="#e9f0fe">
        {objKey === 'ruleType' ? '规则类型' : ''}
        {objKey === 'ruleAccept' ? '规则' : ''}
        {objKey === 'rulePriority' ? '优先级' : ''}：
        {dataList
          .map((item: string) => {
            if (objKey === 'ruleType') return RULE_TYPE_OBJ[item];
            if (objKey === 'rulePriority') return RULE_PRIORITY_OBJ[item];
            if (objKey === 'ruleAccept') return RULE_ACCEPT_OBJ[item];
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
    return !(!rulePriorityFilter?.length && !ruleTypeFilter?.length && !ruleAcceptFilter?.length);
  };

  const getParams = () => {
    const formValues = props.searchForm?.getFieldsValue();
    return {
      ruleDesc: formValues?.ruleDesc?.trim() || undefined,
      createdBy: formValues?.createdBy || undefined,
      messageKey: formValues?.messageKey || undefined,
      ruleType: ruleTypeFilter?.length ? ruleTypeFilter.join(',') : undefined,
      rulePriority: rulePriorityFilter?.length ? rulePriorityFilter.join(',') : undefined,
      ruleAcceptFilter: ruleAcceptFilter?.length ? ruleAcceptFilter.join(',') : undefined,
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
    if (chatGenerateRuleListData) {
      props.searchForm?.setFieldsValue(chatGenerateRuleListData);
      setRuleTypeFilter(chatGenerateRuleListData.ruleType?.split(','));
      setRulePriorityFilter(chatGenerateRuleListData.rulePriority?.split(','));
      setRuleAcceptFilter(chatGenerateRuleListData.ruleAccept?.split(','))
      setSorter({
        direct: chatGenerateRuleListData.direct,
        sortBy: chatGenerateRuleListData.sortBy,
      });
      setCurrents(chatGenerateRuleListData.pageNum || 1);
      setPageSize(chatGenerateRuleListData.pageSize || 10);
      setQueryType(chatGenerateRuleListData.queryType || 'ALL');
    }
    getTableList(chatGenerateRuleListData?.pageNum ? chatGenerateRuleListData : getParams());
  }, [chatGenerateRuleListData]);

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

  const delGenerateRule = async (params: any) => {
    try {
      const {code, message} = await delGenerateRuleById(params)
      if (Number(code) === 200) {
        Message.success('操作成功');
        onRefresh();
      } else {
        Message.error(message || ERRORTEXT);
      }
    } catch (err) {
    }
  };

  const likeRule = async (params: any) => {
    try {
      const {code, message} = await acceptGenerateRuleById(params)
      if (Number(code) === 200) {
        Message.success('操作成功');
        onRefresh();
      } else {
        Message.error(message || ERRORTEXT);
      }
    } catch (err) {
    }
  };

  const getRuleLikedIcon = (text: any) => {
    // 兼容多种可能的后端字段
    if (text === 0) {
      return <LikeOutlined style={{color: '#8d8d8c', fontSize: 17}} rev={undefined}/>
    } else if (text === 1) {
      return <LikeFilled style={{color: '#1677ff', fontSize: 17}} rev={undefined}/>
    }
  };

  const cacheQueryParams = () => {
    setChatGenerateRuleListData({
      ...getParams(),
      pageNum: currents,
      ruleTypeFilter,
      rulePriorityFilter,
      ruleAcceptFilter,
      queryType,
    });
  };


  const columns: any = [
    {
      title: (
        // @ts-ignore
        <div style={{display: 'flex', align: 'center'}}>
          <span>采纳</span>
        </div>
      ),
      key: 'ruleAccept',
      width: '80px',
      filters: ruleAcceptFilters,
      filteredValue: ruleAcceptFilter,
      dataIndex: 'ruleAccept',
      filterIcon: SearchIcon,
      render: (text: any, record: any) => {
        return (
          <Button
            type="link"
            className="operation-button"
            onClick={() => likeRule(record)}
          >
            {getRuleLikedIcon(text)}
          </Button>
        );
      },
    },
    {
      title: '序号',
      key: 'indexNum',
      dataIndex: 'indexNum',
      width: '80px'
    },
    {
      title: '功能点名',
      key: 'featureName',
      dataIndex: 'featureName',
      width: '120px',
      render: (text: string) =>
        text ? <BeyondOmission width={280}>{text}</BeyondOmission> : '-',
    },
    {
      title: '规则描述',
      key: 'ruleDesc',
      dataIndex: 'ruleDesc',
      width: '300px',
      render: (text: string) =>
        text ? <BeyondOmission width={295}>{text}</BeyondOmission> : '-',
    },
    {
      title: (
        // @ts-ignore
        <div style={{display: 'flex', align: 'center'}}>
          <span>规则类型</span>
        </div>
      ),
      key: 'ruleType',
      width: '130px',
      filters: ruleTypeFilters,
      filteredValue: ruleTypeFilter,
      dataIndex: 'ruleType',
      filterIcon: SearchIcon,
    },
    {
      title: (
        // @ts-ignore
        <div style={{display: 'flex', align: 'center'}}>
          <span>优先级</span>
        </div>
      ),
      key: 'rulePriority',
      width: '100px',
      filters: rulePriorityFilters,
      filteredValue: rulePriorityFilter,
      dataIndex: 'rulePriority',
      filterIcon: SearchIcon,
      render: (text: any) => <div>{RULE_PRIORITY_OBJ[text]}</div>,
    },
    {
      title: '创建人',
      key: 'createdBy',
      dataIndex: 'createdBy',
      width: '100px',
      render: (text: string) => <div>{text || '-'}</div>,
    },
    {
      title: '更新人',
      key: 'updatedBy',
      dataIndex: 'updatedBy',
      width: '100px',
      render: (text: string) => <div>{text || '-'}</div>,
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
      width: '180px',
      render: (record: any) => (
        <div style={{display: 'flex'}}>
          <Tooltip
            title="编辑"
            open={false}
            getPopupContainer={() => configRef.current || document.body}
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
          <Popconfirm
            onConfirm={() => delGenerateRule(record)}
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
            {selectList(ruleTypeFilter, 'ruleType')}
            {selectList(rulePriorityFilter, 'rulePriority')}
            {selectList(ruleAcceptFilter, 'ruleAccept')}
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

export default forwardRef(GenerateRuleTable);
