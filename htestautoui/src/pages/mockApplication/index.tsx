/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  Mock平台-应用管理
 * @Author: chenjincheng
 * @Date: 2025-04-01 11:49:07
 */
import { Card, Tabs } from 'antd';
import React, { useRef, useEffect, useState } from 'react';
import {Authorized} from "@lattebank/antd-plus";
import {useLocation} from 'umi';
import MockApplicationList from "@/pages/mockApplication/components/applicationList";
import MockInterfaceCommonList from "@/pages/mockInterface/components/interfaceList/commonIndex";
import MockSceneCommonList from "@/pages/mockScene/components/sceneList/commonIndex";
const mockApplication = (props: any) => {
  const { checkAuthority } = props;
  const mockApplicationRef = useRef<any>();
  const interfaceDataRef = useRef<any>();
  const sceneDataRef = useRef<any>();
  const location = useLocation();
  const queryString = location.search;
  const params = new URLSearchParams(queryString);
  const current = params.get('activeTab');
  const mockEnv = params.get('env');

  const [activeTab, setActiveTab] = useState<string>('1');

  useEffect(() => {
    if (current) {
      window.history.replaceState(
        {},
        document.title,
        `${window.location.href.split('?')[0]}?env=${mockEnv}&activeTab=${current}`,
      );
      setActiveTab(current)
    }
  }, [current]);

  useEffect(() => {
    if (mockEnv) {
      // setActiveTab('1')
      mockApplicationRef?.current?.onRefreshRef()
    }
  }, [mockEnv]);

  const tabItem = [
    {
      label: '应用', key: '1', children: <MockApplicationList ref={mockApplicationRef} checkAuthority={checkAuthority} mockEnv={mockEnv}/>
    },
    {
      label: '接口', key: '2', children: <MockInterfaceCommonList ref={interfaceDataRef} checkAuthority={checkAuthority} mockEnv={mockEnv}/>
    },
    {
      label: '场景', key: '3', children: <MockSceneCommonList ref={sceneDataRef} checkAuthority={checkAuthority} mockEnv={mockEnv}/>
    },
  ];

  const onChange = (key: string) => {
    setActiveTab(key);
    window.history.replaceState(
      {},
      document.title,
      `${window.location.href.split('?')[0]}?env=${mockEnv}&activeTab=${key}`,
    )
    if (key === '1') {
      mockApplicationRef?.current?.onRefreshRef()
    } else if (key === '2') {
      interfaceDataRef?.current?.onRefreshRef()
    } else if (key === '3') {
      sceneDataRef?.current?.onRefreshRef()
    }
  };

  return (
    <div className="layout-container mockApplication">
      <Card style={{marginTop: '10px'}}>
        <Tabs items={tabItem} activeKey={activeTab} onChange={onChange}/>
      </Card>
    </div>
  );
};

// eslint-disable-next-line react-hooks/rules-of-hooks
export default Authorized.useAuthority('/htestautoui/#/standard/mock/application/list')(
  mockApplication,
);
