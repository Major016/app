/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-执行集-详情
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-19 11:39:07
 */

import {Authorized} from "@lattebank/antd-plus";
import React, {useState, useEffect} from "react";
import {useSetState} from 'ahooks';
import {Card, Tabs} from 'antd';
import NavTopTitle from "@/components/navTopTitle";
import {useParams, useLocation} from 'umi';
import {render as renderAmis} from '@dataseed/amis';
import '../../amisJson/index.less'
import {env} from "@/utils/amisEnv";
import {ConfExecuteSetAmis} from "@/pages/config/components/amisJson/confExecuteSetAmis";
import {executeList} from "@/pages/config/components/confExecuteSet/executeList";
import {ScopedContext} from '@dataseed/amis';
import {executeHistoryList} from "@/pages/config/components/confExecuteSet/executeHistory";
const Detail = () => {
  const location = useLocation();
  const queryString = location.search;
  const params = new URLSearchParams(queryString);
  const current = params.get('activeTab')
  // @ts-ignore
  const routeParams: { executeId: number } = useParams(); // 获取所有参数对象
  const executeId = routeParams?.executeId;
  const [activeTab, setActiveTab] = useState<string>('1');

  const [titleInfo, setTitleInfo] = useSetState<any>({
    loading: false,
    caseId: '',
    name: '',
    caseType: ''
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
    if (key === '3') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('execute_sub_case_history_list_service')
        ?.reload?.();
    }
  };

  const commonItem = [
    {
      label: '基本信息', key: '1', children:
        <div>
          {renderAmis(
            ConfExecuteSetAmis(executeId, setTitleInfo),
            {
              data: {},
            },
            env,
          )}
        </div>
    }, // 务必填写 key
    {
      label: '执行用例', key: '2', children:
        <div>
          {renderAmis(
            executeList(executeId),
            {
              data: {},
            },
            env,
          )}
        </div>
    },
    {
      label: '执行历史', key: '3', children:
        <div>
          {renderAmis(
            executeHistoryList(executeId),
            {
              data: {},
            },
            env,
          )}
        </div>
    },
  ];

  return (
    <div className="datasource-detail">
      <NavTopTitle
        loading={titleInfo.loading}
        defaultUrl={`/htestautoui/#/config/execute`}
        firstTitle={{
          label: '执行集名称',
          value: titleInfo?.name,
        }}
      />
        <Card style={{marginTop: '10px'}}>
          <Tabs items={commonItem} activeKey={activeTab} onChange={onChange}/>
        </Card>
    </div>
  )
}

export default Authorized.useAuthority('/htestautoui/#/conf/execute/detail')(
  Detail,
);
