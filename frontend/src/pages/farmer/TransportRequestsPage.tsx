import { useCallback, useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { apiClient, extractApiError } from '../../lib/apiClient';
import { useToast } from '../../context/ToastContext';
import type {
  ApiEnvelope, FarmItem, MarketItem, TransportRequestItem, TransportTripPlanItem,
} from '../../types/api';
import {
  EmptyState, ErrorBanner, PageHeader, SkeletonRows, StatusBadge,
  dangerBtnClass, formatCurrency, inputClass, labelClass, primaryBtnClass, secondaryBtnClass,
} from '../../components/ui/Primitives';

interface FormValues {
  farmId: number;
  marketId: number;
  produceType: string;
  weightKg: number;
  pickupDate: string;
  deliveryDeadline: string;
  sharingAllowed: boolean;
}

export function TransportRequestsPage() {
  const { showToast } = useToast();
  const [farms, setFarms] = useState<FarmItem[]>([]);
  const [markets, setMarkets] = useState<MarketItem[]>([]);
  const [items, setItems] = useState<TransportRequestItem[]>([]);
  const [plans, setPlans] = useState<TransportTripPlanItem[]>([]);
  const [planMarketId, setPlanMarketId] = useState<number | ''>('');
  const [planStart, setPlanStart] = useState('');
  const [planEnd, setPlanEnd] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const form = useForm<FormValues>({ defaultValues: { sharingAllowed: true } });

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [reqRes, farmRes, mktRes] = await Promise.all([
        apiClient.get<ApiEnvelope<TransportRequestItem[]>>('/requests/transport/mine'),
        apiClient.get<ApiEnvelope<FarmItem[]>>('/farms'),
        apiClient.get<ApiEnvelope<MarketItem[]>>('/markets'),
      ]);
      setItems(reqRes.data.data);
      setFarms(farmRes.data.data);
      setMarkets(mktRes.data.data);
      if (mktRes.data.data[0] && !planMarketId) setPlanMarketId(mktRes.data.data[0].id);
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  }, [planMarketId]);

  useEffect(() => {
    void load();
  }, [load]);

  const onSubmit = async (values: FormValues) => {
    try {
      await apiClient.post('/requests/transport', {
        ...values,
        farmId: Number(values.farmId),
        marketId: Number(values.marketId),
        weightKg: Number(values.weightKg),
      });
      showToast('Transportation request posted.', 'success');
      form.reset({ sharingAllowed: true });
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  const runFfdPlanner = async () => {
    if (!planMarketId || !planStart || !planEnd) {
      showToast('Choose a market and pickup window to compute FFD plans.', 'error');
      return;
    }
    try {
      const res = await apiClient.post<ApiEnvelope<TransportTripPlanItem[]>>('/optimization/transport/plan', {
        marketId: Number(planMarketId),
        windowStart: planStart,
        windowEnd: planEnd,
      });
      setPlans(res.data.data);
      showToast(`Computed ${res.data.data.length} packed trip plan(s).`, 'info');
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  const createProposalFromPlan = async (plan: TransportTripPlanItem) => {
    try {
      await apiClient.post('/optimization/transport/cooperative-proposal', {
        vehicleId: plan.vehicleId,
        marketId: plan.marketId,
        transportationRequestIds: plan.pickups.map((p) => p.requestId),
        pickupDate: planStart,
      });
      showToast('Cooperative transport proposal created.', 'success');
      setPlans([]);
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  const cancel = async (id: number) => {
    try {
      await apiClient.post(`/requests/transport/${id}/cancel`);
      showToast('Transport request cancelled.', 'success');
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Transportation Requests"
        description="Schedule market deliveries and run First Fit Decreasing (FFD) bin packing to share cargo space."
      />

      <section className="bg-white border border-[#DDD9CC] rounded-lg p-6">
        <h2 className="font-display text-lg font-semibold text-[#1A211D]">Post transport request</h2>
        <form onSubmit={form.handleSubmit(onSubmit)} className="mt-4 space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
            <div>
              <label className={labelClass}>Farm</label>
              <select className={inputClass} {...form.register('farmId', { required: true })}>
                <option value="">Select farm</option>
                {farms.map((f) => <option key={f.id} value={f.id}>{f.farmName}</option>)}
              </select>
            </div>
            <div>
              <label className={labelClass}>Destination market</label>
              <select className={inputClass} {...form.register('marketId', { required: true })}>
                <option value="">Select market</option>
                {markets.map((m) => <option key={m.id} value={m.id}>{m.name} ({m.districtName})</option>)}
              </select>
            </div>
            <div>
              <label className={labelClass}>Produce</label>
              <input className={inputClass} placeholder="e.g., Paddy bags" {...form.register('produceType', { required: true })} />
            </div>
            <div>
              <label className={labelClass}>Cargo weight (kg)</label>
              <input type="number" step="1" min="1" className={inputClass} {...form.register('weightKg', { required: true })} />
            </div>
            <div>
              <label className={labelClass}>Pickup date</label>
              <input type="date" className={inputClass} {...form.register('pickupDate', { required: true })} />
            </div>
            <div>
              <label className={labelClass}>Delivery deadline</label>
              <input type="date" className={inputClass} {...form.register('deliveryDeadline', { required: true })} />
            </div>
          </div>
          <div className="flex items-center gap-2">
            <input id="tr-share" type="checkbox" {...form.register('sharingAllowed')} className="accent-[#143D2B]" />
            <label htmlFor="tr-share" className="text-sm">Allow shared FFD load packing</label>
          </div>
          <button type="submit" disabled={form.formState.isSubmitting} className={primaryBtnClass}>
            Post Transport Request
          </button>
        </form>
      </section>

      <section className="bg-[#EFECE3] border border-[#DDD9CC] rounded-lg p-6 space-y-4">
        <h2 className="font-display text-lg font-semibold text-[#1A211D]">FFD Shared Trip Planner</h2>
        <div className="grid grid-cols-1 sm:grid-cols-4 gap-3 items-end">
          <div>
            <label className={labelClass}>Market yard</label>
            <select className={inputClass} value={planMarketId} onChange={(e) => setPlanMarketId(e.target.value ? Number(e.target.value) : '')}>
              <option value="">Select market</option>
              {markets.map((m) => <option key={m.id} value={m.id}>{m.name}</option>)}
            </select>
          </div>
          <div>
            <label className={labelClass}>Window start</label>
            <input type="date" className={inputClass} value={planStart} onChange={(e) => setPlanStart(e.target.value)} />
          </div>
          <div>
            <label className={labelClass}>Window end</label>
            <input type="date" className={inputClass} value={planEnd} onChange={(e) => setPlanEnd(e.target.value)} />
          </div>
          <button type="button" onClick={() => void runFfdPlanner()} className={secondaryBtnClass}>
            Generate FFD Plan
          </button>
        </div>

        {plans.length > 0 && (
          <div className="space-y-4 pt-2">
            {plans.map((p) => (
              <div key={p.vehicleId} className="bg-white border border-[#DDD9CC] rounded-lg p-5 space-y-3">
                <div className="flex flex-wrap items-center justify-between gap-3">
                  <div>
                    <p className="font-mono text-xs text-[#4E5A52]">{p.vehicleRegistration} · {p.vehicleType.replaceAll('_', ' ')}</p>
                    <h3 className="font-display text-lg font-semibold">{p.marketName}</h3>
                  </div>
                  <button type="button" onClick={() => void createProposalFromPlan(p)} className={primaryBtnClass}>
                    Create Cooperative Proposal
                  </button>
                </div>
                <div className="grid grid-cols-2 sm:grid-cols-5 gap-3 text-xs border-y border-[#EFECE3] py-3 font-mono tabular-nums">
                  <div><span className="text-[#4E5A52] block">Capacity</span>{p.vehicleCapacityKg} kg</div>
                  <div><span className="text-[#4E5A52] block">Total cargo</span>{p.totalCargoWeightKg} kg</div>
                  <div><span className="text-[#4E5A52] block">Remaining</span>{p.remainingCapacityKg} kg</div>
                  <div><span className="text-[#4E5A52] block">Utilization</span>{p.utilizationPercent}%</div>
                  <div><span className="text-[#4E5A52] block">Total savings</span>{formatCurrency(p.totalSavings)}</div>
                </div>
                <ul className="space-y-1 text-xs">
                  {p.pickups.map((pk) => (
                    <li key={pk.requestId} className="flex justify-between gap-2">
                      <span>#{pk.pickupSequence} · {pk.farmerName} ({pk.farmName}, {pk.villageName}) — {pk.weightKg} kg</span>
                      <span className="font-mono tabular-nums">{formatCurrency(pk.costShare)} (save {formatCurrency(pk.estimatedSavings)})</span>
                    </li>
                  ))}
                </ul>
              </div>
            ))}
          </div>
        )}
      </section>

      {error && <ErrorBanner message={error} onRetry={() => void load()} />}
      {loading ? (
        <SkeletonRows rows={4} />
      ) : items.length === 0 ? (
        <EmptyState title="No transport requests posted" description="Submit a cargo request above to join shared market runs." />
      ) : (
        <div className="bg-white border border-[#DDD9CC] rounded-lg overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="bg-[#EFECE3] text-xs font-medium text-[#4E5A52] text-left">
              <tr>
                <th className="px-4 py-3">Farm</th>
                <th className="px-4 py-3">Market</th>
                <th className="px-4 py-3">Produce</th>
                <th className="px-4 py-3 text-right">Weight</th>
                <th className="px-4 py-3">Pickup</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#EFECE3]">
              {items.map((r) => (
                <tr key={r.id}>
                  <td className="px-4 py-3">{r.farmName}</td>
                  <td className="px-4 py-3">{r.marketName}</td>
                  <td className="px-4 py-3">{r.produceType}</td>
                  <td className="px-4 py-3 text-right font-mono tabular-nums">{r.weightKg} kg</td>
                  <td className="px-4 py-3 font-mono text-xs">{r.pickupDate}</td>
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
