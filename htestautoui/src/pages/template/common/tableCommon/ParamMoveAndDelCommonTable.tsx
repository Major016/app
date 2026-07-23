/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板模块-模板内容-步骤详情-参数列表
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 12:39:07
 */
import {Form, Input, message, Typography, Select, Table, Popconfirm, Button} from 'antd';
import {CONF_ENTRY_PARAMETERIZED_TYPE_OBJ} from "@/pages/config/constant";
import {updateStepFieldValue} from "@/service/template";
import React, { useContext, useMemo, useState } from 'react';
import { HolderOutlined } from '@ant-design/icons';
import type { DragEndEvent } from '@dnd-kit/core';
import { DndContext } from '@dnd-kit/core';
import type { SyntheticListenerMap } from '@dnd-kit/core/dist/hooks/utilities';
import { restrictToVerticalAxis } from '@dnd-kit/modifiers';
import {
  arrayMove,
  SortableContext,
  useSortable,
  verticalListSortingStrategy,
} from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';
import type { TableColumnsType } from 'antd';
import BeyondOmission from "@/pages/task/components/beyond-omission";

interface Item {
  key: string;
  name: string;
  age: number;
  address: string;
  stepFieldId: string;
}

interface EditableCellProps extends React.HTMLAttributes<HTMLElement> {
  editing: boolean;
  dataIndex: string;
  title: any;
  inputType: 'number' | 'text' | 'select';
  record: Item;
  index: number;
}

const EditableCell: React.FC<React.PropsWithChildren<EditableCellProps>> = ({
                                                                              editing,
                                                                              dataIndex,
                                                                              title,
                                                                              inputType,
                                                                              record,
                                                                              index,
                                                                              children,
                                                                              ...restProps
                                                                            }) => {
  let inputNode = null;

  if (inputType === 'select') {
    inputNode = <Select>
      <Select.Option value={0}>否</Select.Option>
      <Select.Option value={1}>是</Select.Option>
    </Select>
  } else if (inputType === 'text') {
    inputNode = <Input/>
  }

  return (
    <td {...restProps}>
      {editing ? (
        <Form.Item
          name={dataIndex}
          style={{margin: 0}}
          rules={[
            {
              required: true,
              message: `Please Input ${title}!`,
            },
          ]}
        >
          {inputNode}
        </Form.Item>
      ) : (
        children
      )}
    </td>
  );
};

interface DataType {
  key: string;
  name: string;
  age: number;
  address: string;
}

interface RowContextProps {
  setActivatorNodeRef?: (element: HTMLElement | null) => void;
  listeners?: SyntheticListenerMap;
}

const RowContext = React.createContext<RowContextProps>({});

const DragHandle: React.FC = () => {
  const { setActivatorNodeRef, listeners } = useContext(RowContext);
  return (
    <Button
      type="text"
      size="small"
      icon={<HolderOutlined rev={undefined} />}
      style={{ cursor: 'move' }}
      ref={setActivatorNodeRef}
      {...listeners}
    />
  );
};
interface RowProps extends React.HTMLAttributes<HTMLTableRowElement> {
  'data-row-key': string;
}

const Row: React.FC<RowProps> = (props) => {
  const {
    attributes,
    listeners,
    setNodeRef,
    setActivatorNodeRef,
    transform,
    transition,
    isDragging,
  } = useSortable({ id: props['data-row-key'] });

  const style: React.CSSProperties = {
    ...props.style,
    transform: CSS.Translate.toString(transform),
    transition,
    ...(isDragging ? { position: 'relative', zIndex: 9999 } : {}),
  };

  const contextValue = useMemo<RowContextProps>(
    () => ({ setActivatorNodeRef, listeners }),
    [setActivatorNodeRef, listeners],
  );

  return (
    <RowContext.Provider value={contextValue}>
      <tr {...props} ref={setNodeRef} style={style} {...attributes} />
    </RowContext.Provider>
  );
};

