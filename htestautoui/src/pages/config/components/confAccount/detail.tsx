/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-账号-详情
 * @Author: chenjincheng@lattebank.com
 * @Date: 2025-03-19 11:39:07
 */

import {Authorized} from "@lattebank/antd-plus";
import {env} from "@/utils/amisEnv";
import React from "react";
import {useSetState} from 'ahooks';
import {Card} from 'antd';
import {render as renderAmis} from '@dataseed/amis';
import NavTopTitle from "@/components/navTopTitle";
import {useParams} from 'umi';
import '../amisJson/index.less'
import {ConfAccountDetailAmis} from "@/pages/config/components/amisJson/confAccountDetailAmis";
const Detail = () => {
  // @ts-ignore
  const routeParams: { accountId: number } = useParams(); // 获取所有参数对象
  const accountId = routeParams?.accountId;

  const [titleInfo, setTitleInfo] = useSetState<any>({
    loading: false,
    account: '',
  });

  return (
    <div className="datasource-detail">
      <NavTopTitle
        loading={titleInfo.loading}
        defaultUrl={`/htestautoui/#/config/account`}
        firstTitle={{
          label: '账号名称',
          value: titleInfo?.account,
        }}
      />
      <Card>
        {renderAmis(
          ConfAccountDetailAmis(accountId, setTitleInfo),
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
