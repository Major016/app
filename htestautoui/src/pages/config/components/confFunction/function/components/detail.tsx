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
import '../../../amisJson/index.less';
import {ConfFunctionDetailAmis} from "@/pages/config/components/amisJson/confFunctionAmis";
import {ConfFunctionCodeAmis} from "@/pages/config/components/amisJson/confFunctionAmis/codeIndex";
import {ScopedContext} from '@dataseed/amis';
const Detail = () => {
  // @ts-ignore
  const routeParams: { moduleId: number ,  functionId: number } = useParams(); // 获取所有参数对象
  const moduleId = routeParams?.moduleId;
  const functionId = routeParams?.functionId;
  const location = useLocation();
  const queryString = location.search;
  const params = new URLSearchParams(queryString);
  const current = params.get('activeTab')
  const [activeTab, setActiveTab] = useState<string>('1');
  console.log(moduleId, "ssssss")

  const [titleInfo, setTitleInfo] = useSetState<any>({
    loading: false,
    caseId: '',
    caseName: '',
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
    if (key === '2') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('confFunctionCodeDetail_page')
        ?.reload?.();
    }
  };

  const items = [
    {
      label: '基本信息', key: '1', children: <div>
        {renderAmis(
          ConfFunctionDetailAmis(functionId, setTitleInfo),
          {},
          env,
        )}
      </div>
    },
    {
      label: '函数逻辑', key: '2', children: <div>
        {renderAmis(
          ConfFunctionCodeAmis(functionId, setTitleInfo),
          {},
          env,
        )}
      </div>
    }
  ];

  return (
    <div className="datasource-detail">
      <NavTopTitle
        loading={titleInfo.loading}
        defaultUrl={moduleId ? `/htestautoui/#/config/module/detail/${moduleId}?activeTab=3` : `/htestautoui/#/config/module?activeTab=2`}
        firstTitle={{
          label: '函数名称',
          value: titleInfo?.name,
        }}
      />
      <Card>
        <Tabs items={items} activeKey={activeTab} onChange={onChange}/>
      </Card>
    </div>
  )
}

export default Authorized.useAuthority('/htestautoui/#/conf/function/detail')(
  Detail,
);
