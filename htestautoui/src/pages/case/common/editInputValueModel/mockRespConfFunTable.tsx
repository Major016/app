import {Table, message} from 'antd';
import React, {useState, useEffect} from "react";
import {getMockRespFunList} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";
import BeyondOmission from "@/pages/task/components/beyond-omission";

const MockRespConfFunTable = (props: any) => {
  const {setRowSelectRecord, rowSelectId, setRowSelectId } = props;
  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据

  useEffect(() => {
    getTableList({});
  }, []);

  const columns: any = [
    {
      title: '函数',
      key: 'title',
      dataIndex: 'title',
      width: '220px',
      render: (text: string, record: any) =>
        text ? <BeyondOmission width={'200px'}>{text}</BeyondOmission> : '-',
    },
    {
      title: '功能',
      key: 'name',
      dataIndex: 'name',
      width: '40%',
      ellipsis: true,
    }
  ];

  const getTableList = async (params: any) => {
    setLoading(true);
    const res = await getMockRespFunList(params);
    if (Number(res.code) === 10000) {
      setDatasource(res?.data || []);
      setLoading(false);
    } else {
      setLoading(false);
      message.error(res?.message || ERRORTEXT);
    }
  };

  const handleRowClick = (record: any) => {
    setRowSelectRecord({...record, tableType: 'Fx'});
    setRowSelectId([record?.id])
  };

  return (
    <Table
      dataSource={datasource || []}
      columns={columns}
      loading={loading}
      rowKey={'id'}
      scroll={{y: 'auto'}}
      defaultExpandAllRows
      // @ts-ignore
      expandedRowKeys={datasource.map(item => item?.id)}
      pagination={false}
      rowClassName={(record) =>
        //@ts-ignore
        rowSelectId.includes(record.id) ? 'common-table-highlighted-row' : ''
      }
      onRow={(record) => ({
        onClick: () => handleRowClick(record)
      })}
      className="inputValueRightTableStyle"
    />
  );
};

export default MockRespConfFunTable;
