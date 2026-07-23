/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板模块-模板内容-树表格
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 12:39:07
 */

import './index.less';
import {Button, Spin, message as Message, Table, Dropdown, Space, Popconfirm, Switch, Tag} from 'antd';
import type {TableColumnsType, MenuProps} from 'antd';
import React, {forwardRef, useEffect, useImperativeHandle, useState, useMemo, useContext} from 'react';
import type {DragEndEvent} from '@dnd-kit/core';
import {DndContext} from '@dnd-kit/core';
import {restrictToVerticalAxis} from '@dnd-kit/modifiers';
import {CSS} from '@dnd-kit/utilities';
import {arrayMove, SortableContext, useSortable, verticalListSortingStrategy} from '@dnd-kit/sortable';
import {
  buildTmplParam,
  collectItems,
  recurseArrayToTreeNode,
  replaceStepFieldValue,
  treeNodeRecurseToArray
} from "@/pages/template/utils";
import {DataType} from "@/pages/case/type";
import {RowContextProps} from "@/pages/template/type";
import {HolderOutlined, BarsOutlined, EditOutlined} from '@ant-design/icons';
import type {TableProps} from 'antd';
import BeyondOmission from '@/pages/task/components/beyond-omission';
import DropdownAddButton from "@/pages/template/common/tmplTreeLeft/dropdownAddButton";
import {
  copySectionStep,
  deletedStepDataById, getCaseDataTmplAllSection,
  getTmplAllSection,
  sortSectionAndStep, turnSectionAndStepStatus
} from "@/service/template";
import DropDownEditButton from "@/pages/template/common/tmplTreeLeft/dropDownEditButton";
import {TMPL_ASSERT_TYPE_OBJ} from "@/pages/template/constant";
import BatchEditOtherCaseParamStepModel
  from "@/pages/case/components/model/batchEditParamValueModel/batchEditStepIndex";


interface RowProps extends React.HTMLAttributes<HTMLTableRowElement> {
  'data-row-key': string;
}

const RowContext = React.createContext<RowContextProps>({});

const DragHandle: React.FC = () => {
  const {setActivatorNodeRef, listeners} = useContext(RowContext);
  return (
    <Button
      type="text"
      size="small"
      icon={<HolderOutlined rev={undefined}/>}
      style={{cursor: 'move', marginLeft: 8}}
      ref={setActivatorNodeRef}
      {...listeners}
    />
  );
};

