/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-执行入口-详情
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-19 11:39:07
 */

import {Authorized} from "@lattebank/antd-plus";
import {env} from "@/utils/amisEnv";
import React from "react";
import {useSetState} from 'ahooks';
import {Card} from 'antd';
import {ConfDataSourceDetailAmis} from "@/pages/config/components/amisJson/confDataSourceDetailAmis";
import {render as renderAmis} from '@dataseed/amis';
import NavTopTitle from "@/components/navTopTitle";
import {useParams} from 'umi';
import '../amisJson/index.less'
const Detail = () => {
  // @ts-ignore
  const routeParams: { datasourceId: number } = useParams(); // 获取所有参数对象
  const datasourceId = routeParams?.datasourceId;

  const [titleInfo, setTitleInfo] = useSetState<any>({
    loading: false,
    caseId: '',
    name: '',
    caseType: ''
  });

  return (
    <div className="datasource-detail">
      <NavTopTitle
        loading={titleInfo.loading}
        defaultUrl={`/htestautoui/#/config/datasource`}
        firstTitle={{
          label: '数据库名称',
          value: titleInfo?.name,
        }}
      />
      <Card>
        {renderAmis(
          ConfDataSourceDetailAmis(datasourceId, setTitleInfo),
          {},
          env,
        )}
      </Card>
    </div>
  )
}

export default Authorized.useAuthority('/htestautoui/#/conf/entry/detail')(
  Detail,
);
