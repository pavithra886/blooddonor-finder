import { apiClient, unwrapApiResponse } from './client';
import type { ApiResponse } from '../types/api';
import type { NotificationListResponse } from '../types/notification';

export const notificationService = {
  async getNotifications(): Promise<NotificationListResponse> {
    const res = await apiClient.get<ApiResponse<NotificationListResponse>>('/notifications');
    return unwrapApiResponse(res);
  },

  async markRead(id: string): Promise<void> {
    const res = await apiClient.post<ApiResponse<unknown>>(
      `/notifications/${encodeURIComponent(id)}/read`
    );
    unwrapApiResponse(res);
  },

  async markAllRead(): Promise<void> {
    const res = await apiClient.post<ApiResponse<unknown>>('/notifications/read-all');
    unwrapApiResponse(res);
  },
};
