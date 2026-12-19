import { useCallback, useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { Pencil, Plus, Trash2 } from 'lucide-react';
import { apiClient, extractApiError } from '../../lib/apiClient';
import { useToast } from '../../context/ToastContext';
import type { ApiEnvelope, FarmItem, RoadAccessibility } from '../../types/api';
import { LocationCascadeSelect } from '../../components/LocationCascadeSelect';
import {
  ConfirmModal, EmptyState, ErrorBanner, PageHeader, SkeletonRows,
  dangerBtnClass, inputClass, labelClass, primaryBtnClass, secondaryBtnClass,
} from '../../components/ui/Primitives';

interface FarmFormValues {
  farmName: string;
  cropType: string;
  acreage: number;
  roadAccessibility: RoadAccessibility;
  surveyNumber: string;
  soilType: string;
  irrigationSource: string;
  sharingAllowed: boolean;
  notes: string;
}

export function MyFarmsPage() {
  const { showToast } = useToast();
  const [farms, setFarms] = useState<FarmItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [showForm, setShowForm] = useState(false);
  const [editing, setEditing] = useState<FarmItem | null>(null);
  const [villageId, setVillageId] = useState<number | undefined>();
  const [deleteTarget, setDeleteTarget] = useState<FarmItem | null>(null);
  const [deleting, setDeleting] = useState(false);

  const form = useForm<FarmFormValues>({
    defaultValues: { roadAccessibility: 'PAVED_ALL_WEATHER', sharingAllowed: true },
  });

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<FarmItem[]>>('/farms');
      setFarms(res.data.data);
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  const openCreate = () => {
    setEditing(null);
    setVillageId(undefined);
    form.reset({
      farmName: '',
      cropType: '',
      acreage: 1,
      roadAccessibility: 'PAVED_ALL_WEATHER',
      surveyNumber: '',
      soilType: '',
      irrigationSource: '',
      sharingAllowed: true,
      notes: '',
    });
    setShowForm(true);
  };

  const openEdit = (farm: FarmItem) => {
    setEditing(farm);
    setVillageId(farm.villageId);
    form.reset({
      farmName: farm.farmName,
      cropType: farm.cropType,
      acreage: farm.acreage,
      roadAccessibility: farm.roadAccessibility,
      surveyNumber: farm.surveyNumber ?? '',
      soilType: farm.soilType ?? '',
      irrigationSource: farm.irrigationSource ?? '',
      sharingAllowed: farm.sharingAllowed,
      notes: farm.notes ?? '',
    });
    setShowForm(true);
  };

  const onSubmit = async (values: FarmFormValues) => {
    if (!villageId) {
      showToast('Please select a village using the cascading location dropdowns.', 'error');
      return;
    }
    try {
      const payload = { ...values, acreage: Number(values.acreage), villageId };
      if (editing) {
        await apiClient.put(`/farms/${editing.id}`, payload);
        showToast('Farm updated.', 'success');
      } else {
        await apiClient.post('/farms', payload);
        showToast('Farm added.', 'success');
      }
      setShowForm(false);
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  const confirmDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await apiClient.delete(`/farms/${deleteTarget.id}`);
      showToast('Farm removed.', 'success');
      setDeleteTarget(null);
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div>
      <PageHeader
        title="My Farms"
        description="Register your plots with crop type, acreage, road accessibility, and cooperative sharing preferences."
        actions={
          <button type="button" onClick={openCreate} className={primaryBtnClass}>
            <Plus className="w-4 h-4" />
            Add Farm
          </button>
        }
      />

      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void load()} /></div>}

      {showForm && (
        <section className="mb-6 bg-white border border-[#DDD9CC] rounded-lg p-6">
          <h2 className="font-display text-xl font-semibold text-[#1A211D]">
            {editing ? `Edit ${editing.farmName}` : 'Add a farm'}
          </h2>
          <form onSubmit={form.handleSubmit(onSubmit)} className="mt-4 space-y-4">
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              <div>
                <label className={labelClass}>Farm name</label>
                <input className={inputClass} {...form.register('farmName', { required: 'Farm name is required.' })} />
              </div>
              <div>
                <label className={labelClass}>Crop type</label>
                <input className={inputClass} placeholder="e.g., Paddy, Cotton, Chilli" {...form.register('cropType', { required: 'Crop type is required.' })} />
              </div>
              <div>
                <label className={labelClass}>Acreage</label>
                <input type="number" step="0.01" min="0.1" className={inputClass} {...form.register('acreage', { required: true, min: 0.1 })} />
              </div>
              <div>
                <label className={labelClass}>Road accessibility</label>
                <select className={inputClass} {...form.register('roadAccessibility')}>
                  <option value="PAVED_ALL_WEATHER">Paved All-Weather</option>
                  <option value="PAVED_SINGLE_LANE">Paved Single Lane</option>
                  <option value="GRAVEL_SEASONAL">Gravel Seasonal</option>
                  <option value="UNPAVED_DRY_ONLY">Unpaved Dry Only</option>
                </select>
              </div>
              <div>
                <label className={labelClass}>Survey number (optional)</label>
                <input className={inputClass} {...form.register('surveyNumber')} />
              </div>
              <div>
                <label className={labelClass}>Irrigation source (optional)</label>
                <input className={inputClass} {...form.register('irrigationSource')} />
              </div>
            </div>

            <div className="pt-2 border-t border-[#EFECE3]">
              <LocationCascadeSelect value={villageId} onChange={(id) => setVillageId(id)} required />
            </div>

            <div className="flex items-center gap-2">
              <input id="farm-sharing" type="checkbox" {...form.register('sharingAllowed')} className="accent-[#143D2B]" />
              <label htmlFor="farm-sharing" className="text-sm text-[#1A211D]">
                Allow nearby cooperative machinery and transport sharing
              </label>
            </div>

            <div className="flex items-center gap-2.5">
              <button type="submit" disabled={form.formState.isSubmitting} className={primaryBtnClass}>
                {editing ? 'Save Changes' : 'Create Farm'}
              </button>
              <button type="button" onClick={() => setShowForm(false)} className={secondaryBtnClass}>
                Cancel
              </button>
            </div>
          </form>
        </section>
      )}

      {loading ? (
        <SkeletonRows rows={4} />
      ) : farms.length === 0 ? (
        <EmptyState
          title="No farms registered yet"
          description="Add your first farm plot so you can search verified machinery and coordinate shared transport."
          action={<button type="button" onClick={openCreate} className={primaryBtnClass}>Add First Farm</button>}
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {farms.map((farm) => (
            <article key={farm.id} className="bg-white border border-[#DDD9CC] rounded-lg p-5 flex flex-col justify-between gap-4">
              <div>
                <div className="flex items-start justify-between gap-3">
                  <h3 className="font-display text-lg font-semibold text-[#1A211D]">{farm.farmName}</h3>
                  <span className="font-mono tabular-nums text-sm font-medium text-[#143D2B]">
                    {farm.acreage} ac
                  </span>
                </div>
                <p className="mt-1 text-xs text-[#4E5A52]">
                  {farm.cropType} · {farm.villageName}, {farm.mandalName}, {farm.districtName}
                </p>
                <p className="mt-2 text-xs text-[#4E5A52]">
                  Road: {farm.roadAccessibility.replaceAll('_', ' ')} · Sharing {farm.sharingAllowed ? 'enabled' : 'disabled'}
                </p>
              </div>
              <div className="flex items-center gap-2 pt-3 border-t border-[#EFECE3]">
                <button type="button" onClick={() => openEdit(farm)} className={secondaryBtnClass}>
                  <Pencil className="w-3.5 h-3.5" />
                  Edit
                </button>
                <button type="button" onClick={() => setDeleteTarget(farm)} className={dangerBtnClass}>
                  <Trash2 className="w-3.5 h-3.5" />
                  Delete
                </button>
              </div>
            </article>
          ))}
        </div>
      )}

      <ConfirmModal
        open={Boolean(deleteTarget)}
        title="Delete farm?"
        description={`Remove "${deleteTarget?.farmName}" from your account. Farms linked to active bookings cannot be deleted.`}
        confirmLabel="Delete Farm"
        busy={deleting}
        onCancel={() => setDeleteTarget(null)}
        onConfirm={() => void confirmDelete()}
      />
    </div>
  );
}
