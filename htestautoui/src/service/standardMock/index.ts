/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  Mock
 * @Author: chenjincheng
 * @Date: 2025-04-1 10:39:07
 */

import {Response} from "@/interface";
import {post, put, get} from "@/utils/request";


const baseUrl = '/htestauto';

/**
 * Mock-应用列表查询
 */
export const getListMockApplication = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/application/list`, params);



/**
 * Mock-新增应用
 */
export const addMockApplication = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/application/add`, params);


/**
 * Mock-编辑应用
 */
export const editMockApplication = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/application/update`, params);


/**
 * Mock-接口列表查询
 */
export const getListMockInterface = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/interface/list/detail`, params);



/**
 * Mock-新增接口
 */
export const addMockInterface = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/interface/add`, params);


/**
 * Mock-编辑接口
 */
export const editMockInterface = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/interface/update`, params);



/**
 * Mock-API列表
 */
export const getListApi = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/interface/apis/list`, params);



/**
 * Mock-接口调用日志列表查询
 */
export const getListMockInterfaceLog = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/interface/log/list/${params?.id}`, {});

/**
 * Mock-场景列表查询
 */
export const getListMockScene = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/scene/list/detail`, params);



/**
 * Mock-场景列表排序
 */
export const setMockSceneSort = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/scene/set/sort`, params);

/**
 * Mock-新增场景
 */
export const addMockScene = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/scene/add`, params);


/**
 * Mock-编辑场景
 */
export const editMockScene = (params: any = {}): Response<any> => put(`${baseUrl}/standard/mock/scene/update/${params?.id}`, params);




/**
 * Mock-场景-详情
 */
export const getMockSceneDetail = (sceneId: any) => `${baseUrl}/standard/mock/scene/detail/${sceneId}`




/**
 * Mock-编辑场景
 */
export const updateMockSceneAmis = (sceneId: any) => `${baseUrl}/standard/mock/scene/update/${sceneId}`




/**
 * Mock-场景-策略信息
 */
export const getMockSceneRuleDetail = `${baseUrl}/standard/mock/rule/detail`;


/**
 * Mock-场景-策略-函数配置信息
 */
export const getMockSceneRuleConfigDetail = `${baseUrl}/standard/mock/scene/rule/config`;



/**
 * Mock-场景-策略-策略配置信息
 */
export const saveAndUpdateMockSceneRuleConfig = (sceneId: any) => `${baseUrl}/standard/mock/rule/save/${sceneId}`;




/**
 * Mock-场景-策略-应答信息
 */
export const saveAndUpdateMockSceneRuleTmplResp = (sceneId: any) => `${baseUrl}/standard/mock/resp/save/${sceneId}`;


export const saveMockSceneRespHeader = (sceneId: any) => `${baseUrl}/standard/mock/resp/save/header/${sceneId}`;




/**
 * Mock-接口-场景-接口调用列表
 */
export const getMockInterfaceSceneLogList = `${baseUrl}/standard/mock/interface/log/scene/list`;


/**
 * Mock-场景-应答Body
 */
export const getRespDataBySceneId = (sceneId: number): Response<any> => get(`${baseUrl}/standard/mock/scene/resp/data/${sceneId}`);



/**
 * Mock-编辑应答数据值
 */
export const setRespDataBySceneId = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/scene/resp/data/set`, params);



/**
 * Mock-新增items
 */
export const setRespAddItem = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/scene/resp/data/items/set`, params);




/**
 * Mock-设置参数值-批量操作。例如：清空参数值、设置为null
 */
export const batchRespSetParamKeyValue = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/scene/resp/data/set/v2`, params);


/**
 * Mock-设置参数值-批量操作。例如：清空参数值、设置为null
 */
export const batchRespSetParamKeyDefaultValue = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/scene/resp/data/default`, params);


/**
 * Mock-用例数据-右键弹窗-获取function数据
 */
export const getMockRespFunList = (params: any = {}): Response<any> => post(`${baseUrl}/standard/mock/conf/function/list`, params);



/**
 * Mock-用例数据-右键弹窗-获取Variable数据
 */
export const getMockRespVarList = (params: any = {}): Response<any> => get(`${baseUrl}/standard/mock/conf/variable/list`, params);

