import { useCallback, useEffect, useState } from 'react';
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { apiClient, extractApiError } from '../../lib/apiClient';
import type { AdminDashboardStats, ApiEnvelope } from '../../types/api';
import { ErrorBanner, PageHeader, SkeletonRows, StatCard, formatCurrency } from '../../components/ui/Primitives';

export function AdminDashboardPage({ title = 'Admin Dashboard' }: { title?: string }) {
  const [stats, setStats] = useState<AdminDashboardStats | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<AdminDashboardStats>>('/admin/analytics');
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

  const roleChart = stats
    ? [
        { role: 'Farmers', count: stats.totalFarmers },
        { role: 'Machinery Owners', count: stats.totalMachineryOwners },
        { role: 'Vehicle Owners', count: stats.totalVehicleOwners },
      ]
    : [];

  return (
    <div>
      <PageHeader
        title={title}
        description="Real-time platform aggregates computed directly from MySQL."
      />
      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void load()} /></div>}
      {loading ? (
        <SkeletonRows rows={3} />
      ) : stats ? (
        <div className="space-y-6">
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            <StatCard label="Total users" value={stats.totalUsers} />
            <StatCard label="Pending machinery reviews" value={stats.pendingMachineryVerifications} />
            <StatCard label="Pending vehicle reviews" value={stats.pendingVehicleVerifications} />
            <StatCard label="Open complaints" value={stats.openComplaints} />
            <StatCard label="Active bookings" value={stats.activeBookings} />
            <StatCard label="Completed bookings" value={stats.completedBookings} />
            <StatCard label="Total platform savings" value={formatCurrency(stats.totalPlatformSavings)} />
          </div>

          <div className="bg-white border border-[#DDD9CC] rounded-lg p-6">
            <h2 className="font-display text-lg font-semibold mb-4">Registered users by role</h2>
            <div className="h-72 w-full">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={roleChart}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#EFECE3" />
                  <XAxis dataKey="role" tick={{ fill: '#4E5A52', fontSize: 12 }} />
                  <YAxis allowDecimals={false} tick={{ fill: '#4E5A52', fontSize: 12 }} />
                  <Tooltip />
                  <Bar dataKey="count" fill="#143D2B" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>
        </div>
      ) : null}
    </div>
  );
}
