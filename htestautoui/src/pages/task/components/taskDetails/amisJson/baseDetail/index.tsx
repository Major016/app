/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务-基本信息
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-06 12:39:07
 */
import {formatRes, splicingStartAndEndDay, splicingTaskNumber} from '@/pages/task/utils';
import {
  H_TEST_ONE_BASE_URL,
  TASK_STATUS_STYLE_OBJ,
  TASK_TYPE_OBJ
} from "@/pages/task/constant";
import {DATE_FORMAT_S} from "@/common";
import {getTaskDetail} from "@/service";

export const BaseDetailFn = (setTitleInfo: any, taskId: any) => {

  return {
    type: 'service',
    className: 'base-detail',
    id: 'task_base_detail_service',
    api: {
      method: 'get',
      url: getTaskDetail(taskId),
      data: {},
      tdata: {
        isLoad: '${isLoad}',
      },
      requestAdaptor(payload: any) {
        payload?.tdata?.isLoad && setTitleInfo({loading: true});
        return payload;
      },
      adaptor: async (payload: any, res: any, apis: any) => {
        setTitleInfo({
          loading: false,
          taskName: payload?.name,
          taskId: payload?.number,
        });
        return formatRes(
          {
            ...payload,
            isLoad: false,
            newNumber: splicingTaskNumber(payload?.number),
            planStartAndEndTime: isFinite(payload?.plannedEndTime) ? splicingStartAndEndDay(payload?.plannedStartTime, payload?.plannedEndTime) : payload?.plannedEndTime,
          },
          res,
        );
      },
    },
    body: [
      {
        type: 'form',
        id: 'baseDetail',
        wrapWithPanel: false,
        className: 'task-static-form',
        mode: 'horizontal',
        labelWidth: 130,
        body: [
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '任务编号',
                name: 'newNumber',
              },
              {
                type: 'static',
                label: '任务名',
                name: 'name',
              }
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static-mapping',
                label: '任务类型',
                name: 'type',
                map: TASK_TYPE_OBJ,
              },
              {
                type: 'static-mapping',
                label: '任务状态',
                name: 'status',
                map: TASK_STATUS_STYLE_OBJ,
                itemSchema: {
                  type: "tag",
                  label: "${label}",
                  color: "${color}"
                }
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '所属迭代',
                name: 'sprintName',
              },
              {
                type: "static-link",
                label: '所属计划',
                href: H_TEST_ONE_BASE_URL + '/track/flow/view?flowId=${flowId}&type=basic&taskId=',
                body: '${flowName}',
                blank: true
              }
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '计划时间',
                name: 'planStartAndEndTime',
              },
              {
                type: 'static',
                label: '计划工时',
                name: 'plannedManhour',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '负责人',
                name: 'actor',
              },
              {
                type: 'static',
                label: '负责组',
                name: 'org',
              },
            ],
          },
          {
            type: 'static',
            label: '任务描述',
            name: 'description',
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '创建人',
                name: 'createUser',
              },
              {
                type: 'static-date',
                label: '创建时间',
                name: 'createTime',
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
                name: 'updateUser',
              },
              {
                type: 'static-date',
                label: '更新时间',
                name: 'updateTime',
                valueFormat: 'x',
                format: DATE_FORMAT_S,
              },
            ],
          }
        ],
      },
    ],
  };
};
