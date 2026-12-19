import { useCallback, useEffect, useState } from 'react';
import { apiClient, extractApiError } from '../../lib/apiClient';
import { useToast } from '../../context/ToastContext';
import type { ApiEnvelope, CooperativeProposalItem } from '../../types/api';
import {
  EmptyState, ErrorBanner, PageHeader, SkeletonRows, StatusBadge,
  formatCurrency, primaryBtnClass,
} from '../../components/ui/Primitives';

export function CooperativeProposalsPage() {
  const { showToast } = useToast();
  const [items, setItems] = useState<CooperativeProposalItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [converting, setConverting] = useState<number | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<CooperativeProposalItem[]>>('/proposals');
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

  const convertToBooking = async (id: number) => {
    setConverting(id);
    try {
      await apiClient.post(`/proposals/${id}/convert-to-booking`);
      showToast('Booking created and approval requests sent to all participants and owner.', 'success');
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    } finally {
      setConverting(null);
    }
  };

  return (
    <div>
      <PageHeader
        title="Cooperative Proposals"
        description="Review scheduled participants, exact BigDecimal cost splits, payload utilization, and estimated savings."
      />

      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void load()} /></div>}

      {loading ? (
        <SkeletonRows rows={4} />
      ) : items.length === 0 ? (
        <EmptyState
          title="No cooperative proposals yet"
          description="Generate a shared transport plan from Transportation Requests or schedule matching machinery requests."
        />
      ) : (
        <div className="space-y-5">
          {items.map((p) => (
            <article key={p.id} className="bg-white border border-[#DDD9CC] rounded-lg p-6 space-y-4">
              <div className="flex flex-wrap items-start justify-between gap-3">
                <div>
                  <div className="flex items-center gap-2 text-xs text-[#4E5A52]">
                    <span className="font-mono">{p.proposalCode}</span>
                    <span>·</span>
                    <span>{p.proposalType}</span>
                    <span>·</span>
                    <span className="font-mono">{p.scheduledStartDate} – {p.scheduledEndDate}</span>
                  </div>
                  <h2 className="mt-1 font-display text-xl font-semibold text-[#1A211D]">
                    {p.machineryName || p.vehicleRegistration} {p.marketName ? `→ ${p.marketName}` : ''}
                  </h2>
                </div>
                <div className="flex items-center gap-3">
                  <StatusBadge value={p.status} />
                  {p.status === 'PROPOSED' && (
                    <button
                      type="button"
                      disabled={converting === p.id}
                      onClick={() => void convertToBooking(p.id)}
                      className={primaryBtnClass}
                    >
                      {converting === p.id ? 'Creating...' : 'Convert to Booking'}
                    </button>
                  )}
                </div>
              </div>

              <div className="grid grid-cols-2 sm:grid-cols-4 gap-4 border-y border-[#EFECE3] py-3 text-xs font-mono tabular-nums">
                <div><span className="text-[#4E5A52] block">Total cost</span>{formatCurrency(p.totalCost)}</div>
                <div><span className="text-[#4E5A52] block">Solo baseline</span>{formatCurrency(p.soloBaselineCost)}</div>
                <div><span className="text-[#4E5A52] block">Estimated savings</span><span className="text-[#143D2B] font-semibold">{formatCurrency(p.estimatedSavings)}</span></div>
                {p.proposalType === 'TRANSPORT' ? (
                  <div><span className="text-[#4E5A52] block">Utilization</span>{p.utilizationPercent}% ({p.totalCargoWeightKg}/{p.vehicleCapacityKg} kg)</div>
                ) : (
                  <div><span className="text-[#4E5A52] block">Scope</span>{p.totalAcreage} ac · {p.totalWorkingHours} hrs</div>
                )}
              </div>

              <div className="overflow-x-auto">
                <table className="w-full text-xs">
                  <thead className="text-[#4E5A52] text-left">
                    <tr>
                      <th className="py-2 pr-3">Order</th>
                      <th className="py-2 pr-3">Farmer</th>
                      <th className="py-2 pr-3">Farm &amp; Village</th>
                      <th className="py-2 pr-3 text-right">Share</th>
                      <th className="py-2 pr-3 text-right">Allocated Cost</th>
                      <th className="py-2 text-right">Savings</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#EFECE3]">
                    {p.participants.map((pt) => (
                      <tr key={pt.id}>
                        <td className="py-2 pr-3 font-mono">#{pt.sequenceOrder}</td>
                        <td className="py-2 pr-3 font-medium">{pt.farmerName}</td>
                        <td className="py-2 pr-3">{pt.farmName} ({pt.villageName})</td>
                        <td className="py-2 pr-3 text-right font-mono tabular-nums">
                          {pt.acreageShare ? `${pt.acreageShare} ac` : `${pt.weightShareKg} kg`}
                        </td>
                        <td className="py-2 pr-3 text-right font-mono tabular-nums">{formatCurrency(pt.allocatedCost)}</td>
                        <td className="py-2 text-right font-mono tabular-nums text-[#143D2B]">{formatCurrency(pt.estimatedSavings)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
