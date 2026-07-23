/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务模块-用例执行
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-27 11:39:07
 */
import React, {useState} from 'react';
import {useModel} from 'umi';

import '../caseDesign/index.less';

import {post} from '@/utils/request';
import {getTaskCaseTestingList} from "@/service/task";
import {
  TASK_CASE_RUN_ENV_ENUM,
  TASK_CASE_RUN_STATUS_ENUM,
  TASK_CASE_RUN_STATUS_OBJ,
  TASK_CASE_TYPE_ENUM,
  TASK_CASE_TYPE_OBJ
} from "@/pages/task/constant";
import {splicingCaseNumber} from "@/pages/task/utils";
import CaseRunDialog from '../components/dialog/caseRunDialog';

export const caseTesting = (taskId: any) => {
  const [isFirst, setIsFirst] = useState(true);

  const { searchData, setSearchData } = useModel(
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
        id: 'task_case_testing_service',
        className: 'crudCss',
        syncLocation: true,
        columnsTogglable: false,
        copyable: true,
        pickerMode: true,
        multiple: true,
        stopAutoRefreshWhen: '${activeTab !=="3"}',
        interval: 5000,
        silentPolling: true,
        perPage:
          searchData['/htestautoui/#/task/case/run/latest']?.perPage || 10,
        api: {
          method: 'post',
          url: getTaskCaseTestingList,
          data: {
            caseTypeList: '${caseTypeList?SPLIT(caseTypeList,","):[]}',
            runEnvList: '${runEnvList?SPLIT(runEnvList,","):[]}',
            runStatusList: '${runStatusList?SPLIT(runStatusList,","):[]}',
            taskId: taskId,
            name: '${caseName}',
            pageNum: isFirst
              ? searchData['/htestautoui/#/task/case/run/latest']
              ?.page || 1
              : '${page}',
            pageSize: '${perPage}',
          },
          tdata: {},
          adaptor: async (payload: any, res: any, api: any) => {
            setIsFirst(false);
            const {list, total, pageNum} = payload;
            let isHasInit = false;

            const newList = list?.map((item: any) => ({
              ...item,
              caseTypeList: item?.caseType,
              runEnvList: item?.runEnv,
              runStatusList: item?.runStatus,
              caseName: item?.name,
              caseId: splicingCaseNumber(item?.caseId),
              caseNumber: item?.caseId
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
            label: '执行',
            rightIcon: 'fa fa-play',
            level: 'primary',
            tooltip: {
              content: '不勾选执行全部用例，勾选则执行选择的用例！',
              placement: 'top',
              tooltipTheme: 'dark',
            },
            actionType: 'dialog',
            dialog: CaseRunDialog(taskId, 'all'),
          },
          {
            type: 'button',
            label: '停止',
            rightIcon: 'fa fa-stop',
            level: 'secondary',
            tooltip: {
              content: '不勾选停止全部用例，勾选则停止选择的用例！',
              placement: 'top',
              tooltipTheme: 'dark',
            },
            actionType: 'dialog',
            dialog: {
              title: '提示',
              showCloseButton: false,
              body: '是否立即停止已经在执行的用例？',
              onEvent: {
                confirm: {
                  actions: [
                    {
                      actionType: 'custom',
                      script(context: any, doAction: any, e: any) {
                        const { selectedItems = [] } =
                          e.data?.__super?.__super?.__super;
                      },
                    },
                    {
                      actionType: 'reload',
                      componentId: 'case_design_service',
                    }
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
                        '/htestautoui/#/task/case/run/latest': {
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
            body: '${name || "-"}',
            content: '${name || "-"}',
          },
          {
            name: 'caseTypeList',
            label: '类型',
            width: '80px',
            type: 'mapping',
            headSearchable: {
              type: 'checkboxes',
              name: 'caseTypeList',
              options: TASK_CASE_TYPE_ENUM,
              label: false,
              inline: false,
            },
            map: TASK_CASE_TYPE_OBJ,
          },
          {
            name: 'runEnvList',
            label: '执行环境',
            headSearchable: {
              type: 'checkboxes',
              name: 'runEnvList',
              options: TASK_CASE_RUN_ENV_ENUM,
              label: false,
              inline: false,
            },
          },
          {
            name: 'runTimes',
            label: '执行次数',
          },
          {
            name: 'runStatusList',
            label: '执行状态',
            type: 'mapping',
            headSearchable: {
              type: 'checkboxes',
              name: 'runStatusList',
              options: TASK_CASE_RUN_STATUS_ENUM,
              label: false,
              inline: false,
            },
            map: TASK_CASE_RUN_STATUS_OBJ,
          },
          {
            name: 'runDuration',
            label: '执行耗时（ms）',
          },
          {
            name: 'runStart',
            label: '执行开始时间',
            width: '150px',
            type: 'date',
            valueFormat: 'x',
            format: 'YYYY-MM-DD HH:mm:ss',
          },
          {
            name: 'runStart',
            label: '执行结束时间',
            width: '150px',
            type: 'date',
            valueFormat: 'x',
            format: 'YYYY-MM-DD HH:mm:ss',
          },
          {
            name: 'runBy',
            width: '70px',
            label: '执行人',
          },
          {
            type: 'operation',
            label: '操作',
            width: '60px',
            fixed: 'right',
            buttons: [
              {
                type: 'button',
                icon: 'fa fa-play',
                level: 'link',
                actionType: 'dialog',
                tooltip: {
                  content: '执行用例',
                  placement: 'top',
                  tooltipTheme: 'dark',
                },
                dialog: CaseRunDialog(taskId, ''),
              },
              {
                type: 'button',
                icon: 'fa fa-navicon',
                level: 'link',
                tooltip: {
                  content: '查看报告',
                  placement: 'top',
                  tooltipTheme: 'dark',
                },
                onEvent: {
                  click: {
                    actions: [
                      {
                        actionType: 'custom',
                        script(context: any, doAction: any, e: any) {
                          const { caseNumber, caseType, computeType, groupConfig } = e.data;
                          //@ts-ignore
                          window._qk_openUrl(`/htestautoui/#/task/report/detail/${taskId}/${caseNumber}/${caseType}`);
                        },
                      },
                    ],
                  },
                },
              },
            ],
          },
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
