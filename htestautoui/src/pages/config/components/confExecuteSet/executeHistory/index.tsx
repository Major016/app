/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  执行集-执行历史
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-05-22 11:39:07
 */
import React, {useState} from 'react';
import {useModel} from 'umi';
import {message as Message} from 'antd';
import '../caseSetList/index.less';
import {post} from '@/utils/request';
import {subCaseListSort} from "@/service/case";
import {splicingTaskNumber} from "@/pages/task/utils";
import {caseSetRunManual, getCaseSetTaskList} from "@/service";
import {
 TASK_TYPE_OBJ
} from "@/pages/task/constant";
import {
  CASE_SET_RUN_STATUS_ENUM,
  CASE_SET_RUN_STATUS_STYLE_OBJ,
  TASK_TYPE_AMIS_ENUM
} from "@/pages/config/constant";

export const executeHistoryList = (caseSetId: number) => {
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
        id: 'execute_sub_case_history_list_service',
        className: 'crudCss',
        syncLocation: true,
        columnsTogglable: false,
        copyable: true,
        silentPolling: true,
        perPage:
          searchData[`/htestautoui/#/conf/caseSet/run/list`]?.perPage || 10,
        saveOrderApi: {
          method: 'post',
          url: subCaseListSort,
          requestAdaptor(payload: any) {
            return {
              ...payload,
              data: {
                id: caseSetId,
                subcaseSetIds: payload?.data?.ids.split(',')
              }
            }
          },
        },
        api: {
          method: 'post',
          url: getCaseSetTaskList,
          data: {
            name: '${caseName}',
            caseSetId: caseSetId,
            typeList: '${typeList?SPLIT(typeList,","):[]}',
            statusList: '${statusList?SPLIT(statusList,","):[]}',
            pageNum: isFirst
              ? searchData[`/htestautoui/#/conf/caseSet/run/list`]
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

            const newList = list?.map((item: any, index: number) => ({
              ...item,
              taskNumber: splicingTaskNumber(item?.taskId),
              serialNumber: index + 1,
              statusList: item?.status,
              typeList: item?.type,
              appNameAndVersion: item?.type === 'REGRESSION_CICD' ? item?.appName + ':' + item?.appVersion : item?.appList,
              totalCase: item?.total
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
            label: '手动触发',
            level: 'primary',
            tooltip: {
              content: '手动触发执行集！',
              placement: 'top',
              tooltipTheme: 'dark',
            },
            actionType: 'dialog',
            dialog: {
              title: '提示',
              showCloseButton: false,
              body: '确定手动触发执行集？',
              onEvent: {
                confirm: {
                  actions: [
                    {
                      actionType: 'custom',
                      script(context: any, doAction: any, e: any) {
                        doAction({
                          actionType: 'ajax',
                          args: {
                            api: {
                              url: caseSetRunManual(caseSetId),
                              method: 'post',
                              adaptor(payload: any, res: any) {
                                const { code, message: msg } = res;
                                if (Number(code) === 10000) {
                                  doAction({
                                    actionType: 'reload',
                                    componentId: 'execute_sub_case_history_list_service',
                                  });
                                  Message.success(msg || '请求成功');
                                } else Message.error(msg || '请求失败');
                                return {
                                  status: Number(code) === 10000 ? 0 : code,
                                  // message: msg,
                                  data: payload,
                                };
                              },
                            },
                          },
                        });
                      },
                    },
                  ],
                },
              },
            },
          },
          {
            type: 'search-box',
            name: 'caseName',
            className: 'searchWidth',
            clearable: true,
            placeholder: '请输入任务名称，模糊搜索',
            onEvent: {
              search: {
                actions: [
                  {
                    actionType: 'custom',
                    script(context: any, doAction: any, e: any) {
                      const {caseName} = e.data;
                      const {page, perPage} = e.data.__super.__super.__super;
                      setSearchData({
                        '/htestautoui/#/conf/caseSet/run/list': {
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
            name: 'serialNumber',
            label: '编号',
            width: '120px',
            fixed: 'left'
          },
          {
            name: 'taskName',
            label: '名称',
            type: 'tooltip-wrapper',
            // classNameExpr: 'tableClassNameExpr',
            width: '250px',
            // innerStyle: {
            //   maxWidth: `${230}px`,
            //   textOverflow: 'ellipsis',
            //   display: 'inline-block',
            //   overflow: 'hidden',
            //   whiteSpace: 'nowrap',
            //   marginTop: '7px',
            // },
            body: {
              type: 'tpl',
              tpl: `<a href="${window.location.origin}/htestautoui/#/task/detail/\${taskId}?activeTab=1" target="_blank">\${taskName}</a>`,
            },
            content: '${taskName || "-"}',
          },
          {
            name: 'typeList',
            label: '类型',
            type: 'mapping',
            width: '120px',
            headSearchable: {
              type: 'checkboxes',
              name: 'typeList',
              options: TASK_TYPE_AMIS_ENUM,
              label: false,
              inline: false,
            },
            map: TASK_TYPE_OBJ,
          },
          {
            name: 'statusList',
            label: '状态',
            type: 'mapping',
            headSearchable: {
              type: 'checkboxes',
              name: 'statusList',
              options: CASE_SET_RUN_STATUS_ENUM,
              label: false,
              inline: false,
            },
            itemSchema: {
              type: "tag",
              label: "${label}",
              color: "${color}"
            },
            map: CASE_SET_RUN_STATUS_STYLE_OBJ,
          },
          {
            name: 'appNameAndVersion',
            label: '应用制品'
          },
          {
            name: 'totalCase',
            label: '用例总数'
          },
          {
            name: 'success',
            label: '成功数'
          },
          {
            name: 'fail',
            label: '失败数'
          },
          {
            name: 'startAt',
            label: '开始时间',
            type: 'date',
            valueFormat: 'x',
            format: 'YYYY-MM-DD HH:mm:ss',
            width: '150px'
          },
          {
            name: 'duration',
            label: '执行耗时(秒)',
            fixed: 'right'
          }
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
