/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-执行报告
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-28 13:39:07
 */


import React, {useRef, useState, useEffect} from 'react';
import {Spin, Tabs} from 'antd';
import SortTreeLeft from '../debugTestCaseRunModel/sortTreeLeft';
import {env} from "@/utils/amisEnv";
import {AlertComponent, render as renderAmis} from '@dataseed/amis';
import {reportDetailFn} from "@/pages/task/components/taskDetails/amisJson/testReport/reportDetail";
import ApiDetail from "@/pages/task/components/taskDetails/testReport/apiDetail";
import {CaseInfo} from "@/pages/task/components/taskDetails/testReport/caseInfo";
import ReqInfo from "@/pages/task/components/taskDetails/testReport/reqInfo";
import RespInfo from "@/pages/task/components/taskDetails/testReport/respInfo";
import {ScopedContext} from '@dataseed/amis';
import ActionInfo from "@/pages/task/components/taskDetails/testReport/actionInfo";
import AssertInfo from "@/pages/task/components/taskDetails/testReport/assertInfo";
import TmplDetail from "@/pages/task/components/taskDetails/testReport/tmplDetail";
import TmplReqInfo from "@/pages/task/components/taskDetails/testReport/tmplReqInfo";
import {EntityCaseType} from "@/pages/task/constant";

const DebugTestReport = (props: any) => {
  const { leftTreeData, lastLogId, count} = props;
  const apiInfoRef = useRef<any>(null);
  const reqInfoRef = useRef<any>(null);
  const respInfoRef = useRef<any>(null);
  const actionInfoRef = useRef<any>(null);
  const assertInfoRef = useRef<any>(null);
  const tmplInfoRef = useRef<any>(null);
  const tmplReqInfoRef = useRef<any>(null);
  const [keys, setKeys] = useState('1');
  const sortTreeRef = useRef<any>(null);
  const [basicInfo, setBasicInfo] = useState<any>({});
  const [stepsInfo, setStepsInfo] = useState<any>({});
  const [loading, setLoading] = useState<boolean>(false);

  const reloadCurrentTab = (key: any) => {
    const scopedContext: any = ScopedContext;
    if (key==='3') {
      scopedContext?._currentValue
        ?.getComponentById('task_report_case_detail_page')
        ?.reload?.();
    } else if (key === '2') {
      apiInfoRef?.current?.refGetCaseData();
    } else if (key === '4') {
      reqInfoRef?.current?.refGetTableData();
    }else if (key === '5') {
      respInfoRef?.current?.refGetTableData();
    } else if (key === '6') {
      actionInfoRef?.current?.getPreTableData();
      actionInfoRef?.current?.getAfterTableData();
    } else if (key === '7') {
      assertInfoRef?.current?.getTableData();
    }  else if (key === '12') {
      tmplInfoRef?.current?.refGetCaseData();
    } else if (key === '13') {
      tmplReqInfoRef?.current?.refGetTableData();
    }
  }

  const nodeDetailChanged = (reportInfo: any) => {
    setBasicInfo(reportInfo);
    if (reportInfo?.caseType === 2) {
      setKeys('1')
    }
    reloadCurrentTab(keys)
  };

  const nodeDetailStepsChanged = (stepsInfo: any) => {
    setStepsInfo(stepsInfo);
  };

  const onChange = (key: string) => {
    setKeys(key);
    reloadCurrentTab(key)
  };

  const reloadTree = () => {
    // 只刷新树
    sortTreeRef?.current?.reloadTree();
  };

  const reloadTab = () => {
    // 刷新tab, 并刷新树
    sortTreeRef?.current?.reloadTab();
  };
  const getReportItems = (basicInfo: any) => {

    const reportFlowItem = [
      {
        label: '基本信息', key: '1', children: <div>
          {renderAmis(
            reportDetailFn(),
            {
              data: {basicInfo: basicInfo, stepsInfo: stepsInfo},
            },
            env,
          )}
        </div>
      }
    ]

    const reportCommonItem = [
      {
        label: '基本信息', key: '1', children: <div>
          {renderAmis(
            reportDetailFn(),
            {
              data: {basicInfo: basicInfo, stepsInfo: stepsInfo},
            },
            env,
          )}
        </div>
      },
      {label: '接口信息', key: '2', children: <ApiDetail runLogId={basicInfo?.id} caseType={basicInfo?.caseType} loading={loading} setLoading={setLoading} ref={apiInfoRef}/>},
      {label: '用例信息', key: '3', children: <div>
          {renderAmis(
            CaseInfo(basicInfo?.id),
            {
              data: {
                basicInfo
              },
            },
            env,
          )}
        </div>},
      {label: '请求参数', key: '4', children: <ReqInfo caseId={basicInfo?.caseId} loading={loading} setLoading={setLoading} runLogId={basicInfo?.id} ref={reqInfoRef}/>},
      {label: '应答参数', key: '5', children: <RespInfo caseId={basicInfo?.caseId} loading={loading} setLoading={setLoading}  runLogId={basicInfo?.id} ref={respInfoRef}/>},
      {label: '前后置动作', key: '6', children: <ActionInfo caseId={basicInfo?.caseId} loading={loading} setLoading={setLoading}  runLogId={basicInfo?.id} ref={actionInfoRef}/>},
      {label: '过滤与断言', key: '7', children: <AssertInfo caseId={basicInfo?.caseId} loading={loading} setLoading={setLoading}  runLogId={basicInfo?.id} ref={assertInfoRef}/>},
    ];

    const reportWebItem = [
      {
        label: '基本信息', key: '1', children: <div>
          {renderAmis(
            reportDetailFn(),
            {
              data: {basicInfo: basicInfo, stepsInfo: stepsInfo},
            },
            env,
          )}
        </div>
      },
      {label: '模板信息', key: '12', children: <TmplDetail runLogId={basicInfo?.id} caseType={basicInfo?.caseType} loading={loading} setLoading={setLoading} ref={tmplInfoRef}/>},
      {label: '用例信息', key: '3', children: <div>
          {renderAmis(
            CaseInfo(basicInfo?.id),
            {
              data: {
                basicInfo
              },
            },
            env,
          )}
        </div>},
      {label: '模板参数', key: '13', children: <TmplReqInfo caseId={basicInfo?.caseId} loading={loading} setLoading={setLoading} runLogId={basicInfo?.id} ref={tmplReqInfoRef}/>},
      {label: '前后置动作', key: '6', children: <ActionInfo caseId={basicInfo?.caseId} loading={loading} setLoading={setLoading}  runLogId={basicInfo?.id} ref={actionInfoRef}/>},
    ]
    if (basicInfo?.caseType !== 2 && basicInfo?.entityType === 1 ) {
      return reportCommonItem;
    } else if (basicInfo?.caseType !== 2 && EntityCaseType.includes(basicInfo?.entityType)) {
      return reportWebItem;
    } else {
      return reportFlowItem;
    }
  }


  return (
    <div className="testReportTree">
        <div className="sortTreeBox">
          <div className="sortTreeBoxLeft">
            <SortTreeLeft
              ref={sortTreeRef}
              nodeDetailChanged={nodeDetailChanged}
              nodeDetailStepsChanged={nodeDetailStepsChanged}
              setLoading={setLoading}
              leftTreeData={leftTreeData}
              lastLogId={lastLogId}
              count={count}
            />
          </div>
          <div className="sortTreeBoxRight">
            <Tabs items={getReportItems(basicInfo)} activeKey={keys} onChange={onChange}/>
          </div>
        </div>
    </div>
  );
};

export default DebugTestReport;
