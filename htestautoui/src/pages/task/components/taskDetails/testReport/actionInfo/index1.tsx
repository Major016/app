/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-前后置动作
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-11 11:11:07
 */
import React, {useState} from 'react';
import {useModel} from 'umi';

import '../index.less';
import {post} from '@/utils/request';
import { setCaseDataActionSort,
} from "@/service/case";
import {
  CASE_DATA_AFTER_ACTION_TRIGGER_MODEL_OBJ,
  CASE_DATA_PRE_ACTION_TYPE_OBJ,
} from "@/pages/case/constant";
import AddActionModel from "@/pages/case/components/model/addActionModel";
import {getLogActionList} from "@/service";
import {RUN_STATUS_LEFT_TREE_ICON} from "@/pages/task/constant";

export const ActionInfo1 = (runLogId: any) => {
  const [isFirst, setIsFirst] = useState(true);
  const [actionOpen, setActionOpen] = useState<boolean>(false);
  const [clickCategory, setClickCategory] = useState(1);


  const {searchData, setSearchData} = useModel(
    'useSearchParams',
    (model) => ({
      searchData: model.searchData,
      setSearchData: model.setSearchData,
    }),
  );

  return {
    type: 'container',
    className: 'report-detail-page',
    body: [
      {
        type: 'crud',
        name: 'CaseDataPreActionList',
        id: 'case_report_pre_action_info_service',
        className: 'crudCss',
        syncLocation: true,
        columnsTogglable: false,
        copyable: true,
        // draggable: true,
        silentPolling: true,
        perPage:
          searchData['/htestautoui/#/log/detail/action']?.perPage || 10,
        saveOrderApi: {
          method: 'post',
          url: setCaseDataActionSort,
          requestAdaptor(payload: any) {
            return {
              ...payload,
              data: {
                ids: payload?.data?.ids.split(',')
              }
            }
          },
        },
        api: {
          method: 'post',
          url: getLogActionList,
          data: {
            category: 1,
            runLogId: runLogId,
            pageNum: isFirst
              ? searchData['/htestautoui/#/log/detail/action']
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
            const newList = list?.map((item: any, index: any) => ({
              ...item,
              serialNumber: index + 1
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
        columns: [
          {
            name: 'serialNumber',
            label: '序号',
            width: '50px',
          },
          {
            name: 'name',
            label: '标题',
            width: '200px',
            classNameExpr: 'tableClassNameExpr',
            onEvent: {
              click: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      const record = context?.props?.data
                      doAction({
                        actionType: 'setValue',
                        componentId: 'custom_action_model',
                        args: {
                          value: {
                            actionCurrentRecord: record
                          },
                        },
                      });
                      setClickCategory(1)
                      setActionOpen(true);
                    },
                  },
                ]
              }
            }
          },
          {
            name: 'type',
            label: '类型',
            type: 'mapping',
            width: '120px',
            map: CASE_DATA_PRE_ACTION_TYPE_OBJ,
          },
          {
            name: 'datasourceName',
            label: '数据源/数据服务',
            width: '160px',
          },
          {
            name: 'executeTime',
            label: '执行次数',
            width: '120px',
          }
          ,{
            name: 'runStatus',
            label: '结果',
            type: 'mapping',
            width: '120px',
            map: RUN_STATUS_LEFT_TREE_ICON,
          },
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
      {
        type: 'crud',
        name: 'CaseDataAfterActionList',
        id: 'case_report_after_action_info_service',
        className: 'crudCss',
        syncLocation: true,
        columnsTogglable: false,
        copyable: true,
        // draggable: true,
        silentPolling: true,
        perPage:
          searchData['/htestautoui/#/log/detail/action']?.perPage || 10,
        saveOrderApi: {
          method: 'post',
          url: setCaseDataActionSort,
          requestAdaptor(payload: any) {
            return {
              ...payload,
              data: {
                ids: payload?.data?.ids.split(',')
              }
            }
          },
        },
        api: {
          method: 'post',
          url: getLogActionList,
          data: {
            runLogId: runLogId,
            category: 2,
            pageNum: isFirst
              ? searchData['/htestautoui/#/log/detail/action']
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
            const newList = list?.map((item: any, index: any) => ({
              ...item,
              serialNumber: index + 1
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
        columns: [
          {
            name: 'serialNumber',
            label: '序号',
            width: '50px',
          },
          {
            name: 'name',
            label: '标题',
            width: '200px',
            classNameExpr: 'tableClassNameExpr',
            onEvent: {
              click: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      const record = context?.props?.data
                      doAction({
                        actionType: 'setValue',
                        componentId: 'custom_action_model',
                        args: {
                          value: {
                            actionCurrentRecord: record
                          },
                        },
                      });
                      setClickCategory(2);
                      setActionOpen(true);
                    },
                  },
                ]
              }
            }
          },
          {
            name: 'type',
            label: '类型',
            type: 'mapping',
            width: '120px',
            map: CASE_DATA_PRE_ACTION_TYPE_OBJ,
          },
          {
            name: 'datasourceName',
            label: '数据源/数据服务',
            width: '160px',
          },
          {
            name: 'executeTime',
            label: '执行次数',
            width: '120px',
          },
          {
            name: 'triggerMode',
            label: '执行时机',
            type: 'mapping',
            width: '120px',
            map: CASE_DATA_AFTER_ACTION_TRIGGER_MODEL_OBJ,
          },{
            name: 'runStatus',
            label: '结果',
            type: 'mapping',
            width: '120px',
            map: RUN_STATUS_LEFT_TREE_ICON,
          },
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
      {
        type: 'service',
        id: 'custom_action_model',
        body: {
          type: 'custom',
          component(props: any) {
            const {data} = props;
            return (
              <AddActionModel
                actionOpen={actionOpen}
                setActionOpen={setActionOpen}
                clickCategory={clickCategory}
                currentRecord={data?.actionCurrentRecord}
                readOnly='true'
              />
            );
          },
        },
      }
    ],
  };
};
