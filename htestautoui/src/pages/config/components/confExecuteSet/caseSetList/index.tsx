/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-执行集列表
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-05-09 09:39:07
 */

import './index.less';
import {CloseOutlined} from '@ant-design/icons';
import {Authorized} from '@lattebank/antd-plus';
import {
  Button, Card, Col, Divider, Form, Input, message,
  Row, Table, Tag, Select
} from 'antd';
import type {TablePaginationConfig} from 'antd/es/table';
import type {FilterValue, TableRowSelection} from 'antd/es/table/interface';
import React, {useEffect, useRef, useState} from 'react';
import {useModel} from 'umi';
import {SearchIcon} from '@/components/searchIcon';
import {
  ERRORTEXT, TASK_CASE_RUN_MODE_ENUM, TASK_CASE_RUN_MODE_ENUM_REACT
} from "@/pages/task/constant";
import {TASK_STATUS_KEY} from '@/pages/task/type';
import {getListExecuteSet, updateExecuteSetReact} from "@/service/config";
import {
  CASE_DATASOURCE_ENV_TYPE_OBJ, CONF_DATASOURCE_ENV_TYPE_ENUM, CONF_DATASOURCE_ENV_TYPE_ENUM_REACT,
  CONF_ENTRY_STATUS_ENUM,
  CONF_ENTRY_STATUS_OBJ,
  CONF_ENTRY_STATUS_STYLE_OBJ, CONF_EXECUTE_RUN_MODE_OBJ
} from "@/pages/config/constant";
import {getListApp, getListOrgUsers} from "@/service";
import {
  CONF_EXECUTE_ENV_KEY,
  CONF_VARIABLE_NATURE_KEY,
  CONF_VARIABLE_STATUS_KEY,
} from "@/pages/config/type";
import BeyondOmission from "@/pages/task/components/beyond-omission";
import AddExecuteSetModel from "@/pages/config/components/model/addExecuteSetModel";
import {getPreviousRoute} from "@/utils/route";

