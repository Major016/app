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
import MockSceneForm from "@/pages/mockScene/components/sceneList/mockSceneForm";
import AddMockSceneModel from "@/pages/mockScene/components/model/addMockSceneModel";
import NavTopTitle from "@/components/navTopTitle";
import MockSceneTable from "@/pages/mockScene/components/sceneList/mockSceneTable";
import MockSceneDetailModel from "@/pages/mockInterface/components/model/MockSceneDetailModel";

const MockSceneList = (props: any, ref: any) => {
  const { checkAuthority } = props;
  // @ts-ignore
  const routeParams: { interfaceId: number, appId: number } = useParams(); // 获取所有参数对象
  const interfaceId = routeParams?.interfaceId;
  const appId = routeParams?.appId;
  const [searchParams] = useSearchParams();
  const mockEnv = searchParams.get('env');
  const appName = searchParams.get('appName');
  const activeTabKey = searchParams.get('activeTabKey');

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
      <NavTopTitle
        loading={false}
        defaultUrl={activeTabKey ? `/htestautoui/#/standard/mock/application/list/${mockEnv}?env=${mockEnv}&activeTab=2`: `/htestautoui/#/standard/mock/interface/list/${appId}?env=${mockEnv}&appName=${appName}`}
        firstTitle={{
          label: '应用名称',
          value: appName || '',
        }}
        secondTitle={{
          label: '环境',
          value: mockEnv || '',
        }}
      />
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
        appName={appName}
        source={(currentRecord as any)?.source}
        activeTabKey={activeTabKey}
        appId={appId}
        interfaceId={interfaceId}
        onRefresh={onRefreshRef}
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
        <MockSceneForm
          form={searchForm}
          appList={appList}
          onQuery={() => {
            mockSceneTableRef.current?.onQuery();
          }}
        />
      </Card>
      <Card style={{ marginTop: '16px' }}>
        <MockSceneTable
          isModalOpen={isModalOpen}
          setIsModalOpen={setIsModalOpen}
          setIsInterfaceAddrModelOpen={setIsInterfaceAddrModelOpen}
          setIsInterfaceLogModelOpen={setIsInterfaceLogModelOpen}
          setIsMockSceneDetailModelOpen={setIsMockSceneDetailModelOpen}
          applicationId={appId}
          interfaceId={interfaceId}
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

export default forwardRef(MockSceneList);
