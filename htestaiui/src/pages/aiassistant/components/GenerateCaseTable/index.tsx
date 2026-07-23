import React, { useState } from 'react';
import { Upload, Button, Input, message } from 'antd';
import { UploadOutlined } from '@ant-design/icons';

const FileUpload: React.FC = () => {
  const [fileList, setFileList] = useState<any[]>([]);
  const [name, setName] = useState('');
  const [userId, setUserId] = useState('');

  const customRequest = async (options: any) => {
    const { file, onSuccess, onError } = options;
    // 这里不需要单独处理，统一在onChange里处理
  };

  const handleUpload = async () => {
    if (!userId) {
      message.warning('请填写用户ID');
      return;
    }
    if (fileList.length === 0) {
      message.warning('请先选择文件');
      return;
    }
    const formData = new FormData();
    fileList.forEach((fileObj) => {
      formData.append('file', fileObj.originFileObj);
    });
    formData.append('name', name);
    formData.append('user_id', userId);
    console.log(formData, 'formData')
    try {
      const resp = await fetch('/htestai/api/v1/upload/', {
        method: 'POST',
        body: formData,
      });
      if (resp.ok) {
        message.success('上传成功');
        setFileList([]);
      } else {
        message.error('上传失败');
      }
    } catch (e) {
      message.error('上传异常');
    }
  };

  return (
    <div style={{ margin: 40, maxWidth: 400 }}>
      <Input
        placeholder="文件名（可选，多个文件时建议留空）"
        value={name}
        onChange={e => setName(e.target.value)}
        style={{ marginBottom: 10 }}
      />
      <Input
        placeholder="用户ID"
        value={userId}
        onChange={e => setUserId(e.target.value)}
        style={{ marginBottom: 10 }}
      />
      <Upload
        multiple
        fileList={fileList}
        onChange={({ fileList }) => setFileList(fileList)}
        beforeUpload={() => false} // 阻止自动上传
      >
        <Button icon={<UploadOutlined />}>选择文件</Button>
      </Upload>
      <Button
        type="primary"
        onClick={handleUpload}
        style={{ marginTop: 10 }}
        disabled={fileList.length === 0}
      >
        上传
      </Button>
    </div>
  );
};

export default FileUpload;
