/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-接口
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-17 10:39:07
 */

import {Response} from "@/interface";
import {post, put} from "@/utils/request";


const baseUrl = '/htestauto';

/**
 * 配置模块-测试对象列表
 */
export const getListEntry = (params: any = {}): Response<any> => post(`${baseUrl}/entry/list`, params);


/**
 * 配置模块-执行入口-新增
 */
export const addConfEntry = (params: any = {}): Response<any> => post(`${baseUrl}/entry/add`, params);


/**
 * 配置模块-执行入口-详情
 */
export const getConfEntry = (entryId: any) => `${baseUrl}/entry/get/${entryId}`

/**
 * 配置模块-执行入口-更新
 */
export const updateConfEntry = (entryId: any) => `${baseUrl}/entry/update/${entryId}`


/**
 * 配置模块-执行入口-新增执行入口参数
 */
export const addConfEntryParam = () => `${baseUrl}/entry/param/add`


/**
 * 配置模块-执行入口-更新执行入口参数
 */
export const updateConfEntryParam = (id: any) => `${baseUrl}/entry/param/update/${id}`



/**
 * 配置模块-执行入口-删除执行入口参数
 */
export const deleteConfEntryParam = (id: any) => `${baseUrl}/entry/param/delete/${id}`



/**
 * 配置模块-数据源列表
 */
export const getListDataSource = (params: any = {}): Response<any> => post(`${baseUrl}/conf/datasource/list`, params);


/**
 * 配置模块-数据源-新增
 */
export const addConfDataSource = (params: any = {}): Response<any> => post(`${baseUrl}/conf/datasource/add`, params);


/**
 * 配置模块-数据源-详情
 */
export const getConfDataSource = (datasourceId: any) => `${baseUrl}/conf/datasource/detail/${datasourceId}`

/**
 * 配置模块-数据源-更新
 */
export const updateConfDataSource = (datasourceId: any) => `${baseUrl}/conf/datasource/${datasourceId}`



/**
 * 配置模块-数据源-新增数据源参数
 */
export const addConfDataSourceParam = () => `${baseUrl}/conf/datasource/param`



/**
 * 配置模块-数据源-修改数据源参数
 */
export const updateConfDataSourceParam = (id: any) => `${baseUrl}/conf/datasource/param/${id}`




/**
 * 配置模块-数据源-删除数据源参数
 */
export const deleteConfDataSourceParam = (id: any) => `${baseUrl}/conf/datasource/param/${id}`



/**
 * 配置模块-账号列表
 */
export const getListAccount = (params: any = {}): Response<any> => post(`${baseUrl}/conf/account/list`, params);




/**
 * 配置模块-变量列表
 */
export const getListVariable = (params: any = {}): Response<any> => post(`${baseUrl}/conf/variable/list`, params);



/**
 * 配置模块-变量-新增
 */
export const addConfVariable = (params: any = {}): Response<any> => post(`${baseUrl}/conf/variable/add`, params);



/**
 * 配置模块-变量-更新
 */
export const updateConfVariable = (params: any = {}): Response<any> => put(`${baseUrl}/conf/variable/update/${params?.id}`, params);



/**
 * 配置模块-函数-列表
 */
export const getListFunction = (params: any = {}): Response<any> => post(`${baseUrl}/conf/function/list`, params);



/**
 * 配置模块-模块-函数-列表
 */
export const getModuleFunctionList = (params: any = {}): Response<any> => post(`${baseUrl}/module/sub/func/list`, params);


/**
 * 配置模块-模块-列表
 */
export const getListModule = (params: any = {}): Response<any> => post(`${baseUrl}/conf/function/module/list`, params);

/**
 * 配置模块-关键字-列表
 */
export const getListKeyword = (params: any = {}): Response<any> => post(`${baseUrl}/conf/keyword/list`, params);


/**
 * 配置模块-关键字-查询全部
 */
export const getListAllKeyword = (params: any = {}): Response<any> => post(`${baseUrl}/conf/keyword/list/all`, params);



/**
 * 配置模块-函数-新增
 */
export const addConfFunction = (params: any = {}): Response<any> => post(`${baseUrl}/conf/function/add`, params);


/**
 * 配置模块-关键字-新增
 */
export const addConfKeyword = (params: any = {}): Response<any> => post(`${baseUrl}/conf/keyword/add`, params);



/**
 * 配置模块-函数-详情
 */
export const getConfFunction = (functionId: any) => `${baseUrl}/module/sub/func/${functionId}`



/**
 * 配置模块-函数-模块
 */
export const getConfModule = (moduleId: any) => `${baseUrl}/conf/function/module/${moduleId}`


/**
 * 配置模块-关键字-详情
 */
export const getConfKeyword = (functionId: any) => `${baseUrl}/conf/keyword/${functionId}`


/**
 * 配置模块-函数-更新
 */
export const updateConfFunction = (functionId: any) => `${baseUrl}/module/sub/func/update/${functionId}`


/**
 * 配置模块-函数-更新
 */
export const saveConfFunctionCode = (functionId: any) => `${baseUrl}/module/sub/func/save/${functionId}`




/**
 * 配置模块-函数-测试是否可以用
 */
