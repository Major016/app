/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-账号列表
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
import React, {useEffect, useState, useRef} from 'react';
import {useModel} from 'umi';
import BeyondOmission from "@/pages/task/components/beyond-omission";
import {
  ERRORTEXT
} from "@/pages/task/constant";
import {TASK_STATUS_KEY, TASK_TYPE_KEY} from '@/pages/task/type';
import {getListAccountInfo} from "@/service/config";
import {
  CASE_DATASOURCE_TYPE_OBJ,
  CONF_ENTRY_STATUS_OBJ,
} from "@/pages/config/constant";
import {getListOrg, getListOrgUsers} from "@/service";
import {getPreviousRoute} from "@/utils/route";
import AddAccountModel from "@/pages/config/components/model/addAccountModel";

const ConfAccountTable = () => {
  const [form] = Form.useForm();
  const [userList, setUserList] = useState<any>([]);
  const [typeFilter, setTypeFilter] = useState<any>(null);
  const [statusFilter, setStatusFilter] = useState<any>(null);
  const [isModalOpen, setIsModalOpen] = useState<boolean>(false);
  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setpageSize] = useState(10);
  const [org, setOrg] = useState<any>(null);
  const [orgList, setOrgList] = useState<any>([]);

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
    const res = await getListAccountInfo(params);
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
      title: '账号',
      key: 'account',
      dataIndex: 'account',
      width: '210px',
      render: (text: string, record: any) =>
        text ? <BeyondOmission width={205} path={`/htestautoui/#/config/account/detail/${record?.id}`}>{text}</BeyondOmission> : '-'
    },
    {
      title: '姓名',
      key: 'owner',
      dataIndex: 'owner',
      width: '120px',
    },
    {
      title: '测试组',
      key: 'org',
      dataIndex: 'org',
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


  const time = useRef<any>(null);
  const handleSearch = (newValue: string) => {
    if (time.current) {
      clearTimeout(time.current);
    }
    time.current = setTimeout(() => {
      // setSearchUser(newValue);
    }, 500);
  };

  const selectList = (dataList: any, objKey: string) => {
    if (!dataList?.length) return '';
    return (
      <Tag className="tag" color="#e9f0fe">
        {objKey === 'type' ? '类型' : ''}
        {objKey === 'status' ? '状态' : ''}：
        {dataList
          .map((item: TASK_TYPE_KEY & TASK_STATUS_KEY) => {
              if (objKey === 'type') return CASE_DATASOURCE_TYPE_OBJ[item];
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
      account: formValues?.account?.trim() || undefined,
      owner: formValues?.owner || undefined,
      org: formValues?.org || undefined,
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
      account: undefined,
      owner: undefined,
      org: undefined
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

  const getUserList = async () => {
    const res = await getListOrgUsers();
    if (Number(res.code) === 10000) {
      setUserList(
        res?.data?.map((item: any) => ({
          owner: item?.userName,
          userId: item?.userId,
          pinyin: item?.userName + '-' + item?.pinyin
        }))
      );
    } else {
      message.error(res?.message || ERRORTEXT);
    }
  };


  const addEntry = () => {
    setIsModalOpen(true);
  }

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
    }
    getTableList({...getParams()});
  }, []);

  return (
    <div className="dataSourceBg">
      <AddAccountModel
        isModalOpen={isModalOpen}
        setIsModalOpen={setIsModalOpen}
        getTableList={getTableList}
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
          </div>
          <Form form={form} className="sampleForm">
            <Row justify="space-between" wrap={false}>
              <Col span={8}>
                <Form.Item
                  name="account"
                  label="账号"
                  labelCol={{span: 4}}
                >
                  <Input
                    placeholder="请输入账号，模糊查询"
                    onPressEnter={() => onQuery()}
                    allowClear
                  />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item name="owner" label="姓名" labelCol={{span: 4}}>
                  <Select
                    placeholder="请选择姓名"
                    showSearch
                    allowClear
                    options={userList}
                    optionFilterProp="owner"
                    fieldNames={{label: 'owner', value: 'owner'}}
                  />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item
                  name="org"
                  label="测试组"
                  // className="formItemLabelStyle"
                  labelCol={{ span: 4 }}
                >
                  <Select
                    placeholder="请选择测试组"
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
export default Authorized.useAuthority('/htestautoui/#/conf/account')(
  ConfAccountTable,
);
