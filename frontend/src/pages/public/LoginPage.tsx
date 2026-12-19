import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { extractApiError } from '../../lib/apiClient';
import { homeRouteForRole } from '../../lib/roleRoutes';
import { ErrorBanner, inputClass, labelClass, primaryBtnClass } from '../../components/ui/Primitives';

interface LoginForm {
  email: string;
  password: string;
}

export function LoginPage() {
  const { login, sessionNotice, clearSessionNotice } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<LoginForm>();

  const onSubmit = async (values: LoginForm) => {
    setServerError(null);
    clearSessionNotice();
    try {
      const user = await login(values.email, values.password);
      showToast(`Signed in as ${user.fullName}.`, 'success');
      navigate(homeRouteForRole(user.role), { replace: true });
    } catch (err) {
      const parsed = extractApiError(err);
      setServerError(parsed.message);
      if (parsed.fieldErrors) {
        Object.entries(parsed.fieldErrors).forEach(([field, msg]) => {
          setError(field as keyof LoginForm, { message: msg });
        });
      }
    }
  };

  return (
    <div className="max-w-md mx-auto px-4 sm:px-6 py-16">
      <div className="bg-white border border-[#DDD9CC] rounded-lg p-8">
        <h1 className="font-display text-3xl font-semibold text-[#1A211D]">Sign in</h1>
        <p className="mt-1.5 text-sm text-[#4E5A52]">
          Access your AgriSync workspace with your registered email and password.
        </p>

        {sessionNotice && (
          <div className="mt-4">
            <ErrorBanner message={sessionNotice} />
          </div>
        )}
        {serverError && (
          <div className="mt-4">
            <ErrorBanner message={serverError} />
          </div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} className="mt-6 space-y-4" noValidate>
          <div>
            <label htmlFor="login-email" className={labelClass}>Email address</label>
            <input
              id="login-email"
              type="email"
              autoComplete="email"
              className={inputClass}
              {...register('email', { required: 'Email is required.' })}
            />
            {errors.email && <p className="mt-1 text-xs text-[#9E2626]">{errors.email.message}</p>}
          </div>

          <div>
            <label htmlFor="login-password" className={labelClass}>Password</label>
            <input
              id="login-password"
              type="password"
              autoComplete="current-password"
              className={inputClass}
              {...register('password', { required: 'Password is required.' })}
            />
            {errors.password && <p className="mt-1 text-xs text-[#9E2626]">{errors.password.message}</p>}
          </div>

          <button type="submit" disabled={isSubmitting} className={`${primaryBtnClass} w-full`}>
            {isSubmitting ? 'Signing in...' : 'Sign in'}
          </button>
        </form>

        <p className="mt-6 text-sm text-[#4E5A52] text-center">
          New to AgriSync?{' '}
          <Link to="/register" className="text-[#143D2B] font-medium hover:underline">
            Create an account
          </Link>
        </p>
      </div>
    </div>
  );
}
