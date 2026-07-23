/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  测试报告-接口信息-执行入口信息
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-15 12:39:07
 */
import '../../../../taskDetails/index.less'
import {formatRes,} from '@/pages/task/utils';
import {DATE_FORMAT_S} from "@/common";
import {addConfEntryParam, deleteConfEntryParam, getResultApiEntryDetail, updateConfEntryParam} from "@/service";
import {CASE_ENTITY_TYPE_PLA_OBJ, CASE_ENTRY_STATUS_TYPE_OBJ} from "@/pages/case/constant";
import {
  CONF_ENTRY_PARAM_TYPE_ENUM,
  CONF_ENTRY_PARAM_TYPE_OBJ, CONF_ENTRY_PARAMETERIZED_TYPE_ENUM,
  CONF_ENTRY_PARAMETERIZED_TYPE_OBJ
} from "@/pages/config/constant";
import {replaceDevAndSitWithData} from "@/pages/config/utils";
import {reloadComponent} from "@/utils";

export const EntryInfo = (runLogId: any) => {

  return {
    type: 'page',
    id: 'task_report_api_entry_detail_page',
    className: 'reqAndRespTableClassName',
    data: {
      isLoad: true,
    },
    initApi: {
      method: 'get',
      url: getResultApiEntryDetail(runLogId),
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
                label: '入口名称',
                name: 'name'
              },
              {
                type: 'static-map',
                label: '入口类型',
                name: 'type',
                map: CASE_ENTITY_TYPE_PLA_OBJ
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '所属应用',
                name: 'app',
              },
              {
                type: 'static-map',
                label: '入口状态',
                name: 'status',
                map: CASE_ENTRY_STATUS_TYPE_OBJ
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '组装适配器',
                name: 'assembleAdapter',
              },
              {
                type: 'static',
                label: '通讯适配器',
                name: 'protocolAdapter',
              },
            ]
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '解析适配器',
                name: 'parseAdapter',
              }
            ]
          },
          {
            type: 'input-table',
            name: 'params',
            id: 'new-params-id',
            label: '参数',
            editable: false,
            addable: false,
            removable: false,
            columnsTogglable: false,
            showTableAddBtn: false,
            columns: [
              {
                label: '参数名',
                name: 'name',
                required: true,
                width: '20%',
              },
              {
                label: '类型',
                name: 'type',
                required: true,
                type: 'map',
                map: CONF_ENTRY_PARAM_TYPE_OBJ,
                width: '10%',
              },
              {
                label: '参数化',
                name: 'parameterized',
                required: true,
                type: 'map',
                map: CONF_ENTRY_PARAMETERIZED_TYPE_OBJ,
                width: '10%',
                value: '0',
              },
              {
                label: '实际值',
                name: 'value',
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
