/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  增量覆盖率-列表页
 * @Author: lingwenjian@lattebank.com
 * @Date: 2024-05-24 11:39:07
 */

import './index.less';
import {Authorized} from '@lattebank/antd-plus';
import {Button, Card, Col, Divider, Form, Input, message, Row, Select, Table} from 'antd';
import moment from 'moment';
import type {TablePaginationConfig} from 'antd/es/table';
import type {FilterValue} from 'antd/es/table/interface';
import React, {useEffect, useRef, useState} from 'react';
import {useModel} from 'umi';
import {list} from "@/service/htestcoverage";
import {getListApp, getListOrgUsers} from "@/service";
import GenerateIncrementalReportModel from "@/pages/htestcoverage/model/generateIncrementalReport";


const HtestcoverageTable = ({checkAuthority}: any) => {
    const [form] = Form.useForm();

    const [userList, setUserList] = useState<any>([]);
    const [appList, setAppList] = useState<any>(null);
    const [rowRecord, setRowRecord] = useState({});
    const [isModalOpen, setIsModalOpen] = useState<boolean>(false);
    const [loading, setLoading] = useState(false);

    const [variableList, setVariableList] = useState([]); // 表格数据
    const [currents, setCurrents] = useState(1); // 当前页码
    const [totals, setTotals] = useState(0); // 总条数
    const [pageSize, setpageSize] = useState(10);

    const {searchData, setSearchData} = useModel(
        'useSearchParams',
        (model) => ({
            searchData: model.searchData,
            setSearchData: model.setSearchData,
        }),
    );

    useEffect(() => {
        getUserList();
        getAppList();
    }, []);

    const getTableList = async (params: any) => {
        setLoading(true);
        if (params?.pageNum === 1) setCurrents(1);
        if (params?.pageSize === 10) setpageSize(10);
        const res = await list(params);
        if (Number(res.code) === 200) {
            setVariableList(res?.data?.list || []);
            setTotals(res?.data?.total);
            setLoading(false);
        } else {
            setLoading(false);
            message.error(res?.message || "获取覆盖率报告列表失败，请稍后重试或者联系测开");
        }
    };

    const tableConfig = {
        pageSize: 10,
        pageNum: 1,
    };

    const columns: any = [
        {
            title: 'ID',
            key: 'id',
            dataIndex: 'id',
            width: '80px',
        },
        {
            title: 'JIRA_DESC',
            key: 'jira_desc',
            dataIndex: 'jira_desc',
            width: '300px',
        },
        {
            title: '覆盖率详情',
            key: 'coverages',
            dataIndex: 'coverages',
            width: '150px',
            render: (text: string) => {
                if (!text) return null; // 检查 text 是否为 undefined 或空字符串
                const coverageItems = text.split(',').map((item: string) => {
                    const [prefix, suffix] = item.split(':');
                    const [artifact, , version] = prefix.split('@');
                    const percentage = parseFloat(suffix);
                    let color = '';

                    if (percentage < 30) {
                        color = 'red';
                    } else if (percentage >= 30 && percentage < 70) {
                        color = 'orange';
                    } else {
                        color = 'green';
                    }

                    return (
                        <div key={artifact} style={{display: 'inline-block', marginRight: '10px'}}>
                            <span>{artifact}-</span>
                            <span style={{color: 'darkgray'}}>{version}</span>
                            <span style={{color}}> ({percentage}%)</span>
                        </div>
                    );
                });

                return <div>{coverageItems}</div>;
            },
        },
        {
            title: '状态',
            key: 'status',
            dataIndex: 'status',
            width: '150px',
            render: (text: string) => {
                let color = '';
                if (text === 'SUCCESS') {
                    color = 'green'; // 设置成功状态为绿色
                } else if (text === 'FAIL') {
                    color = 'red'; // 设置失败状态为红色
                } else {
                    color = 'black'; // 其他状态为黑色
                }
                return <span style={{color}}>{text}</span>;
            },
        },
        {
            title: '创建人',
            key: 'created_by',
            dataIndex: 'created_by',
            width: '100px',
            render: (text: string) => <div>{text || '-'}</div>,
        },
        {
            title: '创建时间',
            key: 'created_at',
            dataIndex: 'created_at',
            width: '210px',
            render: (text: string) => moment(text).format('YYYY-MM-DD HH:mm:ss'), // 格式化日期时间
        },
        {
            title: '操作',
            key: 'action',
            dataIndex: 'action',
            width: '50px',
            render: (text: any, record: any) => (
                record.status === 'SUCCESS' ?
                    <Button
                        type="link"
                        onClick={() => window.open(`http://172.19.10.185/incremental/${record.id}/index.html`, '_blank')}
                    >
                        查看明细
                    </Button>
                    : null
            ),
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
                natureList: filters?.nature?.length ? filters.nature : undefined,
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
                natureList: filters?.nature?.length ? filters.nature : undefined,
            };
            getTableList({...param, ...tableConfig});
        }
    };

    const getParams = () => {
        const formValues = form?.getFieldsValue();
        return {
            appName: formValues?.appName?.trim() || undefined,
            jiraDesc: formValues?.jiraDesc?.trim() || undefined,
            createdBy: formValues?.createdBy || undefined,
            status: formValues?.status || undefined, // 获取当前的status值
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
            message.error(res?.message || "系统异常，请稍后再试");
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
            message.error(res?.message || "无法获取列表信息");
        }
    };

    const addEntry = () => {
        setIsModalOpen(true);
        setRowRecord({})
    }

    useEffect(() => {
        getUserList();
    }, []);

    useEffect(() => {
        const data = searchData?.variableSearch;
        if (data) {
            setCurrents(data?.pageNum);
            setpageSize(data?.pageSize);
        }
        getTableList({...getParams()});
    }, []);

    return (
        <div className="dataSourceBg">
            <GenerateIncrementalReportModel
                isModalOpen={isModalOpen}
                setIsModalOpen={setIsModalOpen}
                getTableList={getTableList}
                appList={appList}
                rowRecord={rowRecord}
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
                            <Col span={4}>
                                <Form.Item
                                    name="appName"
                                    label="应用名"
                                    labelCol={{span: 5}}
                                >
                                    <Select
                                        placeholder="请选择应用"
                                        showSearch
                                        allowClear
                                        onSearch={handleSearch}
                                        options={appList}
                                    />
                                </Form.Item>
                            </Col>
                            <Col span={8}>
                                <Form.Item
                                    name="jiraDesc"
                                    label="jiraDesc"
                                    labelCol={{span: 4}}
                                >
                                    <Input
                                        placeholder="请输入需求信息，模糊查询"
                                        onPressEnter={() => onQuery()}
                                        allowClear
                                    />
                                </Form.Item>
                            </Col>
                            <Col span={4}>
                                <Form.Item name="status" label="状态" labelCol={{span: 4}}>
                                    <Select
                                        placeholder="请选择状态"
                                        onChange={() => onQuery()}
                                        allowClear
                                    >
                                        <Select.Option value="SUCCESS" style={{color: 'green'}}>SUCCESS</Select.Option>
                                        <Select.Option value="FAIL" style={{color: 'red'}}>FAIL</Select.Option>
                                        <Select.Option value="INIT">INIT</Select.Option>
                                        <Select.Option value="PROCESS">PROCESS</Select.Option>
                                    </Select>
                                </Form.Item>
                            </Col>
                            <Col span={4}>
                                <Form.Item name="createdBy" label="创建人" labelCol={{span: 4}}>
                                    <Select
                                        placeholder="请选择创建人"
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
                    <Table
                        dataSource={variableList || []}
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
export default Authorized.useAuthority('/htestautoui/#/htestcoverage/list')(
    HtestcoverageTable,
);
