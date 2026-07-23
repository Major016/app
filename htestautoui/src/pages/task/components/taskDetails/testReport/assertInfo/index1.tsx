/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-过滤与断言
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-11 11:11:07
 */
import React, {useState} from 'react';
import {useModel} from 'umi';
import '../../testReport/index.less';
import {post} from '@/utils/request';
import {setCaseDataAssertSort,
} from "@/service/case";
import {
  CASE_DATA_FILTER_FROM_TYPE_OBJ
} from "@/pages/case/constant";
import AmisAssertValueModel from "@/pages/case/components/model/amisAssertValueModel";
import AmisPassValueModel from "@/pages/case/components/model/amisPassValueModel";
import {getLogAssertList} from "@/service";
import {RUN_STATUS_LEFT_TREE_ICON} from "@/pages/task/constant";

export const AssertInfo1 = (runLogId: any) => {

  const [isFirst, setIsFirst] = useState(true);
  const [assertValueOpen,setAssertValueOpen] = useState(false);
  const [inputValueOpen,setInputValueOpen] = useState(false);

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
        name: 'CaseDataAssertList',
        id: 'case_report_assert_info_service',
        className: 'report-detail-page',
        syncLocation: true,
        columnsTogglable: false,
        copyable: true,
        silentPolling: true,
        perPage:
          searchData['/htestautoui/#/log/detail/assert']?.perPage || 10,
        saveOrderApi: {
          method: 'post',
          url: setCaseDataAssertSort,
          requestAdaptor(payload: any) {
            return {
              ...payload,
              data: {
                runLogId: runLogId,
                ids: payload?.data?.ids.split(',')
              }
            }
          },
        },
        api: {
          method: 'post',
          url: getLogAssertList,
          data: {
            runLogId: runLogId,
            pageNum: isFirst
              ? searchData['/htestautoui/#/log/detail/assert']
              ?.page || 1
              : '${page}',
            pageSize: '${perPage}',
          },
          tdata: {},
          adaptor: async (payload: any, res: any, api: any) => {
            setIsFirst(false);
            const {list, total, pageNum} = payload;
            let isHasInit = false;
            const newList = list?.map((item: any, index: any) => ({
              ...item,
              serialNumber: index + 1,
              nameOrExpect: item?.type === 1 ? item?.name : item?.expectLogicDetail?.value,
              nameAndOperator: item?.type === 1 ? undefined : item?.expectActualValue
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
            name: 'title',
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
                      if (record?.type === 1) {
                        doAction({
                          actionType: 'setValue',
                          componentId: 'custom_pass_value_model',
                          args: {
                            value: {
                              passCurrentRecord: record
                            },
                          },
                        });
                        setInputValueOpen(true);
                      } else {
                        doAction({
                          actionType: 'setValue',
                          componentId: 'custom_assert_model',
                          args: {
                            value: {
                              assertCurrentRecord: record
                            },
                          },
                        });
                        setAssertValueOpen(true);
                      }
                    },
                  },
                ]
              }
            }
          },
          {
            name: 'fromType',
            label: '来源',
            type: 'mapping',
            width: '120px',
            map: CASE_DATA_FILTER_FROM_TYPE_OBJ,
          },
          {
            name: 'type',
            label: '类型',
            type: 'mapping',
            width: '120px',
            // map: CASE_DATA_ASSERT_TYPE_OBJ,
            map: {
              1: "<span class=\"EntityAppExpr\">传值</span>",
              2: "<span class=\"EntityVersionExpr\">检查点</span>"
            }
          },
          {
            name: 'nameOrExpect',
            label: '传值名/预期值',
            classNameExpr: '${ expectLogicDetail.valueType === 2 ? "text-red-500" : "" }'
          },
          {
            name: 'operatorLogicDetail',
            label: '运算符',
            type: 'tpl',
            tpl: '${operatorLogicDetail.value}',
            classNameExpr: '${ operatorLogicDetail.valueType === 2 ? "text-red-500" : "" }'
          },
          {
            name: 'actualValue',
            label: '实际值*',
          },
          {
            name: 'nameAndOperator',
            label: '预期值*',
            classNameExpr: '${ operatorLogicDetail.valueType === 2 ? "text-red-500" : "" }'
          },
          {
            name: 'runStatus',
            label: '结果',
            type: 'mapping',
            map: RUN_STATUS_LEFT_TREE_ICON,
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
      {
        type: 'service',
        id: 'custom_pass_value_model',
        body: {
          type: 'custom',
          component(props: any) {
            const {data} = props;
            return (
              <AmisPassValueModel
                inputValueOpen={inputValueOpen}
                setInputValueOpen={setInputValueOpen}
                currentRecord={data?.passCurrentRecord}
                readOnly='true'
              />
            );
          },
        },
      },
      {
        type: 'service',
        id: 'custom_assert_model',
        body: {
          type: 'custom',
          component(props: any) {
            const {data} = props;
            console.log(data, 'custom_assert_model')
            return (
              <AmisAssertValueModel
                assertValueOpen={assertValueOpen}
                setAssertValueOpen={setAssertValueOpen}
                currentRecord={data?.assertCurrentRecord}
                readOnly='true'
              />
            );
          },
        },
      }
    ],
  };
};
