/* eslint-disable no-template-curly-in-string */
/*
 * @Description: 任务中心相关接口
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-11-17 10:00:00
 */

import { Response } from '@/interface';
import { get, post } from '@/utils/request';
import $http from '@lattebank/webadmin-http';

const baseUrl = '/htestconfig';

/**
 * 任务中心-任务列表查询
 * @returns
 */
export const getTaskCenterList = (params: any): Response<any> =>
  post(`${baseUrl}/task/management/list`, params);

/**
 * 任务中心-删除任务
 * @returns
 */
export const deleteTaskCenterItem = (params: any): Response<any> =>
  post(`${baseUrl}/task/management/delete`, params);

/**
 * 任务中心-新增任务
 * @returns
 */
export const addTaskCenterItem = (params: any): Response<any> =>
  post(`${baseUrl}/task/management/add`, params);

/**
 * 任务中心-任务详情
 * @returns
 */
export const getTaskCenterDetail = (params: { id: string }): Response<any> =>
  get(`${baseUrl}/task/center/detail`, params);

/**
 * 任务中心-获取产品列表
 * @returns
 */
export const getProductList = (): Response<any> =>
  get(`${baseUrl}/kb/product/all`);

/**
 * 任务中心-获取Wiki树
 * @returns
 */
export const getWikiTree = (reqNo: string): Response<any> =>
  get(`${baseUrl}/doc/getWikiTree/${reqNo}`);



/**
 * 任务中心-获取REQ
 * @returns
 */
export const getNameByReqNo = (reqNo: string): Response<any> =>
    get(`${baseUrl}/jira/issues/req/name/${reqNo}`);

/**
 * 编辑批处理任务基本信息
 */
export const updateTaskManagement = `${baseUrl}/task/management/update`




/**
 * 任务中心-执行日志记录
 */
export const getTaskExecutionLogList = `${baseUrl}/task/execution/log/list`;
