/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-用例详情
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-05 14:19:07
 */

import React, {useState, useEffect, useRef} from 'react'
import {render as renderAmis} from '@dataseed/amis';
import {Authorized} from '@lattebank/antd-plus';
import {useSetState} from 'ahooks';
import {useParams, useLocation} from 'umi';
import {Tabs, Card} from 'antd';
import '@/pages/case/components/testCase/index.less';
import {env} from '@/utils/amisEnv';
import NavTopTitle from '@/components/navTopTitle';
import {splicingCaseNumber} from "@/pages/task/utils";
import {BaseDetailFn} from "@/pages/case/components/testCase/baseDeatil";
import {subCaseList} from "@/pages/case/components/testCase/subCaseList";
import CaseDataTabs from "@/pages/case/common/caseDataTabs";


const AssetsCaseDetails: React.FC = (props: any) => {
  const location = useLocation();
  const queryString = location.search;
  const params = new URLSearchParams(queryString);
  const current = params.get('activeTab')
  const caseDataRef = useRef<any>();
  // @ts-ignore
  const routeParams: { caseId: number, caseType: string, taskId: string, subCaseId: number, entityType: string } = useParams(); // 获取所有参数对象
  const caseId = routeParams?.caseType === '3' ? routeParams?.subCaseId : routeParams?.caseId; // 从params对象中提取特定的ID值
  const caseType = routeParams?.caseType;
  const taskId = routeParams.taskId ? routeParams.taskId : '';
  const parentCaseId = routeParams?.caseId;
  const entityType = routeParams?.entityType;
  const [activeTab, setActiveTab] = useState<string>('1');
  const [titleInfo, setTitleInfo] = useSetState<any>({
    loading: false,
    caseId: '',
    caseName: '',
    caseType: '',
  });


  useEffect(() => {
    if (current) {
      window.history.replaceState(
        {},
        document.title,
        `${window.location.href.split('?')[0]}?activeTab=${current}`,
      );
      setActiveTab(current)
    }
  }, [current]);

  const commonItem = [
    {
      label: '基本信息', key: '1', children:
        <div>
          {renderAmis(
            BaseDetailFn(caseId, setTitleInfo, taskId, entityType),
            {
              data: {
                caseId,
                caseType,
                taskId
              },
            },
            env,
          )}
        </div>
    }, // 务必填写 key
  ];

  const subItem = [
    ...commonItem,
    {
      label: '子用例列表', key: '2', children: <div>
        {renderAmis(
          subCaseList(caseId),
          {
            data: {
              caseId,
              taskId,
              parentCaseId,
              caseType
            },
          },
          env,
        )}
      </div>
    },
  ];

  const caseItem = [
    ...commonItem,
    {label: '用例数据', key: '3', children: <CaseDataTabs
        caseId={caseId} parentCaseId={parentCaseId}
        taskId={taskId} caseType={caseType} entityType={entityType} ref={caseDataRef}
      />},
  ];

  const onChange = (key: string) => {
    setActiveTab(key);
    window.history.replaceState(
      {},
      document.title,
      `${window.location.href.split('?')[0]}?activeTab=${key}`,
    )
    if (key === '3') {
      caseDataRef?.current?.GetCaseData()
    }
  };

  return (

    <div className="case-detail">
      <NavTopTitle
        loading={titleInfo.loading}
        defaultUrl={caseType === '3' ? `/htestautoui/#/assets/case/detail/${parentCaseId}/2/${entityType}?activeTab=2` : `/htestautoui/#/assets/case/list`}
        firstTitle={{
          label: '用例编号',
          value: splicingCaseNumber(titleInfo?.caseId),
        }}
        secondTitle={{
          label: '用例名称',
          value: titleInfo?.caseName,
        }}
        thirdTitle={{
          label: '用例类型',
          value: titleInfo?.caseType,
        }}
      />
      <Card style={{marginTop: '10px'}}>
        <Tabs items={caseType === '2' ? subItem : caseItem} activeKey={activeTab} onChange={onChange}/>
      </Card>
    </div>
  );
};

// eslint-disable-next-line react-hooks/rules-of-hooks
export default Authorized.useAuthority('/htestautoui/#/assets/case/detail')(
  AssetsCaseDetails,
);

