/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板模块-模板内容-步骤详情-参数列表
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 12:39:07
 */
import React, {useState} from 'react';
import {Form, Input, message, Select, Table} from 'antd';
import {CONF_ENTRY_PARAMETERIZED_TYPE_OBJ} from "@/pages/config/constant";
import {updateStepFieldValue} from "@/service/template";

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

const ReportParamCommonTable = (props: any) => {
  const {data, setData, readOnly,reloadTab} = props;
  const [form] = Form.useForm();
  const [editingKey, setEditingKey] = useState('');

  const isEditing = (record: Item) => record.stepFieldId === editingKey;

  const getItems = (readOnly: string) => {
    return [
      {
        title: '序号',
        dataIndex: 'index',
        key: 'index',
        width: '10%',
        render: (text: any, record: any, index: any) => index + 1,
      },
      {
        title: '参数名',
        dataIndex: 'name',
        width: '20%',
        key: 'name',
      },
      {
        title: '参数化',
        dataIndex: 'parameterized',
        key: 'parameterized',
        width: '10%',
        render: (text: any, record: any) => {
          return text >= 0 ? CONF_ENTRY_PARAMETERIZED_TYPE_OBJ[text] : '-'
        },
        editable: true,
      },
      {
        title: '参数化名称/默认值',
        dataIndex: 'value',
        key: 'value',
        width: '40%',
        render: (text: any, record: any) => {
          return text ? (record?.type === 1 ?
            <span style={{color: 'rgb(52 192 115)'}}>${record?.value}$</span> : text) : '-'
        },
        editable: true,
      }
    ];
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

  return (
    <Form form={form} component={false}>
      <Table
        components={{
          body: {
            cell: EditableCell,
          },
        }}
        // bordered
        dataSource={data}
        columns={getColumns()}
        rowClassName="editable-row"
        pagination={false}
        rowKey={(record) => record?.id}
        className="paramListTableStyle"
      />
    </Form>
  );
};

export default ReportParamCommonTable;
