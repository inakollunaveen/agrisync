import { type ReactNode } from 'react';
import { AlertTriangle, Inbox } from 'lucide-react';

export function StatusBadge({ value }: { value: string }) {
  const normalized = value.toUpperCase();
  let classes = 'bg-[#EFECE3] text-[#4E5A52] border-[#DDD9CC]';

  if (['VERIFIED', 'CONFIRMED', 'COMPLETED', 'APPROVED', 'RESOLVED', 'MATCHED', 'BOOKED'].includes(normalized)) {
    classes = 'bg-[#E5EFE9] text-[#143D2B] border-[#C1D8CB]';
  } else if (['PENDING', 'PROPOSED', 'OPEN', 'IN_PROGRESS', 'IN_REVIEW'].includes(normalized)) {
    classes = 'bg-[#FBF1E4] text-[#9A4D09] border-[#E8CFAF]';
  } else if (['REJECTED', 'SUSPENDED', 'CANCELLED', 'EXPIRED', 'DISMISSED', 'URGENT', 'HIGH'].includes(normalized)) {
    classes = 'bg-[#FBEAEA] text-[#9E2626] border-[#E7C2C2]';
  }

  return (
    <span className={`inline-flex items-center px-2 py-0.5 rounded border text-xs font-medium whitespace-nowrap ${classes}`}>
      {normalized.replaceAll('_', ' ')}
    </span>
  );
}

export function PageHeader({
  title,
  description,
  actions,
}: {
  title: string;
  description?: string;
  actions?: ReactNode;
}) {
  return (
    <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4 pb-5 border-b border-[#DDD9CC] mb-6">
      <div>
        <h1 className="text-2xl sm:text-3xl font-semibold tracking-tight text-[#1A211D]">{title}</h1>
        {description && <p className="mt-1.5 text-sm text-[#4E5A52] max-w-2xl">{description}</p>}
      </div>
      {actions && <div className="flex items-center gap-2.5 shrink-0">{actions}</div>}
    </div>
  );
}

export function StatCard({
  label,
  value,
  hint,
}: {
  label: string;
  value: string | number;
  hint?: string;
}) {
  return (
    <div className="bg-white border border-[#DDD9CC] rounded-lg p-5">
      <p className="text-xs font-medium text-[#4E5A52]">{label}</p>
      <p className="mt-2 text-2xl font-semibold text-[#1A211D] font-mono tabular-nums">{value}</p>
      {hint && <p className="mt-1 text-xs text-[#4E5A52]">{hint}</p>}
    </div>
  );
}

export function SkeletonRows({ rows = 4 }: { rows?: number }) {
  return (
    <div className="space-y-3" aria-busy="true" aria-label="Loading data">
      {Array.from({ length: rows }).map((_, i) => (
        <div key={i} className="h-11 bg-[#EFECE3] rounded animate-pulse" />
      ))}
    </div>
  );
}

export function EmptyState({
  title,
  description,
  action,
}: {
  title: string;
  description: string;
  action?: ReactNode;
}) {
  return (
    <div className="bg-white border border-[#DDD9CC] rounded-lg py-12 px-6 text-center">
      <Inbox className="w-8 h-8 text-[#4E5A52] mx-auto mb-3" />
      <h3 className="text-base font-semibold text-[#1A211D]">{title}</h3>
      <p className="mt-1 text-sm text-[#4E5A52] max-w-md mx-auto">{description}</p>
      {action && <div className="mt-5">{action}</div>}
    </div>
  );
}

export function ErrorBanner({
  message,
  onRetry,
}: {
  message: string;
  onRetry?: () => void;
}) {
  return (
    <div role="alert" className="bg-[#FBEAEA] border border-[#E7C2C2] rounded-lg p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
      <div className="flex items-start gap-2.5 text-sm text-[#9E2626]">
        <AlertTriangle className="w-4 h-4 mt-0.5 shrink-0" />
        <span>{message}</span>
      </div>
      {onRetry && (
        <button
          type="button"
          onClick={onRetry}
          className="px-3 py-1.5 text-xs font-medium bg-white border border-[#E7C2C2] text-[#9E2626] rounded hover:bg-[#FDF6F6] whitespace-nowrap shrink-0"
        >
          Retry
        </button>
      )}
    </div>
  );
}

export function ConfirmModal({
  open,
  title,
  description,
  confirmLabel = 'Confirm',
  onConfirm,
  onCancel,
  busy = false,
}: {
  open: boolean;
  title: string;
  description: string;
  confirmLabel?: string;
  onConfirm: () => void;
  onCancel: () => void;
  busy?: boolean;
}) {
  if (!open) return null;
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4" role="dialog" aria-modal="true">
      <div className="bg-white border border-[#DDD9CC] rounded-lg max-w-md w-full p-6">
        <h3 className="text-lg font-semibold text-[#1A211D]">{title}</h3>
        <p className="mt-2 text-sm text-[#4E5A52]">{description}</p>
        <div className="mt-6 flex items-center justify-end gap-2.5">
          <button
            type="button"
            onClick={onCancel}
            disabled={busy}
            className="px-4 py-2 text-sm font-medium rounded border border-[#DDD9CC] text-[#1A211D] hover:bg-[#EFECE3] disabled:opacity-60"
          >
            Cancel
          </button>
          <button
            type="button"
            onClick={onConfirm}
            disabled={busy}
            className="px-4 py-2 text-sm font-medium rounded bg-[#143D2B] text-white hover:bg-[#1D533B] disabled:opacity-60"
          >
            {busy ? 'Working...' : confirmLabel}
          </button>
        </div>
      </div>
    </div>
  );
}

export function formatCurrency(value?: number | string | null): string {
  const num = Number(value ?? 0);
  if (!Number.isFinite(num)) return 'INR 0.00';
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(num);
}

export const inputClass =
  'w-full px-3 py-2 text-sm bg-white border border-[#DDD9CC] rounded text-[#1A211D] placeholder:text-[#7A847D] focus:border-[#143D2B] focus:outline-none focus-visible:ring-2 focus-visible:ring-[#143D2B]/20';
export const labelClass = 'block text-xs font-medium text-[#1A211D] mb-1.5';
export const primaryBtnClass =
  'inline-flex items-center justify-center gap-2 px-4 py-2 text-sm font-medium rounded bg-[#143D2B] text-white hover:bg-[#1D533B] transition-colors whitespace-nowrap shrink-0 disabled:opacity-60 disabled:cursor-not-allowed';
export const secondaryBtnClass =
  'inline-flex items-center justify-center gap-2 px-4 py-2 text-sm font-medium rounded bg-white border border-[#DDD9CC] text-[#1A211D] hover:bg-[#EFECE3] transition-colors whitespace-nowrap shrink-0 disabled:opacity-60';
export const dangerBtnClass =
  'inline-flex items-center justify-center gap-2 px-4 py-2 text-sm font-medium rounded bg-white border border-[#E7C2C2] text-[#9E2626] hover:bg-[#FBEAEA] transition-colors whitespace-nowrap shrink-0 disabled:opacity-60';
