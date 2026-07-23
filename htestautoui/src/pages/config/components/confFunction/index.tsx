/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-函数列表
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-05-09 09:39:07
 */

import './index.less';
import {Authorized} from '@lattebank/antd-plus';
import {
  Card, Tabs
} from 'antd';
import React, {useState, useEffect} from 'react';
import {useLocation} from 'umi';
import ConfFunctionModuleTable from "@/pages/config/components/confFunction/module";
import ConfFunctionFunTable from "@/pages/config/components/confFunction/function";

const ConfModelAndFunction = () => {
  const location = useLocation();
  const queryString = location.search;
  const params = new URLSearchParams(queryString);
  const current = params.get('activeTab')
  const [keys, setKeys] = useState('1');


  useEffect(() => {
    if (current) {
      window.history.replaceState(
        {},
        document.title,
        `${window.location.href.split('?')[0]}?activeTab=${current}`,
      );
      setKeys(current)
    }
  }, [current]);

  const onChange = (key: string) => {
    setKeys(key);
    window.history.replaceState(
      {},
      document.title,
      `${window.location.href.split('?')[0]}?activeTab=${key}`,
    )
  };

  const items = [
    {label: '模块', key: '1', children: <ConfFunctionModuleTable/>},
    {label: '函数', key: '2', children: <ConfFunctionFunTable/>},
  ]

  return (
    <div className="dataSourceBg">
      <div className="innerTask">
        <Card className="antd-Crud-filter">
          <Tabs items={items} activeKey={keys} onChange={onChange}/>
        </Card>
      </div>
    </div>
  );
};

// eslint-disable-next-line react-hooks/rules-of-hooks
export default Authorized.useAuthority('/htestautoui/#/conf/function')(
  ConfModelAndFunction,
);
