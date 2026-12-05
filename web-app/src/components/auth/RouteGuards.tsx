import type { ReactNode } from 'react';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';
import { ShieldAlert } from 'lucide-react';
import { Button, Card, ErrorAlert, LoadingSpinner, useToast } from '../ui';
import { useAuth } from '../../context/AuthContext';
import type { UserRole } from '../../types';

export function PublicOnlyRoute({ children }: { children: ReactNode }) {
  const { isAuthenticated, isInitializing } = useAuth();

  if (isInitializing) {
    return (
      <div className="min-h-screen bg-[#FFF8F9] flex items-center justify-center p-6">
        <LoadingSpinner label="Restoring session..." fullHeight />
      </div>
    );
  }

  if (isAuthenticated) {
    return <Navigate to="/" replace />;
  }

  return <>{children}</>;
}

export function ProtectedRoute({ children }: { children: ReactNode }) {
  const { user, isInitializing, profileError, refreshProfile, logout } = useAuth();
  const location = useLocation();

  if (isInitializing) {
    return (
      <div className="min-h-screen bg-[#FFF8F9] flex items-center justify-center p-6">
        <LoadingSpinner label="Verifying your session..." fullHeight />
      </div>
    );
  }

  if (profileError && !user) {
    return (
      <div className="min-h-screen bg-[#FFF8F9] flex items-center justify-center p-6">
        <Card className="w-full max-w-md space-y-4">
          <ErrorAlert
            title="Session Verification Failed"
            message={profileError}
            onRetry={() => void refreshProfile()}
          />
          <Button variant="outline" fullWidth onClick={() => void logout()}>
            Sign Out and Return to Login
          </Button>
        </Card>
      </div>
    );
  }

  if (!user) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  return <>{children}</>;
}

export function RoleRoute({
  allowedRole,
  children,
}: {
  allowedRole: UserRole;
  children: ReactNode;
}) {
  const { user, switchRole, isRoleSwitching } = useAuth();
  const navigate = useNavigate();
  const { showToast } = useToast();

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  const currentRole = (user.current_role || 'Recipient').toLowerCase();
  if (currentRole !== allowedRole.toLowerCase()) {
    const handleSwitch = async () => {
      try {
        await switchRole(allowedRole);
        showToast(`Switched active role to ${allowedRole}.`, 'success');
      } catch (err) {
        const msg = err instanceof Error ? err.message : 'Failed to switch role.';
        showToast(msg, 'error');
      }
    };

    return (
      <Card className="max-w-lg mx-auto my-8 text-center space-y-4">
        <div className="w-12 h-12 mx-auto rounded-2xl bg-[#FFEBEE] text-[#D32F2F] flex items-center justify-center">
          <ShieldAlert className="w-6 h-6" />
        </div>
        <div>
          <h2 className="text-lg font-bold text-slate-900">
            {allowedRole} Role Required
          </h2>
          <p className="mt-1 text-sm text-slate-600">
            Your account is currently active as{' '}
            <span className="font-semibold text-slate-900">{user.current_role || 'Recipient'}</span>.
            Switch your role to <span className="font-semibold text-[#D32F2F]">{allowedRole}</span>{' '}
            to access this section.
          </p>
        </div>
        <div className="flex flex-wrap items-center justify-center gap-3 pt-2">
          <Button variant="outline" onClick={() => navigate('/')}>
            Back to Dashboard
          </Button>
          <Button
            variant="primary"
            isLoading={isRoleSwitching}
            onClick={() => void handleSwitch()}
          >
            Switch to {allowedRole}
          </Button>
        </div>
      </Card>
    );
  }

  return <>{children}</>;
}
