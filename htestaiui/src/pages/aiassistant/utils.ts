import { v4 as uuidv4 } from 'uuid';

// 复制相关工具
import {message} from "antd";

export const getTextFromItem = (item: any): string => {
  if (typeof item?.plainText === 'string') return item.plainText;
  if (typeof item?.content === 'string') return item.content;
  if (typeof item?.text === 'string') return item.text;
  if (typeof item?.message === 'string') return item.message;
  if (typeof item?.content?.text === 'string') return item.content.text;
  return '';
};

export const copyToClipboard = async (text: string) => {
  if (!text) {
    message.warning('无可复制内容');
    return;
  }
  try {
    await navigator.clipboard.writeText(text);
    message.success('已复制');
  } catch {
    try {
      const textarea = document.createElement('textarea');
      textarea.value = text;
      textarea.style.position = 'fixed';
      textarea.style.opacity = '0';
      document.body.appendChild(textarea);
      textarea.select();
      document.execCommand('copy');
      document.body.removeChild(textarea);
      message.success('已复制');
    } catch {
      message.error('复制失败');
    }
  }
};


export const generateSecureId = () => {
  // 生成8字节随机数（16进制表示）
  const uuid = uuidv4(); // 生成标准 UUID
  const timestamp = Date.now().toString(36); // 转为36进制时间戳
  return `${uuid}-${timestamp}`; // 组合增强唯一性
}



export const getLocalHeaders = (env: string, init: any) => {
  if (env === 'local') {
    return {
      ...init?.headers,
      'Content-Type': 'application/json',
    };
  } else {
    return {
      ...init?.headers,
      'X-TOKEN': localStorage.getItem('X-TOKEN') || '',
      'Content-Type': 'application/json',
    };
  }
}
