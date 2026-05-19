interface NotificationItem {
  avatar: string;
  date: string;
  isRead?: boolean;
  message: string;
  title: string;
  senderName?: string;  // 发送者名称
}

export type { NotificationItem };
