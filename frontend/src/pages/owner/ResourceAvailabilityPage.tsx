import { useCallback, useEffect, useState } from 'react';
import { apiClient, extractApiError } from '../../lib/apiClient';
import { useToast } from '../../context/ToastContext';
import type { ApiEnvelope, AvailabilityWindow, MachineryItem, VehicleItem } from '../../types/api';
import {
  EmptyState, ErrorBanner, PageHeader, SkeletonRows, StatusBadge, inputClass, labelClass, primaryBtnClass,
} from '../../components/ui/Primitives';

export function ResourceAvailabilityPage({ kind }: { kind: 'machinery' | 'vehicles' }) {
  const { showToast } = useToast();
  const [resources, setResources] = useState<(MachineryItem | VehicleItem)[]>([]);
  const [selectedId, setSelectedId] = useState<number | ''>('');
  const [windows, setWindows] = useState<AvailabilityWindow[]>([]);
  const [from, setFrom] = useState('');
  const [to, setTo] = useState('');
  const [notes, setNotes] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadResources = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<(MachineryItem | VehicleItem)[]>>(`/${kind}/mine`);
      setResources(res.data.data);
      if (res.data.data[0] && !selectedId) {
        setSelectedId(res.data.data[0].id);
      }
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  }, [kind, selectedId]);

  const loadWindows = useCallback(async (id: number) => {
    try {
      const res = await apiClient.get<ApiEnvelope<AvailabilityWindow[]>>(`/${kind}/${id}/availability`);
      setWindows(res.data.data);
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  }, [kind, showToast]);

  useEffect(() => {
    void loadResources();
  }, [loadResources]);

  useEffect(() => {
    if (selectedId) void loadWindows(Number(selectedId));
  }, [selectedId, loadWindows]);

  const addWindow = async () => {
    if (!selectedId || !from || !to) {
      showToast('Select a resource and date range.', 'error');
      return;
    }
    try {
      await apiClient.post(`/${kind}/${selectedId}/availability`, {
        availableFrom: from,
        availableTo: to,
        notes: notes.trim() || undefined,
      });
      setFrom('');
      setTo('');
      setNotes('');
      showToast('Availability window added.', 'success');
      await loadWindows(Number(selectedId));
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  return (
    <div>
      <PageHeader
        title="Availability Windows"
        description={`Publish open booking dates for your ${kind === 'machinery' ? 'agricultural machinery' : 'transport vehicles'}.`}
      />
      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void loadResources()} /></div>}
      {loading ? (
        <SkeletonRows rows={3} />
      ) : resources.length === 0 ? (
        <EmptyState
          title={`No ${kind} found`}
          description={`Add a ${kind === 'machinery' ? 'machine' : 'vehicle'} before managing open dates.`}
        />
      ) : (
        <div className="space-y-6">
          <div className="bg-white border border-[#DDD9CC] rounded-lg p-5 space-y-4">
            <div className="grid grid-cols-1 sm:grid-cols-4 gap-3 items-end">
              <div>
                <label className={labelClass}>Resource</label>
                <select className={inputClass} value={selectedId} onChange={(e) => setSelectedId(Number(e.target.value))}>
                  {resources.map((r) => (
                    <option key={r.id} value={r.id}>
                      {'name' in r ? r.name : r.registrationNumber}
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label className={labelClass}>Available from</label>
                <input type="date" className={inputClass} value={from} onChange={(e) => setFrom(e.target.value)} />
              </div>
              <div>
                <label className={labelClass}>Available to</label>
                <input type="date" className={inputClass} value={to} onChange={(e) => setTo(e.target.value)} />
              </div>
              <button type="button" onClick={() => void addWindow()} className={primaryBtnClass}>
                Add Window
              </button>
            </div>
            <input className={inputClass} placeholder="Notes (optional)" value={notes} onChange={(e) => setNotes(e.target.value)} />
          </div>

          {windows.length === 0 ? (
            <EmptyState title="No windows published" description="Add a date range above so farmers can book this resource." />
          ) : (
            <div className="bg-white border border-[#DDD9CC] rounded-lg overflow-hidden">
              <table className="w-full text-sm">
                <thead className="bg-[#EFECE3] text-xs text-[#4E5A52] text-left">
                  <tr>
                    <th className="px-4 py-3">From</th>
                    <th className="px-4 py-3">To</th>
                    <th className="px-4 py-3">Notes</th>
                    <th className="px-4 py-3">State</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-[#EFECE3]">
                  {windows.map((w) => (
                    <tr key={w.id}>
                      <td className="px-4 py-3 font-mono text-xs">{w.availableFrom}</td>
                      <td className="px-4 py-3 font-mono text-xs">{w.availableTo}</td>
                      <td className="px-4 py-3 text-[#4E5A52]">{w.notes || '—'}</td>
                      <td className="px-4 py-3"><StatusBadge value={w.booked ? 'BOOKED' : 'OPEN'} /></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
