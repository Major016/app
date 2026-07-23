import {Response} from "@/interface";
import {get, post, put} from "@/utils/request";
import caseTable from "@/pages/case/components/caseTable";

const baseUrl = '/htestauto';

/**
 * 资产-用例列表-用例查询
 * @returns
 * @param params
 */
export const getCaseList = (params: any): Response<any> =>
  post(`${baseUrl}/case/list`, params);

/**
 * 用例模块-用例详情
 * @returns
 * @param caseId
 */
export const getCaseDetail = (caseId: number) => `${baseUrl}/case/get/${caseId}`;



/**
 * 执行结果-用例基本信息
 * @returns
 * @param runLogId
 */
export const getResultCaseDetailByRunLogId = (runLogId: number) => `${baseUrl}/log/detail/case/${runLogId}`;


/**
 * 执行结果-接口信息-基本信息
 * @returns
 * @param runLogId
 */
export const getResultApiDetail = (runLogId: number) => `${baseUrl}/log/detail/api/${runLogId}`;

/**
 * 执行结果-接口信息-执行入口信息
 * @returns
 * @param runLogId
 */
export const getResultApiEntryDetail = (runLogId: number) => `${baseUrl}/log/detail/entry/${runLogId}`;


/**
 * 用例模块-用例详情-基本信息-编辑
 * @returns
 * @param params
 */
export const updateCaseDetail = `${baseUrl}/case/edit`

/**
 * 复制流程子用例，单用例
 */
export const subCaseCopy = `${baseUrl}/case/sub/copy`

/**
 * 用例模块-子用例列表
 */
export const getSubCaseList = `${baseUrl}/case/sub/list`;

/**
 * 用例模块-子用例拖拽排序
 */
export const subCaseListSort = `${baseUrl}/case/sub/sort`;

/**
 * 用例模块-获取执行入口
 */
export const getListAllEntry = (params: any = {}): Response<any> => get(`${baseUrl}/entry/all`, params);

/**
 * 用例模块-测试对象列表
 */
export const getListEntity = (params: any = {}): Response<any> =>
  post(`${baseUrl}/case/entity/list`, params);

/**
 * 用例模块-测试对象Amis
 */
export const searchListEntity = `${baseUrl}/case/entity/list`;

/**
 * 用例模块-获取单用例或者流程子用例列表
 */
export const getSingleOrSubCaseList = `${baseUrl}/case/list/search`;


/**
 * 用例模块-测试对象列表
 */
export const addSubCase = (params: any = {}): Response<any> =>
  post(`${baseUrl}/case/sub/add/${params?.id}`, params);


/**
 * 用例模块-删除子用例
 */
export const batchDeleteSubCase= (caseId: number) => `${baseUrl}/case/sub/delete/${caseId}`;

/**
 * 用例模块-查詢用例数据
 */
// export const getCaseDataById = (caseId: number): Response<any> => get(`${baseUrl}/case/get/data/36`);
export const getCaseDataById = (caseId: number): Response<any> => get(`${baseUrl}/case/data/${caseId}`);


/**
 * 用例模块-查詢用例数据
 */
// export const getCaseDataById = (caseId: number): Response<any> => get(`${baseUrl}/case/get/data/36`);
export const getResultReqDataByRunLogId = (runLogId: number): Response<any> => get(`${baseUrl}/log/detail/api/req/${runLogId}`);


/**
 * 用例模块-查詢用例响应数据
 */
export const getCaseRespDataById = (caseId: number): Response<any> => get(`${baseUrl}/case/data/resp/${caseId}`);



/**
 * 执行结果-请求数据
 */
export const getResultReqByRunLogId = (runLogId: number): Response<any> => get(`${baseUrl}/log/detail/req/${runLogId}`);


/**
 * 执行结果-接口信息-查詢用例响应数据
 */
export const getResultRespDataByRunLogId = (runLogId: number): Response<any> => get(`${baseUrl}/log/detail/api/resp/${runLogId}`);



/**
 * 用例模块-编辑用例数据值
 */
export const setCaseDataById = (params: any = {}): Response<any> => post(`${baseUrl}/case/data/set`, params);


/**
 * 用例模块-设置参数值-批量操作。例如：清空参数值、设置为null
 */
export const batchSetParamKeyValue = (params: any = {}): Response<any> => post(`${baseUrl}/case/data/set/v2`, params);


/**
 * 用例模块-设置参数值-批量操作。例如：清空参数值、设置为null
 */
export const batchSetParamKeyDefaultValue = (params: any = {}): Response<any> => post(`${baseUrl}/case/data/default`, params);


/**
 * 用例模块-用例数据-保存
 */
export const saveCaseDataById = (caseId: number): Response<any> => post(`${baseUrl}/case/save/data/${caseId}`);

/**
 * 用例模块-用例数据-右键弹窗-获取function数据
 */
export const getFunList = (params: any = {}): Response<any> => post(`${baseUrl}/conf/function/module/list`, params);



/**
 * 用例模块-用例数据-右键弹窗-获取Variable数据
 */
export const getVarList = (params: any = {}): Response<any> => post(`${baseUrl}/conf/variable/list`, params);



/**
 * 用例模块-用例数据-右键弹窗-获取数据源数据
 */
export const getDatasourceList = (params: any = {}): Response<any> => post(`${baseUrl}/conf/datasource/list`, params);



/**
 * 用例模块-用例数据-右键弹窗-获取数据源数据
 */
export const getTransferList = (params: any = {}): Response<any> => post(`${baseUrl}/case/pass-value/list`, params);


/**
 * 用例模块-用例数据-右键弹窗-获取前置动作
 */
export const getPreActionList = (params: any = {}): Response<any> => get(`${baseUrl}/case/pre-action/${params?.caseId}`);



