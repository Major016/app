// 数据库列表查询

import { Response } from '@/interface';
import { get, post } from '@/utils/request';

import {
  listDatabaseUrl,
  listDataTablesUrl,
  listInstancesUrl,
  nearbySourceRepeatUrl,
} from './requestUrl';
//  数据库列表查询
export const listDatabase = (params: any): Response<any> =>
  get(listDatabaseUrl, params);
// 数据实例信息查询
export const listInstances = (): Response<any> => get(listInstancesUrl);
// 数据表列表查询
export const listDataTables = (params: any): Response<any> =>
  get(listDataTablesUrl, params);
// 数据源重复校验
export const nearbySourceRepeat = (params: any): Response<any> =>
  post(nearbySourceRepeatUrl, params);
