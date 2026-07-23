/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  Mock平台-场景管理
 * @Author: chenjincheng
 * @Date: 2025-04-01 11:49:07
 */
import React, { useRef } from 'react';
import {Authorized} from "@lattebank/antd-plus";
import MockSceneList from "@/pages/mockScene/components/sceneList";

const mockScene = (props: any) => {
  const { checkAuthority } = props;

  const mockSceneRef = useRef<any>();
  return (
    <div className="layout-container mockScene">
      <MockSceneList ref={mockSceneRef} checkAuthority={checkAuthority}/>
    </div>
  );
};

// eslint-disable-next-line react-hooks/rules-of-hooks
export default Authorized.useAuthority('/htestautoui/#/standard/mock/scene/list')(
  mockScene,
);
