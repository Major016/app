import {Modal, Form, Spin, message} from 'antd';
import React, {useState} from 'react';
import '../../../index.less'
import jsonlint from 'jsonlint-mod';
import JsonCodeMirror from "@/pages/case/common/jsonCodeMirrorCommon";
import {batchSetParamValue} from "@/service";

const BatchEditParamValueModel = (props: any) => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState<boolean>(false);
  const [jsonValue, setJsonValue] = useState('');
  const [placeholder, setPlaceholder] = useState('请在此粘贴或输入 json 格式的请求报文 …');


  const {isModalOpen, setIsModalOpen, rightClickRecord, getCaseData, dataSource} = props;
  const handleOk = async () => {
    // setIsModalOpen(false);
    if (!jsonValue) {
        message.error("输入 Json 格式的请求报文！")
    }else {
      formatJson()
      setLoading(true);
      try {
        const buildParams = {
          caseData: getBodyData(dataSource),
          start: rightClickRecord?.paramSeq ? rightClickRecord?.paramKey + '_' + rightClickRecord?.paramSeq + '_' +  rightClickRecord?.parentKey : rightClickRecord?.paramKey,
          jsonValue: jsonValue,
          caseId: rightClickRecord?.caseId
        }
        const {data, code} = await batchSetParamValue(buildParams);
        if (Number(code) === 10000) {
          setLoading(false);
          handleCancel()
          getCaseData();
        } else {
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  };

  const getBodyData = (data: any) => {
    const bodyData = data.filter((item: any) => item.name === "body");
    if (bodyData && bodyData.length > 0) {
      return bodyData[0]
    } else {
      return data[0] ? data[0] : data;
    }
  }

  const handleCancel = () => {
    setIsModalOpen(false);
    setJsonValue('')
  };

  const onChange = (value: any) => {
    setJsonValue(value);
  }

  const formatJson = () => {
    try {
      const formatted = jsonlint.parse(jsonValue);
      setJsonValue(JSON.stringify(formatted, null, 2));
    } catch (e) {
      alert('请输入JSON格式的数据！');
    }
  };

  return (
    <Modal
      className="addDataFillingModel"
      title="批量维护输入值"
      open={isModalOpen}
      width={'40%'}
      maskClosable={false}
      onOk={() => handleOk()}
      okButtonProps={{loading, disabled: loading}}
      onCancel={() => handleCancel()}
      okText="确 认"
      cancelText="取 消"
    >
      <Spin spinning={loading}>
        <JsonCodeMirror onChange={onChange} jsonValue={jsonValue} placeholder={placeholder}/>
        <button onClick={formatJson}>一键美化</button>
      </Spin>
    </Modal>
  )

}
export default BatchEditParamValueModel;
