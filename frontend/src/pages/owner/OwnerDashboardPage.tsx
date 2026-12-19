import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { apiClient, extractApiError } from '../../lib/apiClient';
import type { ApiEnvelope, OwnerDashboardStats } from '../../types/api';
import {
  ErrorBanner, PageHeader, SkeletonRows, StatCard, formatCurrency, primaryBtnClass,
} from '../../components/ui/Primitives';

export function OwnerDashboardPage({
  endpoint,
  title,
  description,
  addLink,
  addLabel,
  resourceLabel,
}: {
  endpoint: '/dashboard/machinery-owner' | '/dashboard/vehicle-owner';
  title: string;
  description: string;
  addLink: string;
  addLabel: string;
  resourceLabel: string;
}) {
  const [stats, setStats] = useState<OwnerDashboardStats | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<OwnerDashboardStats>>(endpoint);
      setStats(res.data.data);
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  }, [endpoint]);

  useEffect(() => {
    void load();
  }, [load]);

  return (
    <div>
      <PageHeader
        title={title}
        description={description}
        actions={<Link to={addLink} className={primaryBtnClass}>{addLabel}</Link>}
      />
      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void load()} /></div>}
      {loading ? (
        <SkeletonRows rows={3} />
      ) : stats ? (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <StatCard label={`Total ${resourceLabel}`} value={stats.totalResources} />
          <StatCard label="Verified & searchable" value={stats.verifiedResources} />
          <StatCard label="Pending verification" value={stats.pendingVerificationResources} />
          <StatCard label="Pending booking requests" value={stats.pendingBookingRequests} />
          <StatCard label="Completed bookings" value={stats.completedBookings} />
          <StatCard label="Completed earnings" value={formatCurrency(stats.totalEarnings)} />
          <StatCard label="Average rating" value={stats.averageRating.toFixed(1)} />
          <StatCard label="Unread notifications" value={stats.unreadNotifications} />
        </div>
      ) : null}
    </div>
  );
}
