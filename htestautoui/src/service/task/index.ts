/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务相关接口
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-22 10:39:07
 */

import { history } from 'umi';

import { Response } from '@/interface';
import {
  ListFeatureItem,
  OfflineFeatureListData,
  OfflineFeatureListItem,
  OfflineFeatureSearchOptional,
} from '@/interface/task/OfflineFeature';
import { get, post, put } from '@/utils/request';

const baseUrl = '/htestauto';

/**
 * 任务模块-工作台-任务查询
 * @returns
 * @param params
 */
export const getTaskList = (params: any): Response<any> =>
  // post(`${baseUrl}/my/task/list?p_n=陈金成`, params);
  post(`${baseUrl}/my/task/list`, params);

/**
 * 任务模块-任务详情
 */
export const getTaskDetail= (taskId: any) => `${baseUrl}/task/get/${taskId}`;


export const getTaskDetailByAntd = (params: any = {}): Response<any> =>
  get(`${baseUrl}/task/get/${params?.taskId}`);


/**
 * 任务模块-用例执行列表-antd
 */
export const caseSetOtherTurnoff = (params: any = {}): Response<any> => post(`${baseUrl}/conf/caseSet/other/turnoff/${params?.taskId}`, params);


/**
 * 任务模块-用例设计列表
 */
export const getTaskCaseDesignList = `${baseUrl}/task/case/list`;

/**
 * 任务模块-模板开发列表
 */
export const getTaskTemplateDevList = `${baseUrl}/task/entity/list`;

/**
 * 任务模块-用例执行列表
 */
export const getTaskCaseTestingList = `${baseUrl}/task/case/run/latest`;

/**
 * 任务模块-用例执行列表-antd
 */
export const getTaskCaseTestingAntdList = (params: any = {}): Response<any> => post(`${baseUrl}/task/case/run/latest`, params);

/**
 * 任务模块-用例执行
 */
export const taskCaseRun = `${baseUrl}/run`;

/**
 * 任务模块-用例执行-antd
 */
export const taskCaseRunAntd =  (params: any = {}): Response<any> => post(`${baseUrl}/run`, params);


/**
 * 任务模块-用例执行-分析用例失败原因-antd
 */
export const taskCaseEditFailResult =  (params: any = {}): Response<any> => post(`${baseUrl}/task/case/run/edit`, params);

/**
 * 任务模块-用例报告树列表
 */
// export const getTestReportTreeList= (taskId: number, caseId: number) => `${baseUrl}/task/case/run/` + taskId +  '/' + caseId;
export const getTestReportTreeList = (params: any = {}): Response<any> => get(`${baseUrl}/task/case/run/${params?.taskId}/${params?.caseId}`, params);
/**
 * 任务模块-用例报告详情
 */
export const getTestReportDetail = (params: any = {}): Response<any> => get(`${baseUrl}/task/case/run/log/${params?.runLogId}`);


/**
 * 任务模块-用例报告详情-步骤
 */
export const getTestReportStepsDetail = (params: any = {}): Response<any> => get(`${baseUrl}/task/case/run/log/step/${params?.runLogId}`);


/**
 * 执行结果-请求参数-Json
 */
export const getResultReqJsonDetail = (params: any = {}): Response<any> => get(`${baseUrl}/log/detail/req/byte/${params?.runLogId}`);



/**
 * 执行结果-模板参数-Json
 */
export const getReportTmplCodeDetail = (params: any = {}): Response<any> => get(`${baseUrl}/log/detail/teml/script/${params?.runLogId}`);


/**
 * 执行结果-响应参数-python
 */
export const getResultRespJsonDetail = (params: any = {}): Response<any> => get(`${baseUrl}/log/detail/resp/byte/${params?.runLogId}`);



/**
 * 执行结果-模板详情-获取模版下所有片段
 * @param params
 */
export const getReportCaseDataTmplAllSection = (params: any = {}): Response<any> => get(`${baseUrl}/log/detail/teml/param/${params?.runLogId}`);




/**
 * 任务模块-报告-查询前后置
 */
export const getLogActionList = `${baseUrl}/log/detail/action`;

/**
 * 任务模块-报告-查询前后置-React
 */
export const getLogActionListReact = (params: any = {}): Response<any> => post(`${baseUrl}/log/detail/action`, params);


/**
 * 任务模块-报告-查询前过滤与断言
 */
export const getLogAssertList = `${baseUrl}/log/detail/assert`;
/**
 * 任务模块-报告-查询前过滤与断言-React
 */
export const getLogAssertListReact = (params: any = {}): Response<any> => post(`${baseUrl}/log/detail/assert`, params);

/**
 * 任务模块-报告-查询覆盖率-React
 */
export const getLogCoverageListReact = (params: any = {}): Response<any> => get(`${baseUrl}/log/detail/coverage/${params?.runLogId}`);


/**
 * 任务模块-新增模板
 */
export const attachTestEntity = `${baseUrl}/task/entity/attach`;

/**
 * 任务模块-新增模板
 */
export const unAttachTestEntity = (taskId: any) => `${baseUrl}/task/entity/unAttach/${taskId}`;




/**
 * 执行结果-模板详情-amis
 */
export const getReportTmplDetail= (runLogId: any) => `${baseUrl}/log/detail/web/${runLogId}`;






/**
 * 模板模块-模板详情-获取模版下所有片段
 * @param params
 */
export const getReportTmplAllSection = (params: any = {}): Response<any> =>
  get(`${baseUrl}/log/detail/teml/content/${params?.runLogId}`);



/**
 * 任务模块-模板开发-复用
 */
export const queryAllTmplList = `${baseUrl}/entity/list`;







// 特征组Sql详情
export const getGroupVersionSql = `/featurestoreopr/featurestore/featureGroup/groupLogicVersion`;

// 分类树节点列表接口
export const childNodes = (params: any): Response<ListFeatureItem> =>
  get(`/htestauto/get/childNodes`, params);
