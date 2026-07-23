/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  资产查询相关接口
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-22 10:39:07
 */

import {Response} from "@/interface";
import {post} from "@/utils/request";

const baseUrl = '/htestauto';

/**
 * 资产管理-任务查询
 * @returns
 * @param params
 */
export const getTaskListAll = (params: any): Response<any> =>
  post(`${baseUrl}/assets/task/list`, params);



/**
 * 资产管理-模板查询
 * @returns
 * @param params
 */
export const getTemplateListAll = (params: any): Response<any> =>
  post(`${baseUrl}/entity/list`, params);


/**
 * 资产管理-用例查询
 * @returns
 * @param params
 */
export const getCaseListAll = (params: any): Response<any> =>
  post(`${baseUrl}/case/all/list`, params);
