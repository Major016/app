import React, {useState, forwardRef, useImperativeHandle, useRef, useMemo} from "react";
import {Tabs, Spin, Button, message, Dropdown, Space} from 'antd';
import {DownOutlined} from '@ant-design/icons';
import ReqData from "@/pages/case/components/testCase/caseData/reqData";
import RespData from "@/pages/case/components/testCase/caseData/respData";
import AssertData from "@/pages/case/components/testCase/caseData/assertData";
import ActionData from "@/pages/case/components/testCase/caseData/actionData";
import {PositionType} from "@/pages/case/type";
import type {MenuProps} from 'antd';
import {debugTestCase} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";
import DebugTestCaseRunModel from "@/pages/case/components/model/debugTestCaseRunModel";
import TmplData from "@/pages/case/components/testCase/caseData/TmplData";
import RunWebCaseModel from "@/pages/case/components/model/runWebCaseModel";
import TmplAssertData from "@/pages/case/components/testCase/caseData/tmplAssertData";
import TmplActionData from "@/pages/case/components/testCase/caseData/tmplActionData";

const CaseDataTabs = ({caseId, parentCaseId, taskId, caseType, entityType}: any, ref: any) => {

  const caseReqDataRef = useRef<any>();
  const caseRespDataRef = useRef<any>();
  const caseAssertDataRef = useRef<any>();
  const caseActionDataRef = useRef<any>();
  const [keys, setKeys] = useState('1');
  const [loading, setLoading] = useState<boolean>(false);
  const [isModalOpen, setIsModalOpen] = useState<boolean>(false);
  const [isRunModalOpen, setIsRunModalOpen] = useState<boolean>(false);
  const [reqData, setReqData] = useState([]);
  const [record, setRecord] = useState<any>({});
  const [position, setPosition] = useState<PositionType[]>(['right']);


  const items = [
    {label: '调试', key: '1'}, // 菜单项务必填写 key
    {label: '查看历史记录', key: '2'},
    {label: '智能生成并执行', key: '3'},
  ];

  const onClick: MenuProps['onClick'] = async ({key}) => {
    if (key === '1' && entityType === '1') {
      setLoading(true);
      const buildParam = {
        caseId: parentCaseId ? parentCaseId : caseId,
        taskId: taskId,
        subCaseId: parentCaseId ? caseId : undefined,
      }
      const res = await debugTestCase(buildParam);
      if (Number(res.code) === 10000) {
        setRecord(res?.data);
        setIsModalOpen(true);
        setLoading(false);
      } else {
        setLoading(false);
        message.error(res?.message || ERRORTEXT);
      }
    } else if (key === '3' && entityType === '1') {
      setLoading(true);
      const buildParam = {
        caseId: parentCaseId ? parentCaseId : caseId,
        taskId: taskId,
        subCaseId: parentCaseId ? caseId : undefined,
        generateId: parentCaseId ? caseId : undefined,
      }
      const res = await debugTestCase(buildParam);
      if (Number(res.code) === 10000) {
        setRecord(res?.data);
        setIsModalOpen(true);
        setLoading(false);
      } else {
        setLoading(false);
        message.error(res?.message || ERRORTEXT);
      }
    } else if (key === '1' && ['2', '3', '4'].includes(entityType)) {
        setIsRunModalOpen(true);
    } else {
      const defaultUrl = `/htestautoui/#/task/report/detail/${taskId}/${parentCaseId ? parentCaseId : caseId}/${caseType === '1' ? '1' : '2'}`
      // @ts-ignore
      window.open(defaultUrl, '_blank');
    }
  };

  const runWebCase = async (record: any) => {
    const ipAddressAndPort = record?.ipAddress.split('-')
    setLoading(true);
    const buildParam = {
      caseId: parentCaseId ? parentCaseId : caseId,
      taskId: taskId,
      subCaseId: parentCaseId ? caseId : undefined,
      // browserMode: record?.browserMode
      remoteHost: ipAddressAndPort[0],
      remotePort: ipAddressAndPort[1],
    }
    const res = await debugTestCase(buildParam);
    if (Number(res.code) === 10000) {
      setRecord(res?.data);
      setIsRunModalOpen(false);
      setIsModalOpen(true);
      setLoading(false);
    } else {
      setLoading(false);
      message.error(res?.message || ERRORTEXT);
    }
  }

  const OperationsSlot: Record<PositionType, React.ReactNode> = {
    left: <Button className="tabs-extra-demo-button">Left Extra Action</Button>,
    // right: <Button type="primary" onClick={() => onClick()} loading={loading} >调试</Button>,
    right: <Dropdown menu={{items, onClick}} placement="bottomLeft">
      <a onClick={e => e.preventDefault()}>
        <Button type="primary" style={{marginBottom: 16}}>
          <Space>
            操 作
            <DownOutlined rev={undefined}/>
          </Space>
        </Button>
      </a>
    </Dropdown>
  };

  const slot = useMemo(() => {
    if (position.length === 0) return null;
    return position.reduce(
      (acc, direction) => ({...acc, [direction]: OperationsSlot[direction]}),
      {},
    );
  }, [position]);

  useImperativeHandle(ref, () => {
    return {
      GetCaseData,
    };
  });

  const GetCaseData = () => {
    onChange(keys);
  }

  const getCaseDataItem = (type: any) => {
    const caseDataItem = [
      {
        label: '请求参数',
        key: '1',
        children: <ReqData caseId={caseId} setReqData={setReqData} ref={caseReqDataRef} setLoading={setLoading}/>
      },
      {
        label: '应答参数',
        key: '2',
        children: <RespData caseId={caseId} reqData={reqData} ref={caseRespDataRef} setLoading={setLoading}/>
      },
      {
        label: '前后置动作', key: '3', children: <ActionData reqData={reqData} caseId={caseId} ref={caseActionDataRef}/>
      },
      {
        label: '过滤与断言', key: '4', children: <AssertData reqData={reqData} caseId={caseId} ref={caseAssertDataRef}/>
      },
    ];

    const tmplCaseDataItem = [
      {
        label: '模板参数',
        key: '1',
        children: <TmplData caseId={caseId} setReqData={setReqData} ref={caseReqDataRef} setLoading={setLoading} source="case"/>
      },
      {
        label: '前后置动作', key: '3', children: <TmplActionData reqData={reqData} caseId={caseId} ref={caseActionDataRef}/>
      },
      {
        label: '传值列表', key: '4', children: <TmplAssertData reqData={reqData} caseId={caseId} ref={caseAssertDataRef}/>
      },
    ]

    if (type === '1') {
      return caseDataItem;
    } else {
      return tmplCaseDataItem;
    }
  }


  const onChange = (key: string) => {
    setKeys(key);
    if (key === '1') {
      caseReqDataRef?.current?.getCaseData()
    } else if (key === '2') {
      caseRespDataRef?.current?.getCaseData()
    } else if (key === '3') {
      caseActionDataRef?.current?.getPreTableData();
      caseActionDataRef?.current?.getAfterTableData();
    } else if (key === '4') {
      caseAssertDataRef?.current?.getTableData()
    }
  };

  return (
    <div>
      <Spin spinning={loading}>
        <DebugTestCaseRunModel isModalOpen={isModalOpen} setIsModalOpen={setIsModalOpen} record={record}
                               parentCaseId={parentCaseId} subCaseId={caseId}/>
        <RunWebCaseModel isModalOpen={isRunModalOpen} setIsModalOpen={setIsRunModalOpen} runWebCase={runWebCase}/>
        <Tabs items={getCaseDataItem(entityType)} activeKey={keys} onChange={onChange} tabBarExtraContent={taskId ? slot : undefined}/>
      </Spin>
    </div>
  )
}

export default forwardRef(CaseDataTabs);
