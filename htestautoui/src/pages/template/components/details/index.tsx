/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板模块
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 12:39:07
 */

import React, {useState, useEffect} from 'react'
import {render as renderAmis} from '@dataseed/amis';
import {Authorized} from '@lattebank/antd-plus';
import {useSetState} from 'ahooks';
import {Tabs, Card, Spin} from 'antd';
import './index.less';
import {env} from '@/utils/amisEnv';
import NavTopTitle from '@/components/navTopTitle';
import {splicingTmpNumber} from "@/pages/task/utils";
import {useParams, useLocation} from 'umi';
import {getTmplDetailByAntd} from "@/service/template";
import {BaseDetailFn} from "@/pages/template/components/details/amisJson/baseDetail";
import TmplContent from "@/pages/template/components/details/tmplContent";
const TemplateDetails: React.FC = () => {
  const location = useLocation();
  const queryString = location.search;
  const params = new URLSearchParams(queryString);
  const current = params.get('activeTab')
  const [activeTab, setActiveTab] = useState<string>('1');

  // @ts-ignore
  const routeParams: { templateId: number, taskId: any } = useParams(); // 获取所有参数对象
  const templateId = routeParams?.templateId;
  const taskId = routeParams?.taskId;
  const [titleInfo, setTitleInfo] = useSetState<any>({
    loading: false,
    templateId: '',
    templateName: '',
    execEngine: '',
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
    if (current !== '1') {
      getDetailData(templateId)
    }
  }, [current]);

  // 基本信息
  const getDetailData = async (templateId: any) => {
    if (templateId) {
      setTitleInfo({loading: true})
      try {
        const {data, code} = await getTmplDetailByAntd({templateId: templateId});
        if (Number(code) === 10000) {
          setTitleInfo({
            loading: false,
            templateName: data?.name,
            templateId: data?.id,
            execEngine: data?.execEngine,
          });
        }
      } catch (error) {
        setTitleInfo({loading: false})
      }
    }
  };

  const detailItem = [
    {
      label: '基本信息', key: '1', children: <div key="1">
        {renderAmis(
          BaseDetailFn(setTitleInfo, templateId),
          {},
          env,
        )}
      </div>
    },
    {
      label: '模板内容', key: '2', children: <div key="2">
        {renderAmis(
          TmplContent(templateId, titleInfo),
          {},
          env,
        )}
      </div>
    },
  ];

  const onChange = (key: string) => {
    setActiveTab(key)
    window.history.replaceState(
      {},
      document.title,
      `${window.location.href.split('?')[0]}?activeTab=${key}`,
    )
  };

  return (
    <div className="template-detail">
      <NavTopTitle
        loading={titleInfo.loading}
        defaultUrl={`/htestautoui/#/task/detail/${taskId}?activeTab=4`}
        firstTitle={{
          label: '模板编号',
          value: splicingTmpNumber(titleInfo?.templateId),
        }}
        secondTitle={{
          label: '模板名称',
          value: titleInfo?.templateName,
        }}
      />
      <Spin spinning={titleInfo.loading}>
        <Card style={{marginTop: '10px'}}>
          <Tabs items={detailItem} activeKey={activeTab} onChange={onChange}/>
        </Card>
      </Spin>
    </div>
  );
};

// eslint-disable-next-line react-hooks/rules-of-hooks
export default Authorized.useAuthority('/htestautoui/#/template/detail')(
  TemplateDetails,
);
