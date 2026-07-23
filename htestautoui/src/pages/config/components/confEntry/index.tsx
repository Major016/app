/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-执行入口列表
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-19 11:39:07
 */

import './index.less';
import {CloseOutlined} from '@ant-design/icons';
import {Authorized} from '@lattebank/antd-plus';
import {
  Button, Card, Col, Divider, Form, Input, message,
  Row, Table, Tag, Select
} from 'antd';
import type {TablePaginationConfig} from 'antd/es/table';
import type {FilterValue} from 'antd/es/table/interface';
import React, {useEffect, useRef, useState} from 'react';
import {useLocation, useModel} from 'umi';
import {SearchIcon} from '@/components/searchIcon';
import BeyondOmission from "@/pages/task/components/beyond-omission";
import {
  ERRORTEXT
} from "@/pages/task/constant";
import {TASK_STATUS_KEY, TASK_TYPE_KEY} from '@/pages/task/type';
import {getListEntry} from "@/service/config";
import {
  CONF_ENTRY_STATUS_ENUM,
  CONF_ENTRY_STATUS_OBJ,
  CONF_ENTRY_STATUS_STYLE_OBJ,
  CONF_ENTRY_TYPE_ENUM
} from "@/pages/config/constant";
import {CASE_ENTITY_TYPE_PLA_OBJ} from "@/pages/case/constant";
import {getListApp, getListOrgUsers} from "@/service";
import AddEntryModel from "@/pages/config/components/model/addEntryModel";
import {getPreviousRoute} from "@/utils/route";

const ConfEntryTable = ({checkAuthority}: any) => {
  const [form] = Form.useForm();
  const [nameInput, setNameInput] = useState<any>(undefined);
  const [appList, setAppList] = useState<any>(null);
  const [userList, setUserList] = useState<any>([]);
  const [selectUser, setSelectUser] = useState<any>(undefined);
  const [selectUserKey, setSelectUserKey] = useState<any>(undefined);
  const [searchUser, setSearchUser] = useState('');
  const [typeFilter, setTypeFilter] = useState<any>(null);
  const [statusFilter, setStatusFilter] = useState<any>(null);
  const [isModalOpen, setIsModalOpen] = useState<boolean>(false);
  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据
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
    const res = await getListEntry(params);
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
        text ? <BeyondOmission width={205} path={`/htestautoui/#/config/entry/detail/${record?.id}`}>{text}</BeyondOmission> : '-'
    },
    {
      title: '应用',
      key: 'app',
      dataIndex: 'app',
      width: '120px',
    },
    {
      title: '类型',
      key: 'type',
      dataIndex: 'type',
      width: '150px',
      filters: CONF_ENTRY_TYPE_ENUM,
      filteredValue: typeFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: TASK_TYPE_KEY, record: any) =>
        text ? (CASE_ENTITY_TYPE_PLA_OBJ[text]) : ('-'),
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
      render: (text: any, record: any) =>
        text >= 0  ? (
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
        typeList: filters?.type?.length ? filters.type : undefined,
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
      };
      setTypeFilter(filters?.type);
      setStatusFilter(filters?.status);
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
  };

  const delAll = () => {
    setStatusFilter([]);
    setTypeFilter([]);
    const params = {
      ...getParams(),
      status: undefined,
      statusList: undefined,
      type: undefined,
      typeList: undefined,
    };
    getTableList(params);
  };

  const selectList = (dataList: any, objKey: string) => {
    if (!dataList?.length) return '';
    return (
      <Tag className="tag" color="#e9f0fe">
        {objKey === 'type' ? '类型' : ''}
        {objKey === 'status' ? '状态' : ''}：
        {dataList
          .map((item: TASK_TYPE_KEY & TASK_STATUS_KEY) => {
              if (objKey === 'type') return CASE_ENTITY_TYPE_PLA_OBJ[item];
              if (objKey === 'status') return CONF_ENTRY_STATUS_OBJ[item];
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
    return !(!typeFilter?.length && !statusFilter?.length);
  };

  const getParams = () => {
    const formValues = form?.getFieldsValue();
    return {
      name: formValues?.name?.trim() || undefined,
      app: formValues?.app || undefined,
      updatedBy: formValues?.updatedBy || undefined,
      statusList: statusFilter?.length ? statusFilter : undefined,
      typeList: typeFilter?.length ? typeFilter : undefined,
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
      name: undefined,
      number: undefined,
      plannedStartTime: undefined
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

  const changeUser = (value: any, option: any) => {
    setSelectUser(option);
    setSelectUserKey(option?.value);
  };

  const time = useRef<any>(null);
  const handleSearch = (newValue: string) => {
    if (time.current) {
      clearTimeout(time.current);
    }
    time.current = setTimeout(() => {
      setSearchUser(newValue);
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
  }

  useEffect(() => {
    getUserList();
    getAppList();
  }, []);

  useEffect(() => {
    const data = searchData?.variableSearch;
    if (data) {
      setNameInput(data?.name);

      setCurrents(data?.pageNum);
      setpageSize(data?.pageSize);

      setTypeFilter(data?.typeList);
      setStatusFilter(data?.statusList);
    }
    getTableList({...getParams()});
  }, []);

  return (
    <div className="dataSourceBg">
      <AddEntryModel
        isModalOpen={isModalOpen}
        setIsModalOpen={setIsModalOpen}
        appList={appList}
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
                    // onChange={entityAppHandleChange}
                    options={appList}
                  />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item name="updatedBy" label="更新人" labelCol={{span: 4}}>
                  <Select
                    placeholder="请选择更新人"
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
                {selectList(typeFilter, 'type')}
                {selectList(statusFilter, 'status')}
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
            dataSource={datasource || []}
            columns={columns}
            loading={loading}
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
export default Authorized.useAuthority('/htestautoui/#/conf/entry')(
  ConfEntryTable,
);
