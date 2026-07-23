import {Table} from 'antd';
import React from 'react';


const VarCommonTable = (props: any) => {
  const { data, readOnly } = props;

  const columns = [
    {
      title: '序号',
      dataIndex: 'index',
      key: 'index',
      render: (text: any, record: any, index: any) => index + 1,
    },
    {
      title: '参数名',
      dataIndex: 'paramName',
      key: 'paramName',
    },
    readOnly ? {
      title: '实际值',
      dataIndex: 'actualValue',
    } : {},
  ]

  return (
    <Table columns={columns} dataSource={data} pagination={false}  rowKey={(record) => record.paramName}/>
  )
}

export default VarCommonTable;
