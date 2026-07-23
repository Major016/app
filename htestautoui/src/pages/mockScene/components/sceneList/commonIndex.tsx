import './index.less';

import { Button, Card, Form, message } from 'antd';
import React, {
  forwardRef,
  useImperativeHandle,
  useRef,
  useState,
  useEffect
} from 'react';
import { useParams,useSearchParams } from 'umi';
import {ERRORTEXT} from "@/pages/task/constant";
import {getListApp} from "@/service";
import MockInterfaceAddrModel from "@/pages/mockInterface/components/model/MockInterfaceAddrModel";
import MockInterfaceLogModel from "@/pages/mockInterface/components/model/MockInterfaceLogModel";
import MockSceneDetailModel from "@/pages/mockInterface/components/model/MockSceneDetailModel";
import MockSceneForm from "@/pages/mockScene/components/sceneList/mockSceneForm";
import AddMockSceneModel from "@/pages/mockScene/components/model/addMockSceneModel";
import MockSceneCommonTable from "@/pages/mockScene/components/sceneList/mockSceneCommonTable";

const MockSceneCommonList = (props: any, ref: any) => {
  const { checkAuthority } = props;
  // @ts-ignore
  const routeParams: { interfaceId: number, appId: number } = useParams(); // 获取所有参数对象
  const interfaceId = routeParams?.interfaceId;
  const appId = routeParams?.appId;
  const [searchParams] = useSearchParams();
  const mockEnv = searchParams.get('env');
  const appName = searchParams.get('appName');
  const activeTabKey = searchParams.get('activeTab');

  const [searchForm] = Form.useForm();
  const mockSceneTableRef = useRef<any>();
  const [isModalOpen, setIsModalOpen] = React.useState(false);
  const [isInterfaceAddrModelOpen, setIsInterfaceAddrModelOpen] = React.useState(false);
  const [isMockSceneDetailModelOpen, setIsMockSceneDetailModelOpen] = React.useState(false);
  const [isInterfaceLogModelOpen, setIsInterfaceLogModelOpen] = React.useState(false);
  const [appList, setAppList] = useState([]);
  const [rowRecord, setRowRecord] = useState({});
  const [currentRecord, setCurrentRecord] = useState({});


  const cacheQueryParams = () => {
    mockSceneTableRef.current.cacheQueryParams();
  };

  useImperativeHandle(ref, () => ({
    cacheQueryParams,
    onRefreshRef,
  }));

  useEffect(() => {
    getAppList();
  }, []);

  const onRefreshRef = () => {
    mockSceneTableRef.current.onRefresh();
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
    <div className="mockSceneList">
      <AddMockSceneModel
        isModalOpen={isModalOpen}
        setIsModalOpen={setIsModalOpen}
        appList={appList}
        interfaceId={interfaceId}
        rowRecord={rowRecord}
        getTableList={onRefreshRef}
      />
      <MockInterfaceAddrModel
        isModalOpen={isInterfaceAddrModelOpen}
        setIsModalOpen={setIsInterfaceAddrModelOpen}
        rowRecord={rowRecord}
      />
      <MockSceneDetailModel
        isModalOpen={isMockSceneDetailModelOpen}
        setIsModalOpen={setIsMockSceneDetailModelOpen}
        currentRecord={currentRecord}
        mockEnv={mockEnv}
        appName={(currentRecord as any)?.appName}
        source={(currentRecord as any)?.source}
        activeTabKey={activeTabKey}
        appId={(currentRecord as any)?.applicationId}
        interfaceId={(currentRecord as any)?.interfaceId}
        onRefresh={onRefreshRef}
      />
      <MockInterfaceLogModel
        isModalOpen={isInterfaceLogModelOpen}
        setIsModalOpen={setIsInterfaceLogModelOpen}
        currentRecord={currentRecord}
      />
      <Card className="antd-Crud-filter">
        <MockSceneForm
          form={searchForm}
          appList={appList}
          onQuery={() => {
            mockSceneTableRef.current?.onQuery();
          }}
        />
      </Card>
      <Card style={{ marginTop: '16px' }}>
        <MockSceneCommonTable
          isModalOpen={isModalOpen}
          setIsModalOpen={setIsModalOpen}
          setIsInterfaceAddrModelOpen={setIsInterfaceAddrModelOpen}
          setIsInterfaceLogModelOpen={setIsInterfaceLogModelOpen}
          setIsMockSceneDetailModelOpen={setIsMockSceneDetailModelOpen}
          applicationId={appId}
          interfaceId={interfaceId}
          activeTabKey={activeTabKey}
          mockEnv={mockEnv}
          appName={appName}
          setRowRecord={setRowRecord}
          setCurrentRecord={setCurrentRecord}
          ref={mockSceneTableRef}
          searchForm={searchForm}/>
      </Card>
    </div>
  );
};

export default forwardRef(MockSceneCommonList);
