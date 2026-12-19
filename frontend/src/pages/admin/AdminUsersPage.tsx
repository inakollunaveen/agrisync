import { useCallback, useEffect, useState } from 'react';
import { apiClient, extractApiError } from '../../lib/apiClient';
import { useToast } from '../../context/ToastContext';
import type { ApiEnvelope, PagedResponse, RoleName, UserProfile } from '../../types/api';
import {
  EmptyState, ErrorBanner, PageHeader, SkeletonRows, StatusBadge,
  dangerBtnClass, inputClass, secondaryBtnClass,
} from '../../components/ui/Primitives';

export function AdminUsersPage() {
  const { showToast } = useToast();
  const [data, setData] = useState<PagedResponse<UserProfile> | null>(null);
  const [role, setRole] = useState<RoleName | ''>('');
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<PagedResponse<UserProfile>>>('/admin/users', {
        params: { role: role || undefined, search: search.trim() || undefined },
      });
      setData(res.data.data);
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  }, [role, search]);

  useEffect(() => {
    void load();
  }, [load]);

  const toggleSuspend = async (u: UserProfile) => {
    try {
      await apiClient.post(`/admin/users/${u.id}/status`, {
        active: u.suspended,
        suspended: !u.suspended,
      });
      showToast(u.suspended ? 'User restored.' : 'User suspended and tokens revoked.', 'success');
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  return (
    <div>
      <PageHeader title="User Management" description="Search accounts by role and suspend or restore access." />
      <div className="flex flex-wrap gap-3 mb-5">
        <input className={`${inputClass} max-w-xs`} placeholder="Search name or email..." value={search} onChange={(e) => setSearch(e.target.value)} />
        <select className={`${inputClass} max-w-[200px]`} value={role} onChange={(e) => setRole(e.target.value as RoleName | '')}>
          <option value="">All roles</option>
          <option value="FARMER">Farmer</option>
          <option value="MACHINERY_OWNER">Machinery Owner</option>
          <option value="VEHICLE_OWNER">Vehicle Owner</option>
          <option value="ADMIN">Admin</option>
        </select>
      </div>
      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void load()} /></div>}
      {loading ? <SkeletonRows rows={5} /> : !data || data.content.length === 0 ? (
        <EmptyState title="No users matched" description="Try clearing the search query or role filter." />
      ) : (
        <div className="bg-white border border-[#DDD9CC] rounded-lg overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="bg-[#EFECE3] text-xs font-medium text-[#4E5A52] text-left">
              <tr>
                <th className="px-4 py-3">Name</th>
                <th className="px-4 py-3">Email</th>
                <th className="px-4 py-3">Role</th>
                <th className="px-4 py-3">State</th>
                <th className="px-4 py-3 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#EFECE3]">
              {data.content.map((u) => (
                <tr key={u.id}>
                  <td className="px-4 py-3 font-medium">{u.fullName}</td>
                  <td className="px-4 py-3 text-[#4E5A52]">{u.email}</td>
                  <td className="px-4 py-3 text-xs">{u.role.replaceAll('_', ' ')}</td>
                  <td className="px-4 py-3"><StatusBadge value={u.suspended ? 'SUSPENDED' : 'VERIFIED'} /></td>
                  <td className="px-4 py-3 text-right">
                    {u.role !== 'ADMIN' && (
                      <button type="button" onClick={() => void toggleSuspend(u)} className={u.suspended ? secondaryBtnClass : dangerBtnClass}>
                        {u.suspended ? 'Restore' : 'Suspend'}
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
