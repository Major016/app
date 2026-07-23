/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-Type
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-05 10:30:07
 */

export type PositionType = 'left' | 'right';

export interface AddCaseModalProps {
  open: boolean;
  setOpen: (open: boolean) => void;
  caseId: number
}

export interface AddCaseDataPreModalProps {
  preOpen: boolean;
  setPreOpen: (open: boolean) => void;
  caseId: number
}

export interface AddCaseDataAfterModalProps {
  afterOpen: boolean;
  setAfterOpen: (open: boolean) => void;
  caseId: number
}

export interface IInnerVariable {
  variableName: string;
  variableDesc: string;
  dataType: string;
}
export interface DataType {
  key?: React.ReactNode;
  level?: number;
  // 该行是否可编辑
  isStatic?: boolean;
  paramsConfig?: Array<{
    field: string;
    isStatic: boolean;
    visible: boolean;
    defaultValue?: any;
  }>;
  // 父参数code
  parentParamCode?: string | null;
  // 参数code
  paramCode: string | null;
  // 参数名称
  paramName: string | null;
  // 参数的数据类型
  paramDataType: string | null;
  // 参数描述
  paramDesc?: string | null;
  // 参数示例值
  paramValueDemo?: string | null;
  // 是否必填项
  requestRequired?: boolean;
  // 参数值操作类型
  valueOperateType?: string | null;
  // 请求参数赋值类型
  assignValueType?: string | null;
  // 赋值表达式
  assignValueExp?: string | null;
  // 取数是否选中
  obtainValue?: boolean;
  // 响应参数取值类型，映射关系：内置变量不传；强实时数据源，ROOT没有取值表达式的传SELECTED，根节点下其它字段有取值表达式时传EXPRESSION
  obtainValueType?: string | null;
  // 取值表达式
  obtainValueExp?: string | null;
  // 当字段为array或object时，该数据对象的子字段或item对象结构
  children?: DataType[];
  // 数据类型的下拉选项
  dataTypeOpts?: Array<{
    label: string;
    value: string;
  }>;
  // 数据的层级
  depth: number;
}


export interface IFieldTable {
  ref: any;
  datasource: DataType[];
  showColumns?: Array<{
    key: string;
    isStatic: boolean;
    required?: boolean;
    width?: number;
  }>;
  level?: number;
  maxDepth?: number; // 最大层级
  bizType: string;
  isStatic?: boolean;
  hiddenDeleteBtn?: boolean;
  assignTypeOpts?: Array<{
    label: string;
    value: string;
  }>;
  dataTypeOpts?: Array<{
    label: string;
    value: string;
  }>;
  // 报文类型--REQUEST 或 RESPONSE
  paramClassify: string;
  // 接口ID
  apiId: string;
  innerVariableList?: IInnerVariable[];
  // 是否自动填充赋值从示例值
  autoFillAssignValue?: boolean;
  onTableChange?: (datasource: DataType[]) => void;
  onFieldTableChange?: (datasource: DataType[]) => void;
  onSelectObtains?: (selectList: DataType, datasource?: any) => void;
}


export interface InputValueTableDataType {
  key: string;
  name: string;
  age: number;
  address: string;
  functionName: string;
}

export type CONF_FUN_TYPE_KEY = 1
export type CONF_VAR_NATURE_KEY = 0 | 1
export type CONF_DATABASE_TYPE_KEY = 1
export type CASE_TESTING_RUN_STATUS = 1 | 2 | 3 | 4 | 5
export type CASE_TESTING_RUN_ENV = 'SIT' | 'DEV'
export type CASE_TESTING_CASE_TYPE = 1 | 2

export interface PreActionDataType {
  key: React.ReactNode;
  name: string;
  age: number;
  address: string;
  children?: DataType[];
}

export interface TreeNode {
  parentKey?: string;
  paramSeq?: any;
  type?: string;
  children?: TreeNode[];
  [key: string]: any; // Other properties that may exist in TreeNode
}