const ConfExecuteSetTable = ({checkAuthority}: any) => {
  const [form] = Form.useForm();

  const [userList, setUserList] = useState<any>([]);

  const [typeFilter, setTypeFilter] = useState<any>(null);
  const [runModeFilter, setRunModeFilter] = useState<any>(null);
  const [statusFilter, setStatusFilter] = useState<any>(null);
  const [envFilter, setEnvFilter] = useState<any>(null);
  const [rowRecord, setRowRecord] = useState({});
  const [appList, setAppList] = useState<any>(null);

  const [isModalOpen, setIsModalOpen] = useState<boolean>(false);
  const [loading, setLoading] = useState(false);

  const [tableList, setTableList] = useState([]); // 表格数据
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setpageSize] = useState(10);
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]); // 选中的行keys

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
    const res = await getListExecuteSet(params);
    if (Number(res.code) === 10000) {
      setTableList(res?.data?.list || []);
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
      title: '序号',
      key: 'index',
      dataIndex: 'index',
      width: '80px',
      render: (text: any, record: any, index: any) => index + 1,
    },
    {
      title: '名称',
      key: 'name',
      dataIndex: 'name',
      width: '210px',
      render: (text: string, record: any) =>
        text ? <BeyondOmission width={205} path={`/htestautoui/#/config/execute/detail/${record?.id}`}>{text}</BeyondOmission> : '-'
    },
    {
      title: '环境',
      key: 'env',
      dataIndex: 'env',
      width: '150px',
      filters: CONF_DATASOURCE_ENV_TYPE_ENUM_REACT,
      filteredValue: envFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: CONF_EXECUTE_ENV_KEY) =>
        text ? (CASE_DATASOURCE_ENV_TYPE_OBJ[text]) : ('-'),
    },
    {
      title: '执行方式',
      key: 'runMode',
      dataIndex: 'runMode',
      width: '150px',
      filters: TASK_CASE_RUN_MODE_ENUM_REACT,
      filteredValue: runModeFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: CONF_VARIABLE_NATURE_KEY) =>
        text >= 0 ? (CONF_EXECUTE_RUN_MODE_OBJ[text]) : ('-'),
    },
    {
      title: '应用',
      key: 'app',
      dataIndex: 'app',
      width: '150px',
      render: (text: string, record: any) =>
        text ? <BeyondOmission width={'130px'} >{text}</BeyondOmission> : '-',
    },
    {
      title: '状态',
      key: 'status',
      dataIndex: 'status',
      width: '150px',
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
      width: '210px',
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
        envList: filters?.env?.length ? filters.env : undefined,
        runModeList: filters?.runMode?.length ? filters.runMode : undefined,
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
        envList: filters?.env?.length ? filters.env : undefined,
        runModeList: filters?.runMode?.length ? filters.runMode : undefined,
      };
      setStatusFilter(filters?.status);
      setEnvFilter(filters?.env);
      setRunModeFilter(filters?.runMode);
      getTableList({...param, ...tableConfig});
    }
  };

  const delData = (type: string) => {
    if (type === 'status') {
      setStatusFilter([]);
      const params = {
        ...getParams(),
        statusList: undefined,
      };
      getTableList(params);
    }
    if (type === 'env') {
      setEnvFilter([]);
      const params = {
        ...getParams(),
        envList: undefined,
      };
      getTableList(params);
    }
    if (type === 'runMode') {
      setRunModeFilter([]);
      const params = {
        ...getParams(),
        runModeList: undefined,
      };
      getTableList(params);
    }
  };

  const delAll = () => {
    setStatusFilter([]);
    setEnvFilter([]);
    setRunModeFilter([]);
    const params = {
      ...getParams(),
      status: undefined,
      statusList: undefined,
      env: undefined,
      envList: undefined,
      runMode: undefined,
      runModeList: undefined
    };
    getTableList(params);
  };

  const selectList = (dataList: any, objKey: string) => {
    if (!dataList?.length) return '';
    return (
      <Tag className="tag" color="#e9f0fe">
        {objKey === 'env' ? '环境' : ''}
        {objKey === 'runMode' ? '执行方式' : ''}
        {objKey === 'status' ? '状态' : ''}：
        {dataList
          .map((item: CONF_VARIABLE_NATURE_KEY & TASK_STATUS_KEY) => {
              if (objKey === 'env') return CASE_DATASOURCE_ENV_TYPE_OBJ[item];
              if (objKey === 'status') return CONF_ENTRY_STATUS_OBJ[item];
            if (objKey === 'runMode') return CONF_EXECUTE_RUN_MODE_OBJ[item];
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
    return !(!statusFilter?.length && !envFilter?.length && !runModeFilter?.length);
  };

  const getParams = () => {
    const formValues = form?.getFieldsValue();
    return {
      name: formValues?.name?.trim() || undefined,
      app: formValues?.app?.trim() || undefined,
      owner: formValues?.owner || undefined,
      statusList: statusFilter?.length ? statusFilter : undefined,
      codeTypeList: envFilter?.length ? envFilter : undefined,
      runMode: runModeFilter?.length ? runModeFilter : undefined,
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


  // 应用列表
  const getAppList = async () => {
    const res = await getListApp();
    if (Number(res?.code) === 10000) {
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

  const addEntry = () => {
    setIsModalOpen(true);
    setRowRecord({})
  }

  // 行选择配置
  const onSelectChange = (newSelectedRowKeys: React.Key[]) => {
    setSelectedRowKeys(newSelectedRowKeys);
  };

  const rowSelection: TableRowSelection<any> = {
    selectedRowKeys,
    onChange: onSelectChange,
    columnWidth: 50,
  };

  // 批量启用
  const handleBatchEnable = async () => {
    if (selectedRowKeys.length === 0) {
      message.warning('请至少选择一条数据');
      return;
    }

    setLoading(true);
    try {
      const updatePromises = selectedRowKeys.map((id) =>
        updateExecuteSetReact({ id, status: 1 })
      );
      
      const results = await Promise.all(updatePromises);
      const successCount = results.filter(res => Number(res.code) === 10000).length;
      const failCount = results.length - successCount;

      if (successCount > 0) {
        message.success(`成功启用 ${successCount} 条数据`);
      }
      if (failCount > 0) {
        message.error(`启用失败 ${failCount} 条数据`);
      }

      setSelectedRowKeys([]);
      // 刷新列表
      const params = getParams();
      getTableList({
        ...params,
        pageNum: currents,
        pageSize,
      });
    } catch (error) {
      message.error('批量启用操作失败');
    } finally {
      setLoading(false);
    }
  };

  // 批量禁用
  const handleBatchDisable = async () => {
    if (selectedRowKeys.length === 0) {
      message.warning('请至少选择一条数据');
      return;
    }

    setLoading(true);
    try {
      const updatePromises = selectedRowKeys.map((id) =>
        updateExecuteSetReact({ id, status: 0 })
      );
      
      const results = await Promise.all(updatePromises);
      const successCount = results.filter(res => Number(res.code) === 10000).length;
      const failCount = results.length - successCount;

      if (successCount > 0) {
        message.success(`成功禁用 ${successCount} 条数据`);
      }
      if (failCount > 0) {
        message.error(`禁用失败 ${failCount} 条数据`);
      }

      setSelectedRowKeys([]);
      // 刷新列表
      const params = getParams();
      getTableList({
        ...params,
        pageNum: currents,
        pageSize,
      });
    } catch (error) {
      message.error('批量禁用操作失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    getUserList();
    getAppList();
  }, []);

  useEffect(() => {
    const data = searchData?.variableSearch;
    if (data) {

      setCurrents(data?.pageNum);
      setpageSize(data?.pageSize);

      setStatusFilter(data?.statusList);
      setEnvFilter(data?.codeTypeList);
      setRunModeFilter(data?.runMode);
    }
    getTableList({...getParams()});
  }, []);

  return (
    <div className="dataSourceBg">
      <AddExecuteSetModel
        isModalOpen={isModalOpen}
        setIsModalOpen={setIsModalOpen}
        getTableList={getTableList}
        appList={appList}
        userList={userList}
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
            <Button
              onClick={handleBatchEnable}
              disabled={selectedRowKeys.length === 0}
              style={{marginLeft: '8px'}}
            >
              批量启用
            </Button>
            <Button
              onClick={handleBatchDisable}
              disabled={selectedRowKeys.length === 0}
              style={{marginLeft: '8px'}}
            >
              批量禁用
            </Button>
          </div>
          <Form form={form} className="sampleForm">
            <Row justify="space-between" wrap={false}>
              <Col span={8}>
                <Form.Item
                  name="name"
                  label="名称"
                  labelCol={{span: 4}}
                >
                  <Input
                    placeholder="请输入名称，模糊查询"
                    onPressEnter={() => onQuery()}
                    allowClear
                  />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item
                  name="app"
                  label="应用"
                  // className="formItemLabelStyle"
                  labelCol={{span: 4}}
                >
                  <Select
                    placeholder="请选择应用"
                    showSearch
                    allowClear
                    options={appList}
                  />
                </Form.Item>
              </Col>
              <Col span={8}>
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
                {selectList(statusFilter, 'status')}
                {selectList(envFilter, 'env')}
                {selectList(runModeFilter, 'runMode')}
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
            dataSource={tableList || []}
            columns={columns}
            loading={loading}
            onChange={handleTableChange}
            rowKey={'id'}
            rowSelection={rowSelection}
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
export default Authorized.useAuthority('/htestautoui/#/conf/execute')(
  ConfExecuteSetTable,
);
