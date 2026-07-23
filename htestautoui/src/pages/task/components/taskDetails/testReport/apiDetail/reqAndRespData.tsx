import {Table} from 'antd';
import React, {forwardRef} from 'react';
import '../../index.less'


const ReqAndRespData = (props: any) => {
  const {dataSource, expandedRowKeys, onExpand} = props;

  const defaultColumns = [
    {
      title: '参数名',
      dataIndex: 'name',
      editable: false,
      width: '30%'
    },
    {
      title: '类型',
      dataIndex: 'type',
      editable: false,
      render:  (text: string, record: any) => {
        if (record.required) {
          return (<td><a style={{ color: 'rgb(255 119 119)' }}>*</a>{record?.maxValue ? text + '()' : text + '()'}</td>)
        } else {
          return (record?.maxValue ? text + '(' + record?.maxValue + ')' : text + '()')
        }
      }
    },
    {
      title: '默认值',
      dataIndex: 'defaultValue',
      editable: false,
    },
    {
      title: '描述',
      dataIndex: 'description',
      editable: false,
    },
  ];
  return (
    <>
          {dataSource.length > 0 ? <Table
            defaultExpandAllRows
            expandedRowKeys={expandedRowKeys}
            onExpand={onExpand}
            dataSource={dataSource}
            columns={defaultColumns}
            pagination={false}
            rowKey={'paramKey'}
            className='reqAndRespTableClassName'
          /> : ''}
    </>
  );
};

export default forwardRef(ReqAndRespData);
