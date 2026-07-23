/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-接口
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-17 10:39:07
 */

import {Response} from "@/interface";
import {post, put} from "@/utils/request";


const baseUrl = '/htestcoverage';

/**
 * 覆盖率-生成增量覆盖率报告
 */
export const generate = (params: any = {}): Response<any> => post(`${baseUrl}/incremental/generate`, params);

export const list = (params: any = {}): Response<any> => post(`${baseUrl}/incremental/list`, params);
