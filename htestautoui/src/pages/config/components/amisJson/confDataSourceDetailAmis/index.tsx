import {searchListApp} from "@/service";
import {SELECT_OPTIONS} from "@/pages/case/constant";
import {formatRes} from "@/pages/task/utils";
import {reloadComponent} from "@/utils";
import {DATE_FORMAT_S} from "@/common";
import {message as Message} from 'antd';
import {
  addConfDataSourceParam,deleteConfDataSourceParam,
  getConfDataSource, updateConfDataSource, updateConfDataSourceParam,
} from "@/service/config";
import {
  CASE_DATASOURCE_ENV_TYPE_OBJ,
  CASE_DATASOURCE_TYPE_OBJ, CONF_DATASOURCE_ENV_TYPE_ENUM,
  CONF_ENTRY_STATUS_ENUM_LABEL,
  CONF_ENTRY_STATUS_OBJ,
} from "@/pages/config/constant";
import '../index.less'
import {getAlert, replacePassword, transformPassword} from "@/pages/config/utils";


export const ConfDataSourceDetailAmis = (datasourceId: any, setTitleInfo: any) => {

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
    id: 'confDataSourceDetail_page',
    className: 'conf-datasource-details',
    data: {
      isLoad: true,
    },
    initApi: {
      method: 'get',
      url: getConfDataSource(datasourceId),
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
        const { app, connectList } = payload;
        const newConnectList = transformPassword(connectList);
        return formatRes(
          {
            appName: {
              app: app, // 用作页面回显
              appName: app, // 负责人名称 用于快速编辑回显
            },
            newConnectList,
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
                      method: 'put',
                      url: updateConfDataSource(datasourceId),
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
                map: CASE_DATASOURCE_TYPE_OBJ,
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
                      url: updateConfDataSource(datasourceId),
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
                      url: updateConfDataSource(datasourceId),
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
            ...getAlert('INFO'),
            style: {
              marginBottom: 0,
              marginLeft: 146,
              flex: 1,
            },
            body: '（1）URL默认格式为：devloan.db.ali-bj-dev01.shuheo.net',
          },
          {
            type: 'input-table',
            name: 'newConnectList',
            id: 'new-params-id',
            label: '参数',
            editable: true,
            addable: true,
            removable: true,
            columnsTogglable: false,
            showTableAddBtn: false,
            columns: [
              {
                label: '环境',
                name: 'env',
                required: true,
                type: 'map',
                map: CASE_DATASOURCE_ENV_TYPE_OBJ,
                quickEdit: {
                  type: 'select',
                  required: true,
                  options: CONF_DATASOURCE_ENV_TYPE_ENUM
                },
                width: '20%',
              },
              {
                label: 'URL',
                name: 'url',
                required: true,
                quickEdit: {
                  required: true,
                },
                width: '30%',
              },
              {
                label: '用户名',
                name: 'username',
                required: true,
                quickEdit: {
                  required: true,
                },
                width: '20%',
              },
              {
                label: '密码',
                name: 'passwordString',
                required: true,
                quickEdit: {
                  required: true,
                  type: 'input-password',
                  revealPassword: false,
                },
                width: '20%',
              },
            ],
            needConfirm: true,
            onEvent: {
              addConfirm: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      const buildParam = replacePassword({...e?.context?.data?.item, datasourceId})
                      doAction({
                        actionType: 'ajax',
                        args: {
                          api: {
                            url: addConfDataSourceParam(),
                            method: 'post',
                            data: buildParam,
                            adaptor(payload: any, res: any) {
                              const { code, message: msg } = res;
                              if (Number(code) === 10000) {
                                Message.success(msg || '操作成功');
                                reloadComponent('confDataSourceDetail_page');
                              } else {
                                Message.error(msg || '操作失败')
                                reloadComponent('confDataSourceDetail_page');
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
                  },
                ]
              },
              editConfirm: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      const buildParam = replacePassword(e?.context?.data?.item)

                      if (e?.context?.data?.item?.id) {
                        doAction({
                          actionType: 'ajax',
                          args: {
                            api: {
                              url: updateConfDataSourceParam(e?.context?.data?.item?.id),
                              method: 'put',
                              data: buildParam,
                              adaptor(payload: any, res: any) {
                                const { code, message: msg } = res;
                                if (Number(code) === 10000) {
                                  Message.success(msg || '操作成功');
                                  reloadComponent('confDataSourceDetail_page');
                                } else {
                                  Message.error(msg || '操作失败');
                                  reloadComponent('confDataSourceDetail_page');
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
                              url: deleteConfDataSourceParam(e?.context?.data?.item?.id),
                              method: 'delete',
                              data: {},
                              adaptor(payload: any, res: any) {
                                const { code, message: msg } = res;
                                if (Number(code) === 10000) {
                                  Message.success(msg || '操作成功');
                                } else {
                                  Message.error(msg || '操作失败');
                                  reloadComponent('confDataSourceDetail_page');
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
