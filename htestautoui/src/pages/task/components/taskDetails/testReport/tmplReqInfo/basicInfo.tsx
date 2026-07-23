import {Button, Form, Input, Popconfirm, Table, Dropdown, message, Menu} from 'antd';
import React, {useContext, useEffect, useRef, useState, useCallback} from 'react';
import '../../index.less'
import BeyondOmission from "@/pages/task/components/beyond-omission";

const ReqAndRespBasicInfo = (props: any) => {
    const {onExpand, expandedRowKeys, dataSource} = props;


  const defaultColumns = [
    {
      title: '参数名',
      dataIndex: 'name',
      editable: false,
      width: '400px'
    },
    {
      title: '类型',
      dataIndex: 'type',
      editable: false,
      width: '300px',
      render:  (text: string, record: any) => {
        if (record.required) {
          return (<td><a style={{ color: 'rgb(255 119 119)' }}>*</a>{record?.maxValue ? text + '()' : text + '()'}</td>)
        } else {
          return (record?.maxValue ? text + '(' + record?.maxValue + ')' : text + '()')
        }
      }
    },
    {
      title: '输入值',
      dataIndex: 'paramValue',
      editable: false,
      width: '300px'
    },
    {
      title: '实际值',
      dataIndex: 'actualValue',
      editable: false,
      width: '300px'
    },
    {
      title: '默认值',
      dataIndex: 'defaultValue',
      editable: false,
      width: '300px',
      render: (text: string, record: any) =>
        text ? <BeyondOmission width={'215px'} >{text}</BeyondOmission> : '-',
    },
    {
      title: '描述',
      dataIndex: 'description',
      editable: false,
      width: '300px',
      render: (text: string, record: any) =>
        text ? <BeyondOmission width={'215px'} >{text}</BeyondOmission> : '-',
    },
  ];


  return (
    <div>
        <div>
          {dataSource.length > 0 ? <Table
            rowClassName={() => 'editable-row'}
            defaultExpandAllRows
            pagination={false}
            expandedRowKeys={expandedRowKeys}
            onExpand={onExpand}
            dataSource={dataSource}
            columns={defaultColumns}
            rowKey={'paramKey'}
            scroll={{x: '1520px'}}
            className='reqAndRespTableClassName'
          /> : ''}
        </div>
    </div>
  );
};

export default ReqAndRespBasicInfo;
