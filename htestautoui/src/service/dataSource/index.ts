import { Response } from '@/interface';
import { ListFeatureItem } from '@/interface/task/OfflineFeature';
import { get, post, put } from '@/utils/request';

const baseUrl = '/featurestoreopr/featurestore';
/**
 * 数据源列表
 * @param payload
 * @returns
 */
export const getListSourceInfo = (params: any): Response<any> =>
  post(`${baseUrl}/sourceInfo/listSourceInfo`, params);

/**
 * 用户列表
 * @param payload
 * @returns
 */
export const getListOrgUsers = (params: any = {}): Response<any> =>
  post(`/featurestoreopr/orgInfo/listOrgUsers`, params);

/**
 * 组织列表
 * @param payload
 * @returns
 */
export const getListOrg = (params: any = {}): Response<any> =>
  post(`/featurestoreopr/orgInfo/list`, params);

/**
 * 收藏
 * @param payload
 * @returns
 */
export const setModifyMyFavorite = (params: any): Response<any> =>
  post(`${baseUrl}/favorite/modifyMyFavorite`, params);

//

/**
 * 操作
 * @param payload
 * @returns
 */
export const setModifySourceState = (params: any): Response<any> =>
  post(`${baseUrl}/sourceInfo/modifySourceState`, params);

/**
 * 数仓项目列表查询
 * @param payload
 * @returns
 */
export const getListDataProject = (params?: any): Response<any> =>
  get(`${baseUrl}/dataWarehouse/listDataProject`, params);

/**
 * 数仓表列表查询
 * @param payload
 * @returns
 */
export const getListDataTables = (params: any): Response<any> =>
  post(`${baseUrl}/dataWarehouse/listDataTables`, params);

/**
 * 离线数据表校验接口
 * @param payload
 * @returns
 */
export const checkAvailable = (params: any): Response<any> =>
  post(
    `/featurestoreopr/featurestore/dataWarehouse/table/available/check`,
    params,
  );
// 校验名字是否重复
export const checkIsSameName = (params: any): Response<any> =>
  post(`/featurestoreopr/featurestore/dataWarehouse/table/repeatCheck`, params);

/**
 * 数仓项目列表查询
 * @param payload
 * @returns
 */
export const getTableInfo = (params: any): Response<any> =>
  post(`${baseUrl}/dataWarehouse/getTableInfo`, params);

export const listTablePartition = `/featurestoreopr/featurestore/dataWarehouse/listTablePartition`;

/**
 * 离线数据表校验接口
 * @param payload
 * @returns
 */
export const saveSourceInfo = (params: any): Response<any> =>
  post(`/featurestoreopr/featurestore/sourceInfo/saveSourceInfo`, params);

/**
 * 详情
 * @param payload
 * @returns
 */
export const sourceInfoDetail = (params: any): Response<any> =>
  get(`/featurestoreopr/featurestore/sourceInfo/sourceInfoDetail`, params);

/**
 * 详情
 * @param payload
 * @returns
 */
export const modifySourceInfo = (params: any): Response<any> =>
  post(`/featurestoreopr/featurestore/sourceInfo/modifySourceInfo`, params);

/**
 * 详情
 * @param payload
 * @returns
 */
export const processUrl = (params: any): Response<any> =>
  get(`/featurestoreopr/featurestore/processInfo/processUrl`, params);

/**
 * 新增 强实时数据 - 产品名称
 * @param payload
 * @returns
 */
export const getList = (params: any): Response<any> =>
  get(`/featurestoreopr/featurestore/creditInfo/list`, params);

/**
 * 新增 强实时数据 - 数据模型
 * @param payload
 * @returns
 */
export const getCreditTableList = (params: any): Response<any> =>
  get(`/featurestoreopr/featurestore/creditinfo/creditTableList`, params);
/**
 * api配置列表
 * @param payload
 * @returns
 */
export const apiUrlList = (): Response<any> =>
  get(`${baseUrl}/api/config/online/list`);

