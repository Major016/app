/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-函数列表
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-05-09 09:39:07
 */

import '../index.less';
import {CloseOutlined} from '@ant-design/icons';
import {Authorized} from '@lattebank/antd-plus';
import {
  Button, Card, Col, Divider, Form, Input, message,
  Row, Table, Tag, Select
} from 'antd';
import type {TablePaginationConfig} from 'antd/es/table';
import type {FilterValue} from 'antd/es/table/interface';
import React, {useEffect, useRef, useState} from 'react';
import {useModel} from 'umi';
import {SearchIcon} from '@/components/searchIcon';
import {
  ADD_ENTITY_EXEC_ENGINE_ENUM_TEXT, ENTITY_EXEC_ENGINE_OBJ,
  ERRORTEXT
} from "@/pages/task/constant";
import {TASK_STATUS_KEY} from '@/pages/task/type';
import {getListModule} from "@/service/config";
import {
  CONF_ENTRY_STATUS_ENUM,
  CONF_ENTRY_STATUS_OBJ,
  CONF_ENTRY_STATUS_STYLE_OBJ,
  CONF_FUNCTION_CODE_TYPE_ENUM,
  CONF_FUNCTION_CODE_TYPE_OBJ,
  CONF_FUNCTION_NATURE_ENUM,
  CONF_FUNCTION_NATURE_OBJ,
} from "@/pages/config/constant";
import {getListOrg, getListOrgUsers} from "@/service";
import {
  CONF_FUNCTION_CODE_TYPE_KEY,
  CONF_VARIABLE_NATURE_KEY,
  CONF_VARIABLE_STATUS_KEY,
  CONF_VARIABLE_TYPE_KEY
} from "@/pages/config/type";
import BeyondOmission from "@/pages/task/components/beyond-omission";
import {getPreviousRoute} from "@/utils/route";
import AddModalModel from "@/pages/config/components/model/addModalModel";

