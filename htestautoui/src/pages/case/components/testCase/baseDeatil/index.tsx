/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务模块-基本信息
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-01 12:39:07
 */
import '../index.less';
import {message as Message} from 'antd';
import {history} from 'umi';
import {formatRes, splicingCaseNumber} from '@/pages/task/utils';
import {
  TASK_CASE_BROWSER_MODE_ENUM,
  TASK_CASE_BROWSER_MODE_OBJ,
  TASK_CASE_PRIORITY_ENUM,
  TASK_CASE_PRIORITY_OBJ
} from "@/pages/task/constant";
import {DATE_FORMAT_S} from "@/common";
import {
  CASE_ENTITY_TYPE_OBJ,
  CASE_ENV_STYLE_OBJ,
  CASE_NATURE_ENUM,
  CASE_NATURE_OBJ, CASE_PURPOSE_ENUM,
  CASE_PURPOSE_OBJ,
  CASE_STATUS_STYLE_OBJ, CASE_TYPE_EDIT_ENUM, CASE_TYPE_ENUM,
  CASE_TYPE_OBJ, ENTITY_TYPE_API_AMIS, SELECT_OPTIONS
} from "@/pages/case/constant";
import {
  getCaseDetail,
  listEntryAll,
  listOrgUsersPeople,
  listTestScope,
  updateCaseDetail
} from "@/service";
import {reloadComponent} from "@/utils";
import addTestObjDialog from "@/pages/case/components/dialog/addTestObjDialog";
import {quickEditIcon} from "@/components/searchIcon";

