export interface NotificationItemDto {
  id: string;
  title: string;
  message: string;
  time: string;
  isRead: boolean;
  iconType: string;
}

export interface NotificationListResponse {
  unreadCount: number;
  notifications: NotificationItemDto[];
}
