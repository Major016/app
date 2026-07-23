import $http from '@lattebank/webadmin-http';
import { message } from 'antd';

import type { ResponseType } from '@/interface';

$http.interceptors.response.use(
  (response: ResponseType) => {
    if (response.code === 0 || response.status === 200) {
      return response;
    }
    return Promise.reject(response.data.errorMsg);
  },
  (error: any) => {
    if (typeof error === 'string') {
      message.error(error);
      return Promise.reject(error);
    }
    if (error && error.status === 401) {
      return Promise.reject(error);
    }
    if (error && error.status === 422) {
      message.error(error.message);
      return Promise.reject(error);
    }
    if (error instanceof Object) {
      message.error(error.message || error.status);
      return Promise.reject(error.message || error.status);
    }
    return Promise.reject(error);
  },
);

const request = $http;

export const { post, get, put, download} = $http;

export default request;
