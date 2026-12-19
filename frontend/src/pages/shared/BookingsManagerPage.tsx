import { useCallback, useEffect, useState } from 'react';
import { ChevronLeft, ChevronRight, Search } from 'lucide-react';
import { apiClient, extractApiError } from '../../lib/apiClient';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import type { ApiEnvelope, BookingItem, BookingStatus, PagedResponse } from '../../types/api';
import {
  EmptyState, ErrorBanner, PageHeader, SkeletonRows, StatusBadge,
  dangerBtnClass, formatCurrency, inputClass, primaryBtnClass, secondaryBtnClass,
} from '../../components/ui/Primitives';

const STATUS_FILTERS: (BookingStatus | 'ALL')[] = [
  'ALL', 'PROPOSED', 'CONFIRMED', 'IN_PROGRESS', 'COMPLETED', 'REJECTED', 'CANCELLED', 'EXPIRED',
];

export function BookingsManagerPage({ title, description }: { title: string; description: string }) {
  const { user } = useAuth();
  const { showToast } = useToast();
  const [data, setData] = useState<PagedResponse<BookingItem> | null>(null);
  const [selected, setSelected] = useState<BookingItem | null>(null);
  const [status, setStatus] = useState<BookingStatus | 'ALL'>('ALL');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [actionBusy, setActionBusy] = useState(false);
  const [reviewRating, setReviewRating] = useState(5);
  const [reviewComment, setReviewComment] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<PagedResponse<BookingItem>>>('/bookings', {
        params: {
          page,
          size: 10,
          status: status === 'ALL' ? undefined : status,
          search: search.trim() || undefined,
          sortBy: 'createdAt',
          direction: 'desc',
        },
      });
      setData(res.data.data);
      if (selected) {
        const refreshed = res.data.data.content.find((b) => b.id === selected.id);
        if (refreshed) setSelected(refreshed);
      }
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  }, [page, status, search]);

  useEffect(() => {
    void load();
  }, [load]);

  const handleApproval = async (bookingId: number, approve: boolean) => {
    setActionBusy(true);
    try {
      const res = await apiClient.post<ApiEnvelope<BookingItem>>(
        `/bookings/${bookingId}/${approve ? 'approve' : 'reject'}`,
        { remarks: approve ? 'Approved via workspace' : 'Declined via workspace' }
      );
      setSelected(res.data.data);
      showToast(approve ? 'Approval recorded.' : 'Booking rejected.', 'success');
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    } finally {
      setActionBusy(false);
    }
  };

  const handleStatusTransition = async (bookingId: number, target: BookingStatus) => {
    setActionBusy(true);
    try {
      const res = await apiClient.post<ApiEnvelope<BookingItem>>(`/bookings/${bookingId}/status`, {
        status: target,
        reason: `Transitioned to ${target}`,
      });
      setSelected(res.data.data);
      showToast(`Booking moved to ${target.replaceAll('_', ' ')}.`, 'success');
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    } finally {
      setActionBusy(false);
    }
  };

  const submitReview = async (booking: BookingItem) => {
    try {
      await apiClient.post('/reviews', {
        bookingId: booking.id,
        revieweeId: booking.resourceOwnerId,
        rating: reviewRating,
        comment: reviewComment.trim() || undefined,
      });
      setReviewComment('');
      showToast('Review submitted.', 'success');
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  return (
    <div>
      <PageHeader title={title} description={description} />

      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 mb-5">
        <div className="relative max-w-xs w-full">
          <Search className="w-4 h-4 text-[#7A847D] absolute left-3 top-2.5" />
          <input
            className={`${inputClass} pl-9`}
            placeholder="Search booking code..."
            value={search}
            onChange={(e) => { setSearch(e.target.value); setPage(0); }}
          />
        </div>
        <div className="flex flex-wrap items-center gap-1.5">
          {STATUS_FILTERS.map((s) => (
            <button
              key={s}
              type="button"
              onClick={() => { setStatus(s); setPage(0); }}
              className={`px-2.5 py-1.5 text-xs font-medium rounded border transition-colors whitespace-nowrap ${
                status === s
                  ? 'bg-[#143D2B] text-white border-[#143D2B]'
                  : 'bg-white text-[#4E5A52] border-[#DDD9CC] hover:text-[#143D2B]'
              }`}
            >
              {s.replaceAll('_', ' ')}
            </button>
          ))}
        </div>
      </div>

      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void load()} /></div>}

      {loading ? (
        <SkeletonRows rows={5} />
      ) : !data || data.content.length === 0 ? (
        <EmptyState
          title="No bookings found"
          description="Proposed, confirmed, and completed bookings matching your filters will appear here."
        />
      ) : (
        <div className="grid grid-cols-1 xl:grid-cols-12 gap-6">
          <div className={`${selected ? 'xl:col-span-7' : 'xl:col-span-12'} bg-white border border-[#DDD9CC] rounded-lg overflow-hidden`}>
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead className="bg-[#EFECE3] text-[#4E5A52] text-xs font-medium text-left">
                  <tr>
                    <th className="px-4 py-3">Booking Code</th>
                    <th className="px-4 py-3">Resource</th>
                    <th className="px-4 py-3">Dates</th>
                    <th className="px-4 py-3 text-right">Total</th>
                    <th className="px-4 py-3">Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-[#EFECE3]">
                  {data.content.map((b) => (
                    <tr
                      key={b.id}
                      onClick={() => setSelected(b)}
                      className={`cursor-pointer hover:bg-[#F7F6F1] transition-colors ${
                        selected?.id === b.id ? 'bg-[#E5EFE9]/50' : ''
                      }`}
                    >
                      <td className="px-4 py-3 font-mono text-xs font-medium text-[#143D2B]">{b.bookingCode}</td>
                      <td className="px-4 py-3">
                        {b.machineryName || b.vehicleRegistration || b.bookingType}
                      </td>
                      <td className="px-4 py-3 font-mono text-xs text-[#4E5A52]">
                        {b.startDate} – {b.endDate}
                      </td>
                      <td className="px-4 py-3 text-right font-mono tabular-nums">
                        {formatCurrency(b.totalCost)}
                      </td>
                      <td className="px-4 py-3"><StatusBadge value={b.status} /></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {data.totalPages > 1 && (
              <div className="px-4 py-3 border-t border-[#EFECE3] flex items-center justify-between text-xs text-[#4E5A52]">
                <span>Page {data.page + 1} of {data.totalPages} ({data.totalElements} records)</span>
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    disabled={page === 0}
                    onClick={() => setPage((p) => p - 1)}
                    className={secondaryBtnClass}
                  >
                    <ChevronLeft className="w-3.5 h-3.5" />
                  </button>
                  <button
                    type="button"
                    disabled={data.last}
                    onClick={() => setPage((p) => p + 1)}
                    className={secondaryBtnClass}
                  >
                    <ChevronRight className="w-3.5 h-3.5" />
                  </button>
                </div>
              </div>
            )}
          </div>

          {selected && (
            <aside className="xl:col-span-5 bg-white border border-[#DDD9CC] rounded-lg p-5 space-y-5 h-fit">
              <div className="flex items-start justify-between gap-3 border-b border-[#EFECE3] pb-4">
                <div>
                  <p className="font-mono text-xs text-[#4E5A52]">{selected.bookingCode}</p>
                  <h2 className="mt-1 font-display text-xl font-semibold text-[#1A211D]">
                    {selected.machineryName || selected.vehicleRegistration || selected.bookingType}
                  </h2>
                </div>
                <StatusBadge value={selected.status} />
              </div>

              <div className="grid grid-cols-2 gap-3 text-sm">
                <div>
                  <p className="text-xs text-[#4E5A52]">Total cost</p>
                  <p className="font-mono tabular-nums font-medium">{formatCurrency(selected.totalCost)}</p>
                </div>
                <div>
                  <p className="text-xs text-[#4E5A52]">Estimated savings</p>
                  <p className="font-mono tabular-nums font-medium text-[#143D2B]">
                    {formatCurrency(selected.estimatedSavings)}
                  </p>
                </div>
                <div>
                  <p className="text-xs text-[#4E5A52]">Owner</p>
                  <p>{selected.resourceOwnerName}</p>
                </div>
                <div>
                  <p className="text-xs text-[#4E5A52]">Schedule</p>
                  <p className="font-mono text-xs">{selected.startDate} – {selected.endDate}</p>
                </div>
              </div>

              {/* Approvals list */}
              <div>
                <h3 className="text-xs font-semibold text-[#4E5A52] mb-2">Individual approvals</h3>
                <ul className="space-y-2">
                  {selected.approvals.map((a) => (
                    <li key={a.id} className="flex items-center justify-between text-xs border border-[#EFECE3] rounded px-3 py-2">
                      <div>
                        <span className="font-medium text-[#1A211D]">{a.userName}</span>
                        <span className="ml-2 text-[#7A847D]">{a.approverRole.replaceAll('_', ' ')}</span>
                      </div>
                      <StatusBadge value={a.status} />
                    </li>
                  ))}
                </ul>
              </div>

              {/* Action buttons for current user */}
              {selected.status === 'PROPOSED' && user && selected.approvals.some((a) => a.userId === user.id && a.status === 'PENDING') && (
                <div className="flex items-center gap-2 pt-2 border-t border-[#EFECE3]">
                  <button
                    type="button"
                    disabled={actionBusy}
                    onClick={() => void handleApproval(selected.id, true)}
                    className={primaryBtnClass}
                  >
                    Approve Booking
                  </button>
                  <button
                    type="button"
                    disabled={actionBusy}
                    onClick={() => void handleApproval(selected.id, false)}
                    className={dangerBtnClass}
                  >
                    Reject
                  </button>
                </div>
              )}

              {user && (user.role === 'ADMIN' || selected.resourceOwnerId === user.id) && (
                <div className="flex flex-wrap gap-2 pt-2 border-t border-[#EFECE3]">
                  {selected.status === 'CONFIRMED' && (
                    <button
                      type="button"
                      disabled={actionBusy}
                      onClick={() => void handleStatusTransition(selected.id, 'IN_PROGRESS')}
                      className={primaryBtnClass}
                    >
                      Start Work / Trip
                    </button>
                  )}
                  {selected.status === 'IN_PROGRESS' && (
                    <button
                      type="button"
                      disabled={actionBusy}
                      onClick={() => void handleStatusTransition(selected.id, 'COMPLETED')}
                      className={primaryBtnClass}
                    >
                      Mark Completed
                    </button>
                  )}
                  {(selected.status === 'PROPOSED' || selected.status === 'CONFIRMED') && (
                    <button
                      type="button"
                      disabled={actionBusy}
                      onClick={() => void handleStatusTransition(selected.id, 'CANCELLED')}
                      className={dangerBtnClass}
                    >
                      Cancel Booking
                    </button>
                  )}
                </div>
              )}

              {/* Cost breakdowns */}
              {selected.costBreakdowns.length > 0 && (
                <div className="pt-2 border-t border-[#EFECE3]">
                  <h3 className="text-xs font-semibold text-[#4E5A52] mb-2">Cost breakdown</h3>
                  <ul className="space-y-1.5 text-xs">
                    {selected.costBreakdowns.map((c) => (
                      <li key={c.id} className="flex items-center justify-between gap-2">
                        <span className="text-[#4E5A52] truncate">{c.farmerName} — {c.farmName}</span>
                        <span className="font-mono tabular-nums font-medium">{formatCurrency(c.amount)}</span>
                      </li>
                    ))}
                  </ul>
                </div>
              )}

              {/* Status history */}
              {selected.statusHistory.length > 0 && (
                <div className="pt-2 border-t border-[#EFECE3]">
                  <h3 className="text-xs font-semibold text-[#4E5A52] mb-2">Status history</h3>
                  <ul className="space-y-1.5 text-xs text-[#4E5A52]">
                    {selected.statusHistory.map((h) => (
                      <li key={h.id}>
                        <span className="font-medium text-[#1A211D]">{h.toStatus.replaceAll('_', ' ')}</span>
                        {' '}· {h.changedByName} · {new Date(h.createdAt).toLocaleString()}
                      </li>
                    ))}
                  </ul>
                </div>
              )}

              {/* Review submission after completion */}
              {selected.status === 'COMPLETED' && user && selected.resourceOwnerId !== user.id && (
                <div className="pt-3 border-t border-[#EFECE3] space-y-2">
                  <h3 className="text-xs font-semibold text-[#4E5A52]">Rate this service</h3>
                  <div className="flex items-center gap-2">
                    <select
                      className={`${inputClass} max-w-[110px]`}
                      value={reviewRating}
                      onChange={(e) => setReviewRating(Number(e.target.value))}
                    >
                      {[5, 4, 3, 2, 1].map((r) => <option key={r} value={r}>{r} stars</option>)}
                    </select>
                    <input
                      className={inputClass}
                      placeholder="Short feedback..."
                      value={reviewComment}
                      onChange={(e) => setReviewComment(e.target.value)}
                    />
                    <button type="button" onClick={() => void submitReview(selected)} className={secondaryBtnClass}>
                      Submit
                    </button>
                  </div>
                </div>
              )}
            </aside>
          )}
        </div>
      )}
    </div>
  );
}
