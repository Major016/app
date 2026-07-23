/* eslint-disable no-param-reassign */
import { alert, toast } from '@dataseed/amis';
import $http from '@lattebank/webadmin-http';
import axios from 'axios';
import copy from 'copy-to-clipboard';

// amis配置信息
export const env = {
  enableAMISDebug: NODE_ENV === 'development',
  fetcher: ({ url, method, data, responseType, config, headers }: any) => {
    config = config || {};
    // config.withCredentials = true;
    responseType && (config.responseType = responseType);

    // if (config.cancelExecutor) {
    //   config.cancelToken = new axios.CancelToken(config.cancelExecutor);
    // }

    // config.headers = headers || {};

    if (headers && headers['JUPYTEROPR-AUTHORIZATION']) {
      $http.defaults.headers.common['JUPYTEROPR-AUTHORIZATION'] =
        headers['JUPYTEROPR-AUTHORIZATION'];
    }

    if (method !== 'post' && method !== 'put' && method !== 'patch') {
      if (data) {
        config.params = data;
      }
      // 去除无用参数
      config = {
        headers: config.headers,
        params: config.params,
        withCredentials: config.withCredentials,
        cancelToken: config.cancelToken,
        responseType: config.responseType,
      };
      return $http[method](url, config);
    } else if (data && data instanceof FormData) {
      config.headers = config.headers || {};
      config.headers['Content-Type'] = 'multipart/form-data';
    } else if (
      data &&
      typeof data !== 'string' &&
      !(data instanceof Blob) &&
      !(data instanceof ArrayBuffer)
    ) {
      data = JSON.stringify(data);
      config.headers = config.headers || {};
      config.headers['Content-Type'] = 'application/json';
    }

    return $http[method](url, data, config);
  },
  isCancel: (value: any) => axios.isCancel(value),
  // 默认是地址跳转
  jumpTo: (location: any, action: any) => {
    const { blank } = action;
    let href = location;
    if (location?.indexOf?.('http') === -1) {
      if (href?.endsWith('?')) {
        href = href?.slice(0, href?.length - 1);
      }
      href = `${window.location.origin}${href}`;
    }
    if (blank) {
      window.open(href, `_blank:${new Date().getTime()}`);
    } else {
      // window.open(href);
      // @ts-ignore
      window._qk_openUrl(href);
    }
  },
  // 默认走的浏览器缓存，与之前敲定的返回逻辑有偏差，没有考虑到无限返回问题
  toast,
  alert,
  theme: 'antd', // cxd 或 antd
  copy: (contents: any, options: any = {}) => {
    const ret = copy(contents, options);
    ret &&
    (!options || options.shutup !== true) &&
    toast.success('内容已拷贝到剪切板');
    return ret;
  },
  updateLocation: () => {},
};
