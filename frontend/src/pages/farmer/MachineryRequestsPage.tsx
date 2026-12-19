import { useCallback, useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { apiClient, extractApiError } from '../../lib/apiClient';
import { useToast } from '../../context/ToastContext';
import type { ApiEnvelope, FarmItem, MachineryRequestItem, MachineryType } from '../../types/api';
import {
  EmptyState, ErrorBanner, PageHeader, SkeletonRows, StatusBadge,
  dangerBtnClass, inputClass, labelClass, primaryBtnClass,
} from '../../components/ui/Primitives';

interface FormValues {
  farmId: number;
  machineryType: MachineryType;
  cropType: string;
  acreage: number;
  preferredStartDate: string;
  preferredEndDate: string;
  deadlineDate: string;
  sharingAllowed: boolean;
  notes: string;
}

export function MachineryRequestsPage() {
  const { showToast } = useToast();
  const [farms, setFarms] = useState<FarmItem[]>([]);
  const [items, setItems] = useState<MachineryRequestItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const form = useForm<FormValues>({ defaultValues: { machineryType: 'TRACTOR', sharingAllowed: true } });

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [reqRes, farmRes] = await Promise.all([
        apiClient.get<ApiEnvelope<MachineryRequestItem[]>>('/requests/machinery/mine'),
        apiClient.get<ApiEnvelope<FarmItem[]>>('/farms'),
      ]);
      setItems(reqRes.data.data);
      setFarms(farmRes.data.data);
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  const onSubmit = async (values: FormValues) => {
    try {
      await apiClient.post('/requests/machinery', {
        ...values,
        farmId: Number(values.farmId),
        acreage: Number(values.acreage),
      });
      showToast('Machinery request posted.', 'success');
      form.reset({ machineryType: 'TRACTOR', sharingAllowed: true });
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  const cancel = async (id: number) => {
    try {
      await apiClient.post(`/requests/machinery/${id}/cancel`);
      showToast('Request cancelled.', 'success');
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Machinery Requests"
        description="Post upcoming equipment needs so AgriSync can include your farm in EDF cooperative schedules."
      />

      <section className="bg-white border border-[#DDD9CC] rounded-lg p-6">
        <h2 className="font-display text-lg font-semibold text-[#1A211D]">New machinery request</h2>
        <form onSubmit={form.handleSubmit(onSubmit)} className="mt-4 space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            <div>
              <label className={labelClass}>Farm</label>
              <select className={inputClass} {...form.register('farmId', { required: true })}>
                <option value="">Select farm</option>
                {farms.map((f) => <option key={f.id} value={f.id}>{f.farmName}</option>)}
              </select>
            </div>
            <div>
              <label className={labelClass}>Machinery type</label>
              <select className={inputClass} {...form.register('machineryType')}>
                {['TRACTOR', 'HARVESTER', 'ROTAVATOR', 'SEED_DRILL', 'SPRAYER', 'THRESHER'].map((t) => (
                  <option key={t} value={t}>{t.replaceAll('_', ' ')}</option>
                ))}
              </select>
            </div>
            <div>
              <label className={labelClass}>Crop</label>
              <input className={inputClass} {...form.register('cropType', { required: true })} />
            </div>
            <div>
              <label className={labelClass}>Acreage</label>
              <input type="number" step="0.01" className={inputClass} {...form.register('acreage', { required: true })} />
            </div>
            <div>
              <label className={labelClass}>Preferred start</label>
              <input type="date" className={inputClass} {...form.register('preferredStartDate', { required: true })} />
            </div>
            <div>
              <label className={labelClass}>Preferred end</label>
              <input type="date" className={inputClass} {...form.register('preferredEndDate', { required: true })} />
            </div>
            <div>
              <label className={labelClass}>Completion deadline</label>
              <input type="date" className={inputClass} {...form.register('deadlineDate', { required: true })} />
            </div>
            <div className="flex items-center gap-2 pt-6">
              <input id="mr-share" type="checkbox" {...form.register('sharingAllowed')} className="accent-[#143D2B]" />
              <label htmlFor="mr-share" className="text-sm">Allow cooperative sharing</label>
            </div>
          </div>
          <button type="submit" disabled={form.formState.isSubmitting} className={primaryBtnClass}>
            Post Request
          </button>
        </form>
      </section>

      {error && <ErrorBanner message={error} onRetry={() => void load()} />}

      {loading ? (
        <SkeletonRows rows={4} />
      ) : items.length === 0 ? (
        <EmptyState title="No machinery requests yet" description="Post a request above to match with verified local owners." />
      ) : (
        <div className="bg-white border border-[#DDD9CC] rounded-lg overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="bg-[#EFECE3] text-xs font-medium text-[#4E5A52] text-left">
              <tr>
                <th className="px-4 py-3">Farm</th>
                <th className="px-4 py-3">Machinery</th>
                <th className="px-4 py-3">Crop</th>
                <th className="px-4 py-3 text-right">Acreage</th>
                <th className="px-4 py-3">Deadline</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#EFECE3]">
              {items.map((r) => (
                <tr key={r.id}>
                  <td className="px-4 py-3">{r.farmName} · <span className="text-[#4E5A52]">{r.villageName}</span></td>
                  <td className="px-4 py-3">{r.machineryType.replaceAll('_', ' ')}</td>
                  <td className="px-4 py-3">{r.cropType}</td>
                  <td className="px-4 py-3 text-right font-mono tabular-nums">{r.acreage} ac</td>
                  <td className="px-4 py-3 font-mono text-xs">{r.deadlineDate}</td>
                  <td className="px-4 py-3"><StatusBadge value={r.status} /></td>
                  <td className="px-4 py-3 text-right">
                    {r.status === 'OPEN' && (
                      <button type="button" onClick={() => void cancel(r.id)} className={dangerBtnClass}>
                        Cancel
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
