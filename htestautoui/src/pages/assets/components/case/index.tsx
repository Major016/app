/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  资产查询-用例
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-11-04 11:39:07
 */

import '../../index.less';
import { CloseOutlined } from '@ant-design/icons';
import { Authorized } from '@lattebank/antd-plus';
import { Button, Card, Col, Divider, Form, Input, message,
  Row, Table, Tag, DatePicker, Select
} from 'antd';
import type { TablePaginationConfig } from 'antd/es/table';
import type { FilterValue } from 'antd/es/table/interface';
import React, { useEffect, useRef, useState } from 'react';
import { useLocation, useModel } from 'umi';
import { SearchIcon } from '@/components/searchIcon';
import local from 'antd/lib/date-picker/locale/zh_CN'
import BeyondOmission from '@/pages/task/components/beyond-omission';
import {
  ERRORTEXT,
  TASK_CASE_STATUS_OBJ
} from '@/pages/task/constant';
import {parseTableSearchTimeFormat_S, splicingCaseNumber} from '@/pages/task/utils'
import {getPreviousRoute} from "@/utils/route";
import {getCaseListAll} from "@/service/assets";
import {getListOrg, getListOrgUsers, getListProject, getListScope} from "@/service";
import {
  CASE_ENTITY_TYPE_OBJ,
  CASE_NATURE_ENUM_TEXT,
  CASE_NATURE_OBJ, CASE_PRIORITY_ENUM, CASE_PRIORITY_OBJ,
  CASE_PURPOSE_ENUM_TEXT,
  CASE_PURPOSE_OBJ,
  CASE_STATUS_ENUM,
  CASE_STATUS_STYLE_OBJ,
  CASE_TYPE_EDIT_ENUM_TEXT,
  CASE_TYPE_OBJ,
  ENTITY_TYPE_API
} from "@/pages/case/constant";
import BeyondOmissionOpen from "@/pages/assets/components/beyond-omission";

