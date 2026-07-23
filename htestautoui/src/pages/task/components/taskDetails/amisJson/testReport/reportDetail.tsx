/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务-基本信息
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-06 12:39:07
 */
import '../testReport/index.less'
import {
  H_TEST_ONE_BASE_URL, TASK_CASE_RUN_ENV_OBJ, TASK_CASE_RUN_STATUS_OBJ,
} from '@/pages/task/constant';
import {DATE_FORMAT_S} from '@/common';
import React from 'react';
import TimeLine from "@/pages/task/components/taskDetails/amisJson/testReport/timeLine";

export const reportDetailFn = () => {

  return {
    type: 'page',
    className: 'report-detail-page',
    body: {
      type: 'grid-2d',
      grids: [
        {
          x: 1,
          y: 1,
          h: 6,
          w: 6,
          height: 'auto',
          type: 'service',
          className: 'base-detail',
          body: [
            {
              type: 'form',
              id: 'baseDetail',
              wrapWithPanel: false,
              className: 'task-static-form',
              mode: 'horizontal',
              labelWidth: 130,
              data: {
                basicInfo: '${basicInfo}',
              },
              body: [
                {
                  type: 'group',
                  visibleOn: '${basicInfo.caseType === 3 && basicInfo.parentRunLogId}',
                  body: [
                    {
                      type: "static-link",
                      label: '执行次数',
                      href: '${origin}/htestautoui/#/task/report/detail/${basicInfo.taskId}/${basicInfo.caseId}/3/${basicInfo.parentRunLogId}',
                      body: '${basicInfo.runTimes}',
                      blank: true
                    }
                  ],
                },
                {
                  type: 'group',
                  body: [
                    {
                      type: 'static-mapping',
                      label: '执行环境',
                      name: '${basicInfo.runEnv}',
                      map: TASK_CASE_RUN_ENV_OBJ,
                    },
                  ],
                },
                {
                  type: 'group',
                  body: [
                    {
                      type: 'static-mapping',
                      label: '执行状态',
                      name: '${basicInfo.runStatus}',
                      map: TASK_CASE_RUN_STATUS_OBJ,
                    }
                  ],
                },
                {
                  type: 'group',
                  body: [
                    {
                      type: 'static',
                      label: '执行耗时(ms)',
                      name: '${basicInfo.runDuration}',
                    }
                  ],
                },
                {
                  type: 'group',
                  body: [
                    {
                      type: 'static-date',
                      label: '执行开始时间',
                      name: '${basicInfo.runStart}',
                      valueFormat: 'x',
                      format: DATE_FORMAT_S,
                    },
                  ],
                },
                {
                  type: 'group',
                  body: [
                    {
                      type: 'static-date',
                      label: '执行结束时间',
                      name: '${basicInfo.runEnd}',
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
                      label: '执行人',
                      name: '${basicInfo.runBy}',
                    }
                  ],
                },
                {
                  type: 'group',
                  body: [
                    {
                      type: 'static',
                      label: '执行结果',
                      name: '${basicInfo.runResult}',
                    }
                  ],
                }
              ],
            },
          ],
        },
        {
          x: 7,
          y: 1,
          h: 6,
          w: 6,
          height: 'auto',
          gridClassName: 'timeLineClass',
          type: 'service',
          body: {
            type: 'custom',
            component(props: any) {
              const {data} = props;
              return (
                <TimeLine
                  stepsInfo={data?.__super?.stepsInfo}
                />
              );
            },
          },
        }
      ]
    }
  }
};
