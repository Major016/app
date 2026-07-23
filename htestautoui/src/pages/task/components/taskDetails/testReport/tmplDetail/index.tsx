import {Spin, Tabs} from 'antd';
import React,  {useState, forwardRef, useImperativeHandle} from 'react';
import {render as renderAmis} from '@dataseed/amis';
import {ScopedContext} from '@dataseed/amis';
import {env} from "@/utils/amisEnv";
import {BasicInfo} from "@/pages/task/components/taskDetails/testReport/tmplDetail/amisJson/basicInfo";
import TmplContent from "../tmplDetail/tmplContent";


const TmplDetail = (props: any, ref: any) => {
  const {runLogId, loading, setLoading, caseType} = props;
  const [keys, setKeys] = useState('1');

  useImperativeHandle(ref, () => {
    return {
      refGetCaseData,
    };
  });

  const refGetCaseData = () => {
    onChange('1')
  }

  const onChange = (key: string) => {
    setKeys(key);
    const scopedContext: any = ScopedContext;
    if (key === '1') {
      scopedContext?._currentValue
        ?.getComponentById('task_report_tmpl_detail_page')
        ?.reload?.();
    } else if (key === '2') {

    }
  };

  const apiItem: any = [
    {label: '基本信息', key: '1', children: <div>
        {renderAmis(
          BasicInfo(runLogId),
          {},
          env,
        )}
      </div>
    },
    {
      label: '模板内容', key: '2', children: <div key="2">
        {renderAmis(
          TmplContent(runLogId, keys),
          {},
          env,
        )}
      </div>
    },
  ]


  return (
    <Spin spinning={loading}>
      <Tabs items={apiItem} activeKey={keys} onChange={onChange}/>
    </Spin>
  )
}

export default forwardRef(TmplDetail);
