import { useCallback, useEffect, useState } from 'react';
import { apiClient, extractApiError } from '../../lib/apiClient';
import { useToast } from '../../context/ToastContext';
import type { ApiEnvelope, ComplaintItem } from '../../types/api';
import {
  EmptyState, ErrorBanner, PageHeader, SkeletonRows, StatusBadge, inputClass, primaryBtnClass,
} from '../../components/ui/Primitives';

export function AdminComplaintsPage() {
  const { showToast } = useToast();
  const [items, setItems] = useState<ComplaintItem[]>([]);
  const [notesById, setNotesById] = useState<Record<number, string>>({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<ApiEnvelope<ComplaintItem[]>>('/complaints');
      setItems(res.data.data);
    } catch (err) {
      setError(extractApiError(err).message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void load(); }, [load]);

  const resolve = async (id: number) => {
    const resolutionNotes = notesById[id]?.trim();
    if (!resolutionNotes) {
      showToast('Enter resolution notes before closing this complaint.', 'error');
      return;
    }
    try {
      await apiClient.post(`/complaints/${id}/resolve`, {
        status: 'RESOLVED',
        resolutionNotes,
      });
      showToast('Complaint resolved and user notified.', 'success');
      await load();
    } catch (err) {
      showToast(extractApiError(err).message, 'error');
    }
  };

  return (
    <div>
      <PageHeader title="Complaints" description="Review and resolve disputes raised by farmers, machinery owners, and vehicle operators." />
      {error && <div className="mb-4"><ErrorBanner message={error} onRetry={() => void load()} /></div>}
      {loading ? <SkeletonRows rows={4} /> : items.length === 0 ? (
        <EmptyState title="No complaints filed" description="Submitted service disputes will appear here for resolution." />
      ) : (
        <div className="space-y-4">
          {items.map((c) => (
            <article key={c.id} className="bg-white border border-[#DDD9CC] rounded-lg p-5 space-y-3">
              <div className="flex flex-wrap items-start justify-between gap-2">
                <div>
                  <p className="text-xs text-[#4E5A52]">
                    Raised by {c.raisedByName} {c.bookingCode ? `· ${c.bookingCode}` : ''} · Priority: {c.priority}
                  </p>
                  <h3 className="font-semibold text-[#1A211D] mt-0.5">{c.subject}</h3>
                </div>
                <StatusBadge value={c.status} />
              </div>
              <p className="text-sm text-[#4E5A52]">{c.description}</p>
              {c.status !== 'RESOLVED' && c.status !== 'DISMISSED' ? (
                <div className="flex flex-col sm:flex-row gap-2 pt-2 border-t border-[#EFECE3]">
                  <input
                    className={inputClass}
                    placeholder="Admin resolution notes..."
                    value={notesById[c.id] ?? ''}
                    onChange={(e) => setNotesById((prev) => ({ ...prev, [c.id]: e.target.value }))}
                  />
                  <button type="button" onClick={() => void resolve(c.id)} className={primaryBtnClass}>
                    Resolve
                  </button>
                </div>
              ) : (
                <p className="text-xs text-[#143D2B] pt-2 border-t border-[#EFECE3]">
                  Resolution: {c.adminResolutionNotes} ({c.resolvedByName})
                </p>
              )}
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
