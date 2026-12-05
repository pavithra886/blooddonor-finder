import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Bot, CheckCircle2, Clock, Droplets, Search, Siren, Users } from 'lucide-react';
import { notificationService, requestService } from '../../api';
import type {
  BloodRequestDto,
  NotificationItemDto,
  RequestStatsDto,
  UserProfileDto,
} from '../../types';
import { Button, Card, EmptyState, ErrorAlert, SectionCard } from '../ui';
import { PageHeader } from '../ui/PageHeader';
import {
  DashboardSkeleton,
  NotificationsSection,
  ProfileSummaryCard,
  StatCard,
} from './DashboardShared';

export function RecipientDashboard({ user }: { user: UserProfileDto }) {
  const [requests, setRequests] = useState<BloodRequestDto[]>([]);
  const [stats, setStats] = useState<RequestStatsDto | null>(null);
  const [notifications, setNotifications] = useState<NotificationItemDto[]>([]);
  const [unreadCount, setUnreadCount] = useState(0);

  const [isLoading, setIsLoading] = useState(true);
  const [requestsError, setRequestsError] = useState<string | null>(null);
  const [statsError, setStatsError] = useState<string | null>(null);
  const [notifError, setNotifError] = useState<string | null>(null);

  const loadDashboard = useCallback(async () => {
    setIsLoading(true);
    setRequestsError(null);
    setStatsError(null);
    setNotifError(null);

    const [reqRes, statsRes, notifRes] = await Promise.allSettled([
      requestService.getRequests(),
      requestService.getRequestStats(),
      notificationService.getNotifications(),
    ]);

    if (reqRes.status === 'fulfilled') {
      setRequests(reqRes.value?.requests || []);
      if (reqRes.value?.stats && statsRes.status === 'rejected') {
        setStats(reqRes.value.stats);
      }
    } else {
      setRequestsError(
        reqRes.reason instanceof Error ? reqRes.reason.message : 'Failed to load blood requests.'
      );
    }

    if (statsRes.status === 'fulfilled') {
      setStats(statsRes.value);
    } else {
      setStatsError(
        statsRes.reason instanceof Error ? statsRes.reason.message : 'Failed to load request stats.'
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

  if (isLoading) {
    return <DashboardSkeleton />;
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Recipient Portal"
        description={`Welcome, ${user.full_name}. Search compatible donors or manage your blood requests.`}
        breadcrumbs={[{ label: 'Dashboard' }]}
        actions={
          <>
            <Link to="/find-donors">
              <Button variant="secondary" size="sm" leftIcon={<Search className="w-4 h-4" />}>
                Find Donors
              </Button>
            </Link>
            <Link to="/emergency">
              <Button variant="primary" size="sm" leftIcon={<Siren className="w-4 h-4" />}>
                Emergency Request
              </Button>
            </Link>
          </>
        }
      />

      {/* Welcome & Role Hero Card */}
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
                <span className="px-2.5 py-0.5 rounded-full text-xs font-bold bg-[#EFF6FF] text-[#2563EB]">
                  Recipient
                </span>
                <span className="px-2.5 py-0.5 rounded-full text-xs font-bold bg-[#FFEBEE] text-[#D32F2F]">
                  Blood Group: {user.blood_group || 'O+'}
                </span>
              </div>
              <p className="mt-1.5 text-sm text-slate-600 truncate">
                Area: <span className="font-semibold text-slate-800">{user.area_name || 'Not set'}</span>
              </p>
            </div>
          </div>

          <div className="flex flex-wrap gap-2">
            <Link to="/ai-guide">
              <Button variant="outline" size="sm" leftIcon={<Bot className="w-4 h-4 text-[#2563EB]" />}>
                AI Blood Guide
              </Button>
            </Link>
            <Link to="/requests">
              <Button variant="outline" size="sm" leftIcon={<Droplets className="w-4 h-4 text-[#D32F2F]" />}>
                All Requests
              </Button>
            </Link>
          </div>
        </div>
      </Card>

      {/* Request Statistics (Only from real backend response) */}
      {statsError && !stats ? (
        <ErrorAlert title="Statistics Unavailable" message={statsError} onRetry={() => void loadDashboard()} />
      ) : (
        stats && (
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
            <StatCard
              label="Pending Requests"
              value={stats.pending}
              icon={<Clock className="w-5 h-5" />}
              tone="red"
            />
            <StatCard
              label="Accepted"
              value={stats.accepted}
              icon={<CheckCircle2 className="w-5 h-5" />}
              tone="green"
            />
            <StatCard
              label="Fulfilled"
              value={stats.fulfilled}
              icon={<Droplets className="w-5 h-5" />}
              tone="blue"
            />
            <StatCard
              label="Registered Donors"
              value={stats.registered_donors_count}
              icon={<Users className="w-5 h-5" />}
              tone="slate"
            />
          </div>
        )
      )}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Recipient Blood Requests */}
        <SectionCard
          title="Your Blood Requests"
          subtitle="Live records from /requests"
          action={
            <Link to="/requests">
              <Button variant="ghost" size="sm">
                Manage
              </Button>
            </Link>
          }
        >
          {requestsError ? (
            <ErrorAlert title="Unable to Load Requests" message={requestsError} onRetry={() => void loadDashboard()} />
          ) : requests.length === 0 ? (
            <EmptyState
              icon={<Droplets className="w-5 h-5" />}
              title="No blood requests yet"
              description="When you submit a blood request, its real-time status and matched donor details will appear here."
              action={
                <Link to="/emergency">
                  <Button variant="primary" size="sm">
                    Create Blood Request
                  </Button>
                </Link>
              }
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
                      {req.units} unit(s) · {req.urgency} · Needed: {req.neededByTime}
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
