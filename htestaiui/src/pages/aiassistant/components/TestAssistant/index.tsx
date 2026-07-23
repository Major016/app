import {Card, Tabs} from 'antd';
import React, {useState, forwardRef, useRef, useEffect} from 'react';
import {useLocation} from 'umi';
import {GenerateCaseOutIcon, GenerateRuleTableIcon} from "@/components/testCaseGenerateIcon/testCaseGenIcon";
import CopilotIndex from "@/pages/aiassistant/components/Copilot";
import GenerateRuleCommonList from "@/pages/aiassistant/components/GenerateRule";
import '../index.less'
import {Button, Space, message, Tooltip} from 'antd';
// @ts-ignore
import resetIcon from '@/assets/reset.png';

const TestAssistant = (props: any, ref: any) => {
  const location = useLocation();
  const queryString = location.search;
  const params = new URLSearchParams(queryString);

  const current = params.get('activeTab');

  const [activeTab, setActiveTab] = useState<string>('1');
  const [searchMessageKey, setSearchMessageKey] = useState<string>('');
  const generateRuleDataRef = useRef<any>();
  const [resetting, setResetting] = useState<boolean>(false);
  const copilotRef = useRef<any>();

  useEffect(() => {
    if (current) {
      window.history.replaceState(
        {},
        document.title,
        `${window.location.href.split('?')[0]}?activeTab=${current}`,
      );
      setActiveTab(current)
    }
  }, [current]);


  const onChange = (key: string) => {
    setActiveTab(key);
    window.history.replaceState(
      {},
      document.title,
      `${window.location.href.split('?')[0]}?activeTab=${key}`,
    )
    if (key === '2') {
      generateRuleDataRef?.current?.onRefreshRef()
    }
  };

  // 处理搜索按钮点击
  const handleSearchClick = (bubbleKey: string) => {
    setSearchMessageKey(bubbleKey);
    setActiveTab('2');
    window.history.replaceState(
      {},
      document.title,
      `${window.location.href.split('?')[0]}?activeTab=2`,
    );
    // 延迟执行，确保页签切换完成后再刷新数据
    setTimeout(() => {
      generateRuleDataRef?.current?.onRefreshRef();
    }, 100);
  };

  const handleResetSession = async () => {
    if (resetting) return;
    setResetting(true);
    try {
      if (copilotRef.current?.resetSession) {
        await copilotRef.current.resetSession();
      } else {
        message.error('重置失败：未找到测试助手实例');
      }
    } catch (e) {
      message.error('重置会话失败，请检查网络连接');
    } finally {
      setResetting(false);
    }
  };

  const item = [
    {
      key: '1',
      label: '测试助手',
      icon: GenerateCaseOutIcon(),
      children: <CopilotIndex ref={copilotRef} onSearchClick={handleSearchClick} />,
    },
    {
      key: '2',
      label: '规则列表',
      icon: GenerateRuleTableIcon(),
      children: <GenerateRuleCommonList ref={generateRuleDataRef} searchMessageKey={searchMessageKey} />,
    },
  ];

  return (
    <Card className="testcase-generate-card">
          <div className="testcase-generate-tabs">
            <Tabs
              items={item}
              activeKey={activeTab}
              onChange={onChange}
              tabBarExtraContent={activeTab === '1' ? (
                <Space>
                  <Tooltip title="重置会话">
                    <Button
                      type="text"
                      loading={resetting}
                      onClick={handleResetSession}
                      icon={<img src={resetIcon} alt="reset" style={{ width: 18, height: 18 }} />}
                    />
                  </Tooltip>
                </Space>
              ) : undefined}
            />
          </div>
    </Card>
  );
}


export default forwardRef(TestAssistant);
