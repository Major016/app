/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务模块-报告
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-21 10:39:07
 */

import './index.less';

import { render as renderAmis } from '@dataseed/amis';
import { Authorized } from '@lattebank/antd-plus';
import React from 'react';

import {env} from "@/utils/amisEnv";
import TestReport from "@/pages/task/components/taskDetails/testReport/basicInfo";

const Index = () => {
  return renderAmis(
    {
      type: 'page',
      id: 'caseReport_page',
      className: 'test-report-details',
      body: {
        name: 'TestReportPageBody',
        children: () => <TestReport />,
      },
    },
    {},
    env,
  );
};

// eslint-disable-next-line react-hooks/rules-of-hooks
export default Authorized.useAuthority('/htestautoui/#/task/report')(
  Index,
);
