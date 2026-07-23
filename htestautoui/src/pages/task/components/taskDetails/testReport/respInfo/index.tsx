import {Spin, Tabs} from 'antd';
import React,  {useState, forwardRef, useCallback, useEffect, useImperativeHandle} from 'react';
import ReqAndRespJson from "@/pages/task/components/taskDetails/testReport/reqInfo/reqAndRespJson";
import useExpanderRowSelect from "@/hooks/useExpanderRowSelect";
import {getResultRespJsonDetail} from "@/service";
import '../../testReport/index.less'

const RespInfo = (props: any, ref: any) => {
  const {loading, setLoading, runLogId} = props;
  const [keys, setKeys] = useState('1');
  const [dataSource, setDataSource] = useState([]);
  const { expandedRowKeys, onExpand } = useExpanderRowSelect(dataSource);
  const [jsonValue, setJsonValue] = useState<any>("");

  const initRequest = useCallback(() => {
    // getCaseData();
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
      getJsonData()
    } else {
      // getJsonData()
    }
  };

  // const getCaseData = async () => {
  //   if (caseId) {
  //     try {
  //       const {data, code} = await getCaseRespDataById(caseId);
  //       if (Number(code) === 10000)
  //         setDataSource(data)
  //     } catch (error) {
  //     }
  //   }
  // };

  const getJsonData = async () => {
    if (runLogId) {
      setLoading(true)
      try {
        const {data, code} = await getResultRespJsonDetail({runLogId: runLogId});
        if (Number(code) === 10000)
          if(data) {
            try {
              const parseData = JSON.stringify(JSON.parse(data?.body), null, 2)
              setJsonValue(parseData)
            } catch (e) {
              setJsonValue(data?.body)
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
    {label: '应答报文', key: '1', children: <ReqAndRespJson
        keys={keys} setLoading={setLoading} jsonValue={jsonValue}
      />},
  ]


  return (
    <Spin spinning={loading}>
      <Tabs items={reqItem} activeKey={keys} onChange={onChange} className='report-detail-page'/>
    </Spin>
  )
}

export default forwardRef(RespInfo);
