export interface AiChatHistoryItem {
  role: 'user' | 'model';
  content: string;
}

export interface AiChatMessagePayload {
  message: string;
  history?: AiChatHistoryItem[];
  conversation_id?: string | null;
}

export interface AiChatResponseDto {
  reply: string;
  disclaimer?: string | null;
  is_emergency: boolean;
  suggested_followups: string[];
  conversation_id?: string | null;
  sources: string[];
}

export interface AiConversationSummaryDto {
  id: string;
  title: string;
  message_count: number;
  last_message?: string | null;
  updated_at?: string | null;
}

export interface AiMessageDto {
  id: string;
  role: 'user' | 'model' | string;
  content: string;
  disclaimer?: string | null;
  is_emergency?: boolean;
  sources?: string[];
  suggested_followups?: string[];
  timestamp?: string | null;
}

export interface AiConversationDetailDto {
  id: string;
  user_id?: number | null;
  title: string;
  messages: AiMessageDto[];
}
