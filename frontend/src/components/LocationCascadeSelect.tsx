import { useEffect, useState } from 'react';
import { apiClient } from '../lib/apiClient';
import type { ApiEnvelope, DistrictItem, MandalItem, StateItem, VillageItem } from '../types/api';
import { inputClass, labelClass } from './ui/Primitives';

interface Props {
  value?: number | '';
  onChange: (villageId: number | undefined, village?: VillageItem) => void;
  required?: boolean;
  labelPrefix?: string;
}

export function LocationCascadeSelect({ value, onChange, required = false, labelPrefix = '' }: Props) {
  const [states, setStates] = useState<StateItem[]>([]);
  const [districts, setDistricts] = useState<DistrictItem[]>([]);
  const [mandals, setMandals] = useState<MandalItem[]>([]);
  const [villages, setVillages] = useState<VillageItem[]>([]);

  const [stateId, setStateId] = useState<number | ''>('');
  const [districtId, setDistrictId] = useState<number | ''>('');
  const [mandalId, setMandalId] = useState<number | ''>('');
  const [loadError, setLoadError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    apiClient
      .get<ApiEnvelope<StateItem[]>>('/locations/states')
      .then((res) => {
        if (!active) return;
        setStates(res.data.data);
        setLoadError(null);
      })
      .catch(() => {
        if (active) setLoadError('Locations unavailable — backend not connected.');
      });
    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    if (!stateId) {
      setDistricts([]);
      setDistrictId('');
      return;
    }
    apiClient
      .get<ApiEnvelope<DistrictItem[]>>('/locations/districts', { params: { stateId } })
      .then((res) => setDistricts(res.data.data))
      .catch(() => setDistricts([]));
  }, [stateId]);

  useEffect(() => {
    if (!districtId) {
      setMandals([]);
      setMandalId('');
      return;
    }
    apiClient
      .get<ApiEnvelope<MandalItem[]>>('/locations/mandals', { params: { districtId } })
      .then((res) => setMandals(res.data.data))
      .catch(() => setMandals([]));
  }, [districtId]);

  useEffect(() => {
    if (!mandalId) {
      setVillages([]);
      return;
    }
    apiClient
      .get<ApiEnvelope<VillageItem[]>>('/locations/villages', { params: { mandalId } })
      .then((res) => setVillages(res.data.data))
      .catch(() => setVillages([]));
  }, [mandalId]);

  return (
    <div className="space-y-3">
      {loadError && <p className="text-xs text-[#9E2626]">{loadError}</p>}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
        <div>
          <label className={labelClass}>{labelPrefix}State</label>
          <select
            className={inputClass}
            value={stateId}
            onChange={(e) => {
              setStateId(e.target.value ? Number(e.target.value) : '');
              setDistrictId('');
              setMandalId('');
              onChange(undefined);
            }}
          >
            <option value="">Select state</option>
            {states.map((s) => (
              <option key={s.id} value={s.id}>{s.name}</option>
            ))}
          </select>
        </div>

        <div>
          <label className={labelClass}>{labelPrefix}District</label>
          <select
            className={inputClass}
            value={districtId}
            disabled={!stateId}
            onChange={(e) => {
              setDistrictId(e.target.value ? Number(e.target.value) : '');
              setMandalId('');
              onChange(undefined);
            }}
          >
            <option value="">Select district</option>
            {districts.map((d) => (
              <option key={d.id} value={d.id}>{d.name}</option>
            ))}
          </select>
        </div>

        <div>
          <label className={labelClass}>{labelPrefix}Mandal</label>
          <select
            className={inputClass}
            value={mandalId}
            disabled={!districtId}
            onChange={(e) => {
              setMandalId(e.target.value ? Number(e.target.value) : '');
              onChange(undefined);
            }}
          >
            <option value="">Select mandal</option>
            {mandals.map((m) => (
              <option key={m.id} value={m.id}>{m.name}</option>
            ))}
          </select>
        </div>

        <div>
          <label className={labelClass}>{labelPrefix}Village</label>
          <select
            className={inputClass}
            value={value ?? ''}
            required={required}
            disabled={!mandalId}
            onChange={(e) => {
              const id = e.target.value ? Number(e.target.value) : undefined;
              const match = villages.find((v) => v.id === id);
              onChange(id, match);
            }}
          >
            <option value="">Select village</option>
            {villages.map((v) => (
              <option key={v.id} value={v.id}>{v.name}</option>
            ))}
          </select>
        </div>
      </div>
    </div>
  );
}
