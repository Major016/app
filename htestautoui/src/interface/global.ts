export interface PageQuery {
  pageSize: number;
  current?: number;
  currentPage?: number;
  pageNum?: number;
}

export const TrueOrFalse = {
  False: false,
  True: true,
};

export interface ListPageResult<T> {
  riskSceneKey: string;
  data: T[];
  totalRecords: number;
  success: boolean;
}

export interface OptionItem<T = string> {
  label: string;
  value: T;
  disabled?: boolean;
}

export interface Employees {
  commonName: string;
  employeeNo: string;
  name: string;
  orgId: string;
  orgPathId: string;
  orgPathLabel: string;
  userId: string;
  username: string;
}
export interface ResponseType<T = any> {
  status: number;
  message: string;
  code: number;
  data: T;
  header: Record<string, any>;
}

export type Response<T> = Promise<ResponseType<T>>;

export interface CUInfo {
  createdBy: string;
  updatedBy: string;
  createdAt: string;
  updatedAt: string;
  createdAtRange?: string[];
  createdAtStart?: string;
  createdAtEnd?: string;
  updatedAtRange?: string[];
  updatedAtStart?: string;
  updatedAtEnd?: string;
  createdBys: string[];
}

export interface TimeQuery {
  startTime: string;
  endTime: string;
  dateTimeRange: string[];
}

export type QueryOptional<T> = Partial<T & PageQuery & CUInfo & TimeQuery>;

export enum OperatorType {
  'EQUALS' = 'EQUALS',
  'NOT_EQUALS' = 'NOT_EQUALS',
  'BETWEEN' = 'BETWEEN',
  'NOT_BETWEEN' = 'NOT_BETWEEN',
  'LESS' = 'LESS',
  'LESS_OR_EQUALS' = 'LESS_OR_EQUALS',
  'GREATER' = 'GREATER',
  'GREATER_OR_EQUALS' = 'GREATER_OR_EQUALS',
  'IN' = 'IN',
  'NOT_IN' = 'NOT_IN',
  'TOP_N_CHAR_MATCH' = 'TOP_N_CHAR_MATCH',
}

export enum ParamType {
  number = 'number',
  string = 'string',
}

export enum OrderTrackingStatus {
  INIT = 'INIT',
  RUNNING = 'RUNNING',
  PAUSED = 'PAUSED',
  AUDIT_SUCC = 'AUDIT_SUCC',
  ERROR = 'ERROR',
  SUCCESS = 'SUCCESS',
  INTERCEPTED = 'INTERCEPTED',
}

export enum OrderInterceptStatus {
  ADD = '新增',
  UPDATE = '修改',
  DELETE = '删除',
  OPEN = '开',
  CLOSE = '关',
  MANUAL_PASS_INTERCEPT_ORDER = '手动通过',
  RETRY_INTERCEPT_ORDER = '重跑',
  SYSTEM_INTERCEPT = '系统拦截',
}

export interface CustomFormItemProps<T = any> {
  value?: T;
  onChange?: (value: T) => void;
}

export interface PageResp {
  pageNum?: number;

  pageSize?: number;
}

/**
 * 同步特征平台统一分页查询返回值
 */
export interface SyncFeatureStoreRespType<T> extends PageResp {
  list?: T;

  nextPage?: number;

  pageNum?: number;

  pageSize?: number;

  total?: number;
}
