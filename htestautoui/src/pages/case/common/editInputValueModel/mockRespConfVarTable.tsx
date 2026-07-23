import {Table, message} from 'antd';
import React, {useState, useEffect} from "react";
import {getMockRespVarList} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";

const MockRespConfVarTable = (props: any) => {
  const {setRowSelectRecord, rowSelectId, setRowSelectId } = props;
  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据

  useEffect(() => {
    getTableList({});
  }, []);

  const columns: any = [
    {
      title: '序号',
      key: 'number',
      dataIndex: 'number',
      width: '15%',
      render: (text: any, record: any, index: any) => index + 1,
    },
    {
      title: '变量',
      key: 'name',
      dataIndex: 'name',
      width: '230px',
      ellipsis: true,
    },
    {
      title: '功能',
      key: 'description',
      dataIndex: 'description',
      width: '40%',
    }
  ];

  const getTableList = async (params: any) => {
    setLoading(true);
    const res = await getMockRespVarList(params);
    if (Number(res.code) === 10000) {
      setDatasource(res?.data || []);
      setLoading(false);
    } else {
      setLoading(false);
      message.error(res?.message || ERRORTEXT);
    }
  };

  const handleRowClick = (record: any) => {
    setRowSelectRecord({...record, tableType: 'Vr'});
    setRowSelectId([record?.name])
  };

  // @ts-ignore
  return (
    <Table
      dataSource={datasource || []}
      columns={columns}
      loading={loading}
      rowKey={'name'}
      scroll={{y: 'auto'}}
      pagination={false}
      rowClassName={(record) =>
        //@ts-ignore
        rowSelectId.includes(record.name) ? 'common-table-highlighted-row' : ''
      }
      onRow={(record) => ({
        onClick: () => handleRowClick(record)
      })}
      className="inputValueRightTableStyle"
    />
  );
};

export default MockRespConfVarTable;
