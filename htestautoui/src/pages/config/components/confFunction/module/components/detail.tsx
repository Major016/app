/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-函数-详情
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-19 11:39:07
 */

import {Authorized} from "@lattebank/antd-plus";
import {env} from "@/utils/amisEnv";
import React, {useState, useEffect} from "react";
import {useSetState} from 'ahooks';
import {Card, Tabs} from 'antd';
import {render as renderAmis} from '@dataseed/amis';
import NavTopTitle from "@/components/navTopTitle";
import {useParams, useLocation} from 'umi';
import '../../../amisJson/index.less'
import {
  ConfFunctionModuleCodeAmis
} from "@/pages/config/components/amisJson/confModuleAmis/codeIndex";
import {ConfFunctionFunListAmis} from "@/pages/config/components/amisJson/confModuleAmis/funList";
import {ConfFunctionModuleTabAmis} from "@/pages/config/components/amisJson/confModuleAmis";
import {ScopedContext} from '@dataseed/amis';
const Detail = () => {
  // @ts-ignore
  const routeParams: { moduleId: number } = useParams(); // 获取所有参数对象
  const moduleId = routeParams?.moduleId;
  const location = useLocation();
  const queryString = location.search;
  const params = new URLSearchParams(queryString);
  const current = params.get('activeTab')
  const [activeTab, setActiveTab] = useState<string>('1');


  const [titleInfo, setTitleInfo] = useSetState<any>({
    loading: false,
    caseId: '',
    moduleName: '',
    functionName: ''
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
        ?.getComponentById('confFunctionModuleCodeDetail_page')
        ?.reload?.();
    } else if (key === '3') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('conf_module_function_list_service')
        ?.reload?.();
    }
  };

  const items = [
    {
      label: '基本信息', key: '1', children: <div>
        {renderAmis(
          ConfFunctionModuleTabAmis(moduleId, setTitleInfo),
          {},
          env,
        )}
      </div>
    },
    {
      label: '模块逻辑', key: '2', children: <div>
        {renderAmis(
          ConfFunctionModuleCodeAmis(moduleId, setTitleInfo),
          {},
          env,
        )}
      </div>
    },
    {
      label: '函数列表', key: '3', children: <div>
        {renderAmis(
          ConfFunctionFunListAmis(moduleId),
          {},
          env,
        )}
      </div>
    },
  ];

  return (
    <div className="datasource-detail">
      <NavTopTitle
        loading={titleInfo.loading}
        defaultUrl={`/htestautoui/#/config/module?activeTab=1`}
        firstTitle={{
          label: '模块',
          value: titleInfo?.functionName,
        }}
        secondTitle={{
          label: '功能',
          value: titleInfo?.moduleName,
        }}
      />
      <Card>
        <Tabs items={items} activeKey={activeTab} onChange={onChange}/>
      </Card>
    </div>
  )
}

export default Authorized.useAuthority('/htestautoui/#/conf/module/detail')(
  Detail,
);
