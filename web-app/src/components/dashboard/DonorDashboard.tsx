import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Activity,
  Bot,
  ClipboardCheck,
  Droplets,
  History,
  Power,
  Radar,
  ShieldCheck,
} from 'lucide-react';
import { notificationService, requestService, userService } from '../../api';
import { useAuth } from '../../context/AuthContext';
import type {
  BloodRequestDto,
  DonorDashboardDto,
  NotificationItemDto,
  UserProfileDto,
} from '../../types';
import { Button, Card, EmptyState, ErrorAlert, SectionCard, useToast } from '../ui';
import { PageHeader } from '../ui/PageHeader';
import {
  DashboardSkeleton,
  NotificationsSection,
  ProfileSummaryCard,
  StatCard,
} from './DashboardShared';

export function DonorDashboard({ user }: { user: UserProfileDto }) {
  const { refreshProfile } = useAuth();
  const { showToast } = useToast();

  const [dashboard, setDashboard] = useState<DonorDashboardDto | null>(null);
  const [requests, setRequests] = useState<BloodRequestDto[]>([]);
  const [notifications, setNotifications] = useState<NotificationItemDto[]>([]);
  const [unreadCount, setUnreadCount] = useState(0);

  const [isLoading, setIsLoading] = useState(true);
  const [isTogglingAvail, setIsTogglingAvail] = useState(false);
  const [dashError, setDashError] = useState<string | null>(null);
  const [requestsError, setRequestsError] = useState<string | null>(null);
  const [notifError, setNotifError] = useState<string | null>(null);

  const loadDashboard = useCallback(async () => {
    setIsLoading(true);
    setDashError(null);
    setRequestsError(null);
    setNotifError(null);

    const [dashRes, reqRes, notifRes] = await Promise.allSettled([
      userService.getDonorDashboard(),
      requestService.getRequests(),
      notificationService.getNotifications(),
    ]);

    if (dashRes.status === 'fulfilled') {
      setDashboard(dashRes.value);
    } else {
      setDashError(
        dashRes.reason instanceof Error ? dashRes.reason.message : 'Failed to load donor metrics.'
      );
    }

    if (reqRes.status === 'fulfilled') {
      setRequests(reqRes.value?.requests || []);
    } else {
      setRequestsError(
        reqRes.reason instanceof Error ? reqRes.reason.message : 'Failed to load blood requests.'
      );
    }

    if (notifRes.status === 'fulfilled') {
      setNotifications(notifRes.value?.notifications || []);
      setUnreadCount(notifRes.value?.unreadCount || 0);
    } else {
      setNotifError(
        notifRes.reason instanceof Error ? notifRes.reason.message : 'Failed to load notifications.'
      );
    }

    setIsLoading(false);
  }, []);

  useEffect(() => {
    void loadDashboard();
  }, [loadDashboard]);

  const currentAvailability =
    dashboard?.isAvailable ??
    (typeof user.is_available === 'boolean'
      ? user.is_available
      : user.is_available === 1 || user.is_available === '1' || user.is_available === 'true');

  const handleToggleAvailability = async () => {
    if (isTogglingAvail) return;
    const nextValue = !currentAvailability;
    setIsTogglingAvail(true);
    try {
      await userService.updateAvailability(nextValue);
      setDashboard((prev) => (prev ? { ...prev, isAvailable: nextValue } : prev));
      await refreshProfile();
      showToast(
        nextValue ? 'You are now marked as Available to donate.' : 'Availability paused.',
        'success'
      );
    } catch (err) {
      const msg = err instanceof Error ? err.message : 'Failed to update availability.';
      showToast(msg, 'error');
    } finally {
      setIsTogglingAvail(false);
    }
  };

  if (isLoading) {
    return <DashboardSkeleton />;
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Donor Dashboard"
        description={`Welcome, ${user.full_name}. Manage your donation availability and view nearby requests.`}
        breadcrumbs={[{ label: 'Dashboard' }]}
        actions={
          <>
            <Link to="/eligibility">
              <Button variant="outline" size="sm" leftIcon={<ClipboardCheck className="w-4 h-4 text-[#2563EB]" />}>
                Eligibility
              </Button>
            </Link>
            <Link to="/donations">
              <Button variant="outline" size="sm" leftIcon={<History className="w-4 h-4 text-[#D32F2F]" />}>
                Donation History
              </Button>
            </Link>
          </>
        }
      />

      {/* Donor Welcome & Availability Hero Card */}
      <Card className="bg-gradient-to-r from-white to-[#FFF8F9] border-rose-100">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div className="flex items-center gap-4 min-w-0">
            <img
              src="/app_logo.png"
              alt="Blood Donor Finder"
              className="w-12 h-12 rounded-2xl object-contain shrink-0"
            />
            <div className="min-w-0">
              <div className="flex flex-wrap items-center gap-2">
                <span className="px-2.5 py-0.5 rounded-full text-xs font-bold bg-[#FFEBEE] text-[#D32F2F]">
                  Donor · {user.blood_group || 'O+'}
                </span>
                <span
                  className={`px-2.5 py-0.5 rounded-full text-xs font-bold ${
                    currentAvailability
                      ? 'bg-emerald-50 text-emerald-700'
                      : 'bg-slate-100 text-slate-600'
                  }`}
                >
                  {currentAvailability ? 'Available to Donate' : 'Unavailable'}
                </span>
              </div>
              <p className="mt-1.5 text-sm text-slate-600 truncate">
                Area: <span className="font-semibold text-slate-800">{user.area_name || 'Not set'}</span>
              </p>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <Button
              variant={currentAvailability ? 'outline' : 'primary'}
              size="sm"
              isLoading={isTogglingAvail}
              leftIcon={<Power className="w-4 h-4" />}
              onClick={() => void handleToggleAvailability()}
            >
              {currentAvailability ? 'Pause Availability' : 'Go Available'}
            </Button>
            <Link to="/ai-guide">
              <Button variant="secondary" size="sm" leftIcon={<Bot className="w-4 h-4" />}>
                AI Blood Guide
              </Button>
            </Link>
          </div>
        </div>
      </Card>

      {/* Donor Metrics (Only from /me/dashboard) */}
      {dashError && !dashboard ? (
        <ErrorAlert title="Donor Metrics Unavailable" message={dashError} onRetry={() => void loadDashboard()} />
      ) : (
        dashboard && (
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
            <StatCard
              label="Readiness Score"
              value={`${dashboard.donationReadinessScore}/100`}
              icon={<ShieldCheck className="w-5 h-5" />}
              tone="green"
            />
            <StatCard
              label="Recorded Donations"
              value={dashboard.totalDonations}
              icon={<Droplets className="w-5 h-5" />}
              tone="red"
            />
            <StatCard
              label="Days Since Last"
              value={dashboard.daysRested !== null ? `${dashboard.daysRested}d` : '—'}
              sublabel={dashboard.daysRested === null ? 'No verified donation' : 'Recovery period'}
              icon={<Activity className="w-5 h-5" />}
              tone="blue"
            />
            <StatCard
              label="Alert Radius"
              value={`${dashboard.alertRadiusKm} km`}
              sublabel={dashboard.geofenceActive ? 'Geofence active' : 'Geofence off'}
              icon={<Radar className="w-5 h-5" />}
              tone="slate"
            />
          </div>
        )
      )}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Blood Requests Available to Donor */}
        <SectionCard
          title="Blood Requests"
          subtitle="Real request records from /requests"
          action={
            <Link to="/requests">
              <Button variant="ghost" size="sm">
                View All
              </Button>
            </Link>
          }
        >
          {requestsError ? (
            <ErrorAlert title="Unable to Load Requests" message={requestsError} onRetry={() => void loadDashboard()} />
          ) : requests.length === 0 ? (
            <EmptyState
              icon={<Droplets className="w-5 h-5" />}
              title="No blood requests right now"
              description="When compatible recipients send requests in your area, they will appear here."
            />
          ) : (
            <div className="space-y-3">
              {requests.slice(0, 4).map((req) => (
                <div
                  key={req.id}
                  className="rounded-xl border border-slate-200 p-3.5 flex flex-col sm:flex-row sm:items-center justify-between gap-2"
                >
                  <div className="min-w-0">
                    <div className="flex items-center gap-2">
                      <span className="px-2 py-0.5 rounded-md text-xs font-bold bg-[#FFEBEE] text-[#D32F2F]">
                        {req.bloodGroup}
                      </span>
                      <p className="text-sm font-bold text-slate-900 truncate">{req.hospitalName}</p>
                    </div>
                    <p className="mt-1 text-xs text-slate-500">
                      Recipient: {req.recipientName} · {req.units} unit(s) · {req.urgency}
                    </p>
                  </div>
                  <span className="self-start sm:self-center px-2.5 py-1 rounded-full text-xs font-semibold bg-slate-100 text-slate-700 shrink-0">
                    {req.status}
                  </span>
                </div>
              ))}
            </div>
          )}
        </SectionCard>

        <div className="space-y-6">
          <ProfileSummaryCard user={user} />
          <NotificationsSection
            notifications={notifications}
            unreadCount={unreadCount}
            isLoading={false}
            error={notifError}
            onRetry={() => void loadDashboard()}
          />
        </div>
      </div>
    </div>
  );
}
