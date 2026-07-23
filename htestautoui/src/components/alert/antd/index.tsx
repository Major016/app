import '../index.less';

import { Alert, AlertProps } from 'antd';
import React from 'react';

import { alertInfo } from '../constant';

const Alertt = (props: AlertProps) => {
  const {
    type = 'info',
    icon,
    style = {},
    className = '',
    ...argProps
  } = props;

  return (
    <Alert
      showIcon
      {...argProps}
      icon={
        Object.keys(alertInfo).includes(type) ? alertInfo[type]?.icon : icon
      }
      type={type === 'info' ? 'success' : type}
      className={`defaultAlert ${className}`}
      style={{
        backgroundColor: alertInfo[type]?.bgColor,
        borderColor: alertInfo[type]?.color,
        ...style,
        border: '0 none', // 和amis统一，去掉边框，需要可注释
      }}
    />
  );
};

export default Alertt;
