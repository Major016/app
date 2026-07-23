import BasicInput from "@/pages/case/common/editInputValueModel/basicInput";
import {
  ConfBasicIcon,
  ConfDataSourceIcon,
  ConfFunIcon, ConfPreActionIcon, ConfReqDataIcon, ConfRespDataIcon,
  ConfTransferIcon,
  ConfVarIcon
} from "@/components/testCaseConfIcon/confModelIcon";
import ConfVarTable from "@/pages/case/common/editInputValueModel/confVarTable";
import ConfFunTable from "@/pages/case/common/editInputValueModel/confFunTable";
import ConfDataSourceTable from "@/pages/case/common/editInputValueModel/confDataSourceTable";
import ConfTransferTable from "@/pages/case/common/editInputValueModel/confTransferTable";
import ConfPreActionTable from "@/pages/case/common/editInputValueModel/confPreActionTable";
import ConfReqData from "@/pages/case/common/editInputValueModel/confReqData";
import ConfRespData from "@/pages/case/common/editInputValueModel/confRespData";
import React from "react";

const ModelItemCommon = (props: any) => {
  const {basicInput, setBasicInput, setRowSelectRecord, rowSelectId, setRowSelectId, caseId, modelType} = props;

  const commonColumn = [
    //@ts-ignore
    {
      label: '常值',
      key: '1',
      children: <BasicInput basicInput={basicInput} setBasicInput={setBasicInput}/>,
      icon: ConfBasicIcon()
    },
    //@ts-ignore
    {
      label: '变量', key: '2', children: <ConfVarTable
        setRowSelectRecord={setRowSelectRecord}
        rowSelectId={rowSelectId}
        setRowSelectId={setRowSelectId}
      />, icon: ConfVarIcon()
    },
    //@ts-ignore
    {
      label: '函数', key: '3', children: <ConfFunTable
        setRowSelectRecord={setRowSelectRecord}
        rowSelectId={rowSelectId}
        setRowSelectId={setRowSelectId}
      />, icon: ConfFunIcon()
    },
    //@ts-ignore
    {
      label: '数据源', key: '4', children: <ConfDataSourceTable
        setRowSelectRecord={setRowSelectRecord}
        rowSelectId={rowSelectId}
        setRowSelectId={setRowSelectId}
      />, icon: ConfDataSourceIcon()
    },
    //@ts-ignore
    {
      label: '用例传值', key: '5', children: <ConfTransferTable
        caseId={caseId}
        setRowSelectRecord={setRowSelectRecord}
        rowSelectId={rowSelectId}
        setRowSelectId={setRowSelectId}
      />, icon: ConfTransferIcon()
    },
    //@ts-ignore
    {
      label: '前置动作', key: '6', children: <ConfPreActionTable
        caseId={caseId}
        setRowSelectRecord={setRowSelectRecord}
        rowSelectId={rowSelectId}
        setRowSelectId={setRowSelectId}
      />, icon: ConfPreActionIcon()
    },
    //@ts-ignore
    {
      label: '请求参数', key: '7', children: <ConfReqData
        caseId={caseId}
        setRowSelectRecord={setRowSelectRecord}
        rowSelectId={rowSelectId}
        setRowSelectId={setRowSelectId}
      />, icon: ConfReqDataIcon()
    },
  ]

  if (modelType === 'RespData') {
    return [
      //@ts-ignore
      ...commonColumn,
      {
        label: '应答参数', key: '8', children: <ConfRespData
          caseId={caseId}
          setRowSelectRecord={setRowSelectRecord}
          rowSelectId={rowSelectId}
          setRowSelectId={setRowSelectId}
        />, icon: ConfRespDataIcon()
      },
    ];
  } else {
    return commonColumn;
  }
}

export default ModelItemCommon;
