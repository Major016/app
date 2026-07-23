/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-05 09:19:07
 */
import { render as renderAmis } from '@dataseed/amis';
import React from 'react';
import CaseTable from "./components/caseTable";

const Index = (props: any) => {
  const { env } = props;
  return (
    <div style={{ height: '100%' }}>
      {renderAmis(
        {
          type: 'page',
          bodyClassName: 'pageBox',
          body: {
            name: 'CaseManageTable',
            children: () => <CaseTable hasAuthority={undefined} />,
          },
        },
        {},
        env,
      )}
    </div>
  );
};
export default Index;
