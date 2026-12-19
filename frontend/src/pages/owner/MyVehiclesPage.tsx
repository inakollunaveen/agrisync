import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { apiClient, extractApiError } from '../../lib/apiClient';
import type { ApiEnvelope, VehicleItem } from '../../types/api';
import {
  EmptyState, ErrorBanner, PageHeader, SkeletonRows, StatusBadge, formatCurrency, primaryBtnClass,
} from '../../components/ui/Primitives';

export function MyVehiclesPage() {
  const [items, setItems] = useState<VehicleItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<VehicleItem[]>>('/vehicles/mine');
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
        title="My Vehicles"
        description="Manage transport payload capacities, per-trip charges, and admin verification status."
        actions={<Link to="/vehicle-owner/add-vehicle" className={primaryBtnClass}>Add Vehicle</Link>}
      />
      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void load()} /></div>}
      {loading ? (
        <SkeletonRows rows={4} />
      ) : items.length === 0 ? (
        <EmptyState
          title="No vehicles listed yet"
          description="Register a transport vehicle with payload capacity and per-trip pricing."
          action={<Link to="/vehicle-owner/add-vehicle" className={primaryBtnClass}>Add First Vehicle</Link>}
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {items.map((v) => (
            <article key={v.id} className="bg-white border border-[#DDD9CC] rounded-lg p-5 space-y-2">
              <div className="flex items-start justify-between gap-2">
                <div>
                  <p className="text-xs text-[#4E5A52]">{v.vehicleType.replaceAll('_', ' ')}</p>
                  <h3 className="font-mono text-lg font-semibold text-[#1A211D]">{v.registrationNumber}</h3>
                </div>
                <StatusBadge value={v.verificationStatus} />
              </div>
              <p className="text-xs text-[#4E5A52]">{v.brandModel || 'Commercial carrier'} · {v.baseVillageName}, {v.districtName}</p>
              <div className="pt-2 border-t border-[#EFECE3] flex flex-wrap gap-x-5 text-xs font-mono tabular-nums">
                <span>Payload: {v.payloadCapacityKg} kg</span>
                <span>Trip charge: {formatCurrency(v.perTripCharge)}</span>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
