/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务模块-基本信息
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-01 12:39:07
 */
import '../../testReport/index.less'
import '../../../../../case/components/testCase';
import {formatRes, splicingCaseNumber} from '@/pages/task/utils';
import {  TASK_CASE_PRIORITY_OBJ} from "@/pages/task/constant";
import {DATE_FORMAT_S} from "@/common";
import {
  CASE_ENTITY_TYPE_OBJ,
  CASE_ENV_STYLE_OBJ,
  CASE_NATURE_OBJ,
  CASE_PURPOSE_OBJ,
  CASE_STATUS_STYLE_OBJ,
  CASE_TYPE_OBJ,
} from "@/pages/case/constant";
import {
  getResultCaseDetailByRunLogId,
} from "@/service";

export const CaseInfo = (runLogId: any) => {
  return {
    type: 'page',
    id: 'task_report_case_detail_page',
    className: 'report-detail-page',
    data: {
      isLoad: true,
    },
    initApi: {
      method: 'get',
      url: getResultCaseDetailByRunLogId(runLogId),
      data: {},
      tdata: {
        isLoad: '${isLoad}',
      },
      requestAdaptor(payload: any) {
        payload?.tdata?.isLoad;
        return payload;
      },
      adaptor: async (payload: any, res: any, apis: any) => {
        apis?.tdata?.isLoad
        const {owner, scopeId, scopeName, entryId, entryName, entityType, id, type} = payload;
        return formatRes(
          {
            userName: {
              owner: owner, // 用作页面回显
              userName: owner, // 负责人名称 用于快速编辑回显
            },
            scopeNames: {
              scopeId: scopeId,
              scopeName: scopeName
            },
            entryNames: {
              entryId: entryId,
              entryName: entryName
            },
            caseType: type,
            caseId: splicingCaseNumber(id),
            entityTypes: CASE_ENTITY_TYPE_OBJ[entityType],
            ...payload,
            isLoad: false,
          },
          res,
        );
      },
    },
    body: [
      {
        type: 'form',
        id: 'baseDetailForm',
        wrapWithPanel: false,
        className: 'task-static-form',
        mode: 'horizontal',
        labelWidth: 130,
        body: [
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '用例编号',
                name: 'caseId'
                // tpl: splicingCaseNumber('${id}'),
              },
              {
                type: 'static-mapping',
                label: '用例状态',
                name: 'status',
                map: CASE_STATUS_STYLE_OBJ,
                itemSchema: {
                  type: 'tag',
                  label: '${label}',
                  color: '${color}'
                }
              }
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '用例名称',
                name: 'name',
                className: 'formItemTextInitStyle',
              },
              {
                type: 'static-map',
                label: '用例类型',
                name: 'type',
                map: CASE_TYPE_OBJ,
                visibleOn: '${caseType===3}',
              },
              {
                type: 'static-map',
                label: '用例类型',
                name: 'type',
                map: CASE_TYPE_OBJ,
                visibleOn: '${caseType!==3}',
              }
            ],
          },
          {
            type: 'group',
            visibleOn: '${caseType===3}',
            body: [
              {
                type: 'static-map',
                label: '用例用途',
                name: 'purpose',
                map: CASE_PURPOSE_OBJ,
              },
              {
                type: 'static-map',
                label: '用例性质',
                name: 'nature',
                map: CASE_NATURE_OBJ,
              }
            ]
          },
          {
            type: 'group',
            visibleOn: '${caseType!==3}',
            body: [
              {
                type: 'static-map',
                label: '用例用途',
                name: 'purpose',
                map: CASE_PURPOSE_OBJ,
              },
              {
                type: 'static-map',
                label: '用例性质',
                name: 'nature',
                map: CASE_NATURE_OBJ,
              },
            ],
          },
          {
            type: 'group',
            visibleOn: '${caseType===3}',
            body: [
              {
                type: 'static-map',
                label: '用例等级',
                name: 'priority',
                map: TASK_CASE_PRIORITY_OBJ,
              },
              {
                type: 'static',
                name: 'scopeNames.scopeName',
                label: '测试模块',
              }
            ]
          },
          {
            type: 'group',
            visibleOn: '${caseType!==3}',
            body: [
              {
                type: 'static-map',
                label: '用例等级',
                name: 'priority',
                map: TASK_CASE_PRIORITY_OBJ,
              },
              {
                type: 'static',
                name: 'scopeNames.scopeName',
                label: '测试模块',
              },
            ],
          },
          {
            type: 'group',
            visibleOn: '${caseType!==2}',
            body: [
              {
                type: 'static-wrapper',
                className: 'staticWrapperName',
                label: '测试对象',
                body: [
                  {
                    type: 'tpl',
                    tpl: '- ',
                    className: 'staticWrapperTpl',
                    visibleOn: '${!entityId}',
                  },
                  {
                    type: 'tag',
                    level: 'link',
                    name: 'entityApp',
                    className: 'staticWrapperEntityApp',
                    visibleOn: '${entityApp}',
                  },
                  {
                    type: 'tag',
                    level: 'link',
                    name: 'entityTypes',
                    className: 'staticWrapperEntityType',
                    visibleOn: '${entityType}',
                  },
                  {
                    type: 'tag',
                    level: 'link',
                    name: 'entityVersion',
                    className: 'staticWrapperEntityVersion',
                    visibleOn: '${entityType ===1}',
                  },
                  {
                    type: 'tooltip-wrapper',
                    content: '${entityName}',
                    className: 'tooltipWrapperClass',
                    visibleOn: '${entityName}',
                    body: {
                      type: 'tag',
                      level: 'link',
                      name: 'entityName',
                      className: 'staticWrapperEntityName',
                      visibleOn: '${entityName}',
                    },
                  },
                ]
              },
              {
                type: 'static',
                name: 'entryNames.entryName',
                label: '执行入口',
                visibleOn: '${entityId && entityType !== 3}',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                name: 'userName.userName',
                label: '负责人',
              },
              {
                type: 'static',
                label: '负责组',
                name: 'org',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static-mapping',
                label: '环境',
                name: 'env',
                map: CASE_ENV_STYLE_OBJ,
                itemSchema: {
                  type: 'tag',
                  label: '${label}',
                  color: '${color}'
                }
              },
              {
                type: 'static',
                label: '用例描述',
                name: 'description',
                className: 'formItemTextInitStyle',
              }]
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '创建人',
                name: 'createdBy',
              },
              {
                type: 'static-date',
                label: '创建时间',
                name: 'createdAt',
                valueFormat: 'x',
                format: DATE_FORMAT_S,
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '更新人',
                name: 'updatedBy',
              },
              {
                type: 'static-date',
                label: '更新时间',
                name: 'updatedAt',
                valueFormat: 'x',
                format: DATE_FORMAT_S,
              },
            ],
          }
        ],
      },
    ],
  };
};
