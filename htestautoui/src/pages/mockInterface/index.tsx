/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  Mock平台-接口管理
 * @Author: chenjincheng
 * @Date: 2025-04-01 11:49:07
 */
import React, { useRef } from 'react';
import {Authorized} from "@lattebank/antd-plus";
import MockInterfaceList from "@/pages/mockInterface/components/interfaceList";

const mockInterface = (props: any) => {
  const { checkAuthority } = props;

  const mockInterfaceRef = useRef<any>();
  return (
    <div className="layout-container mockInterface">
      <MockInterfaceList ref={mockInterfaceRef} checkAuthority={checkAuthority}/>
    </div>
  );
};

// eslint-disable-next-line react-hooks/rules-of-hooks
export default Authorized.useAuthority('/htestautoui/#/standard/mock/interface/list')(
  mockInterface,
);
