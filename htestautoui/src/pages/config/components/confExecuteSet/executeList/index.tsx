/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  执行集-执行列表
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-05-22 11:39:07
 */
import React, {useState} from 'react';
import {history, useModel} from 'umi';

import '../caseSetList/index.less';
import {message} from 'antd';
import {post} from '@/utils/request';
import {subCaseListSort} from "@/service/case";
import {splicingCaseNumber} from "@/pages/task/utils";
import {confExecuteBatchEnable, confExecuteDelete, confExecuteEnable, confExecuteList} from "@/service";
import {
  TASK_CASE_NATURE_ENUM, TASK_CASE_NATURE_OBJ, TASK_CASE_PRIORITY_ENUM, TASK_CASE_PRIORITY_OBJ,
  TASK_CASE_STATUS_ENUM,
  TASK_CASE_STATUS_OBJ,
  TASK_CASE_TYPE_ENUM, TASK_CASE_TYPE_OBJ
} from "@/pages/task/constant";
import attachCase from "@/pages/config/components/dialog/attachCase";

export const executeList = (caseId: number) => {
  const [isFirst, setIsFirst] = useState(true);
  const {searchData, setSearchData} = useModel(
    'useSearchParams',
    (model) => ({
      searchData: model.searchData,
      setSearchData: model.setSearchData,
    }),
  );

  return {
    type: 'container',
    body: [
      {
        type: 'crud',
        name: 'subCaseList',
        id: 'execute_sub_case_list_service',
        className: 'crudCss',
        syncLocation: true,
        columnsTogglable: false,
        copyable: true,
        multiple: true,
        pickerMode: true,
        silentPolling: true,
        perPage:
          searchData[`/htestautoui/#/conf/caseSet/case/list/${caseId}`]?.perPage || 10,
        saveOrderApi: {
          method: 'post',
          url: subCaseListSort,
          requestAdaptor(payload: any) {
            return {
              ...payload,
              data: {
                id: caseId,
                subCaseIds: payload?.data?.ids.split(',')
              }
            }
          },
        },
        api: {
          method: 'post',
          url: confExecuteList(caseId),
          data: {
            typeList: '${typeList?SPLIT(typeList,","):[]}',
            statusList: '${statusList?SPLIT(statusList,","):[]}',
            natureList: '${natureList?SPLIT(natureList,","):[]}',
            priorityList: '${priorityList?SPLIT(priorityList,","):[]}',
            name: '${caseName}',
            id: caseId,
            pageNum: isFirst
              ? searchData[`/htestautoui/#/conf/caseSet/case/list/${caseId}`]
              ?.page || 1
              : '${page}',
            pageSize: '${perPage}',
          },
          tdata: {},
          adaptor: async (payload: any, res: any, api: any) => {
            setIsFirst(false);
            const {list, total, pageNum} = payload;
            const {code} = res;
            let isHasInit = false;

            const newList = list?.map((item: any) => ({
              ...item,
              typeList: item?.type,
              statusList: item?.status,
              natureList: item?.nature,
              priorityList: item?.priority,
              caseName: item?.name,
              caseId: splicingCaseNumber(item?.id)
            }));

            return {
              newList,
              total,
              page: pageNum,
              isHasInit,
            };
          },
        },
        messages: {
          failed: '获取数据失败',
        },
        headerToolbar: [
          {
            type: 'button',
            label: '添加',
            rightIcon: 'fa fa-plus-square-o',
            level: 'primary',
            tooltip: {
              content: '添加用例至子用例列表末尾！',
              placement: 'top',
              tooltipTheme: 'dark',
            },
            actionType: 'dialog',
            dialog: attachCase(caseId),
          },
          {
            type: 'button',
            label: '删除',
            rightIcon: 'fa fa-trash-o',
            level: 'primary',
            actionType: 'dialog',
            tooltip: {
              content: '删除',
              placement: 'top',
              tooltipTheme: 'dark',
            },
            dialog: {
              title: '提示',
              showCloseButton: false,
              body: '确认删除选择的用例吗？\r 请慎重操作，系统不支持恢复！',
              onEvent: {
                confirm: {
                  actions: [
                    {
                      actionType: 'custom',
                      script(_: any, doAction: any, e: any) {
                        const selectItems = e?.data?.__super.__super.__super.selectedItems;
                        if (selectItems && selectItems.length > 0) {
                          const selectIds = selectItems.map((item: any) => item?.id)
                          doAction({
                            actionType: 'ajax',
                            args: {
                              api: {
                                url: confExecuteDelete(caseId),
                                method: 'post',
                                data: selectIds,
                                adaptor(payload: any, res: any) {
                                  const {code, message: msg} = res;
                                  if (Number(code) === 10000) {
                                    doAction({
                                      actionType: 'reload',
                                      componentId: 'execute_sub_case_list_service',
                                    });
                                    message.success(msg || '删除成功');
                                  } else message.error(msg || '删除失败');
                                  return {
                                    status: Number(code) === 10000 ? 0 : code,
                                    // message: msg,
                                    data: payload,
                                  };
                                },
                              },
                            },
                          });
                        } else {
                          message.warning("请选择用例！")
                        }
                      }
                    },
                  ],
                },
              },
            }
          },
          {
            type: 'button',
            label: '批量启用/禁用',
            // rightIcon: 'fa fa-trash-o',
            level: 'primary',
            actionType: 'dialog',
            tooltip: {
              content: '批量启用/禁用用例',
              placement: 'top',
              tooltipTheme: 'dark',
            },
            dialog: {
              title: '提示',
              showCloseButton: false,
              body: '确认批量启用/禁用选择的用例吗？ \r 请慎重操作！',
              onEvent: {
                confirm: {
                  actions: [
                    {
                      actionType: 'custom',
                      script(_: any, doAction: any, e: any) {
                        const selectItems = e?.data?.__super.__super.__super.selectedItems;
                        if (selectItems && selectItems.length > 0) {
                          const selectIds = selectItems.map((item: any) => item?.caseSetDetailId)
                          doAction({
                            actionType: 'ajax',
                            args: {
                              api: {
                                url: confExecuteBatchEnable(caseId),
                                method: 'post',
                                data: selectIds,
                                adaptor(payload: any, res: any) {
                                  const {code, message: msg} = res;
                                  if (Number(code) === 10000) {
                                    doAction({
                                      actionType: 'reload',
                                      componentId: 'execute_sub_case_list_service',
                                    });
                                    message.success(msg || '批量操作成功');
                                  } else message.error(msg || '批量操作失败');
                                  return {
                                    status: Number(code) === 10000 ? 0 : code,
                                    // message: msg,
                                    data: payload,
                                  };
                                },
                              },
                            },
                          });
                        } else {
                          message.warning("请选择用例！")
                        }
                      }
                    },
                  ],
                },
              },
            }
          },
          {
            type: 'search-box',
            name: 'caseName',
            className: 'searchWidth',
            clearable: true,
            placeholder: '请输入用例ID或标题，模糊搜索',
            onEvent: {
              search: {
                actions: [
                  {
                    actionType: 'custom',
                    script(context: any, doAction: any, e: any) {
                      const {caseName} = e.data;
                      const {page, perPage} = e.data.__super.__super.__super;
                      setSearchData({
                        '/htestautoui/#/task/case/list': {
                          caseName,
                          page: page ?? 1,
                          perPage: perPage ?? 10,
                        },
                      });
                    },
                  },
                ],
              },
            },
          },
        ],
        columns: [
          {
            name: 'caseId',
            label: '编号',
            width: '120px',
          },
          {
            name: 'name',
            label: '名称',
            type: 'tooltip-wrapper',
            // classNameExpr: 'tableClassNameExpr',
            width: '250px',
            // innerStyle: {
            //   maxWidth: `${180}px`,
            //   textOverflow: 'ellipsis',
            //   display: 'inline-block',
            //   overflow: 'hidden',
            //   whiteSpace: 'nowrap',
            //   marginTop: '7px',
            // },
            // body: {
            //   type: 'tpl',
            //   tpl: `<a href="${window.location.origin}/htestautoui/#/case/detail/\${taskId}/\${parentCaseId}/3/\${id}"  target="_blank">\${name}</a>`,
            // },
            content: '${name || "-"}',
          },
          {
            name: 'typeList',
            label: '类型',
            type: 'mapping',
            width: '80px',
            headSearchable: {
              type: 'checkboxes',
              name: 'typeList',
              options: TASK_CASE_TYPE_ENUM,
              label: false,
              inline: false,
            },
            map: TASK_CASE_TYPE_OBJ,
          },
          {
            name: 'statusList',
            label: '状态',
            type: 'mapping',
            headSearchable: {
              type: 'checkboxes',
              name: 'statusList',
              options: TASK_CASE_STATUS_ENUM,
              label: false,
              inline: false,
            },
            map: TASK_CASE_STATUS_OBJ,
          },
          {
            name: 'natureList',
            label: '性质',
            type: 'mapping',
            headSearchable: {
              type: 'checkboxes',
              name: 'natureList',
              options: TASK_CASE_NATURE_ENUM,
              label: false,
              inline: false,
            },
            map: TASK_CASE_NATURE_OBJ
          },
          {
            name: 'priorityList',
            label: '用例等级',
            type: 'mapping',
            headSearchable: {
              type: 'checkboxes',
              name: 'priorityList',
              options: TASK_CASE_PRIORITY_ENUM,
              label: false,
              inline: false,
            },
            map: TASK_CASE_PRIORITY_OBJ
          },
          {
            name: 'scopeName',
            label: '模块',
            width: '200px',
            type: 'tooltip-wrapper',
            innerStyle: {
              maxWidth: `${180}px`,
              textOverflow: 'ellipsis',
              display: 'inline-block',
              overflow: 'hidden',
              whiteSpace: 'nowrap',
              marginTop: '7px',
            },
            body: '${scopeName || "-"}',
            content: '${scopeName || "-"}',
          },
          {
            name: 'owner',
            label: '负责人',
            width: '100px'
          },
          {
            name: 'updatedAt',
            label: '更新时间',
            type: 'date',
            valueFormat: 'x',
            format: 'YYYY-MM-DD HH:mm:ss',
            width: '150px'
          },
          {
            name: 'enable',
            label: '启用/禁用',
            quickEdit:
              {
                mode: 'inline',
                type: 'switch',
                onText: '启用',
                offText: '禁用',
                saveImmediately: false,
                onEvent: {
                  change: {
                    actions: [
                      {
                        actionType: 'custom',
                        script(_: any, doAction: any, e: any) {
                          doAction({
                            actionType: 'ajax',
                            args: {
                              api: {
                                url: confExecuteEnable(e?.data?.caseSetDetailId),
                                method: 'get',
                                adaptor(payload: any, res: any) {
                                  const {code, message: msg} = res;
                                  if (Number(code) === 10000) {
                                    doAction({
                                      actionType: 'reload',
                                      componentId: 'execute_sub_case_list_service',
                                    });
                                    message.success(msg || '操作成功');
                                  } else message.error(msg || '操作失败');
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
                    ],
                  },
                },
              }
          },
          {
            type: 'operation',
            label: '操作',
            width: '60px',
            fixed: 'right',
            buttons: [
              {
                type: 'button',
                label: '删除',
                level: 'link',
                actionType: 'dialog',
                tooltip: {
                  content: '删除',
                  placement: 'top',
                  tooltipTheme: 'dark',
                },
                dialog: {
                  title: '提示',
                  showCloseButton: false,
                  body: '确认删除当前用例吗？\r 请慎重操作，系统不支持恢复！',
                  onEvent: {
                    confirm: {
                      actions: [
                        {
                          actionType: 'custom',
                          script(_: any, doAction: any, e: any) {
                            doAction({
                              actionType: 'ajax',
                              args: {
                                api: {
                                  url: confExecuteDelete(caseId),
                                  method: 'post',
                                  data: [e?.data?.id],
                                  adaptor(payload: any, res: any) {
                                    const {code, message: msg} = res;
                                    if (Number(code) === 10000) {
                                      doAction({
                                        actionType: 'reload',
                                        componentId: 'execute_sub_case_list_service',
                                      });
                                      message.success(msg || '删除成功');
                                    } else message.error(msg || '删除失败');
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
                      ],
                    },
                  },
                }
              },
            ],
          },
        ],
        alwaysShowPagination: false,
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
        ],
        source: '${list}',
      },
    ],
  };
};
