import {listTestScope, searchListApp, updateCaseDetail} from "@/service";
import {CASE_DATA_FILTER_FROM_TYPE_OBJ, SELECT_OPTIONS} from "@/pages/case/constant";
import {formatRes} from "@/pages/task/utils";
import {reloadComponent} from "@/utils";
import {DATE_FORMAT_S} from "@/common";
import {message as Message} from 'antd';
import {
  addConfEntryParam,
  deleteConfEntryParam,
  getConfEntry,
  updateConfEntry,
  updateConfEntryParam
} from "@/service/config";
import {
  CONF_ASSEMBLE_ADAPTER_ENUM,
  CONF_ASSEMBLE_ADAPTER_OBJ,
  CONF_ENTRY_PARAM_TYPE_ENUM,
  CONF_ENTRY_PARAM_TYPE_OBJ,
  CONF_ENTRY_PARAMETERIZED_TYPE_ENUM,
  CONF_ENTRY_PARAMETERIZED_TYPE_OBJ,
  CONF_ENTRY_STATUS_ENUM, CONF_ENTRY_STATUS_ENUM_LABEL,
  CONF_ENTRY_STATUS_OBJ,
  CONF_ENTRY_TYPE_OBJ,
  CONF_PARSE_ADAPTER_ENUM,
  CONF_PARSE_ADAPTER_OBJ,
  CONF_PROTOCOL_ADAPTER_ENUM,
  CONF_PROTOCOL_ADAPTER_OBJ
} from "@/pages/config/constant";
import '../index.less'
import {getAlert, replaceDevAndSitWithData, transformEnvValues} from "@/pages/config/utils";


