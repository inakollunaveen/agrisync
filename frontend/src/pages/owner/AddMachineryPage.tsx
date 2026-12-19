import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { useNavigate } from 'react-router-dom';
import { apiClient, extractApiError } from '../../lib/apiClient';
import { useToast } from '../../context/ToastContext';
import { LocationCascadeSelect } from '../../components/LocationCascadeSelect';
import type { MachineryType, PricingUnit } from '../../types/api';
import { ErrorBanner, PageHeader, inputClass, labelClass, primaryBtnClass } from '../../components/ui/Primitives';

interface FormValues {
  name: string;
  machineryType: MachineryType;
  brandModel: string;
  registrationNumber: string;
  workingCapacityAcresPerHour: number;
  pricePerUnit: number;
  pricingUnit: PricingUnit;
  mobilizationCharge: number;
  compatibleCropsText: string;
  description: string;
}

export function AddMachineryPage() {
  const navigate = useNavigate();
  const { showToast } = useToast();
  const [villageId, setVillageId] = useState<number | undefined>();
  const [error, setError] = useState<string | null>(null);
  const form = useForm<FormValues>({
    defaultValues: { machineryType: 'TRACTOR', pricingUnit: 'PER_ACRE', mobilizationCharge: 0 },
  });

  const onSubmit = async (values: FormValues) => {
    setError(null);
    if (!villageId) {
      setError('Select the base village using the location dropdowns.');
      return;
    }
    const compatibleCrops = values.compatibleCropsText
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean);
    if (compatibleCrops.length === 0) {
      setError('Provide at least one compatible crop (comma-separated).');
      return;
    }
    try {
      await apiClient.post('/machinery', {
        name: values.name,
        machineryType: values.machineryType,
        brandModel: values.brandModel || undefined,
        registrationNumber: values.registrationNumber || undefined,
        workingCapacityAcresPerHour: Number(values.workingCapacityAcresPerHour),
        pricePerUnit: Number(values.pricePerUnit),
        pricingUnit: values.pricingUnit,
        mobilizationCharge: Number(values.mobilizationCharge),
        villageId,
        compatibleCrops,
        description: values.description || undefined,
      });
      showToast('Machinery submitted for admin verification.', 'success');
      navigate('/machinery-owner/machinery');
    } catch (err) {
      setError(extractApiError(err).message);
    }
  };

  return (
    <div>
      <PageHeader
        title="Add Machinery"
        description="New listings remain pending until approved by an administrator before appearing in farmer searches."
      />
      <div className="bg-white border border-[#DDD9CC] rounded-lg p-6 max-w-3xl">
        {error && <div className="mb-4"><ErrorBanner message={error} /></div>}
        <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className={labelClass}>Listing title</label>
              <input className={inputClass} placeholder="e.g., John Deere 5050D Tractor" {...form.register('name', { required: true })} />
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
              <label className={labelClass}>Brand &amp; model</label>
              <input className={inputClass} {...form.register('brandModel')} />
            </div>
            <div>
              <label className={labelClass}>Registration number (optional)</label>
              <input className={inputClass} {...form.register('registrationNumber')} />
            </div>
            <div>
              <label className={labelClass}>Working capacity (acres/hour)</label>
              <input type="number" step="0.1" min="0.1" className={inputClass} {...form.register('workingCapacityAcresPerHour', { required: true })} />
            </div>
            <div>
              <label className={labelClass}>Pricing unit</label>
              <select className={inputClass} {...form.register('pricingUnit')}>
                <option value="PER_ACRE">Per Acre</option>
                <option value="PER_HOUR">Per Hour</option>
              </select>
            </div>
            <div>
              <label className={labelClass}>Price per unit (INR)</label>
              <input type="number" step="1" min="1" className={inputClass} {...form.register('pricePerUnit', { required: true })} />
            </div>
            <div>
              <label className={labelClass}>Mobilization charge (INR)</label>
              <input type="number" step="1" min="0" className={inputClass} {...form.register('mobilizationCharge', { required: true })} />
            </div>
          </div>
          <div>
            <label className={labelClass}>Compatible crops (comma-separated)</label>
            <input className={inputClass} placeholder="Paddy, Maize, Cotton" {...form.register('compatibleCropsText', { required: true })} />
          </div>
          <div className="pt-2 border-t border-[#EFECE3]">
            <LocationCascadeSelect value={villageId} onChange={(id) => setVillageId(id)} required />
          </div>
          <div>
            <label className={labelClass}>Notes (optional)</label>
            <textarea rows={3} className={inputClass} {...form.register('description')} />
          </div>
          <button type="submit" disabled={form.formState.isSubmitting} className={primaryBtnClass}>
            Submit Machinery
          </button>
        </form>
      </div>
    </div>
  );
}
