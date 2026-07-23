/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板模块-模板内容-片段及步骤详情
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 12:39:07
 */

import React, {useState, useEffect} from "react";
import {Card, Button, Form, Row, Col} from "antd";
import PythonCodeMirror from "@/pages/case/common/pythonCodeMirrorCommon";
import ParamCommonTable from "@/pages/template/common/tableCommon/paramCommonTable";
import {CONF_ENTRY_STATUS_OBJ} from "@/pages/config/constant";
import {TMPL_ASSERT_TYPE_OBJ, TMPL_STEP_TYPE_OBJ} from "@/pages/template/constant";
import InfoTitle from "@/pages/template/common/tmplDetailRight/infoTitle";
import {parseSql} from "@/service";
import {ERRORTEXT} from "@/pages/task/constant";

const TmplDetailRight = (props: any, ref: any) => {
  const {basicInfo, setIsModalOpen, setIsStepModalOpen, setCurrentRecord, source, templateId, reloadTab} = props;
  const [loading, setLoading] = useState<boolean>(false);

  const [paramDataList, setParamDataList] = useState<any>([]);
  const [parameterizedDataList, setParameterizedDataList] = useState<any>([]);
  const [readOnly, setReadOnly] = useState<String>("false");

  useEffect(() => {
    if (!basicInfo?.isRoot) {
      setParamDataList(basicInfo?.stepFieldVOList);
      setParameterizedDataList(basicInfo?.stepFieldVOList?.filter((item: any) => item.parameterized===1))
    }
  }, [basicInfo]);

  useEffect(() => {
    if (source) {
      setReadOnly("true")
    }
  }, [source]);

  // const getSectionStepData = async (stepId: any) => {
  //   if (stepId) {
  //     setLoading(true);
  //     try {
  //       const {data, code} = await getStepDataById({stepId: stepId});
  //       if (Number(code) === 10000) {
  //         setDataSource(data)
  //         setParamDataList(data?.stepFieldVOList)
  //         setLoading(false);
  //       } else {
  //         setLoading(false);
  //       }
  //     } catch (error) {
  //       setLoading(false);
  //     }
  //   }
  // };

  const edit = () => {
    if (basicInfo?.isRoot) {
      setIsModalOpen(true)
    } else {
      setIsStepModalOpen(true)
    }
    setCurrentRecord(basicInfo)
  }
  const getBtn = () => {
    if (!source) {
      return (
        <div>
          <Button
            className="btnMgRight"
            type="primary"
            onClick={edit}>
            编辑
          </Button>
        </div>
      );
    } else if (source) {
      return null
    }
  };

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

  return (
    basicInfo?.name ? <Card title={getTitle(basicInfo)} extra={getBtn()} style={{height: '100%'}} loading={loading}>
      <InfoTitle visibleOn={!basicInfo?.isRoot && readOnly === 'true'} inputParam={parameterizedDataList}
                 setParameterizedDataList={setParameterizedDataList}
                 setInputParam={setParamDataList} templateId={templateId} reloadTab={reloadTab}/>
      <Form>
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
          <Col span={12}>
            <Form.Item label={<span className="formItemLabel">类型</span>}>
                  <span className="formItemTextInitStyle">
                    {' '}
                    {basicInfo?.assertType >= 0
                      ? TMPL_ASSERT_TYPE_OBJ[basicInfo?.assertType]
                      : '-'}
                  </span>
            </Form.Item>
          </Col>
          {!basicInfo?.isRoot ? (<Col span={24}>
            <Form.Item label={<span className="formItemLabel">脚本</span>}>
                  <span className="formItemTextInitStyle">
                    <PythonCodeMirror onChange={onChange} codeValue={basicInfo?.codeDetail} codeDisable={0}/>
                  </span>
            </Form.Item>
          </Col>) : ('')}
          {!basicInfo?.isRoot ? (<Col span={24}>
            <Form.Item label={<span className="formItemLabel">参数</span>}>
                  <span className="formItemTextInitStyle">
                    <ParamCommonTable data={paramDataList} setData={setParamDataList} readOnly={readOnly} reloadTab={reloadTab}/>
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
      </Form>
    </Card> : <Card style={{height: '100%'}}/>
  )

}

export default TmplDetailRight;
