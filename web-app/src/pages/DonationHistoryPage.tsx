import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { CheckCircle2, History, Plus, Star } from 'lucide-react';
import { featureService } from '../api';
import {
  Button,
  Card,
  EmptyState,
  ErrorAlert,
  Input,
  LoadingSpinner,
  Modal,
  SectionCard,
  useToast,
} from '../components/ui';
import { PageHeader } from '../components/ui/PageHeader';
import { useAuth } from '../context/AuthContext';
import type { DonationListResponse, DonorFeedbackStatsDto } from '../types';

export function DonationHistoryPage() {
  const { user } = useAuth();
  const { showToast } = useToast();
  const [donationData, setDonationData] = useState<DonationListResponse | null>(null);
  const [feedbackStats, setFeedbackStats] = useState<DonorFeedbackStatsDto | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [addOpen, setAddOpen] = useState(false);
  const [facilityName, setFacilityName] = useState('');
  const [date, setDate] = useState('');
  const [units, setUnits] = useState('1');
  const [isSaving, setIsSaving] = useState(false);

  const loadDonations = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const [res, fb] = await Promise.all([
        featureService.getDonations(),
        featureService.getMyFeedback().catch(() => null),
      ]);
      setDonationData(res);
      setFeedbackStats(fb);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load donation history.');
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadDonations();
  }, [loadDonations]);

  const handleAdd = async (e: FormEvent) => {
    e.preventDefault();
    if (!facilityName.trim() || isSaving) return;
    setIsSaving(true);
    try {
      await featureService.createDonation({
        facilityName: facilityName.trim(),
        date: date || undefined,
        units: Number(units) || 1,
      });
      setAddOpen(false);
      setFacilityName('');
      setDate('');
      showToast('Self-reported donation saved (labeled Unverified).', 'success');
      await loadDonations();
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to log donation.', 'error');
    } finally {
      setIsSaving(false);
    }
  };

  const history = donationData?.history || [];
  const unverifiedHistory = donationData?.unverifiedHistory || [];
  const totalDonations = donationData?.totalDonations ?? history.length;

  return (
    <div className="space-y-6">
      <PageHeader
        title="Donation History"
        description="Verified in-app donations, donor statistics, and recipient feedback."
        breadcrumbs={[{ label: 'Dashboard', to: '/' }, { label: 'Donation History' }]}
        actions={
          <Button variant="primary" size="sm" leftIcon={<Plus className="w-4 h-4" />} onClick={() => setAddOpen(true)}>
            Log External Donation
          </Button>
        }
      />

      {isLoading ? (
        <LoadingSpinner label="Loading donation history..." fullHeight />
      ) : error ? (
        <ErrorAlert title="Donation History Unavailable" message={error} onRetry={() => void loadDonations()} />
      ) : (
        <>
          {/* Donor Summary Card */}
          <Card className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div>
                <h2 className="text-base font-bold text-slate-900">
                  {user?.full_name || 'Donor'} · {user?.blood_group || 'Not set'}
                </h2>
                <p className="text-xs text-slate-500 mt-0.5">
                  Donor Status:{' '}
                  <span className="font-semibold text-[#D32F2F]">
                    {donationData?.donorStatus || (totalDonations > 0 ? 'Verified Donor' : 'New Donor')}
                  </span>
                </p>
              </div>
              <span className="px-3 py-1 rounded-full text-xs font-bold bg-[#FFEBEE] text-[#D32F2F]">
                Total Verified Donations: {totalDonations}
              </span>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 text-xs">
              <div className="rounded-xl border border-slate-200 bg-slate-50 p-3">
                <p className="text-slate-500">Last Donation</p>
                <p className="mt-1 font-bold text-slate-900">
                  {donationData?.lastDonation || 'No previous donation recorded'}
                </p>
              </div>
              <div className="rounded-xl border border-slate-200 bg-slate-50 p-3">
                <p className="text-slate-500">Time Since Last Donation</p>
                <p className="mt-1 font-bold text-slate-900">
                  {donationData?.timeSinceLastDonation || 'No verified donation recorded'}
                </p>
              </div>
              <div className="rounded-xl border border-slate-200 bg-slate-50 p-3">
                <p className="text-slate-500">First Recorded Donation</p>
                <p className="mt-1 font-bold text-slate-900">
                  {donationData?.firstDonation || 'No previous donation recorded'}
                </p>
              </div>
            </div>
          </Card>

          {/* Verified Donations */}
          <SectionCard title="Verified Donation History" subtitle="Only recipient-confirmed completed donations">
            {history.length === 0 ? (
              <EmptyState
                icon={<History className="w-6 h-6" />}
                title="No completed donations recorded"
                description="Verified in-app donations will appear here automatically after recipient confirmation."
              />
            ) : (
              <div className="space-y-3">
                {history.map((item) => (
                  <div
                    key={item.id}
                    className="rounded-xl border border-slate-200 p-3.5 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                  >
                    <div>
                      <div className="flex flex-wrap items-center gap-2">
                        <h3 className="text-sm font-bold text-slate-900">{item.date}</h3>
                        <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[11px] font-bold bg-emerald-50 text-emerald-700">
                          <CheckCircle2 className="w-3 h-3" />
                          Completed and Verified
                        </span>
                      </div>
                      <p className="text-xs text-slate-600 mt-1">
                        {item.facilityName} · {item.units} unit(s)
                        {item.recipientName ? ` · Recipient: ${item.recipientName}` : ''}
                        {item.requestCode ? ` · Request #${item.requestCode}` : ''}
                      </p>
                    </div>
                    {item.feedback && (
                      <span
                        className={`self-start sm:self-center px-2.5 py-1 rounded-full text-xs font-bold ${
                          item.feedback.sentiment === 'POSITIVE'
                            ? 'bg-emerald-50 text-emerald-700'
                            : item.feedback.sentiment === 'NEGATIVE'
                              ? 'bg-rose-50 text-[#D32F2F]'
                              : 'bg-slate-100 text-slate-700'
                        }`}
                      >
                        {item.feedback.sentiment} · {item.feedback.rating}★
                      </span>
                    )}
                  </div>
                ))}
              </div>
            )}
          </SectionCard>

          {/* Feedback Dashboard */}
          <SectionCard title="Donor Feedback & Ratings" subtitle="Calculated from genuine classified recipient feedback">
            {!feedbackStats || feedbackStats.totalFeedbackCount === 0 ? (
              <p className="text-sm text-slate-500">No feedback yet</p>
            ) : (
              <div className="space-y-4">
                <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs">
                  <div className="rounded-xl border border-emerald-200 bg-emerald-50 p-3">
                    <p className="text-emerald-700 font-medium">Positive Feedback</p>
                    <p className="mt-1 text-lg font-bold text-emerald-800">
                      {feedbackStats.positivePercentage}%
                    </p>
                  </div>
                  <div className="rounded-xl border border-rose-200 bg-rose-50 p-3">
                    <p className="text-[#D32F2F] font-medium">Negative Feedback</p>
                    <p className="mt-1 text-lg font-bold text-[#B71C1C]">
                      {feedbackStats.negativePercentage}%
                    </p>
                  </div>
                  <div className="rounded-xl border border-slate-200 bg-slate-50 p-3">
                    <p className="text-slate-500 font-medium">Classified Feedback</p>
                    <p className="mt-1 text-lg font-bold text-slate-900">
                      {feedbackStats.totalClassifiedCount}
                    </p>
                  </div>
                  <div className="rounded-xl border border-amber-200 bg-amber-50 p-3">
                    <p className="text-amber-800 font-medium">Average Rating</p>
                    <p className="mt-1 text-lg font-bold text-amber-900 inline-flex items-center gap-1">
                      <Star className="w-4 h-4 fill-amber-500 text-amber-500" />
                      {feedbackStats.averageRating}
                    </p>
                  </div>
                </div>

                <div className="space-y-2">
                  {feedbackStats.recentComments.map((fb) => (
                    <div key={fb.id} className="rounded-xl border border-slate-200 p-3 text-xs">
                      <div className="flex flex-wrap items-center justify-between gap-2">
                        <span className="font-bold text-slate-900">
                          {fb.recipientName} · {fb.createdAt}
                        </span>
                        <span
                          className={`px-2 py-0.5 rounded-full font-bold ${
                            fb.sentiment === 'POSITIVE'
                              ? 'bg-emerald-50 text-emerald-700'
                              : fb.sentiment === 'NEGATIVE'
                                ? 'bg-rose-50 text-[#D32F2F]'
                                : 'bg-slate-100 text-slate-700'
                          }`}
                        >
                          {fb.sentiment} · {fb.rating}★
                        </span>
                      </div>
                      {fb.comment && <p className="mt-1 text-slate-600">{fb.comment}</p>}
                    </div>
                  ))}
                </div>
              </div>
            )}
          </SectionCard>

          {unverifiedHistory.length > 0 && (
            <SectionCard title="Self-Reported External Donations (Unverified)" subtitle="Not counted toward verified in-app donation totals">
              <div className="space-y-2">
                {unverifiedHistory.map((item) => (
                  <div key={item.id} className="rounded-xl border border-slate-200 p-3 flex items-center justify-between text-xs">
                    <div>
                      <p className="font-bold text-slate-800">{item.facilityName}</p>
                      <p className="text-slate-500">{item.date} · {item.units} unit(s)</p>
                    </div>
                    <span className="px-2.5 py-1 rounded-full font-semibold bg-amber-50 text-amber-800">
                      Unverified (Self-reported)
                    </span>
                  </div>
                ))}
              </div>
            </SectionCard>
          )}
        </>
      )}

      <Modal
        open={addOpen}
        onClose={() => setAddOpen(false)}
        title="Log External Blood Donation"
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setAddOpen(false)}>
              Cancel
            </Button>
            <Button type="submit" form="log-donation-form" variant="primary" size="sm" isLoading={isSaving}>
              Save Self-Report
            </Button>
          </>
        }
      >
        <form id="log-donation-form" onSubmit={(e) => void handleAdd(e)} className="space-y-4">
          <Input
            label="Hospital / Blood Bank"
            placeholder="Enter facility name"
            value={facilityName}
            onChange={(e) => setFacilityName(e.target.value)}
            required
          />
          <Input
            label="Donation Date"
            type="date"
            value={date}
            onChange={(e) => setDate(e.target.value)}
          />
          <Input
            label="Units Donated"
            type="number"
            min={1}
            max={3}
            value={units}
            onChange={(e) => setUnits(e.target.value)}
          />
        </form>
      </Modal>
    </div>
  );
}
