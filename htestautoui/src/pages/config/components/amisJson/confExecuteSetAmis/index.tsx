/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-执行集-详情-Amis
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-19 11:39:07
 */

import {
  getExecuteSet,
  listOrgUsersPeople,
  parseCronAmis,
  searchListApp,
  updateCaseDetail,
  updateExecuteSet,
  updateExecuteSetReact
} from "@/service";
import {SELECT_OPTIONS} from "@/pages/case/constant";
import {formatRes} from "@/pages/task/utils";
import {DATE_FORMAT_S} from "@/common";
import {message as Message} from 'antd';
import {
  CONF_ENTRY_STATUS_ENUM_LABEL,
  CONF_ENTRY_STATUS_OBJ, CONF_EXECUTE_RUN_MODE_OBJ
} from "@/pages/config/constant";
import '../index.less'
import {TASK_CASE_RUN_MODE_ENUM} from "@/pages/task/constant";
import {quickEditIcon} from "@/components/searchIcon";
import addTestObjDialog from "@/pages/case/components/dialog/addTestObjDialog";
import {reloadComponent} from "@/utils";


export const ConfExecuteSetAmis = (executeId: any, setTitleInfo: any) => {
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
        url: updateExecuteSet,
        data: {
          owner: '${userName.userName|default:undefined}',
          id: executeId
        },
        adaptor(payload: any, res: any, api: any) {
          const {owner, org} = api.data;
          const {code} = res;
          if (code === 10000) {
            Message.success('编辑负责人成功');
            reloadComponent('confFunctionDetail_page');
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
    id: 'confFunctionDetail_page',
    className: 'conf-datasource-details',
    data: {
      isLoad: true,
    },
    initApi: {
      method: 'get',
      url: getExecuteSet(executeId),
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
          name: payload?.name,
        });
        const {owner} = payload;
        return formatRes(
          {
            userName: {
              owner: owner, // 用作页面回显
              userName: owner, // 负责人名称 用于快速编辑回显
            },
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
                label: '名称',
                name: 'name',
                className: 'formItemTextInitStyle',
                quickEdit: {
                  type: 'input-text',
                  label: '名称',
                  name: 'name',
                  required: true,
                  maxLength: 120,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateExecuteSet,
                      data: {
                        id: executeId,
                        name: '${name}',
                        cronExpress: '${cronExpress}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑名称成功');
                        }
                        const {name} = apis.data;
                        setTitleInfo({
                          loading: false,
                          name: name,
                        });
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {},
                        };
                      },
                    },
                  },
                },
              },
              {
                type: 'static-map',
                label: '状态',
                name: 'status',
                map: CONF_ENTRY_STATUS_OBJ,
                quickEdit: {
                  type: 'select',
                  label: '状态',
                  name: 'status',
                  required: true,
                  maxLength: 100,
                  options: CONF_ENTRY_STATUS_ENUM_LABEL,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateExecuteSet,
                      data: {
                        id: executeId,
                        status: '${status}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                        }
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {},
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
                label: '环境',
                name: 'env',
              },
              {
                type: 'static-map',
                label: '执行方式',
                name: 'runMode',
                map: CONF_EXECUTE_RUN_MODE_OBJ,
                quickEdit: {
                  type: 'select',
                  label: '执行方式',
                  name: 'runMode',
                  required: true,
                  maxLength: 100,
                  options: TASK_CASE_RUN_MODE_ENUM,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateExecuteSet,
                      data: {
                        id: executeId,
                        runMode: '${runMode}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                        }
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {},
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
                type: 'static-wrapper',
                className: 'staticWrapperName',
                label: 'CICD应用',
                body: [
                  {
                    type: 'each',
                    name: 'appList',
                    className: 'staticWrapperApp',
                    items: {
                      type: 'tag',
                      label: '${item}',
                      color: 'processing',
                    },
                  },
                  {
                    type: 'button',
                    label: '',
                    className: 'staticWrapperButton',
                    icon: quickEditIcon(),
                    level: 'link',
                    actionType: 'dialog',
                    dialog: {
                      id: 'select_app_dialog',
                      title: '修改',
                      size: 'lg',
                      actions: [
                        {
                          label: '取消',
                          type: 'button',
                          close: true,
                        },
                        {
                          primary: true,
                          type: 'button',
                          label: '确定',
                          onEvent: {
                            click: {
                              actions: [
                                {
                                  actionType: 'custom',
                                  script: (context: any, doAction: any, e: any) => {
                                    const selectData = e?.context?.data?.appList
                                    console.log(selectData, "batchData")
                                    doAction({
                                      actionType: 'ajax',
                                      args: {
                                        api: {
                                          method: 'post',
                                          url: updateExecuteSet,
                                          data: {
                                            id: executeId,
                                            app: selectData ? selectData : '',
                                          },
                                          adaptor(payload: any, res: any) {
                                            const { code, message: msg } = res;
                                            if (Number(code) === 10000) {
                                              doAction({
                                                actionType: 'reload',
                                                componentId: `confFunctionDetail_page`,
                                              });
                                              doAction({
                                                actionType: 'cancel',
                                                componentId: 'select_app_dialog',
                                              });
                                            } else Message.error(msg || '操作失败');
                                            return {
                                              status: Number(code) === 10000 ? 0 : code,
                                              message: msg,
                                              data: payload,
                                            };
                                          },
                                        },
                                      },
                                    });
                                  }
                                }
                              ],
                            },
                          },
                        },
                      ],
                      body: {
                        type: 'form',
                        body: [
                          {
                            type: 'select',
                            name: 'appList',
                            label: 'CICD应用',
                            searchable: true,
                            multiple: true,
                            clearable: true,
                            // valuesNoWrap: true,
                            source: {
                              url: searchListApp,
                              method: 'get',
                            },
                          },
                        ],
                      },
                    },
                  }
                ]
              },
              {
                type: 'static',
                label: 'CRON表达式',
                name: 'cronExpress',
                className: 'formItemTextInitStyle',
                quickEdit: {
                  type: 'input-text',
                  label: 'CRON表达式',
                  name: 'cronExpress',
                  required: false,
                  maxLength: 120,
                  saveImmediately: {
                    api: {
                      method: 'post',
                      url: updateExecuteSet,
                      data: {
                        id: executeId,
                        cronExpress: '${cronExpress}',
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {},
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
}
