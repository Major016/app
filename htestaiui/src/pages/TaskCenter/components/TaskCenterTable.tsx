/* eslint-disable no-template-curly-in-string */
/*
 * @Description: 任务中心-任务列表-Table
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-11-17 10:00:00
 */

import '../index.less';
import { CloseOutlined } from '@ant-design/icons';
import {Button, Card, Col, DatePicker, Divider, Form, Input, message, Modal, Row, Select, Table, Tag} from 'antd';
import type { TablePaginationConfig } from 'antd/es/table';
import type { FilterValue } from 'antd/es/table/interface';
import React, { useEffect, useState } from 'react';
import { history, useModel } from 'umi';
import dayjs from 'dayjs';
import { SearchIcon } from '@/components/searchIcon';
import {
  TASK_CENTER_TYPE_ENUM,
  TASK_CENTER_STATUS_ENUM,
  TASK_CENTER_PROCESS_METHOD_ENUM,
  ERRORTEXT,
  TASK_CENTER_TYPE_OBJ,
  TASK_CENTER_STATUS_OBJ,
  TASK_CENTER_PROCESS_METHOD_OBJ,
  TASK_CENTER_STATUS_STYLE_OBJ, TASK_TYPE_TABLE_COLOR_MAP,
} from '../constant';
import { formatDateTime, calculateDuration, formatReqId } from '../utils';
import { getTaskCenterList, deleteTaskCenterItem, getProductList } from '@/service/taskCenter';
import { getListOrgUsers } from '@/service/common';
import BeyondOmission from '@/components/beyond-omission';
import AddTaskModal from './AddTaskModal';

const { Option } = Select;

