import { AlertTriangle, CheckCircle2, RefreshCw, WifiOff } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { API_BASE_URL, hasMixedContentRisk } from '../lib/apiClient';

export function ConnectionStatus() {
  const { backendStatus, healthResult, checkBackend } = useAuth();
  const mixedContent = hasMixedContentRisk(API_BASE_URL);

  return (
    <>
      {mixedContent && (
        <div
          role="alert"
          className="bg-[#FCECEC] border-b border-[#E8B4B4] text-[#8F1D1D] px-4 sm:px-6 py-2 text-xs sm:text-sm"
        >
          <div className="max-w-7xl mx-auto flex flex-wrap items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              <AlertTriangle className="w-4 h-4 shrink-0" />
              <span>
                Mixed content: use an https backend URL. Current page is HTTPS while{' '}
                <code className="font-mono text-xs bg-white/80 px-1.5 py-0.5 rounded border border-[#E8B4B4]">
                  {API_BASE_URL}
                </code>{' '}
                uses HTTP.
              </span>
            </div>
            <Link to="/system-status" className="underline font-medium whitespace-nowrap shrink-0">
              System Status
            </Link>
          </div>
        </div>
      )}

      {backendStatus === 'disconnected' && (
        <div
          role="alert"
          className="bg-[#FBF1E4] border-b border-[#E8CFAF] text-[#7A3B06] px-4 sm:px-6 py-2.5 text-sm"
        >
          <div className="max-w-7xl mx-auto flex flex-wrap items-center justify-between gap-3">
            <div className="flex items-center gap-2 min-w-0">
              <WifiOff className="w-4 h-4 shrink-0" />
              <span className="break-words">
                Backend not connected (URL:{' '}
                <code className="font-mono text-xs bg-white/80 px-1.5 py-0.5 rounded border border-[#E8CFAF]">
                  {API_BASE_URL}
                </code>
                ). Start the Spring Boot server and MySQL 8 to load live data.
              </span>
            </div>
            <div className="flex items-center gap-2 shrink-0">
              <Link
                to="/system-status"
                className="text-xs font-medium underline hover:text-[#572903] whitespace-nowrap"
              >
                Details
              </Link>
              <button
                type="button"
                onClick={() => void checkBackend()}
                className="inline-flex items-center gap-1.5 text-xs font-medium px-3 py-1 rounded border border-[#D8B489] bg-white hover:bg-[#FEF9F2] whitespace-nowrap"
              >
                <RefreshCw className="w-3.5 h-3.5" />
                Retry
              </button>
            </div>
          </div>
        </div>
      )}

      {backendStatus === 'connected' && (
        <div
          role="status"
          className={`border-b px-4 sm:px-6 py-1.5 text-xs ${
            healthResult?.db === 'DOWN'
              ? 'bg-[#FBF1E4] border-[#E8CFAF] text-[#7A3B06]'
              : 'bg-[#EBF4EE] border-[#C9DFD0] text-[#143D2B]'
          }`}
        >
          <div className="max-w-7xl mx-auto flex flex-wrap items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              {healthResult?.db === 'DOWN' ? (
                <AlertTriangle className="w-3.5 h-3.5 shrink-0" />
              ) : (
                <CheckCircle2 className="w-3.5 h-3.5 shrink-0" />
              )}
              <span>
                Backend connected · DB:{' '}
                <strong className="font-mono">{healthResult?.db ?? 'UNKNOWN'}</strong>
                {typeof healthResult?.latencyMs === 'number' && (
                  <span className="text-[#4E5A52] ml-2">({healthResult.latencyMs} ms)</span>
                )}
              </span>
            </div>
            <Link to="/system-status" className="underline hover:opacity-80 whitespace-nowrap shrink-0">
              System Status
            </Link>
          </div>
        </div>
      )}
    </>
  );
}