export const ConfEntryDetailAmis = (entryId: any, setTitleInfo: any) => {

  const AppNameJson = (props: any) => ({
    type: 'select',
    name: 'app',
    label: '应用',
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

  return {
    type: 'page',
    id: 'confEntryDetail_page',
    className: 'conf-entry-details',
    data: {
      isLoad: true,
    },
    initApi: {
      method: 'get',
      url: getConfEntry(entryId),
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
        const { params, app } = payload;
        const newParams = transformEnvValues(params);
        return formatRes(
          {
            appName: {
              app: app, // 用作页面回显
              appName: app, // 负责人名称 用于快速编辑回显
            },
            ...payload,
            newParams,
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
                      method: 'put',
                      url: updateConfEntry(entryId),
                      data: {
                        name: '${name}',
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
                type: 'static-mapping',
                label: '类型',
                name: 'type',
                map: CONF_ENTRY_TYPE_OBJ,
              }
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                name: 'appName.appName',
                label: '应用',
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
                      method: 'put',
                      url: updateConfEntry(entryId),
                      data: {
                        app: '${appName.appName|default:undefined}',
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑应用成功');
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
                      url: updateConfEntry(entryId),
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
            body: [
              {
                type: 'static-map',
                label: '组装适配器',
                name: 'assembleAdapter',
                map: CONF_ASSEMBLE_ADAPTER_OBJ,
                quickEdit: {
                  type: 'select',
                  label: '组装适配器',
                  name: 'assembleAdapter',
                  required: true,
                  maxLength: 100,
                  options: CONF_ASSEMBLE_ADAPTER_ENUM,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateConfEntry(entryId),
                      data: {
                        assembleAdapter: '${assembleAdapter}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑组装适配器成功');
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
              {
                type: 'static-map',
                label: '通讯适配器',
                name: 'protocolAdapter',
                map: CONF_PROTOCOL_ADAPTER_OBJ,
                quickEdit: {
                  type: 'select',
                  label: '通讯适配器',
                  name: 'protocolAdapter',
                  required: true,
                  maxLength: 100,
                  options: CONF_PROTOCOL_ADAPTER_ENUM,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateConfEntry(entryId),
                      data: {
                        protocolAdapter: '${protocolAdapter}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑通讯适配器成功');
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
            ]
          },
          {
            type: 'group',
            body: [
              {
                type: 'static-map',
                label: '解析适配器',
                name: 'parseAdapter',
                map: CONF_PARSE_ADAPTER_OBJ,
                quickEdit: {
                  type: 'select',
                  label: '解析适配器',
                  name: 'parseAdapter',
                  required: true,
                  maxLength: 100,
                  options: CONF_PARSE_ADAPTER_ENUM,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateConfEntry(entryId),
                      data: {
                        parseAdapter: '${parseAdapter}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑解析适配器成功');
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
                type: 'static',
                label: '描述',
                name: 'description',
                className: 'formItemTextInitStyle',
                quickEdit: {
                  type: 'textarea',
                  label: '描述',
                  name: 'description',
                  required: false,
                  maxLength: 200,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateConfEntry(entryId) ,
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
                          // msg: message,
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
            ...getAlert('INFO'),
            style: {
              marginBottom: 0,
              marginLeft: 146,
              flex: 1,
            },
            body: '（1）域名默认参数名为host；（2）当前参数值只需填写SIT环境，DEV暂时不生效',
          },
          {
            type: 'input-table',
            name: 'newParams',
            id: 'new-params-id',
            label: '参数',
            editable: true,
            addable: true,
            removable: true,
            columnsTogglable: false,
            showTableAddBtn: false,
            columns: [
              {
                label: '参数名',
                name: 'name',
                required: true,
                quickEdit: {
                  required: true,
                },
                width: '20%',
              },
              {
                label: '类型',
                name: 'type',
                required: true,
                type: 'map',
                map: CONF_ENTRY_PARAM_TYPE_OBJ,
                quickEdit: {
                  type: 'select',
                  required: true,
                  options: CONF_ENTRY_PARAM_TYPE_ENUM
                },
                width: '10%',
              },
              {
                label: '参数化',
                name: 'parameterized',
                required: true,
                type: 'map',
                map: CONF_ENTRY_PARAMETERIZED_TYPE_OBJ,
                quickEdit: {
                  type: 'select',
                  required: true,
                  options: CONF_ENTRY_PARAMETERIZED_TYPE_ENUM
                },
                width: '10%',
                value: '0',
              },
              {
                label: 'SIT',
                name: 'SIT',
                quickEdit: true
              },
              {
                label: 'DEV',
                name: 'DEV',
                quickEdit: true
              },
            ],
            needConfirm: true,
            onEvent: {
              addConfirm: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      const buildParam = replaceDevAndSitWithData({...e?.context?.data?.item, entryId: entryId})
                      doAction({
                        actionType: 'ajax',
                        args: {
                          api: {
                            url: addConfEntryParam(),
                            method: 'post',
                            data: buildParam,
                            adaptor(payload: any, res: any) {
                              const { code, message: msg } = res;
                              if (Number(code) === 10000) {
                                Message.success(msg || '操作成功');
                                reloadComponent('confEntryDetail_page');
                              } else Message.error(msg || '操作失败');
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
                  },
                ]
              },
              editConfirm: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      const buildParam = replaceDevAndSitWithData({...e?.context?.data?.item, entryId: entryId})
                      if (e?.context?.data?.item?.id) {
                        doAction({
                          actionType: 'ajax',
                          args: {
                            api: {
                              url: updateConfEntryParam(e?.context?.data?.item?.id),
                              method: 'post',
                              data: buildParam,
                              adaptor(payload: any, res: any) {
                                const { code, message: msg } = res;
                                if (Number(code) === 10000) {
                                  Message.success(msg || '操作成功');
                                } else Message.error(msg || '操作失败');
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
              },
              delete: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      if (e?.context?.data?.item?.id) {
                        doAction({
                          actionType: 'ajax',
                          args: {
                            api: {
                              url: deleteConfEntryParam(e?.context?.data?.item?.id),
                              method: 'delete',
                              data: {},
                              adaptor(payload: any, res: any) {
                                const { code, message: msg } = res;
                                if (Number(code) === 10000) {
                                  Message.success(msg || '操作成功');
                                } else {
                                  Message.error(msg || '操作失败');
                                  reloadComponent('confEntryDetail_page');
                                }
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
                  }
                ]
              },
            }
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
