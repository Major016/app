import {
  Button,
  Col,
  Divider,
  Form,
  FormInstance,
  Input,
  message,
  Row,
  Select,
} from 'antd';
import React, { CSSProperties, useEffect, useRef, useState } from 'react';
import {getListApp, getListOrgUsers} from '@/service';
import { ERRORTEXT } from '../../constant';
import BeyondOmission from "@/pages/task/components/beyond-omission";

interface Props {
  form: FormInstance;
  appList: any[];
  onQuery: () => void;
  style?: CSSProperties;
}

const MockApplicationForm = ({ form, appList, onQuery, style }: Props) => {
  const [userList, setUserList] = useState<any[]>([]);
  const [searchUser, setSearchUser] = useState('');
  const time = useRef<any>(null);

  // 搜索用户
  const handleSearch = (newValue: string) => {
    if (time.current) {
      clearTimeout(time.current);
    }
    time.current = setTimeout(() => {
      setSearchUser(newValue);
    }, 500);
  };

  // 搜索颜色改变
  const setColor = (searchVal: string, str: string) => {
    if (searchVal === undefined || searchVal === null) return str;
    if (searchVal === '') return str;
    const newStr = str.split(searchVal);
    if (newStr.length < 2) return str;
    return (
      <div>
        {newStr[0] || ''}
        <span style={{ color: '#5e8ddd' }}>{searchVal}</span>
        {newStr[1] || ''}
      </div>
    );
  };

  // 负责人列表
  const getUserList = async () => {
    const res = await getListOrgUsers();
    if (Number(res.code) === 10000) {
      setUserList(res?.data);
    } else {
      message.error(res?.message || ERRORTEXT);
    }
  };

  // 重置
  const onReset = () => {
    form.resetFields();
  };

  useEffect(() => {
    getUserList();
  }, []);

  return (
    <Form form={form} style={style} className="sampleForm">
      <Row justify="space-between" wrap={false}>
        <Col span={8}>
          <Form.Item name="name" label="标题" labelCol={{ span: 6 }}>
            <Input
              placeholder="请输入标题"
              onPressEnter={() => onQuery()}
              allowClear
            />
          </Form.Item>
        </Col>
        <Col span={8}>
          <Form.Item name="appNameList" label="应用名" labelCol={{ span: 6 }}>
            <Select
              mode="tags"
              allowClear
              placeholder="请选择应用名"
              showSearch
              options={appList || []}
            />
          </Form.Item>
        </Col>
        <Col span={8}>
          <Form.Item name="updatedBy" label="更新人" labelCol={{ span: 6 }}>
            <Select
              allowClear
              placeholder="请选择更新人"
              showSearch
              onSearch={handleSearch}
              optionLabelProp="value"
            >
              {userList?.length
                ? userList.map((item) => (
                    <Select.Option key={item.userId} value={item?.userName}>
                      <div className="userName">
                        {setColor(searchUser, item?.userName)}
                      </div>

                      <div className="orgName overHideText">
                        <BeyondOmission width={'100%'}>
                          {item?.orgName}
                        </BeyondOmission>
                      </div>
                    </Select.Option>
                  ))
                : ''}
            </Select>
          </Form.Item>
        </Col>
      </Row>
      <Divider />
      <Row justify={'end'}>
        <Button onClick={onReset}>重置</Button>
        <Button
          onClick={() => onQuery()}
          type="primary"
          style={{ marginLeft: '10px' }}
        >
          查询
        </Button>
      </Row>
    </Form>
  );
};

export default MockApplicationForm;
