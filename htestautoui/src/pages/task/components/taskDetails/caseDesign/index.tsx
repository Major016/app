/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务模块-用例设计
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-23 11:39:07
 */
import React, {useState} from 'react';
import { message } from 'antd';
import {useModel} from 'umi';

import './index.less';

import {post} from '@/utils/request';
import {getTaskCaseDesignList} from "@/service/task";
import {
  btnStyle, TASK_CASE_ENTITY_TYPE_OBJ,
  TASK_CASE_NATURE_ENUM, TASK_CASE_NATURE_OBJ,
  TASK_CASE_PRIORITY_ENUM, TASK_CASE_PRIORITY_OBJ,
  TASK_CASE_STATUS_ENUM, TASK_CASE_STATUS_OBJ,
  TASK_CASE_TYPE_ENUM, TASK_CASE_TYPE_OBJ
} from "@/pages/task/constant";
import {splicingCaseNumber} from "@/pages/task/utils";
import {batchEditCaseStatus, confExecuteDelete} from "@/service";

export const caseDesign = (taskId: any) => {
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
        name: 'caseDesign',
        id: 'task_case_design_service',
        className: 'crudCss',
        syncLocation: true,
        columnsTogglable: false,
        copyable: true,
        multiple: true,
        pickerMode: true,
        silentPolling: true,
        perPage:
          searchData['/htestautoui/#/task/case/list']?.perPage || 10,
        api: {
          method: 'post',
          url: getTaskCaseDesignList,
          data: {
            typeList: '${typeList?SPLIT(typeList,","):[]}',
            statusList: '${statusList?SPLIT(statusList,","):[]}',
            natureList: '${natureList?SPLIT(natureList,","):[]}',
            priorityList: '${priorityList?SPLIT(priorityList,","):[]}',
            taskId: taskId,
            name: '${caseName}',
            pageNum: isFirst
              ? searchData['/htestautoui/#/task/case/list']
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
              entityTypes: item?.entityType,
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
            label: '批量维护',
            rightIcon: 'fa fa-pencil-square-o',
            level: 'primary',
            actionType: 'dialog',
            tooltip: {
              content: '批量维护',
              placement: 'top',
              tooltipTheme: 'dark',
            },
            dialog: {
              title: '设置用例状态',
              showCloseButton: false,
              body: '确认设置选择的用例状态为已维护吗？',
              onEvent: {
                confirm: {
                  actions: [
                    {
                      actionType: 'custom',
                      script(_: any, doAction: any, e: any) {
                        const selectItems = e?.data?.__super.__super.__super.selectedItems;
                        if (selectItems && selectItems.length > 0) {
                          const selectIds = selectItems.map((item: any) => item?.id)
                          console.log(selectIds, "selectIds")
                          doAction({
                            actionType: 'ajax',
                            args: {
                              api: {
                                url: batchEditCaseStatus,
                                method: 'post',
                                data: {
                                  ids: selectIds,
                                  status: 2,
                                  taskId: taskId
                                },
                                adaptor(payload: any, res: any) {
                                  const { code, message: msg } = res;
                                  if (Number(code) === 10000) {
                                    doAction({
                                      actionType: 'reload',
                                      componentId: 'task_case_design_service',
                                    });
                                    message.success(msg || '更新成功');
                                  } else message.error(msg || '更新失败');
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
            fixed: 'left'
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
            body: {
              type: 'tpl',
              tpl: `<a href="${window.location.origin}/htestautoui/#\${IF(type===1,"/case/detail/${taskId}/"+\${id}+"/1/"+\${entityType},"/case/detail/${taskId}/"+\${id}+"/2/"+\${entityType})}">\${name}</a>`,
              // tpl: `<a href="${window.location.origin}/htestautoui/#/case/detail/\${taskId}/\${id}/\${type}/\${entityType}">\${name}</a>`,
            },
            content: '${name || "-"}',
          },
          // {
          //   name: 'name',
          //   label: '标题',
          //   type: 'wrapper',
          //   width: '200px',
          //   body: {
          //     type: 'tooltip-wrapper',
          //     content: '${name || "-"}',
          //     tooltipStyle: {
          //       maxWidth: 180,
          //       whiteSpace: 'break-spaces',
          //     },
          //     body: [
          //       {
          //         type: 'tpl',
          //         tpl: `<a href="${window.location.origin}/htestautoui/#\${IF(type===1,"/case/detail/${taskId}/"+\${id}+"/1","/case/detail/${taskId}/"+\${id}+"/2")}">\${name}</a>`,
          //       },
          //       // type: 'button',
          //       // label: '${name || "-"}',
          //       // actionType: 'url',
          //       // level: 'link',
          //       // style: btnStyle,
          //       // url: `${window.location.origin}/htestautoui/#\${IF(type===1,"/case/detail/${taskId}/"+\${id}+"/1","/case/detail/${taskId}/"+\${id}+"/2")}`,
          //       // blank: false,
          //    ],
          //   },
          // },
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
            name: 'entityTypes',
            label: '测试对象',
            type: 'mapping',
            map: TASK_CASE_ENTITY_TYPE_OBJ,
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
            width: '150px',
            fixed: 'right'
          }
        ],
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
        ],
        source: '${list}',
      },
    ],
  };
};
