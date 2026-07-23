/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务模块-执行列表-Antd
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-28 10:39:07
 */
import '../index.less'
import {Table, message, Card, Dropdown, Space, Button, Row, Col, Form, Input, Divider, Select as Selects} from 'antd';
import React, {useState, useEffect} from "react";
import {DownOutlined} from '@ant-design/icons';
import {getTaskCaseTestingAntdList} from "@/service";
import {
  ERRORTEXT,
  TASK_CASE_RUN_ENV_OBJ, TASK_CASE_RUN_FAIL_TYPE_OBJ, TASK_CASE_RUN_STATUS_ENUM,
  TASK_CASE_RUN_STATUS_OBJ, TASK_CASE_TYPE_ENUM
} from "@/pages/task/constant";
import {
  CASE_TYPE_OBJ,
} from "@/pages/case/constant";
import {splicingCaseNumber} from "@/pages/task/utils";
import {
  CASE_TESTING_CASE_TYPE,
  CASE_TESTING_RUN_ENV,
  CASE_TESTING_RUN_STATUS,
} from "@/pages/case/type";
import BeyondOmission from "@/pages/task/components/beyond-omission";
import CaseRunModel from "@/pages/task/components/taskDetails/components/model/caseRunModel";
import {useParams, useLocation} from 'umi';
import EditCaseRunFailResultModel
  from "@/pages/task/components/taskDetails/components/model/editCaseRunFailResultModel";

