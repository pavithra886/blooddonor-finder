import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { CheckCircle2, Clock, Droplets, Plus, Users, XCircle } from 'lucide-react';
import { requestService } from '../api';
import {
  Button,
  Card,
  ConfirmDialog,
  EmptyState,
  ErrorAlert,
  LoadingSpinner,
  Modal,
  useToast,
} from '../components/ui';
import { PageHeader } from '../components/ui/PageHeader';
import { useAuth } from '../context/AuthContext';
import type { BloodRequestDto, MatchedDonorDto, TimelineItemDto } from '../types';

export function BloodRequestsPage() {
  const { user } = useAuth();
  const { showToast } = useToast();
  const isDonor = (user?.current_role || 'Recipient').toLowerCase() === 'donor';

  const [requests, setRequests] = useState<BloodRequestDto[]>([]);
  const [statusFilter, setStatusFilter] = useState<string>('ALL');
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [cancelTarget, setCancelTarget] = useState<BloodRequestDto | null>(null);
  const [isCancelling, setIsCancelling] = useState(false);

  const [matchesModalReq, setMatchesModalReq] = useState<BloodRequestDto | null>(null);
  const [matches, setMatches] = useState<MatchedDonorDto[]>([]);
  const [timeline, setTimeline] = useState<TimelineItemDto[]>([]);
  const [isDetailLoading, setIsDetailLoading] = useState(false);

  const loadRequests = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await requestService.getRequests();
      setRequests(res?.requests || []);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load blood requests.');
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadRequests();
  }, [loadRequests]);

  const openDetails = async (req: BloodRequestDto) => {
    setMatchesModalReq(req);
    setIsDetailLoading(true);
    try {
      const [mRes, tRes] = await Promise.allSettled([
        requestService.getRequestMatches(req.id),
        requestService.getTimeline(req.id),
      ]);
      setMatches(mRes.status === 'fulfilled' ? mRes.value?.matches || [] : []);
      setTimeline(tRes.status === 'fulfilled' ? tRes.value || [] : []);
    } finally {
      setIsDetailLoading(false);
    }
  };

  const handleCancel = async () => {
    if (!cancelTarget || isCancelling) return;
    setIsCancelling(true);
    try {
      await requestService.cancelRequest(cancelTarget.id);
      showToast('Blood request cancelled.', 'success');
      setCancelTarget(null);
      await loadRequests();
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to cancel request.', 'error');
    } finally {
      setIsCancelling(false);
    }
  };

  const handleDonorRespond = async (req: BloodRequestDto, action: 'accept' | 'reject') => {
    try {
      await requestService.respondToRequest(req.id, action);
      showToast(
        action === 'accept' ? 'You accepted this blood request.' : 'Request declined.',
        'success'
      );
      await loadRequests();
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to respond to request.', 'error');
    }
  };

  const handleSelectDonor = async (requestId: string, donorId: number) => {
    try {
      await requestService.selectDonor(requestId, donorId);
      showToast('Donor selected for this request.', 'success');
      setMatchesModalReq(null);
      await loadRequests();
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to select donor.', 'error');
    }
  };

  const filtered =
    statusFilter === 'ALL'
      ? requests
      : requests.filter((r) => r.status.toUpperCase() === statusFilter);

  return (
    <div className="space-y-6">
      <PageHeader
        title="Blood Requests"
        description="View and manage real blood requests, matched donors, and status timelines."
        breadcrumbs={[{ label: 'Dashboard', to: '/' }, { label: 'Blood Requests' }]}
        actions={
          <Link to="/emergency">
            <Button variant="primary" size="sm" leftIcon={<Plus className="w-4 h-4" />}>
              New Request
            </Button>
          </Link>
        }
      />

      {/* Status Filter Tabs */}
      <div className="flex flex-wrap gap-2">
        {['ALL', 'PENDING', 'ACCEPTED', 'FULFILLED', 'CANCELLED'].map((st) => (
          <Button
            key={st}
            variant={statusFilter === st ? 'primary' : 'outline'}
            size="sm"
            onClick={() => setStatusFilter(st)}
          >
            {st}
          </Button>
        ))}
      </div>

      {isLoading ? (
        <LoadingSpinner label="Loading blood requests..." fullHeight />
      ) : error ? (
        <ErrorAlert title="Unable to Load Requests" message={error} onRetry={() => void loadRequests()} />
      ) : filtered.length === 0 ? (
        <EmptyState
          icon={<Droplets className="w-6 h-6" />}
          title="No blood requests found"
          description="Only real blood requests created by authenticated users appear here."
          action={
            <Link to="/emergency">
              <Button variant="primary" size="sm">
                Create Blood Request
              </Button>
            </Link>
          }
        />
      ) : (
        <div className="space-y-4">
          {filtered.map((req) => (
            <Card key={req.id} className="space-y-3">
              <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-3">
                <div>
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="px-2.5 py-0.5 rounded-lg text-xs font-bold bg-[#D32F2F] text-white">
                      {req.bloodGroup}
                    </span>
                    <span className="px-2.5 py-0.5 rounded-lg text-xs font-semibold bg-slate-100 text-slate-700">
                      {req.urgency}
                    </span>
                    <h3 className="text-base font-bold text-slate-900">{req.hospitalName}</h3>
                  </div>
                  <p className="mt-1 text-xs text-slate-500">
                    {req.units} unit(s) · Needed: {req.neededByTime} · Contact: {req.contactPhone || 'N/A'}
                  </p>
                  {req.acceptedDonorName && (
                    <p className="mt-1 text-xs font-semibold text-emerald-700">
                      Accepted Donor: {req.acceptedDonorName}{' '}
                      {req.acceptedDonorPhone ? `(${req.acceptedDonorPhone})` : ''}
                    </p>
                  )}
                </div>

                <span className="self-start px-3 py-1 rounded-full text-xs font-bold bg-[#EFF6FF] text-[#2563EB]">
                  {req.status}
                </span>
              </div>

              <div className="flex flex-wrap gap-2 pt-2 border-t border-slate-100">
                <Button
                  variant="outline"
                  size="sm"
                  leftIcon={<Users className="w-3.5 h-3.5 text-[#2563EB]" />}
                  onClick={() => void openDetails(req)}
                >
                  Matches & Timeline
                </Button>

                {isDonor && req.status.toUpperCase() === 'PENDING' && (
                  <>
                    <Button
                      variant="secondary"
                      size="sm"
                      leftIcon={<CheckCircle2 className="w-3.5 h-3.5" />}
                      onClick={() => void handleDonorRespond(req, 'accept')}
                    >
                      Accept
                    </Button>
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => void handleDonorRespond(req, 'reject')}
                    >
                      Decline
                    </Button>
                  </>
                )}

                {!isDonor &&
                  (req.status.toUpperCase() === 'PENDING' ||
                    req.status.toUpperCase() === 'ACCEPTED') && (
                    <Button
                      variant="danger"
                      size="sm"
                      leftIcon={<XCircle className="w-3.5 h-3.5" />}
                      onClick={() => setCancelTarget(req)}
                    >
                      Cancel Request
                    </Button>
                  )}
              </div>
            </Card>
          ))}
        </div>
      )}

      {/* Cancel Confirmation */}
      <ConfirmDialog
        open={Boolean(cancelTarget)}
        onClose={() => setCancelTarget(null)}
        onConfirm={() => void handleCancel()}
        title="Cancel Blood Request"
        message={`Are you sure you want to cancel the ${cancelTarget?.bloodGroup || ''} request at ${cancelTarget?.hospitalName || ''}?`}
        confirmLabel="Yes, Cancel Request"
        isLoading={isCancelling}
      />

      {/* Matches & Timeline Modal */}
      <Modal
        open={Boolean(matchesModalReq)}
        onClose={() => setMatchesModalReq(null)}
        title={`Request #${matchesModalReq?.id || ''} — Matches & Timeline`}
        subtitle={matchesModalReq?.hospitalName}
        maxWidthClass="max-w-2xl"
      >
        {isDetailLoading ? (
          <LoadingSpinner label="Loading matched donors and timeline..." />
        ) : (
          <div className="space-y-6">
            <div>
              <h4 className="text-sm font-bold text-slate-900 mb-2">Matched Donors</h4>
              {matches.length === 0 ? (
                <p className="text-xs text-slate-500">No donor matches recorded for this request yet.</p>
              ) : (
                <div className="space-y-2">
                  {matches.map((m) => (
                    <div
                      key={m.donorId}
                      className="rounded-xl border border-slate-200 p-3 flex items-center justify-between gap-3"
                    >
                      <div>
                        <p className="text-sm font-bold text-slate-900">
                          {m.fullName} ({m.bloodGroup})
                        </p>
                        <p className="text-xs text-slate-500">
                          {m.distanceKm.toFixed(1)} km · Score: {m.score}/100 · {m.status}
                        </p>
                      </div>
                      {!isDonor && matchesModalReq && (
                        <Button
                          variant="secondary"
                          size="sm"
                          onClick={() => void handleSelectDonor(matchesModalReq.id, m.donorId)}
                        >
                          Select
                        </Button>
                      )}
                    </div>
                  ))}
                </div>
              )}
            </div>

            <div>
              <h4 className="text-sm font-bold text-slate-900 mb-2">Timeline</h4>
              {timeline.length === 0 ? (
                <p className="text-xs text-slate-500">No timeline events recorded yet.</p>
              ) : (
                <div className="space-y-2">
                  {timeline.map((item) => (
                    <div key={item.id} className="flex items-start gap-2.5 text-xs">
                      <Clock className="w-4 h-4 text-[#D32F2F] shrink-0 mt-0.5" />
                      <div>
                        <p className="font-semibold text-slate-800">{item.title}</p>
                        {item.description && <p className="text-slate-500">{item.description}</p>}
                        <p className="text-[11px] text-slate-400">{item.created_at}</p>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        )}
      </Modal>
    </div>
  );
}
