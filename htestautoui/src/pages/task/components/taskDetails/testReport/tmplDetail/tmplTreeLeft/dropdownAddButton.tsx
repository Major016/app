
import {Space, Button, Dropdown} from 'antd';
import type {MenuProps} from 'antd';
import React from 'react';
import {DownOutlined} from '@ant-design/icons';
const DropdownAddButton = (props: any) => {
  const {setIsModalOpen, setCurrentRecord, setIsCopyModalOpen} = props;

  const items = [
    {label: '新增', key: '1'}, // 菜单项务必填写 key
    {label: '复制', key: '2'}
  ];

  const onClick: MenuProps['onClick'] = ({key}) => {
    if (key === '1') {
      setIsModalOpen(true)
      setCurrentRecord({})
    } else if (key === '2') {
      setIsCopyModalOpen(true)
    }
  };

  return (
    <>
      <Dropdown menu={{items, onClick}} placement="bottomLeft">
        <a onClick={e => e.preventDefault()}>
          <Button type="primary" style={{marginBottom: 16}}>
            <Space>
              添加
              <DownOutlined rev={undefined}/>
            </Space>
          </Button>
        </a>
      </Dropdown>
      </>
  )

}

export default DropdownAddButton;
