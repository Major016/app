/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-右键-请求参数
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-01 12:39:07
 */
import {Table, message } from 'antd';
import React, { useState, useEffect } from 'react';
import {getConfReqDataList} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";
import {CASE_DATA_NAME_ROOT_LIST} from "@/pages/case/constant";
import {mapInitTreeData} from "@/pages/case/utils";

const ConfReqData = (props: any) => {
  const {setRowSelectRecord, rowSelectId, setRowSelectId, caseId } = props;
  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据
  const [highLightId, setHighLightId] = useState('');

  useEffect(() => {
    getTableList();
  }, []);

  const getTableList = async () => {
    setLoading(true);
    const res = await getConfReqDataList({caseId: caseId});
    if (Number(res.code) === 10000) {
      setDatasource(mapInitTreeData(res?.data) || []);
      setLoading(false);
    } else {
      setLoading(false);
      message.error(res?.message || ERRORTEXT);
    }
  };

  const columns = [
    {
      title: '标题',
      dataIndex: 'name',
      key: 'name',
      width: '30%',
    },
  ];


  // const handleRowClick = (record: any) => {
  //   //@ts-ignore
  //   setSelectedRowKeys([record?.paramKey]);
  // };

  const handleRowClick = (record: any) => {
    console.log(record, "recsssss")
    if (!CASE_DATA_NAME_ROOT_LIST.includes(record?.name)) {
      setRowSelectRecord({...record, tableType: 'Rq'});
      const selectId = record?.paramSeq ? record?.paramKey + '_' + record?.paramSeq : record?.paramKey
      setRowSelectId([selectId])
      // @ts-ignore
      setHighLightId([record?.key])
    } else {
      message.warning("当前节点不能被选择！")
    }
  };


  return (
    <>
      {datasource.length > 0 ? <Table
        loading={loading}
        rowKey={'key'}
        scroll={{y: 'auto'}}
        columns={columns}
        dataSource={datasource}
        pagination={false}
        defaultExpandAllRows
        rowClassName={(record) =>
          //@ts-ignore
          highLightId.includes(record.key) ? 'common-table-highlighted-row' : ''
        }
        onRow={(record) => ({
          onClick: () => handleRowClick(record)
        })}
        className="inputValueRightTableStyle"
      /> : ''}
    </>
  );
}

export default ConfReqData;



