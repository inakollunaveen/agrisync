import { useEffect, useState } from 'react';
import { apiClient, extractApiError } from '../../lib/apiClient';
import { useToast } from '../../context/ToastContext';
import type { ApiEnvelope, FarmItem, MachineryItem, MachineryType } from '../../types/api';
import {
  EmptyState, ErrorBanner, PageHeader, SkeletonRows, StatusBadge,
  formatCurrency, inputClass, labelClass, primaryBtnClass,
} from '../../components/ui/Primitives';

const TYPES: (MachineryType | '')[] = ['', 'TRACTOR', 'HARVESTER', 'ROTAVATOR', 'SEED_DRILL', 'SPRAYER', 'THRESHER'];

export function FindMachineryPage() {
  const { showToast } = useToast();
  const [farms, setFarms] = useState<FarmItem[]>([]);
  const [items, setItems] = useState<MachineryItem[]>([]);
  const [selectedFarmId, setSelectedFarmId] = useState<number | ''>('');
  const [type, setType] = useState<MachineryType | ''>('');
  const [cropType, setCropType] = useState('');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [bookingBusy, setBookingBusy] = useState<number | null>(null);

  const search = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<MachineryItem[]>>('/machinery/search', {
        params: {
          type: type || undefined,
          cropType: cropType.trim() || undefined,
          startDate: startDate || undefined,
          endDate: endDate || undefined,
        },
      });
      setItems(res.data.data);
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    apiClient.get<ApiEnvelope<FarmItem[]>>('/farms')
      .then((res) => {
        setFarms(res.data.data);
        if (res.data.data[0]) setSelectedFarmId(res.data.data[0].id);
      })
      .catch(() => {});
    void search();
  }, []);

  const requestBooking = async (m: MachineryItem) => {
    if (!selectedFarmId || !startDate || !endDate) {
      showToast('Select your farm, start date, and end date before requesting a booking.', 'error');
      return;
    }
    const farm = farms.find((f) => f.id === selectedFarmId);
    setBookingBusy(m.id);
    try {
      await apiClient.post('/bookings/direct', {
        bookingType: 'MACHINERY',
        machineryId: m.id,
        farmId: selectedFarmId,
        startDate,
        endDate,
        acreage: farm?.acreage ?? 1,
      });
      showToast('Booking proposal sent to machinery owner.', 'success');
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    } finally {
      setBookingBusy(null);
    }
  };

  return (
    <div>
      <PageHeader
        title="Find Machinery"
        description="Search verified and available equipment with transparent rental and mobilization charges."
      />

      <div className="bg-white border border-[#DDD9CC] rounded-lg p-5 mb-6">
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-3">
          <div>
            <label className={labelClass}>Type</label>
            <select className={inputClass} value={type} onChange={(e) => setType(e.target.value as MachineryType | '')}>
              <option value="">All types</option>
              {TYPES.filter(Boolean).map((t) => (
                <option key={t} value={t}>{t.replaceAll('_', ' ')}</option>
              ))}
            </select>
          </div>
          <div>
            <label className={labelClass}>Crop compatibility</label>
            <input className={inputClass} placeholder="e.g., Paddy" value={cropType} onChange={(e) => setCropType(e.target.value)} />
          </div>
          <div>
            <label className={labelClass}>Start date</label>
            <input type="date" className={inputClass} value={startDate} onChange={(e) => setStartDate(e.target.value)} />
          </div>
          <div>
            <label className={labelClass}>End date</label>
            <input type="date" className={inputClass} value={endDate} onChange={(e) => setEndDate(e.target.value)} />
          </div>
          <div>
            <label className={labelClass}>For farm</label>
            <select className={inputClass} value={selectedFarmId} onChange={(e) => setSelectedFarmId(e.target.value ? Number(e.target.value) : '')}>
              <option value="">Select farm</option>
              {farms.map((f) => <option key={f.id} value={f.id}>{f.farmName} ({f.acreage} ac)</option>)}
            </select>
          </div>
        </div>
        <div className="mt-4">
          <button type="button" onClick={() => void search()} className={primaryBtnClass}>
            Search Verified Machinery
          </button>
        </div>
      </div>

      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void search()} /></div>}

      {loading ? (
        <SkeletonRows rows={4} />
      ) : items.length === 0 ? (
        <EmptyState
          title="No verified machinery matched"
          description="Only admin-verified machinery with open availability windows appear here."
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
          {items.map((m) => (
            <article key={m.id} className="bg-white border border-[#DDD9CC] rounded-lg p-5 flex flex-col justify-between gap-4">
              <div>
                <div className="flex items-start justify-between gap-2">
                  <p className="text-xs text-[#4E5A52]">{m.machineryType.replaceAll('_', ' ')}</p>
                  <StatusBadge value={m.verificationStatus} />
                </div>
                <h3 className="mt-1.5 font-display text-lg font-semibold text-[#1A211D]">{m.name}</h3>
                <p className="text-xs text-[#4E5A52] mt-1">{m.villageName}, {m.districtName} · Owner: {m.ownerName}</p>
                <div className="mt-4 space-y-1 text-sm border-t border-[#EFECE3] pt-3">
                  <div className="flex justify-between">
                    <span className="text-[#4E5A52]">Rate</span>
                    <span className="font-mono tabular-nums font-medium">
                      {formatCurrency(m.pricePerUnit)} / {m.pricingUnit === 'PER_ACRE' ? 'acre' : 'hr'}
                    </span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-[#4E5A52]">Mobilization</span>
                    <span className="font-mono tabular-nums">{formatCurrency(m.mobilizationCharge)}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-[#4E5A52]">Capacity</span>
                    <span className="font-mono tabular-nums">{m.workingCapacityAcresPerHour} ac/hr</span>
                  </div>
                </div>
                {m.compatibleCrops.length > 0 && (
                  <p className="mt-3 text-xs text-[#4E5A52]">Crops: {m.compatibleCrops.join(', ')}</p>
                )}
              </div>
              <button
                type="button"
                disabled={bookingBusy === m.id}
                onClick={() => void requestBooking(m)}
                className={`${primaryBtnClass} w-full`}
              >
                {bookingBusy === m.id ? 'Submitting...' : 'Request Booking'}
              </button>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
