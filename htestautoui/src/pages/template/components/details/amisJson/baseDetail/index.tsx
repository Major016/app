/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板-基本信息
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 12:39:07
 */
import '../../index.less';
import {message as Message} from 'antd';
import {formatRes,splicingTmpNumber} from '@/pages/task/utils';
import {
  ADD_ENTITY_EXEC_ENGINE_ENUM, ADD_ENTITY_SCRIPT_TYPE_ENUM, TASK_ENTITY_STATUS_ENUM, TASK_ENTITY_STATUS_OBJ
} from "@/pages/task/constant";
import {getTmplDetail, updateTmplDetail} from "@/service/template";
import {
  CASE_ENTITY_TYPE_OBJ,
  SELECT_OPTIONS
} from "@/pages/case/constant";
import {ADD_ENTITY_EXEC_ENGINE_OBJ, ADD_ENTITY_SCRIPT_LANG_OBJ} from "@/pages/template/constant";
import {listOrgUsersPeople, searchListApp, updateExecuteSet} from "@/service";
import {reloadComponent} from "@/utils";


export const BaseDetailFn = (setTitleInfo: any, templateId: any) => {

  const AppNameJson = (props: any) => ({
    type: 'select',
    name: 'app',
    label: '所属应用',
    placeholder: '请选择应用',
    clearable: true,
    multiple: false,
    source: {method: 'get', data: {}, url: searchListApp},
    labelField: 'appName',
    valueField: 'appName',
    enableDefaultIcon: false,
    searchable: true,
    ...props,
    ...SELECT_OPTIONS,
  });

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

  const saveImmediately = (props: any) => {
    return {
      api: {
        method: 'post',
        url: updateTmplDetail,
        data: {
          owner: '${userName.userName|default:undefined}',
          id: templateId
        },
        adaptor(payload: any, res: any, api: any) {
          const {owner, org} = api.data;
          const {code} = res;
          if (code === 10000) {
            Message.success('编辑负责人成功');
            reloadComponent('tmpl_base_detail_service');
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
    type: 'service',
    className: 'template-detail',
    id: 'tmpl_base_detail_service',
    api: {
      method: 'get',
      url: getTmplDetail(templateId),
      data: {},
      tdata: {
        isLoad: '${isLoad}',
      },
      requestAdaptor(payload: any) {
        payload?.tdata?.isLoad && setTitleInfo({loading: true});
        return payload;
      },
      adaptor: async (payload: any, res: any, apis: any) => {
        setTitleInfo({
          loading: false,
          templateName: payload?.name,
          templateId: payload?.id,
          execEngine: payload?.execEngine
        });
        const { appName, owner } = payload;
        return formatRes(
          {
            ...payload,
            appName: {
              app: appName, // 用作页面回显
              appName: appName, // 名称 用于快速编辑回显
            },
            userName: {
              owner: owner, // 用作页面回显
              userName: owner, // 负责人名称 用于快速编辑回显
            },
            isLoad: false,
            newNumber: splicingTmpNumber(payload?.id),
          },
          res,
        );
      },
    },
    body: [
      {
        type: 'form',
        id: 'baseDetail',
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
                label: '模板编号',
                name: 'newNumber',
              },
              {
                type: 'static',
                label: '模板名称',
                name: 'name',
                className: 'formItemTextInitStyle',
                quickEdit: {
                  type: 'input-text',
                  label: '模板名称',
                  name: 'name',
                  required: true,
                  maxLength: 120,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateTmplDetail,
                      data: {
                        id: templateId,
                        name: '${name}',
                      },
                      requestAdaptor(payload: any) {
                        setTitleInfo({loading: true});
                        return payload;
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑模板名称成功');
                        }
                        const {name} = apis.data;
                        setTitleInfo({
                          loading: false,
                          templateName: name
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
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static-map',
                label: '模板状态',
                name: 'status',
                map: TASK_ENTITY_STATUS_OBJ,
                quickEdit: {
                  type: 'select',
                  label: '模板状态',
                  name: 'status',
                  required: true,
                  maxLength: 100,
                  options: TASK_ENTITY_STATUS_ENUM,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateTmplDetail,
                      data: {
                        id: templateId,
                        status: '${status}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑模板状态成功');
                        }
                        const {status} = apis.data;
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
                            status,
                          },
                        };
                      },
                    },
                  },
                },
              },
              {
                type: 'static-map',
                label: '模板类型',
                name: 'type',
                map: CASE_ENTITY_TYPE_OBJ,
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static-map',
                label: '执行引擎',
                name: 'execEngine',
                map: ADD_ENTITY_EXEC_ENGINE_OBJ,
                quickEdit: {
                  type: 'select',
                  label: '执行引擎',
                  name: 'execEngine',
                  required: true,
                  maxLength: 100,
                  options: ADD_ENTITY_EXEC_ENGINE_ENUM,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateTmplDetail,
                      data: {
                        id: templateId,
                        execEngine: '${execEngine}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑执行引擎成功');
                          reloadComponent('tmpl_base_detail_service');
                        }
                        const {execEngine} = apis.data;
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
                            execEngine,
                          },
                        };
                      },
                    },
                  },
                },
              },
              {
                type: 'static-map',
                label: '脚本语言',
                name: 'scriptType',
                map: ADD_ENTITY_SCRIPT_TYPE_ENUM,
                quickEdit: {
                  type: 'select',
                  label: '脚本语言',
                  name: 'scriptType',
                  required: true,
                  maxLength: 100,
                  options: ADD_ENTITY_SCRIPT_LANG_OBJ,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateTmplDetail,
                      data: {
                        id: templateId,
                        scriptType: '${scriptType}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑执行引擎成功');
                        }
                        const {scriptType} = apis.data;
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
                            scriptType,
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
            body: [
              {
                type: 'static',
                name: 'appName.appName',
                label: '所属应用',
                quickEdit: AppNameJson({
                  name: 'appName',
                  required: true,
                  multiple: false,
                  joinValues: false,
                  valueField: 'appName',
                  labelField: 'appName',
                  extractValue: false,
                  itemHeight: 64,
                  clearable: false,
                  menuTpl:
                    "<div class='menuTpl'>${appName}</div>",
                  valuesNoWrap: true,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateTmplDetail,
                      data: {
                        id: templateId,
                        appName: '${appName.appName|default:undefined}',
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑所属应用成功');
                        }
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {},
                        };
                      },
                    },
                  },
                }),
              },
              {
                type: 'static',
                label: '描述',
                name: 'description',
                className: 'formItemTextInitStyle',
                quickEdit: {
                  type: 'input-text',
                  label: '描述',
                  name: 'description',
                  required: false,
                  maxLength: 120,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateTmplDetail,
                      data: {
                        id: templateId,
                        description: '${description}',
                      },
                      requestAdaptor(payload: any) {
                        setTitleInfo({loading: true});
                        return payload;
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑模板描述成功');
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
                label: '负责组',
                name: 'org',
              },
            ],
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
                type: 'static-datetime',
                label: '创建时间',
                name: 'createdAt'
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
                type: 'static-datetime',
                label: '更新时间',
                name: 'updatedAt',
              },
            ],
          }
        ],
      },
    ],
  };
};
