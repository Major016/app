/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板模块-模板内容-树及表格
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 12:39:07
 */


import React, { useRef, useState, useImperativeHandle,forwardRef} from 'react';
import TmplTreeLeft from "@/pages/template/common/tmplTreeLeft";
import TmplDetailRight from "@/pages/template/common/tmplDetailRight";
import AddTmplSectionModel from "@/pages/template/common/modelCommon/addTmplSectionModel";
import CopyTmplSectionModel from "@/pages/template/common/modelCommon/copyTmplSectionModel";
import AddTmplStepModelV2 from "@/pages/template/common/modelCommon/addTmplStepModelV2";


const TmplDataTree = ({templateId, source}: any, ref: any) => {

  const tmplTreeLeftRef = useRef<any>(null);
  const [basicInfo, setBasicInfo] = useState<any>({});
  const [isModalOpen, setIsModalOpen] = useState<boolean>(false);
  const [isCopyModalOpen, setIsCopyModalOpen] = useState<boolean>(false);
  const [isStepModalOpen, setIsStepModalOpen] = useState<boolean>(false);
  const [currentRecord, setCurrentRecord] = useState<any>({});
  const nodeSelectChanged = (nodeInfo: any) => {
    console.log(nodeInfo, "nodeOnfooooo")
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
    <div className="sortTreeBox">
      <div className="sortTreeBoxLeft">
        <TmplTreeLeft
          templateId={templateId}
          ref={tmplTreeLeftRef}
          setIsModalOpen={setIsModalOpen}
          setIsStepModalOpen={setIsStepModalOpen}
          setIsCopyModalOpen={setIsCopyModalOpen}
          setCurrentRecord={setCurrentRecord}
          nodeSelectChanged={nodeSelectChanged}
          source={source}
        />
      </div>
      <div className="sortTreeBoxRight">
        <TmplDetailRight
          basicInfo={basicInfo}
          setIsModalOpen={setIsModalOpen}
          setIsStepModalOpen={setIsStepModalOpen}
          setCurrentRecord={setCurrentRecord}
          source={source}
          templateId={templateId}
          reloadTab={reloadTab}
        />
      </div>
      <AddTmplSectionModel
        isModalOpen={isModalOpen}
        setIsModalOpen={setIsModalOpen}
        entityId={templateId}
        currentRecord={currentRecord}
        setCurrentRecord={setCurrentRecord}
        getTabData={reloadTree}
        nodeSelectChanged={nodeSelectChanged}
      />
      <AddTmplStepModelV2
        isStepModalOpen={isStepModalOpen}
        setIsStepModalOpen={setIsStepModalOpen}
        currentRecord={currentRecord}
        getTabData={reloadTree}
        entityId={templateId}
        nodeSelectChanged={nodeSelectChanged}
      />
      <CopyTmplSectionModel
        isCopyModalOpen={isCopyModalOpen}
        setIsCopyModalOpen={setIsCopyModalOpen}
        entityId={templateId}
        getTabData={reloadTree}
      />
    </div>
  );
};

export default forwardRef(TmplDataTree);