export const BaseDetailFn = (caseId: number, setTitleInfo: Function, taskId: any, entityType: any) => {

  const EmployeeJson = (props: any) => ({
    type: 'select',
    name: 'owner',
    label: '负责人',
    placeholder: '请选择负责人',
    clearable: true,
    multiple: true,
    source: {method: 'get', data: {}, url: listOrgUsersPeople},
    labelField: 'userName',
    valueField: 'userId',
    enableDefaultIcon: false,
    searchable: true,
    ...props,
    ...SELECT_OPTIONS,
  });

  const ScopeNameJson = (props: any) => ({
    type: 'select',
    name: 'scopeName',
    label: '测试模块',
    placeholder: '请选择测试模块',
    clearable: true,
    multiple: true,
    // source: {method: 'get', data: {name: props.scopeName}, url: listTestScope},
    labelField: 'name',
    valueField: 'scopeId',
    enableDefaultIcon: false,
    searchable: true,
    autoComplete: {
      url: listTestScope,
      method: 'get',
      data: {
        pageNum: 1,
        pageSize: 20,
        name: '${term}',
      },
      adaptor: (payload: any) => {
        console.log(payload, 'payload')
        return {
          status: 0,
          data: payload || [],
          message: '',
        };
      },
    },
    ...props,
    ...SELECT_OPTIONS,
  });

  const EntryNameJson = (props: any) => ({
    type: 'select',
    name: 'entryName',
    label: '执行入口',
    placeholder: '请选择执行入口',
    clearable: true,
    multiple: true,
    source: {method: 'get', data: {type: '${entityType}'}, url: listEntryAll},
    labelField: 'name',
    valueField: 'id',
    enableDefaultIcon: false,
    searchable: true,
    ...props,
    ...SELECT_OPTIONS,
  });

  const saveImmediately = (props: any) => {
    return {
      api: {
        method: 'post',
        url: updateCaseDetail,
        data: {
          owner: '${userName.userName|default:undefined}',
          id: caseId,
        },
        adaptor(payload: any, res: any, api: any) {
          const {owner, org} = api.data;
          const {code} = res;
          if (code === 10000) {
            Message.success('编辑负责人成功');
            reloadComponent('caseDetail_page');
          }
          return {
            owner,
            // org,
          };
        },
      },
    };
  };

  return {
    type: 'page',
    id: 'caseDetail_page',
    className: 'case-manage-details',
    data: {
      isLoad: true,
    },
    initApi: {
      method: 'get',
      url: getCaseDetail(caseId),
      data: {},
      tdata: {
        isLoad: '${isLoad}',
      },
      requestAdaptor(payload: any) {
        payload?.tdata?.isLoad && setTitleInfo({loading: true});
        return payload;
      },
      adaptor: async (payload: any, res: any, apis: any) => {
        apis?.tdata?.isLoad &&
        setTitleInfo({
          loading: false,
          caseName: payload?.name,
          caseId: payload?.id,
          entityType: payload?.entityType,
          // @ts-ignore
          caseType: CASE_TYPE_OBJ[payload?.type]
        });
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
                quickEdit: {
                  type: 'input-text',
                  label: '用例名称',
                  name: 'name',
                  required: true,
                  maxLength: 120,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateCaseDetail,
                      data: {
                        id: caseId,
                        name: '${name}',
                      },
                      requestAdaptor(payload: any) {
                        setTitleInfo({loading: true});
                        return payload;
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑用例名称成功');
                        }
                        const {name} = apis.data;
                        setTitleInfo({
                          loading: false,
                          caseName: name,
                        });
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
                            name,
                          },
                        };
                      },
                    },
                  },
                },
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
                quickEdit: {
                  type: 'select',
                  label: '用例类型',
                  name: 'type',
                  required: true,
                  maxLength: 100,
                  options: CASE_TYPE_EDIT_ENUM,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateCaseDetail,
                      data: {
                        id: caseId,
                        type: '${type}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        const { data, type } = apis;
                        if (code === 10000) {
                          reloadComponent('caseDetail_page')
                          if (taskId) {
                            history.replace(`/case/detail/${taskId}/${data?.id}/${data.type}/${entityType}?activeTab=1`);
                          } else {
                            history.replace(`/assets/case/detail/${data?.id}/${data.type}/${entityType}?activeTab=1`);
                          }
                        }
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
                            // type,
                          },
                        };
                      },
                    },
                  },
                },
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
                quickEdit: {
                  type: 'select',
                  label: '用例用途',
                  name: 'purpose',
                  required: true,
                  maxLength: 100,
                  options: CASE_PURPOSE_ENUM,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateCaseDetail,
                      data: {
                        id: caseId,
                        purpose: '${purpose}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑用例用途成功');
                        }
                        const {purpose} = apis.data;
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
                            purpose,
                          },
                        };
                      },
                    },
                  },
                },
              },
              {
                type: 'static-map',
                label: '用例性质',
                name: 'nature',
                map: CASE_NATURE_OBJ,
                quickEdit: {
                  type: 'select',
                  label: '用例性质',
                  name: 'nature',
                  required: true,
                  maxLength: 100,
                  options: CASE_NATURE_ENUM,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateCaseDetail,
                      data: {
                        id: caseId,
                        nature: '${nature}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑用例性质成功');
                        }
                        const {nature} = apis.data;
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
                            nature,
                          },
                        };
                      },
                    },
                  },
                },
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
                quickEdit: {
                  type: 'select',
                  label: '用例等级',
                  name: 'priority',
                  required: true,
                  maxLength: 100,
                  options: TASK_CASE_PRIORITY_ENUM,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateCaseDetail,
                      data: {
                        id: caseId,
                        priority: '${priority}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑用例等级成功');
                        }
                        const {priority} = apis.data;
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
                            priority,
                          },
                        };
                      },
                    },
                  },
                },
              },
              {
                type: 'static',
                name: 'scopeNames.scopeName',
                label: '测试模块',
                // quickEdit: ScopeNameJson({
                //   name: 'scopeName',
                //   required: true,
                //   multiple: false,
                //   joinValues: false,
                //   valueField: 'scopeId',
                //   labelField: 'name',
                //   extractValue: false,
                //   itemHeight: 64,
                //   clearable: false,
                //   menuTpl:
                //     "<div class='menuTpl'>${name}</div>",
                //   valuesNoWrap: true,
                //   saveImmediately: {
                //     api: {
                //       method: 'post',
                //       url: updateCaseDetail,
                //       data: {
                //         id: caseId,
                //         scopeId: '${scopeName.scopeId|default:undefined}',
                //         scopeName: '${scopeName.name|default:undefined}',
                //       },
                //       requestAdaptor(payload: any) {
                //         setTitleInfo({loading: true});
                //         return payload;
                //       },
                //       adaptor: (_: any, res: any, apis: any) => {
                //         const {code, message} = res;
                //         if (code === 10000) {
                //           Message.success('编辑测试模块成功');
                //
                //         }
                //         const {scopeId, scopeName} = apis.data;
                //         setTitleInfo({
                //           loading: false,
                //         });
                //         return {
                //           status: code === 10000 ? 0 : code,
                //           msg: message,
                //           data: {
                //             scopeNames: {
                //               scopeId: scopeId,
                //               scopeName: scopeName
                //             }
                //           },
                //         };
                //       },
                //     },
                //   },
                // }),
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
                  {
                    type: 'button',
                    label: '',
                    icon: quickEditIcon(),
                    level: 'link',
                    // className: 'pl-2',
                    actionType: 'dialog',
                    dialog: addTestObjDialog()
                  }
                ]
              },
              {
                type: 'static',
                name: 'entryNames.entryName',
                label: '执行入口',
                visibleOn: '${entityId && entityType === 1}',
                quickEdit: EntryNameJson({
                  name: 'entryName',
                  required: true,
                  multiple: false,
                  joinValues: false,
                  valueField: 'id',
                  labelField: 'name',
                  extractValue: false,
                  itemHeight: 64,
                  clearable: false,
                  menuTpl:
                    "<div class='menuTpl'>${name}</div>",
                  valuesNoWrap: true,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateCaseDetail,
                      data: {
                        id: caseId,
                        entryId: '${entryName.id|default:undefined}',
                        entryName: '${entryName.name|default:undefined}',
                      },
                      requestAdaptor(payload: any) {
                        setTitleInfo({loading: true});
                        return payload;
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑执行入口成功');
                        }
                        const {entryName, entryId} = apis.data;
                        setTitleInfo({
                          loading: false,
                        });
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
                            entryNames: {
                              entryId: entryId,
                              entryName: entryName
                            }
                          },
                        };
                      },
                    },
                  },
                }),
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
                visibleOn: '${caseType!==3}',
                quickEdit: EmployeeJson({
                  name: 'userName',
                  required: true,
                  multiple: false,
                  joinValues: false,
                  valueField: 'userName',
                  labelField: 'userName',
                  extractValue: false,
                  itemHeight: 64,
                  clearable: false,
                  menuTpl:
                    "<div class='menuTpl'>${userName} <div class='menuTpl-desc'>${orgName}</div> </div>",
                  valuesNoWrap: true,
                  saveImmediately: saveImmediately({}),
                }),
              },
              {
                type: 'static',
                name: 'userName.userName',
                label: '负责人',
                visibleOn: '${caseType===3}',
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
            visibleOn: '${entityType !==1 && caseType !== 2}',
            body: [
              {
                type: 'static-map',
                label: '浏览器模式',
                name: 'browserMode',
                map: TASK_CASE_BROWSER_MODE_OBJ,
                quickEdit: {
                  type: 'select',
                  label: '浏览器模式',
                  name: 'browserMode',
                  required: true,
                  maxLength: 100,
                  options: TASK_CASE_BROWSER_MODE_ENUM,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateCaseDetail,
                      data: {
                        id: caseId,
                        browserMode: '${browserMode}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑浏览器模式成功');
                        }
                        const {browserMode} = apis.data;
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
                            browserMode,
                          },
                        };
                      },
                    },
                  },
                },
              },
            ]
          },
          {
            type: 'group',
            visibleOn: '${caseType === 2}',
            body: [
              {
                type: 'static-map',
                label: '测试对象',
                name: 'entityType',
                map: CASE_ENTITY_TYPE_OBJ,
                quickEdit: {
                  type: 'select',
                  label: '测试对象',
                  name: 'entityType',
                  required: true,
                  maxLength: 100,
                  options: ENTITY_TYPE_API_AMIS,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateCaseDetail,
                      data: {
                        id: caseId,
                        entityType: '${entityType}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑测试对象成功');
                        }
                        const {entityType} = apis.data;
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
                            entityType,
                          },
                        };
                      },
                    },
                  },
                },
              }]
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
                quickEdit: {
                  type: 'textarea',
                  label: '用例描述',
                  name: 'description',
                  required: false,
                  maxLength: 200,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateCaseDetail,
                      data: {
                        id: caseId,
                        description: '${description}',
                      },
                      requestAdaptor(payload: any) {
                        setTitleInfo({loading: true});
                        return payload;
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑描述成功');
                        }
                        const {description} = apis.data;
                        setTitleInfo({
                          loading: false,
                        });
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
                            description,
                          },
                        };
                      },
                    },
                  },
                },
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
