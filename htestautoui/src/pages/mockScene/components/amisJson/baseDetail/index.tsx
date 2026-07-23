/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  Mock-场景-详情-Amis
 * @Author: chenjincheng@lattebank.com
 * @Date: 2025-04-14 11:39:07
 */

import {
  getMockSceneDetail, listOrgUsersPeople, updateMockSceneAmis
} from "@/service";
import {SELECT_OPTIONS} from "@/pages/case/constant";
import {formatRes} from "@/pages/task/utils";
import {DATE_FORMAT_S} from "@/common";
import {message as Message} from 'antd';
import '../index.less'
import {reloadComponent} from "@/utils";
import {ISTIMEOUTKEY, SCENE_IS_TIMEOUT, SCENE_SOURCE_KEY} from "@/pages/mockScene/constant";
import {quickEditIcon} from "@/components/searchIcon";
import {history} from 'umi';
import addSourceObjDialog from "@/pages/case/components/dialog/addSourceObjDialog";

export const MockSceneDetailAmis = (sceneId: any, activeTabKey: any,
                                    appId: any, interfaceId: any, mockEnv: any, appName: any, source: any, activeTab: any,
                                    setTitleInfo: any) => {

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
        url: updateMockSceneAmis(sceneId),
        data: {
          owner: '${userName.userName|default:undefined}',
        },
        adaptor(payload: any, res: any, api: any) {
          const {owner, org} = api.data;
          const {code} = res;
          if (code === 10000) {
            Message.success('编辑负责人成功');
            reloadComponent('mockSceneDetail_page');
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
    id: 'mockSceneDetail_page',
    className: 'conf-datasource-details',
    data: {
      isLoad: true,
    },
    initApi: {
      method: 'get',
      url: getMockSceneDetail(sceneId),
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
          name: payload?.scene,
        });
        const {owner, noticer} = payload;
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
                label: '使用场景',
                name: 'scene',
                className: 'formItemTextInitStyle',
                quickEdit: {
                  type: 'input-text',
                  label: '使用场景',
                  name: 'scene',
                  required: true,
                  maxLength: 120,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateMockSceneAmis(sceneId),
                      data: {
                        scene: '${scene}',
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑使用场景成功');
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
              // {
              //   type: 'static',
              //   label: '优先级',
              //   name: 'priority',
              //   className: 'formItemTextInitStyle',
              //   quickEdit: {
              //     type: 'input-number',
              //     label: '优先级',
              //     name: 'priority',
              //     required: true,
              //     min: '1',
              //     maxLength: 120,
              //     saveImmediately: {
              //       api: {
              //         method: 'put',
              //         url: updateMockSceneAmis(sceneId),
              //         data: {
              //           priority: '${priority}',
              //         },
              //         adaptor: (_: any, res: any, apis: any) => {
              //           const {code, message} = res;
              //           if (code === 10000) {
              //             Message.success('编辑优先级成功');
              //           }
              //           return {
              //             status: code === 10000 ? 0 : code,
              //             msg: message,
              //             data: {},
              //           };
              //         },
              //       },
              //     },
              //   },
              // },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '状态码',
                name: 'statusCode',
                quickEdit: {
                  type: 'input-number',
                  label: '状态码',
                  name: 'statusCode',
                  required: false,
                  maxLength: 200,
                  min: '1',
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateMockSceneAmis(sceneId),
                      data: {
                        statusCode: '${statusCode}',
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑状态码成功');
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
                label: '应答来源',
                name: 'source',
                map: SCENE_SOURCE_KEY,
                quickEdit: {
                  type: 'select',
                  label: '应答来源',
                  name: 'source',
                  required: true,
                  maxLength: 100,
                  options: SCENE_SOURCE_KEY,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateMockSceneAmis(sceneId),
                      data: {
                        source: '${source}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        const {data} = apis;
                        if (code === 10000) {
                          Message.success('编辑来源成功');
                          reloadComponent('mockSceneDetail_page')
                          // 判断当前URL路径，如果包含/standard/mock/application/list则不进行history.replace
                          const currentPath = history.location.pathname;
                          console.log(currentPath, "currentPath")
                          // if (!currentPath.includes('/standard/mock/application/list/') || !currentPath.includes('/standard/mock/scene/list/')) {
                          //   if (activeTab) {
                          //     if (activeTabKey) {
                          //       history.replace(`/standard/mock/scene/detail/${appId}/${interfaceId}/${sceneId}?env=${mockEnv}&appName=${appName}&source=${data?.source}&activeTab=${activeTab}&activeTabKey=${activeTabKey}`);
                          //     } else {
                          //       history.replace(`/standard/mock/scene/detail/${appId}/${interfaceId}/${sceneId}?env=${mockEnv}&appName=${appName}&source=${data?.source}&activeTab=${activeTab}`);
                          //     }
                          //   } else {
                          //     history.replace(`/standard/mock/scene/detail/${appId}/${interfaceId}/${sceneId}?env=${mockEnv}&appName=${appName}&source=${data?.source}`);
                          //   }
                          // }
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
                label: '是否超时',
                name: 'isTimeout',
                map: ISTIMEOUTKEY,
                quickEdit: {
                  type: 'select',
                  label: '是否超时',
                  name: 'isTimeout',
                  required: true,
                  maxLength: 100,
                  options: SCENE_IS_TIMEOUT,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateMockSceneAmis(sceneId),
                      data: {
                        isTimeout: '${isTimeout}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑是否超时成功');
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
                label: '等待时间(s)',
                name: 'timeout',
                quickEdit: {
                  type: 'input-number',
                  label: '等待时间(s)',
                  name: 'timeout',
                  required: false,
                  maxLength: 200,
                  min: '0',
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateMockSceneAmis(sceneId),
                      data: {
                        timeout: '${timeout}',
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑等待时间成功');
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
            type: 'group',
            visibleOn: '${source === 0}',
            body: [
              {
                type: 'static-wrapper',
                className: 'staticWrapperNoticer',
                label: '来源对象',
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
                    name: '${appName}',
                    className: 'staticWrapperEntityApp',
                    visibleOn: '${entityId}',
                  },
                  {
                    type: 'tag',
                    level: 'link',
                    name: 'entityVersion',
                    className: 'staticWrapperEntityVersion',
                    visibleOn: '${entityId}',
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
                      visibleOn: '${entityId}',
                    },
                  },
                  {
                    type: 'button',
                    label: '',
                    icon: quickEditIcon(),
                    level: 'link',
                    className: 'staticWrapperButton',
                    actionType: 'dialog',
                    dialog: addSourceObjDialog(sceneId)
                  }
                ]
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static-map',
                label: 'Mock变更通知',
                name: 'noticeFlag',
                map: ISTIMEOUTKEY,
                quickEdit: {
                  type: 'select',
                  label: 'Mock变更通知',
                  name: 'noticeFlag',
                  required: true,
                  maxLength: 100,
                  options: SCENE_IS_TIMEOUT,
                  ...SELECT_OPTIONS,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateMockSceneAmis(sceneId),
                      data: {
                        noticeFlag: '${noticeFlag}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑Mock变更通知成功');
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
                type: 'static-wrapper',
                className: 'staticWrapperNoticer',
                label: '关注人',
                body: [
                  {
                    type: 'each',
                    name: 'userList',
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
                                    const selectData = e?.context?.data?.userList
                                    console.log(selectData, "batchData")
                                    doAction({
                                      actionType: 'ajax',
                                      args: {
                                        api: {
                                          method: 'put',
                                          url: updateMockSceneAmis(sceneId),
                                          data: {
                                            noticer: selectData ? selectData : '',
                                          },
                                          adaptor(payload: any, res: any) {
                                            const { code, message: msg } = res;
                                            if (Number(code) === 10000) {
                                              doAction({
                                                actionType: 'reload',
                                                componentId: `mockSceneDetail_page`,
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
                            name: 'userList',
                            label: '关注人',
                            searchable: true,
                            multiple: true,
                            clearable: true,
                            // valuesNoWrap: true,
                            source: {
                              url: listOrgUsersPeople,
                              method: 'get',
                            },
                            valueField: 'userName',
                            labelField: 'userName',
                          },
                        ],
                      },
                    },
                  }
                ]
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
