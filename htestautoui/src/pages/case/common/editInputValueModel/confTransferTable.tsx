import {Table, message, Modal, Input, Form} from 'antd';
import React, {useState, useEffect} from "react";
import type {TablePaginationConfig} from 'antd/es/table';
import type {FilterValue} from 'antd/es/table/interface';
import {useModel} from 'umi';
import {getTransferList, getVarList} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";
import {SearchFilter} from "@/pages/case/common/editInputValueModel/customFilter";
import {TABLE_CONFIG} from "@/pages/case/constant";
import {SearchIcon} from "@/components/searchIcon";
import {splicingCaseNumber} from "@/pages/task/utils";
import BeyondOmission from "@/pages/task/components/beyond-omission";

const ConfTransferTable = (props: any) => {
  const [form] = Form.useForm();
  const {setRowSelectRecord, rowSelectId, setRowSelectId, caseId } = props;

  const [currents, setCurrents] = useState(1); // 当前页码
  const [totals, setTotals] = useState(0); // 总条数
  const [pageSize, setPageSize] = useState(10);
  const [loading, setLoading] = useState(false);
  const [nameInput, setNameInput] = useState<any>('');
  const [actualValueInput, setActualValueInput] = useState<any>('');
  const [recordValue, setRecordValue] = useState<any>(null);
  const [datasource, setDatasource] = useState([]); // 表格数据
  const [isModalOpen, setIsModalOpen] = useState(false);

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
      setNameInput(data?.name);
      setActualValueInput(data?.actualValue);
      setCurrents(data?.pageNum);
      setPageSize(data?.pageSize);
    }
    getTableList({...getParams()});
  }, []);

  const setFormValue = (record: any) => {
      const newRecord = {
        ...record,
        nameAndCaseId: record?.name + '_' + record?.caseId
      }
      form.setFieldsValue(newRecord);
  }

  const columns: any = [
    {
      title: '序号',
      key: 'number',
      dataIndex: 'number',
      width: '15%',
      render: (text: any, record: any, index: any) => index + 1,
    },
    {
      title: '名称',
      key: 'name',
      dataIndex: 'name',
      width: '220px',
      filteredValue: nameInput,
      render: (text: string, record: any) =>
        text ? <BeyondOmission width={'200px'} >{text}</BeyondOmission> : '-',
      filterDropdown: ({clearFilters, close}: any) => (
        <SearchFilter
          selectedKeys={nameInput}
          clearFilters={clearFilters}
          dataIndex={'name'}
          placeholderTitle={'名称'}
          close={close}
          onQuery={onQuery}
          changeInput={changeInput}
          handleReset={handleReset}
        />
      ),
      filterIcon: SearchIcon(),
    },
    {
      title: '用例ID',
      key: 'caseId',
      dataIndex: 'caseId',
      width: '40%',
      render: (text: string, record: any) => (
        text ? splicingCaseNumber(text) : '-'
      )
    },
    {
      title: '值',
      key: 'actualValue',
      dataIndex: 'actualValue',
      width: '40%',
      ellipsis: true,
      filteredValue: actualValueInput,
      filterDropdown: ({clearFilters, close}: any) => (
        <SearchFilter
          selectedKeys={actualValueInput}
          clearFilters={clearFilters}
          dataIndex={'actualValue'}
          placeholderTitle={'值'}
          close={close}
          onQuery={onQuery}
          changeInput={changeInput}
          handleReset={handleReset}
        />
      ),
      filterIcon: SearchIcon(),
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
    if (type === 'actualValue') setActualValueInput(e?.target.value);
  };

  const getTableList = async (params: any) => {
    setLoading(true);
    if (params?.pageNum === 1) setCurrents(1);
    if (params?.pageSize === 10) setPageSize(10);
    const res = await getTransferList({...params, caseId: caseId});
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
      actualValue: actualValueInput?.trim() || undefined,
      name: nameInput?.trim() || undefined,
      pageSize,
      pageNum: 1,
    };
  };

  const handleReset = (clearFilters: () => void, dataIndex: any, close: any) => {
    clearFilters();
    if (dataIndex === 'actualValue') {
      setActualValueInput('');
      setSearchData({
        variableSearch: {pageNum: 1, pageSize: 10},
      });
      const param = {
        ...getParams(),
        actualValue: undefined,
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
      };
      getTableList({...param, ...TABLE_CONFIG});
    }
  };

  const showModal = () => {
    setIsModalOpen(true);
  };

  const handleOk = async () => {
    // setIsModalOpen(false);
    form.validateFields()
      .then(values => {
          console.log(values, "vvvvvv")
      })
      .catch(errorInfo => {
        console.log(errorInfo, "vvvvvv")
      });
  };

  const handleCancel = () => {
    setIsModalOpen(false);
  };

  const handleRowClick = (record: any) => {
    setRowSelectRecord({...record, tableType: 'Tv'});
    setRowSelectId([record?.id])
  };


  return (
    <div>
      <Modal title="传值编辑" open={isModalOpen} onOk={handleOk} onCancel={handleCancel}>
        <Form
          name="basic"
          labelCol={{span: 4}}
          wrapperCol={{span: 20}}
          initialValues={{remember: true}}
          form={form}
          // onFinish={onFinish}
          // onFinishFailed={onFinishFailed}
          autoComplete="off"
        >
          <Form.Item
            label="key"
            name="nameAndCaseId"
          >
            <Input disabled/>
          </Form.Item>
          <Form.Item
            label="value"
            name="actualValue"
            required
            rules={[{required: true, message: 'Value值必填！'}]}
          >
            <Input.TextArea />
          </Form.Item>
          <Form.Item
            label="id"
            name="id"
            hidden
          >
            <Input disabled/>
          </Form.Item>
        </Form>
      </Modal>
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
    </div>
  );
};

export default ConfTransferTable;
