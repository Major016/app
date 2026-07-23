/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-模板参数
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-03-11 11:39:07
 */

import React, {forwardRef, useImperativeHandle, useRef} from 'react';
import TmplDataTree from "../tmplDetail/tmplDataTree/index";
import './index.less'
const TmplData = ({runLogId, setLoading, setReqData, source}: any, ref: any) => {
  const templateId = {runLogId: runLogId}
  const tmplDataTreeRef = useRef<any>(null);

  useImperativeHandle(ref, () => {
    return {
      getCaseData,
    };
  });

  const getCaseData = () => {
    tmplDataTreeRef?.current?.reloadTree()
  }

  return (
    <div className="sortTreePage1">
      <TmplDataTree runLogId={templateId} source={source} ref={tmplDataTreeRef}/>
    </div>
  )
}

export default forwardRef(TmplData);