const ParamMoveAndDelCommonTable = (props: any) => {
  const {data, setData, readOnly,reloadTab} = props;
  const [form] = Form.useForm();
  const [editingKey, setEditingKey] = useState('');

  const isEditing = (record: Item) => record.stepFieldId === editingKey;
  const updateStepFieldById = async (item: any) => {
    if (item?.stepFieldId) {
      try {
        const {data, code} = await updateStepFieldValue({parameterized: item?.parameterized, value: item?.value, stepFieldId: item?.stepFieldId});
        if (Number(code) === 10000) {
          message.info("更新成功!")
        } else {
          message.error("更新失败!")
        }
      } catch (error) {
        message.error("更新失败!")
      }
    }
  };

  const edit = (record: any) => {
    form.setFieldsValue({name: '', age: '', address: '', ...record});
    setEditingKey(record?.stepFieldId);
  };
  const cancel = () => {
    setEditingKey('');
  };
  const save = async (key: React.Key) => {
    try {
      const row = (await form.validateFields()) as Item;
      const newData = [...data];
      const index = newData.findIndex((item) => key === item?.stepFieldId);
      if (index > -1) {
        const item = newData[index];
        newData.splice(index, 1, {
          ...item,
          ...row,
        });
        updateStepFieldById({...row, stepFieldId: item?.stepFieldId})
        setData(newData);
        setEditingKey('');
        reloadTab(newData.find(item => item?.stepFieldId === key))
      } else {
        newData.push(row);
        setData(newData);
        setEditingKey('');
      }
    } catch (errInfo) {
      console.log('Validate Failed:', errInfo);
    }
  };


  const getItems = (readOnly: string) => {
    const basic = [
      {
        title: '序号',
        dataIndex: 'index',
        key: 'index',
        width: '15%',
        render: (text: any, record: any, index: any) => index + 1,
      },
      {
        title: '参数名',
        dataIndex: 'name',
        width: '60%',
        key: 'name',
        render: (text: string, record: any) => text ? <BeyondOmission width='98%' >{text}</BeyondOmission> : '-',
      },
      // {
      //   title: '参数化',
      //   dataIndex: 'parameterized',
      //   key: 'parameterized',
      //   width: '15%',
      //   render: (text: any, record: any) => {
      //     return text >= 0 ? CONF_ENTRY_PARAMETERIZED_TYPE_OBJ[text] : '-'
      //   },
      //   editable: false,
      // },
      // {
      //   title: '参数化名称/默认值',
      //   dataIndex: 'value',
      //   key: 'value',
      //   width: '40%',
      //   render: (text: any, record: any) => {
      //     return text ? (record?.type === 1 ?
      //       <span style={{color: 'rgb(52 192 115)'}}>${record?.value}$</span> : text) : '-'
      //   },
      //   editable: false,
      // }
    ]
    if (readOnly === 'true') {
      return basic;
    } else {
      return [
        ...basic,
        { key: 'sort', align: 'center', width: 80, render: () => <DragHandle /> },
        // {
        //   title: '操作',
        //   dataIndex: 'operation',
        //   render: (_: any, record: Item) => {
        //     const editable = isEditing(record);
        //     return editable ? (
        //       <span>
        //     <Typography.Link onClick={() => save(record?.stepFieldId)} style={{marginInlineEnd: 8}}>
        //       保存
        //     </Typography.Link>
        //     <Popconfirm title="确定取消保存吗?" onConfirm={cancel}>
        //       <a>取消</a>
        //     </Popconfirm>
        //   </span>
        //     ) : (
        //       <Typography.Link disabled={editingKey !== ''} onClick={() => edit(record)}>
        //         编辑
        //       </Typography.Link>
        //     );
        //   },
        // },
      ]
    }
  }

  const getColumns = () => {
    const newColumns = getItems(readOnly);
    return newColumns.map((col: any) => {
      if (!col.editable) {
        return col;
      }
      return {
        ...col,
        onCell: (record: Item) => ({
          record,
          inputType: col.dataIndex === 'parameterized' ? 'select' : 'text',
          dataIndex: col.dataIndex,
          title: col.title,
          editing: isEditing(record),
        }),
      };
    })
  }

  const onDragEnd = ({ active, over }: DragEndEvent) => {
    if (active.id !== over?.id) {
      setData((prevState: any) => {
        const activeIndex = prevState.findIndex((record: any) => record.id === active?.id);
        const overIndex = prevState.findIndex((record: any) => record.id === over?.id);
        return arrayMove(prevState, activeIndex, overIndex);
      });
    }
  };

  return (
    <Form form={form} component={false}>
      {/*<Table*/}
      {/*  components={{*/}
      {/*    body: {*/}
      {/*      cell: EditableCell,*/}
      {/*    },*/}
      {/*  }}*/}
      {/*  // bordered*/}
      {/*  dataSource={data}*/}
      {/*  columns={getColumns()}*/}
      {/*  rowClassName="editable-row"*/}
      {/*  pagination={false}*/}
      {/*  rowKey={(record) => record?.id}*/}
      {/*  className="paramListTableStyle"*/}
      {/*/>*/}
      <DndContext modifiers={[restrictToVerticalAxis]} onDragEnd={onDragEnd}>
        <SortableContext items={data.map((i: any) => i.id)} strategy={verticalListSortingStrategy}>
          <Table<DataType>
            rowKey="id"
            components={{ body: { row: Row } }}
            columns={getColumns()}
            dataSource={data}
            pagination={false}
            rowClassName="editable-row"
            className="paramListTableStyle"
          />
        </SortableContext>
      </DndContext>
    </Form>
  );
};

export default ParamMoveAndDelCommonTable;
