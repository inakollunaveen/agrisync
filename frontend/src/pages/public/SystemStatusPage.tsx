import { Activity, AlertTriangle, CheckCircle2, Database, RefreshCw, Server, WifiOff } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { API_BASE_URL, hasMixedContentRisk } from '../../lib/apiClient';
import { PageHeader, primaryBtnClass } from '../../components/ui/Primitives';

export function SystemStatusPage() {
  const { backendStatus, healthResult, checkBackend } = useAuth();
  const mixedContent = hasMixedContentRisk(API_BASE_URL);
  const isChecking = backendStatus === 'checking';

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 py-10 space-y-6">
      <PageHeader
        title="System Status"
        description="Live connectivity check against the Spring Boot API and MySQL 8 database."
        actions={
          <button
            type="button"
            onClick={() => void checkBackend()}
            disabled={isChecking}
            className={primaryBtnClass}
          >
            <RefreshCw className={`w-4 h-4 ${isChecking ? 'animate-spin' : ''}`} />
            {isChecking ? 'Checking...' : 'Retry Check'}
          </button>
        }
      />

      {mixedContent && (
        <div
          role="alert"
          className="rounded-lg border border-[#E8B4B4] bg-[#FCECEC] p-4 flex items-start gap-3 text-sm text-[#8F1D1D]"
        >
          <AlertTriangle className="w-5 h-5 shrink-0 mt-0.5" />
          <div>
            <p className="font-semibold">Mixed content: use an https backend URL</p>
            <p className="mt-1">
              This page is loaded over HTTPS, but{' '}
              <code className="font-mono text-xs bg-white/80 px-1.5 py-0.5 rounded border border-[#E8B4B4]">
                VITE_API_BASE_URL
              </code>{' '}
              points to a non-localhost HTTP endpoint (<code className="font-mono text-xs">{API_BASE_URL}</code>).
              Browsers block these requests until the backend uses HTTPS.
            </p>
          </div>
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="bg-white border border-[#DDD9CC] rounded-lg p-5 space-y-2">
          <div className="flex items-center gap-2 text-xs font-medium uppercase tracking-wider text-[#4E5A52]">
            <Server className="w-4 h-4" />
            <span>API Status</span>
          </div>
          <div className="flex items-center gap-2">
            {backendStatus === 'connected' ? (
              <CheckCircle2 className="w-5 h-5 text-[#1B6B3A]" />
            ) : (
              <WifiOff className="w-5 h-5 text-[#A44A0B]" />
            )}
            <span className="font-display text-2xl font-semibold text-[#1A211D]">
              {isChecking ? 'Checking' : backendStatus === 'connected' ? 'UP' : 'DOWN'}
            </span>
          </div>
        </div>

        <div className="bg-white border border-[#DDD9CC] rounded-lg p-5 space-y-2">
          <div className="flex items-center gap-2 text-xs font-medium uppercase tracking-wider text-[#4E5A52]">
            <Database className="w-4 h-4" />
            <span>Database Status</span>
          </div>
          <span
            className={`font-display text-2xl font-semibold ${
              healthResult?.db === 'UP'
                ? 'text-[#1B6B3A]'
                : healthResult?.db === 'DOWN'
                  ? 'text-[#8F1D1D]'
                  : 'text-[#4E5A52]'
            }`}
          >
            {healthResult?.db ?? 'UNKNOWN'}
          </span>
        </div>

        <div className="bg-white border border-[#DDD9CC] rounded-lg p-5 space-y-2">
          <div className="flex items-center gap-2 text-xs font-medium uppercase tracking-wider text-[#4E5A52]">
            <Activity className="w-4 h-4" />
            <span>Latency</span>
          </div>
          <span className="font-display text-2xl font-semibold text-[#1A211D] font-mono">
            {healthResult ? `${healthResult.latencyMs} ms` : '—'}
          </span>
        </div>
      </div>

      <div className="bg-white border border-[#DDD9CC] rounded-lg divide-y divide-[#EAE6DA]">
        <div className="px-5 py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-2">
          <span className="text-sm font-medium text-[#4E5A52]">API Base URL</span>
          <code className="font-mono text-xs sm:text-sm bg-[#F7F6F1] px-2.5 py-1 rounded border border-[#DDD9CC] break-all">
            {API_BASE_URL}
          </code>
        </div>
        <div className="px-5 py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-2">
          <span className="text-sm font-medium text-[#4E5A52]">Health Endpoint</span>
          <code className="font-mono text-xs sm:text-sm text-[#1A211D]">GET /health</code>
        </div>
        <div className="px-5 py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-2">
          <span className="text-sm font-medium text-[#4E5A52]">Server Timestamp</span>
          <span className="font-mono text-xs sm:text-sm text-[#1A211D]">
            {healthResult?.time ?? 'Unavailable'}
          </span>
        </div>
        <div className="px-5 py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-2">
          <span className="text-sm font-medium text-[#4E5A52]">Last Check Time</span>
          <span className="font-mono text-xs sm:text-sm text-[#1A211D]">
            {healthResult?.lastCheckedAt
              ? new Date(healthResult.lastCheckedAt).toLocaleString()
              : 'Not checked yet'}
          </span>
        </div>
        <div className="px-5 py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-2">
          <span className="text-sm font-medium text-[#4E5A52]">Connection Result</span>
          <span className="text-sm text-[#1A211D] text-right">
            {healthResult?.error
              ? healthResult.error
              : backendStatus === 'connected'
                ? 'Healthy response received from backend.'
                : 'Waiting for response.'}
          </span>
        </div>
      </div>
    </div>
  );
}
