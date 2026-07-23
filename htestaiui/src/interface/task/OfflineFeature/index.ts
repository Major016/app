/*
 * @Description:
 * @Author: yangjia
 */

import { PageQuery } from '@/interface/global';

export type EnumInfo = Array<{
  enumVal: string;
  enumDesc: string;
  code: string;
  desc: string;
}>;

// 表格列表数据接口
export interface OfflineFeatureListItem {
  columnDesc: string;
  columnInfoList: never[];
  editColumnType: boolean;
  featureCode: string; // 特征code
  featureName: string; // 特征名称
  featureState: any; // 特征状态
  featureStatus: string; // 特征状态
  featureType: any; // 特征类型
  groupCode: string; // 特征组code
  groupName: string; // 特征组名称
  groupState: any; // 特征组状态
  groupType: any; // 特征类型
  registerType: any; // 注册类型
  id: number | string; // ID
  domainCode?: string; // 主题域
  domainColumn?: string; // 主题字段
  featureOwner?: string; // 负责人
  groupOwner?: string; // 负责人
  featureOwnerId?: string; // 负责人id
  groupOrg?: string; // 负责组
  processing?: string; // 是否审核中
  processNo?: string; // 工单号
  serviceKey?: string; // 线上特征
  eatureKeyCount?: string | number; // 特征数量
  seviceKeyCount?: string | number; // 线上特征数
  favorite?: boolean; // 是否收藏
  createdAt?: string | number; // 创建日期
  createdBy?: string; // 更新人
  updatedAt?: string | number; // 更新日期
  sourceName?: string;
  sourceCode?: string;
  sourceState: string;
  modelFeatureType?: string; // 模型特征类型
  hasOnlineFeature?: boolean;
  searchWord: string; // 搜索关键字
  enumInfo?: EnumInfo; // 枚举
  featureEnums?: EnumInfo; // 枚举
  columnName: string; // 字段名
  columnType: string; // 字段类型
  ignored: boolean; // 是否忽略
  relateFeatureCode: string; // 关联特征code
  relateFeatureDesc: string; // 关联特征描述
  tableColumns: OfflineFeatureListItem[];
  exceptionDesc: string; // 异常特征错误描述
  simpleKey: string;
  nodeCodeList: any;
  approvalStatus: string;
  onlineStatus: string;
  featureColumnName: string;
}

// 离线特征列表接口返回
export interface OfflineFeatureListResult<T> {
  code?: number;
  data: T[];
  list: T[];
  success?: boolean;
  total: number;
  totalRecords?: number;
}

export interface TableColumns {
  columnName: string; // 字段名
  columnType: string; // 字段类型
  ignored: boolean; // 是否忽略
  relateFeatureCode: string; // 关联特征code
  relateFeatureDesc: string; // 关联特征描述
}

// 离线特征-添加弹窗-列表
export interface ListFeatureItem {
  unregisteredCount: number; // 未注册特征数
  tableColumns: TableColumns[];
  columnInfoList: TableColumns[];
}

export interface SelectedRowAndKey {
  selectedRowKeys: React.Key[];
  selectedRows: OfflineFeatureListItem[];
}
// 请求参数接口
export type OfflineFeatureSearchOptional = Partial<OfflineFeatureListItem> &
  PageQuery;

// 请求列表函数返回值接口
export type OfflineFeatureListData =
  OfflineFeatureListResult<OfflineFeatureListItem>;