const ConfFunctionModuleTable = ({checkAuthority}: any) => {
  const [form] = Form.useForm();

  const [userList, setUserList] = useState<any>([]);
  const [org, setOrg] = useState<any>(null);
  const [orgList, setOrgList] = useState<any>([]);

  const [typeFilter, setTypeFilter] = useState<any>(null);
  const [statusFilter, setStatusFilter] = useState<any>(null);
  const [codeTypeFilter, setCodeTypeFilter] = useState<any>(null);
  const [engineFilter, setEngineFilter] = useState<any>(null);
  const [rowRecord, setRowRecord] = useState({});

  const [isModalOpen, setIsModalOpen] = useState<boolean>(false);
  const [loading, setLoading] = useState(false);

  const [functionList, setFunctionList] = useState([]); // 表格数据
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setpageSize] = useState(10);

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

  const getTableList = async (params: any) => {
    setLoading(true);
    if (params?.pageNum === 1) setCurrents(1);
    if (params?.pageSize === 10) setpageSize(10);
    const res = await getListModule(params);
    if (Number(res.code) === 10000) {
      setFunctionList(res?.data?.list || []);
      setTotals(res?.data?.total);
      setLoading(false);
    } else {
      setLoading(false);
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

  const tableConfig = {
    pageSize: 10,
    pageNum: 1,
  };

  const columns: any = [
    {
      title: '序号',
      key: 'index',
      dataIndex: 'index',
      width: '50px',
      fixed: 'left',
      render: (text: any, record: any, index: any) => index + 1,
    },
    {
      title: '模块',
      key: 'functionName',
      dataIndex: 'functionName',
      width: '210px',
      render: (text: string, record: any) =>
        text ? <BeyondOmission width={205} path={`/htestautoui/#/config/module/detail/${record?.id}`}>{text}</BeyondOmission> : '-'
    },
    {
      title: '功能',
      key: 'name',
      dataIndex: 'name',
      width: '210px',
      render: (text: string, record: any) =>
        text ? <BeyondOmission width={205}>{text}</BeyondOmission> : '-'
    },
    {
      title: '语言',
      key: 'codeType',
      dataIndex: 'codeType',
      width: '100px',
      filters: CONF_FUNCTION_CODE_TYPE_ENUM,
      filteredValue: codeTypeFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: CONF_FUNCTION_CODE_TYPE_KEY) =>
        text ? (CONF_FUNCTION_CODE_TYPE_OBJ[text]) : ('-'),
    },
    {
      title: '引擎',
      key: 'engine',
      dataIndex: 'engine',
      width: '100px',
      filters: ADD_ENTITY_EXEC_ENGINE_ENUM_TEXT,
      filteredValue: engineFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: CONF_FUNCTION_CODE_TYPE_KEY) =>
        text ? (ENTITY_EXEC_ENGINE_OBJ[text]) : ('-'),
    },
    {
      title: '性质',
      key: 'type',
      dataIndex: 'type',
      width: '120px',
      filters: CONF_FUNCTION_NATURE_ENUM,
      filteredValue: typeFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: CONF_VARIABLE_NATURE_KEY) =>
        text >= 0 ? (CONF_FUNCTION_NATURE_OBJ[text]) : ('-'),
    },
    {
      title: '状态',
      key: 'status',
      dataIndex: 'status',
      width: '80px',
      filters: CONF_ENTRY_STATUS_ENUM,
      filteredValue: statusFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: CONF_VARIABLE_STATUS_KEY) =>
        text >= 0 ? (
          <div className="sourceState">
            <div className="sourceStateBox" style={CONF_ENTRY_STATUS_STYLE_OBJ[text]}>
              {CONF_ENTRY_STATUS_OBJ[text]}
            </div>
          </div>
        ) : (
          '-'
        ),
    },
    {
      title: '负责人',
      key: 'owner',
      dataIndex: 'owner',
      width: '100px',
      render: (text: string) => <div>{text || '-'}</div>,
    },
    {
      title: '负责组',
      key: 'org',
      dataIndex: 'org',
      width: '130px',
      render: (text: string) => <div>{text || '-'}</div>,
    },
    {
      title: '更新时间',
      key: 'updatedAt',
      dataIndex: 'updatedAt',
      width: '150px',
      fixed: 'right',
      render: (text: string) => <div>{text || '-'}</div>,
    }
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
        codeTypeList: filters?.codeType?.length ? filters.codeType : undefined,
        engineList: filters?.engine?.length ? filters.engine : undefined,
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
        codeTypeList: filters?.codeType?.length ? filters.codeType : undefined,
        engineList: filters?.engine?.length ? filters.engine : undefined,
      };
      setTypeFilter(filters?.type);
      setStatusFilter(filters?.status);
      setCodeTypeFilter(filters?.codeType);
      setEngineFilter(filters?.engine);
      getTableList({...param, ...tableConfig});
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
    if (type === 'codeType') {
      setCodeTypeFilter([]);
      const params = {
        ...getParams(),
        codeTypeList: undefined,
      };
      getTableList(params);
    }
    if (type === 'engine') {
      setEngineFilter([]);
      const params = {
        ...getParams(),
        engineList: undefined,
      };
      getTableList(params);
    }
  };

  const delAll = () => {
    setStatusFilter([]);
    setTypeFilter([]);
    setCodeTypeFilter([]);
    setEngineFilter([]);
    const params = {
      ...getParams(),
      status: undefined,
      statusList: undefined,
      type: undefined,
      typeList: undefined,
      codeType: undefined,
      codeTypeList: undefined,
      engine: undefined,
      engineList: undefined,
    };
    getTableList(params);
  };

  const selectList = (dataList: any, objKey: string) => {
    if (!dataList?.length) return '';
    return (
      <Tag className="tag" color="#e9f0fe">
        {objKey === 'codeType' ? '语言' : ''}
        {objKey === 'engine' ? '引擎' : ''}
        {objKey === 'status' ? '状态' : ''}
        {objKey === 'type' ? '性质' : ''}：
        {dataList
          .map((item: CONF_VARIABLE_TYPE_KEY & CONF_VARIABLE_NATURE_KEY & TASK_STATUS_KEY) => {
              if (objKey === 'codeType') return CONF_FUNCTION_CODE_TYPE_OBJ[item];
              if (objKey === 'engine') return ENTITY_EXEC_ENGINE_OBJ[item];
              if (objKey === 'status') return CONF_ENTRY_STATUS_OBJ[item];
              if (objKey === 'type') return CONF_FUNCTION_NATURE_OBJ[item];
              return item;
            }
          )
          .join('、')}
        <CloseOutlined
          className="delIcon"
          onClick={() => {
            delData(objKey);
          }} rev={undefined}/>
      </Tag>
    );
  };
  const isEmpty = () => {
    return !(!typeFilter?.length && !statusFilter?.length && !codeTypeFilter?.length && !engineFilter?.length);
  };

  const getParams = () => {
    const formValues = form?.getFieldsValue();
    return {
      name: formValues?.name?.trim() || undefined,
      functionName: formValues?.functionName?.trim() || undefined,
      owner: formValues?.owner || undefined,
      org: formValues?.org || undefined,
      statusList: statusFilter?.length ? statusFilter : undefined,
      typeList: typeFilter?.length ? typeFilter : undefined,
      codeTypeList: codeTypeFilter?.length ? codeTypeFilter : undefined,
      engineList: engineFilter?.length ? engineFilter : undefined,
      pageSize,
      pageNum: 1,
    };
  };

  const onReset = () => {
    // 重置
    form.resetFields();
    setSearchData({
      variableSearch: {pageNum: 1, pageSize: 10},
    });
    const param = {
      ...getParams(),
    };
    getTableList({...param});
  };

  const onQuery = () => {
    const param = {
      ...getParams()
    };
    getTableList({...param});
    setSearchData({
      variableSearch: {...getParams()},
    });
  };

  const time = useRef<any>(null);
  const handleSearch = (newValue: string) => {
    if (time.current) {
      clearTimeout(time.current);
    }
    time.current = setTimeout(() => {
      // setSearchUser(newValue);
    }, 500);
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

  const addEntry = () => {
    setIsModalOpen(true);
    setRowRecord({})
  }

  useEffect(() => {
    getUserList();
    getOrgList();
  }, []);

  useEffect(() => {
    const data = searchData?.variableSearch;
    if (data) {

      setCurrents(data?.pageNum);
      setpageSize(data?.pageSize);

      setTypeFilter(data?.typeList);
      setStatusFilter(data?.statusList);
      setCodeTypeFilter(data?.codeTypeList);
      setEngineFilter(data?.engine);
    }
    getTableList({...getParams()});
  }, []);

  return (
    <div className="dataSourceBg">
      <AddModalModel
        isModalOpen={isModalOpen}
        setIsModalOpen={setIsModalOpen}
        getTableList={getTableList}
      />
      <div className="innerTask">
        <Card className="antd-Crud-filter">
          <div className="top_btns">
            <Button
              type="primary"
              onClick={addEntry}
            >
              新增
            </Button>
          </div>
          <Form form={form} className="sampleForm">
            <Row justify="space-between" wrap={false}>
              <Col span={6}>
                <Form.Item
                  name="functionName"
                  label="模块"
                  labelCol={{span: 4}}
                >
                  <Input
                    placeholder="请输入名称，模糊查询"
                    onPressEnter={() => onQuery()}
                    allowClear
                  />
                </Form.Item>
              </Col>
              <Col span={6}>
                <Form.Item
                  name="name"
                  label="功能"
                  labelCol={{span: 4}}
                >
                  <Input
                    placeholder="请输入功能，模糊查询"
                    onPressEnter={() => onQuery()}
                    allowClear
                  />
                </Form.Item>
              </Col>
              <Col span={6}>
                <Form.Item name="owner" label="负责人" labelCol={{span: 4}}>
                  <Select
                    placeholder="请选择负责人"
                    showSearch
                    allowClear
                    onSearch={handleSearch}
                    options={userList}
                    optionFilterProp="userName"
                    fieldNames={{label: 'userName', value: 'userName'}}
                  />
                </Form.Item>
              </Col>
              <Col span={6}>
                <Form.Item
                  name="org"
                  label="负责组"
                  // className="formItemLabelStyle"
                  labelCol={{ span: 4 }}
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
            </Row>
            <Divider/>
            <Row justify={'end'}>
              <Button onClick={onReset}>重置</Button>
              <Button
                onClick={() => onQuery()}
                type="primary"
                style={{marginLeft: '10px'}}
              >
                查询
              </Button>
            </Row>
          </Form>
        </Card>
        <Card style={{marginTop: '16px'}}>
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
                {selectList(codeTypeFilter, 'codeType')}
                {selectList(engineFilter, 'engine')}
              </Col>
            ) : (
              <Col flex={1}>无</Col>
            )}
            <Col style={{cursor: 'pointer', color: '#000'}}>
              {isEmpty() ? (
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
              ) : (
                ''
              )}
            </Col>
          </Row>
          <Table
            scroll={{ x: 1500 }}
            dataSource={functionList || []}
            columns={columns}
            loading={loading}
            onChange={handleTableChange}
            childrenColumnName="child"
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
export default Authorized.useAuthority('/htestautoui/#/conf/module')(
  ConfFunctionModuleTable,
);
