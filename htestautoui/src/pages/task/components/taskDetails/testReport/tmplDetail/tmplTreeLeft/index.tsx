/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板模块-模板内容-树表格
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 12:39:07
 */

import './index.less';
import {Spin, Table, Tag} from 'antd';
import type {TableColumnsType} from 'antd';
import React, {forwardRef, useEffect, useImperativeHandle, useState, useMemo} from 'react';
import {DndContext} from '@dnd-kit/core';
import {restrictToVerticalAxis} from '@dnd-kit/modifiers';
import {CSS} from '@dnd-kit/utilities';
import {arrayMove, SortableContext, useSortable, verticalListSortingStrategy} from '@dnd-kit/sortable';
import {
  buildTmplParam,
  collectItems,
  replaceStepFieldValue,
} from "@/pages/template/utils";
import {DataType} from "@/pages/case/type";
import {RowContextProps} from "@/pages/template/type";
import type {TableProps} from 'antd';
import BeyondOmission from '@/pages/task/components/beyond-omission';
import {
  getCaseDataTmplAllSection,
  sortSectionAndStep
} from "@/service/template";
import {getReportCaseDataTmplAllSection, getReportTmplAllSection} from "@/service";
import {RUN_STATUS_LEFT_TREE_ICON} from "@/pages/task/constant";
import {TMPL_ASSERT_TYPE_OBJ} from "@/pages/template/constant";


interface RowProps extends React.HTMLAttributes<HTMLTableRowElement> {
  'data-row-key': string;
}

const RowContext = React.createContext<RowContextProps>({});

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
    source
  } = props;
  const [treeLoading, setTreeLoading] = useState(false);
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
    console.log('templateId', templateId)
    if (templateId) {
      setTreeLoading(true);
      const buildParam = {
        ...templateId,
        flag: showAll === true ? 0 : 1 // 1为显示已启用的
      }
      try {
        const {data, code} = source === 'case' ? await getReportCaseDataTmplAllSection(buildParam) : await getReportTmplAllSection(buildParam);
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
      title: '执行结果', dataIndex: 'runStatus', width: '15%', render: (text: any, record: any) => {
        return (text >= 0 ? RUN_STATUS_LEFT_TREE_ICON[text] : '')
      }
    }
  ];

  const commonCol: TableColumnsType<DataType> = [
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
    }
  ];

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
      <Spin spinning={treeLoading}>
        {/*{!source ? '' :*/}
        {/*  <div style={{marginBottom: 16, fontWeight: 700}}>*/}
        {/*  显示全部：<Switch defaultChecked={showAll} onChange={onChange}/>*/}
        {/*  </div>*/}
        {/*}*/}
        <DndContext modifiers={[restrictToVerticalAxis]} >
          <SortableContext items={expandedRowKeys} strategy={verticalListSortingStrategy}>
            <Table
              // {...tableProps}
              rowKey="key"
              scroll={{y: 'auto'}}
              components={{body: {row: Row}}}
              //@ts-ignore
              columns={source === 'case' ? columns : commonCol}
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


