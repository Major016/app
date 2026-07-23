import {Spin, Tabs} from 'antd';
import React,  {useState, forwardRef, useCallback, useEffect, useImperativeHandle} from 'react';
import ReqAndRespJson from "@/pages/task/components/taskDetails/testReport/reqInfo/reqAndRespJson";
import ReqAndRespBasicInfo from "@/pages/task/components/taskDetails/testReport/reqInfo/basicInfo";
import {getResultReqByRunLogId, getResultReqJsonDetail} from "@/service";
import useExpanderRowSelect from "@/hooks/useExpanderRowSelect";
import '../../testReport/index.less'


const ReqInfo = (props: any, ref: any) => {
  const {loading, setLoading, runLogId} = props;
  const [keys, setKeys] = useState('1');
  const [dataSource, setDataSource] = useState([]);
  const { expandedRowKeys, onExpand } = useExpanderRowSelect(dataSource);
  const [jsonValue, setJsonValue] = useState<any>("");
  const [urlValue, setUrlValue] = useState<any>("");

  const initRequest = useCallback(() => {
    getCaseData();
    getJsonData()
  }, []);

  // 初始化请求
  useEffect(() => {
    initRequest();
  }, [initRequest]);

  useImperativeHandle(ref, () => {
    return {
      refGetTableData,
    };
  });

  const refGetTableData = () => {
    onChange('1')
  }

  const onChange = (key: string) => {
    setKeys(key);
    if (key === '1') {
      getCaseData()
    } else {
      getJsonData()
    }
  };

  const getCaseData = async () => {
    if (runLogId) {
      try {
        const {data, code} = await getResultReqByRunLogId(runLogId);
        if (Number(code) === 10000)
          setDataSource(data)
      } catch (error) {
      }
    }
  };

  const getJsonData = async () => {
    if (runLogId) {
      setLoading(true)
      try {
        const {data, code} = await getResultReqJsonDetail({runLogId: runLogId});
        if (Number(code) === 10000)
          if(data) {
            try {
              const parseData = JSON.stringify(JSON.parse(data?.reqBody), null, 2)
              setJsonValue(parseData)
            } catch (e) {
              setJsonValue(data?.reqBody)
            }
            const url = data?.url
            setUrlValue(url)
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
    {label: '请求参数', key: '1', children: <ReqAndRespBasicInfo
         keys={keys} setLoading={setLoading}
        dataSource={dataSource} expandedRowKeys={expandedRowKeys} onExpand={onExpand}
      />},
    {label: '请求报文', key: '2', children: <ReqAndRespJson
         keys={keys} setLoading={setLoading} jsonValue={jsonValue} urlValue={urlValue}
      />},
  ]


  return (
    <Spin spinning={loading}>
      <Tabs items={reqItem} activeKey={keys} onChange={onChange} className='report-detail-page'/>
    </Spin>
  )
}

export default forwardRef(ReqInfo);
