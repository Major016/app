/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-函数-详情-Amis
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-19 11:39:07
 */

import {
  getConfFunction, listOrgUsersPeople,
  updateConfFunction
} from "@/service";
import {SELECT_OPTIONS} from "@/pages/case/constant";
import {formatRes} from "@/pages/task/utils";
import {DATE_FORMAT_S} from "@/common";
import {message as Message} from 'antd';
import {
  CONF_ENTRY_STATUS_ENUM_LABEL,
  CONF_ENTRY_STATUS_OBJ,
} from "@/pages/config/constant";
import '../index.less'
import {reloadComponent} from "@/utils";


export const ConfFunctionDetailAmis = (functionId: any, setTitleInfo: any) => {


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
        url: updateConfFunction(functionId),
        data: {
          owner: '${userName.userName|default:undefined}',
        },
        adaptor(payload: any, res: any, api: any) {
          const {owner, org} = api.data;
          const {code} = res;
          if (code === 10000) {
            Message.success('编辑负责人成功');
            reloadComponent('confFunctionFunDetail_page');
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
    id: 'confFunctionFunDetail_page',
    className: 'conf-datasource-details',
    data: {
      isLoad: true,
    },
    initApi: {
      method: 'get',
      url: getConfFunction(functionId),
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
          name: payload?.functionName,
        });
        const {owner, editable} = payload;
        return formatRes(
          {
            ...payload,
            userName: {
              owner: owner, // 用作页面回显
              userName: owner, // 负责人名称 用于快速编辑回显
            },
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
        data: {
          functionNameList: '${children}'
        },
        body: [
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '函数',
                name: 'functionName',
                className: 'formItemTextInitStyle',
              },
              {
                type: 'static',
                label: '功能',
                name: 'name',
                className: 'formItemTextInitStyle',
                visibleOn: '${editable === 0}',
              },
              {
                type: 'static',
                label: '功能',
                name: 'name',
                className: 'formItemTextInitStyle',
                visibleOn: '${editable === 1}',
                quickEdit: {
                  type: 'input-text',
                  label: '名称',
                  name: 'name',
                  required: true,
                  maxLength: 120,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateConfFunction(functionId),
                      data: {
                        name: '${name}',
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
                type: 'static',
                label: '描述',
                name: 'description',
                visibleOn: '${editable === 0}',
              },
              {
                type: 'static',
                label: '描述',
                name: 'description',
                visibleOn: '${editable === 1}',
                quickEdit: {
                  type: 'textarea',
                  label: '描述',
                  name: 'description',
                  required: false,
                  maxLength: 200,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateConfFunction(functionId),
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
              },
              {
                type: 'static-map',
                label: '状态',
                name: 'status',
                map: CONF_ENTRY_STATUS_OBJ,
                visibleOn: '${editable === 0}',
              },
              {
                type: 'static-map',
                label: '状态',
                name: 'status',
                map: CONF_ENTRY_STATUS_OBJ,
                visibleOn: '${editable === 1}',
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
                      url: updateConfFunction(functionId),
                      data: {
                        status: '${status}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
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
