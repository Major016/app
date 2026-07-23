/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-右键-前置动作
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-01 12:39:07
 */

import { Space, Switch, Table, message } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import type { TableRowSelection } from 'antd/es/table/interface';
import React, { useState, useEffect } from 'react';
import {PreActionDataType} from '../../type'
import {getPreActionList, getVarList} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";
import {
  CASE_DATA_PRE_ACTION_TYPE_OBJ,
  CASE_DATA_PRE_ACTION_VAR_TYPE_OBJ,
  CASE_DATA_TYPE_BASIC_LIST
} from "@/pages/case/constant";
const ConfPreActionTable = (props: any) => {
  const {setRowSelectRecord, rowSelectId, setRowSelectId, caseId } = props;

  const [loading, setLoading] = useState(false);
  const [selectedRowKeys, setSelectedRowKeys] = useState([]);
  const [datasource, setDatasource] = useState([]); // 表格数据

  useEffect(() => {
    getTableList();
  }, []);

  const getTableList = async () => {
    setLoading(true);
    const res = await getPreActionList({caseId: caseId});
    if (Number(res.code) === 10000) {
      setDatasource(res?.data || []);
      setLoading(false);
    } else {
      setLoading(false);
      message.error(res?.message || ERRORTEXT);
    }
  };

  const columns: ColumnsType<PreActionDataType> = [
    {
      title: '标题',
      dataIndex: 'paramName',
      key: 'paramName',
      width: '30%',
    },
    {
      title: '类型',
      dataIndex: 'paramType',
      key: 'paramType',
      width: '15%',
      render: (text: string, record: any) => {
        if (record?.type) {
          return CASE_DATA_PRE_ACTION_TYPE_OBJ[record?.type]
        }
        return CASE_DATA_PRE_ACTION_VAR_TYPE_OBJ[record?.paramType]
      }
    },
    {
      title: '上一次执行的值',
      dataIndex: 'paramValue',
      key: 'paramValue',
      width: '55%',
    },
  ];


  const handleRowClick = (record: any) => {
    if (!record?.type) {
      setRowSelectRecord({...record, tableType: 'Pr'});
      setRowSelectId([record?.uniKey])
    } else {
      message.warning("当前节点不能被选择！")
    }
  };

  return (
    <>
      <Table
        loading={loading}
        rowKey={'uniKey'}
        scroll={{y: 'auto'}}
        columns={columns}
        dataSource={datasource}
        pagination={false}
        defaultExpandAllRows
        // @ts-ignore
        expandedRowKeys={datasource.map(item => item?.uniKey)}
        rowClassName={(record) =>
          //@ts-ignore
          rowSelectId.includes(record.uniKey) ? 'common-table-highlighted-row' : ''
        }
        onRow={(record) => ({
          onClick: () => handleRowClick(record)
        })}
        className="inputValueRightTableStyle"
      />
    </>
  );
}

export default ConfPreActionTable;
