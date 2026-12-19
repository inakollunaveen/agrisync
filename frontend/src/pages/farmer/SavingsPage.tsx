import { useCallback, useEffect, useState } from 'react';
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { apiClient, extractApiError } from '../../lib/apiClient';
import type { ApiEnvelope, FarmerDashboardStats } from '../../types/api';
import { ErrorBanner, PageHeader, SkeletonRows, StatCard, formatCurrency } from '../../components/ui/Primitives';

export function SavingsPage() {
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

  const chartData = stats
    ? [
        { name: 'Confirmed Spend', amount: Number(stats.totalConfirmedSpend || 0) },
        { name: 'Cooperative Savings', amount: Number(stats.totalConfirmedSavings || 0) },
      ]
    : [];

  return (
    <div>
      <PageHeader
        title="Cooperative Savings"
        description="Calculated strictly from confirmed, in-progress, and completed backend bookings."
      />
      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void load()} /></div>}
      {loading ? (
        <SkeletonRows rows={3} />
      ) : stats ? (
        <div className="space-y-6">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <StatCard label="Confirmed cooperative spend" value={formatCurrency(stats.totalConfirmedSpend)} />
            <StatCard label="Total verified savings" value={formatCurrency(stats.totalConfirmedSavings)} />
          </div>

          <div className="bg-white border border-[#DDD9CC] rounded-lg p-6">
            <h2 className="font-display text-lg font-semibold text-[#1A211D] mb-4">Spend vs. savings comparison</h2>
            <div className="h-72 w-full">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={chartData}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#EFECE3" />
                  <XAxis dataKey="name" tick={{ fill: '#4E5A52', fontSize: 12 }} />
                  <YAxis tick={{ fill: '#4E5A52', fontSize: 12 }} />
                  <Tooltip />
                  <Bar dataKey="amount" fill="#143D2B" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>
        </div>
      ) : null}
    </div>
  );
}
