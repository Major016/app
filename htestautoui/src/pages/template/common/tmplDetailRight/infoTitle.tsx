import React from "react";
import {Divider} from  "antd";
import '../tmplTreeLeft/index.less'
import EditCaseDataCommon from "@/pages/case/common/editCaseDataCommon";



const InfoTitle = (props: any) => {
  const {visibleOn, inputParam, setInputParam, templateId, reloadTab, setParameterizedDataList} = props;

  return (
    visibleOn ? <>
     <div className="info_Title1">测试数据</div>
     <Divider className="dividerClass"/>
     <EditCaseDataCommon dataSource={inputParam} setDataSource={setInputParam} caseId={templateId}
                         readOnly={null} clickCategory={"clickCategory"} reqData={"reqData"} reloadTab={reloadTab}
                         setParameterizedDataList={setParameterizedDataList}/>
     <div className="info_Title2">步骤信息</div>
     <Divider className="dividerClass"/>
    </> : <></>
  )
}

export default InfoTitle;
