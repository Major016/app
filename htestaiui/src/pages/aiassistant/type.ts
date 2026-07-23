type BubbleDataType = {
  role: string;
  content: string;
};

// 聊天消息类型
interface ChatMessage {
  id: number;
  conversation_id: number;
  role: 'user' | 'assistant';
  content: string;
  token_count: number;
  is_del: number;
  created_by: string;
  updated_by: string;
  created_at: string;
  updated_at: string;
}

// 聊天会话类型
interface ChatConversation {
  id: number;
  user_id: string;
  user_name: string;
  model_name: string;
  is_del: number;
  created_by: string;
  updated_by: string;
  created_at: string;
  updated_at: string;
  message: ChatMessage[];
}

// 聊天历史响应类型
interface ChatHistoryResponse {
  id: number;
  user_id: string;
  user_name: string;
  model_name: string;
  is_del: number;
  created_by: string;
  updated_by: string;
  created_at: string;
  updated_at: string;
  message: ChatMessage[];
}

interface CopilotProps {
  copilotOpen: boolean;
  setCopilotOpen: (open: boolean) => void;
  onSearchClick?: (bubbleKey: string) => void;
}

export type { BubbleDataType, ChatMessage, ChatConversation, ChatHistoryResponse, CopilotProps };
