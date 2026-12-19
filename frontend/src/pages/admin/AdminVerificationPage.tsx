import { useCallback, useEffect, useState } from 'react';
import { apiClient, extractApiError } from '../../lib/apiClient';
import { useToast } from '../../context/ToastContext';
import type { ApiEnvelope, MachineryItem, VehicleItem, VerificationStatus } from '../../types/api';
import {
  EmptyState, ErrorBanner, PageHeader, SkeletonRows, dangerBtnClass, formatCurrency, primaryBtnClass,
} from '../../components/ui/Primitives';

interface PendingPayload {
  pendingMachinery: MachineryItem[];
  pendingVehicles: VehicleItem[];
}

export function AdminVerificationPage() {
  const { showToast } = useToast();
  const [pending, setPending] = useState<PendingPayload>({ pendingMachinery: [], pendingVehicles: [] });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<PendingPayload>>('/admin/resources/pending');
      setPending(res.data.data);
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  const act = async (kind: 'machinery' | 'vehicles', id: number, status: VerificationStatus) => {
    try {
      await apiClient.post(`/admin/${kind}/${id}/verify`, {
        status,
        notes: status === 'VERIFIED' ? 'Approved after documentation review.' : 'Declined during verification check.',
      });
      showToast(`Resource marked ${status.toLowerCase()}.`, 'success');
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  return (
    <div className="space-y-8">
      <PageHeader
        title="Resource Verification"
        description="Approve, reject, or suspend machinery and transport listings before they appear in searches."
      />
      {error && <ErrorBanner message={error} onRetry={() => void load()} />}
      {loading ? <SkeletonRows rows={4} /> : (
        <>
          <section className="space-y-3">
            <h2 className="font-display text-xl font-semibold">Pending Machinery ({pending.pendingMachinery.length})</h2>
            {pending.pendingMachinery.length === 0 ? (
              <EmptyState title="No pending machinery" description="All submitted equipment listings have been reviewed." />
            ) : (
              <div className="space-y-3">
                {pending.pendingMachinery.map((m) => (
                  <div key={m.id} className="bg-white border border-[#DDD9CC] rounded-lg p-5 flex flex-wrap items-center justify-between gap-4">
                    <div>
                      <p className="text-xs text-[#4E5A52]">{m.machineryType} · {m.villageName}, {m.districtName}</p>
                      <h3 className="font-semibold text-[#1A211D]">{m.name} — {m.ownerName}</h3>
                      <p className="text-xs font-mono text-[#4E5A52] mt-1">
                        {formatCurrency(m.pricePerUnit)} / {m.pricingUnit} · Mob: {formatCurrency(m.mobilizationCharge)} · {m.workingCapacityAcresPerHour} ac/hr
                      </p>
                    </div>
                    <div className="flex items-center gap-2">
                      <button type="button" onClick={() => void act('machinery', m.id, 'VERIFIED')} className={primaryBtnClass}>Approve</button>
                      <button type="button" onClick={() => void act('machinery', m.id, 'REJECTED')} className={dangerBtnClass}>Reject</button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </section>

          <section className="space-y-3">
            <h2 className="font-display text-xl font-semibold">Pending Vehicles ({pending.pendingVehicles.length})</h2>
            {pending.pendingVehicles.length === 0 ? (
              <EmptyState title="No pending vehicles" description="All submitted transport vehicles have been reviewed." />
            ) : (
              <div className="space-y-3">
                {pending.pendingVehicles.map((v) => (
                  <div key={v.id} className="bg-white border border-[#DDD9CC] rounded-lg p-5 flex flex-wrap items-center justify-between gap-4">
                    <div>
                      <p className="text-xs text-[#4E5A52]">{v.vehicleType} · {v.baseVillageName}, {v.districtName}</p>
                      <h3 className="font-mono font-semibold text-[#1A211D]">{v.registrationNumber} — {v.ownerName}</h3>
                      <p className="text-xs font-mono text-[#4E5A52] mt-1">
                        Payload: {v.payloadCapacityKg} kg · Trip: {formatCurrency(v.perTripCharge)}
                      </p>
                    </div>
                    <div className="flex items-center gap-2">
                      <button type="button" onClick={() => void act('vehicles', v.id, 'VERIFIED')} className={primaryBtnClass}>Approve</button>
                      <button type="button" onClick={() => void act('vehicles', v.id, 'REJECTED')} className={dangerBtnClass}>Reject</button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </section>
        </>
      )}
    </div>
  );
}
