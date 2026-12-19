import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { extractApiError } from '../../lib/apiClient';
import { homeRouteForRole } from '../../lib/roleRoutes';
import { LocationCascadeSelect } from '../../components/LocationCascadeSelect';
import { ErrorBanner, inputClass, labelClass, primaryBtnClass } from '../../components/ui/Primitives';
import type { RoleName } from '../../types/api';

interface RegisterForm {
  fullName: string;
  email: string;
  phone: string;
  password: string;
  role: Exclude<RoleName, 'ADMIN'>;
  addressLine?: string;
  organizationName?: string;
}

export function RegisterPage() {
  const { register: registerUser } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [villageId, setVillageId] = useState<number | undefined>();
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<RegisterForm>({
    defaultValues: { role: 'FARMER' },
  });

  const onSubmit = async (values: RegisterForm) => {
    setServerError(null);
    try {
      const user = await registerUser({
        ...values,
        villageId,
      });
      showToast('Account created successfully.', 'success');
      navigate(homeRouteForRole(user.role), { replace: true });
    } catch (err) {
      const parsed = extractApiError(err);
      setServerError(parsed.message);
      if (parsed.fieldErrors) {
        Object.entries(parsed.fieldErrors).forEach(([field, msg]) => {
          setError(field as keyof RegisterForm, { message: msg });
        });
      }
    }
  };

  return (
    <div className="max-w-2xl mx-auto px-4 sm:px-6 py-12">
      <div className="bg-white border border-[#DDD9CC] rounded-lg p-8">
        <h1 className="font-display text-3xl font-semibold text-[#1A211D]">Create an account</h1>
        <p className="mt-1.5 text-sm text-[#4E5A52]">
          Register as a Farmer, Machinery Owner, or Vehicle Owner. Administrator accounts are provisioned exclusively via backend environment configuration.
        </p>

        {serverError && (
          <div className="mt-4">
            <ErrorBanner message={serverError} />
          </div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} className="mt-6 space-y-5" noValidate>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label htmlFor="reg-name" className={labelClass}>Full name</label>
              <input
                id="reg-name"
                className={inputClass}
                {...register('fullName', { required: 'Full name is required.' })}
              />
              {errors.fullName && <p className="mt-1 text-xs text-[#9E2626]">{errors.fullName.message}</p>}
            </div>

            <div>
              <label htmlFor="reg-role" className={labelClass}>Account role</label>
              <select id="reg-role" className={inputClass} {...register('role', { required: true })}>
                <option value="FARMER">Farmer</option>
                <option value="MACHINERY_OWNER">Machinery Owner</option>
                <option value="VEHICLE_OWNER">Vehicle Owner</option>
              </select>
            </div>

            <div>
              <label htmlFor="reg-email" className={labelClass}>Email address</label>
              <input
                id="reg-email"
                type="email"
                className={inputClass}
                {...register('email', { required: 'Email is required.' })}
              />
              {errors.email && <p className="mt-1 text-xs text-[#9E2626]">{errors.email.message}</p>}
            </div>

            <div>
              <label htmlFor="reg-phone" className={labelClass}>Phone number</label>
              <input
                id="reg-phone"
                className={inputClass}
                {...register('phone', {
                  required: 'Phone number is required.',
                  minLength: { value: 8, message: 'Enter at least 8 digits.' },
                })}
              />
              {errors.phone && <p className="mt-1 text-xs text-[#9E2626]">{errors.phone.message}</p>}
            </div>

            <div>
              <label htmlFor="reg-password" className={labelClass}>Password (min. 8 characters)</label>
              <input
                id="reg-password"
                type="password"
                className={inputClass}
                {...register('password', {
                  required: 'Password is required.',
                  minLength: { value: 8, message: 'Password must be at least 8 characters.' },
                })}
              />
              {errors.password && <p className="mt-1 text-xs text-[#9E2626]">{errors.password.message}</p>}
            </div>

            <div>
              <label htmlFor="reg-org" className={labelClass}>Cooperative / Business (optional)</label>
              <input id="reg-org" className={inputClass} {...register('organizationName')} />
            </div>
          </div>

          <div className="pt-2 border-t border-[#DDD9CC]">
            <p className="text-xs font-medium text-[#4E5A52] mb-3">Home location (optional during signup)</p>
            <LocationCascadeSelect value={villageId} onChange={(id) => setVillageId(id)} />
          </div>

          <div>
            <label htmlFor="reg-address" className={labelClass}>Address / Landmark (optional)</label>
            <input id="reg-address" className={inputClass} {...register('addressLine')} />
          </div>

          <button type="submit" disabled={isSubmitting} className={`${primaryBtnClass} w-full`}>
            {isSubmitting ? 'Creating account...' : 'Register Account'}
          </button>
        </form>

        <p className="mt-6 text-sm text-[#4E5A52] text-center">
          Already registered?{' '}
          <Link to="/login" className="text-[#143D2B] font-medium hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
