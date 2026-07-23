/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  测试报告-接口信息-基本信息
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-15 12:39:07
 */
import {formatRes,} from '@/pages/task/utils';
import {DATE_FORMAT_S} from "@/common";
import { getResultApiDetail } from "@/service";

export const BasicInfo = (runLogId: any) => {

  return {
    type: 'page',
    id: 'task_report_api_detail_page',
    className: 'case-manage-details',
    data: {
      isLoad: true,
    },
    initApi: {
      method: 'get',
      url: getResultApiDetail(runLogId),
      data: {},
      tdata: {
        isLoad: '${isLoad}',
      },
      requestAdaptor(payload: any) {
        payload?.tdata?.isLoad;
        return payload;
      },
      adaptor: async (payload: any, res: any, apis: any) => {
        apis?.tdata?.isLoad
        return formatRes(
          {
            ...payload,
            isLoad: false,
          },
          res,
        );
      },
    },
    body: [
      {
        type: 'form',
        id: 'baseDetailForm',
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
                label: '应用',
                name: 'context'
              },
              {
                type: 'static-wrapper',
                className: 'staticApiInfoWrapperName',
                label: '版本',
                body: [
                  {
                    type: 'tpl',
                    tpl: '${apiVersion}',
                    className: 'staticWrapperTpl',
                  },
                  {
                    type: 'tag',
                    level: 'link',
                    name: 'apiStatus',
                    className: 'staticWrapperStatusType',
                  }
                ]
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '接口',
                name: 'url',
              },
              {
                type: 'static',
                label: '描述',
                name: 'apiNote',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '协议',
                name: '-',
              },
              {
                type: 'static',
                label: '方法',
                name: 'method',
              }
            ]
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
          }
        ],
      },
    ],
  };
};
