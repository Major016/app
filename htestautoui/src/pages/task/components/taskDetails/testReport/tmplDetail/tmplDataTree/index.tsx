/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板模块-模板内容-树及表格
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 12:39:07
 */


import React, { useRef, useState, useImperativeHandle,forwardRef,useEffect} from 'react';
import TmplTreeLeft from "../tmplTreeLeft";
import TmplDetailRight from "../tmplDetailRight";


const TmplDataTree = ({runLogId, source}: any, ref: any) => {

  const tmplTreeLeftRef = useRef<any>(null);
  const [basicInfo, setBasicInfo] = useState<any>({});
  const [isModalOpen, setIsModalOpen] = useState<boolean>(false);
  const [isCopyModalOpen, setIsCopyModalOpen] = useState<boolean>(false);
  const [isStepModalOpen, setIsStepModalOpen] = useState<boolean>(false);
  const [currentRecord, setCurrentRecord] = useState<any>({});

  useEffect(() => {
    if (runLogId?.tabKeys === '2') {
      reloadTree()
    }
  }, [runLogId]);

  const nodeSelectChanged = (nodeInfo: any) => {
    setBasicInfo(nodeInfo);
  };

  useImperativeHandle(ref, () => {
    return {
      reloadTree,
    };
  });

  const reloadTree = () => {
    // 只刷新树
    tmplTreeLeftRef?.current?.reloadTree();
  };

  const reloadTab = (item: any) => {
    // 刷新tab, 并刷新树
    tmplTreeLeftRef?.current?.reloadTab(item);
  };

  return (
    <div className="sortTreeBox1">
      <div className="sortTreeBoxLeft1">
        <TmplTreeLeft
          templateId={runLogId}
          ref={tmplTreeLeftRef}
          setIsModalOpen={setIsModalOpen}
          setIsStepModalOpen={setIsStepModalOpen}
          setIsCopyModalOpen={setIsCopyModalOpen}
          setCurrentRecord={setCurrentRecord}
          nodeSelectChanged={nodeSelectChanged}
          source={source}
        />
      </div>
      <div className="sortTreeBoxRight1">
        <TmplDetailRight
          basicInfo={basicInfo}
          setIsModalOpen={setIsModalOpen}
          setIsStepModalOpen={setIsStepModalOpen}
          setCurrentRecord={setCurrentRecord}
          source={source}
          templateId={runLogId}
          reloadTab={reloadTab}
        />
      </div>
    </div>
  );
};

export default forwardRef(TmplDataTree);
