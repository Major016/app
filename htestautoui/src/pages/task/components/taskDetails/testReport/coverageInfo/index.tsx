/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  执行结果-过滤与断言
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-06-25 11:11:07
 */
import React, {useState, useEffect, useImperativeHandle, forwardRef} from 'react';
import {Table, Space, Button, Tag} from 'antd';
import {
  getLogAssertListReact, getLogCoverageListReact
} from "@/service";
import BeyondOmission from "@/pages/task/components/beyond-omission";
import {
  CASE_DATA_FILTER_FROM_TYPE_OBJ,
} from "@/pages/case/constant";
import AmisPassValueModel from "@/pages/case/components/model/amisPassValueModel";
import AmisAssertValueModel from "@/pages/case/components/model/amisAssertValueModel";
import {RUN_STATUS_LEFT_TREE_ICON} from "@/pages/task/constant";

const CoverageInfo = (props: any, ref: any) => {
  const {runLogId, caseId} = props;
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setPageSize] = useState(10);
  const [dataSource, setDataSource] = useState([]);
  const [currentRecord, setCurrentRecord] = useState({});
  const [assertValueOpen, setAssertValueOpen] = useState(false);
  const [inputValueOpen, setInputValueOpen] = useState(false);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    pageChange(currents, pageSize);
  }, [currents, pageSize]);

  useImperativeHandle(ref, () => {
    return {
      getTableData,
    };
  });

  // 获取用例数据
  const getTableData = async (params: any) => {
    if (runLogId) {
      setLoading(true);
      if (params?.pageNum === 1) setCurrents(1);
      if (params?.pageSize === 10) setPageSize(10);
      try {
        const {data, code} = await getLogCoverageListReact({...params, runLogId: runLogId,});
        if (Number(code) === 10000) {
          const newList = Array.of(JSON.parse(data?.coverageData))
          // @ts-ignore
          setDataSource(newList)
          setTotals(data?.total);
          setCurrents(data?.pageNum);
          setPageSize(data?.pageSize);
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
        setDataSource([])
      }
    }
  };

  const defaultColumns = [
    {
      title: '序号',
      dataIndex: 'index',
      minWidth: 80,
      render: (text: any, record: any, index: any) => index + 1,
    },
    {
      title: '覆盖行数',
      dataIndex: 'coveredLines',
      editable: false,
      render: (text: any) => {
        return <span style={{color:'red'}}>{text}</span>
      },
    },
    {
      title: '总行数',
      dataIndex: 'totalLines',
      editable: false,
      render: (text: any) => {
        return <span style={{color:'red'}}>{text}</span>
      },
    },
    {
      title: '行覆盖率',
      dataIndex: 'lineCoverage',
      editable: false,
      render: (text: any, record: any) =>
        text >= 0 ?  <span style={{color:'red'}}> {parseFloat(String(record?.lineCoverage)).toFixed(4) + '%' }</span>: '-',
    },
    {
      title: '覆盖类数',
      dataIndex: 'coveredClasses',
      editable: false,
    },
    {
      title: '总类数',
      dataIndex: 'totalClasses',
      editable: false,
    },
    {
      title: '类覆盖率',
      dataIndex: 'classCoverage',
      editable: false,
      render: (text: any, record: any) =>
        text >= 0 ?  parseFloat(String(record?.classCoverage)).toFixed(4) + '%' : '-',
    },
    {
      title: '覆盖分支数',
      dataIndex: 'coveredBranches',
      editable: false,
    },
    {
      title: '总分支数',
      dataIndex: 'totalBranches',
      editable: false,
    },
    {
      title: '分支覆盖率',
      dataIndex: 'branchCoverage',
      editable: false,
      render: (text: any, record: any) =>
        text >= 0 ?  parseFloat(String(record?.branchCoverage)).toFixed(4) + '%' : '-',
    }
  ];

  const editRow = (record: any) => {
    console.log(record, "record")
    if (record?.type === 1) {
      setCurrentRecord(record);
      setInputValueOpen(true);
    } else {
      setCurrentRecord(record);
      setAssertValueOpen(true);
    }
  }

  const getParams = () => {
    return {
      pageSize,
      pageNum: 1,
    };
  };

  const pageChange: any = (page: any, pageSize: any) => {
    const params = getParams();
    setCurrents(page);
    setPageSize(pageSize);
    getTableData({
      ...params,
      pageNum: page,
      pageSize: pageSize,
    });
  };

  return (
    <div>
      <AmisPassValueModel
        inputValueOpen={inputValueOpen}
        setInputValueOpen={setInputValueOpen}
        caseId={caseId}
        readOnly='true'
        currentRecord={currentRecord}
        getTableData={getTableData}
      />
      <AmisAssertValueModel
        assertValueOpen={assertValueOpen}
        setAssertValueOpen={setAssertValueOpen}
        caseId={caseId}
        readOnly='true'
        currentRecord={currentRecord}
        getTableData={getTableData}
      />
      <Table
        loading={loading}
        dataSource={dataSource}
        // @ts-ignore
        columns={defaultColumns}
        rowKey={'index'}
        className='reqAndRespTableClassName'
        pagination={{
          total: totals,
          current: currents,
          pageSize,
          showSizeChanger: true,
          showQuickJumper: true,
          showTotal: (total) => `共 ${total} 条`,
          onChange: (page, pageSizes) => {
            pageChange(page, pageSizes);
          },
        }}
      />
    </div>
  );
}


export default forwardRef(CoverageInfo);
