import { MY_UI_NAME } from '@/common';
import type { Response } from '@/interface';
import { get, post } from '@/utils/request';

const baseUrl = '/htestauto';

export const apiAuthppComponents = (pathName: string): Response<string[]> =>
  get(
    `/infraopr/authpp-components?pathname=${encodeURIComponent(
      `/${MY_UI_NAME}/#${pathName}`,
    )}`,
  );
/**
 * 负责人
 * @returns
 * @param params
 */
export const getListOrgUsers = (params: any): Response<any> => get(`${baseUrl}/orgInfo/listOrgUsers`, params);

/**
 * 负责组
 * @returns
 * @param params
 */
export const getListOrg = (params: any): Response<any> => post(`${baseUrl}/orgInfo/list`, params);


export const listOrgUsersPeople = `${baseUrl}/orgInfo/listOrgUsers`;

/**
 * 获取测试范围
 */
export const listTestScope = `${baseUrl}/scope/list`;

/**
 * 获取执行入口
 */
export const listEntryAll = `${baseUrl}/entry/all`;

/**
 * 获取App列表
 */
export const getListApp = (): Response<any> => get(`${baseUrl}/all/app`);


/**
 * 获取App列表:amis用
 */
export const searchListApp = `${baseUrl}/all/app`;

/**
 * 获取测试模块列表
 */
export const getListScope = (params: any = {}): Response<any> => get(`${baseUrl}/scope/list`, params);

/**
 * 根据配置键获取配置值
 * @param configKey 配置键
 * @returns
 */
export const getConfigByKey = (configKey: string): Response<any> =>
  get(`/htestconfig/common/config/key/${configKey}`);
