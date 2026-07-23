/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-模板参数
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-11 11:39:07
 */

import React, {forwardRef, useImperativeHandle, useRef} from 'react';
import '../../../../template/components/details/tmplContent/index.less'
import TmplDataTree from "@/pages/template/components/details/tmplDataTree";
const TmplData = ({caseId, setLoading, setReqData, source}: any, ref: any) => {
  const templateId = {templateId: caseId};
  const tmplDataTreeRef = useRef<any>();

  useImperativeHandle(ref, () => {
    return {
      getCaseData,
    };
  });

  const getCaseData = () => {
    tmplDataTreeRef?.current?.reloadTree()
  }

  return (
    <div className="sortTreePage">
      <TmplDataTree templateId={templateId} source={source} ref={tmplDataTreeRef}/>
    </div>
  )
}

export default forwardRef(TmplData);
