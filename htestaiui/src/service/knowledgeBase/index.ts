/*
 * @Description: 知识库相关接口
 * @Author: chenjincheng
 * @Date: 2025-11-13
 */

import { Response } from '@/interface';
import { get, post } from '@/utils/request';

const baseUrl = '/htestconfig';

/**
 * 获取产品列表
 * @returns
 */
export const getProductList = (): Response<any> =>
  get(`${baseUrl}/kb/product/all`);

/**
 * 获取知识库模块树
 * @param params
 * @returns
 */
export const getModuleTree = (params: { productId: number }): Response<any> =>
  post(`${baseUrl}/kb/module/tree`, params);
