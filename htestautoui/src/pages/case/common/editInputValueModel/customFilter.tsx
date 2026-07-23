import {Table, Input, Select, message, Button} from 'antd';
import {SearchOutlined} from '@ant-design/icons';
import React from 'react';
import '../../index.less'

// 公共的自定义筛选器组件
export const CustomFilter = ({selectedKeys, clearFilters, children, dataIndex, close, onQuery, handleReset}: any) => (
  <div style={{padding: 8}}>
    {children}
    <div className="customFilterClassName">
      <Button onClick={() => clearFilters && handleReset(clearFilters, dataIndex, close)}
              size="small"
              type="link"
              style={{width: 50, marginRight: '3px'}}
              disabled={!selectedKeys}
      >
        Reset
      </Button>
      <Button
        onClick={() => onQuery(close)}
        style={{width: 50}}
        type="primary"
        size="small">
        OK
      </Button>
    </div>
  </div>
);

// 自定义搜索筛选器
export const SearchFilter = ({
                               selectedKeys,
                               clearFilters,
                               dataIndex,
                               placeholderTitle,
                               close,
                               onQuery,
                               changeInput,
                               handleReset
                             }: any) => (
  <CustomFilter selectedKeys={selectedKeys} clearFilters={clearFilters} title={placeholderTitle} dataIndex={dataIndex}
                close={close} onQuery={onQuery} changeInput={changeInput} handleReset={handleReset}>
    <Input
      placeholder={`查询 ${placeholderTitle}`}
      value={selectedKeys}
      onChange={(e) => changeInput(e, dataIndex)}
      onPressEnter={() => confirm()}
      style={{width: 188, marginBottom: 8, display: 'block'}}
    />
  </CustomFilter>
);

// 自定义下拉选择筛选器

export const SelectFilter = ({
                               setSelectedKeys,
                               selectedKeys,
                               confirm,
                               clearFilters,
                               options,
                               title,
                               dataIndex,
                               handleSearch,
                               handleReset
                             }: any) => (
  <CustomFilter setSelectedKeys={setSelectedKeys} selectedKeys={selectedKeys} confirm={confirm}
                clearFilters={clearFilters} dataIndex={dataIndex}
                handleSearch={handleSearch} handleReset={handleReset}>
    <Select
      allowClear
      style={{width: '100%', marginBottom: 8, display: 'block'}}
      placeholder={`查询${title}`}
      value={selectedKeys[0]}
      onChange={(value) => setSelectedKeys(value ? [value] : [])}
    >
      {options.map((option: any) => (
        <Select.Option key={option?.value} value={option?.value}>
          {option?.text}
        </Select.Option>
      ))}
    </Select>
  </CustomFilter>
);
