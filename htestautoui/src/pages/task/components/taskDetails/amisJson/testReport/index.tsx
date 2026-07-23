/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务模块-详情
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-01 12:39:07
 */
import './index.less'
import React from 'react';
import {getTaskDetail, getTestReportDetail} from '@/service/task';
import {formatRes, splicingStartAndEndDay} from '@/pages/task/utils';
import {reportDetailFn} from './reportDetail';
// import {caseDesign} from '../caseDesign';
// import {caseTesting} from '../caseTesting';

export const Page = () => {
  return {
    type: 'page',
    id: 'taskDetail_page',
    className: 'test-report-details',
    data: {
      isLoad: true,
    },
    initApi: {
      tdata: {
        isLoad: '${isLoad}',
      },
    },
    body: {
      type: 'service',
      id: 'roleList_service',
      api: {},
      body: [
        {
          type: 'tabs',
          className: 'top-tabs',
          tabsMode: 'line',
          tabs: [
            {
              title: '基本信息',
              icon: 'far fa-file-alt',
              hash: 'tab1',
              body: [
                reportDetailFn(),
              ],
            },
            {
              title: '接口信息',
              icon: 'fas fa-list-ul',
              hash: 'tab2',
              body: [
                // reportDetailFn(),
              ],
            },
            {
              title: '用例信息',
              icon: 'fa fa-pencil-square-o',
              hash: 'tab3',
              body: [
                // reportDetailFn(),
              ],
            },
            {
              title: '请求数据',
              icon: 'fa fa-pencil-square-o',
              hash: 'tab4',
              body: [
                // caseTesting(),
              ],
            },
            {
              title: '应答数据',
              icon: 'fa fa-pencil-square-o',
              hash: 'tab5',
              body: [
                // caseTesting(),
              ],
            },
            {
              title: '前后置动作',
              icon: 'fa fa-pencil-square-o',
              hash: 'tab6',
              body: [
                // caseTesting(),
              ],
            },
            {
              title: '过滤与断言',
              icon: 'fa fa-pencil-square-o',
              hash: 'tab7',
              body: [
                // caseTesting(),
              ],
            },
          ],
        },
      ],
    },
  };
};