/**
 * 用例模块-用例数据-右键弹窗-获取请求参数
 */
export const getConfReqDataList = (params: any = {}): Response<any> => get(`${baseUrl}/case/data/req/${params?.caseId}`);


/**
 * 用例模块-用例数据-右键弹窗-获取应答参数
 */
export const getConfRespDataList = (params: any = {}): Response<any> => get(`${baseUrl}/case/data/resp/${params?.caseId}`);


/**
 * 用例模块-获取前后置动作
 */
export const getCaseDataActionList = `${baseUrl}/case/action/list`;


/**
 * 用例模块-获取前后置动作-React
 */
export const getCaseDataActionListReact  = (params: any = {}): Response<any> => post(`${baseUrl}/case/action/list`, params);

/**
 * 用例模块-前后置动作排序
 */
export const setCaseDataActionSort = `${baseUrl}/case/action/sort`;

/**
 * 用例模块-前后置动作排序-react
 */
export const setCaseDataActionSortReact = (params: any = {}): Response<any> => post(`${baseUrl}/case/action/sort`, params);

/**
 * 用例模块-删除前后置动作
 */
export const batchDeleteCaseDataAction= (id: number) => `${baseUrl}/case/action/${id}`;

/**
 * 用例模块-删除前后置动作-React
 */
export const deleteCaseDataActionReact  = (id: any): Response<any> => post(`${baseUrl}/case/action/${id}`);

/**
 * 用例模块-获取过滤与断言
 */
export const getCaseDataAssertList = `${baseUrl}/case/assert/list`;

/**
 * 用例模块-获取过滤与断言-react
 */
export const getCaseDataAssertListReact = (params: any = {}): Response<any> => post(`${baseUrl}/case/assert/list`, params);


/**
 * 用例模块-删除前后置动作
 */
export const batchDeleteCaseDataAssert= (id: number) => `${baseUrl}/case/assert/${id}`;


/**
 * 用例模块-删除前后置动作-react
 */
export const deleteCaseDataAssertReact = (id: any): Response<any> => post(`${baseUrl}/case/assert/${id}`);


/**
 * 用例模块-传值与检查点排序
 */
export const setCaseDataAssertSort = `${baseUrl}/case/assert/sort`;


/**
 * 用例模块-传值与检查点排序-react
 */
export const setCaseDataAssertSortReact = (params: any = {}): Response<any> => post(`${baseUrl}/case/assert/sort`, params);

// /**
//  * 用例模块-前后置动作-数据源查询
//  */
// export const getDataSourceAllList = `${baseUrl}/conf/datasource/all`;
/**
 * 用例模块-前后置动作-数据源查询
 */
export const getDataSourceAllList = (params: any = {}): Response<any> => post(`${baseUrl}/conf/datasource/all`, params);

// export const getConfRespDataList = (params: any = {}): Response<any> => get(`${baseUrl}/case/data/resp/${params?.caseId}`);

/**
 * 用例模块-新增传值
 */
export const addCasePassValue = (params: any = {}): Response<any> => post(`${baseUrl}/case/pass-value`, params);


/**
 * 用例模块-更新传值
 */
export const updateCasePassValue = (params: any = {}): Response<any> => put(`${baseUrl}/case/pass-value/${params?.id}`, params);

/**
 * 用例模块-新增检查点
 */
export const addCaseAssertValue = (params: any = {}): Response<any> => post(`${baseUrl}/case/assert`, params);

/**
 * 用例模块-更新检查点
 */
export const updateCaseAssertValue = (params: any = {}): Response<any> => put(`${baseUrl}/case/assert/${params?.id}`, params);

/**
 * 用例模块-新增前后置-sql校验
 */
export const parseSql = (params: any = {}): Response<any> => post(`${baseUrl}/parse/sql`, params);



/**
 * 用例模块-新增前后置
 */
export const addCaseAction = (params: any = {}): Response<any> => post(`${baseUrl}/case/action/add`, params);


/**
 * 用例模块-新增前后置
 */
export const updateCaseAction = (params: any = {}): Response<any> => put(`${baseUrl}/case/action/${params?.id}`, params);

/**
 * 用例模块-新增前后置
 */
export const setClearParamValue = (params: any = {}): Response<any> => post(`${baseUrl}/case/data/clean`, params);



/**
 * 用例模块-设置参数值-批量维护输入值：JSON
 */
export const batchSetParamValue = (params: any = {}): Response<any> => post(`${baseUrl}/case/data/import`, params);



/**
 * 用例模块-新增items
 */
export const setReqItem = (params: any = {}): Response<any> => post(`${baseUrl}/case/data/items/set`, params);


/**
 * 批量编辑用例状态
 */
export const batchEditCaseStatus = `${baseUrl}/case/batch/edit`;

/**
 * 用例模块-用例调试
 */
export const debugTestCase = (params: any = {}): Response<any> => post(`${baseUrl}/debug`, params);


/**
 * 用例模块-用例调试
 */
export const debugTestCaseRunLog = (params: any = {}): Response<any> => get(`${baseUrl}/task/case/run/get/debug`, params);

/**
 * 用例模块-找出所有执行机
 */
export const listAllTestAgent = (params: any = {}): Response<any> => get(`${baseUrl}/agent/list/debug`);


/**
 * 用例模块-用例数据-右键弹窗-获取前置动作
 */
export const getObtainRelatedCase = (params: any = {}): Response<any> => post(`${baseUrl}/related/case/obtain`, params);

/**
 * 用例模块-用例数据-批量维护输入值
 */
export const caseDataBatchEdit = (params: any = {}): Response<any> => post(`${baseUrl}/case/data/batch/edit`, params);
