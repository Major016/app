/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  执行集-执行历史
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-05-22 11:39:07
 */
import React, {useState} from 'react';
import {useModel} from 'umi';
import '../caseSetList/index.less';
import {post} from '@/utils/request';
import {subCaseListSort} from "@/service/case";
import {splicingTaskNumber} from "@/pages/task/utils";
import {getCaseSetTaskList, listAllCaseSet, searchListApp} from "@/service";
import {TASK_TYPE_OBJ} from "@/pages/task/constant";
import {
  CASE_SET_RUN_STATUS_ENUM,
  CASE_SET_RUN_STATUS_STYLE_OBJ,
  TASK_TYPE_AMIS_ENUM
} from "@/pages/config/constant";
import {SELECT_OPTIONS} from "@/pages/case/constant";
import {getPreviousRoute} from "@/utils/route";

export const caseSetRunList = () => {
  const [isFirst, setIsFirst] = useState(true);
  const { searchData, setSearchData } = useModel('useSearchParams', (model) => {
    const fromBackPages = [
      '/dataSetTaskManagement/taskDetail',
    ];
    const path = getPreviousRoute()?.path;
    console.log(path, "path=====")
    /**
     * 监听路由变化，如果是从详情页返回，不清空搜索条件
     */
    return {
      searchData: fromBackPages.indexOf(path) !== -1 ? model?.searchData : {},
      setSearchData: model?.setSearchData,
    };
  });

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
            caseSetId: '${caseSetId}',
            appName: '${appName}',
            version: '${version}',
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
              appNameAndVersion: item?.appList,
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
        ],
        filter: {
          title: '',
          id: `execute_sub_case_history_list_service`,
          mode: 'horizontal',
          data: {},
          actions: [
            {
              type: 'reset',
              label: '重置'
            },
            {
              type: 'submit',
              level: 'primary',
              label: '查 询',
            },
          ],
          body: {
            type: 'group',
            body: [
              {
                type: 'input-text',
                name: 'caseName',
                label: '名称',
                placeholder: '请输入名称',
                columnRatio: 3,
              },
              {
                type: 'select',
                name: 'caseSetId',
                label: '执行集',
                searchable: true,
                labelField: 'name',
                valueField: 'id',
                placeholder: '请选择执行集',
                menuTpl:
                  "<div class='menuTpl'>${name}</div>",
                itemHeight: 64,
                valuesNoWrap: true,
                source: {
                  url: listAllCaseSet,
                  method: 'get',
                },
                ...SELECT_OPTIONS,
                columnRatio: 3,
              },
              {
                type: 'select',
                name: 'appName',
                label: '应用',
                placeholder: '请选择应用',
                clearable: true,
                multiple: false,
                source: {method: 'get', data: {}, url: searchListApp},
                labelField: 'appName',
                valueField: 'appName',
                enableDefaultIcon: false,
                searchable: true,
                ...SELECT_OPTIONS,
              },
              {
                type: 'input-text',
                name: 'version',
                label: '制品版本',
                placeholder: '请输入制品版本',
                columnRatio: 3,
              },
            ],
          },
        },
        columns: [
          {
            name: 'serialNumber',
            label: '编号',
            width: '30px',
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
            width: '160px',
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
            width: '250px'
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
