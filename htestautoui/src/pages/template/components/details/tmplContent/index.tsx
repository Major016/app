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
import TmplDataTree from "@/pages/template/components/details/tmplDataTree";


const tmplDataPage = (tmplId: any, titleInfo: any) => {
  const templateId = {templateId: tmplId, titleInfo: titleInfo};

  return renderAmis(
    {
      type: 'page',
      className: 'sortTreePage',
      body: {
        name: 'SortTreePage',
        children: () => <TmplDataTree templateId={templateId}/>,
      },
    },
    {},
    env,
  );
};

// eslint-disable-next-line react-hooks/rules-of-hooks
export default tmplDataPage;
