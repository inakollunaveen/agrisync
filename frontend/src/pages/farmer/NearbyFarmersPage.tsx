import { useEffect, useState } from 'react';
import { apiClient, extractApiError } from '../../lib/apiClient';
import type { ApiEnvelope, FarmItem, NearbyFarmItem } from '../../types/api';
import {
  EmptyState, ErrorBanner, PageHeader, SkeletonRows, inputClass, labelClass, primaryBtnClass,
} from '../../components/ui/Primitives';

export function NearbyFarmersPage() {
  const [farms, setFarms] = useState<FarmItem[]>([]);
  const [selectedFarmId, setSelectedFarmId] = useState<number | ''>('');
  const [cropType, setCropType] = useState('');
  const [results, setResults] = useState<NearbyFarmItem[]>([]);
  const [loading, setLoading] = useState(false);
  const [searched, setSearched] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    apiClient.get<ApiEnvelope<FarmItem[]>>('/farms')
      .then((res) => {
        setFarms(res.data.data);
        if (res.data.data[0]) setSelectedFarmId(res.data.data[0].id);
      })
      .catch(() => {});
  }, []);

  const findNearby = async () => {
    if (!selectedFarmId) return;
    setLoading(true);
    setError(null);
    setSearched(true);
    try {
      const res = await apiClient.get<ApiEnvelope<NearbyFarmItem[]>>('/farms/nearby', {
        params: { farmId: selectedFarmId, cropType: cropType.trim() || undefined },
      });
      setResults(res.data.data);
    } catch (err) {
      setError(extractApiError(err).message);
      setResults([]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <PageHeader
        title="Find Nearby Farmers"
        description="Discover sharing-enabled farms within 30 km by verified road connectivity and OpenRouteService distance."
      />

      <div className="bg-white border border-[#DDD9CC] rounded-lg p-5 mb-6 flex flex-col sm:flex-row sm:items-end gap-4">
        <div className="flex-1">
          <label className={labelClass}>Reference farm</label>
          <select className={inputClass} value={selectedFarmId} onChange={(e) => setSelectedFarmId(e.target.value ? Number(e.target.value) : '')}>
            <option value="">Select farm</option>
            {farms.map((f) => <option key={f.id} value={f.id}>{f.farmName} — {f.villageName}</option>)}
          </select>
        </div>
        <div className="flex-1">
          <label className={labelClass}>Crop filter (optional)</label>
          <input className={inputClass} placeholder="e.g., Paddy" value={cropType} onChange={(e) => setCropType(e.target.value)} />
        </div>
        <button type="button" disabled={!selectedFarmId || loading} onClick={() => void findNearby()} className={primaryBtnClass}>
          Find Within 30 km
        </button>
      </div>

      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void findNearby()} /></div>}

      {loading ? (
        <SkeletonRows rows={4} />
      ) : !searched ? (
        <EmptyState
          title="Select a farm to discover neighbors"
          description="Distances come strictly from OpenRouteService via connected village road edges."
        />
      ) : results.length === 0 ? (
        <EmptyState
          title="No connected nearby farms found"
          description="No sharing-enabled farms matched within 30 km of verified road travel."
        />
      ) : (
        <div className="bg-white border border-[#DDD9CC] rounded-lg overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-[#EFECE3] text-xs font-medium text-[#4E5A52] text-left">
              <tr>
                <th className="px-4 py-3">Farmer</th>
                <th className="px-4 py-3">Farm &amp; Village</th>
                <th className="px-4 py-3">Crop</th>
                <th className="px-4 py-3 text-right">Acreage</th>
                <th className="px-4 py-3 text-right">Road Distance</th>
                <th className="px-4 py-3 text-right">Drive Time</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#EFECE3]">
              {results.map((r) => (
                <tr key={r.farmId}>
                  <td className="px-4 py-3 font-medium">{r.farmerName}</td>
                  <td className="px-4 py-3">{r.farmName} · <span className="text-[#4E5A52]">{r.villageName}</span></td>
                  <td className="px-4 py-3">{r.cropType}</td>
                  <td className="px-4 py-3 text-right font-mono tabular-nums">{r.acreage} ac</td>
                  <td className="px-4 py-3 text-right font-mono tabular-nums">{r.roadDistanceKm} km</td>
                  <td className="px-4 py-3 text-right font-mono tabular-nums">{r.durationMinutes} min</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