const index = (props: any) => {
  const {taskId, activeTab} = props;
  const [form] = Form.useForm();
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setPageSize] = useState(10);
  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [isModalOpen, setIsModalOpen] = useState<boolean>(false);
  const [isEditModalOpen, setIsEditModalOpen] = useState<boolean>(false);
  const [runAll, setRunAll] = useState(false);

  // 定时刷新数据
  useEffect(() => {
    if (activeTab === '3') {
      const intervalId = setInterval(() => {
        pageChange(currents, pageSize);
      }, 2000); // 每2秒刷新一次
      return () => clearInterval(intervalId);
    }
  }, [activeTab, currents, pageSize]);

  useEffect(() => {
    getTableList({...getParams()});
  }, []);

  const columns: any = [
    {
      title: '编号',
      key: 'caseId',
      dataIndex: 'caseId',
      width: 140,
      fixed: 'left',
      render: (text: any) => splicingCaseNumber(text),
    },
    {
      title: '名称',
      key: 'name',
      dataIndex: 'name',
      width: 250,
      render: (text: string, record: any) => text ? <BeyondOmission width={240}>{text}</BeyondOmission> : '-',
    },
    {
      title: '类型',
      key: 'caseType',
      dataIndex: 'caseType',
      width: 100,
      render: (text: CASE_TESTING_CASE_TYPE) =>
        text >= 0 ? (
          <div className="sourceState">
            <div className="sourceStateBox">
              {CASE_TYPE_OBJ[text]}
            </div>
          </div>
        ) : (
          '-'
        ),
    },
    {
      title: '执行环境',
      key: 'runEnv',
      dataIndex: 'runEnv',
      width: 100,
      render: (text: CASE_TESTING_RUN_ENV) =>
        text ? (
          <div className="sourceState">
            <div className="sourceStateBox">
              {TASK_CASE_RUN_ENV_OBJ[text]}
            </div>
          </div>
        ) : (
          '-'
        ),
    },
    {
      title: '执行次数',
      key: 'runTimes',
      dataIndex: 'runTimes',
      width: 100,
    },
    {
      title: '执行状态',
      key: 'runStatus',
      dataIndex: 'runStatus',
      width: 120,
      render: (text: CASE_TESTING_RUN_STATUS) =>
        text >= 0 ? (
          <div className="sourceState">
            <div className="sourceStateBox">
              {TASK_CASE_RUN_STATUS_OBJ[text]}
            </div>
          </div>
        ) : (
          '-'
        ),
    },
    {
      title: '执行耗时(ms)',
      key: 'runDuration',
      dataIndex: 'runDuration',
      width: 120,
    },
    {
      title: '执行开始时间',
      key: 'runStartTime',
      dataIndex: 'runStartTime',
      width: 150,
      // render: (text: any, record: any) => {
      //   return text ? (timestampFormatDate(text)) : ('-')
      // }
    },
    {
      title: '执行结束时间',
      key: 'runEndTime',
      dataIndex: 'runEndTime',
      width: 150,
    },
    {
      title: '执行人',
      key: 'runBy',
      dataIndex: 'runBy',
      width: 120,
    },
    {
      title: '失败类型',
      key: 'failType',
      dataIndex: 'failType',
      width: 80,
      render: (text: any) =>
        text >= 0 ? TASK_CASE_RUN_FAIL_TYPE_OBJ[text] : '-',
    },
    {
      title: '失败描述',
      key: 'failResult',
      dataIndex: 'failResult',
      width: 80,
      render: (text: string, record: any) => text ? <BeyondOmission width={75}>{text}</BeyondOmission> : '-',
    },
    {
      align: 'center',
      title: '操作',
      fixed: 'right',
      width: 150,
      render: (text: string, record: any) => {
        return (
          <Space size={'small'}>
            {/* 管理员 edit 权限code */}
            <Button
              type="link"
              size="small"
              onClick={() => runCase(record)}
            >
              执行
            </Button>
            <Button
              type="link"
              size="small"
              onClick={() => linkRunCase(record)}
            >
              执行详情
            </Button>
          </Space>
        );
      },
    },
  ];

  const getTableList = async (params: any) => {
    // setLoading(true);
    if (params?.pageNum === 1) setCurrents(1);
    if (params?.pageSize === 10) setPageSize(10);
    const res = await getTaskCaseTestingAntdList({...params, taskId: taskId});
    if (Number(res.code) === 10000) {
      setDatasource(res?.data?.list || []);
      setTotals(res?.data?.total);
      setCurrents(res?.data?.pageNum);
      setPageSize(res?.data?.pageSize);
      // setLoading(false);
    } else {
      // setLoading(false);
      message.error(res?.message || ERRORTEXT);
    }
  };

  const getParams = () => {
    return {
      ...form.getFieldsValue(),
      pageSize,
      pageNum: 1,
    };
  };

  const pageChange: any = (page: any, pageSize: any) => {
    const params = getParams();
    setCurrents(page);
    setPageSize(pageSize);
    getTableList({
      ...params,
      pageNum: page,
      pageSize: pageSize,
    });
  };

  const linkRunCase = (record: any) => {
    if (record?.runStatus !== 1) {
      //@ts-ignore
      window._qk_openUrl(`/htestautoui/#/task/report/detail/${taskId}/${record?.caseId}/${record?.caseType}`);
    } else {
      message.warning("该用例还未执行！")
    }
  }

  const batchRunCase = () => {
    if (selectedRowKeys && selectedRowKeys.length > 0) {
      setIsModalOpen(true)
      setRunAll(false)
    } else {
      message.warning("请选择要执行的用例！")
    }
  }

  const batchEditRunCase = () => {
    if (selectedRowKeys && selectedRowKeys.length > 0) {
      const selectRecords = datasource.filter((item: any) => selectedRowKeys.includes(item?.id))
      const editRecord = selectRecords.find((item: any) => item?.runStatus !== 5)
      if (editRecord) {
        message.warning("选择的用例包含非失败的用例！")
      } else {
        setIsEditModalOpen(true)
      }
    } else {
      message.warning("请选择要分析的用例！")
    }
  }

  const runCase = (record: any) => {
    if (record?.id) {
      setIsModalOpen(true)
      setRunAll(false)
      setSelectedRowKeys([record?.id])
    }
  }

  const items = [
    {
      label: '批量执行',
      key: '1',
      onClick: batchRunCase,
    },
    {
      label: '全部执行',
      key: '2',
      onClick: () => {
        setIsModalOpen(true)
        setRunAll(true);
      },
    },
    {
      label: '失败原因分析',
      key: '3',
      onClick: batchEditRunCase,
    },
  ];

  const menuProps = {
    items: items
  };

  const onReset = () => {
    form?.resetFields();
    const params = getParams();
    getTableList({
      ...params,
      pageNum: currents,
      pageSize: pageSize,
    });
  }

  const onQuery = () => {
    const params = getParams();
    getTableList({
      ...params,
      pageNum: currents,
      pageSize: pageSize,
    });
  }

  const onSelectChange = (newSelectedRowKeys: React.Key[]) => {
    console.log('selectedRowKeys changed: ', newSelectedRowKeys);
    setSelectedRowKeys(newSelectedRowKeys);
  };

  const rowSelection = {
    selectedRowKeys,
    columnWidth: 50,
    onChange: onSelectChange,
  };

  return (
    <div>
      <CaseRunModel
        isModalOpen={isModalOpen}
        setIsModalOpen={setIsModalOpen}
        taskId={taskId}
        runIds={selectedRowKeys}
        runAll={runAll}
        getTableList={onQuery}
        setSelectedRowKeys={setSelectedRowKeys}
      />
      <EditCaseRunFailResultModel
        isEditModalOpen={isEditModalOpen}
        setIsEditModalOpen={setIsEditModalOpen}
        taskId={taskId}
        runIds={selectedRowKeys}
        getTableList={onQuery}
        setSelectedRowKeys={setSelectedRowKeys}
      />
      <Card className="antd-Crud-filters">
        <Form form={form}>
          <Row gutter={24}>
            <Col span={8}>
              <Form.Item
                className="formItemLabelStyle"
                label="名称"
                name="name"
              >
                <Input placeholder="请输入ID/名称，支持模糊查询"/>
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                className="formItemLabelStyle"
                label="类型"
                name="caseTypeList"
              >
                <Selects
                  placeholder="请选择类型"
                  allowClear
                  mode='multiple'
                  options={TASK_CASE_TYPE_ENUM}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                className="formItemLabelStyle"
                label="执行状态"
                name="runStatusList"
              >
                <Selects
                  placeholder="请选择执行状态"
                  allowClear
                  mode='multiple'
                  options={TASK_CASE_RUN_STATUS_ENUM}
                />
              </Form.Item>
            </Col>
          </Row>
        </Form>
        <Divider style={{margin: '5px 0'}}/>
        <Row>
          <Col span={8}>
            <Dropdown menu={menuProps}>
              <Space>
                <Button type="primary" style={{width: '120px'}}>
                  执行
                  <DownOutlined rev={undefined}/>
                </Button>
              </Space>
            </Dropdown>
          </Col>
          <Col span={8} offset={8} className='searchButtonClass'>
            <Button onClick={onReset}>重置</Button>
            <Button
              onClick={onQuery}
              type="primary"
              style={{marginLeft: '10px'}}
            >
              查询
            </Button>
          </Col>
        </Row>
      </Card>
      <Card style={{marginTop: '16px'}}>
        <Table
          dataSource={datasource || []}
          columns={columns}
          loading={loading}
          rowKey='id'
          // scroll={{y: 500}}
          scroll={{ x: 'max-content', y: 500 }}
          pagination={{
            total: totals,
            current: currents,
            pageSize,
            showSizeChanger: true,
            showQuickJumper: true,
            showTotal: (total) => `共 ${total} 条`,
            onChange: (page, pageSizes) => {
              pageChange(page, pageSizes);
            },
          }}
          virtual
          className="caseTestingTableClass"
          rowSelection={rowSelection}
        />
      </Card>
    </div>
  );
};

export default index;
