/*
 * @Description: 任务中心-详情页
 */

import React, {useEffect, useState} from 'react';
import { Card, Tabs } from 'antd';
import { useParams } from 'umi';
import { useSetState } from 'ahooks';
import { render as renderAmis } from '@dataseed/amis';
import NavTopTitle from '@/components/navTopTitle';
import { env } from '@/utils/amisEnv';
import {ScopedContext} from '@dataseed/amis';
import { TaskCenterBaseDetailAmis } from '../amisJson/baseDetail';
import { TaskCenterRequirementAnalysisAmis } from '../amisJson/requirementAnalysis';
import '../amisJson/index.less';
import './index.less';
import {useLocation} from "@@/exports";
import {taskCenterRunLog} from "@/pages/TaskCenter/components/amisJson/taskCenterRunLog";

const Detail = () => {
  const routeParams = useParams<{ id: string }>();
  const taskId = routeParams?.id || '';
  const location = useLocation();
  const queryString = location.search;
  const params = new URLSearchParams(queryString);
  const current = params.get('activeTab')

  const [activeTab, setActiveTab] = useState<string>('1');

  const [titleInfo, setTitleInfo] = useSetState<any>({
    loading: false,
    name: '',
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


  const onChange = (key: string) => {
    setActiveTab(key);
    window.history.replaceState(
      {},
      document.title,
      `${window.location.href.split('?')[0]}?activeTab=${key}`,
    )
    if (key === '2') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('taskCenterRequirementAnalysis_page')
        ?.reload?.();
    }
    if (key === '3') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('taskCenterRunLogListDetail')
        ?.reload?.();
    }
  };

  const tabItems = [
    {
      label: '基本信息',
      key: '1',
      children: (
        <div>
          {renderAmis(
            TaskCenterBaseDetailAmis(taskId, setTitleInfo),
            {},
            env,
          )}
        </div>
      ),
    },
    {
      label: '需求分析',
      key: '2',
      children: (
        <div>
          {renderAmis(
            TaskCenterRequirementAnalysisAmis(taskId),
            {},
            env,
          )}
        </div>
      ),
    },
    {
      label: '运行日志', key: '3', children: <div>
        {renderAmis(
          taskCenterRunLog(taskId),
          {},
          env,
        )}
      </div>
    },
  ];

  return (
    <div className="task-center-detail">
      <NavTopTitle
        loading={titleInfo.loading}
        defaultUrl="/htestaiui/#/test/task/center"
        firstTitle={{
          label: '标题',
          value: titleInfo.name || '',
        }}
      />
      <Card>
        <Tabs items={tabItems} activeKey={activeTab} onChange={onChange} />
      </Card>
    </div>
  );
};

export default Detail;

