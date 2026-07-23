/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-基本信息-编辑测试对象
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-26 17:39:07
 */
import './index.less'
import {message} from 'antd';
import {searchListApp, searchListEntity, updateCaseDetail, updateMockSceneAmis} from "@/service";
import {CASE_API_STATUS_OBJ, ENTITY_LIST} from "@/pages/case/constant";
import {formatRes} from "@/pages/task/utils";

export default (sceneId: any) => {
  return {
    id: 'add-source-obj-dialog',
    title: '来源对象',
    showErrorMsg: false,
    showCloseButton: true,
    className: 'add-test-obj-dialog-class-name',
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
                  const batchData = e?.context?.data?.selectedItem || [];
                  if (batchData.length > 0) {
                    const {entityApp, entityVersion, entityType, entityId} = batchData[0];
                    doAction({
                      actionType: 'ajax',
                      args: {
                        api: {
                          url: updateMockSceneAmis(sceneId),
                          method: 'put',
                          data: {
                            entityApp: entityApp,
                            entityVersion: entityVersion,
                            entityType: entityType,
                            entityId: entityId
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
                                componentId: 'add-source-obj-dialog',
                              });
                              // message.success(msg || '操作成功');
                            } else message.error(msg || '操作失败');
                            return {
                              status: Number(code) === 10000 ? 0 : code,
                              message: msg,
                              data: payload,
                            };
                          },
                        },
                      },
                    });
                  } else {
                    message.success('请选择数据！');
                  }
                }
              }
            ],
          },
        },
      },
    ],
    body: {
      type: 'crud',
      name: 'addTestObjCrud',
      id: 'addTestObjCrud',
      syncLocation: false,
      pickerMode: true,
      multiple: true,
      api: {
        method: 'post',
        url: searchListEntity,
        data: {
          app: '${app}',
          name: '${searchName}',
          type: '${type}',
          pageNum: '${page|default:1}',
          pageSize: '${perPage|default:10}',
        },
        adaptor: async (payload: any, res: any, apis: any) => {
          const newList = payload?.list?.map((item: any) => (
            {
              ...item,
              entityNameAndPath: item?.apiPath ? (item?.entityName ? (item?.entityName + '-' + item?.apiPath) : item?.apiPath) : item?.entityName,
            }));
          const payloads = {
            ...payload,
            list: newList,
          };
          return formatRes(
            {
              ...payloads,
              isLoad: false,
            },
            res,
          );
        }
      },
      data: {
        app: '${appName|default:undefined}',
        name: '${entityName|default:undefined}',
        searchName: '${entityPath|default:undefined}',
        type: '${entityType|default:1}',
        pageNum: '${page}',
        pageSize: '${perPage}',
        columnsApi: [
          {
            name: 'entityNameAndPath',
            label: '名称',
          },
          {
            name: 'apiMethod',
            label: '方法',
          },
          {
            name: 'entityVersion',
            label: '版本'
          },
          {
            name: 'apiStatus',
            label: '状态',
            type: 'map',
            map: CASE_API_STATUS_OBJ,
          }
        ]
      },
      maxKeepItemSelectionLength: 1,
      headerToolbar: [],
      bulkActions: [
      ],
      onEvent: {
        selectedChange: {
          actions: [
            {
              actionType: 'setValue',
              args: {
                value: {
                  selectedItem: '${selectedItems}'
                }
              }
            }
          ]
        }
      },
      filter: {
        title: '搜索',
        body: [
          {
            type: 'group',
            body: [
              {
                type: 'select',
                name: 'type',
                label: '类型',
                size: 'md',
                // value: 1,
                disabled: true,
                options: ENTITY_LIST,
              },
              {
                type: 'select',
                name: 'app',
                label: '应用',
                size: 'md',
                disabled: true,
                valuesNoWrap: true,
                source: {
                  url: searchListApp,
                  method: 'get',
                },
              },
              {
                type: 'input-text',
                name: 'searchName',
                label: '名称',
                clearable: true,
                size: 'md',
                disabled: true,
              }
            ]
          }
        ],
        actions: [
          {
            type: 'reset',
            label: '重置'
          },
          {
            type: 'submit',
            level: 'primary',
            label: '查询'
          }
        ]
      },
      columns: '${columnsApi}',
      alwaysShowPagination: true,
      footerToolbar: [
        {
          type: 'tpl',
          tpl: '共${total || 0}条',
          style: {
            marginRight: 10,
          },
        },
        {
          type: 'pagination',
          layout: 'pager,perPage,go',
        },
        'bulkActions'
      ],
    }

  }
}
