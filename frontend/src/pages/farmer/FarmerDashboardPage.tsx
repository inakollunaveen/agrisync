import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { apiClient, extractApiError } from '../../lib/apiClient';
import type { ApiEnvelope, FarmerDashboardStats } from '../../types/api';
import {
  ErrorBanner, PageHeader, SkeletonRows, StatCard, formatCurrency, primaryBtnClass, secondaryBtnClass,
} from '../../components/ui/Primitives';

export function FarmerDashboardPage() {
  const [stats, setStats] = useState<FarmerDashboardStats | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<FarmerDashboardStats>>('/dashboard/farmer');
      setStats(res.data.data);
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  return (
    <div>
      <PageHeader
        title="Farmer Dashboard"
        description="Live summary of your farms, requests, approvals, and cooperative savings."
        actions={
          <>
            <Link to="/farmer/find-machinery" className={primaryBtnClass}>Find Machinery</Link>
            <Link to="/farmer/farms" className={secondaryBtnClass}>Manage Farms</Link>
          </>
        }
      />

      {error && <div className="mb-5"><ErrorBanner message={error} onRetry={() => void load()} /></div>}

      {loading ? (
        <SkeletonRows rows={3} />
      ) : stats ? (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <StatCard label="Registered farms" value={stats.totalFarms} />
          <StatCard label="Open machinery requests" value={stats.openMachineryRequests} />
          <StatCard label="Open transport requests" value={stats.openTransportRequests} />
          <StatCard label="Pending approvals" value={stats.pendingApprovals} />
          <StatCard label="Confirmed spend" value={formatCurrency(stats.totalConfirmedSpend)} />
          <StatCard label="Cooperative savings" value={formatCurrency(stats.totalConfirmedSavings)} />
          <StatCard label="Unread notifications" value={stats.unreadNotifications} />
        </div>
      ) : null}
    </div>
  );
}
