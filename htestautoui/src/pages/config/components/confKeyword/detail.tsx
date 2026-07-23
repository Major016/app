/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-关键字-详情
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-19 11:39:07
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
import {ConfKeywordDetailAmis} from "@/pages/config/components/amisJson/confKeywordDetailAmis";
const Detail = () => {
  // @ts-ignore
  const routeParams: { keywordId: number } = useParams(); // 获取所有参数对象
  const keywordId = routeParams?.keywordId;

  const [titleInfo, setTitleInfo] = useSetState<any>({
    loading: false,
    caseId: '',
    caseName: '',
    caseType: ''
  });

  return (
    <div className="datasource-detail">
      <NavTopTitle
        loading={titleInfo.loading}
        defaultUrl={`/htestautoui/#/config/keyword`}
        firstTitle={{
          label: '关键字',
          value: titleInfo?.name,
        }}
      />
      <Card>
        {renderAmis(
          ConfKeywordDetailAmis(keywordId, setTitleInfo),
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
