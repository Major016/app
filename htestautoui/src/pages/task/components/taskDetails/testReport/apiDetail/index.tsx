import {Spin, Tabs} from 'antd';
import React,  {useState, forwardRef, useRef, useImperativeHandle, useCallback, useEffect} from 'react';
import {render as renderAmis} from '@dataseed/amis';
import ReqAndRespData from "@/pages/task/components/taskDetails/testReport/apiDetail/reqAndRespData";
import useExpanderRowSelect from "@/hooks/useExpanderRowSelect";
import {getCaseDataById, getCaseRespDataById, getResultReqDataByRunLogId, getResultRespDataByRunLogId} from "@/service";
import {ScopedContext} from '@dataseed/amis';
import {env} from "@/utils/amisEnv";
import {BasicInfo} from "@/pages/task/components/taskDetails/testReport/apiDetail/amisJson/basicInfo";
import {EntryInfo} from "@/pages/task/components/taskDetails/testReport/apiDetail/amisJson/entryInfo";


const ApiDetail = (props: any, ref: any) => {
  const {runLogId, loading, setLoading, caseType} = props;
  const [keys, setKeys] = useState('1');
  const [dataSource, setDataSource] = useState([]);
  const { expandedRowKeys, onExpand } = useExpanderRowSelect(dataSource);

  const initRequest = useCallback(() => {
    getCaseData(keys);
  }, []);

  // 初始化请求
  useEffect(() => {
    initRequest();
  }, [initRequest]);


  useImperativeHandle(ref, () => {
    return {
      refGetCaseData,
    };
  });

  const refGetCaseData = () => {
    onChange('1')
  }

  // 获取用例数据
  const getCaseData = async (val: any) => {
    if (runLogId && caseType !== '2') {
      setLoading(true)
      try {
        const {data, code} = val === '3' ? await getResultRespDataByRunLogId(runLogId) : await getResultReqDataByRunLogId(runLogId);
        if (Number(code) === 10000)
        setDataSource(data)
        setLoading(false)
      } catch (error) {
        setLoading(false)
      }
    } else {
      setDataSource([])
      setLoading(false)
    }
  };
  const onChange = (key: string) => {
    setKeys(key);
    const scopedContext: any = ScopedContext;
    if (key === '1') {
      scopedContext?._currentValue
        ?.getComponentById('task_report_api_detail_page')
        ?.reload?.();
    } else if (key === '2' || key === '3') {
      getCaseData(key)
    } else if (key === '4') {
      scopedContext?._currentValue
        ?.getComponentById('task_report_api_entry_detail_page')
        ?.reload?.();
    }
  };

  const apiItem: any = [
    {label: '基本信息', key: '1', children: <div>
        {renderAmis(
          BasicInfo(runLogId),
          {},
          env,
        )}
      </div>},
    {label: '请求参数', key: '2', children: <ReqAndRespData
        runLogId={runLogId} keys={keys}
        setLoading={setLoading} dataSource={dataSource}
        expandedRowKeys={expandedRowKeys} onExpand={onExpand}/>},
    {label: '应答参数', key: '3', children: <ReqAndRespData
        runLogId={runLogId} keys={keys} setLoading={setLoading}
        dataSource={dataSource}
        expandedRowKeys={expandedRowKeys} onExpand={onExpand}/>},
    {label: '执行入口', key: '4', children: <div>
        {renderAmis(
          EntryInfo(runLogId),
          {},
          env,
        )}
      </div>},
  ]


  return (
    <Spin spinning={loading}>
      <Tabs items={apiItem} activeKey={keys} onChange={onChange}/>
    </Spin>
  )
}

export default forwardRef(ApiDetail);
