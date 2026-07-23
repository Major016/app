import './index.less';

import { Button, Card, Form, message } from 'antd';
import React, {
  forwardRef,
  useImperativeHandle,
  useRef,
  useState,
  useEffect
} from 'react';
import { useParams, useSearchParams } from 'umi';
import {ERRORTEXT} from "@/pages/task/constant";
import {getListApp} from "@/service";
import AddMockInterfaceModel from "@/pages/mockInterface/components/model/addMockInterfaceModel";
import MockInterfaceForm from "@/pages/mockInterface/components/interfaceList/mockInterfaceForm";
import MockInterfaceTable from "./mockInterfaceTable";
import MockInterfaceAddrModel from "@/pages/mockInterface/components/model/MockInterfaceAddrModel";
import MockInterfaceLogModel from "@/pages/mockInterface/components/model/MockInterfaceLogModel";
import NavTopTitle from "@/components/navTopTitle";

const MockInterfaceList = (props: any, ref: any) => {
  const { checkAuthority } = props;
  // @ts-ignore
  const routeParams: { appId: number } = useParams(); // 获取所有参数对象
  const applicationId = routeParams?.appId;
  const [searchParams] = useSearchParams();
  const mockEnv = searchParams.get('env');
  const appName = searchParams.get('appName');
  console.log('applicationId', applicationId)

  const [searchForm] = Form.useForm();
  const mockInterfaceTableRef = useRef<any>();
  const [isModalOpen, setIsModalOpen] = React.useState(false);
  const [isInterfaceAddrModelOpen, setIsInterfaceAddrModelOpen] = React.useState(false);
  const [isInterfaceLogModelOpen, setIsInterfaceLogModelOpen] = React.useState(false);
  const [appList, setAppList] = useState([]);
  const [rowRecord, setRowRecord] = useState({});
  const [currentRecord, setCurrentRecord] = useState({});


  const cacheQueryParams = () => {
    mockInterfaceTableRef.current.cacheQueryParams();
  };

  useImperativeHandle(ref, () => ({
    cacheQueryParams,
  }));

  useEffect(() => {
    getAppList();
  }, []);

  const onRefreshRef = () => {
    mockInterfaceTableRef.current.onRefresh();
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
    <div className="mockInterfaceList">
      <NavTopTitle
        loading={false}
        defaultUrl={`/htestautoui/#/standard/mock/application/list/${mockEnv}?env=${mockEnv}`}
        firstTitle={{
          label: '应用名称',
          value: appName || '',
        }}
        secondTitle={{
          label: '环境',
          value: mockEnv || '',
        }}
      />
      <AddMockInterfaceModel
        isModalOpen={isModalOpen}
        setIsModalOpen={setIsModalOpen}
        appList={appList}
        appName={appName}
        applicationId={applicationId}
        rowRecord={rowRecord}
        getTableList={onRefreshRef}
      />
      <MockInterfaceAddrModel
        isModalOpen={isInterfaceAddrModelOpen}
        setIsModalOpen={setIsInterfaceAddrModelOpen}
        rowRecord={rowRecord}
      />
      <MockInterfaceLogModel
        isModalOpen={isInterfaceLogModelOpen}
        setIsModalOpen={setIsInterfaceLogModelOpen}
        currentRecord={currentRecord}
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
        <MockInterfaceForm
          form={searchForm}
          appList={appList}
          onQuery={() => {
            mockInterfaceTableRef.current?.onQuery();
          }}
        />
      </Card>
      <Card style={{ marginTop: '16px' }}>
        <MockInterfaceTable
          isModalOpen={isModalOpen}
          setIsModalOpen={setIsModalOpen}
          mockEnv={mockEnv}
          appName={appName}
          setIsInterfaceAddrModelOpen={setIsInterfaceAddrModelOpen}
          setIsInterfaceLogModelOpen={setIsInterfaceLogModelOpen}
          applicationId={applicationId}
          setRowRecord={setRowRecord}
          setCurrentRecord={setCurrentRecord}
          ref={mockInterfaceTableRef}
          searchForm={searchForm}/>
      </Card>
    </div>
  );
};

export default forwardRef(MockInterfaceList);
