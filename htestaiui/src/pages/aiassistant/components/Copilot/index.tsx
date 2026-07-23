import {CloudUploadOutlined, CopyOutlined, DislikeFilled,
  LikeFilled, PaperClipOutlined, SearchOutlined,
  UserOutlined,
} from '@ant-design/icons';
import {
  Attachments,
  type AttachmentsProps,
  Bubble,
  Prompts,
  Sender,
  Suggestion,
  Welcome,
  XRequest,
  useXAgent,
  useXChat,
} from '@ant-design/x';
import type { Conversation } from '@ant-design/x/es/conversations';
import {Button, GetProp, GetRef, message, Space, Spin, Typography, Form, Select, Flex, Divider, Switch} from 'antd';
import markdownit from 'markdown-it';
import React, { useEffect, useRef, useState, forwardRef, useImperativeHandle } from 'react';
import '../index.less';
import {
  AGENT_PLACEHOLDER,
  ERRORTEXT,
  MOCK_QUESTIONS,
  MOCK_SESSION_LIST,
  MOCK_SUGGESTIONS
} from "@/pages/aiassistant/constant";
import {
  chatUploadAttachment, extractAndSaveRulesToJson,
  getChatHistoryList,
  getTestAiAssistantBaseUrl,
  resetChatConversation, updateChatConversation
} from "@/service/aiassistant";
import { BubbleDataType, CopilotProps } from '@/pages/aiassistant/type';
// @ts-ignore
import aiImage from '@/assets/ai.png';
import {copyToClipboard, generateSecureId, getLocalHeaders, getTextFromItem} from "@/pages/aiassistant/utils";

// 初始化 markdown-it
const md = markdownit({ html: true, breaks: true });

// Markdown 渲染函数
const renderMarkdown = (content: string) => {
  return (
    <Typography>
      {/* biome-ignore lint/security/noDangerouslySetInnerHtml: used for markdown rendering */}
      <div dangerouslySetInnerHTML={{ __html: md.render(content) }} />
    </Typography>
  );
};