export const testConfModuleFunctionCode = (functionId: any) => `${baseUrl}/module/sub/func/save/${functionId}`


/**
 * 配置模块-函数-下载
 */
export const downloadConfFunctionModuleCodeDetail = (moduleId: any) => `${baseUrl}/conf/function/module/download/${moduleId}`


/**
 * 配置模块-函数-新增
 */
export const addConfModuleFunction = `${baseUrl}/module/sub/func/add`



/**
 * 配置模块-模块-更新
 */
export const updateConfFunctionModule = (moduleId: any) => `${baseUrl}/conf/function/module/update/${moduleId}`


/**
 * 配置模块-关键字-更新
 */
export const updateConfKeyword = (functionId: any) => `${baseUrl}/conf/keyword/update/${functionId}`




/**
 * 配置模块-模块-函数-列表
 */
export const getModuleFunList = `${baseUrl}/module/sub/func/list`;

/**
 * 配置模块-执行集-列表
 */
export const getListExecuteSet = (params: any = {}): Response<any> => post(`${baseUrl}/conf/caseSet/list`, params);



/**
 * 配置模块-执行集-新增
 */
export const addExecuteSet = (params: any = {}): Response<any> => post(`${baseUrl}/conf/caseSet/add`, params);


/**
 * 配置模块-执行集-cron表达式校验
 */
export const parseCron = (params: any = {}): Response<any> => post(`${baseUrl}/cron/check`, params);


/**
 * 配置模块-执行集-更新
 */
export const updateExecuteSet = `${baseUrl}/conf/caseSet/edit`


/**
 * 配置模块-执行集-查询明细
 */
export const getExecuteSet = (executeId: any) => `${baseUrl}/conf/caseSet/${executeId}`


/**
 * 配置模块-执行集-cron表达式校验-amis
 */
export const parseCronAmis = `${baseUrl}/cron/check`;


/**
 * 配置模块-执行集-更新-React
 */
export const updateExecuteSetReact = (params: any): Response<any> => post(`${baseUrl}/conf/caseSet/edit`, params);



/**
 * 配置模块-执行集-执行用例列表
 */
export const confExecuteList = (caseId: any) => `${baseUrl}/conf/caseSet/case/list/${caseId}`;



/**
 * 配置模块-执行集-执行用例-删除用例
 */
export const confExecuteDelete = (caseId: any) => `${baseUrl}/conf/caseSet/case/delete/${caseId}`;


/**
 * 配置模块-执行集-用例-启用禁用
 */
export const confExecuteEnable = (caseId: any) => `${baseUrl}/conf/caseSet/case/edit/${caseId}`;

/**
 * 配置模块-执行集-用例-批量启用禁用
 */
export const confExecuteBatchEnable = (caseSetId: any) => `${baseUrl}/conf/caseSet/case/batch/switch`;


/**
 * 配置模块-执行集-查询所有用例
 */
export const queryAllCaseList = `${baseUrl}/case/all/list`;

/**
 * 配置模块-执行集-查询所有用例，包含是否关联执行集
 */
export const queryAllCaseSetCaseList = `${baseUrl}/case/all/caseSet/list`;


/**
 * 配置模块-执行集-执行用例-添加用例
 */
export const confExecuteAdd = (caseId: any) => `${baseUrl}/conf/caseSet/case/add/${caseId}`;


/**
 * 执行集-执行历史-列表
 */
export const getCaseSetTaskList = `${baseUrl}/conf/caseSet/run/list`;



/**
 * 执行集-执行历史-手动触发
 */
export const caseSetRunManual = (caseSetId: any) => `${baseUrl}/conf/caseSet/run/manual/${caseSetId}`;



/**
 * 配置模块-数据源-修改数据源参数
 */
export const updateConfKeywordParam = (id: any) => `${baseUrl}/conf/keyword/update/field`



/**
 * 配置模块-账号列表
 */
export const getListAccountInfo = (params: any = {}): Response<any> => post(`${baseUrl}/conf/account/list`, params);



/**
 * 配置模块-账号-新增
 */
export const addConfAccountInfo = (params: any = {}): Response<any> => post(`${baseUrl}/conf/account/add`, params);



/**
 * 配置模块-账号-详情
 */
export const getConfAccountInfo = (accountId: any) => `${baseUrl}/conf/account/${accountId}`


/**
 * 配置模块-账号-更新
 */
export const updateConfAccountInfo = (accountId: any) => `${baseUrl}/conf/account/update/${accountId}`

/**
 * 配置模块-账号-新增账号MAC
 */
export const addConfAccountMac = (accountId: any) => `${baseUrl}/conf/account/add/mac/${accountId}`

/**
 * 配置模块-账号-修改账号MAC
 */
export const updateConfAccountMac = (id: any) => `${baseUrl}/conf/account/update/mac/${id}`


/**
 * 配置模块-账号-删除账号MAC
 */
export const deleteConfAccountMac = (id: any) => `${baseUrl}/conf/account/delete/mac/${id}`

/**
 * 配置模块-数据源-删除数据源参数
 */
export const deleteConfKeywordParam = (id: any) => `${baseUrl}/conf/keyword/del/field/${id}`


export const listAllCaseSet = `${baseUrl}/conf/caseSet/list/all`
