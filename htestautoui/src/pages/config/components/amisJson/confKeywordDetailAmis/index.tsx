/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-函数-详情-Amis
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-19 11:39:07
 */

import {getConfKeyword, listOrgUsersPeople, updateConfKeyword, updateConfKeywordParam} from "@/service";
import {SELECT_OPTIONS} from "@/pages/case/constant";
import {formatRes} from "@/pages/task/utils";
import {DATE_FORMAT_S} from "@/common";
import {message as Message} from 'antd';
import {
  CONF_ENTRY_STATUS_ENUM_LABEL,
  CONF_ENTRY_STATUS_OBJ,CONF_KEYWORD_TYPE_ENUM_LABEL, CONF_KEYWORD_TYPE_OBJ,
} from "@/pages/config/constant";
import '../index.less'
import {reloadComponent} from "@/utils";
import {ADD_ENTITY_EXEC_ENGINE_OBJ, ADD_ENTITY_SCRIPT_LANG_OBJ} from "@/pages/template/constant";
import {ADD_ENTITY_EXEC_ENGINE_ENUM, ADD_ENTITY_SCRIPT_TYPE_ENUM, failedPattern} from "@/pages/task/constant";


export const ConfKeywordDetailAmis = (keywordId: any, setTitleInfo: any) => {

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
        method: 'put',
        url: updateConfKeyword(keywordId),
        data: {
          owner: '${userName.userName|default:undefined}',
        },
        adaptor(payload: any, res: any, api: any) {
          const {owner, org} = api.data;
          const {code} = res;
          if (code === 10000) {
            Message.success('编辑负责人成功');
            reloadComponent('confFunctionDetail_page');
            reloadComponent('input_param_table');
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
      url: getConfKeyword(keywordId),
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
        const {owner, editable} = payload;
        console.log(editable, "eeeeeeeeeeeeeee====>")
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
        data: {},
        body: [
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '关键字',
                name: 'name',
                className: 'formItemTextInitStyle',
              },
              {
                type: 'static',
                label: '功能',
                name: 'functionName',
                className: 'formItemTextInitStyle',
                quickEdit: {
                  type: 'input-text',
                  label: '功能',
                  name: 'functionName',
                  required: true,
                  maxLength: 120,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateConfKeyword(keywordId),
                      data: {
                        functionName: '${functionName}',
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑功能成功');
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
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static-mapping',
                label: '类型',
                name: 'type',
                map: CONF_KEYWORD_TYPE_OBJ,
                quickEdit: {
                  type: 'select',
                  label: '类型',
                  name: 'type',
                  required: true,
                  maxLength: 100,
                  options: CONF_KEYWORD_TYPE_ENUM_LABEL,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateConfKeyword(keywordId),
                      data: {
                        type: '${type}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑类型成功');
                        }
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
                          },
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
                      method: 'put',
                      url: updateConfKeyword(keywordId),
                      data: {
                        status: '${status}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑状态成功');
                        }
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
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
                type: 'static-map',
                label: '语言',
                name: 'scriptType',
                map: ADD_ENTITY_SCRIPT_LANG_OBJ,
                quickEdit: {
                  type: 'select',
                  label: '状态',
                  name: 'scriptType',
                  required: true,
                  maxLength: 100,
                  options: ADD_ENTITY_SCRIPT_TYPE_ENUM,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateConfKeyword(keywordId),
                      data: {
                        scriptType: '${scriptType}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑语言成功');
                        }
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
                          },
                        };
                      },
                    },
                  },
                },
              },
              {
                type: 'static-map',
                label: '引擎',
                name: 'engine',
                map: ADD_ENTITY_EXEC_ENGINE_OBJ,
                quickEdit: {
                  type: 'select',
                  label: '状态',
                  name: 'engine',
                  required: true,
                  maxLength: 100,
                  options: ADD_ENTITY_EXEC_ENGINE_ENUM,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateConfKeyword(keywordId),
                      data: {
                        engine: '${engine}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑引擎成功');
                        }
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {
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
                label: '描述',
                name: 'description',
                className: 'formItemTextInitStyle',
                quickEdit: {
                  type: 'textarea',
                  label: '描述',
                  name: 'description',
                  required: true,
                  maxLength: 120,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateConfKeyword(keywordId),
                      data: {
                        description: '${description}',
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑描述成功');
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
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'group',
                label: '实现代码',
                required: 'true',
                direction: 'vertical',
                body: [
                  {
                    type: 'button',
                    label: '保存',
                    size: 'xs',
                    level: 'primary',
                    className: 'debuggingClassName',
                    actionType: 'ajax',
                    visibleOn: '${editable === 1}',
                    api: {
                      url: updateConfKeyword(keywordId),
                      method: 'put',
                      data: {
                        codeDetail: '${codeDetail | raw}'
                      },
                      adaptor: (payload: any, res: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('实现代码保存成功！');
                          reloadComponent('confFunctionDetail_page');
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
                  {
                    type: 'editor',
                    name: 'codeDetail',
                    label: false,
                    required: true,
                    editorTheme: 'vs-dark',
                    placeholder: '请输入',
                    language: 'python'
                  }
                ]
              }
            ],
          },
          {
            type: 'input-table',
            name: 'confFieldList',
            id: 'input_param_table',
            label: '参数',
            editable: true,
            addable: false,
            removable: false,
            columnsTogglable: false,
            showTableAddBtn: false,
            tableEditBtnVisibleOn: '${editable === 1}',
            columns: [
              {
                name: 'index',
                label: '序号',
                type: 'tpl',
                tpl: '${index+1}',
                quickEdit: false
              },
              {
                name: 'name',
                label: '参数名',
                width: '40%',
                quickEdit: false
              },
              {
                label: '默认值',
                name: 'value',
                quickEdit: {
                  required: false,
                },
                width: '30%',
              },
              {
                label: '参数说明',
                name: 'description',
                quickEdit: {
                  required: false,
                },
                width: '20%',
              }
            ],
            needConfirm: true,
            onEvent: {
              editConfirm: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      const buildParam = e?.context?.data?.item
                      if (e?.context?.data?.item?.id) {
                        doAction({
                          actionType: 'ajax',
                          args: {
                            api: {
                              url: updateConfKeywordParam(null),
                              method: 'put',
                              data: buildParam,
                              adaptor(payload: any, res: any) {
                                const { code, message: msg } = res;
                                if (Number(code) === 10000) {
                                  Message.success(msg || '操作成功');
                                  reloadComponent('confFunctionDetail_page');
                                } else {
                                  Message.error(msg || '操作失败');
                                  reloadComponent('confFunctionDetail_page');
                                }
                                return {
                                  status: Number(code) === 10000 ? 0 : code,
                                  // message: msg,
                                  data: payload,
                                };
                              },
                            },
                          },
                        });
                      }
                    }
                  }
                ]
              }
            }
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                name: 'userName.userName',
                label: '负责人',
                visibleOn: '${editable === 0}',
              },
              {
                type: 'static',
                name: 'userName.userName',
                label: '负责人',
                visibleOn: '${editable === 1}',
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
