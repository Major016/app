/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板模块-模板内容
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 12:39:07
 */
import React from 'react';
import './index.less'
import { render as renderAmis } from '@dataseed/amis';
import {env} from "@/utils/amisEnv";
import TmplDataTree from "../tmplDataTree"


const tmplDataPage = (runId: any, key: any) => {
  const runLogId = {runLogId: runId, tabKeys: key};
  console.log('runLogId', runLogId)
  return renderAmis(
    {
      type: 'page',
      className: 'sortTreePage',
      id: 'tmpl_sort_tree_page',
      body: {
        name: 'SortTreePage',
        children: () => <TmplDataTree runLogId={runLogId}/>,
      },
    },
    {},
    env,
  );
};

// eslint-disable-next-line react-hooks/rules-of-hooks
export default tmplDataPage;
