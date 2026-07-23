/* eslint-disable no-template-curly-in-string */
/*
 * @Description: 任务中心-详情-基本信息-Amis
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-11-17 10:00:00
 */

import {formatRes, reloadComponent} from '@/utils/common';
import {message as Message} from 'antd';
import './index.less';
import {
  ANALYSIS_TYPE_OBJ, TASK_CENTER_IS_CACHE_OBJ,
  TASK_CENTER_PROCESS_METHOD_OBJ,
  TASK_CENTER_STATUS_STYLE_OBJ
} from "@/pages/TaskCenter/constant";
import {updateTaskManagement} from "@/service/taskCenter";
import {getTaskType} from "@/pages/TaskCenter/utils";
import {DATE_FORMAT_S} from "@/common";

export const TaskCenterBaseDetailAmis = (taskId: any, setTitleInfo: any) => {
  return {
    type: 'page',
    id: 'taskCenterDetail_page',
    className: 'task-center-detail-amis',
    data: {
      isLoad: true,
    },
    initApi: {
      method: 'get',
      url: `/htestconfig/task/management/${taskId}`,
      data: {},
      tdata: {
        isLoad: '${isLoad}',
      },
      requestAdaptor(payload: any) {
        payload?.tdata?.isLoad && setTitleInfo({ loading: true });
        return payload;
      },
      adaptor: async (payload: any, res: any, apis: any) => {
        apis?.tdata?.isLoad &&
        setTitleInfo({
          loading: false,
          name: payload?.title,
        });

        // 处理REQ链接和显示
        const reqNo = payload?.reqNo || '';
        const wikiId = payload?.sourceKey || '';
        const reqNoAndName =
          payload?.reqNo && payload?.reqName
            ? `${payload.reqNo}【${payload.reqName}】`
            : '-';
        const reqIdLink = reqNo ? `https://jira.caijj.net/browse/${reqNo}` : '';
        const wikiIdLink = wikiId ? `https://wiki.caijj.net/pages/viewpage.action?pageId=${wikiId}` : '';
        const taskTypeList = getTaskType(payload?.taskType)
        return formatRes(
          {
            ...payload,
            isLoad: false,
            // 处理后的显示字段
            reqIdLink,
            reqNoAndName,
            wikiIdLink,
            taskTypeList
          },
          res,
        );
      },
    },
    body: [
      {
        type: 'form',
        id: 'taskCenterBaseDetailForm',
        wrapWithPanel: false,
        className: 'task-static-form',
        mode: 'horizontal',
        labelWidth: 130,
        body: [
          // {
          //   type: 'group',
          //   body: [
          //     {
          //       type: 'static',
          //       label: '标题',
          //       name: 'title',
          //     }
          //   ],
          // },
          {
            type: 'group',
            body: [
              {
                type: 'static-link',
                label: 'REQ',
                href: '${reqIdLink}',
                body: '${reqNoAndName}',
                blank: true,
                quickEdit: {
                  type: 'input-text',
                  label: 'REQ',
                  name: 'reqNo',
                  required: false,
                  maxLength: 120,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateTaskManagement,
                      data: {
                        id: '${id}',
                        reqNo: '${reqNo}'
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑REQ成功');
                          reloadComponent('taskCenterDetail_page');
                        }
                        setTitleInfo({
                          loading: false,
                        });
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {},
                        };
                      },
                    },
                  },
                },
              },
              {
                type: 'static-link',
                label: 'WIKI',
                href: '${wikiIdLink}',
                body: '${sourceName}',
                blank: true,
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '产品',
                name: 'productName',
              },
              {
                type: 'static',
                label: '需求提交人',
                name: 'requester',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static-wrapper',
                className: 'staticWrapperName',
                label: '类型',
                body: [
                  {
                    type: 'each',
                    name: 'taskTypeList',
                    className: 'staticWrapperApp',
                    items: {
                      type: 'tag',
                      label: '${type}',
                      color: '${color}',
                    },
                  },
                ]
              },
              {
                type: 'static',
                label: '文字处理模型',
                name: 'textModel',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static-map',
                label: '分析方式',
                name: 'analysisType',
                map: ANALYSIS_TYPE_OBJ,
              },
              {
                type: 'static',
                label: '图片处理模型',
                name: 'vlModel',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static-map',
                label: '处理方式',
                name: 'processMode',
                map: TASK_CENTER_PROCESS_METHOD_OBJ
              },
              {
                type: 'static-map',
                label: '缓存',
                name: 'isCache',
                map: TASK_CENTER_IS_CACHE_OBJ
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static-map',
                label: '处理状态',
                name: 'processStatus',
                itemSchema: {
                  type: 'tag',
                  label: '${label}',
                  color: '${color}'
                },
                map: TASK_CENTER_STATUS_STYLE_OBJ
              },
              {
                type: 'static',
                label: '耗时',
                name: 'duration',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static-date',
                label: '开始时间',
                name: 'startedAt',
                valueFormat: 'x',
                format: DATE_FORMAT_S,
              },
              {
                type: 'static-date',
                label: '完成时间',
                name: 'completedAt',
                valueFormat: 'x',
                format: DATE_FORMAT_S,
              }
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '创建人',
                name: 'createdBy',
              },
              {
                type: 'static-date',
                label: '创建时间',
                name: 'createdAt',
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
                name: 'updatedBy',
              },
              {
                type: 'static-date',
                label: '更新时间',
                name: 'updatedAt',
                valueFormat: 'x',
                format: DATE_FORMAT_S,
              },
            ],
          },
        ],
      },
    ],
  };
};

