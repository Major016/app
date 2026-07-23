/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务模块-任务列表
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-21 10:39:07
 */
import { render as renderAmis } from '@dataseed/amis';
import React from 'react';
import TaskTable from "./components/taskTable";
import { env } from '@/utils/amisEnv';

const Index = (props: any) => {
  // const { env } = props;
  console.log(env,  "envvvv====>")
  return (
    <div style={{ height: '100%' }}>
      {renderAmis(
        {
          type: 'page',
          bodyClassName: 'pageBox',
          body: {
            name: 'TaskManageTable',
            children: () => <TaskTable hasAuthority={undefined} />,
          },
        },
        {},
        env,
      )}
    </div>
  );
};
export default Index;
