import './index.less';

import { Button, Card, Form, message } from 'antd';
import React, {
  forwardRef,
  useImperativeHandle,
  useRef,
  useState,
  useEffect
} from 'react';


import MockApplicationTable from './mockApplicationTable';
import MockApplicationForm from "@/pages/mockApplication/components/applicationList/mockApplicationForm";
import AddMockAppModel from "@/pages/mockApplication/components/model/addMockAppModel";
import {ERRORTEXT} from "@/pages/task/constant";
import {getListApp} from "@/service";

const MockApplicationList = (props: any, ref: any) => {
  const { checkAuthority, mockEnv } = props;

  const [searchForm] = Form.useForm();
  const mockAppTableRef = useRef<any>();
  const [isModalOpen, setIsModalOpen] = React.useState(false);
  const [appList, setAppList] = useState([]);
  const [rowRecord, setRowRecord] = useState({});

  const cacheQueryParams = () => {
    mockAppTableRef.current.cacheQueryParams();
  };

  useImperativeHandle(ref, () => ({
    cacheQueryParams,
    onRefreshRef,
  }));

  useEffect(() => {
    getAppList();
  }, []);

  const onRefreshRef = () => {
    mockAppTableRef.current.onRefresh();
  };

  // 应用列表
  const getAppList = async () => {
    const res = await getListApp();
    if (Number(res.code) === 10000) {
      setAppList(
        res?.data?.map((item: any) => ({
          label: item,
          value: item,
        })),
      );
    } else {
      message.error(res?.message || ERRORTEXT);
    }
  };

  const addMockApp = () => {
    setIsModalOpen(true);
    setRowRecord({})
  }

  return (
    <div className="mockApplicationList">
      <AddMockAppModel
        isModalOpen={isModalOpen}
        setIsModalOpen={setIsModalOpen}
        appList={appList}
        mockEnv={mockEnv}
        rowRecord={rowRecord}
        getTableList={onRefreshRef}
      />
      <Card className="antd-Crud-filter">
        <div className="top_btns">
          <Button
            type="primary"
            onClick={addMockApp}
            >
            新增
          </Button>
        </div>
        <MockApplicationForm
          form={searchForm}
          appList={appList}
          onQuery={() => {
            mockAppTableRef.current?.onQuery();
          }}
        />
      </Card>
      <Card style={{ marginTop: '16px' }}>
        <MockApplicationTable
          isModalOpen={isModalOpen}
          setIsModalOpen={setIsModalOpen}
          mockEnv={mockEnv}
          setRowRecord={setRowRecord}
          ref={mockAppTableRef}
          searchForm={searchForm}/>
      </Card>
    </div>
  );
};

export default forwardRef(MockApplicationList);
