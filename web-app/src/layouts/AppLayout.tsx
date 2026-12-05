import { useState, type ReactNode } from 'react';
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom';
import {
  Bell,
  ChevronLeft,
  ChevronRight,
  LogOut,
  Menu,
  RefreshCw,
  UserCircle2,
  X,
} from 'lucide-react';
import { ConfirmDialog, useToast } from '../components/ui';
import { APP_NAV_ITEMS, type NavItem } from '../config/navigation';
import { useAuth } from '../context/AuthContext';

interface AppLayoutProps {
  children: ReactNode;
}

const sectionLabels: Record<NavItem['section'], string> = {
  core: 'Core',
  donor: 'Donor Tools',
  resources: 'Resources',
};

export function AppLayout({ children }: AppLayoutProps) {
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [logoutConfirmOpen, setLogoutConfirmOpen] = useState(false);
  const [isLoggingOut, setIsLoggingOut] = useState(false);
  const location = useLocation();
  const navigate = useNavigate();
  const { user, logout, switchRole, isRoleSwitching } = useAuth();
  const { showToast } = useToast();

  const currentRole = user?.current_role === 'Donor' ? 'Donor' : 'Recipient';
  const nextRole = currentRole === 'Donor' ? 'Recipient' : 'Donor';

  const handleSwitchRole = async () => {
    if (isRoleSwitching) return;
    try {
      await switchRole(nextRole);
      showToast(`Switched active role to ${nextRole}.`, 'success');
    } catch (err) {
      const msg = err instanceof Error ? err.message : 'Unable to switch role.';
      showToast(msg, 'error');
    }
  };

  const handleConfirmLogout = async () => {
    setIsLoggingOut(true);
    try {
      await logout();
      setLogoutConfirmOpen(false);
      showToast('Signed out successfully.', 'info');
      navigate('/login', { replace: true });
    } finally {
      setIsLoggingOut(false);
    }
  };

  const currentNav =
    APP_NAV_ITEMS.find((item) => item.path === location.pathname) || APP_NAV_ITEMS[0];

  const groupedNav: Array<{ section: NavItem['section']; items: NavItem[] }> = [
    { section: 'core', items: APP_NAV_ITEMS.filter((i) => i.section === 'core') },
    { section: 'donor', items: APP_NAV_ITEMS.filter((i) => i.section === 'donor') },
    { section: 'resources', items: APP_NAV_ITEMS.filter((i) => i.section === 'resources') },
  ];

  const mobileBottomItems = APP_NAV_ITEMS.slice(0, 4);

  return (
    <div className="min-h-screen bg-[#FFF8F9] text-slate-900 flex overflow-x-hidden">
      {/* Desktop Collapsible Sidebar */}
      <aside
        className={`hidden lg:flex flex-col shrink-0 bg-white border-r border-slate-200 transition-all duration-200 ${
          sidebarCollapsed ? 'w-20' : 'w-64'
        }`}
      >
        {/* Brand Row */}
        <div className="h-16 px-4 border-b border-slate-100 flex items-center justify-between gap-2">
          <Link to="/" className="flex items-center gap-2.5 min-w-0">
            <img
              src="/app_logo.png"
              alt="Blood Donor Finder"
              className="w-9 h-9 rounded-xl object-contain shrink-0"
            />
            {!sidebarCollapsed && (
              <div className="min-w-0">
                <p className="text-sm font-bold text-slate-900 truncate">Blood Donor Finder</p>
                <p className="text-[11px] font-semibold text-[#D32F2F] truncate">
                  Find. Connect. Save Lives.
                </p>
              </div>
            )}
          </Link>

          <button
            type="button"
            onClick={() => setSidebarCollapsed((c) => !c)}
            aria-label={sidebarCollapsed ? 'Expand sidebar' : 'Collapse sidebar'}
            className="p-1.5 rounded-lg text-slate-500 hover:bg-slate-100 hover:text-slate-800 cursor-pointer shrink-0"
          >
            {sidebarCollapsed ? (
              <ChevronRight className="w-4 h-4" />
            ) : (
              <ChevronLeft className="w-4 h-4" />
            )}
          </button>
        </div>

        {/* Sidebar Links */}
        <nav className="flex-1 overflow-y-auto px-3 py-4 space-y-5" aria-label="Sidebar Navigation">
          {groupedNav.map((group) => (
            <div key={group.section} className="space-y-1">
              {!sidebarCollapsed && (
                <p className="px-3 text-[11px] font-bold uppercase tracking-wider text-slate-400">
                  {sectionLabels[group.section]}
                </p>
              )}
              {group.items.map((item) => {
                const Icon = item.icon;
                return (
                  <NavLink
                    key={item.id}
                    to={item.path}
                    title={sidebarCollapsed ? item.label : undefined}
                    className={({ isActive }) =>
                      `flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition-colors ${
                        isActive
                          ? 'bg-[#FFEBEE] text-[#D32F2F] font-semibold'
                          : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
                      } ${sidebarCollapsed ? 'justify-center' : ''}`
                    }
                  >
                    <Icon className="w-5 h-5 shrink-0" />
                    {!sidebarCollapsed && <span className="truncate">{item.label}</span>}
                  </NavLink>
                );
              })}
            </div>
          ))}
        </nav>

        {/* Sidebar Footer Note */}
        {!sidebarCollapsed && (
          <div className="p-4 border-t border-slate-100 text-xs text-slate-500">
            <p className="font-semibold text-slate-700">Emergency Helpline</p>
            <p className="mt-0.5 text-[#D32F2F] font-bold">112 / 108</p>
          </div>
        )}
      </aside>

      {/* Mobile / Tablet Slide-over Navigation Drawer */}
      {mobileMenuOpen && (
        <div className="fixed inset-0 z-50 lg:hidden flex">
          <div
            className="fixed inset-0 bg-slate-900/50"
            onClick={() => setMobileMenuOpen(false)}
          />
          <div className="relative z-10 w-72 max-w-[85vw] bg-white h-full flex flex-col shadow-xl">
            <div className="h-16 px-4 border-b border-slate-100 flex items-center justify-between">
              <Link
                to="/"
                onClick={() => setMobileMenuOpen(false)}
                className="flex items-center gap-2.5 min-w-0"
              >
                <img
                  src="/app_logo.png"
                  alt="Blood Donor Finder"
                  className="w-9 h-9 rounded-xl object-contain shrink-0"
                />
                <div className="min-w-0">
                  <p className="text-sm font-bold text-slate-900 truncate">Blood Donor Finder</p>
                  <p className="text-[11px] font-semibold text-[#D32F2F] truncate">
                    Find. Connect. Save Lives.
                  </p>
                </div>
              </Link>
              <button
                type="button"
                onClick={() => setMobileMenuOpen(false)}
                aria-label="Close navigation menu"
                className="p-2 rounded-lg text-slate-500 hover:bg-slate-100 cursor-pointer"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <nav className="flex-1 overflow-y-auto px-3 py-4 space-y-5" aria-label="Mobile Navigation">
              {groupedNav.map((group) => (
                <div key={group.section} className="space-y-1">
                  <p className="px-3 text-[11px] font-bold uppercase tracking-wider text-slate-400">
                    {sectionLabels[group.section]}
                  </p>
                  {group.items.map((item) => {
                    const Icon = item.icon;
                    return (
                      <NavLink
                        key={item.id}
                        to={item.path}
                        onClick={() => setMobileMenuOpen(false)}
                        className={({ isActive }) =>
                          `flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition-colors ${
                            isActive
                              ? 'bg-[#FFEBEE] text-[#D32F2F] font-semibold'
                              : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
                          }`
                        }
                      >
                        <Icon className="w-5 h-5 shrink-0" />
                        <span className="truncate">{item.label}</span>
                      </NavLink>
                    );
                  })}
                </div>
              ))}
            </nav>

            {user && (
              <div className="p-3 border-t border-slate-100">
                <button
                  type="button"
                  onClick={() => {
                    setMobileMenuOpen(false);
                    void handleSwitchRole();
                  }}
                  disabled={isRoleSwitching}
                  className="w-full flex items-center justify-center gap-2 rounded-xl border border-slate-200 bg-slate-50 px-3 py-2.5 text-xs font-semibold text-slate-700 hover:bg-slate-100 cursor-pointer disabled:opacity-50"
                >
                  <RefreshCw className={`w-3.5 h-3.5 text-[#2563EB] ${isRoleSwitching ? 'animate-spin' : ''}`} />
                  <span>Switch to {nextRole}</span>
                </button>
              </div>
            )}
          </div>
        </div>
      )}

      {/* Main Column */}
      <div className="flex-1 min-w-0 flex flex-col min-h-screen">
        {/* Top Header */}
        <header className="sticky top-0 z-30 h-16 bg-white/95 backdrop-blur border-b border-slate-200 px-4 sm:px-6 flex items-center justify-between gap-3">
          <div className="flex items-center gap-3 min-w-0">
            <button
              type="button"
              onClick={() => setMobileMenuOpen(true)}
              aria-label="Open navigation menu"
              className="lg:hidden p-2 -ml-2 rounded-xl text-slate-600 hover:bg-slate-100 cursor-pointer"
            >
              <Menu className="w-5 h-5" />
            </button>

            <Link to="/" className="lg:hidden flex items-center gap-2 shrink-0">
              <img
                src="/app_logo.png"
                alt="Blood Donor Finder"
                className="w-8 h-8 rounded-lg object-contain"
              />
            </Link>

            <div className="min-w-0">
              <p className="text-sm sm:text-base font-bold text-slate-900 truncate">
                {currentNav.label}
              </p>
              <p className="hidden sm:block text-xs text-slate-500 truncate">
                Blood Donor Finder Web Portal
              </p>
            </div>
          </div>

          {/* Right Controls: Role Switch, Notifications, User Profile, Logout */}
          <div className="flex items-center gap-2 sm:gap-2.5 shrink-0">
            {user && (
              <button
                type="button"
                onClick={() => void handleSwitchRole()}
                disabled={isRoleSwitching}
                className="hidden sm:inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-2.5 py-1.5 text-xs font-semibold text-slate-700 hover:bg-slate-50 cursor-pointer disabled:opacity-50"
              >
                <RefreshCw className={`w-3.5 h-3.5 text-[#2563EB] ${isRoleSwitching ? 'animate-spin' : ''}`} />
                <span>Switch to {nextRole}</span>
              </button>
            )}

            <Link
              to="/notifications"
              aria-label="Notifications"
              className="p-2.5 rounded-xl border border-slate-200 text-slate-600 hover:bg-slate-50 hover:text-[#D32F2F] transition-colors"
            >
              <Bell className="w-4 h-4" />
            </Link>

            <Link
              to="/settings"
              className="flex items-center gap-2 rounded-xl border border-slate-200 bg-slate-50 px-2.5 py-1.5 hover:bg-slate-100 transition-colors"
            >
              <UserCircle2 className="w-5 h-5 text-[#D32F2F] shrink-0" />
              <div className="hidden sm:block text-left leading-tight max-w-[140px]">
                <p className="text-xs font-semibold text-slate-800 truncate">
                  {user ? user.full_name : 'Account'}
                </p>
                <p className="text-[11px] text-slate-500 truncate">
                  {user ? `${user.current_role || 'Recipient'} · ${user.blood_group || 'O+'}` : 'Not signed in'}
                </p>
              </div>
            </Link>

            {user && (
              <button
                type="button"
                onClick={() => setLogoutConfirmOpen(true)}
                aria-label="Sign out"
                title="Sign out"
                className="p-2.5 rounded-xl border border-rose-200 bg-rose-50 text-[#D32F2F] hover:bg-rose-100 transition-colors cursor-pointer"
              >
                <LogOut className="w-4 h-4" />
              </button>
            )}
          </div>
        </header>

        <ConfirmDialog
          open={logoutConfirmOpen}
          onClose={() => setLogoutConfirmOpen(false)}
          onConfirm={() => void handleConfirmLogout()}
          title="Sign Out"
          message="Are you sure you want to sign out of Blood Donor Finder?"
          confirmLabel="Sign Out"
          isLoading={isLoggingOut}
        />

        {/* Main Content Area */}
        <main className="flex-1 w-full max-w-7xl mx-auto px-3.5 sm:px-6 lg:px-8 py-5 sm:py-6 pb-[calc(5.5rem+env(safe-area-inset-bottom))] lg:pb-8">
          {children}
        </main>

        {/* Footer */}
        <footer className="hidden lg:block border-t border-slate-200/80 bg-white/80 px-6 py-4">
          <div className="max-w-7xl mx-auto flex flex-wrap items-center justify-between gap-2 text-xs text-slate-500">
            <p className="font-medium text-slate-600">
              Blood Donor Finder · Find. Connect. Save Lives.
            </p>
            <p>Emergency helpline: 112 / 108</p>
          </div>
        </footer>

        {/* Mobile Bottom Navigation Bar */}
        <nav
          aria-label="Mobile Quick Navigation"
          className="lg:hidden fixed bottom-0 inset-x-0 z-30 bg-white/95 backdrop-blur border-t border-slate-200 px-2 pt-1.5 pb-[max(0.375rem,env(safe-area-inset-bottom))] grid grid-cols-4 gap-1"
        >
          {mobileBottomItems.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.id}
                to={item.path}
                className={({ isActive }) =>
                  `min-h-[48px] flex flex-col items-center justify-center py-1 px-1 rounded-xl text-[11px] font-medium transition-colors ${
                    isActive
                      ? 'text-[#D32F2F] bg-[#FFEBEE]/70 font-semibold'
                      : 'text-slate-500 hover:text-slate-800'
                  }`
                }
              >
                <Icon className="w-4 h-4 mb-0.5 shrink-0" />
                <span className="truncate max-w-full">{item.label}</span>
              </NavLink>
            );
          })}
        </nav>
      </div>
    </div>
  );
}
