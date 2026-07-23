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
import {render as renderAmis} from '@dataseed/amis';
import {ConfEntryDetailAmis} from "@/pages/config/components/amisJson/confEntryDetailAmis";
import NavTopTitle from "@/components/navTopTitle";
import {useParams} from 'umi';
import '../amisJson/index.less'
const Detail = () => {
  // @ts-ignore
  const routeParams: { entryId: number } = useParams(); // 获取所有参数对象
  const entryId = routeParams?.entryId;

  const [titleInfo, setTitleInfo] = useSetState<any>({
    loading: false,
    caseId: '',
    name: '',
    caseType: ''
  });

  return (
    <div className="entry-detail">
      <NavTopTitle
        loading={titleInfo.loading}
        defaultUrl={`/htestautoui/#/config/entry`}
        firstTitle={{
          label: '执行入口名称',
          value: titleInfo?.name,
        }}
      />
      <Card>
        {renderAmis(
          ConfEntryDetailAmis(entryId, setTitleInfo),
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
