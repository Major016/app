const axios = require('axios');

class AnythingLLMClient {
  constructor(config) {
    this.baseURL = config.baseURL || 'http://localhost:3001';
    this.apiToken = config.apiToken;
    this.workspaceId = config.workspaceId;
    this.threadId = config.threadId;
    this.userId = config.userId || 1;

    // 创建 axios 实例
    this.axiosInstance = axios.create({
      baseURL: this.baseURL,
      headers: {
        'accept': 'application/json',
        'Authorization': `Bearer ${this.apiToken}`,
        'Content-Type': 'application/json'
      }
    });
  }

  async chat(message) {
    try {
      const url = `/api/v1/workspace/${this.workspaceId}/thread/${this.threadId}/chat`;
      const response = await this.axiosInstance.post(url, {
        message: message,
        mode: 'chat',
        userId: this.userId
      });

      return response.data;
    } catch (error) {
      console.error('请求错误:', error.message);
    }
  }
}

async function main() {
  try {
    // 初始化 AnythingLLM 客户端
    const client = new AnythingLLMClient({
      baseURL: 'http://127.0.0.1:3001',
      apiToken: 'V06FH9A-5K6MYZR-Q0JT7EZ-NGWQJJT',
      workspaceId: 'prd',
      threadId: '2cba746c-0c27-4189-8cab-371b6eae0e70',
      userId: 1
    });

    // 发送消息
    console.log('发送问题中...');
    const response = await client.chat('iPhone 15 Pro都有哪几种规格，价格分别是多少？');

    console.log('\n回答:');
    console.log(JSON.stringify(response, null, 2));

  } catch (error) {
    console.error('发生错误:', error.message);
  }
}

// 运行示例
main();
