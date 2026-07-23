/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板模块-模板内容-片段及步骤详情
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 12:39:07
 */

import React, {useState, useEffect} from "react";
import {Card, Divider, Form, Row, Col, Image, Table} from "antd";
import PythonCodeMirror from "@/pages/case/common/pythonCodeMirrorCommon";
import ReportParamCommonTable from "../tmplDetailRight/reportParamCommonTable";
import {CONF_ENTRY_STATUS_OBJ} from "@/pages/config/constant";
import {TMPL_STEP_TYPE_OBJ} from "@/pages/template/constant";
import InfoTitle from "./infoTitle";
import {getStepDataById, getStepPictureByRunId} from "@/service/template";

const TmplDetailRight = (props: any, ref: any) => {
  const {basicInfo, setIsModalOpen, setIsStepModalOpen, setCurrentRecord, source, templateId, reloadTab} = props;
  const [loading, setLoading] = useState<boolean>(false);

  const [paramDataList, setParamDataList] = useState<any>([]);
  const [parameterizedDataList, setParameterizedDataList] = useState<any>([]);
  const [readOnly, setReadOnly] = useState<String>("false");
  const [pictureUrl, setPictureUrl] = useState<string>("");
  const [result, setResult] = useState<string>("");
  const [output, setOutput] = useState<any>([]);

  useEffect(() => {
    if (!basicInfo?.isRoot) {
      setParamDataList(basicInfo?.stepFieldVOList);
      setParameterizedDataList(basicInfo?.stepFieldVOList?.filter((item: any) => item.parameterized===1))
    }
    if (readOnly==='true') {
      getStepPictures(basicInfo?.id)
    }
  }, [basicInfo]);

  useEffect(() => {
    if (source) {
      setReadOnly("true")
    }
  }, [source]);

  const getStepPictures = async (stepId: any) => {
    if (stepId) {
      setLoading(true);
      try {
        const {data, code} = await getStepPictureByRunId({runLogId: templateId?.runLogId, stepId: stepId});
        if (Number(code) === 10000) {
          setParamDataList(data?.stepFieldVOList)
          setPictureUrl(data?.picUrl)
          setOutput(data?.output ? data?.output : [])
          setResult(data?.result)
          setLoading(false);
        } else {
          setLoading(false);
        }
      } catch (error) {
        setLoading(false);
      }
    }
  };

  const edit = () => {
    if (basicInfo?.isRoot) {
      setIsModalOpen(true)
    } else {
      setIsStepModalOpen(true)
    }
    setCurrentRecord(basicInfo)
  }

  const getTitle = (data: any) => {
    if (data?.isRoot && !source) {
      return "片段 | " + data?.name
    } else if (data?.name && !source) {
      return "步骤 | " + data?.name
    } else {
      return ""
    }
  }

  const onChange = (value: any) => {

  }

  const columns = [
    {
      title: '序号',
      dataIndex: 'index',
      key: 'index',
      render: (text: any, record: any, index: any) => index + 1,
    },
    {
      title: '输出',
      dataIndex: 'name',
      key: 'name',
      render: (text: any, record: any) => {
        return (
          // type等于1返回文本，type等于2可点击下载文件
          <div>
            {record?.type === 1 ? text : <a onClick={() => {
              window.open(record?.fieldUrl)
            }}>{record?.name}</a>}
          </div>
        )
      },
    },
  ];

  const dataSource = [
    {
      key: '1',
      name: '胡彦斌',
      age: 32,
      address: '西湖区湖底公园1号',
    },
    {
      key: '2',
      name: '胡彦祖',
      age: 42,
      address: '西湖区湖底公园1号',
    },
  ];

  return (
    basicInfo?.name ? <Card title={getTitle(basicInfo)} style={{height: '100%'}} loading={loading}>
      <InfoTitle visibleOn={!basicInfo?.isRoot && readOnly === 'true'} inputParam={parameterizedDataList}
                 setParameterizedDataList={setParameterizedDataList}
                 setInputParam={setParamDataList} templateId={templateId} reloadTab={reloadTab} read={readOnly}/>
      {readOnly === 'true' ? <div className="info_Title2">错误信息</div> : ''}
      {readOnly === 'true' ? <Divider className="dividerClass"/> : ''}
      {readOnly === 'true' ? <div>{result}</div>: ''}
      {readOnly === 'true' ? <div className="info_Title2">

        截图信息</div> : ''}
      {readOnly === 'true' ? <Divider className="dividerClass"/> : ''}
      {readOnly === 'true' ? <Image width={500} src={pictureUrl}/> : ''}
      {readOnly === 'true' ? <div className="info_Title2">

        输出信息</div> : ''}
      {readOnly === 'true' ? <Divider className="dividerClass"/> : ''}
      {readOnly === 'true' ? <Table dataSource={output} columns={columns} /> : ''}
      {readOnly  !== 'true' ? <Form>
        <Row className="formItemMg">
          <Col span={12}>
            <Form.Item
              label={<span className="formItemLabel">名称</span>}
            >
                  <span className="formItemTextInitStyle">
                    {' '}
                    {basicInfo?.name || '-'}
                  </span>
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item label={<span className="formItemLabel">状态</span>}>
                  <span className="formItemTextInitStyle">
                    {' '}
                    {basicInfo?.status >= 0
                      ? CONF_ENTRY_STATUS_OBJ[basicInfo?.status]
                      : '-'}
                  </span>
            </Form.Item>
          </Col>
          {!basicInfo?.isRoot ? (<Col span={12}>
            <Form.Item label={<span className="formItemLabel">实现方式</span>}>
                  <span className="formItemTextInitStyle">
                    {' '}
                    {basicInfo?.type >= 0
                      ? TMPL_STEP_TYPE_OBJ[basicInfo?.type]
                      : '-'}
                  </span>
            </Form.Item>
          </Col>) : ('')}
          {!basicInfo?.isRoot && basicInfo?.type !== 2 ? (<Col span={12}>
            <Form.Item label={<span className="formItemLabel">{basicInfo?.type === 0 ? '关键字' : '函数'}</span>}>
                  <span className="formItemTextInitStyle">
                    {' '}
                    {basicInfo?.commonName || '-'}
                  </span>
            </Form.Item>
          </Col>) : ('')}
          {!basicInfo?.isRoot ? (<Col span={24}>
            <Form.Item label={<span className="formItemLabel">脚本</span>}>
                  <span className="formItemTextInitStyle">
                    <PythonCodeMirror onChange={onChange} codeValue={basicInfo?.codeDetail}/>
                  </span>
            </Form.Item>
          </Col>) : ('')}
          {!basicInfo?.isRoot ? (<Col span={24}>
            <Form.Item label={<span className="formItemLabel">参数</span>}>
                  <span className="formItemTextInitStyle">
                    <ReportParamCommonTable data={paramDataList} setData={setParamDataList} readOnly={readOnly} reloadTab={reloadTab}/>
                  </span>
            </Form.Item>
          </Col>) : ('')}
          {basicInfo?.isRoot ? (<Col span={24}>
              <Form.Item label={<span className="formItemLabel">描述</span>}>
                  <span className="formItemTextInitStyle">
                    {' '}
                    {basicInfo?.description || '-'}
                  </span>
              </Form.Item>
            </Col>
          ) : ('')}
        </Row>
      </Form> : ''}
    </Card> : <Card style={{height: '100%'}}/>
  )

}

export default TmplDetailRight;
