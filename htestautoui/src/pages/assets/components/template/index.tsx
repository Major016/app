/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  资产查询-模板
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
  ADD_ENTITY_EXEC_ENGINE_ENUM_TEXT, TASK_ENTITY_STATUS_ENUM_REACT, TASK_ENTITY_STATUS_OBJ, ENTITY_EXEC_ENGINE_OBJ
} from '@/pages/task/constant';
import {parseTableSearchTimeFormat_S, splicingTmpNumber} from '@/pages/task/utils'
import {getPreviousRoute} from "@/utils/route";
import {getTemplateListAll} from "@/service/assets";
import {getListApp, getListOrg, getListOrgUsers} from "@/service";
import {CASE_ENTITY_TYPE_OBJ, ENTITY_TYPE} from "@/pages/case/constant";
import BeyondOmissionOpen from "@/pages/assets/components/beyond-omission";

const AssetsTemplateTable = ({ checkAuthority }: any) => {
  const location: any = useLocation();
  const addAuth = checkAuthority('variable-edit');
  const configRef = useRef<any>();

  const [nameInput, setNameInput] = useState<any>(undefined);
  const [idInput, setIdInput] = useState<any>(undefined);
  const [startTime, setStartTime] = useState<any>(null);
  const [owner, setOwner] = useState<any>(null);
  const [org, setOrg] = useState<any>(null);
  const [appName, setAppName] = useState<any>(null);
  const [typeFilter, setTypeFilter] = useState<any>([]);
  const [statusFilter, setStatusFilter] = useState<any>([]);
  const [execEngineFilter, setExecEngineFilter] = useState<any>([]);

  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setpageSize] = useState(10);

  const [userList, setUserList] = useState<any>([]);
  const [orgList, setOrgList] = useState<any>([]);
  const [appList, setAppList] = useState<any>([]);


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
    getAppList();
  }, []);

  // 应用列表
  const getAppList = async () => {
    const res = await getListApp();
    if (Number(res.code) === 10000) {
      setAppList(
        res?.data?.map((item: any) => ({
          label: item,
          value: item,
        })),
      );
    } else {
      message.error(res?.message || ERRORTEXT);
    }
  };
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
    const res = await getTemplateListAll(params);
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
      width: '100px',
      render: (text: any) =>
        text ? <BeyondOmission width={98}>{splicingTmpNumber(text)}</BeyondOmission> : '-',
    },
    {
      title: '标题',
      key: 'name',
      dataIndex: 'name',
      width: '200px',
      render: (text: string, record: any) =>
        text ? <BeyondOmissionOpen width={198} path={`/htestautoui/#/assets/template/detail/${record?.id}?activeTab=1`}>{text}</BeyondOmissionOpen> : '-'
    },
    {
      title: '类型',
      key: 'type',
      dataIndex: 'type',
      width: '70px',
      filters: ENTITY_TYPE,
      filteredValue: typeFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: any, record: any) =>
        text ? ( CASE_ENTITY_TYPE_OBJ[text] ) : ('-'),
    },
    {
      title: '状态',
      key: 'status',
      dataIndex: 'status',
      width: '80px',
      filters: TASK_ENTITY_STATUS_ENUM_REACT,
      filteredValue: statusFilter,
      align: 'center',
      filterIcon: SearchIcon(),
    },
    {
      title: '应用名',
      key: 'appName',
      dataIndex: 'appName',
      width: '100px',
      render: (text: string) => <div>{text || '-'}</div>,
    },
    {
      title: '执行引擎',
      key: 'execEngine',
      dataIndex: 'execEngine',
      width: '100px',
      filters: ADD_ENTITY_EXEC_ENGINE_ENUM_TEXT,
      filteredValue: execEngineFilter,
      align: 'center',
      filterIcon: SearchIcon(),
    },
    {
      title: '脚本语言',
      key: 'scriptType',
      dataIndex: 'scriptType',
      width: '80px',
      render: (text: string) => <div>{text || '-'}</div>,
    },
    {
      title: '负责人',
      key: 'owner',
      dataIndex: 'owner',
      width: '80px',
      render: (text: string) => <div>{text || '-'}</div>,
    },
    {
      title: '负责组',
      key: 'org',
      dataIndex: 'org',
      width: '150px',
      render: (text: string) => <div>{text || '-'}</div>,
    },
    {
      title: '更新人',
      key: 'updatedBy',
      dataIndex: 'updatedBy',
      width: '80px',
      render: (text: string) => <div>{text || '-'}</div>,
    },
    {
      title: '更新时间',
      key: 'updatedAt',
      dataIndex: 'updatedAt',
      width: '150px',
      render: (text: string) => <div>{text || '-'}</div>,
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
        execEngineList: filters?.execEngine?.length ? filters.execEngine : undefined,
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
        execEngineList: filters?.execEngine?.length ? filters.execEngine : undefined,
      };
      setTypeFilter(filters?.type);
      setStatusFilter(filters?.status);
      setExecEngineFilter(filters?.execEngine);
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
    if (type === 'execEngine') {
      setExecEngineFilter([]);
      const params = {
        ...getParams(),
        execEngineList: undefined,
      };
      getTableList(params);
    }
  };

  const delAll = () => {
    setStatusFilter([]);
    setTypeFilter([]);
    setExecEngineFilter([]);
    const params = {
      ...getParams(),
      status: undefined,
      statusList: undefined,
      type: undefined,
      typeList: undefined,
      execEngine: undefined,
      execEngineList: undefined,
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
        {objKey === 'execEngine' ? '执行引擎' : ''}：
        {dataList
          .map((item: any) =>
            {
              if (objKey === 'type') return CASE_ENTITY_TYPE_OBJ[item];
              if (objKey === 'status') return TASK_ENTITY_STATUS_OBJ[item];
              if (objKey === 'execEngine') return ENTITY_EXEC_ENGINE_OBJ[item];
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
    if (!typeFilter?.length && !statusFilter?.length && !execEngineFilter?.length) {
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
      appName: appName || undefined,
      startTime: parseTableSearchTimeFormat_S(startTime) || undefined,
      statusList: statusFilter?.length ? statusFilter : undefined,
      typeList: typeFilter?.length ? typeFilter : undefined,
      execEngineList: execEngineFilter?.length ? execEngineFilter : undefined,
      pageSize,
      pageNum: 1,
    };
  };

  const changeInput = (e: any, type: string) => {
    if (type === 'name') setNameInput(e?.target?.value);
    if (type === 'id') setIdInput(e?.target.value);
  };
  const onReset = () => {
    setNameInput(undefined);
    setIdInput(undefined);
    setStartTime(null);
    setOwner(null);
    setOrg(null);
    setAppName(null);
    setSearchData({
      variableSearch: { pageNum: 1, pageSize: 10 },
    });
    const param = {
      ...getParams(),
      name: undefined,
      id: undefined,
      startTime: undefined,
      owner: undefined,
      org: undefined,
      appName: undefined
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
      setStartTime(data?.startTime)
      setOwner(data?.owner)
      setOrg(data?.org)
      setAppName(data?.appName)
      setCurrents(data?.pageNum);
      setpageSize(data?.pageSize);

      setTypeFilter(data?.typeList);
      setStatusFilter(data?.statusList);
      setExecEngineFilter(data?.execEngineList);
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
                    label="应用名"
                    className="formItemLabelStyle"
                    labelCol={{ span: 3.5 }}
                  >
                    <Select
                      placeholder="请选择应用名"
                      showSearch
                      allowClear
                      value={appName}
                      onSearch={handleSearch}
                      options={appList}
                      onChange={(val) => setAppName(val)}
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
                {selectList(execEngineFilter, 'execEngine')}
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
            scroll={{ x: 1510 }}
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
export default Authorized.useAuthority('/htestautoui/#/assets/template')(
  AssetsTemplateTable,
);
