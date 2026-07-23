/*
 * @Description: 知识库模块管理
 * @Author: chenjincheng
 * @Date: 2025-11-13
 */
import React, { useEffect, useState, useRef } from 'react';
import { Button, Input, Tree, message, Select } from 'antd';
import {
  PlusOutlined,
  SearchOutlined,
  FolderOutlined,
  FolderOpenOutlined,
  FileTextOutlined,
  CheckCircleOutlined,
} from '@ant-design/icons';
import { getModuleTree, getProductList } from '@/service/knowledgeBase';
import ModuleDetail from './components/ModuleDetail';
import FunctionDetail from './components/FunctionDetail';
import FeatureDetail from './components/FeatureDetail';
import './index.less';

const { Search } = Input;

interface TreeNodeData {
  id: number;
  key: string;
  title: string;
  children?: TreeNodeData[];
  // 模块字段
  moduleName?: string;
  moduleDesc?: string;
  moduleStatus?: number;
  moduleType?: number;
  modulePriority?: string;
  // 功能字段
  functionName?: string;
  functionDesc?: string;
  functionStatus?: number;
  functionType?: number;
  functionPriority?: string;
  // 功能点字段
  featureName?: string;
  featureDesc?: string;
  featurePriority?: string;
  functionId?: number;
  // 公共字段
  owner?: string;
  createdBy?: string;
  createdAt?: string;
  updatedBy?: string;
  updatedAt?: string;
  nodeType?: 'module' | 'function' | 'feature';
}

