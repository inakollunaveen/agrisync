import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { apiClient, extractApiError } from '../../lib/apiClient';
import type { ApiEnvelope, AuthResponse, UserProfile } from '../../types/api';
import { LocationCascadeSelect } from '../../components/LocationCascadeSelect';
import { ErrorBanner, PageHeader, inputClass, labelClass, primaryBtnClass } from '../../components/ui/Primitives';

interface ProfileForm {
  fullName: string;
  phone: string;
  addressLine: string;
  organizationName: string;
  preferredLanguage: string;
}

interface PasswordForm {
  currentPassword: string;
  newPassword: string;
}

export function ProfilePage() {
  const { user, refreshUser, updateSessionToken } = useAuth();
  const { showToast } = useToast();
  const [villageId, setVillageId] = useState<number | undefined>(user?.villageId);
  const [profileErr, setProfileErr] = useState<string | null>(null);
  const [pwErr, setPwErr] = useState<string | null>(null);

  const profileForm = useForm<ProfileForm>({
    defaultValues: {
      fullName: user?.fullName ?? '',
      phone: user?.phone ?? '',
      addressLine: user?.addressLine ?? '',
      organizationName: user?.organizationName ?? '',
      preferredLanguage: user?.preferredLanguage ?? 'en',
    },
  });

  const pwForm = useForm<PasswordForm>();

  const onSaveProfile = async (values: ProfileForm) => {
    setProfileErr(null);
    try {
      await apiClient.put<ApiEnvelope<UserProfile>>('/profile', { ...values, villageId });
      await refreshUser();
      showToast('Profile saved.', 'success');
    } catch (err) {
      setProfileErr(extractApiError(err).message);
    }
  };

  const onChangePassword = async (values: PasswordForm) => {
    setPwErr(null);
    try {
      const res = await apiClient.post<ApiEnvelope<AuthResponse>>('/auth/change-password', values);
      updateSessionToken(res.data.data.token, res.data.data.user);
      pwForm.reset();
      showToast('Password updated and previous tokens invalidated.', 'success');
    } catch (err) {
      setPwErr(extractApiError(err).message);
    }
  };

  if (!user) return null;

  return (
    <div className="space-y-8">
      <PageHeader
        title="Profile & Security"
        description={`${user.email} · ${user.role.replaceAll('_', ' ')}`}
      />

      <section className="bg-white border border-[#DDD9CC] rounded-lg p-6">
        <h2 className="font-display text-xl font-semibold text-[#1A211D]">Account details</h2>
        {profileErr && <div className="mt-4"><ErrorBanner message={profileErr} /></div>}
        <form onSubmit={profileForm.handleSubmit(onSaveProfile)} className="mt-5 space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className={labelClass}>Full name</label>
              <input className={inputClass} {...profileForm.register('fullName', { required: true })} />
            </div>
            <div>
              <label className={labelClass}>Phone</label>
              <input className={inputClass} {...profileForm.register('phone', { required: true })} />
            </div>
            <div>
              <label className={labelClass}>Organization / Cooperative</label>
              <input className={inputClass} {...profileForm.register('organizationName')} />
            </div>
            <div>
              <label className={labelClass}>Preferred language</label>
              <select className={inputClass} {...profileForm.register('preferredLanguage')}>
                <option value="en">English</option>
                <option value="te">Telugu</option>
              </select>
            </div>
          </div>
          <div>
            <label className={labelClass}>Address / Landmark</label>
            <input className={inputClass} {...profileForm.register('addressLine')} />
          </div>
          <div className="pt-2 border-t border-[#EFECE3]">
            <p className="text-xs text-[#4E5A52] mb-2">
              Current village: {user.villageName ? `${user.villageName}, ${user.districtName}` : 'Not set'}
            </p>
            <LocationCascadeSelect value={villageId} onChange={(id) => setVillageId(id)} />
          </div>
          <button type="submit" disabled={profileForm.formState.isSubmitting} className={primaryBtnClass}>
            Save Profile
          </button>
        </form>
      </section>

      <section className="bg-white border border-[#DDD9CC] rounded-lg p-6 max-w-xl">
        <h2 className="font-display text-xl font-semibold text-[#1A211D]">Change password</h2>
        <p className="mt-1 text-xs text-[#4E5A52]">
          Updating your password invalidates every previously issued session token.
        </p>
        {pwErr && <div className="mt-4"><ErrorBanner message={pwErr} /></div>}
        <form onSubmit={pwForm.handleSubmit(onChangePassword)} className="mt-4 space-y-4">
          <div>
            <label className={labelClass}>Current password</label>
            <input type="password" className={inputClass} {...pwForm.register('currentPassword', { required: true })} />
          </div>
          <div>
            <label className={labelClass}>New password (min. 8 characters)</label>
            <input type="password" className={inputClass} {...pwForm.register('newPassword', { required: true, minLength: 8 })} />
          </div>
          <button type="submit" disabled={pwForm.formState.isSubmitting} className={primaryBtnClass}>
            Update Password
          </button>
        </form>
      </section>
    </div>
  );
}
