/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置管理-执行集列表优化
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-10-16 14:19:07
 */

import React, {useState, useEffect} from 'react'
import {useLocation} from 'umi';
import {Tabs, Card} from 'antd';
import './index.less';
import { render as renderAmis } from '@dataseed/amis';
import ConfExecuteSetTable from "@/pages/config/components/confExecuteSet/caseSetList";
import {env} from "@/utils/amisEnv";
import {caseSetRunList} from "@/pages/config/components/confExecuteSet/caseSetRunList";


const ExecuteSetMain: React.FC = (props: any) => {
  const location = useLocation();
  const queryString = location.search;
  const params = new URLSearchParams(queryString);
  const current = params.get('activeTab')

  const [activeTab, setActiveTab] = useState<string>('1');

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

  const tabItem = [
    {
      label: '执行集', key: '1', children: <ConfExecuteSetTable/>
    },
    {
      label: '执行历史', key: '2', children: <div>
        {renderAmis(caseSetRunList(),
          {
            data: {},
          },
          env,
        )}
      </div>
    },
  ];

  const onChange = (key: string) => {
    setActiveTab(key);
    window.history.replaceState(
      {},
      document.title,
      `${window.location.href.split('?')[0]}?activeTab=${key}`,
    )
  };

  return (
    <div className="case-detail">
      <Card style={{marginTop: '10px'}}>
        <Tabs items={tabItem} activeKey={activeTab} onChange={onChange}/>
      </Card>
    </div>
  );
};

// eslint-disable-next-line react-hooks/rules-of-hooks
export default ExecuteSetMain;
