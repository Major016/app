/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模块相关接口
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 10:39:07
 */
import { get, post, put } from '@/utils/request';
import {Response} from "@/interface";

const baseUrl = '/htestauto';


/**
 * 模板详情-REACT
 * @param params
 */
export const getTmplDetailByAntd = (params: any = {}): Response<any> =>
  get(`${baseUrl}/entity/get/${params?.templateId}`);

/**
 * 模板详情-amis
 */
export const getTmplDetail= (templateId: any) => `${baseUrl}/entity/get/${templateId}`;

/**
 * 模板模块-模板详情-基本信息-编辑
 * @returns
 * @param params
 */
export const updateTmplDetail = `${baseUrl}/entity/edit`

/**
 * 模板模块-模板详情-添加片段
 * @param params
 */
export const addTmplSection = (params: any = {}): Response<any> =>
  post(`${baseUrl}/entity/section/add`, params);

/**
 * 模板模块-模板详情-编辑片段
 * @param params
 */
export const editTmplSection = (params: any = {}): Response<any> =>
  post(`${baseUrl}/entity/section/edit`, params);

/**
 * 模板模块-模板详情-获取模版下所有片段
 * @param params
 */
export const getTmplAllSection = (params: any = {}): Response<any> =>
  get(`${baseUrl}/entity/get/content/${params?.templateId}`);

/**
 * 模板模块-模板详情-获取模版下所有片段
 * @param params
 */
export const getCaseDataTmplAllSection = (params: any = {}): Response<any> =>
  get(`${baseUrl}/web/case/data/${params?.templateId}`, params);

/**
 * 模板模块-模板详情-获取步骤信息
 * @param params
 */
export const getStepDataById = (params: any = {}): Response<any> =>
  get(`${baseUrl}/section/step/get/content/${params?.stepId}`);


/**
 * 模板模块-模板详情-获取步骤图片信息
 * @param params
 */
export const getStepPictureByRunId = (params: any = {}): Response<any> =>
  get(`${baseUrl}/log/detail/step/img/${params?.runLogId}/${params?.stepId}`);


/**
 * 模板模块-模板详情-片段及步骤移动
 * @param params
 */
export const sortSectionAndStep = (params: any = {}): Response<any> =>
  post(`${baseUrl}/entity/element/move`, params);


/**
 * 测试对象列表
 */
export const getListTmplEntity = (params: any = {}): Response<any> =>
  post(`${baseUrl}/entity/list`, params);



/**
 * 模板模块-模板详情-删除片段
 * @param params
 */
export const deletedSectionDataById = (params: any = {}): Response<any> =>
  get(`${baseUrl}/entity/section/del/${params?.sectionId}`);

/**
 * 模板模块-模板详情-删除步驟
 * @param params
 */
export const deletedStepDataById = (params: any = {}): Response<any> =>
  get(`${baseUrl}/section/step/del/${params?.stepId}`);



/**
 * 模板模块-模板详情-删除步驟
 * @param params
 */
export const copySectionStep = (params: any = {}): Response<any> =>
  post(`${baseUrl}/section/step/copy`, params);



/**
 * 模板模块-模板详情-步骤启用禁用
 * @param params
 */
export const turnSectionAndStepStatus = (params: any = {}): Response<any> =>
  post(`${baseUrl}/web/case/status/turn`, params);


/**
 * 模板模块-模板详情-步骤启用禁用-批量
 * @param params
 */
export const batchTurnSectionAndStepStatus = (params: any = {}): Response<any> =>
  post(`${baseUrl}/web/case/status/batch/turn`, params);

/**
 * 模板模块-模板详情-添加步骤
 * @param params
 */
export const addSectionStep = (params: any = {}): Response<any> =>
  post(`${baseUrl}/section/step/add`, params);



/**
 * 模板模块-模板详情-更新步骤
 * @param params
 */
export const updateSectionStep = (params: any = {}): Response<any> =>
  put(`${baseUrl}/section/step/update/${params?.id}`, params);



/**
 * 模板模块-模板详情-更新步骤-参数列表
 * @param params
 */
export const updateStepFieldValue = (params: any = {}): Response<any> =>
  put(`${baseUrl}/step/field/update/${params?.stepFieldId}`, params);


/**
 * 模板-自定义脚本校验
 */
export const parsePython = (params: any = {}): Response<any> => post(`${baseUrl}/section/step/parse/code`, params);