const TaskCenterTable = ({ checkAuthority }: any) => {
  // 搜索记忆功能
  const { taskCenterSearchData, setTaskCenterSearchData } = useModel(
    'useTaskCenterSearchData',
    (model) => {
      return {
        taskCenterSearchData: model.taskCenterSearchData,
        setTaskCenterSearchData: model.setTaskCenterSearchData,
      };
    },
  );

  // 搜索条件
  const [titleInput, setTitleInput] = useState<string | undefined>(undefined);
  const [reqSubmitterSelect, setReqSubmitterSelect] = useState<string | undefined>(undefined);
  const [reqIdInput, setReqIdInput] = useState<string | undefined>(undefined);
  const [productSelect, setProductSelect] = useState<string | undefined>(undefined);
  const [creatorSelect, setCreatorSelect] = useState<string | undefined>(undefined);
  const [plannedStartTime, setPlannedStartTime] = useState<any>(null);

  // 筛选条件
  const [typeFilter, setTypeFilter] = useState<any>([]);
  const [processMethodFilter, setProcessMethodFilter] = useState<any>([]);
  const [statusFilter, setStatusFilter] = useState<any>();

  // 表格数据
  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]);
  const [currents, setCurrents] = useState(1);
  const [totals, setTotals] = useState(0);
  const [pageSize, setPageSize] = useState(10);

  // 新增弹窗
  const [isModalOpen, setIsModalOpen] = useState(false);

  // 产品列表
  const [productList, setProductList] = useState<any[]>([]);

  // 用户列表（需求提交人和创建人共用）
  const [userList, setUserList] = useState<any[]>([]);

  // 获取用户列表
  const getUserList = async () => {
    const res = await getListOrgUsers({});
    if (Number(res.code) === 10000) {
      setUserList(
        res?.data?.map((item: any) => ({
          owner: item?.userName,
          userId: item?.userId,
          pinyin: item?.userName + '-' + item?.pinyin
        })) || []
      );
    } else {
      message.error(res?.message || ERRORTEXT);
    }
  };

  // 获取产品列表
  const fetchProductList = async () => {
    const res = await getProductList();
    if (Number(res.code) === 200) {
      setProductList(res?.data?.list || []);
    } else {
      message.error(res?.message || ERRORTEXT);
    }
  };

  // 初始化数据
  useEffect(() => {
    getUserList();
    fetchProductList();
  }, []);

  // 初始化搜索条件
  useEffect(() => {
    const data = taskCenterSearchData;
    if (data && Object.keys(data).length > 0) {
      // 恢复搜索条件
      setTitleInput(data.title);
      setReqSubmitterSelect(data.requester);
      setReqIdInput(data.reqNo);
      setProductSelect(data.productName);
      setCreatorSelect(data.createdBy);
      setTypeFilter(data.taskTypeList || []);
      setProcessMethodFilter(data.processModeList || []);
      setStatusFilter(data.processStatusList);
      // 恢复创建时间范围
      if (data.createdAtStart && data.createdAtEnd) {
        setPlannedStartTime([
          dayjs(data.createdAtStart),
          dayjs(data.createdAtEnd),
        ]);
      } else {
        setPlannedStartTime(null);
      }
      setCurrents(data.pageNum || 1);
      setPageSize(data.pageSize || 10);
      // 使用保存的搜索条件查询
      getTableList(data);
    } else {
      // 首次进入，使用默认条件查询
      const defaultParams = {
        pageSize: 10,
        pageNum: 1,
      };
      getTableList(defaultParams);
    }
  }, []);

  const getTableList = async (params: any) => {
    setLoading(true);
    if (params?.pageNum === 1) setCurrents(1);
    if (params?.pageSize === 10) setPageSize(10);

    try {
      const res = await getTaskCenterList(params);
      if (Number(res.code) === 200) {
        setDatasource(res?.data?.list || []);
        setTotals(res?.data?.total);
      } else {
        message.error(res?.message || ERRORTEXT);
      }
    } catch (error) {
      message.error(ERRORTEXT);
    } finally {
      setLoading(false);
    }
  };

  const tableConfig = {
    pageSize: 10,
    pageNum: 1,
  };

  const handleDelete = async (record: any) => {
    Modal.confirm({
      title: '提示',
      content: `确定要删除任务"${record.title || record.id}"吗？`,
      okText: '确定',
      cancelText: '取消',
      okType: 'danger',
      onOk: async () => {
        try {
          const res = await deleteTaskCenterItem(record);
          if (Number(res.code) === 200) {
            message.success('删除成功');
            const params = { ...getParams() };
            // 保存搜索条件
            setTaskCenterSearchData(params);
            getTableList(params);
          } else {
            message.error(res?.message || ERRORTEXT);
          }
        } catch (error) {
          message.error(ERRORTEXT);
        }
      },
    });
  };

  const handleDetail = (record: any) => {
    // 保存当前搜索条件
    const params = {
      ...getParams(),
      pageNum: currents,
    };
    setTaskCenterSearchData(params);

    // 跳转到详情页
    history.push(`/test/task/center/detail/${record.id}`);
  };

  const columns: any = [
    {
      title: '序号',
      key: 'id',
      dataIndex: 'id',
      width: '80px',
      render: (text: any, record: any, index: number) => {
        return (currents - 1) * pageSize + index + 1;
      },
    },
    {
      title: '标题',
      key: 'title',
      dataIndex: 'title',
      width: '200px',
      render: (text: string) =>
        text ? <BeyondOmission width={195}>{text}</BeyondOmission> : '-',
    },
    {
      title: '处理方式',
      key: 'processMode',
      dataIndex: 'processMode',
      width: '120px',
      filters: TASK_CENTER_PROCESS_METHOD_ENUM,
      filteredValue: processMethodFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: number) =>
        text ? TASK_CENTER_PROCESS_METHOD_OBJ[text] : '-',
    },
    {
      title: '类型',
      key: 'taskType',
      dataIndex: 'taskType',
      width: '240px',
      filters: TASK_CENTER_TYPE_ENUM,
      filteredValue: typeFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: string) => {
        if (!text) return '-';

        // 如果是逗号分隔的字符串，分割成数组
        const typeArray = text.includes(',')
          ? text.split(',').map(item => item.trim()).filter(item => item)
          : [text];

        // 为不同类型设置不同颜色
        const getTypeColor = (type: string) => {
          return TASK_TYPE_TABLE_COLOR_MAP[type] || 'default';
        };

        return (
          <div style={{ display: 'flex', flexWrap: 'nowrap', justifyContent: 'center'}}>
            {typeArray.map((type: string, index: number) => (
              <Tag key={index} color={getTypeColor(type)}>
                {TASK_CENTER_TYPE_OBJ[type] || type}
              </Tag>
            ))}
          </div>
        );
      },
    },
    {
      title: '处理状态',
      key: 'processStatus',
      dataIndex: 'processStatus',
      width: '120px',
      filters: TASK_CENTER_STATUS_ENUM,
      filteredValue: statusFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: string) =>
        text ? (
          <div className="sourceState">
            <div className="sourceStateBox" style={TASK_CENTER_STATUS_STYLE_OBJ[text]}>
              {TASK_CENTER_STATUS_OBJ[text]}
            </div>
          </div>
        ) : '-',
    },
    {
      title: '产品',
      key: 'productName',
      dataIndex: 'productName',
      width: '150px',
      render: (text: string) =>
        text ? <BeyondOmission width={145}>{text}</BeyondOmission> : '-',
    },
    {
      title: '需求提交人',
      key: 'requester',
      dataIndex: 'requester',
      width: '120px',
      render: (text: string) => text || '-',
    },
    {
      title: 'REQ',
      key: 'reqNo',
      dataIndex: 'reqNo',
      width: '120px',
      render: (text: string) => {
        if (!text) return '-';

        // 提取纯数字部分，支持 "REQ-1008" 或 "1008" 格式
        return (
          <a
            href={`http://jira.caijj.net/browse/${text}`}
            target="_blank"
            rel="noopener noreferrer"
            style={{ color: '#1890ff' }}
          >
            {text}
          </a>
        );
      },
    },
    {
      title: '创建人',
      key: 'createdBy',
      dataIndex: 'createdBy',
      width: '100px',
      render: (text: string) => text || '-',
    },
    {
      title: '创建时间',
      key: 'createdAt',
      dataIndex: 'createdAt',
      width: '180px',
      render: (text: string) => formatDateTime(text),
    },
    {
      title: '完成时间',
      key: 'completedAt',
      dataIndex: 'completedAt',
      width: '180px',
      render: (text: string) => formatDateTime(text),
    },
    {
      title: '耗时',
      key: 'duration',
      dataIndex: 'duration',
      width: '100px',
      render: (text: number, record: any) => {
        if (text) {
          // duration 是秒数，转换为可读格式
          const hours = Math.floor(text / 3600);
          const minutes = Math.floor((text % 3600) / 60);
          const seconds = text % 60;
          if (hours > 0) {
            return `${hours}小时${minutes}分钟`;
          } else if (minutes > 0) {
            return `${minutes}分钟${seconds}秒`;
          } else {
            return `${seconds}秒`;
          }
        }
        return calculateDuration(record.createdAt, record.completedAt);
      },
    },
    {
      title: '操作',
      key: 'action',
      width: '120px',
      fixed: 'right',
      render: (text: any, record: any) => (
        <span>
          <a onClick={() => handleDetail(record)}>详情</a>
          <Divider type="vertical" />
          <a style={{ color: '#ff4d4f' }} onClick={() => handleDelete(record)}>
            删除
          </a>
        </span>
      ),
    },
  ];

  const handleTableChange: any = (
    pagination: TablePaginationConfig,
    filters: Record<string, FilterValue>,
    sorter: any,
    extra: any,
  ) => {
    if (extra.action === 'paginate') {
      const params = getParams();
      setCurrents(pagination.current || 1);
      setPageSize(pagination.pageSize || 10);
      const queryParams = {
        ...params,
        pageSize: pagination?.pageSize,
        pageNum: pagination?.current,
      };
      // 保存搜索条件
      setTaskCenterSearchData(queryParams);
      getTableList(queryParams);
    }
    if (extra.action === 'filter') {
      const param = {
        ...getParams(),
        processStatusList: filters?.processStatus?.length ? filters.processStatus : undefined,
        taskTypeList: filters?.taskType?.length ? filters.taskType : undefined,
        processModeList: filters?.processMode?.length ? filters.processMode : undefined,
      };
      setTypeFilter(filters?.taskType);
      setProcessMethodFilter(filters?.processMode);
      setStatusFilter(filters?.processStatus);
      // 保存搜索条件
      setTaskCenterSearchData({ ...param, ...tableConfig });
      getTableList({ ...param, ...tableConfig });
    }
  };

  const delData = (type: string) => {
    if (type === 'taskType') {
      setTypeFilter([]);
      const params = {
        ...getParams(),
        taskTypeList: undefined,
      };
      setTaskCenterSearchData(params);
      getTableList(params);
    }
    if (type === 'processMode') {
      setProcessMethodFilter([]);
      const params = {
        ...getParams(),
        processModeList: undefined,
      };
      setTaskCenterSearchData(params);
      getTableList(params);
    }
    if (type === 'processStatus') {
      setStatusFilter([]);
      const params = {
        ...getParams(),
        processStatusList: undefined,
      };
      setTaskCenterSearchData(params);
      getTableList(params);
    }
  };

  const delAll = () => {
    setStatusFilter([]);
    setTypeFilter([]);
    setProcessMethodFilter([]);
    const params = {
      ...getParams(),
      taskTypeList: undefined,
      processModeList: undefined,
      processStatusList: undefined,
    };
    setTaskCenterSearchData(params);
    getTableList(params);
  };

  const selectList = (dataList: any, objKey: string) => {
    if (!dataList?.length) return '';
    let labelText = '';
    let displayText = '';

    if (objKey === 'taskType') {
      labelText = '类型';
      displayText = dataList.map((item: string) => TASK_CENTER_TYPE_OBJ[item] || item).join('、');
    } else if (objKey === 'processMode') {
      labelText = '处理方式';
      displayText = dataList.map((item: number) => TASK_CENTER_PROCESS_METHOD_OBJ[item]).join('、');
    } else if (objKey === 'processStatus') {
      labelText = '处理状态';
      displayText = dataList.map((item: string) => TASK_CENTER_STATUS_OBJ[item]).join('、');
    }

    return (
      <Tag className="tag" color="#e9f0fe">
        {labelText}：{displayText}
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
    return !!(typeFilter?.length || processMethodFilter?.length || statusFilter?.length);
  };

  const getParams = () => {
    // 处理创建时间范围
    let createdAtStart: string | undefined = undefined;
    let createdAtEnd: string | undefined = undefined;
    if (plannedStartTime && plannedStartTime.length === 2) {
      createdAtStart = plannedStartTime[0]?.format('YYYY-MM-DD HH:mm:ss');
      createdAtEnd = plannedStartTime[1]?.format('YYYY-MM-DD HH:mm:ss');
    }

    return {
      title: titleInput?.trim() || undefined,
      requester: reqSubmitterSelect || undefined,
      reqNo: reqIdInput?.trim() || undefined,
      productName: productSelect || undefined,
      createdBy: creatorSelect || undefined,
      createdAtStart,
      createdAtEnd,
      processStatusList: statusFilter?.length ? statusFilter : undefined,
      taskTypeList: typeFilter?.length ? typeFilter : undefined,
      processModeList: processMethodFilter?.length ? processMethodFilter : undefined,
      pageSize,
      pageNum: 1,
    };
  };

  const onReset = () => {
    setTitleInput(undefined);
    setReqSubmitterSelect(undefined);
    setReqIdInput(undefined);
    setProductSelect(undefined);
    setCreatorSelect(undefined);
    setPlannedStartTime(null); // 重置创建时间
    const param = {
      processStatusList: statusFilter?.length ? statusFilter : undefined,
      taskTypeList: typeFilter?.length ? typeFilter : undefined,
      processModeList: processMethodFilter?.length ? processMethodFilter : undefined,
      pageSize: 10,
      pageNum: 1,
    };
    // 清空搜索记忆
    setTaskCenterSearchData(param);
    getTableList({ ...param });
  };

  const onQuery = () => {
    const param = {
      ...getParams(),
    };
    // 保存搜索条件
    setTaskCenterSearchData(param);
    getTableList({ ...param });
  };

  const handleAddTask = () => {
    setIsModalOpen(true);
  };

  return (
    <div className="dataSourceBg">
      <AddTaskModal
        isModalOpen={isModalOpen}
        setIsModalOpen={setIsModalOpen}
        getTableList={() => {
          const params = { ...getParams() };
          setTaskCenterSearchData(params);
          getTableList(params);
        }}
        userList={userList}
        productList={productList}
      />
      <div className="innerTaskCenter">
        <Card className="antd-Crud-filter">
          <div className="top_btns">
            <Button type="primary" onClick={handleAddTask}>
              新增
            </Button>
          </div>
          <Form className="sampleForm">
            <Row justify="space-between" wrap={false}>
              <Col span={8}>
                <Form.Item
                  label="标题"
                  labelCol={{ span: 4 }}
                >
                  <Input
                    placeholder="请输入标题"
                    value={titleInput}
                    onChange={(e) => setTitleInput(e.target.value)}
                    onPressEnter={onQuery}
                    allowClear
                  />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item
                  label="REQ"
                  labelCol={{ span: 4 }}
                >
                  <Input
                    placeholder="请输入REQ编号，模糊查询"
                    value={reqIdInput}
                    onChange={(e) => setReqIdInput(e.target.value)}
                    onPressEnter={onQuery}
                    allowClear
                  />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item
                  label="产品"
                  labelCol={{ span: 4 }}
                >
                  <Select
                    placeholder="请选择产品"
                    value={productSelect}
                    onChange={(val) => setProductSelect(val)}
                    allowClear
                    showSearch
                  >
                    {productList.map((item: any) => (
                      <Option key={item?.id || item?.productId || item} value={item?.productName || item?.name || item}>
                        {item?.productName || item?.name || item}
                      </Option>
                    ))}
                  </Select>
                </Form.Item>
              </Col>
            </Row>
            <Row justify="space-between" wrap={false}>
              <Col span={8}>
                <Form.Item
                  label="需求提交人"
                  labelCol={{ span: 4 }}
                >
                  <Select
                    placeholder="请选择需求提交人"
                    value={reqSubmitterSelect}
                    onChange={(val) => setReqSubmitterSelect(val)}
                    allowClear
                    showSearch
                    options={userList}
                    optionFilterProp="owner"
                    fieldNames={{label: 'owner', value: 'owner'}}
                  />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item
                  label="创建人"
                  labelCol={{ span: 4 }}
                >
                  <Select
                    placeholder="请选择创建人"
                    value={creatorSelect}
                    onChange={(val) => setCreatorSelect(val)}
                    allowClear
                    showSearch
                    options={userList}
                    optionFilterProp="owner"
                    fieldNames={{label: 'owner', value: 'owner'}}
                  />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item
                  label="创建时间"
                  labelCol={{ span: 4 }}
                >
                  <DatePicker.RangePicker
                    placeholder={['请选择创建时间', '请选择结束时间']}
                    value={plannedStartTime}
                    onChange={(val) => setPlannedStartTime(val)}
                    style={{ width: '100%' }}
                    allowClear
                  />
                </Form.Item>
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
          </Form>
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
                {selectList(typeFilter, 'taskType')}
                {selectList(processMethodFilter, 'processMode')}
                {selectList(statusFilter, 'processStatus')}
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
            scroll={{ x: 1800 }}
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

export default TaskCenterTable;