// 节点信息查询
export const listTaskNode = (params: any): Response<any> =>
  post(
    `/featurestoreopr/featurestore/dataWarehouse/compute/listTaskNode`,
    params,
  );

export const apiUrlDetail = (params: any): Response<any> =>
  get(`${baseUrl}/api/config/detail?apiCode=${params}`);
export const apiParams = (params: any): Response<any> =>
  post(`${baseUrl}/sourceInfo/newestSource/apiParams`, params);

export const apiParamConfig = (params: any): Response<any> =>
  put(`${baseUrl}/sourceInfo/newestSource/paramConfig`, params);

// 数据源重复校验
export const sourceCodeExist = (params: any): Response<any> =>
  get(`${baseUrl}/sourceInfo/sourceCode/exist?sourceCode=${params}`);

export const getExist = (params: any): Response<any> =>
  get(`${baseUrl}/sourceInfo/sourceCode/exist`, params);

export const getExistName = (params: any): Response<any> =>
  get(`${baseUrl}/sourceInfo/sourceName/exist`, params);

export const getOnlineInnerVariable = (): Response<any> =>
  get(`${baseUrl}/innerVariable/online/config/list`);

export const getModelFields = (params: any): Response<any> =>
  post(`${baseUrl}/sourceInfo/newestSource/model/fields`, params);

// 产品
export const getCreditList = (): Response<any> =>
  get('/featurestoreopr/featurestore/creditInfo/list');

export const getCreditTableLists = (params: any): Response<any> =>
  get('/featurestoreopr/featurestore/creditInfo/creditTableList', params);

export const saveQueryCreditSource = (params: any): Response<any> =>
  post('/featurestoreopr/featurestore/sourceInfo/queryCreditSource', params);

export const getCreditApi = (params: any): Response<any> =>
  get('/featurestoreopr/featurestore/appCenter/getCreditApi', params);
/**
 * 数据源应用名称
 * @param payload
 * @returns
 */
export const getAppList = (): Response<any> =>
  get(`${baseUrl}/appCenter/listAppInfo`);

/**
 * 数据源应用api列表
 * @param payload
 * @returns
 */
export const getApiList = (params: any): Response<any> =>
  get(`${baseUrl}/appCenter/listApiByName`, params);

/**
 * 注册api校验
 * @param payload
 * @returns
 */
export const setExist = (params: any): Response<any> =>
  post(`${baseUrl}/sourceInfo/api/config/exist`, params);

/**
 * 新增api配置
 * @param payload
 * @returns
 */
export const setNewestSource = (params: any): Response<any> =>
  post(`${baseUrl}/sourceInfo/newestSource`, params);
/**
 * 更新pi配置
 * @param payload
 * @returns
 */
export const setApiParams = (params: any): Response<any> =>
  put(`${baseUrl}/sourceInfo/newestSource/apiParams`, params);

export const groovyCheck = (params: any): Response<any> =>
  post(`${baseUrl}/groovy/grammar/check`, params);

/**
 * 新增api获取详情
 * @param payload
 * @returns
 */
export const getApiDetail = (params: any): Response<any> =>
  get(`${baseUrl}/appCenter/getApiDetail`, params);
export const getNewestSourceDetail = (params: any): Response<any> =>
  get(`${baseUrl}/sourceInfo/newestSource/detail`, params);

// 强实时数据源在线测试接口
export const hardTimeSourceTest = (params: any): Response<any> =>
  post(`${baseUrl}/sourceInfo/newestSource/test`, params);

// 强实时数据源在线测试接口
export const variableTest = (params: any): Response<any> =>
  post(`${baseUrl}/innerVariable/config/test`, params);

export const creditProjectInfo = (params: any): Response<any> =>
  get(`${baseUrl}/sourceInfo/creditProjectInfo`, params);

// 分类树权限列表接口
export const getAuthTrees = (orgId: string): Response<ListFeatureItem> =>
  get(`/featurestoreopr/featurestore/classify/tree/byOrgId?orgId=${orgId}`);
