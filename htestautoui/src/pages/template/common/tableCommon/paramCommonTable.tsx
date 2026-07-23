/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板模块-模板内容-步骤详情-参数列表
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 12:39:07
 */
import React, {useState} from 'react';
import {Form, Input, message, Typography, Select, Table, Popconfirm} from 'antd';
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

const ParamCommonTable = (props: any) => {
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
    ]
    if (readOnly === 'true') {
      return basic;
    } else {
      return [
        ...basic,
        {
          title: '操作',
          dataIndex: 'operation',
          render: (_: any, record: Item) => {
            const editable = isEditing(record);
            return editable ? (
              <span>
            <Typography.Link onClick={() => save(record?.stepFieldId)} style={{marginInlineEnd: 8}}>
              保存
            </Typography.Link>
            <Popconfirm title="确定取消保存吗?" onConfirm={cancel}>
              <a>取消</a>
            </Popconfirm>
          </span>
            ) : (
              <Typography.Link disabled={editingKey !== ''} onClick={() => edit(record)}>
                编辑
              </Typography.Link>
            );
          },
        },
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
        rowKey={(record) => record?.stepFieldId}
        className="paramListTableStyle"
      />
    </Form>
  );
};

export default ParamCommonTable;
