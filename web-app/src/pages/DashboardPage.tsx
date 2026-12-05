import { DonorDashboard } from '../components/dashboard/DonorDashboard';
import { RecipientDashboard } from '../components/dashboard/RecipientDashboard';
import { LoadingSpinner } from '../components/ui';
import { useAuth } from '../context/AuthContext';

export function DashboardPage() {
  const { user } = useAuth();

  if (!user) {
    return <LoadingSpinner label="Loading user profile..." fullHeight />;
  }

  if ((user.current_role || 'Recipient').toLowerCase() === 'donor') {
    return <DonorDashboard user={user} />;
  }

  return <RecipientDashboard user={user} />;
}
