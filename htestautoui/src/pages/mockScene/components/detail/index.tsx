/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  Mock-场景-详情
 * @Author: chenjincheng@lattebank.com
 * @Date: 2025-04-14 11:39:07
 */

import {Authorized} from "@lattebank/antd-plus";
import {env} from "@/utils/amisEnv";
import React, {useState, useEffect, useRef} from "react";
import {useSetState} from 'ahooks';
import {Card, Tabs} from 'antd';
import {render as renderAmis} from '@dataseed/amis';
import NavTopTitle from "@/components/navTopTitle";
import {useParams, useLocation} from 'umi';
import {ScopedContext} from '@dataseed/amis';
import '../amisJson/index.less';
import {MockSceneDetailAmis} from "@/pages/mockScene/components/amisJson/baseDetail";
import {RuleConfigDetailAmis} from "@/pages/mockScene/components/amisJson/ruleConfig";
import {MockSceneRespDetailAmis} from "@/pages/mockScene/components/amisJson/respDetail";
import {MockSceneReqListDetailAmis} from "@/pages/mockScene/components/amisJson/reqListDetail";
import MockRespData from "@/pages/case/components/testCase/caseData/mockRespData";
import {MockSceneRespHeaderAmis} from "@/pages/mockScene/components/amisJson/respDetail/respHeader";

const Detail = () => {
  // @ts-ignore
  const routeParams: { sceneId: number, appId: number, interfaceId: number } = useParams(); // 获取所有参数对象
  const [loading, setLoading] = useState<boolean>(false);

  const sceneId = routeParams?.sceneId;
  const appId = routeParams?.appId;
  const interfaceId = routeParams?.interfaceId;

  const location = useLocation();
  const queryString = location.search;
  const params = new URLSearchParams(queryString);
  const current = params.get('activeTab')
  const mockEnv = params.get('env')
  const appName = params.get('appName')
  const source = params.get('source')
  const activeTabKey = params.get('activeTabKey')

  const [activeTab, setActiveTab] = useState<string>('1');
  const [respTab, setRespTab] = useState<string>('1');

  const [mockRespData, setMockRespData] = useState([]);

  const mockRespDataRef = useRef<any>();

  const [titleInfo, setTitleInfo] = useSetState<any>({
    loading: false,
    name: '',
    env: ''
  });

  useEffect(() => {
    if (current) {
      window.history.replaceState(
        {},
        document.title,
        activeTabKey ? `${window.location.href.split('?')[0]}?env=${mockEnv}&appName=${appName}&source=${source}&activeTab=${current}&activeTabKey=${activeTabKey}` :
          `${window.location.href.split('?')[0]}?env=${mockEnv}&appName=${appName}&source=${source}&activeTab=${current}`,
      );
      setActiveTab(current)
    }
  }, [current]);

  const onRespChange = (key: string) => {
    setRespTab(key);
    if (key === '1') {
      mockRespDataRef?.current?.getCaseData()
    }
    if (key === '2') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('ruleTmplRespDetail_page')
        ?.reload?.();
    }
  }

  const onChange = (key: string) => {
    setActiveTab(key);
    window.history.replaceState(
      {},
      document.title,
      activeTabKey ? `${window.location.href.split('?')[0]}?env=${mockEnv}&appName=${appName}&source=${source}&activeTab=${key}&activeTabKey=${activeTabKey}` :
        `${window.location.href.split('?')[0]}?env=${mockEnv}&appName=${appName}&source=${source}&activeTab=${key}`,
    )
    if (key === '1') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('mockSceneDetail_page')
        ?.reload?.();
    }
    if (key === '2') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('ruleConfigDetail_form')
        ?.reload?.();
    }
    if (key === '3') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('ruleTmplRespDetail_page')
        ?.reload?.();
    }
    if (key === '4') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('mockSceneReqListDetail')
        ?.reload?.();
    }
    if (key === '5') {
      setRespTab('1')
      mockRespDataRef?.current?.getCaseData()
    }
  };

  const commonItem = [
    {
      label: '基本信息', key: '1', children: <div>
        {renderAmis(
          MockSceneDetailAmis(sceneId, activeTabKey, appId, interfaceId,
            mockEnv, appName, source, activeTab,
            setTitleInfo),
          {
            data: {
              appName
            },
          },
          env,
        )}
      </div>
    },
    {
      label: '策略配置', key: '2', children: <div>
        {renderAmis(
          RuleConfigDetailAmis(sceneId),
          {},
          env,
        )}
      </div>
    },
  ];

  const respItem = [
    {
      label: '应答Body', key: '1', children: <MockRespData sceneId={sceneId} setReqData={setMockRespData} ref={mockRespDataRef} setLoading={setLoading}/>
    },
    {
      label: '应答Header', key: '2', children: <div>
        {renderAmis(
          MockSceneRespHeaderAmis(sceneId),
          {},
          env,
        )}
      </div>
    },
  ]

  const apiItem = [
    ...commonItem,
    {
      label: '应答参数', key: '5', children: <Tabs items={respItem} activeKey={respTab} onChange={onRespChange}/>
        // <MockRespData caseId={sceneId} setReqData={setMockRespData} ref={mockRespDataRef} setLoading={setLoading}/>
    },
    {
      label: '调用日志', key: '4', children: <div>
        {renderAmis(
          MockSceneReqListDetailAmis(sceneId, interfaceId),
          {},
          env,
        )}
      </div>
    },
  ]

  const autoItem = [
    ...commonItem,
    {
      label: '应答参数', key: '3', children: <div>
        {renderAmis(
          MockSceneRespDetailAmis(sceneId),
          {},
          env,
        )}
      </div>
    },
    {
      label: '调用日志', key: '4', children: <div>
        {renderAmis(
          MockSceneReqListDetailAmis(sceneId, interfaceId),
          {},
          env,
        )}
      </div>
    },
  ]

  return (
    <div className="datasource-detail">
      <NavTopTitle
        loading={titleInfo.loading}
        defaultUrl={activeTabKey ? `/htestautoui/#/standard/mock/application/list/${mockEnv}?env=${mockEnv}&activeTab=3` : `/htestautoui/#/standard/mock/scene/list/${appId}/${interfaceId}?env=${mockEnv}&appName=${appName}`}
        firstTitle={{
          label: '场景名称',
          value: titleInfo?.name,
        }}
        secondTitle={{
          label: '环境',
          value: mockEnv || '',
        }}
      />
      <Card>
        <Tabs items={source === '0' ? apiItem : autoItem} activeKey={activeTab} onChange={onChange}/>
      </Card>
    </div>
  )
}

export default Authorized.useAuthority('/htestautoui/#/standard/mock/scene/detail')(
  Detail,
);
