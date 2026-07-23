import React, { useState } from 'react';
import { Tag, Tabs, Button, Select, Table } from 'antd';

interface FeatureDetailProps {
  data: any;
}

const FeatureDetail: React.FC<FeatureDetailProps> = ({ data }) => {
  const [activeTab, setActiveTab] = useState('basic');
  const [selectedVersion, setSelectedVersion] = useState('v4.0');

  const versionData: Record<string, any> = {
    'v4.0': {
      req: 'REQ-3288',
      creator: '刘冬博',
      desc: '对于一线经办达成特定条件后，希望可以有 荣誉鼓励感 ，通过发放领取徽章的形式来实现；',
      rules: [
        { key: '1', ruleDesc: '点击【新建徽章】按钮，应弹出“新建徽章”的弹窗页。', ruleType: '界面与交互规则', priority: 'P0', creator: '马永志', updater: '马永志', createTime: '2025-11-24 19:01:08', updateTime: '2025-11-24 19:01:08' },
        { key: '2', ruleDesc: '“业务线”字段为下拉单选，后期不可编辑。', ruleType: '界面与交互规则', priority: 'P1', creator: '马永志', updater: '马永志', createTime: '2025-11-24 19:01:08', updateTime: '2025-11-24 19:01:08' },
        { key: '3', ruleDesc: '“徽章代码”、“徽章名称”在同一业务线内不能重复。', ruleType: '字段校验规则', priority: 'P1', creator: '马永志', updater: '马永志', createTime: '2025-11-24 19:01:08', updateTime: '2025-11-24 19:01:08' },
        { key: '4', ruleDesc: '“徽章图片”字段，支持png、svg格式图片。', ruleType: '字段校验规则', priority: 'P1', creator: '马永志', updater: '马永志', createTime: '2025-11-24 19:01:08', updateTime: '2025-11-24 19:01:08' },
        { key: '5', ruleDesc: '点击【确认】按钮后，需弹出二次确认弹窗，内容为“确定保存【徽章代码】吗?”。', ruleType: '提示与反馈规则', priority: 'P1', creator: '马永志', updater: '马永志', createTime: '2025-11-24 19:01:08', updateTime: '2025-11-24 19:01:08' },
      ],
    },
    'v3.0': {
      req: 'REQ-3109',
      creator: '张三',
      desc: '优化系统性能，提升用户体验。增加新的业务规则支持，完善现有功能模块。',
      rules: [
        { key: '1', ruleDesc: '在【已上传】和【已上传】状态下，编辑时计算的规则可用', ruleType: '通用业务规则', priority: 'P2', creator: 'AT', updater: '刘冬博', createTime: '2025-08-07 12:06:32', updateTime: '2025-08-07 12:10:15' },
        { key: '2', ruleDesc: '【删除】根据用于删除样本文件，第二个操作', ruleType: '前端按钮规则', priority: 'P0', creator: '刘冬博', updater: '刘冬博', createTime: '2025-08-07 12:06:32', updateTime: '2025-08-07 12:10:15' },
        { key: '3', ruleDesc: '【提交】按钮在特定状态下可用', ruleType: '前端按钮规则', priority: 'P1', creator: '张三', updater: '张三', createTime: '2025-08-07 12:06:32', updateTime: '2025-08-07 12:10:15' },
      ],
    },
    'v2.0': {
      req: 'REQ-1088',
      creator: '李四',
      desc: '初始版本功能实现，包含基础的业务流程和数据管理功能。',
      rules: [
        { key: '1', ruleDesc: '【新增】功能基础规则验证', ruleType: '通用业务规则', priority: 'P0', creator: '李四', updater: '李四', createTime: '2025-05-26 15:32:56', updateTime: '2025-05-26 15:40:20' },
      ],
    },
    'v1.0': {
      req: 'REQ-1037',
      creator: '王五',
      desc: '系统初始化版本，搭建基础架构和核心功能模块。',
      rules: [
        { key: '1', ruleDesc: '【基础】系统初始化规则', ruleType: '系统规则', priority: 'P0', creator: '王五', updater: '王五', createTime: '2024-12-03 10:02:16', updateTime: '2024-12-03 10:15:30' },
        { key: '2', ruleDesc: '【权限】用户权限验证规则', ruleType: '权限规则', priority: 'P0', creator: '王五', updater: '王五', createTime: '2024-12-03 10:02:16', updateTime: '2024-12-03 10:15:30' },
      ],
    },
  };

  const getPriorityColor = (priority: string) => {
    const colorMap: Record<string, string> = {
      P0: '#ff4d4f',
      P1: '#ff7a45',
      P2: '#ffa940',
      P3: '#52c41a',
    };
    return colorMap[priority] || '#1890ff';
  };

  const renderBasicInfo = () => (
    <div className="detail-section feature-basic-info">
      <div className="info-grid">
        <div className="info-item">
          <span className="info-label">名称：</span>
          <span className="info-value">{data.featureName}</span>
        </div>
        <div className="info-item">
          <span className="info-label">重要等级：</span>
          <span className="info-value">
            {data.featurePriority && (
              <Tag color={getPriorityColor(data.featurePriority)}>
                {data.featurePriority}
              </Tag>
            )}
          </span>
        </div>
        <div className="info-item full-width">
          <span className="info-label">描述：</span>
          <span className="info-value">{data.featureDesc}</span>
        </div>
        <div className="info-item">
          <span className="info-label">负责人：</span>
          <span className="info-value">{data.owner}</span>
        </div>
        <div className="info-item">
          <span className="info-label">组织：</span>
          <span className="info-value">{data.createdBy}</span>
        </div>
        <div className="info-item">
          <span className="info-label">创建时间：</span>
          <span className="info-value">{data.createdAt}</span>
        </div>
        <div className="info-item">
          <span className="info-label">更新人：</span>
          <span className="info-value">{data.updatedBy}</span>
        </div>
        <div className="info-item">
          <span className="info-label">更新时间：</span>
          <span className="info-value">{data.updatedAt}</span>
        </div>
      </div>
    </div>
  );

  const renderRuleVersion = () => {
    const currentVersionData = versionData[selectedVersion];
    const columns: any = [
      { title: '序号', width: 60, render: (_: any, __: any, index: number) => index + 1 },
      { title: '规则描述', dataIndex: 'ruleDesc', width: 200 },
      { title: '规则类型', dataIndex: 'ruleType', width: 120 },
      { title: '优先级', dataIndex: 'priority', width: 80, render: (priority: string) => <Tag color={getPriorityColor(priority)}>{priority}</Tag> },
      { title: '创建人', dataIndex: 'creator', width: 100 },
      { title: '更新人', dataIndex: 'updater', width: 100 },
      { title: '创建时间', dataIndex: 'createTime', width: 160 },
      { title: '更新时间', dataIndex: 'updateTime', width: 160 },
      { title: '操作', width: 120, render: () => (<span><a style={{ marginRight: 8 }}>编辑</a><a>删除</a></span>) },
    ];

    return (
      <div className="rule-version-section">
        <div className="rule-version-header">
          <Button type="primary">+ 新增版本</Button>
        </div>
        <div className="rule-version-content">
          <div className="version-info">
            <div className="info-item"><span className="info-label">REQ：</span><span className="info-value"><a>{currentVersionData.req}</a></span></div>
            <div className="info-item"><span className="info-label">创建人：</span><span className="info-value">{currentVersionData.creator}</span></div>
          </div>
          <div className="rule-desc">
            <span className="info-label">需求描述：</span>
            <span className="info-value">{currentVersionData.desc}</span>
          </div>
          <div className="rule-action"><Button type="primary">+ 新增规则</Button></div>
          <Table columns={columns} dataSource={currentVersionData.rules} pagination={{ pageSize: 10 }} />
        </div>
      </div>
    );
  };

  const tabItems = [
    { key: 'basic', label: '基本信息', children: renderBasicInfo() },
    { key: 'ruleVersion', label: '规则版本', children: renderRuleVersion() },
  ];

  const tabBarExtraContent = activeTab === 'ruleVersion' ? (
    <div className="version-select-extra">
      <span style={{ marginRight: 8 }}>版本：</span>
      <Select
        value={selectedVersion}
        onChange={setSelectedVersion}
        style={{ width: 300 }}
        options={[
          { label: 'v4.0 REQ-3288 2025-09-10 19:01:08', value: 'v4.0' },
          { label: 'v3.0 REQ-3109 2025-08-07 12:06:32', value: 'v3.0' },
          { label: 'v2.0 REQ-1088 2025-05-26 15:32:56', value: 'v2.0' },
          { label: 'v1.0 REQ-1037 2024-12-03 10:02:16', value: 'v1.0' },
        ]}
      />
    </div>
  ) : null;

  return (
    <div className="kb-detail-content feature-detail">
      <Tabs
        activeKey={activeTab}
        onChange={setActiveTab}
        items={tabItems}
        tabBarExtraContent={tabBarExtraContent}
      />
    </div>
  );
};

export default FeatureDetail;
