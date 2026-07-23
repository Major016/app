/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-详情
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-01 12:39:07
 */
import React from 'react';
import {getPaddingTopTabs} from '@dataseed/amis-utils';
import {formatRes} from '@/pages/task/utils';
import {getCaseDetail} from "@/service";
import {BaseDetailFn} from '../testCase/baseDeatil';
import {subCaseList} from "@/pages/case/components/testCase/subCaseList";
import ReqData from "@/pages/case/components/testCase/caseData/reqData";
import RespData from "@/pages/case/components/testCase/caseData/respData";
// import {ActionData} from "@/pages/case/components/testCase/caseData/actionData";
// import {AssertData} from "@/pages/case/components/testCase/caseData/assertData1";

export const Page = (caseId: number, setTitleInfo: Function) => {
  return {
    type: 'page',
    id: 'caseDetail_page',
    className: 'case-manage-details',
    data: {
      isLoad: true,
    },
    initApi: {
      method: 'get',
      url: getCaseDetail(caseId),
      data: {},
      tdata: {
        isLoad: '${isLoad}',
      },
      requestAdaptor(payload: any) {
        payload?.tdata?.isLoad && setTitleInfo({loading: true});
        return payload;
      },
      adaptor: async (payload: any, res: any, apis: any) => {
        apis?.tdata?.isLoad &&
        setTitleInfo({
          loading: false,
          caseName: payload?.name,
          caseId: payload?.id
        });
        const {} = payload;
        return formatRes(
          {
            userName: {
              owner: payload.owner, // 用作页面回显
              userName: payload.owner, // 负责人名称 用于快速编辑回显
            },
            scopeName: {
              scopeId: payload.scopeId,
              scopeName: payload.scopeName
            },
            ...payload,
            isLoad: false,
          },
          res,
        );
      },
    },
    body: [
      {
        type: 'tabs',
        className: 'top-tabs',
        tabsMode: 'line',
        // activeKey: '${activeTab}',
        // onEvent: {
        //   change: {
        //     actions: [
        //       {
        //         actionType: 'custom',
        //         script(_: any, __: any, e: any) {
        //           window.history.replaceState(
        //             {},
        //             document.title,
        //             `${window.location.href.split('?')[0]}?activeTab=${
        //               e.data?.value || ''
        //             }`,
        //           );
        //         },
        //       },
        //     ],
        //   },
        // },
        tabs:
          [
            {
              title: '基本信息',
              icon: 'far fa-file-alt',
              hash: 'case-tab1',
              body: [
                // BaseDetailFn(caseId, setTitleInfo),
              ],
            },
            {
              title: '子用例列表',
              icon: 'fas fa-list-ul',
              hash: 'case-tab2',
              visibleOn: '${caseType === "flow"}',
              body: [
                subCaseList(caseId)
              ],
            },
            {
              title: '用例数据',
              icon: 'fa fa-pencil-square-o',
              hash: 'case-tab3',
              visibleOn: '${caseType !== "flow"}',
              body: [
                {
                  type: 'tabs',
                  className: 'top-tabs',
                  tabsMode: 'line',
                  tabs: [
                    {
                      title: '请求参数',
                      icon: 'far fa-file-alt',
                      hash: 'data-tab1',
                      body: [
                        // ReqData(caseId),
                      ],
                    },
                    {
                      title: '应答参数',
                      icon: 'far fa-file-alt',
                      hash: 'data-tab2',
                      body: [
                        // RespData(caseId),
                      ],
                    },
                    {
                      title: '前后置动作',
                      icon: 'far fa-file-alt',
                      hash: 'data-tab3',
                      body: [
                        // ActionData(caseId),
                      ],
                    },
                    {
                      title: '过滤与断言',
                      icon: 'far fa-file-alt',
                      hash: 'data-tab4',
                      body: [
                        // AssertData(caseId),
                      ],
                    },
                  ]
                }
              ],
            },
          ]
      },
    ],
  };
};
