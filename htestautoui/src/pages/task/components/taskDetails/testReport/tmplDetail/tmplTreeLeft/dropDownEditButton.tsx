
import {Space, Popconfirm, Dropdown, message as Message} from 'antd';
import type {MenuProps} from 'antd';
import React from 'react';
import {BarsOutlined} from '@ant-design/icons';
import {deletedSectionDataById} from "@/service/template";
const DropDownEditButton = (props: any) => {
  const {setTreeLoading, rowRecord, onClick, getTabData} = props;
  const handleDelete = async () => {
    if (rowRecord?.id) {
      setTreeLoading(true);
      try {
        const {message, code} = await deletedSectionDataById({sectionId: rowRecord?.id});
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

  const items: MenuProps['items'] = [
    {
      label: '添加步骤',
      key: '3',
    },
    {
      type: 'divider',
    },
    {
      label: <Popconfirm placement="top" title="不支持恢复！确认要删除片段吗?" onConfirm={() => handleDelete()}>
        删除片段
      </Popconfirm>,
      key: '4',
    }
  ];

  return (
    <>
      <Dropdown menu={{items, onClick}} trigger={['click']}>
        <a onClick={(e) => e.preventDefault()}>
          <Space>
            <BarsOutlined rev={undefined}/>
          </Space>
        </a>
      </Dropdown>
    </>
  )

}

export default DropDownEditButton;
