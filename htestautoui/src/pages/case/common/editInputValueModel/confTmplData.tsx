
/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-右键-模板参数
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-11-12 10:39:07
 */
import {Table, message } from 'antd';
import React, { useState, useEffect } from 'react';
import {getConfReqDataList} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";
import {CASE_DATA_NAME_ROOT_LIST} from "@/pages/case/constant";
import {mapInitTmplTreeData, mapInitTreeData} from "@/pages/case/utils";
import {getCaseDataTmplAllSection} from "@/service/template";

const ConfTmplData = (props: any) => {
  const {setRowSelectRecord, rowSelectId, setRowSelectId, caseId } = props;
  const [loading, setLoading] = useState(false);
  const [datasource, setDatasource] = useState([]); // 表格数据
  const [highLightId, setHighLightId] = useState('');

  useEffect(() => {
    getTableList();
  }, []);

  const getTableList = async () => {
    setLoading(true);
    const buildParam = {
      templateId: caseId,
      flag: 1 // 1为显示已启用的
    }
    const res = await getCaseDataTmplAllSection(buildParam);
    if (Number(res.code) === 10000) {
      // @ts-ignore
      setDatasource(mapInitTmplTreeData(res?.data?.testSectionVOList) || []);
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
    if (record?.stepFieldId) {
      setRowSelectRecord({...record, tableType: 'Tl'});
      const selectId = record?.stepFieldId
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

export default ConfTmplData;



