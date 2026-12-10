import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { CheckCircle2, Clock, Droplets, MapPin, Plus, Star, Users, XCircle } from 'lucide-react';
import { featureService, requestService } from '../api';
import {
  Button,
  Card,
  ConfirmDialog,
  EmptyState,
  ErrorAlert,
  Input,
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
  const [liveTrackingTarget, setLiveTrackingTarget] = useState<BloodRequestDto | null>(null);
  const [liveTrackingData, setLiveTrackingData] = useState<any>(null);
  const [liveLoading, setLiveLoading] = useState(false);
  const [liveBusy, setLiveBusy] = useState(false);
  const [liveAvail, setLiveAvail] = useState('AVAILABLE');
  const [liveTravel, setLiveTravel] = useState('TRAVELLING_TO_HOSPITAL');
  const [liveEta, setLiveEta] = useState('');
  const [liveMsg, setLiveMsg] = useState('');
  const [statusFilter, setStatusFilter] = useState<string>('ALL');
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [cancelTarget, setCancelTarget] = useState<BloodRequestDto | null>(null);
  const [isCancelling, setIsCancelling] = useState(false);

  const [actionBusyId, setActionBusyId] = useState<string | null>(null);
  const [feedbackTarget, setFeedbackTarget] = useState<BloodRequestDto | null>(null);
  const [feedbackRating, setFeedbackRating] = useState(5);
  const [feedbackComment, setFeedbackComment] = useState('');
  const [isSubmittingFeedback, setIsSubmittingFeedback] = useState(false);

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

  const openLiveTracking = async (req: BloodRequestDto) => {
    setLiveTrackingTarget(req);
    setLiveLoading(true);
    try {
      const data = await requestService.getRequestLiveTracking(req.id);
      setLiveTrackingData(data);
      if (data.tracking) {
        setLiveAvail(data.tracking.availability_status || 'AVAILABLE');
        setLiveTravel(data.tracking.travel_status || 'TRAVELLING_TO_HOSPITAL');
        setLiveEta(data.tracking.eta_text || '');
        setLiveMsg(data.tracking.status_message || '');
      }
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to load live tracking.', 'error');
    } finally {
      setLiveLoading(false);
    }
  };

  const handleDonorLiveUpdate = async (isSharing: boolean) => {
    if (!liveTrackingTarget) return;
    setLiveBusy(true);
    const sendUpdate = async (lat?: number | null, lng?: number | null) => {
      try {
        await requestService.updateRequestLiveInfo({
          request_id: Number(liveTrackingTarget.id),
          lat,
          lng,
          availability_status: liveAvail,
          travel_status: liveTravel,
          eta_text: liveEta,
          status_message: liveMsg,
          is_sharing: isSharing,
        });
        showToast(isSharing ? 'Live information updated.' : 'Live sharing stopped.', 'success');
        await openLiveTracking(liveTrackingTarget);
      } catch (err) {
        showToast(err instanceof Error ? err.message : 'Failed to update live info.', 'error');
      } finally {
        setLiveBusy(false);
      }
    };

    if (isSharing && navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (pos) => void sendUpdate(pos.coords.latitude, pos.coords.longitude),
        () => void sendUpdate(null, null),
        { enableHighAccuracy: true, timeout: 6000 }
      );
    } else {
      await sendUpdate(null, null);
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

  const handleDonorReached = async (req: BloodRequestDto) => {
    setActionBusyId(req.id);
    try {
      await requestService.donorReached(req.id);
      showToast('Arrival recorded ("Donor Reached"). Recipient notified.', 'success');
      await loadRequests();
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to mark arrival.', 'error');
    } finally {
      setActionBusyId(null);
    }
  };

  const handleDonorComplete = async (req: BloodRequestDto) => {
    setActionBusyId(req.id);
    try {
      await requestService.donorComplete(req.id);
      showToast('Donation marked complete. Awaiting recipient confirmation.', 'success');
      await loadRequests();
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to mark donation completed.', 'error');
    } finally {
      setActionBusyId(null);
    }
  };

  const handleRecipientConfirm = async (req: BloodRequestDto, action: 'confirm' | 'dispute') => {
    setActionBusyId(req.id);
    try {
      await requestService.recipientConfirm(
        req.id,
        action,
        action === 'dispute' ? 'Recipient disputed completion.' : undefined
      );
      showToast(
        action === 'confirm'
          ? 'Donation confirmed and verified! You can now leave feedback.'
          : 'Completion disputed. Record kept unverified.',
        action === 'confirm' ? 'success' : 'info'
      );
      await loadRequests();
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to update confirmation.', 'error');
    } finally {
      setActionBusyId(null);
    }
  };

  const handleSubmitFeedback = async () => {
    if (!feedbackTarget) return;
    const ref = feedbackTarget.donationCode || feedbackTarget.donationId || feedbackTarget.id;
    setIsSubmittingFeedback(true);
    try {
      await featureService.submitFeedback(ref, feedbackRating, feedbackComment.trim());
      showToast('Thank you! Feedback submitted and classified.', 'success');
      setFeedbackTarget(null);
      setFeedbackRating(5);
      setFeedbackComment('');
      await loadRequests();
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to submit feedback.', 'error');
    } finally {
      setIsSubmittingFeedback(false);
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

                {['ACCEPTED', 'DONOR_SELECTED', 'TRAVELLING', 'REACHED_HOSPITAL', 'DONOR_REACHED'].includes(
                  req.status.toUpperCase()
                ) &&
                  (req.recipientId === user?.id ||
                    req.acceptedDonorId === user?.id ||
                    req.selectedDonorId === user?.id) && (
                    <Button
                      variant="outline"
                      size="sm"
                      leftIcon={<MapPin className="w-3.5 h-3.5 text-[#D32F2F]" />}
                      onClick={() => void openLiveTracking(req)}
                    >
                      {isDonor ? 'Update Live Info' : 'Live Tracking'}
                    </Button>
                  )}

                {isDonor &&
                  (req.acceptedDonorId === user?.id || req.selectedDonorId === user?.id) &&
                  ['ACCEPTED', 'DONOR_SELECTED', 'TRAVELLING', 'REACHED_HOSPITAL'].includes(
                    req.status.toUpperCase()
                  ) && (
                    <Button
                      variant="secondary"
                      size="sm"
                      isLoading={actionBusyId === req.id}
                      leftIcon={<MapPin className="w-3.5 h-3.5" />}
                      onClick={() => void handleDonorReached(req)}
                    >
                      Reached Destination
                    </Button>
                  )}

                {isDonor &&
                  (req.acceptedDonorId === user?.id || req.selectedDonorId === user?.id) &&
                  ['DONOR_REACHED', 'SCREENING'].includes(req.status.toUpperCase()) && (
                    <Button
                      variant="primary"
                      size="sm"
                      isLoading={actionBusyId === req.id}
                      leftIcon={<CheckCircle2 className="w-3.5 h-3.5" />}
                      onClick={() => void handleDonorComplete(req)}
                    >
                      Blood Donated / Complete Donation
                    </Button>
                  )}

                {!isDonor && req.status.toUpperCase() === 'AWAITING_RECIPIENT_CONFIRMATION' && (
                  <>
                    <Button
                      variant="primary"
                      size="sm"
                      isLoading={actionBusyId === req.id}
                      leftIcon={<CheckCircle2 className="w-3.5 h-3.5" />}
                      onClick={() => void handleRecipientConfirm(req, 'confirm')}
                    >
                      Confirm Donation
                    </Button>
                    <Button
                      variant="danger"
                      size="sm"
                      isLoading={actionBusyId === req.id}
                      onClick={() => void handleRecipientConfirm(req, 'dispute')}
                    >
                      Dispute
                    </Button>
                  </>
                )}

                {!isDonor && req.status.toUpperCase() === 'FULFILLED' && !req.hasFeedback && (
                  <Button
                    variant="secondary"
                    size="sm"
                    leftIcon={<Star className="w-3.5 h-3.5" />}
                    onClick={() => {
                      setFeedbackTarget(req);
                      setFeedbackRating(5);
                      setFeedbackComment('');
                    }}
                  >
                    Give Feedback
                  </Button>
                )}

                {req.hasFeedback && req.feedbackSentiment && (
                  <span
                    className={`px-2.5 py-1 rounded-full text-xs font-bold ${
                      req.feedbackSentiment === 'POSITIVE'
                        ? 'bg-emerald-50 text-emerald-700'
                        : req.feedbackSentiment === 'NEGATIVE'
                          ? 'bg-rose-50 text-[#D32F2F]'
                          : 'bg-slate-100 text-slate-700'
                    }`}
                  >
                    {req.feedbackSentiment} Feedback ({req.feedbackRating}★)
                  </span>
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

      {/* Recipient Feedback Modal */}
      <Modal
        open={Boolean(feedbackTarget)}
        onClose={() => setFeedbackTarget(null)}
        title="Submit Donation Feedback"
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setFeedbackTarget(null)}>
              Cancel
            </Button>
            <Button
              variant="primary"
              size="sm"
              isLoading={isSubmittingFeedback}
              onClick={() => void handleSubmitFeedback()}
            >
              Submit Feedback
            </Button>
          </>
        }
      >
        <div className="space-y-4">
          <p className="text-xs text-slate-600">
            Rate your experience with donor{' '}
            <span className="font-bold text-slate-900">
              {feedbackTarget?.acceptedDonorName || 'Donor'}
            </span>{' '}
            for request {feedbackTarget?.id}.
          </p>
          <div>
            <p className="text-xs font-semibold text-slate-700 mb-2">Star Rating (1–5)</p>
            <div className="flex items-center gap-2">
              {[1, 2, 3, 4, 5].map((star) => (
                <button
                  key={star}
                  type="button"
                  onClick={() => setFeedbackRating(star)}
                  className={`p-2 rounded-xl border cursor-pointer ${
                    star <= feedbackRating
                      ? 'bg-amber-50 border-amber-300 text-amber-500'
                      : 'bg-white border-slate-200 text-slate-300'
                  }`}
                >
                  <Star className={`w-5 h-5 ${star <= feedbackRating ? 'fill-amber-400' : ''}`} />
                </button>
              ))}
            </div>
          </div>
          <Input
            label="Written Feedback / Comments"
            placeholder="Share how the donation went..."
            value={feedbackComment}
            onChange={(e) => setFeedbackComment(e.target.value)}
          />
        </div>
      </Modal>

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

      {/* Private Live Tracking Modal (only recipient & accepted donor) */}
      <Modal
        open={!!liveTrackingTarget}
        onClose={() => setLiveTrackingTarget(null)}
        title="Private Live Tracking"
      >
        {liveLoading ? (
          <div className="py-8 flex justify-center">
            <LoadingSpinner label="Loading private live tracking..." />
          </div>
        ) : (
          <div className="space-y-4">
            <div className="p-3 rounded-lg bg-slate-50 border border-slate-200 text-xs text-slate-600">
              Private session for Request{' '}
              <span className="font-bold text-slate-900">
                #{liveTrackingTarget?.id}
              </span>
              . Only visible to the recipient and accepted donor.
            </div>

            {isDonor && liveTrackingTarget?.acceptedDonorId === user?.id ? (
              <div className="space-y-3">
                <div>
                  <label className="block text-xs font-semibold text-slate-700 mb-1">
                    Availability Status
                  </label>
                  <select
                    value={liveAvail}
                    onChange={(e) => setLiveAvail(e.target.value)}
                    className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  >
                    <option value="AVAILABLE">Available</option>
                    <option value="ON_THE_WAY">On the Way</option>
                    <option value="BUSY">Busy</option>
                  </select>
                </div>
                <div>
                  <label className="block text-xs font-semibold text-slate-700 mb-1">
                    Travel Status
                  </label>
                  <select
                    value={liveTravel}
                    onChange={(e) => setLiveTravel(e.target.value)}
                    className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  >
                    <option value="PREPARING">Preparing to Leave</option>
                    <option value="TRAVELLING_TO_HOSPITAL">Travelling to Hospital</option>
                    <option value="TRAVELLING_TO_RECIPIENT">Travelling to Recipient</option>
                    <option value="ARRIVED">Arrived at Location</option>
                  </select>
                </div>
                <Input
                  label="Estimated Arrival Time (ETA)"
                  placeholder="e.g. 15 mins"
                  value={liveEta}
                  onChange={(e) => setLiveEta(e.target.value)}
                />
                <Input
                  label="Status Message"
                  placeholder="e.g. Leaving now with ID"
                  value={liveMsg}
                  onChange={(e) => setLiveMsg(e.target.value)}
                />
                <div className="flex flex-wrap gap-2 pt-2">
                  <Button
                    variant="primary"
                    size="sm"
                    isLoading={liveBusy}
                    onClick={() => void handleDonorLiveUpdate(true)}
                  >
                    Share / Update Live Info
                  </Button>
                  <Button
                    variant="outline"
                    size="sm"
                    isLoading={liveBusy}
                    onClick={() => void handleDonorLiveUpdate(false)}
                  >
                    Stop Sharing
                  </Button>
                </div>
              </div>
            ) : liveTrackingData?.tracking ? (
              <div className="space-y-3 text-sm">
                <div className="grid grid-cols-2 gap-3 bg-emerald-50 border border-emerald-200 rounded-xl p-3">
                  <div>
                    <p className="text-xs text-slate-500">Donor</p>
                    <p className="font-bold text-slate-900">{liveTrackingData.tracking.donor_name}</p>
                  </div>
                  <div>
                    <p className="text-xs text-slate-500">Availability</p>
                    <p className="font-semibold text-emerald-700">
                      {liveTrackingData.tracking.availability_status}
                    </p>
                  </div>
                  <div>
                    <p className="text-xs text-slate-500">Travel Status</p>
                    <p className="font-semibold text-slate-800">
                      {String(liveTrackingData.tracking.travel_status || '').replace(/_/g, ' ')}
                    </p>
                  </div>
                  <div>
                    <p className="text-xs text-slate-500">ETA</p>
                    <p className="font-semibold text-slate-800">
                      {liveTrackingData.tracking.eta_text || 'Not specified'}
                    </p>
                  </div>
                </div>
                {liveTrackingData.tracking.status_message && (
                  <p className="text-xs text-slate-700 bg-slate-50 p-2.5 rounded-lg border border-slate-200">
                    Message: {liveTrackingData.tracking.status_message}
                  </p>
                )}
                <p className="text-xs text-slate-500">
                  Last updated: {liveTrackingData.tracking.last_location_update}
                </p>
                {liveTrackingData.tracking.donor_lat && liveTrackingData.tracking.donor_lng ? (
                  <div className="space-y-2">
                    <p className="text-xs font-medium text-slate-700">
                      Live GPS: {liveTrackingData.tracking.donor_lat.toFixed(5)},{' '}
                      {liveTrackingData.tracking.donor_lng.toFixed(5)}
                    </p>
                    <a
                      href={`https://www.openstreetmap.org/?mlat=${liveTrackingData.tracking.donor_lat}&mlon=${liveTrackingData.tracking.donor_lng}#map=16/${liveTrackingData.tracking.donor_lat}/${liveTrackingData.tracking.donor_lng}`}
                      target="_blank"
                      rel="noreferrer"
                      className="inline-flex items-center gap-1.5 text-xs font-semibold text-[#D32F2F] hover:underline"
                    >
                      <MapPin className="w-3.5 h-3.5" /> Open Live Location on Map
                    </a>
                  </div>
                ) : (
                  <p className="text-xs text-slate-500">GPS coordinates not shared yet.</p>
                )}
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => liveTrackingTarget && void openLiveTracking(liveTrackingTarget)}
                >
                  Refresh Live Info
                </Button>
              </div>
            ) : (
              <p className="text-sm text-slate-500 py-4 text-center">
                The donor has not started sharing live information yet.
              </p>
            )}
          </div>
        )}
      </Modal>
    </div>
  );
}
