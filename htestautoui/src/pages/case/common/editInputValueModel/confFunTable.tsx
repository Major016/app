import {Table, message} from 'antd';
import React, {useState, useEffect} from "react";
import type {TablePaginationConfig} from 'antd/es/table';
import type {FilterValue} from 'antd/es/table/interface';
import {useModel} from 'umi';
import {getFunList} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";
import {SearchFilter} from "@/pages/case/common/editInputValueModel/customFilter";
import {CONF_FUN_TYPE_ENUM, CONF_FUN_TYPE_OBJ, TABLE_CONFIG} from "@/pages/case/constant";
import {CONF_FUN_TYPE_KEY} from "@/pages/case/type";
import BeyondOmission from "@/pages/task/components/beyond-omission";
import {SearchIcon} from "@/components/searchIcon";
import {buildNewFunctionList} from "@/pages/case/utils";

const ConfFunTable = (props: any) => {
  const {setRowSelectRecord, rowSelectId, setRowSelectId } = props;

  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setPageSize] = useState(10);
  const [loading, setLoading] = useState(false);
  const [nameInput, setNameInput] = useState<any>('');
  const [functionNameInput, setFunctionNameInput] = useState<any>('');
  const [typeFilter, setTypeFilter] = useState<any>(null);
  const [datasource, setDatasource] = useState([]); // 表格数据

  const {searchData, setSearchData} = useModel(
    'useSearchParams',
    (model) => ({
      searchData: model.searchData,
      setSearchData: model.setSearchData,
    }),
  );

  useEffect(() => {
    const data = searchData?.variableSearch;
    if (data) {
      setFunctionNameInput(data?.functionName);
      setNameInput(data?.name);
      setCurrents(data?.pageNum);
      setPageSize(data?.pageSize);
      setTypeFilter(data?.typeList);
    }
    getTableList({...getParams()});
  }, []);

  const columns: any = [
    // {
    //   title: '序号',
    //   key: 'number',
    //   dataIndex: 'number',
    //   width: '15%',
    //   render: (text: any, record: any, index: any) => index + 1,
    // },
    {
      title: '标题',
      key: 'functionName',
      dataIndex: 'functionName',
      width: '220px',
      filteredValue: functionNameInput,
      render: (text: string, record: any) =>
        text ? <BeyondOmission width={'200px'}>{text}</BeyondOmission> : '-',
      filterDropdown: ({clearFilters, close}: any) => (
        <SearchFilter
          selectedKeys={functionNameInput}
          clearFilters={clearFilters}
          dataIndex={'functionName'}
          placeholderTitle={'函数'}
          close={close}
          onQuery={onQuery}
          changeInput={changeInput}
          handleReset={handleReset}
        />
      ),
      filterIcon: SearchIcon(),
    },
    {
      title: '功能',
      key: 'name',
      dataIndex: 'name',
      width: '40%',
      ellipsis: true,
      filteredValue: nameInput,
      filterDropdown: ({clearFilters, close}: any) => (
        <SearchFilter
          selectedKeys={nameInput}
          clearFilters={clearFilters}
          dataIndex={'name'}
          placeholderTitle={'功能'}
          close={close}
          onQuery={onQuery}
          changeInput={changeInput}
          handleReset={handleReset}
        />
      ),
      filterIcon: SearchIcon(),
    },
    {
      title: '类型',
      key: 'codeType',
      dataIndex: 'codeType',
      width: '20%',
    },
  ];

  const onQuery = (
    close: any
  ) => {
    const param = {
      ...getParams()
    };
    getTableList({...param});
    setSearchData({
      variableSearch: {...getParams()},
    });
    close();
  };

  const changeInput = (e: any, type: string) => {
    if (type === 'name') setNameInput(e?.target?.value);
    if (type === 'functionName') setFunctionNameInput(e?.target.value);
  };

  const getTableList = async (params: any) => {
    setLoading(true);
    if (params?.pageNum === 1) setCurrents(1);
    if (params?.pageSize === 10) setPageSize(10);
    const res = await getFunList(params);
    if (Number(res.code) === 10000) {
      const newDataList = buildNewFunctionList(res?.data?.list || [])
      setDatasource(newDataList);
      setTotals(res?.data?.total);
      setCurrents(res?.data?.pageNum);
      setPageSize(res?.data?.pageSize);
      setLoading(false);
    } else {
      setLoading(false);
      message.error(res?.message || ERRORTEXT);
    }
  };

  const getParams = () => {
    return {
      functionName: functionNameInput?.trim() || undefined,
      name: nameInput?.trim() || undefined,
      typeList: typeFilter?.length ? typeFilter : undefined,
      pageSize,
      pageNum: 1,
    };
  };

  const handleReset = (clearFilters: () => void, dataIndex: any, close: any) => {
    clearFilters();
    if (dataIndex === 'functionName') {
      setFunctionNameInput('');
      setSearchData({
        variableSearch: { pageNum: 1, pageSize: 10 },
      });
      const param = {
        ...getParams(),
        functionName: undefined,
      };
      getTableList({ ...param });
    }
    if (dataIndex === 'name') {
      setNameInput('');
      setSearchData({
        variableSearch: { pageNum: 1, pageSize: 10 },
      });
      const param = {
        ...getParams(),
        name: undefined,
      };
      getTableList({ ...param });
    }
    close()
  };

  const handleTableChange: any = (
    pagination: TablePaginationConfig,
    filters: Record<string, FilterValue>,
    sorter: any,
    extra: any,
  ) => {
    setSearchData({
      variableSearch: {
        ...getParams(),
        typeList: filters?.type?.length ? filters.type : undefined,
        pageNum: pagination.current,
        pageSize: pagination.pageSize,
      },
    });
    if (extra.action === 'paginate') {
      const params = getParams();
      setCurrents(pagination.current || 1);
      setPageSize(pagination.pageSize || 10);
      getTableList({
        ...params,
        pageSize: pagination?.pageSize,
        pageNum: pagination?.current,
      });
    }
    if (extra.action === 'filter') {
      const param = {
        ...getParams(),
        typeList: filters?.type?.length ? filters.type : undefined,
      };
      setTypeFilter(filters?.type);
      getTableList({...param, ...TABLE_CONFIG});
    }
  };

  const handleRowClick = (record: any) => {
    if (!record?.type) {
      setRowSelectRecord({...record, tableType: 'Fx'});
      setRowSelectId([record?.id])
    } else {
      message.warning("当前节点不能被选择！")
    }
  };

  return (
    <Table
      dataSource={datasource || []}
      columns={columns}
      loading={loading}
      rowKey={'id'}
      scroll={{y: 'auto'}}
      onChange={handleTableChange}
      defaultExpandAllRows
      // @ts-ignore
      expandedRowKeys={datasource.map(item => item?.id)}
      pagination={{
        total: totals,
        current: currents,
        pageSize,
        showSizeChanger: true,
        // showQuickJumper: true,
        showTotal: (total) => `共 ${total} 条`,
        onChange: () => handleTableChange,
      }}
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

export default ConfFunTable;
