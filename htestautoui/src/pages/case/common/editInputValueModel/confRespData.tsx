
/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-右键-请求参数
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-01 12:39:07
 */
import { Space, Switch, Table, message } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import type { TableRowSelection } from 'antd/es/table/interface';
import React, { useState, useEffect } from 'react';
import {PreActionDataType} from '../../type'
import {getConfReqDataList, getConfRespDataList, getPreActionList, getVarList} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";
import {CASE_DATA_NAME_ROOT_LIST, CASE_DATA_TYPE_BASIC_LIST} from "@/pages/case/constant";

const ConfRespData = (props: any) => {
  const {setRowSelectRecord, rowSelectId, setRowSelectId, caseId } = props;

  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据

  useEffect(() => {
    getTableList();
  }, []);

  const getTableList = async () => {
    setLoading(true);
    const res = await getConfRespDataList({caseId: caseId});
    if (Number(res.code) === 10000) {
      console.log(res?.data, "resss-===")
      setDatasource(res?.data || []);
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


  const handleRowClick = (record: any) => {
    if (!CASE_DATA_NAME_ROOT_LIST.includes(record?.name)) {
      setRowSelectRecord({...record, tableType: 'Rp'});
      setRowSelectId([record?.paramKey])
    } else {
      message.warning("当前节点不能被选择！")
    }
  };

  return (
    <>
      {datasource.length > 0 ? <Table
        loading={loading}
        rowKey={'paramKey'}
        scroll={{y: 'auto'}}
        columns={columns}
        dataSource={datasource}
        pagination={false}
        defaultExpandAllRows
        rowClassName={(record) =>
          //@ts-ignore
          rowSelectId.includes(record.paramKey) ? 'common-table-highlighted-row' : ''
        }
        onRow={(record) => ({
          onClick: () => handleRowClick(record)
        })}
        className="inputValueRightTableStyle"
      /> : ''}
    </>
  );
}

export default ConfRespData;



