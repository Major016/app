import $http from '@lattebank/webadmin-http';
import { message } from 'antd';
import { bootstrap, mount, qiankunSdk, unmount, update } from './.qiankunsdk';
qiankunSdk.register({});

export const qiankun = { bootstrap, mount, unmount, update };

// 配置 Monaco Editor worker 路径，解决 "Unexpected usage" 错误
if (typeof window !== 'undefined') {
  // 禁用 Monaco Editor 的 worker，避免 "Unexpected usage" 错误
  window.MonacoEnvironment = {
    getWorker: function (workerId, label) {
      // 返回一个空的 worker，避免加载错误
      return new Worker('data:text/javascript;charset=utf-8,' + encodeURIComponent(`
        // 空的 worker，避免 Monaco Editor 错误
        self.onmessage = function() {};
      `));
    }
  };
}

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

