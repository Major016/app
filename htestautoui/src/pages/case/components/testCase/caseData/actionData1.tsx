/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-前后置动作
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-11 11:11:07
 */
import React, {useState} from 'react';
import {useModel} from 'umi';

import '../index.less';
import { message } from 'antd';
import {post} from '@/utils/request';
import {
  batchDeleteCaseDataAction,
  batchDeleteSubCase,
  getCaseDataActionList, setCaseDataActionSort,
} from "@/service/case";
import {
  CASE_DATA_AFTER_ACTION_TRIGGER_MODEL_OBJ,
  CASE_DATA_PRE_ACTION_TYPE_OBJ,
} from "@/pages/case/constant";
import AddPreActionDialog from "@/pages/case/components/dialog/addPreActionDialog/addPreActionDialog";
import AddActionModel from "@/pages/case/components/model/addActionModel";
import AmisPassValueModel from "@/pages/case/components/model/amisPassValueModel";

export const ActionData = (props: any, setLoading: any) => {
  const { caseId } = props;
  const [isFirst, setIsFirst] = useState(true);
  const [actionOpen, setActionOpen] = useState<boolean>(false);
  const [clickCategory, setClickCategory] = useState(1);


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
        name: 'CaseDataPreActionList',
        id: 'case_data_pre_action_service',
        className: 'crudCss',
        syncLocation: true,
        columnsTogglable: false,
        copyable: true,
        draggable: true,
        silentPolling: true,
        perPage:
          searchData['/htestautoui/#/case/action/list']?.perPage || 10,
        saveOrderApi: {
          method: 'post',
          url: setCaseDataActionSort,
          requestAdaptor(payload: any) {
            return {
              ...payload,
              data: {
                ids: payload?.data?.ids.split(',')
              }
            }
          },
        },
        api: {
          method: 'post',
          url: getCaseDataActionList,
          data: {
            caseId: caseId,
            category: 1,
            pageNum: isFirst
              ? searchData['/htestautoui/#/case/action/list']
              ?.page || 1
              : '${page}',
            pageSize: '${perPage}',
          },
          tdata: {},
          requestAdaptor(payload: any) {
            setLoading(true);
            return payload;
          },
          adaptor: async (payload: any, res: any, api: any) => {
            setIsFirst(false);
            setLoading(false);
            const {list, total, pageNum} = payload;
            const {code} = res;
            let isHasInit = false;
            const newList = list?.map((item: any, index: any) => ({
              ...item,
              serialNumber: index + 1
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
            type: 'tpl',
            tpl: `前置动作：`,
          },
          {
            type: 'button',
            // label: '新增',
            rightIcon: 'fa fa-plus-square-o',
            level: 'link',
            tooltip: {
              content: '添加前置动作',
              placement: 'top',
              tooltipTheme: 'dark',
            },
            onEvent: {
              click: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any) => {
                      setClickCategory(1)
                      setActionOpen(true);
                    },
                  },
                ]
              }
            }
          },
        ],
        columns: [
          {
            name: 'serialNumber',
            label: '序号',
            width: '50px',
          },
          {
            name: 'name',
            label: '标题',
            width: '200px',
            classNameExpr: 'tableClassNameExpr',
            onEvent: {
              click: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      const record = context?.props?.data
                        doAction({
                          actionType: 'setValue',
                          componentId: 'custom_action_model',
                          args: {
                            value: {
                              actionCurrentRecord: record
                            },
                          },
                        });
                        setClickCategory(1)
                        setActionOpen(true);
                    },
                  },
                ]
              }
            }
          },
          {
            name: 'type',
            label: '类型',
            type: 'mapping',
            width: '120px',
            map: CASE_DATA_PRE_ACTION_TYPE_OBJ,
          },
          {
            name: 'datasourceName',
            label: '数据源/数据服务',
            width: '160px',
          },
          {
            name: 'executeTime',
            label: '执行次数',
            width: '120px',
          },
          {
            type: 'operation',
            label: '操作',
            width: '60px',
            fixed: 'right',
            buttons: [
              {
                type: 'button',
                icon: 'fa fa-trash-o',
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
                  body: '确认删除该条数据吗？\r 请慎重操作，系统不支持恢复！',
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
                                  url: batchDeleteCaseDataAction(e?.data?.id),
                                  method: 'delete',
                                  adaptor(payload: any, res: any) {
                                    const { code, message: msg } = res;
                                    if (Number(code) === 10000) {
                                      doAction({
                                        actionType: 'reload',
                                        componentId: 'case_data_pre_action_service',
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
      {
        type: 'crud',
        name: 'CaseDataAfterActionList',
        id: 'case_data_after_action_service',
        className: 'crudCss',
        syncLocation: true,
        columnsTogglable: false,
        copyable: true,
        draggable: true,
        silentPolling: true,
        perPage:
          searchData['/htestautoui/#/case/action/list']?.perPage || 10,
        saveOrderApi: {
          method: 'post',
          url: setCaseDataActionSort,
          requestAdaptor(payload: any) {
            return {
              ...payload,
              data: {
                ids: payload?.data?.ids.split(',')
              }
            }
          },
        },
        api: {
          method: 'post',
          url: getCaseDataActionList,
          data: {
            caseId: caseId,
            category: 2,
            pageNum: isFirst
              ? searchData['/htestautoui/#/case/action/list']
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
            const newList = list?.map((item: any, index: any) => ({
              ...item,
              serialNumber: index + 1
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
            type: 'tpl',
            tpl: `后置动作：`,
          },
          {
            type: 'button',
            // label: '新增',
            rightIcon: 'fa fa-plus-square-o',
            level: 'link',
            tooltip: {
              content: '添加后置动作',
              placement: 'top',
              tooltipTheme: 'dark',
            },
            // actionType: 'dialog',
            // dialog: AddPreActionDialog(caseId, '2'),
            onEvent: {
              click: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any) => {
                      setClickCategory(2)
                      setActionOpen(true);
                    },
                  },
                ]
              }
            }
          },
        ],
        columns: [
          {
            name: 'serialNumber',
            label: '序号',
            width: '50px',
          },
          {
            name: 'name',
            label: '标题',
            width: '200px',
            classNameExpr: 'tableClassNameExpr',
            onEvent: {
              click: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      const record = context?.props?.data
                      doAction({
                        actionType: 'setValue',
                        componentId: 'custom_action_model',
                        args: {
                          value: {
                            actionCurrentRecord: record
                          },
                        },
                      });
                      setClickCategory(2);
                      setActionOpen(true);
                    },
                  },
                ]
              }
            }
          },
          {
            name: 'type',
            label: '类型',
            type: 'mapping',
            width: '120px',
            map: CASE_DATA_PRE_ACTION_TYPE_OBJ,
          },
          {
            name: 'datasourceName',
            label: '数据源/数据服务',
            width: '160px',
          },
          {
            name: 'executeTime',
            label: '执行次数',
            width: '120px',
          },
          {
            name: 'triggerMode',
            label: '执行时机',
            type: 'mapping',
            width: '120px',
            map: CASE_DATA_AFTER_ACTION_TRIGGER_MODEL_OBJ,
          },
          {
            type: 'operation',
            label: '操作',
            width: '60px',
            fixed: 'right',
            buttons: [
              {
                type: 'button',
                icon: 'fa fa-trash-o',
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
                  body: '确认删除该条数据吗？\r 请慎重操作，系统不支持恢复！',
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
                                  url: batchDeleteCaseDataAction(e?.data?.id),
                                  method: 'delete',
                                  adaptor(payload: any, res: any) {
                                    const { code, message: msg } = res;
                                    if (Number(code) === 10000) {
                                      doAction({
                                        actionType: 'reload',
                                        componentId: 'case_data_after_action_service',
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
      // {
      //   type: 'custom',
      //   component(props: any) {
      //     const {data} = props;
      //     return (
      //       <AddPreActionModel
      //         preOpen={preOpen}
      //         caseId={caseId}
      //         setPreOpen={(preOpen) => setPreOpen(preOpen)}
      //       />
      //     );
      //   },
      // },
      {
        type: 'service',
        id: 'custom_action_model',
        body: {
          type: 'custom',
          component(props: any) {
            const {data} = props;
            console.log(data, "custom_action_model")
            return (
              <AddActionModel
                actionOpen={actionOpen}
                caseId={caseId}
                setActionOpen={setActionOpen}
                clickCategory={clickCategory}
                currentRecord={data?.actionCurrentRecord}
              />
            );
          },
        },
      }
    ],
  };
};
