import React from "react";
import {Input} from 'antd'


const BasicInput = ({basicInput, setBasicInput}: any) => {

  const onChange = (e: React.ChangeEvent<HTMLTextAreaElement>) => {
    console.log('Change:', e.target.value);
    setBasicInput(e?.target?.value)
  };

  return (
    <div style={{height: '100%' }}>
      <Input.TextArea
        rows={4}
        placeholder="请输入常值"
        autoSize={{minRows: 18.5}}
        onChange={onChange}
        value={basicInput}
      />
    </div>
  )
}

export default BasicInput;
