/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  智能测试平台-测试用例生成
 * @Author: chenjincheng
 * @Date: 2025-07-25 11:49:07
 */
import React, { useRef } from 'react';
import {Authorized} from "@lattebank/antd-plus";
import {useOutletContext} from "umi";
import TestAssistant from "@/pages/aiassistant/components/TestAssistant";
import './index.less';


const AiAssistant = (props: any) => {
  const { checkAuthority } = props;
  const { userInfo } = useOutletContext() as any;


  const testAssistantRef = useRef<any>();
  return (
    <div className="layout-container testAssistant">
      <TestAssistant ref={testAssistantRef} checkAuthority={checkAuthority}/>
    </div>
  );
};

// eslint-disable-next-line react-hooks/rules-of-hooks
export default Authorized.useAuthority('/htestai/#/test/assistant')(
  AiAssistant,
);
