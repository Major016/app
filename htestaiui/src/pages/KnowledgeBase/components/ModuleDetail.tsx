/*
 * @Description: 模块详情组件
 * @Author: chenjincheng
 * @Date: 2025-11-13
 */
import React from 'react';
import { Tag } from 'antd';

interface ModuleDetailProps {
  data: any;
}

const ModuleDetail: React.FC<ModuleDetailProps> = ({ data }) => {
  const getPriorityColor = (priority: string) => {
    const colorMap: Record<string, string> = {
      P0: '#ff4d4f',
      P1: '#ff7a45',
      P2: '#ffa940',
      P3: '#52c41a',
    };
    return colorMap[priority] || '#1890ff';
  };

  return (
    <div className="kb-detail-content">
      <div className="detail-section">
        <div className="info-grid">
          <div className="info-item">
            <span className="info-label">名称：</span>
            <span className="info-value">{data.moduleName}</span>
          </div>
          <div className="info-item">
            <span className="info-label">重要等级：</span>
            <span className="info-value">
              {data.modulePriority && (
                <Tag color={getPriorityColor(data.modulePriority)}>
                  {data.modulePriority}
                </Tag>
              )}
            </span>
          </div>
          <div className="info-item full-width">
            <span className="info-label">描述：</span>
            <span className="info-value">{data.moduleDesc}</span>
          </div>
          <div className="info-item">
            <span className="info-label">负责人：</span>
            <span className="info-value">{data.owner}</span>
          </div>
          <div className="info-item">
            <span className="info-label">类型：</span>
            <span className="info-value">
              {data.moduleType === 1 ? '模块' : '其他'}
            </span>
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
    </div>
  );
};

export default ModuleDetail;