const Copilot = forwardRef((props: CopilotProps, ref: any) => {
  const { copilotOpen, setCopilotOpen, onSearchClick } = props;
  const attachmentsRef = useRef<GetRef<typeof Attachments>>(null);
  const abortController = useRef<AbortController>(null);
  const CustomIcon = () => <img src={aiImage} alt="custom" style={{ width: 35, height: 35 }} />;
  const [moduleValue, setModuleValue] = useState<string>('');
  const [moduleOptions, setModuleOptions] = useState<any[]>([]);
  const [chatTypeValue, setChatTypeValue] = useState<string>('');
  const [chatTypeOptions, setChatTypeOptions] = useState<any[]>([]);
  const [userName, setUserName] = useState<string>('');
  const [userId, setUserId] = useState<string>('');
  const [currenEnv, setCurrenEnv] = useState<string>('local');
  const [curSessionId, setCurSessionId] = useState<string>('');
  // ==================== State ====================


  const [sessionList, setSessionList] = useState<Conversation[]>(MOCK_SESSION_LIST);

  const [curSession, setCurSession] = useState(sessionList[0].key);
  const [messageHistory, setMessageHistory] = useState<Record<string, any>>({});

  const [attachmentsOpen, setAttachmentsOpen] = useState(false);
  const [files, setFiles] = useState<GetProp<AttachmentsProps, 'items'>>([]);
  const [attachmentIds, setAttachments] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [inputValue, setInputValue] = useState('');
  const uploadDebounceRef = useRef<any>(null);

  /**
   * 🔔 Please replace the BASE_URL, PATH, MODEL, API_KEY with your own values.
   */

    // ==================== Runtime ====================

  // 创建自定义的请求函数，添加token到请求头
  const customRequest = XRequest({
    baseURL: getTestAiAssistantBaseUrl(currenEnv),
    fetch: async (input: RequestInfo | URL, init?: RequestInit) => {
      // 添加token到请求头
      const headers = getLocalHeaders(currenEnv, init);
      return fetch(input, {
        ...init,
        headers,
      });
    },
  });

  // 使用useXAgent，但自定义请求函数
  const [agent] = useXAgent<BubbleDataType>({
    baseURL: getTestAiAssistantBaseUrl(currenEnv),
    request: (params: any, callbacks: any) => {
      return customRequest.create(params, callbacks);
    },
  });
  let messageKey = '';
  const { messages, onRequest, setMessages } = useXChat({
    agent,
    requestFallback: (_, { error }) => {
      if (error.name === 'AbortError') {
        return {
          content: 'Request is aborted',
          role: 'assistant',
        };
      }
      return {
        content: 'Request failed, please try again!',
        role: 'assistant',
      };
    },
    transformMessage: (info) => {
      const { originMessage, chunk } = info || {};
      let currentContent = '';
      let currentThink = '';
      try {
        if (chunk?.data && !chunk?.data.includes('DONE')) {
          const message = JSON.parse(chunk?.data);
          currentThink = message?.choices?.[0]?.delta?.reasoning_content || '';
          currentContent = message?.choices?.[0]?.delta?.content || '';
          messageKey = message?.choices?.[0]?.delta?.messageKey || '';
        } else if (chunk?.data && chunk?.data.includes('DONE')) {
          const message = JSON.parse(chunk?.data);
          messageKey = message?.messageKey || '';
        }
      } catch (error) {
        console.error(error);
      }

      let content = '';

      if (!originMessage?.content && currentThink) {
        content = `<think>${currentThink}`;
      } else if (
        originMessage?.content?.includes('<think>') &&
        !originMessage?.content.includes('</think>') &&
        currentContent
      ) {
        content = `${originMessage?.content}</think>${currentContent}`;
      } else {
        content = `${originMessage?.content || ''}${currentThink}${currentContent}`;
      }
      return {
        content: content,
        messageKey: messageKey,
        role: 'assistant',
      };
    },
    resolveAbortController: (controller) => {
      // @ts-ignore
      abortController.current = controller;
    },
  });

  // ==================== Event ====================
  const handleUserSubmit = async (val: string) => {
    onRequest({
      stream: true,
      message: {content: val, role: 'user'},
      userId: userId,
      userName: userName,
      model: moduleValue,
      attachmentIds: attachmentIds,
      chatType: chatTypeValue,
      curSessionId: curSessionId,
      currenEnv: currenEnv,
      messageKey: generateSecureId()
    });
    // session title mock
    if (sessionList.find((i) => i.key === curSession)?.label === 'New session') {
      setSessionList(
        sessionList.map((i) => (i.key !== curSession ? i : {...i, label: val?.slice(0, 20)})),
      );
    }
  };

  const onPasteFile = (_: File, files: FileList) => {
    for (const file of files) {
      attachmentsRef.current?.upload(file);
    }
    setAttachmentsOpen(true);
  };

  const onModuleValueChange = async (value: any) => {
    setModuleValue(value);
    const buildParams = {
      userName: userName,
      modelName: value,
      chatType: chatTypeValue
    }
    try {
      const res = await resetChatConversation(buildParams);
      if (Number(res?.status) === 200 || Number(res?.code) === 200) {
        // 重置成功后清空消息记录
        setMessages([]);
        setMessageHistory({});
        if (res?.data?.id) {
          setCurSessionId(res.data.id);
        }
        message.success('模型已重置');
      } else {
        message.error(res?.message || ERRORTEXT);
      }
    } catch (error) {
      message.error('重置会话失败，请检查网络连接');
    }
  };

  const onChatTypeValueChange = async (value: any) => {
    setChatTypeValue(value);
    const buildParams = {
      userName: userName,
      chatType: value
    }
    try {
      const res = await updateChatConversation(buildParams);
      if (Number(res?.status) === 200 || Number(res?.code) === 200) {
        message.success('操作成功');
      } else {
        message.error(res?.message || ERRORTEXT);
      }
    } catch (error) {
      message.error('切换类型失败，请检查网络连接');
    }
  };

  // 暴露给父组件的方法
  useImperativeHandle(ref, () => ({
    resetSession: () => onModuleValueChange(moduleValue),
    setModelAndReset: (modelName: string) => onModuleValueChange(modelName),
  }));

  // 按钮类型定义
  type ButtonType = 'copy' | 'like' | 'dislike' | 'search';

  // 解析气泡信息
  const parseBubbleInfo = (bubbleInfo: any) => {
    if (!bubbleInfo?.key) {
      throw new Error('无效的气泡信息');
    }

    const keyParts = bubbleInfo.key.split('_');
    if (keyParts.length < 2) {
      throw new Error('无效的消息键格式');
    }

    return {
      messageKey: keyParts[0],
      role: keyParts[1]
    };
  };

  // 查找消息
  const findMessage = (messageKey: string, role: string) => {
    return messages.find(item =>
      (item?.message as any)?.messageKey === messageKey &&
      item?.message?.role === role
    );
  };

  // 处理复制操作
  const handleCopyAction = (messageKey: string, role: string) => {
    try {
      const messageToCopy = findMessage(messageKey, role);
      if (!messageToCopy) {
        message.warning('未找到要复制的内容');
        return;
      }

      const textToCopy = getTextFromItem(messageToCopy.message);
      if (!textToCopy.trim()) {
        message.warning('内容为空，无法复制');
        return;
      }

      copyToClipboard(textToCopy);
    } catch (error) {
      console.error('复制操作失败:', error);
      message.error('复制失败，请重试');
    }
  };

  // 处理点赞操作
  const handleLikeAction = () => {
    message.success('已点赞');
    // TODO: 这里可以添加实际的点赞API调用
  };

  // 处理点踩操作
  const handleDislikeAction = () => {
    message.success('已点踩');
    // TODO: 这里可以添加实际的点踩API调用
  };

  // 处理搜索操作
  const handleSearchAction = async (messageKey: any) => {
    if (!onSearchClick) {
      message.info('搜索功能开发中...');
      return;
    }

    if (!messageKey) {
      message.warning('无法获取搜索信息');
      return;
    }

    try {
      // 生成规则
      try {
        const res = await extractAndSaveRulesToJson(messageKey);
        if (Number(res?.status) === 200 || Number(res?.code) === 200) {
          // 传递完整的 bubbleKey，让父组件处理解析
          onSearchClick(messageKey);
        } else {
          message.error(res?.message || ERRORTEXT);
        }
      } catch (error) {
        message.error('切换类型失败，请检查网络连接');
      }
    } catch (error) {
      console.error('搜索操作失败:', error);
      message.error('搜索失败，请重试');
    }
  };

  // 按钮操作映射
  const buttonHandlers: Record<ButtonType, (messageKey?: string, role?: string, bubbleInfo?: any) => void> = {
    copy: (messageKey, role) => handleCopyAction(messageKey!, role!),
    like: () => handleLikeAction(),
    dislike: () => handleDislikeAction(),
    search: (messageKey, __, bubbleInfo) => handleSearchAction(messageKey!)
  };

  // 主要的按钮点击处理函数
  const onFooterButtonClick = (params: any, bubbleInfo: any) => {
    try {
      // 参数验证
      if (!params?.type) {
        console.warn('按钮类型未定义');
        return;
      }

      const buttonType = params.type as ButtonType;
      if (!buttonHandlers[buttonType]) {
        console.warn(`未知的按钮类型: ${buttonType}`);
        message.warning('操作暂不支持');
        return;
      }

      // 解析气泡信息
      const { messageKey, role } = parseBubbleInfo(bubbleInfo);

      // 执行对应的处理函数
      buttonHandlers[buttonType](messageKey, role, bubbleInfo);

    } catch (error) {
      console.error('按钮点击处理失败:', error);
      message.error('操作失败，请重试');
    }
  };

  const handleUpload = async (fileList: any) => {
    if (uploading) {
      return;
    }
    // 参数验证
    if (!fileList || fileList.length === 0) {
      setFiles([])
      setAttachments([]);
      return;
    }

    // 图片类型
    const allowedTypes = ['.png', '.jpg', '.jpeg']
    const maxFileSize = 10 * 1024 * 1024; // 10MB

    for (const fileObj of fileList) {
      const file = fileObj.originFileObj;

      // 检查文件大小
      if (file.size > maxFileSize) {
        message.error(`文件 ${file.name} 超过最大大小限制 (10MB)`);
        return;
      }

      // 检查文件类型
      const fileExtension = file.name.toLowerCase().substring(file.name.lastIndexOf('.'));
      if (!allowedTypes.includes(fileExtension)) {
        message.error(`不支持的文件类型: ${file.name}，支持的类型: ${allowedTypes.join(', ')}`);
        return;
      }
    }

    // 显示上传进度
    const loadingKey = 'uploadLoading';
    message.loading({ content: '正在上传文件...', key: loadingKey });
    setUploading(true);

    try {
      const formData = new FormData();

      // 添加文件
      fileList.forEach((fileObj: any) => {
        formData.append('file', fileObj.originFileObj);
      });

      const resp = await chatUploadAttachment(formData);

      if (resp.code === 200) {
        message.info({content: `操作成功`, key: loadingKey})
        setFiles(fileList);
        setAttachments(resp?.data?.map((item: any)=> {return item?.id}))
      } else {
        message.error({ content: `上传失败: ${resp.status}`, key: loadingKey });
      }
    } catch (error) {
      message.error({ content: '上传异常，请检查网络连接', key: loadingKey });
    } finally {
      setUploading(false);
    }
  };

  // ==================== Nodes ====================
  const chatList = (
    <div className="chatList">
      {messages?.length ? (
        /** 消息列表 */
        <Bubble.List
          className="chatList"
          items={messages?.map((i: any, index: any) => {
            // 过滤掉 messageKey 属性，避免传递给 DOM
            const { messageKey, ...messageProps } = i.message;
            return {
              ...messageProps,
              avatar: i.message.role === 'assistant' ? { icon: <CustomIcon /> } : { icon: <UserOutlined /> , className: 'userAvatar'},
              content: i.message.role === 'assistant' ? renderMarkdown(i.message.content) : i.message.content,
              classNames: {
                content: i.status === 'loading' ? 'loadingMessage' : '',
              },
              key: i?.message?.messageKey + '_' + i.message?.role || i?.id || `message-${index}`,
              typing: i.status === 'loading' ? { step: 5, interval: 20, suffix: <>💗</> } : false,
            };
          })}
          roles={{
            assistant: {
              placement: 'start',
              footer: (content: any, info: any) => (
                <div className="chatListFooter">
                  <Button
                    type="text"
                    size="small"
                    icon={<CopyOutlined />}
                    onClick={() => onFooterButtonClick({ type: 'copy' }, { ...content, ...info })}
                  />
                  <Button
                    type="text"
                    size="small"
                    icon={<LikeFilled />}
                    onClick={() => onFooterButtonClick({ type: 'like' }, { ...content, ...info })}
                  />
                  <Button
                    type="text"
                    size="small"
                    icon={<DislikeFilled />}
                    onClick={() => onFooterButtonClick({ type: 'dislike' }, { ...content, ...info })}
                  />
                  <Button
                    type="text"
                    size="small"
                    icon={<SearchOutlined />}
                    onClick={() => onFooterButtonClick({ type: 'search' }, { ...content, ...info })}
                  />
                </div>
              ),
              loadingRender: () => (
                <Space>
                  <Spin size="small" />
                  {AGENT_PLACEHOLDER}
                </Space>
              ),
            },
            user: { placement: 'end' },
          }}
        />
      ) : (
        /** 没有消息时的 welcome */
        <>
          <Welcome
            variant="borderless"
            title="👋 你好，欢迎使用 数禾智能测试助手（Test AI Assistant）！"
            description="数禾用例智能生成助手是一个集 自然语言理解 + 大模型推理 于一体的智能工具，旨在帮助测试人员更高效的处理日常工作。"
            className="chatWelcome"
          />

          <Prompts
            vertical
            title="我可以提供帮助："
            items={MOCK_QUESTIONS.map((i) => ({ key: i, description: i }))}
            onItemClick={(info) => handleUserSubmit(info?.data?.description as string)}
            className="promptsContainer"
          />
        </>
      )}
    </div>
  );
  const sendHeader = (
    <Sender.Header
      title="上传文件"
      className="sendHeaderContent"
      open={attachmentsOpen}
      onOpenChange={setAttachmentsOpen}
      forceRender
    >
      <Attachments
        ref={attachmentsRef}
        beforeUpload={() => false}
        items={files}
        onChange={({ fileList }) => {
          if (uploadDebounceRef.current) {
            clearTimeout(uploadDebounceRef.current);
          }
          uploadDebounceRef.current = window.setTimeout(() => {
            handleUpload(fileList);
          }, 250);
        }}
        disabled={uploading}
        placeholder={(type) =>
          type === 'drop'
            ? { title: uploading ? '正在上传中...' : '拖拽文件到此处' }
            : {
              icon: uploading ? <Spin size="small" /> : <CloudUploadOutlined />,
              title: uploading ? '正在上传...' : '上传文件',
              description: uploading
                ? '请稍候，文件正在上传中'
                : '支持 .png, .jpg, .jpeg 格式，最大 10MB',
            }
        }
        accept=".png,.jpg,.jpeg"
        maxCount={5}
        multiple
      />
    </Sender.Header>
  );
  const chatSender = (
    <div className="chatSend">
      <div className="sendAction">
        <Flex justify="space-between" align="center">
          <Flex gap="small" align="center">
            <Divider type="vertical" />
            模型
            <Select
              size="small"
              value={moduleValue}
              onChange={onModuleValueChange}
              style={{ width: 220 }}
              options={moduleOptions}
            />
            <Divider type="vertical" />
            类型
            <Select
              size="small"
              value={chatTypeValue}
              onChange={onChatTypeValueChange}
              style={{ width: 120 }}
              options={chatTypeOptions}
            />
            <Divider type="vertical" />
          </Flex>
        </Flex>
      </div>

      {/** 输入框 */}
      <Suggestion items={MOCK_SUGGESTIONS} onSelect={(itemVal) => setInputValue(`[${itemVal}]:`)}>
        {({ onTrigger, onKeyDown }) => (
          <Sender
            loading={loading}
            value={inputValue}
            onChange={(v) => {
              //onTrigger(v === '/');
              setInputValue(v);
            }}
            onSubmit={() => {
              handleUserSubmit(inputValue);
              setInputValue('');
              setAttachments([]);
              setFiles([]);
            }}
            onCancel={() => {
              abortController.current?.abort();
              // message.warning("当前暂停功能暂未开放！")
            }}
            allowSpeech
            // placeholder="Ask or input / use skills"
            placeholder="请输入内容"
            onKeyDown={onKeyDown}
            header={sendHeader}
            prefix={
              <Button
                type="text"
                icon={<PaperClipOutlined className="paperClipIcon" />}
                onClick={() => setAttachmentsOpen(!attachmentsOpen)}
              />
            }
            onPasteFile={onPasteFile}
            actions={(_, info) => {
              const { SendButton, LoadingButton } = info.components;
              return (
                <div className="sendActions">
                  {loading ? <LoadingButton type="default" /> : <SendButton type="primary" />}
                </div>
              );
            }}
          />
        )}
      </Suggestion>
    </div>
  );

  const getMessageHistory = async () => {
    setLoading(true);
    try {
      const res = await getChatHistoryList();
      if (Number(res.status) === 200) {
        setMessages(res?.data?.messages || [])
        setChatTypeOptions(res?.data?.chatTypeOptions || [])
        setModuleOptions(res?.data?.modelOptions || [])
        setChatTypeValue(res?.data?.chatType)
        setModuleValue(res?.data?.modelName)
        setUserId(res?.data?.userId)
        setUserName(res?.data?.userName)
        setCurrenEnv(res?.data?.env)
        setCurSessionId(res?.data?.id)
      } else {
        message.error(res?.message || ERRORTEXT);
      }
    } catch (error) {
      setLoading(false);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    // history mock
    if (messages?.length) {
      setMessageHistory((prev) => ({
        ...prev,
        [curSession]: messages,
      }));
    }
  }, [messages]);

  useEffect(() => {
    getMessageHistory();
  }, []);

  useEffect(() => {
    if (agent.isRequesting()) {
      setLoading(true);
    } else {
      setLoading(false);
    }
  }, [agent.isRequesting()]);

  return (
    <div className={`copilotChat ${copilotOpen ? 'copilotOpen' : 'copilotClosed'}`}>
      {/** 对话区 - 消息列表 */}
      {chatList}

      {/** 对话区 - 输入框 */}
      {chatSender}
    </div>
  );
})

const CopilotIndex = forwardRef((props: any, ref: any) => {
  const { onSearchClick } = props;
  // ==================== State =================
  const [copilotOpen, setCopilotOpen] = useState(true);

  // ==================== Render =================
  return (
    <div className="copilotWrapper">
      {/** 右侧对话区 */}
      <Copilot
        ref={ref}
        copilotOpen={copilotOpen}
        setCopilotOpen={setCopilotOpen}
        onSearchClick={onSearchClick}
      />
    </div>
  );
});

export default CopilotIndex;
