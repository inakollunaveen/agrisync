import { useCallback, useEffect, useState } from 'react';
import { apiClient, extractApiError } from '../../lib/apiClient';
import { useToast } from '../../context/ToastContext';
import type { ApiEnvelope, ConnectivityItem, MarketItem, VillageItem } from '../../types/api';
import {
  EmptyState, ErrorBanner, PageHeader, SkeletonRows, StatusBadge, inputClass, labelClass, primaryBtnClass,
} from '../../components/ui/Primitives';

export function AdminLocationsPage() {
  const [villages, setVillages] = useState<VillageItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<VillageItem[]>>('/locations/villages');
      setVillages(res.data.data);
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void load(); }, [load]);

  return (
    <div>
      <PageHeader title="Location Management" description="Seeded Andhra Pradesh districts, mandals, villages, and WGS84 coordinates." />
      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void load()} /></div>}
      {loading ? <SkeletonRows rows={6} /> : villages.length === 0 ? (
        <EmptyState title="No villages loaded" description="Ensure Flyway migrations V1 and V2 have executed on MySQL." />
      ) : (
        <div className="bg-white border border-[#DDD9CC] rounded-lg overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="bg-[#EFECE3] text-xs font-medium text-[#4E5A52] text-left">
              <tr>
                <th className="px-4 py-3">District</th>
                <th className="px-4 py-3">Mandal</th>
                <th className="px-4 py-3">Village</th>
                <th className="px-4 py-3">Coordinates</th>
                <th className="px-4 py-3">Road Access</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#EFECE3]">
              {villages.map((v) => (
                <tr key={v.id}>
                  <td className="px-4 py-2.5">{v.districtName}</td>
                  <td className="px-4 py-2.5">{v.mandalName}</td>
                  <td className="px-4 py-2.5 font-medium">{v.name}</td>
                  <td className="px-4 py-2.5 font-mono text-xs text-[#4E5A52]">{Number(v.latitude).toFixed(4)}, {Number(v.longitude).toFixed(4)}</td>
                  <td className="px-4 py-2.5 text-xs">{v.roadAccessibility.replaceAll('_', ' ')}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export function AdminConnectivityPage() {
  const { showToast } = useToast();
  const [edges, setEdges] = useState<ConnectivityItem[]>([]);
  const [villages, setVillages] = useState<VillageItem[]>([]);
  const [fromId, setFromId] = useState<number | ''>('');
  const [toId, setToId] = useState<number | ''>('');
  const [roadType, setRoadType] = useState('PAVED_SINGLE_LANE');
  const [heavyOk, setHeavyOk] = useState(true);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [eRes, vRes] = await Promise.all([
        apiClient.get<ApiEnvelope<ConnectivityItem[]>>('/locations/connectivity'),
        apiClient.get<ApiEnvelope<VillageItem[]>>('/locations/villages'),
      ]);
      setEdges(eRes.data.data);
      setVillages(vRes.data.data);
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void load(); }, [load]);

  const saveEdge = async () => {
    if (!fromId || !toId) return;
    try {
      await apiClient.post('/locations/connectivity', {
        fromVillageId: Number(fromId),
        toVillageId: Number(toId),
        connected: true,
        roadType,
        heavyMachineryAccessible: heavyOk,
      });
      showToast('Road connectivity updated.', 'success');
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader title="Road Connectivity" description="Explicit directed links between villages used before invoking OpenRouteService." />
      <div className="bg-white border border-[#DDD9CC] rounded-lg p-5 grid grid-cols-1 sm:grid-cols-5 gap-3 items-end">
        <div>
          <label className={labelClass}>From village</label>
          <select className={inputClass} value={fromId} onChange={(e) => setFromId(e.target.value ? Number(e.target.value) : '')}>
            <option value="">Select</option>
            {villages.map((v) => <option key={v.id} value={v.id}>{v.name}</option>)}
          </select>
        </div>
        <div>
          <label className={labelClass}>To village</label>
          <select className={inputClass} value={toId} onChange={(e) => setToId(e.target.value ? Number(e.target.value) : '')}>
            <option value="">Select</option>
            {villages.map((v) => <option key={v.id} value={v.id}>{v.name}</option>)}
          </select>
        </div>
        <div>
          <label className={labelClass}>Road type</label>
          <select className={inputClass} value={roadType} onChange={(e) => setRoadType(e.target.value)}>
            <option value="HIGHWAY">Highway</option>
            <option value="PAVED_SINGLE_LANE">Paved Single Lane</option>
            <option value="GRAVEL_SEASONAL">Gravel Seasonal</option>
          </select>
        </div>
        <label className="flex items-center gap-2 text-xs pb-2.5">
          <input type="checkbox" checked={heavyOk} onChange={(e) => setHeavyOk(e.target.checked)} className="accent-[#143D2B]" />
          Heavy machinery ok
        </label>
        <button type="button" onClick={() => void saveEdge()} className={primaryBtnClass}>Save Edge</button>
      </div>
      {error && <ErrorBanner message={error} onRetry={() => void load()} />}
      {loading ? <SkeletonRows rows={5} /> : (
        <div className="bg-white border border-[#DDD9CC] rounded-lg overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="bg-[#EFECE3] text-xs font-medium text-[#4E5A52] text-left">
              <tr>
                <th className="px-4 py-3">From</th>
                <th className="px-4 py-3">To</th>
                <th className="px-4 py-3">Road Type</th>
                <th className="px-4 py-3">Heavy Access</th>
                <th className="px-4 py-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#EFECE3]">
              {edges.map((e) => (
                <tr key={e.id}>
                  <td className="px-4 py-2.5">{e.fromVillageName}</td>
                  <td className="px-4 py-2.5">{e.toVillageName}</td>
                  <td className="px-4 py-2.5 text-xs">{e.roadType.replaceAll('_', ' ')}</td>
                  <td className="px-4 py-2.5 text-xs">{e.heavyMachineryAccessible ? 'Yes' : 'No'}</td>
                  <td className="px-4 py-2.5"><StatusBadge value={e.connected ? 'VERIFIED' : 'REJECTED'} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export function AdminMarketsPage() {
  const { showToast } = useToast();
  const [markets, setMarkets] = useState<MarketItem[]>([]);
  const [villages, setVillages] = useState<VillageItem[]>([]);
  const [name, setName] = useState('');
  const [villageId, setVillageId] = useState<number | ''>('');
  const [address, setAddress] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [mRes, vRes] = await Promise.all([
        apiClient.get<ApiEnvelope<MarketItem[]>>('/markets', { params: { activeOnly: false } }),
        apiClient.get<ApiEnvelope<VillageItem[]>>('/locations/villages'),
      ]);
      setMarkets(mRes.data.data);
      setVillages(vRes.data.data);
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void load(); }, [load]);

  const createMarket = async () => {
    const v = villages.find((item) => item.id === Number(villageId));
    if (!name.trim() || !v || !address.trim()) return;
    try {
      await apiClient.post('/markets', {
        name,
        villageId: v.id,
        marketType: 'REGULATED_MANDI',
        address,
        latitude: v.latitude,
        longitude: v.longitude,
        operatingHours: '06:00 - 18:00',
      });
      setName('');
      setAddress('');
      showToast('Agricultural market added.', 'success');
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader title="Agricultural Markets" description="Regulated market yards and procurement depots used for shared transport routing." />
      <div className="bg-white border border-[#DDD9CC] rounded-lg p-5 grid grid-cols-1 sm:grid-cols-4 gap-3 items-end">
        <div>
          <label className={labelClass}>Market name</label>
          <input className={inputClass} value={name} onChange={(e) => setName(e.target.value)} />
        </div>
        <div>
          <label className={labelClass}>Village</label>
          <select className={inputClass} value={villageId} onChange={(e) => setVillageId(e.target.value ? Number(e.target.value) : '')}>
            <option value="">Select</option>
            {villages.map((v) => <option key={v.id} value={v.id}>{v.name} ({v.districtName})</option>)}
          </select>
        </div>
        <div>
          <label className={labelClass}>Address</label>
          <input className={inputClass} value={address} onChange={(e) => setAddress(e.target.value)} />
        </div>
        <button type="button" onClick={() => void createMarket()} className={primaryBtnClass}>Add Market</button>
      </div>
      {error && <ErrorBanner message={error} onRetry={() => void load()} />}
      {loading ? <SkeletonRows rows={4} /> : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {markets.map((m) => (
            <article key={m.id} className="bg-white border border-[#DDD9CC] rounded-lg p-5">
              <div className="flex items-start justify-between gap-2">
                <h3 className="font-display text-lg font-semibold">{m.name}</h3>
                <StatusBadge value={m.active ? 'VERIFIED' : 'SUSPENDED'} />
              </div>
              <p className="text-xs text-[#4E5A52] mt-1">{m.marketType.replaceAll('_', ' ')} · {m.villageName}, {m.districtName}</p>
              <p className="text-xs text-[#4E5A52] mt-1">{m.address}</p>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
