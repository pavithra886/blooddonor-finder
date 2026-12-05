import type { ReactNode } from 'react';
import { Link } from 'react-router-dom';
import { Bell, MapPin, Phone, User } from 'lucide-react';
import { Button, Card, EmptyState, ErrorAlert, SectionCard } from '../ui';
import type { NotificationItemDto, UserProfileDto } from '../../types';

export function DashboardSkeleton() {
  return (
    <div className="space-y-6 animate-pulse" aria-label="Loading dashboard">
      <div className="h-32 rounded-2xl bg-white border border-slate-200 p-6 flex items-center justify-between">
        <div className="space-y-3 w-2/3">
          <div className="h-5 w-48 bg-slate-200 rounded-lg" />
          <div className="h-4 w-72 max-w-full bg-slate-100 rounded-lg" />
        </div>
        <div className="h-12 w-12 rounded-2xl bg-slate-200" />
      </div>

      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        {[0, 1, 2, 3].map((idx) => (
          <div key={idx} className="h-24 rounded-2xl bg-white border border-slate-200 p-4 space-y-2">
            <div className="h-3 w-20 bg-slate-100 rounded" />
            <div className="h-6 w-14 bg-slate-200 rounded" />
          </div>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="h-56 rounded-2xl bg-white border border-slate-200 p-5 space-y-3">
          <div className="h-4 w-40 bg-slate-200 rounded" />
          <div className="h-16 bg-slate-100 rounded-xl" />
          <div className="h-16 bg-slate-100 rounded-xl" />
        </div>
        <div className="h-56 rounded-2xl bg-white border border-slate-200 p-5 space-y-3">
          <div className="h-4 w-40 bg-slate-200 rounded" />
          <div className="h-16 bg-slate-100 rounded-xl" />
          <div className="h-16 bg-slate-100 rounded-xl" />
        </div>
      </div>
    </div>
  );
}

export function StatCard({
  label,
  value,
  sublabel,
  icon,
  tone = 'slate',
}: {
  label: string;
  value: string | number;
  sublabel?: string;
  icon: ReactNode;
  tone?: 'red' | 'blue' | 'green' | 'slate';
}) {
  const toneClasses = {
    red: 'bg-[#FFEBEE] text-[#D32F2F]',
    blue: 'bg-[#EFF6FF] text-[#2563EB]',
    green: 'bg-emerald-50 text-emerald-700',
    slate: 'bg-slate-100 text-slate-700',
  }[tone];

  return (
    <Card padding="sm" className="flex items-start justify-between gap-2 sm:gap-3">
      <div className="min-w-0">
        <p className="text-xs font-medium text-slate-500 leading-snug line-clamp-2">{label}</p>
        <p className="mt-1 text-xl sm:text-2xl font-bold text-slate-900">{value}</p>
        {sublabel && <p className="mt-0.5 text-[11px] text-slate-500 truncate">{sublabel}</p>}
      </div>
      <div className={`w-9 h-9 sm:w-10 sm:h-10 rounded-xl flex items-center justify-center shrink-0 ${toneClasses}`}>
        {icon}
      </div>
    </Card>
  );
}

export function ProfileSummaryCard({ user }: { user: UserProfileDto }) {
  return (
    <SectionCard
      title="Your Profile"
      subtitle="Synced from authenticated account (/me)"
      action={
        <Link to="/settings">
          <Button variant="outline" size="sm">
            Settings
          </Button>
        </Link>
      }
    >
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-sm">
        <div className="flex items-center gap-2.5 text-slate-700">
          <User className="w-4 h-4 text-[#D32F2F] shrink-0" />
          <span className="truncate">
            <span className="text-slate-500">Name:</span>{' '}
            <span className="font-semibold">{user.full_name}</span>
          </span>
        </div>
        <div className="flex items-center gap-2.5 text-slate-700">
          <Phone className="w-4 h-4 text-[#2563EB] shrink-0" />
          <span className="truncate">
            <span className="text-slate-500">Phone:</span>{' '}
            <span className="font-semibold">{user.phone?.trim() || 'Not provided'}</span>
          </span>
        </div>
        <div className="flex items-center gap-2.5 text-slate-700">
          <MapPin className="w-4 h-4 text-[#D32F2F] shrink-0" />
          <span className="truncate">
            <span className="text-slate-500">Area:</span>{' '}
            <span className="font-semibold">{user.area_name || 'Not set'}</span>
          </span>
        </div>
        <div className="flex items-center gap-2.5 text-slate-700">
          <span className="inline-flex items-center justify-center px-2 py-0.5 rounded-md text-xs font-bold bg-[#FFEBEE] text-[#D32F2F]">
            {user.blood_group || 'O+'}
          </span>
          <span className="truncate text-slate-600">
            {user.age > 0 ? `${user.age} yrs` : 'Age not set'} · {user.gender || 'Other'}
          </span>
        </div>
      </div>
    </SectionCard>
  );
}

export function NotificationsSection({
  notifications,
  unreadCount,
  isLoading,
  error,
  onRetry,
}: {
  notifications: NotificationItemDto[];
  unreadCount: number;
  isLoading: boolean;
  error: string | null;
  onRetry: () => void;
}) {
  return (
    <SectionCard
      title="Recent Notifications"
      subtitle={unreadCount > 0 ? `${unreadCount} unread alert(s)` : 'Latest activity'}
      action={
        <Link to="/notifications">
          <Button variant="ghost" size="sm">
            View All
          </Button>
        </Link>
      }
    >
      {isLoading ? (
        <div className="space-y-2 animate-pulse">
          <div className="h-14 rounded-xl bg-slate-100" />
          <div className="h-14 rounded-xl bg-slate-100" />
        </div>
      ) : error ? (
        <ErrorAlert title="Notifications Unavailable" message={error} onRetry={onRetry} />
      ) : notifications.length === 0 ? (
        <EmptyState
          icon={<Bell className="w-5 h-5" />}
          title="No notifications yet"
          description="Alerts about nearby donors or blood request updates will appear here."
        />
      ) : (
        <div className="space-y-2.5">
          {notifications.slice(0, 4).map((n) => (
            <div
              key={n.id}
              className={`rounded-xl border p-3 ${
                n.isRead ? 'border-slate-100 bg-slate-50/50' : 'border-rose-100 bg-[#FFF8F9]'
              }`}
            >
              <div className="flex items-center justify-between gap-2">
                <p className="text-sm font-semibold text-slate-900 truncate">{n.title}</p>
                <span className="text-[11px] text-slate-400 shrink-0">{n.time}</span>
              </div>
              <p className="mt-0.5 text-xs text-slate-600 line-clamp-2">{n.message}</p>
            </div>
          ))}
        </div>
      )}
    </SectionCard>
  );
}
