/* eslint-disable no-template-curly-in-string */
/*
 * @Description: 任务中心-TYPE
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-11-17 10:00:00
 */

// 任务类型
export type TASK_CENTER_TYPE_KEY = 'REQUIREMENT_ANALYSIS' | 'COVERAGE_STATISTICS' | 'EXAMPLE_CREATION' | 'KNOWLEDGE_QA';

// 处理方式
export type TASK_CENTER_PROCESS_METHOD_KEY = 'BATCH' | 'IMMEDIATE' | 'SCHEDULED';

// 处理状态
export type TASK_CENTER_STATUS_KEY = 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED';

// 任务列表项接口
export interface TaskCenterItem {
  id: number;
  title: string;
  type: TASK_CENTER_TYPE_KEY;
  processMethod: TASK_CENTER_PROCESS_METHOD_KEY;
  status: TASK_CENTER_STATUS_KEY;
  product: string;
  reqSubmitter: string;
  reqId: string;
  creator: string;
  createTime: string;
  completeTime?: string;
  duration?: string;
}

// 查询参数接口
export interface TaskCenterQueryParams {
  title?: string;
  typeList?: TASK_CENTER_TYPE_KEY[];
  processMethodList?: TASK_CENTER_PROCESS_METHOD_KEY[];
  statusList?: TASK_CENTER_STATUS_KEY[];
  product?: string;
  reqSubmitter?: string;
  reqId?: string;
  creator?: string;
  pageNum?: number;
  pageSize?: number;
}

