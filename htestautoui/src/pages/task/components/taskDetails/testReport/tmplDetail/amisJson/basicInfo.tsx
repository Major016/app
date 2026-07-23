/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  测试报告-模板信息-基本信息
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-15 12:39:07
 */
import {formatRes, splicingTmpNumber,} from '@/pages/task/utils';
import {CASE_ENTITY_TYPE_OBJ} from "@/pages/case/constant";
import {ADD_ENTITY_EXEC_ENGINE_OBJ} from "@/pages/template/constant";
import { ADD_ENTITY_SCRIPT_TYPE_ENUM} from "@/pages/task/constant";
import {getReportTmplDetail} from "@/service";

export const BasicInfo = (runLogId: any) => {

  return {
    type: 'service',
    className: 'template-detail',
    id: 'task_report_tmpl_detail_page',
    api: {
      method: 'get',
      url: getReportTmplDetail(runLogId),
      data: {},
      tdata: {
        isLoad: '${isLoad}',
      },
      requestAdaptor(payload: any) {
        return payload;
      },
      adaptor: async (payload: any, res: any, apis: any) => {
        const { appName, owner } = payload;
        return formatRes(
          {
            ...payload,
            appName: {
              app: appName, // 用作页面回显
              appName: appName, // 名称 用于快速编辑回显
            },
            userName: {
              owner: owner, // 用作页面回显
              userName: owner, // 负责人名称 用于快速编辑回显
            },
            isLoad: false,
            newNumber: splicingTmpNumber(payload?.id),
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
                label: '模板编号',
                name: 'newNumber',
              },
              {
                type: 'static',
                label: '模板名称',
                name: 'name',
                className: 'formItemTextInitStyle',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '模板状态',
                name: 'status'
              },
              {
                type: 'static-map',
                label: '模板类型',
                name: 'type',
                map: CASE_ENTITY_TYPE_OBJ,
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static-map',
                label: '执行引擎',
                name: 'execEngine',
                map: ADD_ENTITY_EXEC_ENGINE_OBJ,
              },
              {
                type: 'static-map',
                label: '脚本语言',
                name: 'scriptType',
                map: ADD_ENTITY_SCRIPT_TYPE_ENUM,
              }
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                name: 'appName.appName',
                label: '所属应用'
              },
              {
                type: 'static',
                label: '描述',
                name: 'description',
                className: 'formItemTextInitStyle'
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                name: 'userName.userName',
                label: '负责人',
              },
              {
                type: 'static',
                label: '负责组',
                name: 'org',
              },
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
                type: 'static-datetime',
                label: '创建时间',
                name: 'createdAt'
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
                type: 'static-datetime',
                label: '更新时间',
                name: 'updatedAt',
              },
            ],
          }
        ],
      },
    ],
  };
};