const AssetsTestCaseTable = ({ checkAuthority }: any) => {
  const location: any = useLocation();
  const addAuth = checkAuthority('variable-edit');
  const configRef = useRef<any>();

  const [nameInput, setNameInput] = useState<any>(undefined);
  const [scopeNameInput, setScopeNameInput] = useState<any>(undefined);
  const [idInput, setIdInput] = useState<any>(undefined);
  const [startTime, setStartTime] = useState<any>(null);
  const [endTime, setEndTime] = useState<any>(null);
  const [owner, setOwner] = useState<any>(null);
  const [org, setOrg] = useState<any>(null);
  const [projectId, setProjectId] = useState<any>(null);
  const [typeFilter, setTypeFilter] = useState<any>([]);
  const [statusFilter, setStatusFilter] = useState<any>([]);
  const [purposeFilter, setPurposeFilter] = useState<any>([]);
  const [natureFilter, setNatureFilter] = useState<any>([]);
  const [priorityFilter, setPriorityFilter] = useState<any>([]);
  const [entityTypeFilter, setEntityTypeFilter] = useState<any>([]);

  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setpageSize] = useState(10);

  const [userList, setUserList] = useState<any>([]);
  const [orgList, setOrgList] = useState<any>([]);
  const [projectList, setProjectList] = useState<any>([]);



  const { searchData, setSearchData } = useModel('useSearchParams', (model) => {
    const fromBackPages = [
      '/dataSetTaskManagement/taskDetail',
    ];
    const path = getPreviousRoute()?.path;
    console.log(path, "path=====")
    /**
     * 监听路由变化，如果是从详情页返回，不清空搜索条件
     */
    return {
      searchData: fromBackPages.indexOf(path) !== -1 ? model?.searchData : {},
      setSearchData: model?.setSearchData,
    };
  });

  useEffect(() => {
    // setTypeFilter()
    getTableList({...getParams()});
    getUserList();
    getOrgList();
    getProjectList();
  }, []);

  const getUserList = async () => {
    const res = await getListOrgUsers();
    if (Number(res.code) === 10000) {
      setUserList(
        res?.data?.map((item: any) => ({
          userName: item?.userName,
          userId: item?.userId,
        }))
      );
    } else {
      message.error(res?.message || ERRORTEXT);
    }
  };

  const getProjectList = async () => {
    const res = await getListProject();
    if (Number(res.code) === 10000) {
      setProjectList(
        res?.data?.map((item: any) => ({
          projectName: item?.projectName,
          projectId: item?.projectId,
        }))
      );
    } else {
      message.error(res?.message || ERRORTEXT);
    }
  };

  const getOrgList = async () => {
    const res = await getListOrg();
    if (Number(res.code) === 10000) {
      setOrgList(
        res?.data?.map((item: any) => ({
          orgName: item?.orgName,
          orgId: item?.orgName,
        }))
      );
    } else {
      message.error(res?.message || ERRORTEXT);
    }
  };

  const getTableList = async (params: any) => {
    setLoading(true);
    if (params?.pageNum === 1) setCurrents(1);
    if (params?.pageSize === 10) setpageSize(10);
    const res = await getCaseListAll(params);
    if (Number(res.code) === 10000) {
      setDatasource(res?.data?.list || []);
      setTotals(res?.data?.total);
      setLoading(false);
    } else {
      setLoading(false);
      message.error(res?.message || ERRORTEXT);
    }
  };

  const tableConfig = {
    pageSize: 10,
    pageNum: 1,
  };

  const columns: any = [
    {
      title: '编号',
      key: 'id',
      dataIndex: 'id',
      width: '70px',
      render: (text: any) =>
        text ? <BeyondOmission width={98}>{splicingCaseNumber(text)}</BeyondOmission> : '-',
    },
    {
      title: '标题',
      key: 'name',
      dataIndex: 'name',
      width: '200px',
      render: (text: string, record: any) =>
        text ? <BeyondOmissionOpen width={198} path={`/htestautoui/#/assets/case/detail/${record?.id}/${record?.type}/${record?.entityType}?activeTab=1`}>{text}</BeyondOmissionOpen> : '-'
    },
    {
      title: '类型',
      key: 'type',
      dataIndex: 'type',
      width: '130px',
      filters: CASE_TYPE_EDIT_ENUM_TEXT,
      filteredValue: typeFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: any, record: any) =>
        text ? ( CASE_TYPE_OBJ[text] ) : ('-'),
    },
    {
      title: '状态',
      key: 'status',
      dataIndex: 'status',
      width: '120px',
      filters: CASE_STATUS_ENUM,
      filteredValue: statusFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: any, record: any) =>
        text >=0 ? (
          <div className="sourceState">
            <div className="sourceStateBox" style={CASE_STATUS_STYLE_OBJ[text]}>
              {TASK_CASE_STATUS_OBJ[text]}
            </div>
          </div>
        ) : (
          '-'
        ),
    },
    {
      title: '用例用途',
      key: 'purpose',
      dataIndex: 'purpose',
      width: '150px',
      filters: CASE_PURPOSE_ENUM_TEXT,
      filteredValue: purposeFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: any, record: any) =>
        text >= 0 ? ( CASE_PURPOSE_OBJ[text] ) : ('-'),
    },
    {
      title: '性质',
      key: 'nature',
      dataIndex: 'nature',
      width: '100px',
      filters: CASE_NATURE_ENUM_TEXT,
      filteredValue: natureFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: any, record: any) =>
        text >= 0 ? ( CASE_NATURE_OBJ[text] ) : ('-'),
    },
    {
      title: '用例等级',
      key: 'priority',
      dataIndex: 'priority',
      width: '150px',
      filters: CASE_PRIORITY_ENUM,
      filteredValue: priorityFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: any, record: any) =>
        text ? ( CASE_PRIORITY_OBJ[text] ) : ('-'),
    },
    {
      title: '测试模块',
      key: 'scopeName',
      dataIndex: 'scopeName',
      width: '120px',
      render: (text: string) =>
        text ? <BeyondOmission width={118}>{text}</BeyondOmission> : '-',
    },
    {
      title: '测试对象',
      key: 'entityType',
      dataIndex: 'entityType',
      width: '150px',
      filters: ENTITY_TYPE_API,
      filteredValue: entityTypeFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: any, record: any) =>
        text >=0 ? ( CASE_ENTITY_TYPE_OBJ[text] ) : ('-'),
    },
    {
      title: '环境',
      key: 'env',
      dataIndex: 'env',
      width: '80px',
      render: (text: string) => <div>{text || '-'}</div>,
    },
    {
      title: '子用例数',
      key: 'subCases',
      dataIndex: 'subCases',
      width: '80px',
      render: (text: string, record: any) =>
        // text ? <BeyondOmission width={78}>{text}</BeyondOmission> : '-',
        text ? <BeyondOmissionOpen width={78} path={`/htestautoui/#/assets/case/detail/${record?.id}/${record?.type}/${record?.entityType}?activeTab=2`}>{text}</BeyondOmissionOpen> : '-'
    },
    {
      title: '负责人',
      key: 'owner',
      dataIndex: 'owner',
      width: '80px',
      render: (text: string) =>
        text ? <BeyondOmission width={78}>{text}</BeyondOmission> : '-',
    },
    {
      title: '负责组',
      key: 'org',
      dataIndex: 'org',
      width: '150px',
      render: (text: string) =>
        text ? <BeyondOmission width={148}>{text}</BeyondOmission> : '-',
    },
    {
      title: '产品',
      key: 'projectName',
      dataIndex: 'projectName',
      width: '80px',
      render: (text: string) =>
        text ? <BeyondOmission width={78}>{text}</BeyondOmission> : '-',
    },
    {
      title: '更新时间',
      key: 'updatedAt',
      dataIndex: 'updatedAt',
      width: '150px',
      render: (text: string) =>
        text ? <BeyondOmission width={148}>{text}</BeyondOmission> : '-',
    },
  ];

  const handleTableChange: any = (
    pagination: TablePaginationConfig,
    filters: Record<string, FilterValue>,
    sorter: any,
    extra: any,
  ) => {
    setSearchData({
      variableSearch: {
        ...getParams(),
        statusList: filters?.status?.length ? filters.status : undefined,
        typeList: filters?.type?.length ? filters.type : undefined,
        purposeList: filters?.purpose?.length ? filters.purpose : undefined,
        natureList: filters?.nature?.length ? filters.nature : undefined,
        priorityList: filters?.priority?.length ? filters.priority : undefined,
        entityTypeList: filters?.entityType?.length ? filters.entityType : undefined,
        pageNum: pagination.current,
        pageSize: pagination.pageSize,
      },
    });
    if (extra.action === 'paginate') {
      const params = getParams();
      setCurrents(pagination.current || 1);
      setpageSize(pagination.pageSize || 10);
      getTableList({
        ...params,
        pageSize: pagination?.pageSize,
        pageNum: pagination?.current,
      });
    }
    if (extra.action === 'filter') {
      const param = {
        ...getParams(),
        statusList: filters?.status?.length ? filters.status : undefined,
        typeList: filters?.type?.length ? filters.type : undefined,
        purposeList: filters?.purpose?.length ? filters.purpose : undefined,
        natureList: filters?.nature?.length ? filters.nature : undefined,
        priorityList: filters?.priority?.length ? filters.priority : undefined,
        entityTypeList: filters?.entityType?.length ? filters.entityType : undefined,
      };
      setTypeFilter(filters?.type);
      setStatusFilter(filters?.status);
      setPurposeFilter(filters?.purpose);
      setNatureFilter(filters?.nature);
      setPriorityFilter(filters?.priority);
      setEntityTypeFilter(filters?.entityType);
      getTableList({ ...param, ...tableConfig });
    }
  };

  const delData = (type: string) => {
    if (type === 'type') {
      setTypeFilter([]);
      const params = {
        ...getParams(),
        typeList: undefined,
      };
      getTableList(params);
    }
    if (type === 'status') {
      setStatusFilter([]);
      const params = {
        ...getParams(),
        statusList: undefined,
      };
      getTableList(params);
    }
    if (type === 'purpose') {
      setPurposeFilter([]);
      const params = {
        ...getParams(),
        purposeList: undefined,
      };
      getTableList(params);
    }
    if (type === 'nature') {
      setNatureFilter([]);
      const params = {
        ...getParams(),
        natureList: undefined,
      };
      getTableList(params);
    }
    if (type === 'priority') {
      setPriorityFilter([]);
      const params = {
        ...getParams(),
        priorityList: undefined,
      };
      getTableList(params);
    }
    if (type === 'entityType') {
      setEntityTypeFilter([]);
      const params = {
        ...getParams(),
        entityTypeList: undefined,
      };
      getTableList(params);
    }
  };

  const delAll = () => {
    setStatusFilter([]);
    setTypeFilter([]);
    setPurposeFilter([]);
    setNatureFilter([]);
    setPriorityFilter([]);
    setEntityTypeFilter([]);
    const params = {
      ...getParams(),
      status: undefined,
      statusList: undefined,
      type: undefined,
      typeList: undefined,
      purpose: undefined,
      purposeList: undefined,
      nature: undefined,
      natureList: undefined,
      priority: undefined,
      priorityList: undefined,
      entityType: undefined,
      entityTypeList: undefined,
    };
    getTableList(params);
  };

  const selectList = (dataList: any, objKey: string) => {
    if (!dataList?.length) return '';
    console.log(dataList, objKey)
    return (
      <Tag className="tag" color="#e9f0fe">
        {objKey === 'type' ? '类型' : ''}
        {objKey === 'status' ? '状态' : ''}
        {objKey === 'purpose' ? '用例用途' : ''}
        {objKey === 'nature' ? '用例性质' : ''}
        {objKey === 'priority' ? '用例等级' : ''}
        {objKey === 'entityType' ? '测试对象' : ''}：
        {dataList
          .map((item: any) =>
            {
              if (objKey === 'type') return CASE_TYPE_OBJ[item];
              if (objKey === 'status') return TASK_CASE_STATUS_OBJ[item];
              if (objKey === 'purpose') return CASE_PURPOSE_OBJ[item];
              if (objKey === 'nature') return CASE_NATURE_OBJ[item];
              if (objKey === 'priority') return CASE_PRIORITY_OBJ[item];
              if (objKey === 'entityType') return CASE_ENTITY_TYPE_OBJ[item];
              return item;
            }
          )
          .join('、')}
        <CloseOutlined
          className="delIcon"
          onClick={() => {
            delData(objKey);
          }} rev={undefined} />
      </Tag>
    );
  };
  const isEmpty = () => {
    if (!typeFilter?.length && !statusFilter?.length && !purposeFilter?.length && !natureFilter?.length && !priorityFilter?.length && !entityTypeFilter?.length) {
      return false;
    }
    return true;
  };

  const getParams = () => {
    return {
      name: nameInput?.trim() || undefined,
      id: idInput?.trim() || undefined,
      owner: owner || undefined,
      org: org || undefined,
      projectId: projectId || undefined,
      scopeName: scopeNameInput?.trim() || undefined,
      startTime: parseTableSearchTimeFormat_S(startTime) || undefined,
      endTime: parseTableSearchTimeFormat_S(endTime) || undefined,
      statusList: statusFilter?.length ? statusFilter : undefined,
      typeList: typeFilter?.length ? typeFilter : undefined,
      purposeList: purposeFilter?.length ? purposeFilter : undefined,
      natureList: natureFilter?.length ? natureFilter : undefined,
      priorityList: priorityFilter?.length ? priorityFilter : undefined,
      entityTypeList: entityTypeFilter?.length ? entityTypeFilter : undefined,
      pageSize,
      pageNum: 1,
    };
  };

  const changeInput = (e: any, type: string) => {
    if (type === 'name') setNameInput(e?.target?.value);
    if (type === 'id') setIdInput(e?.target.value);
    if (type === 'scopeName') setScopeNameInput(e?.target.value);
  };
  const onReset = () => {
    setNameInput(undefined);
    setIdInput(undefined);
    setScopeNameInput(undefined);
    setStartTime(null);
    setEndTime(null);
    setOwner(null);
    setOrg(null);
    setProjectId(null);
    setSearchData({
      variableSearch: { pageNum: 1, pageSize: 10 },
    });
    const param = {
      ...getParams(),
      name: undefined,
      id: undefined,
      scopeName: undefined,
      startTime: undefined,
      endTime: undefined,
      owner: undefined,
      org: undefined,
      projectId: undefined,
    };
    getTableList({ ...param });
  };

  const onQuery = () => {
    const param = {
      ...getParams()
    };
    getTableList({ ...param });
    setSearchData({
      variableSearch: { ...getParams() },
    });
  };

  useEffect(() => {
    const data = searchData?.variableSearch;
    if (data) {
      setIdInput(data?.id);
      setNameInput(data?.name);
      setScopeNameInput(data?.scopeName);
      setStartTime(data?.startTime)
      setEndTime(data?.endTime)
      setOwner(data?.owner)
      setOrg(data?.org)
      setProjectId(data?.projectId)
      setCurrents(data?.pageNum);
      setpageSize(data?.pageSize);

      setTypeFilter(data?.typeList);
      setStatusFilter(data?.statusList);
      setPurposeFilter(data?.purposeList);
      setNatureFilter(data?.natureList);
      setPriorityFilter(data?.priorityList);
      setEntityTypeFilter(data?.entityTypeList);
    }
    getTableList({ ...getParams() });
  }, []);

  const time = useRef<any>(null);
  const handleSearch = (newValue: string) => {
    if (time.current) {
      clearTimeout(time.current);
    }
    time.current = setTimeout(() => {
      // setSearchUser(newValue);
    }, 500);
  };

  const handleSearchScope = (newValue: string) => {
    if (time.current) {
      clearTimeout(time.current);
    }
    time.current = setTimeout(() => {
      // setSearchUser(newValue);
      // getscopeIdList(newValue)
    }, 500);
  };

  return (
    <div className="dataSourceBg">
      <div className="innerTask" ref={configRef}>
        <Card className="antd-Crud-filter">
          <Row justify="space-between" wrap={false}>
            <Col span={24}>
              <Row>
                <Col span={7}>
                  <Form.Item
                    label={'编' + '\xa0\xa0\xa0' + '号'}
                    className="formItemLabelStyle"
                    labelCol={{ span: 3.2 }}
                  >
                    <Input
                      placeholder="请输入编号，模糊查询"
                      value={idInput}
                      onChange={(e) => {
                        changeInput(e, 'id');
                      }}
                      style={{ width: '95%' }}
                      onPressEnter={onQuery}
                      allowClear
                    />
                  </Form.Item>
                </Col>
                <Col span={7}>
                  <Form.Item
                    label={'标' + '\xa0\xa0\xa0' + '题'}
                    className="formItemLabelStyle"
                    labelCol={{ span: 3.2 }}
                  >
                    <Input
                      placeholder="请输入标题，模糊查询"
                      value={nameInput}
                      onChange={(e) => {
                        changeInput(e, 'name');
                      }}
                      style={{ width: '95%' }}
                      onPressEnter={onQuery}
                      allowClear
                    />
                  </Form.Item>
                </Col>
                <Col span={10}>
                  <Form.Item
                    label="创建时间"
                    className="formItemLabelStyle"
                    labelCol={{ span: 3.5 }}
                  >
                    <DatePicker.RangePicker
                      showTime={{ format: 'HH:mm:ss' }}
                      format="YYYY-MM-DD HH:mm:ss"
                      placeholder={['请选择起始时间', '请选择截止时间']}
                      value={startTime}
                      onChange={(val) => setStartTime(val)}
                      style={{ width: '100%' }}
                      allowClear
                      locale={local}
                    />
                  </Form.Item>
                </Col>
              </Row>
            </Col>
          </Row>
          <Row justify="space-between" wrap={false}>
            <Col span={24}>
              <Row>
                <Col span={7}>
                  <Form.Item
                    label="负责人"
                    className="formItemLabelStyle"
                    labelCol={{ span: 3.2 }}
                  >
                    <Select
                      placeholder="请选择负责人"
                      showSearch
                      allowClear
                      value={owner}
                      onSearch={handleSearch}
                      options={userList}
                      optionFilterProp="userName"
                      onChange={(val) => setOwner(val)}
                      fieldNames={{label: 'userName', value: 'userName'}}
                      style={{ width: '95%' }}
                    />
                  </Form.Item>
                </Col>
                <Col span={7}>
                  <Form.Item
                    label="负责组"
                    className="formItemLabelStyle"
                    labelCol={{ span: 3.2 }}
                  >
                    <Select
                      placeholder="请选择负责组"
                      showSearch
                      allowClear
                      value={org}
                      onSearch={handleSearch}
                      options={orgList}
                      optionFilterProp="orgName"
                      onChange={(val) => setOrg(val)}
                      fieldNames={{label: 'orgName', value: 'orgName'}}
                      style={{ width: '95%' }}
                    />
                  </Form.Item>
                </Col>
                <Col span={10}>
                  <Form.Item
                    label="更新时间"
                    className="formItemLabelStyle"
                    labelCol={{ span: 3.5 }}
                  >
                    <DatePicker.RangePicker
                      showTime={{ format: 'HH:mm:ss' }}
                      format="YYYY-MM-DD HH:mm:ss"
                      placeholder={['请选择起始时间', '请选择截止时间']}
                      value={endTime}
                      onChange={(val) => setEndTime(val)}
                      style={{ width: '100%' }}
                      allowClear
                      locale={local}
                    />
                  </Form.Item>
                </Col>
              </Row>
            </Col>
          </Row>
          <Row justify="space-between" wrap={false}>
            <Col span={24}>
              <Row>
                <Col span={7}>
                  <Form.Item
                    label={'产' + '\xa0\xa0\xa0' + '品'}
                    className="formItemLabelStyle"
                    labelCol={{ span: 3.2 }}
                  >
                    <Select
                      placeholder="请选择产品"
                      showSearch
                      allowClear
                      value={projectId}
                      onSearch={handleSearch}
                      options={projectList}
                      optionFilterProp="projectName"
                      onChange={(val) => setProjectId(val)}
                      fieldNames={{label: 'projectName', value: 'projectId'}}
                      style={{ width: '95%' }}
                    />
                  </Form.Item>
                </Col>
                <Col span={7}>
                  <Form.Item
                    label="测试模块"
                    className="formItemLabelStyle"
                    labelCol={{ span: 3.5 }}
                  >
                    <Input
                      placeholder="请输入测试模块，模糊查询"
                      value={scopeNameInput}
                      onChange={(e) => {
                        changeInput(e, 'scopeName');
                      }}
                      style={{ width: '95%' }}
                      onPressEnter={onQuery}
                      allowClear
                    />
                  </Form.Item>
                </Col>
              </Row>
            </Col>
          </Row>
          <Divider />
          <Row justify={'end'}>
            <Button onClick={onReset}>重置</Button>
            <Button
              onClick={onQuery}
              type="primary"
              style={{ marginLeft: '10px' }}
            >
              查询
            </Button>
          </Row>
        </Card>
        <Card style={{ marginTop: '16px' }}>
          <Row
            className="selectCondition"
            justify="space-between"
            style={{
              paddingRight: '10px',
              fontSize: '14px',
              color: 'rgba(0, 0, 0, 0.55)',
            }}
          >
            <Col>已选条件：</Col>
            {isEmpty() ? (
              <Col flex={1}>
                {selectList(typeFilter, 'type')}
                {selectList(statusFilter, 'status')}
                {selectList(priorityFilter, 'priority')}
                {selectList(purposeFilter, 'purpose')}
                {selectList(entityTypeFilter, 'entityType')}
                {selectList(natureFilter, 'nature')}
              </Col>
            ) : (
              <Col flex={1}>无</Col>
            )}
            <Col style={{ cursor: 'pointer', color: '#000' }}>
              {isEmpty() ? (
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
              ) : (
                ''
              )}
            </Col>
          </Row>
          <Table
            dataSource={datasource || []}
            columns={columns}
            loading={loading}
            scroll={{ x: 1810 }}
            onChange={handleTableChange}
            rowKey={'id'}
            pagination={{
              total: totals,
              current: currents,
              pageSize,
              showSizeChanger: true,
              showQuickJumper: true,
              showTotal: (total) => `共 ${total} 条`,
              onChange: () => handleTableChange,
            }}
            className="tableStyle tableSearchIconStyle"
          />
        </Card>
      </div>
    </div>
  );
};

// eslint-disable-next-line react-hooks/rules-of-hooks
export default Authorized.useAuthority('/htestautoui/#/assets/case')(
  AssetsTestCaseTable,
);