const KnowledgeBase: React.FC = () => {
  const [treeData, setTreeData] = useState<TreeNodeData[]>([]);
  const [expandedKeys, setExpandedKeys] = useState<React.Key[]>([]);
  const [selectedKeys, setSelectedKeys] = useState<React.Key[]>([]);
  const [selectedNode, setSelectedNode] = useState<TreeNodeData | null>(null);
  const [loading, setLoading] = useState(false);
  const [searchValue, setSearchValue] = useState('');
  const [leftPanelWidth, setLeftPanelWidth] = useState(320);
  const [isResizing, setIsResizing] = useState(false);
  const resizeRef = useRef<HTMLDivElement>(null);
  const [productList, setProductList] = useState<any[]>([]);
  const [selectedProductId, setSelectedProductId] = useState<number | undefined>(undefined);

  // 加载产品列表
  const loadProductList = async () => {
    try {
      const res = await getProductList();
      if (res.code === 200 && res.data?.list) {
        setProductList(res.data.list);
        // 默认选中第一个产品
        if (res.data.list.length > 0) {
          setSelectedProductId(res.data.list[0].id);
        }
      } else {
        message.error(res.message || '加载产品列表失败');
      }
    } catch (error) {
      message.error('加载产品列表失败');
    }
  };

  // 加载树形数据
  const loadTreeData = async (productId: number) => {
    setLoading(true);
    try {
      const res = await getModuleTree({ productId });
      if (res.code === 200) {
        const formattedData = formatTreeData(res.data);
        setTreeData(formattedData);
        // 默认展开第一层
        if (formattedData.length > 0) {
          setExpandedKeys([formattedData[0].key]);
        }
        // 清空选中节点
        setSelectedKeys([]);
        setSelectedNode(null);
      } else {
        message.error(res.message || '加载失败');
      }
    } catch (error) {
      message.error('加载数据失败');
    } finally {
      setLoading(false);
    }
  };

  // 格式化树形数据
  const formatTreeData = (data: any[]): TreeNodeData[] => {
    return data.map((item) => {
      const node: TreeNodeData = {
        id: item.id,
        key: `module-${item.id}`,
        title: item.moduleName,
        moduleName: item.moduleName,
        moduleDesc: item.moduleDesc,
        moduleStatus: item.moduleStatus,
        moduleType: item.moduleType,
        modulePriority: item.modulePriority,
        owner: item.owner,
        createdBy: item.createdBy,
        createdAt: item.createdAt,
        updatedBy: item.updatedBy,
        updatedAt: item.updatedAt,
        nodeType: 'module',
      };

      if (item.children && item.children.length > 0) {
        node.children = item.children.map((func: any) => {
          const funcNode: TreeNodeData = {
            id: func.id,
            key: `function-${func.id}`,
            title: func.functionName,
            functionName: func.functionName,
            functionDesc: func.functionDesc,
            functionStatus: func.functionStatus,
            functionType: func.functionType,
            functionPriority: func.functionPriority,
            owner: func.owner,
            createdBy: func.createdBy,
            createdAt: func.createdAt,
            updatedBy: func.updatedBy,
            updatedAt: func.updatedAt,
            nodeType: 'function',
          };

          if (func.children && func.children.length > 0) {
            funcNode.children = func.children.map((feature: any) => ({
              id: feature.id,
              key: `feature-${feature.id}`,
              title: feature.featureName,
              featureName: feature.featureName,
              featureDesc: feature.featureDesc,
              featurePriority: feature.featurePriority,
              functionId: feature.functionId,
              owner: feature.owner,
              createdBy: feature.createdBy,
              createdAt: feature.createdAt,
              updatedBy: feature.updatedBy,
              updatedAt: feature.updatedAt,
              nodeType: 'feature',
            }));
          }

          return funcNode;
        });
      }

      return node;
    });
  };

  useEffect(() => {
    loadProductList();
  }, []);

  useEffect(() => {
    if (selectedProductId) {
      loadTreeData(selectedProductId);
    }
  }, [selectedProductId]);

  // 产品选择变化
  const handleProductChange = (value: number) => {
    setSelectedProductId(value);
  };

  // 处理拖动调整宽度
  useEffect(() => {
    const handleMouseMove = (e: MouseEvent) => {
      if (!isResizing) return;
      const newWidth = e.clientX - 16; // 减去padding
      if (newWidth >= 200 && newWidth <= 600) {
        setLeftPanelWidth(newWidth);
      }
    };

    const handleMouseUp = () => {
      setIsResizing(false);
    };

    if (isResizing) {
      document.addEventListener('mousemove', handleMouseMove);
      document.addEventListener('mouseup', handleMouseUp);
    }

    return () => {
      document.removeEventListener('mousemove', handleMouseMove);
      document.removeEventListener('mouseup', handleMouseUp);
    };
  }, [isResizing]);

  // 开始拖动
  const handleMouseDown = () => {
    setIsResizing(true);
  };

  // 树节点选择
  const onSelect = (selectedKeysValue: React.Key[], info: any) => {
    setSelectedKeys(selectedKeysValue);
    if (info.node) {
      setSelectedNode(info.node);
    }
  };

  // 树节点展开
  const onExpand = (expandedKeysValue: React.Key[]) => {
    setExpandedKeys(expandedKeysValue);
  };

  // 搜索功能
  const onSearch = (value: string) => {
    setSearchValue(value);
    if (!value) {
      const formattedData = formatTreeData(treeData);
      setTreeData(formattedData);
      return;
    }
    // TODO: 实现搜索过滤逻辑
  };

  // 自定义树节点图标
  const getTreeIcon = (node: any) => {
    const { nodeType, expanded } = node;
    if (nodeType === 'module') {
      return expanded ? <FolderOpenOutlined /> : <FolderOutlined />;
    }
    if (nodeType === 'function') {
      return <FileTextOutlined />;
    }
    if (nodeType === 'feature') {
      return <CheckCircleOutlined />;
    }
    return null;
  };

  // 渲染详情内容
  const renderDetail = () => {
    if (!selectedNode) {
      return (
        <div className="empty-detail">
          <p>请从左侧选择一个节点查看详情</p>
        </div>
      );
    }

    const { nodeType } = selectedNode;

    if (nodeType === 'module') {
      return <ModuleDetail data={selectedNode} />;
    }

    if (nodeType === 'function') {
      return <FunctionDetail data={selectedNode} />;
    }

    if (nodeType === 'feature') {
      return <FeatureDetail data={selectedNode} />;
    }

    return null;
  };

  return (
    <div className="knowledge-base-container">
      <div className="kb-left-panel" style={{ width: leftPanelWidth }}>
        <div className="kb-filter">
          <Select
            style={{ width: '100%' }}
            placeholder="请选择产品"
            value={selectedProductId}
            onChange={handleProductChange}
            options={productList.map((item) => ({
              label: item.productName,
              value: item.id,
            }))}
          />
        </div>
        <div className="kb-search">
          <Search
            placeholder="搜索模块/功能"
            allowClear
            onSearch={onSearch}
            prefix={<SearchOutlined />}
          />
        </div>
        <div className="kb-action">
          <Button
            type="primary"
            icon={<PlusOutlined />}
            block
            style={{ height: '30px' }}
          >
            新建模块
          </Button>
        </div>
        <div className="kb-tree">
          {loading ? (
            <div style={{ textAlign: 'center', padding: '20px' }}>加载中...</div>
          ) : (
            <Tree
              showLine
              showIcon
              icon={getTreeIcon}
              treeData={treeData}
              expandedKeys={expandedKeys}
              selectedKeys={selectedKeys}
              onSelect={onSelect}
              onExpand={onExpand}
            />
          )}
        </div>
        <div
          ref={resizeRef}
          className="kb-resize-handle"
          onMouseDown={handleMouseDown}
        />
      </div>
      <div className="kb-right-panel">
        <div className="kb-detail">{renderDetail()}</div>
      </div>
    </div>
  );
};

export default KnowledgeBase;
