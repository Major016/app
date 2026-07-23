import './index.less';

import {Card, Form, message} from 'antd';
import React, {
  forwardRef,
  useImperativeHandle,
  useRef,
  useState,
  useEffect
} from 'react';
import { useParams, useSearchParams } from 'umi';
import {getListOrgUsers} from "@/service";
import {ERRORTEXT} from "@/pages/aiassistant/constant";
import RuleSearchForm from "@/pages/aiassistant/components/GenerateRule/components/searchForm";
import GenerateRuleTable from "@/pages/aiassistant/components/GenerateRule/components/GenerateRuleTable";
import EditRuleModal from "@/pages/aiassistant/components/GenerateRule/components/EditRuleModal";

const GenerateRuleCommonList = (props: any, ref: any) => {
  const { checkAuthority, searchMessageKey } = props;

  const [searchForm] = Form.useForm();
  const ruleTableRef = useRef<any>();
  const [isModalOpen, setIsModalOpen] = React.useState(false);
  const [editModalOpen, setEditModalOpen] = React.useState(false);
  const [userList, setUserList] = useState<any>([]);

  const [rowRecord, setRowRecord] = useState({});
  const [currentRecord, setCurrentRecord] = useState({});


  const cacheQueryParams = () => {
    ruleTableRef.current.cacheQueryParams();
  };

  useImperativeHandle(ref, () => ({
    cacheQueryParams,
    onRefreshRef,
  }));

  useEffect(() => {
    getUserList();
  }, []);

  const onRefreshRef = () => {
    ruleTableRef.current.onRefresh();
  };

  // 用户列表
  const getUserList = async () => {
    const res = await getListOrgUsers({});
    if (Number(res.code) === 10000) {
      setUserList(
        res?.data?.map((item: any) => ({
          userName: item?.userName,
          userId: item?.userId,
        }))
      );
    } else {
      message.error(res?.message || ERRORTEXT);
    }
  };

  return (
    <div className="commonList">
      <Card className="antd-Crud-filter">
        <RuleSearchForm
          form={searchForm}
          userList={userList}
          searchMessageKey={searchMessageKey}
          onQuery={() => {
            ruleTableRef.current?.onQuery();
          }}
        />
      </Card>
      <Card style={{ marginTop: '16px' }}>
        <GenerateRuleTable
          isModalOpen={isModalOpen}
          setIsModalOpen={setIsModalOpen}
          setRowRecord={(record: any) => { setRowRecord(record); setEditModalOpen(true); }}
          setCurrentRecord={setCurrentRecord}
          ref={ruleTableRef}
          searchForm={searchForm}/>
      </Card>
      <EditRuleModal
        isModalOpen={editModalOpen}
        setIsModalOpen={setEditModalOpen}
        rowRecord={rowRecord}
        getTableList={onRefreshRef}
      />
    </div>
  );
};

export default forwardRef(GenerateRuleCommonList);