const Row: React.FC<RowProps> = (props) => {
  const {
    attributes,
    listeners,
    setNodeRef,
    setActivatorNodeRef,
    transform,
    transition,
    isDragging,
  } = useSortable({id: props['data-row-key']});

  const style: React.CSSProperties = {
    ...props.style,
    transform: CSS.Translate.toString(transform),
    transition,
    ...(isDragging ? {position: 'relative', zIndex: 9999} : {}),
  };

  const contextValue = useMemo<RowContextProps>(
    () => ({setActivatorNodeRef, listeners}),
    [setActivatorNodeRef, listeners],
  );

  return (
    <RowContext.Provider value={contextValue}>
      <tr {...props} ref={setNodeRef} style={style} {...attributes} />
    </RowContext.Provider>
  );
};
const TmplTreeLeft = (props: any, ref: any) => {
  const {
    templateId,
    nodeSelectChanged,
    setIsModalOpen,
    setCurrentRecord,
    setIsCopyModalOpen,
    setIsStepModalOpen,
    source
  } = props;
  const [treeLoading, setTreeLoading] = useState(false);
  const [stepBatchEditModel, setStepBatchEditModel] = useState(false);
  const [dataSource, setDataSource] = useState<any>([]);
  const [expandedRowKeys, setExpandedRowKeys] = useState<string[]>([]);
  const [rowSelectId, setRowSelectId] = useState<any>("");
  const [rowRecord, setRowRecord] = useState<any>({});
  const [showAll, setShowAll] = useState<boolean>(false);
  type TableRowSelection<T extends object> = TableProps<T>['rowSelection'];
  const [rowSelection, setRowSelection] = useState<TableRowSelection<DataType> | undefined>({});

  useEffect(() => {
    getTabData()
  }, []);

  useImperativeHandle(ref, () => {
    return {
      reloadTab,
      reloadTree,
    };
  });

  const getTabData = async () => {
    if (templateId) {
      setTreeLoading(true);
      const buildParam = {
        ...templateId,
        flag: showAll === true ? 0 : 1 // 1为显示已启用的
      }
      try {
        const {data, code} = source === 'case' ? await getCaseDataTmplAllSection(buildParam) : await getTmplAllSection(buildParam);
        if (Number(code) === 10000) {
          setDataSource(data?.testSectionVOList)
          setExpandedRowKeys(collectItems(data?.testSectionVOList))
          setTreeLoading(false);
        }
      } catch (error) {
        setTreeLoading(false);
      }
    }
  };

  const sortTmplSectionStep = async (payload: any) => {
    if (payload) {
      setTreeLoading(true);
      try {
        const param = buildTmplParam(templateId?.templateId, payload);
        const {data, code} = await sortSectionAndStep(param);
        if (Number(code) === 10000) {
          setTreeLoading(false);
        } else {
          setTreeLoading(false);
        }
      } catch (error) {
        setTreeLoading(false);
      }
    }
  };
  const reloadTab = (item: any) => {
    const newData = replaceStepFieldValue(item, dataSource);
    setDataSource(newData)
  };
  const reloadTree = () => {
    getTabData()
  };

  const handleDelete = async () => {
    if (rowRecord?.id) {
      setTreeLoading(true);
      try {
        const {message, code} = await deletedStepDataById({stepId: rowRecord?.id});
        if (Number(code) === 10000) {
          getTabData()
          Message.info("删除成功!")
        } else {
          setTreeLoading(false);
          Message.error(message)
        }
      } catch (error) {
        setTreeLoading(false);
      }
    }
  };

  const handleCopyStep = async () => {
    if (rowRecord?.id) {
      setTreeLoading(true);
      try {
        const {data, code} = await copySectionStep({copyStepId: rowRecord?.id, sectionId: rowRecord?.sectionId});
        if (Number(code) === 10000) {
          getTabData()
          Message.info("复制成功!")
        } else {
          setTreeLoading(false);
        }
      } catch (error) {
        setTreeLoading(false);
      }
    }
  };

  const items: MenuProps['items'] = [
    {
      label: <Popconfirm placement="top" title="确认要复制该步骤吗?" onConfirm={() => handleCopyStep()}>
        复制步骤
      </Popconfirm>,
      key: '1',
    },
    {
      type: 'divider',
    },
    {
      label: <Popconfirm placement="top" title="不支持恢复！确认要删除步骤吗?" onConfirm={() => handleDelete()}>
        删除步骤
      </Popconfirm>,
      key: '2',
    },
  ];

  const onClick: MenuProps['onClick'] = ({key}) => {
    if (key === '1') {

    } else if (key === '3') {
      setIsStepModalOpen(true)
      setCurrentRecord({sectionId: rowRecord?.id})
    }
  };

  const batchEditClick = (record: any) => {
    setStepBatchEditModel(true)
    console.log(record, "re=======")
  };

  const onActionChange = async (record: any) => {
    console.log(record, "re=======")
    if (record?.id) {
      setTreeLoading(true);
      const buildParam = {
        caseId: templateId?.templateId,
        id: record?.id,
        isRoot: !!record?.isRoot,
        curStatus: record?.caseStatus
      }
      try {
        const {data, code} = await turnSectionAndStepStatus(buildParam);
        if (Number(code) === 10000) {
          getTabData()
          setTreeLoading(false);
        } else {
          setTreeLoading(false);
        }
      } catch (error) {
        setTreeLoading(false);
      }
    }
  };

  const getItemName = (item: any) => {
    if (item?.paramValue) {
      return item?.paramValue
    } else if (item?.value) {
      return '${' + item?.value + '}'
    } else {
      return null;
    }
  }

  const getItemTip = (item: any) => {
    if (item?.value || item?.paramValue) {
      return '=='
    } else {
      return null
    }
  }

  const getItemColor = (item: any) => {
    if (item?.paramValue) {
      return '#1677ff'
    } else if (item?.value) {
      return 'rgb(52 192 115)'
    } else {
      return ''
    }
  }

  const columns: TableColumnsType<DataType> = [
    {
      title: '标题', dataIndex: 'name', width: '80%', render: (text: any, record: any) => {
        return record?.isRoot ? (
          <BeyondOmission width={'78%'}>
            <div style={{color: '#eb5adc', fontWeight: 700}}>
              {text}
            </div>
          </BeyondOmission>
        ) : (
          <BeyondOmission width={'78%'}>
            <div>
              <span>{record?.keyword}==</span>
              {[1,2].includes(record?.assertType) ? <span>
                <Tag color="#2db7f5" style={{marginInlineEnd: 0}}>{TMPL_ASSERT_TYPE_OBJ[record?.assertType]}</Tag>==
              </span> : null}
              <span>&lt;{text}&gt;==</span>
              {record?.stepFieldVOList ? record?.stepFieldVOList.map((item: any) => {
                return (
                  item?.name && item?.parameterized ===1 ? <span style={{color: getItemColor(item)}}>{getItemName(item)}
                    <span style={{color: 'rgb(0 0 0 / 88%)'}}>
                    {getItemTip(item)}
                  </span>
                </span> : ''
                )
              }) : null}
            </div>
          </BeyondOmission>
        )
      }
    },
    {
      title: '操作',
      key: 'sort',
      align: 'center',
      width: '20%',
      render: (text: any, record: any) => {
        if (!source && record?.isRoot) {
          return <div>
            <DropDownEditButton onClick={onClick} getTabData={getTabData} rowRecord={rowRecord}
                                setTreeLoading={setTreeLoading}></DropDownEditButton>
            <DragHandle/>
          </div>
        } else if (!source && !record?.isRoot) {
          return <div>
            <Dropdown menu={{items, onClick}} trigger={['click']}>
              <a onClick={(e) => e.preventDefault()}>
                <Space>
                  <BarsOutlined rev={undefined}/>
                </Space>
              </a>
            </Dropdown>
            <DragHandle/>
          </div>
        } else if (source === 'case') {
          return <div>
            <Switch size="small" checked={record?.caseStatus === 'ON'} onChange={() => onActionChange(record)}/>
            <Button type="text" icon={<EditOutlined rev={undefined}/>} size='small' style={{marginLeft: 5}} onClick={() => batchEditClick(record)}/>
          </div>
        }
      }
    },
  ];

  const onDragEnd = ({active, over}: DragEndEvent) => {
    if (active.id !== over?.id) {
      setDataSource((prevState: any) => {
        const newPrevState = treeNodeRecurseToArray(active.id, prevState);
        if (!newPrevState) {
          return prevState;
        }
        const activeRecord = newPrevState.find((record) => record.key === active?.id);
        const overRecord = newPrevState.find((record) => record.key === over?.id);
        console.log(activeRecord, overRecord)
        if (activeRecord?.isRoot !== overRecord?.isRoot) {
          Message.error("不能跨类型移动！")
          return prevState;
        } else if (activeRecord.isRoot && overRecord.isRoot) {
          const activeIndex = prevState.findIndex((record: any) => record.key === active?.id);
          const overIndex = prevState.findIndex((record: any) => record.key === over?.id);
          const arrayMoveData = arrayMove(prevState, activeIndex, overIndex);
          sortTmplSectionStep(arrayMoveData)
          return arrayMoveData;
        } else if (!activeRecord?.isRoot && !overRecord?.isRoot) {
          const activeIndex = newPrevState.findIndex((record) => record.key === active?.id);
          const overIndex = newPrevState.findIndex((record) => record.key === over?.id);
          const arrayMoveData = recurseArrayToTreeNode(arrayMove(newPrevState, activeIndex, overIndex));
          sortTmplSectionStep(arrayMoveData)
          return arrayMoveData;
        }
      });
    }
  };

  const onExpand = (expanded: boolean, record: Record<string, any>) => {
    if (expandedRowKeys.includes(record.key)) {
      setExpandedRowKeys(expandedRowKeys.filter((item) => item !== record.key));
      return;
    }
    setExpandedRowKeys([...expandedRowKeys, record.key]);
  };

  const handleRowClick = (record: any) => {
    setRowSelectId(record?.key)
    setRowRecord(record)
    nodeSelectChanged(record)
  };

  const tableProps: TableProps<DataType> = {
    rowSelection
  };

  const handleRowSelectionChange = (enable: boolean) => {
    setRowSelection(enable ? {} : undefined);
  };

  const updateTestCaseShow = async (checked: boolean) => {
    if (templateId) {
      setTreeLoading(true);
      const buildParam = {
        ...templateId,
        flag: checked ? 0 : 1 // 1为显示已启用的
      }
      try {
        const {data, code} = await getCaseDataTmplAllSection(buildParam);
        if (Number(code) === 10000) {
          setDataSource(data?.testSectionVOList)
          setExpandedRowKeys(collectItems(data?.testSectionVOList))
          setTreeLoading(false);
        }
      } catch (error) {
        setTreeLoading(false);
      }
    }
  };

  const onChange = (checked: boolean) => {
    setShowAll(checked)
    updateTestCaseShow(checked)
  };

  return (
    <div className="sortTreeLeft">
      <BatchEditOtherCaseParamStepModel
        setIsModalOpen={setStepBatchEditModel}
        isModalOpen={stepBatchEditModel}
        rightClickRecord={rowRecord}
        templateId={templateId}
        getCaseData={getTabData}
      />
      <Spin spinning={treeLoading}>
        {/*<Form layout="inline" className="table-demo-control-bar" style={{ marginBottom: 16 }}>*/}
        {/*  <Form.Item label="Checkbox">*/}
        {/*    <Switch checked={!!rowSelection} onChange={handleRowSelectionChange} />*/}
        {/*  </Form.Item>*/}
        {/*</Form>*/}
        {!source ? <DropdownAddButton setIsModalOpen={setIsModalOpen} setCurrentRecord={setCurrentRecord}
                           setIsCopyModalOpen={setIsCopyModalOpen}/> :
          <div style={{marginBottom: 16, fontWeight: 700}}>
          显示全部：<Switch defaultChecked={showAll} onChange={onChange}/>
          </div>
        }
        <DndContext modifiers={[restrictToVerticalAxis]} onDragEnd={onDragEnd}>
          <SortableContext items={expandedRowKeys} strategy={verticalListSortingStrategy}>
            <Table
              // {...tableProps}
              rowKey="key"
              scroll={{y: 'auto'}}
              components={{body: {row: Row}}}
              //@ts-ignore
              columns={columns}
              dataSource={dataSource}
              pagination={false}
              defaultExpandAllRows
              expandedRowKeys={expandedRowKeys}
              onExpand={onExpand}
              rowClassName={(record) =>
                //@ts-ignore
                rowSelectId.includes(record?.key) ? 'common-table-highlighted-row' : ''
              }
              onRow={(record) => ({
                onClick: () => handleRowClick(record)
              })}
              className="leftTreeTableStyle"
            />
          </SortableContext>
        </DndContext>
      </Spin>
    </div>
  );
};

export default forwardRef(TmplTreeLeft);


