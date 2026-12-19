import { useCallback, useEffect, useState } from 'react';
import { apiClient, extractApiError } from '../../lib/apiClient';
import type { ApiEnvelope, ReviewItem, TransportRequestItem } from '../../types/api';
import { EmptyState, ErrorBanner, PageHeader, SkeletonRows, StatusBadge } from '../../components/ui/Primitives';

export function OwnerReviewsPage() {
  const [items, setItems] = useState<ReviewItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<ReviewItem[]>>('/reviews/received');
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

  return (
    <div>
      <PageHeader title="Reviews" description="Verified ratings submitted by farmers after completed bookings." />
      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void load()} /></div>}
      {loading ? <SkeletonRows rows={3} /> : items.length === 0 ? (
        <EmptyState title="No reviews received yet" description="Completed bookings can be reviewed by participating farmers." />
      ) : (
        <div className="space-y-3">
          {items.map((r) => (
            <article key={r.id} className="bg-white border border-[#DDD9CC] rounded-lg p-5">
              <div className="flex items-center justify-between text-xs text-[#4E5A52]">
                <span className="font-mono">{r.bookingCode}</span>
                <span className="font-mono font-semibold text-[#143D2B]">{r.rating} / 5</span>
              </div>
              <p className="mt-2 text-sm text-[#1A211D]">{r.comment || 'No written comment.'}</p>
              <p className="mt-1 text-xs text-[#7A847D]">By {r.reviewerName} · {new Date(r.createdAt).toLocaleDateString()}</p>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}

export function OpenTransportRequestsPage() {
  const [items, setItems] = useState<TransportRequestItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<TransportRequestItem[]>>('/requests/transport/open');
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

  return (
    <div>
      <PageHeader title="Open Transportation Requests" description="Market-bound harvest loads ready for cooperative vehicle trips." />
      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void load()} /></div>}
      {loading ? <SkeletonRows rows={4} /> : items.length === 0 ? (
        <EmptyState title="No open cargo requests" description="Farmer transport requests waiting for dispatch will appear here." />
      ) : (
        <div className="bg-white border border-[#DDD9CC] rounded-lg overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="bg-[#EFECE3] text-xs font-medium text-[#4E5A52] text-left">
              <tr>
                <th className="px-4 py-3">Farmer</th>
                <th className="px-4 py-3">Origin Village</th>
                <th className="px-4 py-3">Market</th>
                <th className="px-4 py-3">Produce</th>
                <th className="px-4 py-3 text-right">Weight</th>
                <th className="px-4 py-3">Pickup</th>
                <th className="px-4 py-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#EFECE3]">
              {items.map((r) => (
                <tr key={r.id}>
                  <td className="px-4 py-3">{r.farmerName}</td>
                  <td className="px-4 py-3">{r.villageName}</td>
                  <td className="px-4 py-3">{r.marketName}</td>
                  <td className="px-4 py-3">{r.produceType}</td>
                  <td className="px-4 py-3 text-right font-mono tabular-nums">{r.weightKg} kg</td>
                  <td className="px-4 py-3 font-mono text-xs">{r.pickupDate}</td>
                  <td className="px-4 py-3"><StatusBadge value={r.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
