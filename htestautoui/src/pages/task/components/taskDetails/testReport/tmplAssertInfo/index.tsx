/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  执行结果-过滤与断言
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-06-25 11:11:07
 */
import React, {useState, useEffect, useImperativeHandle, forwardRef} from 'react';
import {Table, Space, Button, Tag} from 'antd';
import {getLogAssertListReact
} from "@/service";
import BeyondOmission from "@/pages/task/components/beyond-omission";
import {
  CASE_DATA_FILTER_FROM_TYPE_OBJ,
} from "@/pages/case/constant";
import AmisPassValueModel from "@/pages/case/components/model/amisPassValueModel";
import AmisAssertValueModel from "@/pages/case/components/model/amisAssertValueModel";
import {RUN_STATUS_LEFT_TREE_ICON} from "@/pages/task/constant";
import TmplPassValueModel from "@/pages/case/components/model/tmplPassValueModel";

const TmplAssertInfo = (props: any, ref: any) => {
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
        const {data, code} = await getLogAssertListReact({...params, runLogId: runLogId,});
        if (Number(code) === 10000) {
          const newList = data?.list?.map((item: any, index: any) => ({
            ...item,
            index: index,
            key: item?.id,
            nameOrExpect: item?.type === 1 ? item?.name : item?.expectLogicDetail?.value,
            nameAndOperator: item?.type === 1 ? undefined : item?.expectActualValue
          }));
          setDataSource(newList)
          setTotals(data?.total);
          setCurrents(data?.pageNum);
          setPageSize(data?.pageSize);
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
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
      title: '标题',
      dataIndex: 'title',
      editable: false,
      width: 220,
      render: (text: string, record: any) => text ? <BeyondOmission width={'215px'}>{text}</BeyondOmission> : '-',
    },
    {
      title: '来源',
      dataIndex: 'fromType',
      editable: false,
      render: (text: string, record: any) => text ? (CASE_DATA_FILTER_FROM_TYPE_OBJ[text]) : ('-'),
    },
    {
      title: '类型',
      dataIndex: 'type',
      editable: false,
      render: (text: string, record: any) => {
        if (record?.type === 1) {
          return <span className="EntityAppExpr">传值</span>
        } else {
          return <span className="EntityVersionExpr">检查点</span>
        }
      }
    },
    {
      title: '传值名/预期值',
      dataIndex: 'nameOrExpect',
      editable: false,
      render: (text: string, record: any) => {
        if (record?.expectLogicDetail?.valueType === 2) {
          console.log(record, "recccc")
          console.log(text, "recccc")
          return <span style={{color: 'red'}}>{text}</span>
        } else {
          return text
        }
      }
    },
    {
      title: '运算符',
      dataIndex: 'operatorLogicDetail',
      editable: false,
      render: (text: string, record: any) => {
        if (record?.operatorLogicDetail?.valueType === 2) {
          return <span style={{color: 'red'}}>{record?.operatorLogicDetail?.value}</span>
        } else if (record?.operatorLogicDetail?.valueType === 1)  {
          return record?.operatorLogicDetail?.value
        } else {
          return '-'
        }
      }
    },
    {
      title: '实际值*',
      dataIndex: 'actualValue',
    },
    {
      title: '预期值*',
      dataIndex: 'nameAndOperator',
      render: (text: string, record: any) => text ? <BeyondOmission width={'215px'}>{text}</BeyondOmission> : '-',
    },
    {
      title: '结果',
      dataIndex: 'runStatus',
      render: (text: string, record: any) => text ? (RUN_STATUS_LEFT_TREE_ICON[text]) : ('-'),
    },
    {
      align: 'center',
      title: '操作',
      fixed: 'right',
      width: 150,
      render: (text: string, record: any) => {
        return (
          <Space size={'small'}>
            {/* 管理员 edit 权限code */}
            <Button
              type="link"
              size="small"
              onClick={() => editRow(record)}
            >
              查看
            </Button>
          </Space>
        );
      },
    },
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
      <Tag style={{ marginBottom: 16}}>传值与检查点</Tag>
      <TmplPassValueModel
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


export default forwardRef(TmplAssertInfo);
