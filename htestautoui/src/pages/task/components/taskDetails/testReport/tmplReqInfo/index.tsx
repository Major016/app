import {Spin, Tabs} from 'antd';
import React, {useState, forwardRef, useCallback, useEffect, useImperativeHandle, useRef} from 'react';
import {getReportTmplCodeDetail} from "@/service";
import useExpanderRowSelect from "@/hooks/useExpanderRowSelect";
import './index.less'
import TmplData from "../tmplReqInfo/TmplData";
import TmplReqCodeDetail from "@/pages/task/components/taskDetails/testReport/tmplReqInfo/tmplReqCodeDetail";


const TmplReqInfo = ({loading, setLoading, runLogId}: any, ref: any) => {

  const [keys, setKeys] = useState('1');
  const [dataSource, setDataSource] = useState([]);
  const { expandedRowKeys, onExpand } = useExpanderRowSelect(dataSource);
  const [jsonValue, setJsonValue] = useState<any>("");
  const [urlValue, setUrlValue] = useState<any>("");
  const reportTmplRef = useRef<any>(null);


  useImperativeHandle(ref, () => {
    return {
      refGetTableData,
    };
  });

  const refGetTableData = () => {
    onChange('1')
  }

  const onChange = (key: string) => {
    console.log('onChange', key)
    setKeys(key);
    if (key === '1') {
      reportTmplRef?.current?.getCaseData()
    } else {
      getJsonData()
    }
  };


  const getJsonData = async () => {
    if (runLogId) {
      setLoading(true)
      try {
        const {data, code} = await getReportTmplCodeDetail({runLogId: runLogId});
        if (Number(code) === 10000)
          if(data) {
            try {
              const parseData = JSON.parse(data)
              console.log(parseData, 'parseData')
              setJsonValue(parseData?.entityCodeDetail)
            } catch (e) {
              setJsonValue("")
            }
          } else {
            alert('json不能为空')
          }
        setLoading(false)
      } catch (error) {
        setLoading(false)
        setJsonValue("")
      }
    }
  };

  const reqItem: any = [
    {label: '模板参数', key: '1', children: <TmplData runLogId={runLogId} setLoading={setLoading} source="case" ref={reportTmplRef}/>},
    {label: '模板脚本', key: '2', children: <TmplReqCodeDetail keys={keys} setLoading={setLoading} jsonValue={jsonValue} urlValue={urlValue}/>},
  ]


  return (
    <Spin spinning={loading}>
      <Tabs items={reqItem} activeKey={keys} onChange={onChange} className='report-tmpl-detail-page'/>
    </Spin>
  )
}

export default forwardRef(TmplReqInfo);
