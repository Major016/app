/* eslint-disable no-template-curly-in-string */
/*
 * @Description: 任务中心-主页面
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-11-17 10:00:00
 */
import { render as renderAmis } from '@dataseed/amis';
import React from 'react';
import TaskCenterTable from './components/TaskCenterTable';
import { env } from '@/utils/amisEnv';

const Index = (props: any) => {
  console.log(env, 'envvvv====>');
  return (
    <div style={{ height: '100%' }}>
      {renderAmis(
        {
          type: 'page',
          bodyClassName: 'pageBox',
          body: {
            name: 'TaskCenterTable',
            children: () => <TaskCenterTable hasAuthority={undefined} />,
          },
        },
        {},
        env,
      )}
    </div>
  );
};

export default Index;

