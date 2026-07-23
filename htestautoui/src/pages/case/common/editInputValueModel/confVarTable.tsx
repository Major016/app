import {Table, message} from 'antd';
import React, {useState, useEffect} from "react";
import type {TablePaginationConfig} from 'antd/es/table';
import type {FilterValue} from 'antd/es/table/interface';
import {useModel} from 'umi';
import {getVarList} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";
import {SearchFilter} from "@/pages/case/common/editInputValueModel/customFilter";
import {
  CONF_VAR_NATURE_ENUM,
  CONF_VAR_NATURE_OBJ,
  TABLE_CONFIG
} from "@/pages/case/constant";
import {CONF_VAR_NATURE_KEY} from "@/pages/case/type";
import BeyondOmission from "@/pages/task/components/beyond-omission";
import {SearchIcon} from "@/components/searchIcon";

const ConfVarTable = (props: any) => {
  const {setRowSelectRecord, rowSelectId, setRowSelectId } = props;
  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setPageSize] = useState(10);
  const [loading, setLoading] = useState(false);
  const [nameInput, setNameInput] = useState<any>('');
  const [functionNameInput, setfunctionNameInput] = useState<any>('');
  const [natureFilter, setNatureFilter] = useState<any>(null);
  const [datasource, setDatasource] = useState([]); // 表格数据
  const [selectedRowKeys, setSelectedRowKeys] = useState([]);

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
      setfunctionNameInput(data?.functionName);
      setNameInput(data?.name);
      setCurrents(data?.pageNum);
      setPageSize(data?.pageSize);
      setNatureFilter(data?.natureList);
    }
    getTableList({...getParams()});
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
      filteredValue: nameInput,
      render: (text: string, record: any) =>
        text ? <BeyondOmission width={'220px'} >{text}</BeyondOmission> : '-',
      filterDropdown: ({clearFilters, close}: any) => (
        <SearchFilter
          selectedKeys={nameInput}
          clearFilters={clearFilters}
          dataIndex={'name'}
          placeholderTitle={'变量'}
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
      key: 'functionName',
      dataIndex: 'functionName',
      width: '40%',
      filteredValue: functionNameInput,
      filterDropdown: ({clearFilters, close}: any) => (
        <SearchFilter
          selectedKeys={functionNameInput}
          clearFilters={clearFilters}
          dataIndex={'functionName'}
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
      title: '性质',
      key: 'nature',
      dataIndex: 'nature',
      width: '20%',
      filters: CONF_VAR_NATURE_ENUM,
      filteredValue: natureFilter,
      align: 'center',
      filterIcon: SearchIcon(),
      render: (text: CONF_VAR_NATURE_KEY, record: any) =>
        text >= 0 ? (
          <div className="sourceState">
            <div className="sourceStateBox">
              {CONF_VAR_NATURE_OBJ[text]}
            </div>
          </div>
        ) : (
          '-'
        ),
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
    if (type === 'functionName') setfunctionNameInput(e?.target.value);
  };

  const getTableList = async (params: any) => {
    setLoading(true);
    if (params?.pageNum === 1) setCurrents(1);
    if (params?.pageSize === 10) setPageSize(10);
    const res = await getVarList(params);
    if (Number(res.code) === 10000) {
      setDatasource(res?.data?.list || []);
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
      natureList: natureFilter?.length ? natureFilter : undefined,
      pageSize,
      pageNum: 1,
    };
  };

  const handleReset = (clearFilters: () => void, dataIndex: any, close: any) => {
    clearFilters();
    if (dataIndex === 'functionName') {
      setfunctionNameInput('');
      setSearchData({
        variableSearch: {pageNum: 1, pageSize: 10},
      });
      const param = {
        ...getParams(),
        functionName: undefined,
      };
      getTableList({...param});
    }
    if (dataIndex === 'name') {
      setNameInput('');
      setSearchData({
        variableSearch: {pageNum: 1, pageSize: 10},
      });
      const param = {
        ...getParams(),
        name: undefined,
      };
      getTableList({...param});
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
        natureList: filters?.nature?.length ? filters.nature : undefined,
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
        natureList: filters?.nature?.length ? filters.nature : undefined,
      };
      setNatureFilter(filters?.nature);
      getTableList({...param, ...TABLE_CONFIG});
    }
  };

  const handleRowClick = (record: any) => {
    setRowSelectRecord({...record, tableType: 'Vr'});
    setRowSelectId([record?.id])
  };

  // @ts-ignore
  return (
    <Table
      dataSource={datasource || []}
      columns={columns}
      loading={loading}
      rowKey={'id'}
      scroll={{y: 'auto'}}
      onChange={handleTableChange}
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

export default ConfVarTable;
