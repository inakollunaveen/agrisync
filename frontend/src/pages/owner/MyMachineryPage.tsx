import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { apiClient, extractApiError } from '../../lib/apiClient';
import type { ApiEnvelope, MachineryItem } from '../../types/api';
import {
  EmptyState, ErrorBanner, PageHeader, SkeletonRows, StatusBadge, formatCurrency, primaryBtnClass,
} from '../../components/ui/Primitives';

export function MyMachineryPage() {
  const [items, setItems] = useState<MachineryItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<MachineryItem[]>>('/machinery/mine');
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
      <PageHeader
        title="My Machinery"
        description="Track verification status, rates, crop compatibility, and mobilization charges for your fleet."
        actions={<Link to="/machinery-owner/add-machinery" className={primaryBtnClass}>Add Machinery</Link>}
      />
      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void load()} /></div>}
      {loading ? (
        <SkeletonRows rows={4} />
      ) : items.length === 0 ? (
        <EmptyState
          title="No machinery listed yet"
          description="Add a tractor, harvester, rotavator, seed drill, sprayer, or thresher to start receiving booking proposals."
          action={<Link to="/machinery-owner/add-machinery" className={primaryBtnClass}>List First Machine</Link>}
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {items.map((m) => (
            <article key={m.id} className="bg-white border border-[#DDD9CC] rounded-lg p-5 space-y-2">
              <div className="flex items-start justify-between gap-2">
                <div>
                  <p className="text-xs text-[#4E5A52]">{m.machineryType.replaceAll('_', ' ')}</p>
                  <h3 className="font-display text-lg font-semibold text-[#1A211D]">{m.name}</h3>
                </div>
                <StatusBadge value={m.verificationStatus} />
              </div>
              <p className="text-xs text-[#4E5A52]">{m.villageName}, {m.districtName} · {m.compatibleCrops.join(', ')}</p>
              <div className="pt-2 border-t border-[#EFECE3] flex flex-wrap gap-x-5 gap-y-1 text-xs font-mono tabular-nums">
                <span>{formatCurrency(m.pricePerUnit)} / {m.pricingUnit === 'PER_ACRE' ? 'ac' : 'hr'}</span>
                <span>Mob: {formatCurrency(m.mobilizationCharge)}</span>
                <span>{m.workingCapacityAcresPerHour} ac/hr</span>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
