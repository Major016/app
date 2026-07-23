/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-子用例执列表
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-11 11:39:07
 */
import React, {useState} from 'react';
import {useModel} from 'umi';

import '../index.less';
import { message } from 'antd';
import {post} from '@/utils/request';
import { batchDeleteSubCase, getSubCaseList, subCaseListSort} from "@/service/case";
import {splicingCaseNumber} from "@/pages/task/utils";
import {CASE_ENTITY_TYPE_OBJ} from "@/pages/case/constant";
import AddCaseModel from "@/pages/case/components/model/addCaseModel";
import addSubCaseDialog from "@/pages/case/components/dialog/addSubCaseDialog";
import {
  TASK_CASE_STATUS_OBJ,
} from "@/pages/task/constant";


export const subCaseList = (caseId: number) => {
  const [isFirst, setIsFirst] = useState(true);
  const [open, setOpen] = useState<boolean>(false);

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
        id: 'sub_case_list_service',
        className: 'crudCss',
        syncLocation: true,
        columnsTogglable: false,
        copyable: true,
        // pickerMode: true,
        // multiple: true,
        draggable: true,
        // interval: 5000,
        silentPolling: true,
        perPage:
          searchData['/htestautoui/#/case/sub/list']?.perPage || 10,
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
          url: getSubCaseList,
          data: {
            caseTypeList: '${caseTypeList?SPLIT(caseTypeList,","):[]}',
            runEnvList: '${runEnvList?SPLIT(runEnvList,","):[]}',
            runStatusList: '${runStatusList?SPLIT(runStatusList,","):[]}',
            id: caseId,
            taskId: '${taskId}',
            pageNum: isFirst
              ? searchData['/htestautoui/#/case/sub/list']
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
              caseName: item?.name,
              caseId: splicingCaseNumber(item?.id),
              entityTypeCode: item?.entityType,
              entityType: CASE_ENTITY_TYPE_OBJ[item?.entityType],
              statusList: TASK_CASE_STATUS_OBJ[item?.status],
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
            label: '新增',
            rightIcon: 'fa fa-plus-square-o',
            level: 'primary',
            tooltip: {
              content: '添加用例至子用例列表末尾！',
              placement: 'top',
              tooltipTheme: 'dark',
            },
            // actionType: 'dialog',
            // dialog: AddCaseModel(),
            onEvent: {
              click: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any) => {
                      setOpen(true);
                    },
                  },
                ]
              }
            }
          },
          {
            type: 'button',
            label: '复制',
            rightIcon: 'fa fa-files-o',
            level: 'primary',
            tooltip: {
              content: '复制用例至子用例列表末尾！',
              placement: 'top',
              tooltipTheme: 'dark',
            },
            actionType: 'dialog',
            dialog: addSubCaseDialog(caseId)
            // dialog: AddCaseModel(),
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
            classNameExpr: 'tableClassNameExpr',
            width: '200px',
            innerStyle: {
              maxWidth: `${180}px`,
              textOverflow: 'ellipsis',
              display: 'inline-block',
              overflow: 'hidden',
              whiteSpace: 'nowrap',
              marginTop: '7px',
            },
            body: {
              type: 'tpl',
              // tpl: `<a href="${window.location.origin}/htestautoui/#/case/detail/\${taskId}/\${parentCaseId}/3/\${id}/\${entityTypeCode}">\${name}</a>`,
              tpl: `<a href="${window.location.origin}/htestautoui/#\${IF(!!taskId,"/case/detail/"+\${taskId}+"/"+\${parentCaseId}+"/3/"+\${id}+"/"+\${entityTypeCode},"/assets/case/detail/"+\${parentCaseId}+"/3/"+\${id}+"/"+\${entityTypeCode})}">\${name}</a>`,
            },
            content: '${name || "-"}',
          },
          // {
          //   name: 'name',
          //   label: '标题',
          //   type: 'wrapper',
          //   body: {
          //     type: 'tooltip-wrapper',
          //     content: '${name || "-"}',
          //     tooltipStyle: {
          //       maxWidth: 460,
          //       whiteSpace: 'break-spaces',
          //     },
          //     body: [
          //       {
          //         type: 'tpl',
          //         tpl: `<a href="${window.location.origin}/htestautoui/#/case/detail/\${taskId}/\${parentCaseId}/3/\${id}">\${name}</a>`,
          //       },
          //     ],
          //   },
          // },
          {
            name: 'entityType',
            label: '测试对象',
            // width: '300px',
            type: 'mapping',
            map: {
              'API': "<div><span class=\"EntityAppExpr\">${entityApp}</span><span class=\"EntityTypeExpr\">" +
                "${entityType}</span><span class=\"EntityVersionExpr\">${entityVersion}</span>${entityName}</div>",
              '*': "<div><span class=\"EntityAppExpr\">${entityApp}</span><span class=\"EntityTypeExpr\">" +
                "${entityType}</span>${entityName}</div>"
            }
          },
          {
            name: 'statusList',
            label: '状态',
            type: 'mapping',
            map: {
              '待维护': "<div><span class=\"EntityVersionExpr\">${statusList}</span></div>",
              '*': "<div>${statusList}</div>"
            },
          },
          // {
          //   name: 'statusList',
          //   label: '状态',
          //   type: 'mapping',
          //   map: TASK_CASE_STATUS_OBJ,
          // },
          {
            type: 'operation',
            label: '操作',
            width: '60px',
            fixed: 'right',
            buttons: [
              // TODO 暂时不加
              // {
              //   type: 'button',
              //   icon: 'fa fa-copy',
              //   level: 'link',
              //   actionType: 'dialog',
              //   tooltip: {
              //     content: '复制',
              //     placement: 'top',
              //     tooltipTheme: 'dark',
              //   },
              //   dialog: {
              //     title: '提示',
              //     showCloseButton: false,
              //     body: '确认复制当前子用例并添加至末尾吗？',
              //     onEvent: {
              //       confirm: {
              //         actions: [
              //           {
              //             actionType: 'custom',
              //             script(context: any, doAction: any, e: any) {
              //               const newSelectFeatures = mergeFeatureGroupList(
              //                 newItems,
              //                 featureGroups,
              //               );
              //               console.log(e?.data?.id)
              //             },
              //           },
              //           {
              //             actionType: 'reload',
              //             componentId: 'sub_case_list_service',
              //           }
              //         ],
              //       },
              //     },
              //   },
              // },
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
                  body: '确认删除当前子用例吗？\r 请慎重操作，系统不支持恢复！',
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
                                  url: batchDeleteSubCase(caseId),
                                  method: 'post',
                                  data: [e?.data?.id],
                                  adaptor(payload: any, res: any) {
                                    const { code, message: msg } = res;
                                    if (Number(code) === 10000) {
                                      doAction({
                                        actionType: 'reload',
                                        componentId: 'sub_case_list_service',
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
        type: 'custom',
        component(props: any) {
          const {data} = props;
          return (
            <AddCaseModel
              open={open}
              caseId={caseId}
              setOpen={(open) => setOpen(open)}
            />
          );
        },
      },
    ],
  };
};
