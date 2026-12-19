import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { useNavigate } from 'react-router-dom';
import { apiClient, extractApiError } from '../../lib/apiClient';
import { useToast } from '../../context/ToastContext';
import { LocationCascadeSelect } from '../../components/LocationCascadeSelect';
import type { VehicleType } from '../../types/api';
import { ErrorBanner, PageHeader, inputClass, labelClass, primaryBtnClass } from '../../components/ui/Primitives';

interface FormValues {
  registrationNumber: string;
  vehicleType: VehicleType;
  brandModel: string;
  payloadCapacityKg: number;
  perTripCharge: number;
}

export function AddVehiclePage() {
  const navigate = useNavigate();
  const { showToast } = useToast();
  const [villageId, setVillageId] = useState<number | undefined>();
  const [error, setError] = useState<string | null>(null);
  const form = useForm<FormValues>({ defaultValues: { vehicleType: 'LIGHT_TRUCK' } });

  const onSubmit = async (values: FormValues) => {
    setError(null);
    if (!villageId) {
      setError('Select a base village using the cascading dropdowns.');
      return;
    }
    try {
      await apiClient.post('/vehicles', {
        ...values,
        payloadCapacityKg: Number(values.payloadCapacityKg),
        perTripCharge: Number(values.perTripCharge),
        baseVillageId: villageId,
      });
      showToast('Vehicle submitted for admin verification.', 'success');
      navigate('/vehicle-owner/vehicles');
    } catch (err) {
      setError(extractApiError(err).message);
    }
  };

  return (
    <div>
      <PageHeader
        title="Add Vehicle"
        description="Register payload limits accurately. The FFD bin-packing engine never assigns cargo exceeding this limit."
      />
      <div className="bg-white border border-[#DDD9CC] rounded-lg p-6 max-w-3xl">
        {error && <div className="mb-4"><ErrorBanner message={error} /></div>}
        <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className={labelClass}>Registration number</label>
              <input className={inputClass} placeholder="AP 39 XX 1234" {...form.register('registrationNumber', { required: true })} />
            </div>
            <div>
              <label className={labelClass}>Vehicle type</label>
              <select className={inputClass} {...form.register('vehicleType')}>
                {['MINI_TRUCK', 'PICKUP_VAN', 'LIGHT_TRUCK', 'MEDIUM_TRUCK', 'HEAVY_LORRY', 'TRACTOR_TROLLEY'].map((t) => (
                  <option key={t} value={t}>{t.replaceAll('_', ' ')}</option>
                ))}
              </select>
            </div>
            <div>
              <label className={labelClass}>Brand &amp; model</label>
              <input className={inputClass} {...form.register('brandModel')} />
            </div>
            <div>
              <label className={labelClass}>Payload capacity (kg)</label>
              <input type="number" step="50" min="100" className={inputClass} {...form.register('payloadCapacityKg', { required: true })} />
            </div>
            <div>
              <label className={labelClass}>Per-trip charge (INR)</label>
              <input type="number" step="10" min="1" className={inputClass} {...form.register('perTripCharge', { required: true })} />
            </div>
          </div>
          <div className="pt-2 border-t border-[#EFECE3]">
            <LocationCascadeSelect value={villageId} onChange={(id) => setVillageId(id)} required labelPrefix="Base " />
          </div>
          <button type="submit" disabled={form.formState.isSubmitting} className={primaryBtnClass}>
            Submit Vehicle
          </button>
        </form>
      </div>
    </div>
  );
}
