import {Modal, Spin} from 'antd';
import React, {useState, useEffect, useRef} from 'react';
import {useSetState} from 'ahooks';
import {Card, Tabs} from 'antd';
import {render as renderAmis} from '@dataseed/amis';
import {ScopedContext} from '@dataseed/amis';
import {env} from "@/utils/amisEnv";
import './index.less';
import {MockSceneDetailAmis} from "@/pages/mockScene/components/amisJson/baseDetail";
import {RuleConfigDetailAmis} from "@/pages/mockScene/components/amisJson/ruleConfig";
import {MockSceneRespDetailAmis} from "@/pages/mockScene/components/amisJson/respDetail";
import {MockSceneReqListDetailAmis} from "@/pages/mockScene/components/amisJson/reqListDetail";
import MockRespData from "@/pages/case/components/testCase/caseData/mockRespData";
import {MockSceneRespHeaderAmis} from "@/pages/mockScene/components/amisJson/respDetail/respHeader";

const MockSceneDetailModel = (props: any) => {
  console.log(props, "ppppp")
  const {isModalOpen, setIsModalOpen, currentRecord, mockEnv, appName, source, activeTabKey, appId, interfaceId, onRefresh} = props;
  const [loading, setLoading] = useState<boolean>(false);
  const [activeTab, setActiveTab] = useState<string>('1');
  const [respTab, setRespTab] = useState<string>('1');
  const [mockRespData, setMockRespData] = useState([]);
  const mockRespDataRef = useRef<any>();

  const [titleInfo, setTitleInfo] = useSetState<any>({
    loading: false,
    name: '',
    env: ''
  });

  const sceneId = currentRecord?.id;

  const handleCancel = () => {
    setIsModalOpen(false);
    // 刷新表格数据
    if (onRefresh) {
      onRefresh();
    }
  };

  const onRespChange = (key: string) => {
    setRespTab(key);
    if (key === '1') {
      mockRespDataRef?.current?.getCaseData()
    }
    if (key === '2') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('ruleTmplRespDetail_page')
        ?.reload?.();
    }
  }

  const onChange = (key: string) => {
    setActiveTab(key);
    if (key === '1') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('mockSceneDetail_page')
        ?.reload?.();
    }
    if (key === '2') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('ruleConfigDetail_form')
        ?.reload?.();
    }
    if (key === '3') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('ruleTmplRespDetail_page')
        ?.reload?.();
    }
    if (key === '4') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('mockSceneReqListDetail')
        ?.reload?.();
    }
    if (key === '5') {
      setRespTab('1')
      mockRespDataRef?.current?.getCaseData()
    }
  };

  const commonItem = [
    {
      label: '基本信息', key: '1', children: <div>
        {renderAmis(
          MockSceneDetailAmis(sceneId, activeTabKey, appId, interfaceId,
            mockEnv, appName, source, activeTab,
            setTitleInfo),
          {
            data: {
              appName
            },
          },
          env,
        )}
      </div>
    },
    {
      label: '策略配置', key: '2', children: <div>
        {renderAmis(
          RuleConfigDetailAmis(sceneId),
          {},
          env,
        )}
      </div>
    },
  ];

  const respItem = [
    {
      label: '应答Body', key: '1', children: <MockRespData sceneId={sceneId} setReqData={setMockRespData} ref={mockRespDataRef} setLoading={setLoading}/>
    },
    {
      label: '应答Header', key: '2', children: <div>
        {renderAmis(
          MockSceneRespHeaderAmis(sceneId),
          {},
          env,
        )}
      </div>
    },
  ]

  const apiItem = [
    ...commonItem,
    {
      label: '应答参数', key: '5', children: <Tabs items={respItem} activeKey={respTab} onChange={onRespChange}/>
    },
    {
      label: '调用日志', key: '4', children: <div>
        {renderAmis(
          MockSceneReqListDetailAmis(sceneId, interfaceId),
          {},
          env,
        )}
      </div>
    },
  ]

  const autoItem = [
    ...commonItem,
    {
      label: '应答参数', key: '3', children: <div>
        {renderAmis(
          MockSceneRespDetailAmis(sceneId),
          {},
          env,
        )}
      </div>
    },
    {
      label: '调用日志', key: '4', children: <div>
        {renderAmis(
          MockSceneReqListDetailAmis(sceneId, interfaceId),
          {},
          env,
        )}
      </div>
    },
  ]

  return (
    <Modal
      title={`场景配置 - ${currentRecord?.scene || ''}`}
      open={isModalOpen}
      onCancel={handleCancel}
      width={1400}
      footer={null}
      destroyOnClose
    >
      <Spin spinning={loading}>
        <Card>
          <Tabs items={source === '0' ? apiItem : autoItem} activeKey={activeTab} onChange={onChange}/>
        </Card>
      </Spin>
    </Modal>
  )
}
export default MockSceneDetailModel;
