/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  资产查询相关接口
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-22 10:39:07
 */

import {Response} from "@/interface";
import {get, post, put} from "@/utils/request";

const baseUrl = '/htestconfig';

export const getTestAiAssistantBaseUrl = (env: string) => {
  if (env === 'dev') {
    return 'http://moka.dmz.dev.caijj.net/htestai/api/v1/chat/test/assistant/graph';
  } else if (env === 'sit') {
    return 'http://moka.dmz.sit.caijj.net/htestai/api/v1/chat/test/assistant/graph';
  } else if (env === 'prod') {
    return 'http://moka.dmz.prod.caijj.net/htestai/api/v1/chat/test/assistant/graph';
  } else {
    return 'http://localhost:8100/htestai/api/v1/chat/test/assistant/graph'
  }
}
/**
 * 资产管理-任务查询
 * @returns
 */
export const getChatHistoryList = (): Response<any> => get(`${baseUrl}/chat/conversation/session/current`);

export const chatUploadAttachment = (params: any): Response<any> => post(`${baseUrl}/chat/conversation/attachment/upload/batch`, params);


export const editMockInterface = (params: any): Response<any> => get(`${baseUrl}/chat/conversation/session/current`, params);

export const getListGenerateRuleList = (params: any): Response<any> => post(`${baseUrl}/chat/generate/rule/list`, params);

/**
 * 对话远程搜索列表
 * POST - /chat/conversation/message/list
 */
export const getConversationMessageList = (params: any): Response<any> => post(`${baseUrl}/chat/conversation/message/list`, params);

/**
 * 根据ID获取单条对话消息详
 */
export const getConversationMessageById = (id: string | number): Response<any> => get(`${baseUrl}/chat/conversation/message/assistant/${id}`);

export const delGenerateRuleById = (params: any): Response<any> => post(`${baseUrl}/chat/generate/rule/delete/${params?.id}`);

export const updateGenerateRuleById = (params: any): Response<any> => put(`${baseUrl}/chat/generate/rule/update/${params?.id}`, params);

export const acceptGenerateRuleById = (params: any): Response<any> => get(`${baseUrl}/chat/generate/rule/accept/${params?.id}`);

export const resetChatConversation = (params: any): Response<any> => post(`${baseUrl}/chat/conversation/session/reset`, params);

export const updateChatConversation = (params: any): Response<any> => post(`${baseUrl}/chat/conversation/session/update`, params);

export const extractAndSaveRulesToJson = (messageKey: any): Response<any> => get(`${baseUrl}/chat/generate/rule/${messageKey}/rules`);
