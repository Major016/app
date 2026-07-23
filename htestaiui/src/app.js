import $http from '@lattebank/webadmin-http';
import { message } from 'antd';
import { bootstrap, mount, qiankunSdk, unmount, update } from './.qiankunsdk';
qiankunSdk.register({});

export const qiankun = { bootstrap, mount, unmount, update };


// 跳转到登录页面
$http
  .get('/mokamgr/innersso/api/ping')
  .then()
  .catch((err) => {
    if (err && err.status === 401 && err.code === 8063) {
      const redirect = encodeURIComponent(
        `${window.location.pathname}${window.location.hash}`,
      );
      window.location.href = `/mokamgr/login?redirect=${redirect}`;
    }
  });

// https://github.com/LogRocket/redux-logger
const middlewares = [];

if (NODE_ENV === 'development') {
  const { createLogger } = require('redux-logger');
  middlewares.push(
    createLogger({
      predicate: (getState, action) => action.type.indexOf('@@') === -1,
    }),
  );
}

// https://umijs.org/zh-CN/plugins/plugin-dva
export const dva = {
  skipModelValidate: true,
  config: {
    onAction: middlewares,
    onError(err) {
      if (err.message) {
        message.destroy();
        message.error(err.message);
      }
    },
  },
};

