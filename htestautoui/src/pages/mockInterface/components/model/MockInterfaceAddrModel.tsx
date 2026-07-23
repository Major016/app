/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  Mock-地址
 * @Author: chenjincheng
 * @Date: 2025-04-02 21:39:07
 */
import {Typography} from 'antd';
import {Modal, Form, Spin, Row, Col, message as Message} from 'antd';
import React, {useState} from 'react';
import copy from 'copy-to-clipboard';
import {ExclamationCircleOutlined, CopyOutlined} from '@ant-design/icons';
import './index.less'

const {Paragraph, Link} = Typography;
const MockInterfaceAddrModel = (props: any) => {
  const {isModalOpen, setIsModalOpen, rowRecord} = props;
  const [loading, setLoading] = useState<boolean>(false);
  const handleCancel = () => {
    setIsModalOpen(false);
  };

  // @ts-ignore
  return (
    <Modal
      className="addEntryModel"
      title="mock服务"
      open={isModalOpen}
      width={'40%'}
      maskClosable={false}
      onOk={() => handleCancel()}
      okButtonProps={{loading, disabled: loading}}
      onCancel={() => handleCancel()}
      okText="确 认"
      cancelText="取 消"
    >
      <Spin spinning={loading}>
        <Form>
          <Row className="formItemMg">
            <Col span={24}>
              <Form.Item label={<span className="formItemLabel">Tips</span>}>
                  <span className="formItemTextInitStyle">
                    {' '}
                    <div className="tips">
                    <ExclamationCircleOutlined className="icon" rev={undefined}/>
                    <span>
                      url中的正则表达式（如\d,\s）需替换成真实值
                    </span>
                    </div>
                  </span>
              </Form.Item>
            </Col>
            <Col span={16}>
              <Form.Item label={<span className="formItemLabel">Mock地址</span>}>
                  <span className="formItemTextInitStyle">
                    {rowRecord?.url || '-'}
                    <CopyOutlined
                      style={{color: '#007bff', marginLeft: 8}}
                      onClick={() => {
                        const ret = copy(`${'/mockservice/mock' + rowRecord?.url}`, {});
                        ret && Message.success('内容已拷贝到剪切板');
                      }} rev={undefined}
                    />
                    {/*<Paragraph copyable={{*/}
                    {/*  icon: [<CopyOutlined rev={undefined}/>, <CopyOutlined rev={undefined}/>],*/}
                    {/*  tooltips: ['复制', '复制'],*/}
                    {/*  text: `${'/mockservice/mock' + rowRecord?.url}`,*/}
                    {/*  format: 'text/plain',*/}
                    {/*}} style={{marginBottom: 0}} ellipsis={true}>*/}
                    {/*  {rowRecord?.url || '-'}*/}
                    {/*</Paragraph>*/}
                  </span>
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label={<span className="formItemLabel">使用手册</span>}>
                  <span className="formItemTextInitStyle">
                    {' '}
                    <Link href="http://wiki.caijj.net/pages/viewpage.action?pageId=339981900" target="_blank">
                      {'手册wiki地址' || '-'}
                    </Link>
                  </span>
              </Form.Item>
            </Col>
          </Row>
        </Form>
      </Spin>
    </Modal>
  )

}
export default MockInterfaceAddrModel;
