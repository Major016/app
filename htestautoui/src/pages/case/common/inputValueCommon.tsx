import InputValueTreeLeft from "@/pages/case/components/model/inputValueModel/inputValueTreeLeft";
import React, {useState, useRef} from "react";
import {Tabs, Spin, Button} from 'antd';

const InputValueCommon = (props: any) => {
  const {
    loading,
    leftTreeData,
    leftTreeSelect,
    setLeftTreeSelect,
    setBasicInput,
    addIdToLeftTree,
    getButtonDisabled,
    getModelItem,
    keys,
    onChange
  } = props;

  const inputValueTreeRef = useRef<any>(null);


  const nodeSelectChanged = (reportInfo: any) => {
    // setBasicInfo(reportInfo);
  };

  return (
    <div className="inputValueModelTree">
      <Spin spinning={loading}>
        <div className="sortTreeBox">
          <div className="sortTreeBoxLeft">
            <InputValueTreeLeft
              ref={inputValueTreeRef}
              nodeSelectChanged={nodeSelectChanged}
              leftTreeData={leftTreeData}
              leftTreeSelect={leftTreeSelect}
              setLeftTreeSelect={setLeftTreeSelect}
              setBasicInput={setBasicInput}
            />
          </div>
          <div className="inputButtonClass">
            <Button
              // disabled={getButtonDisabled()}
              onClick={addIdToLeftTree}
              style={{width: 30}}
              type="primary"
              size="small">
              {'<'}
            </Button>
          </div>
          <div className="sortTreeBoxRight">
            <Tabs items={getModelItem()} activeKey={keys} onChange={onChange} defaultActiveKey={'1'}/>
          </div>
        </div>
      </Spin>
    </div>
  )
}

export default InputValueCommon;
