import { useCallback, useEffect, useState } from 'react';
import { Bell, CheckCheck } from 'lucide-react';
import { apiClient, extractApiError } from '../../lib/apiClient';
import { useToast } from '../../context/ToastContext';
import type { ApiEnvelope, NotificationItem } from '../../types/api';
import { EmptyState, ErrorBanner, PageHeader, SkeletonRows, secondaryBtnClass } from '../../components/ui/Primitives';

export function NotificationsPage() {
  const { showToast } = useToast();
  const [items, setItems] = useState<NotificationItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<NotificationItem[]>>('/notifications');
      setItems(res.data.data);
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  const markRead = async (id: number) => {
    try {
      await apiClient.post(`/notifications/${id}/read`);
      setItems((prev) => prev.map((n) => (n.id === id ? { ...n, read: true } : n)));
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  const markAllRead = async () => {
    try {
      await apiClient.post('/notifications/read-all');
      setItems((prev) => prev.map((n) => ({ ...n, read: true })));
      showToast('All notifications marked as read.', 'success');
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  const unreadCount = items.filter((n) => !n.read).length;

  return (
    <div>
      <PageHeader
        title="Notifications"
        description="Updates on cooperative proposals, booking approvals, resource verification, and complaints."
        actions={
          unreadCount > 0 ? (
            <button type="button" onClick={() => void markAllRead()} className={secondaryBtnClass}>
              <CheckCheck className="w-4 h-4" />
              Mark all read
            </button>
          ) : undefined
        }
      />

      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void load()} /></div>}

      {loading ? (
        <SkeletonRows rows={5} />
      ) : items.length === 0 ? (
        <EmptyState
          title="No notifications yet"
          description="Alerts for booking approvals, resource checks, and cooperative schedules will appear here."
        />
      ) : (
        <div className="bg-white border border-[#DDD9CC] rounded-lg divide-y divide-[#EFECE3]">
          {items.map((n) => (
            <div
              key={n.id}
              className={`p-4 sm:p-5 flex items-start justify-between gap-4 ${n.read ? 'opacity-75' : 'bg-[#FBFBF8]'}`}
            >
              <div className="flex items-start gap-3 min-w-0">
                <Bell className={`w-4 h-4 mt-1 shrink-0 ${n.read ? 'text-[#7A847D]' : 'text-[#143D2B]'}`} />
                <div className="min-w-0">
                  <p className="text-sm font-semibold text-[#1A211D]">{n.title}</p>
                  <p className="mt-1 text-sm text-[#4E5A52]">{n.message}</p>
                  <p className="mt-1.5 text-xs text-[#7A847D] font-mono">
                    {n.notificationType.replaceAll('_', ' ')} · {new Date(n.createdAt).toLocaleString()}
                  </p>
                </div>
              </div>
              {!n.read && (
                <button
                  type="button"
                  onClick={() => void markRead(n.id)}
                  className="text-xs font-medium text-[#143D2B] hover:underline whitespace-nowrap shrink-0"
                >
                  Mark read
                </button>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
