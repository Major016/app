/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  资产查询-任务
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
  TASK_TYPE_ENUM,
  TASK_STATUS_ENUM,
  ERRORTEXT,
  TASK_TYPE_OBJ,
  TASK_STATUS_OBJ,
  TASK_STATUS_STYLE_OBJ
} from '@/pages/task/constant';
import {
  parseTableSearchTime,
  splicingTaskNumber,
  splicingStartAndEndDay,
  parseTableSearchTimeFormat_S
} from '@/pages/task/utils'
import { TASK_STATUS_KEY, TASK_TYPE_KEY} from '@/pages/task/type';
import {getPreviousRoute} from "@/utils/route";
import {getTaskListAll} from "@/service/assets";
import {getListOrg, getListOrgUsers} from "@/service";
import BeyondOmissionOpen from "@/pages/assets/components/beyond-omission";

const AssetsTaskTable = ({ checkAuthority }: any) => {
  const location: any = useLocation();
  const addAuth = checkAuthority('variable-edit');
  const configRef = useRef<any>();

  const [nameInput, setNameInput] = useState<any>(undefined);
  const [numberInput, setNumberInput] = useState<any>(undefined);
  const [plannedHeadTime, setPlannedHeadTime] = useState<any>(null);
  const [plannedEndTime, setPlannedEndTime] = useState<any>(null);
  const [actor, setActor] = useState<any>(null);
  const [org, setOrg] = useState<any>(null);
  const [typeFilter, setTypeFilter] = useState<any>([]);
  const [statusFilter, setStatusFilter] = useState<any>([]);

  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setpageSize] = useState(10);

  const [userList, setUserList] = useState<any>([]);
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

  useEffect(() => {
    // setTypeFilter()
    getTableList({...getParams()});
    getUserList();
    getOrgList();
  }, []);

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

  const getUserList = async () => {
    const res = await getListOrgUsers();
    if (Number(res.code) === 10000) {
      setUserList(
        res?.data?.map((item: any) => ({
          userName: item?.userName,
          userId: item?.pinyin,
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
    const res = await getTaskListAll(params);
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
      key: 'number',
      dataIndex: 'number',
      width: '120px',
      render: (text: any) =>
        text ? <BeyondOmission width={115}>{splicingTaskNumber(text)}</BeyondOmission> : '-',
    },
    {
      title: '标题',
      key: 'name',
      dataIndex: 'name',
      width: '250px',
      render: (text: string, record: any) =>
        text ? <BeyondOmissionOpen width={245} path={`/htestautoui/#/task/detail/${record?.number}?activeTab=1`}>{text}</BeyondOmissionOpen> : '-'
    },
    {
      title: '通过率(成功数/总数)',
      key: 'passRate',
      dataIndex: 'passRate',
      width: '120px',
      render: (text: any, record: any) =>
        text >= 0 ?  parseFloat(String(record?.passRate * 100)).toFixed(2) + '%' + '(' + record?.success + '/' + record?.total + ')' : '-',
    },
    {
      title: '类型',
      key: 'type',
      dataIndex: 'type',
      width: '180px',
      filters: TASK_TYPE_ENUM,
      filteredValue: typeFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: TASK_TYPE_KEY, record: any) =>
        text ? ( TASK_TYPE_OBJ[text] ) : ('-'),
    },
    {
      title: '状态',
      key: 'status',
      dataIndex: 'status',
      width: '100px',
      filters: TASK_STATUS_ENUM,
      filteredValue: statusFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: TASK_STATUS_KEY, record: any) =>
        text ? (
          <div className="sourceState">
            <div className="sourceStateBox" style={TASK_STATUS_STYLE_OBJ[text]}>
              {TASK_STATUS_OBJ[text]}
            </div>
          </div>
        ) : (
          '-'
        ),
    },
    {
      title: '计划时间',
      key: 'plannedStartTime',
      dataIndex: 'plannedStartTime',
      width: '180px',
      render: (text: string, record: any) =>
        text ? <BeyondOmission width={175}>{splicingStartAndEndDay(text, record?.plannedEndTime)}</BeyondOmission> : '-',
    },
    {
      title: '负责人',
      key: 'actor',
      dataIndex: 'actor',
      width: '100px',
      render: (text: string) => <div>{text || '-'}</div>,
    },
    {
      title: '负责组',
      key: 'org',
      dataIndex: 'org',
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
          .map((item: TASK_TYPE_KEY & TASK_STATUS_KEY) =>
            {
              if (objKey === 'type') return TASK_TYPE_OBJ[item];
              if (objKey === 'status') return TASK_STATUS_OBJ[item];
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
    if (!typeFilter?.length && !statusFilter?.length) {
      return false;
    }
    return true;
  };

  const getParams = () => {
    return {
      name: nameInput?.trim() || undefined,
      number: numberInput?.trim() || undefined,
      actor: actor || undefined,
      org: org || undefined,
      plannedHeadTime: parseTableSearchTimeFormat_S(plannedHeadTime) || undefined,
      plannedEndTime: parseTableSearchTimeFormat_S(plannedEndTime) || undefined,
      statusList: statusFilter?.length ? statusFilter : undefined,
      typeList: typeFilter?.length ? typeFilter : undefined,
      pageSize,
      pageNum: 1,
    };
  };

  const changeInput = (e: any, type: string) => {
    if (type === 'name') setNameInput(e?.target?.value);
    if (type === 'number') setNumberInput(e?.target.value);
  };
  const onReset = () => {
    setNameInput(undefined);
    setNumberInput(undefined);
    setPlannedHeadTime(null);
    setPlannedEndTime(null);
    setActor(null);
    setOrg(null);
    setSearchData({
      variableSearch: { pageNum: 1, pageSize: 10 },
    });
    const param = {
      ...getParams(),
      name: undefined,
      number: undefined,
      plannedHeadTime: undefined,
      plannedEndTime: undefined,
      actor: undefined,
      org: undefined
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
      setNumberInput(data?.number);
      setNameInput(data?.name);
      setPlannedHeadTime(data?.plannedHeadTime)
      setPlannedEndTime(data?.plannedEndTime)
      setActor(data?.actor)
      setOrg(data?.actor);
      setCurrents(data?.pageNum);
      setpageSize(data?.pageSize);

      setTypeFilter(data?.typeList);
      setStatusFilter(data?.statusList);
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
                      value={numberInput}
                      onChange={(e) => {
                        changeInput(e, 'number');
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
                    label="计划开始时间"
                    className="formItemLabelStyle"
                    labelCol={{ span: 4 }}
                  >
                    <DatePicker.RangePicker
                      showTime={{ format: 'HH:mm:ss' }}
                      format="YYYY-MM-DD HH:mm:ss"
                      placeholder={['请选择开始日期', '请选择结束日期']}
                      value={plannedHeadTime}
                      onChange={(val) => setPlannedHeadTime(val)}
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
                      value={actor}
                      onSearch={handleSearch}
                      options={userList}
                      optionFilterProp="userName"
                      onChange={(val) => setActor(val)}
                      fieldNames={{label: 'userName', value: 'userId'}}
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
                    label="计划结束时间"
                    className="formItemLabelStyle"
                    labelCol={{ span: 4 }}
                  >
                    <DatePicker.RangePicker
                      showTime={{ format: 'HH:mm:ss' }}
                      format="YYYY-MM-DD HH:mm:ss"
                      placeholder={['请选择开始日期', '请选择结束日期']}
                      value={plannedEndTime}
                      onChange={(val) => setPlannedEndTime(val)}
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
            // scroll={{ x: 1510 }}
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
export default Authorized.useAuthority('/htestautoui/#/assets/task')(
  AssetsTaskTable,
);
