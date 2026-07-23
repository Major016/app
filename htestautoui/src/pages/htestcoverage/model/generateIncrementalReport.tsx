/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  增量覆盖率-发起覆盖率请求
 * @Author: lingwnejian@lattebank.com
 * @Date: 2024-05-24 11:39:07
 */

import {
    Button,
    Col,
    Form,
    Input,
    message,
    message as Message,
    Modal,
    Row,
    Select,
    Spin,
    Switch,
    Typography
} from 'antd';
import React, {useEffect, useState} from 'react';
import './index.less'
import {CONF_BASELINE_ENUM} from "@/pages/htestcoverage/constant";
import {generate} from "@/service/htestcoverage";
import {getListApp, getListOrgUsers} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";

const {Paragraph} = Typography;

const GenerateIncrementalReportModel = (props: any) => {
    const {isModalOpen, setIsModalOpen, getTableList, rowRecord} = props;
    const [form] = Form.useForm();
    const [loading, setLoading] = useState<boolean>(false);
    const [rows, setRows] = useState([{id: Date.now(), baseline: 'merge_base', merge: true}]);
    const [appList, setAppList] = useState<any>(null);

    useEffect(() => {
        getAppList();
        // 初始化表单的初始值
        form.setFieldsValue({
            [`oldCommit_${rows[0].id}`]: 'merge_base',
            [`merge_${rows[0].id}`]: true,
        });
    }, [form, rows]);

    const handleAddRow = () => {
        if (rows.length < 10) {
            const newId = Date.now();
            setRows([...rows, {id: Date.now(), baseline: 'merge_base', merge: true}]);
            form.setFieldsValue({
                [`oldCommit_${newId}`]: 'merge_base',
                [`merge_${newId}`]: true,
            });
        } else {
            Message.warning('最多只能添加10个应用');
        }
    };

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

    const handleDeleteRow = (id: number) => {
        const updatedRows = rows.filter((row) => row.id !== id);
        setRows(updatedRows);
    };

    const handleOk = async () => {
        await form?.validateFields();
        setLoading(true);
        const values = form?.getFieldsValue();

        const appIncrementalItemList = rows.map((row) => ({
            appName: values[`appName_${row.id}`],
            oldCommit: values[`oldCommit_${row.id}`],
            merge: values[`merge_${row.id}`],
        }));

        const params = {
            appIncrementalItemList,
        }

        try {
            //调用/incremental/generate发起覆盖率
            const {code, message} = await generate(params);
            if (Number(code) === 200) {
                Message.success('操作成功，请稍后查看列表');
                await getTableList();
                setLoading(false);
                handleCancel();
            } else {
                Message.error(message || "系统异常，请稍后再试");
                setLoading(false);
            }
        } catch (err) {
            setLoading(false);
        }
    };

    const handleCancel = () => {
        setIsModalOpen(false);
        setRows([{id: Date.now(), baseline: 'merge_base', merge: true}]); // 重置rows
    };


    const getTitle = () => {
        return rowRecord?.id ? "增量覆盖率" : "新建覆盖率（java app only)";
    }

    return (
        <Modal
            className="addEntryModel"
            title={getTitle()}
            open={isModalOpen}
            width={'60%'}
            maskClosable={false}
            onOk={() => handleOk()}
            okButtonProps={{loading, disabled: loading}}
            onCancel={() => handleCancel()}
            okText="确 认"
            cancelText="取 消"
            forceRender

        >
            <Spin spinning={loading}>
                <Form
                    form={form}
                    labelCol={{span: 6}}
                    wrapperCol={{span: 20}}
                >
                    {rows.map((row, index) => (
                        <Row gutter={16} key={row.id}>
                            <Col span={8}>
                                <Form.Item
                                    label={`应用名`}
                                    name={`appName_${row.id}`}
                                    className="formItemLabelStyle"
                                    rules={[{required: true, message: '请输入应用名'}]}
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
                                <Form.Item
                                    label={`baseline`}
                                    name={`oldCommit_${row.id}`}
                                    className="formItemLabelStyle"
                                    rules={[{required: true, message: '请选择baseline'}]}
                                >
                                    <Select
                                        placeholder="比较基准"
                                        options={CONF_BASELINE_ENUM}
                                        fieldNames={{label: 'text', value: 'value'}}
                                        disabled={rowRecord?.id}
                                    />
                                </Form.Item>
                            </Col>
                            <Col span={6}>
                                <Form.Item
                                    label={`merge`}
                                    name={`merge_${row.id}`}
                                    valuePropName="checked"
                                    className="formItemLabelStyle"
                                >
                                    <Switch checkedChildren="回溯历史" unCheckedChildren="关闭"/>
                                </Form.Item>
                            </Col>
                            <Col span={2} style={{textAlign: 'right'}}>
                                <Button type="link" danger onClick={() => handleDeleteRow(row.id)}
                                        disabled={rows.length <= 1}>
                                    删除
                                </Button>
                            </Col>
                        </Row>
                    ))}
                    <Row justify="space-between" align="middle">
                        <Col>
                            <Paragraph>
                                <strong>baseline:</strong> <span style={{color: '#1890ff'}}>merge_base</span>
                                <span>（系统自动判断增量代码范围，默认选择），  </span><span
                                style={{color: '#1890ff'}}>origin/master</span>
                                <span>（和origin/master对比）</span>
                                <br/>
                                <strong>merge:</strong> <span style={{color: '#52c41a'}}>回溯历史</span>
                                <span>（回溯合并同分支上制品的历史覆盖率信息），  </span><span style={{color: '#ff4d4f'}}>关闭</span>
                                <span>（仅统计本制品最近部署后的覆盖率）</span>
                            </Paragraph>
                        </Col>
                        <Col>
                            <Button type="dashed" onClick={handleAddRow} disabled={rows.length >= 10}>
                                ➕ 增加应用
                            </Button>
                        </Col>
                    </Row>
                </Form>
            </Spin>
        </Modal>
    );
};

export default GenerateIncrementalReportModel;
