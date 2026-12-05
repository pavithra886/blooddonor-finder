import { apiClient, unwrapApiResponse } from './client';
import type { ApiResponse } from '../types/api';
import type {
  AiChatMessagePayload,
  AiChatResponseDto,
  AiConversationDetailDto,
  AiConversationSummaryDto,
} from '../types/ai';

export const aiService = {
  async chat(payload: AiChatMessagePayload): Promise<AiChatResponseDto> {
    const res = await apiClient.post<ApiResponse<AiChatResponseDto>>('/ai/chat', payload, {
      timeout: 35000,
    });
    return unwrapApiResponse(res);
  },

  async listConversations(): Promise<AiConversationSummaryDto[]> {
    const res = await apiClient.get<ApiResponse<AiConversationSummaryDto[]>>('/ai/conversations');
    return unwrapApiResponse(res);
  },

  async getConversation(id: string): Promise<AiConversationDetailDto> {
    const res = await apiClient.get<ApiResponse<AiConversationDetailDto>>(
      `/ai/conversations/${encodeURIComponent(id)}`
    );
    return unwrapApiResponse(res);
  },

  async deleteConversation(id: string): Promise<void> {
    const res = await apiClient.delete<ApiResponse<unknown>>(
      `/ai/conversations/${encodeURIComponent(id)}`
    );
    unwrapApiResponse(res);
  },

  async clearConversation(id: string): Promise<void> {
    const res = await apiClient.post<ApiResponse<unknown>>(
      `/ai/conversations/${encodeURIComponent(id)}/clear`
    );
    unwrapApiResponse(res);
  },

  async regenerate(conversation_id: string): Promise<AiChatResponseDto> {
    const res = await apiClient.post<ApiResponse<AiChatResponseDto>>(
      '/ai/regenerate',
      { conversation_id },
      { timeout: 35000 }
    );
    return unwrapApiResponse(res);
  },
};
