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
import React, { CSSProperties, useRef, useState, useEffect } from 'react';
import BeyondOmission from "@/components/beyond-omission";
import { getConversationMessageList, getConversationMessageById } from '@/service';

interface Props {
  form: FormInstance;
  userList: any[];
  onQuery: () => void;
  searchMessageKey?: string;
  style?: CSSProperties;
}

const RuleSearchForm = ({ form, userList, onQuery, searchMessageKey, style }: Props) => {
  const [searchUser, setSearchUser] = useState('');
  const [messageLoading, setMessageLoading] = useState(false);
  const [conversationOptions, setConversationOptions] = useState<any[]>([]);
  const time = useRef<any>(null);
  const lastLoadedMessageKeyRef = useRef<string | number | null>(null);

   // 当searchMessageId变化时，自动设置表单值并触发搜索
  useEffect(() => {
    if (searchMessageKey && lastLoadedMessageKeyRef.current !== searchMessageKey) {
      // 先根据ID获取消息内容，填充options，确保Select能正常展示label
      (async () => {
        try {
          setMessageLoading(true);
          const res: any = await getConversationMessageById(searchMessageKey);
          const data = res?.data;
          const option = data ? [{ label: data?.content, value: data?.messageKey }].filter((o: any) => o.value) : [];
          if (option.length) {
            setConversationOptions(option);
          }
        } catch (e) {
          // ignore
        } finally {
          setMessageLoading(false);
          form.setFieldsValue({ messageKey: searchMessageKey });
          // 延迟执行查询，确保表单值已设置
          setTimeout(() => {
            onQuery();
          }, 100);
          lastLoadedMessageKeyRef.current = searchMessageKey;
        }
      })();
    }
  }, [searchMessageKey, form, onQuery]);

  // 搜索用户
  const handleSearch = (newValue: string) => {
    if (time.current) {
      clearTimeout(time.current);
    }
    time.current = setTimeout(() => {
      setSearchUser(newValue);
    }, 500);
  };

  const handleSearchMessage = (newValue: string) => {
    if (time.current) {
      clearTimeout(time.current);
    }
    time.current = setTimeout(async () => {
      setSearchUser(newValue);
      if (!newValue) {
        setConversationOptions([]);
        return;
      }
      try {
        setMessageLoading(true);
        const res: any = await getConversationMessageList({ content: newValue, role: 'assistant' });
        const list = res?.data?.list || res?.data || [];
        const options = (Array.isArray(list) ? list : []).map((item: any) => ({
          label: item?.content,
          value: item?.id,
        })).filter((opt: any) => opt.value);
        setConversationOptions(options);
      } catch (e) {
        setConversationOptions([]);
      } finally {
        setMessageLoading(false);
      }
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

  // 重置
  const onReset = () => {
    // lastLoadedMessageIdRef.current = ""
    form.resetFields();
  };

  return (
    <Form form={form} style={style} className="sampleForm">
      <Row justify="space-between" wrap={false}>
        <Col span={8}>
          <Form.Item name="ruleDesc" label="规则描述" labelCol={{ span: 6 }}>
            <Input
              placeholder="请输入规则描述"
              onPressEnter={() => onQuery()}
              allowClear
            />
          </Form.Item>
        </Col>
        <Col span={8}>
          <Form.Item name="messageKey" label="对话" labelCol={{ span: 6 }}>
            <Select
              allowClear
              placeholder="请选择对话，支持模糊搜索"
              showSearch
              filterOption={false}
              onSearch={handleSearchMessage}
              loading={messageLoading}
              options={conversationOptions}
              optionLabelProp="label"
            />
          </Form.Item>
        </Col>
        <Col span={8}>
          <Form.Item name="createdBy" label="创建人" labelCol={{ span: 6 }}>
            <Select
              allowClear
              placeholder="请选择创建人"
              showSearch
              onSearch={handleSearch}
              optionLabelProp="value"
            >
              {userList?.length
                ? userList.map((item: any) => (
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

export default RuleSearchForm;
