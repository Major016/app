import { useState } from 'react';

const useChatGenerateRuleListData = () => {
  const [chatGenerateRuleListData, setChatGenerateRuleListData] = useState<any>({});

  return {
    chatGenerateRuleListData,
    setChatGenerateRuleListData,
  };
};

export default useChatGenerateRuleListData;
