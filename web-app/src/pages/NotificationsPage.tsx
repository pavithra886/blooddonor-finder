import { useCallback, useEffect, useState } from 'react';
import { Bell, CheckCheck, RefreshCw } from 'lucide-react';
import { notificationService } from '../api';
import { Button, Card, EmptyState, ErrorAlert, LoadingSpinner, useToast } from '../components/ui';
import { PageHeader } from '../components/ui/PageHeader';
import type { NotificationItemDto } from '../types';

export function NotificationsPage() {
  const { showToast } = useToast();
  const [notifications, setNotifications] = useState<NotificationItemDto[]>([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadNotifications = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await notificationService.getNotifications();
      setNotifications(res?.notifications || []);
      setUnreadCount(res?.unreadCount || 0);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load notifications.');
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadNotifications();
  }, [loadNotifications]);

  const handleMarkRead = async (id: string) => {
    try {
      await notificationService.markRead(id);
      await loadNotifications();
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to mark as read.', 'error');
    }
  };

  const handleMarkAllRead = async () => {
    try {
      await notificationService.markAllRead();
      showToast('All notifications marked as read.', 'success');
      await loadNotifications();
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to mark all as read.', 'error');
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Notifications"
        description={unreadCount > 0 ? `${unreadCount} unread notification(s)` : 'All caught up'}
        breadcrumbs={[{ label: 'Dashboard', to: '/' }, { label: 'Notifications' }]}
        actions={
          <>
            <Button variant="outline" size="sm" leftIcon={<RefreshCw className="w-4 h-4" />} onClick={() => void loadNotifications()}>
              Refresh
            </Button>
            {unreadCount > 0 && (
              <Button variant="secondary" size="sm" leftIcon={<CheckCheck className="w-4 h-4" />} onClick={() => void handleMarkAllRead()}>
                Mark All Read
              </Button>
            )}
          </>
        }
      />

      {isLoading ? (
        <LoadingSpinner label="Loading notifications..." fullHeight />
      ) : error ? (
        <ErrorAlert title="Notifications Unavailable" message={error} onRetry={() => void loadNotifications()} />
      ) : notifications.length === 0 ? (
        <EmptyState
          icon={<Bell className="w-6 h-6" />}
          title="No notifications"
          description="Nearby donor alerts and blood request updates will appear here."
        />
      ) : (
        <div className="space-y-3">
          {notifications.map((n) => (
            <Card
              key={n.id}
              className={`flex flex-col sm:flex-row sm:items-center justify-between gap-3 ${
                n.isRead ? 'opacity-80' : 'border-rose-200 bg-[#FFF8F9]'
              }`}
            >
              <div>
                <div className="flex items-center gap-2">
                  {!n.isRead && <span className="w-2 h-2 rounded-full bg-[#D32F2F]" />}
                  <h3 className="text-sm font-bold text-slate-900">{n.title}</h3>
                  <span className="text-[11px] text-slate-400">{n.time}</span>
                </div>
                <p className="mt-1 text-xs text-slate-600">{n.message}</p>
              </div>
              {!n.isRead && (
                <Button variant="outline" size="sm" onClick={() => void handleMarkRead(n.id)}>
                  Mark Read
                </Button>
              )}
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}
