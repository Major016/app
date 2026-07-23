import { render as renderAmis, SchemaNode } from '@dataseed/amis';
import { AlertProps } from 'antd';
import React from 'react';

import { env } from '@/utils/amisEnv';

import Alertt from '../antd';

interface Props extends Omit<AlertProps, 'message'> {
  message: SchemaNode;
}

const alertt = (config: Props, alertConfig: any = {}) => {
  const { message, ...argConfig } = config;
  // console.log(config);

  return {
    type: 'custom',
    ...alertConfig,
    component(props: any) {
      return (
        <Alertt
          {...argConfig}
          // message={render('body', message, props)}
          message={renderAmis(
            {
              type: 'container',
              body: message,
            },
            { data: props.data },
            env,
          )}
        />
      );
    },
  };
};
export default alertt;
