import { lazy, Suspense } from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { ProtectedRoute, PublicOnlyRoute, RoleRoute } from './components/auth/RouteGuards';
import { LoadingSpinner, ToastProvider } from './components/ui';
import { AuthProvider } from './context/AuthContext';
import { AppLayout } from './layouts/AppLayout';
import { LoginPage } from './pages/auth/LoginPage';
import { RegisterPage } from './pages/auth/RegisterPage';

const DashboardPage = lazy(() =>
  import('./pages/DashboardPage').then((m) => ({ default: m.DashboardPage }))
);
const FindDonorsPage = lazy(() =>
  import('./pages/FindDonorsPage').then((m) => ({ default: m.FindDonorsPage }))
);
const EmergencyPage = lazy(() =>
  import('./pages/EmergencyPage').then((m) => ({ default: m.EmergencyPage }))
);
const BloodRequestsPage = lazy(() =>
  import('./pages/BloodRequestsPage').then((m) => ({ default: m.BloodRequestsPage }))
);
const AiBloodGuidePage = lazy(() =>
  import('./pages/AiBloodGuidePage').then((m) => ({ default: m.AiBloodGuidePage }))
);
const EligibilityPage = lazy(() =>
  import('./pages/EligibilityPage').then((m) => ({ default: m.EligibilityPage }))
);
const DonationHistoryPage = lazy(() =>
  import('./pages/DonationHistoryPage').then((m) => ({ default: m.DonationHistoryPage }))
);
const FacilitiesPage = lazy(() =>
  import('./pages/FacilitiesPage').then((m) => ({ default: m.FacilitiesPage }))
);
const CompatibilityPage = lazy(() =>
  import('./pages/CompatibilityPage').then((m) => ({ default: m.CompatibilityPage }))
);
const NotificationsPage = lazy(() =>
  import('./pages/NotificationsPage').then((m) => ({ default: m.NotificationsPage }))
);
const SettingsPage = lazy(() =>
  import('./pages/SettingsPage').then((m) => ({ default: m.SettingsPage }))
);

function PageLoader({ children }: { children: React.ReactNode }) {
  return (
    <Suspense fallback={<LoadingSpinner label="Loading page..." fullHeight />}>
      {children}
    </Suspense>
  );
}

export function App() {
  return (
    <ToastProvider>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            {/* Public Authentication Routes */}
            <Route
              path="/login"
              element={
                <PublicOnlyRoute>
                  <LoginPage />
                </PublicOnlyRoute>
              }
            />
            <Route
              path="/register"
              element={
                <PublicOnlyRoute>
                  <RegisterPage />
                </PublicOnlyRoute>
              }
            />

            {/* Protected Application Routes (Lazy Loaded) */}
            <Route
              path="/"
              element={
                <ProtectedRoute>
                  <AppLayout>
                    <PageLoader>
                      <DashboardPage />
                    </PageLoader>
                  </AppLayout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/find-donors"
              element={
                <ProtectedRoute>
                  <AppLayout>
                    <PageLoader>
                      <FindDonorsPage />
                    </PageLoader>
                  </AppLayout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/emergency"
              element={
                <ProtectedRoute>
                  <AppLayout>
                    <PageLoader>
                      <EmergencyPage />
                    </PageLoader>
                  </AppLayout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/requests"
              element={
                <ProtectedRoute>
                  <AppLayout>
                    <PageLoader>
                      <BloodRequestsPage />
                    </PageLoader>
                  </AppLayout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/ai-guide"
              element={
                <ProtectedRoute>
                  <AppLayout>
                    <PageLoader>
                      <AiBloodGuidePage />
                    </PageLoader>
                  </AppLayout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/eligibility"
              element={
                <ProtectedRoute>
                  <AppLayout>
                    <RoleRoute allowedRole="Donor">
                      <PageLoader>
                        <EligibilityPage />
                      </PageLoader>
                    </RoleRoute>
                  </AppLayout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/donations"
              element={
                <ProtectedRoute>
                  <AppLayout>
                    <RoleRoute allowedRole="Donor">
                      <PageLoader>
                        <DonationHistoryPage />
                      </PageLoader>
                    </RoleRoute>
                  </AppLayout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/facilities"
              element={
                <ProtectedRoute>
                  <AppLayout>
                    <PageLoader>
                      <FacilitiesPage />
                    </PageLoader>
                  </AppLayout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/compatibility"
              element={
                <ProtectedRoute>
                  <AppLayout>
                    <PageLoader>
                      <CompatibilityPage />
                    </PageLoader>
                  </AppLayout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/notifications"
              element={
                <ProtectedRoute>
                  <AppLayout>
                    <PageLoader>
                      <NotificationsPage />
                    </PageLoader>
                  </AppLayout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/settings"
              element={
                <ProtectedRoute>
                  <AppLayout>
                    <PageLoader>
                      <SettingsPage />
                    </PageLoader>
                  </AppLayout>
                </ProtectedRoute>
              }
            />

            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </ToastProvider>
  );
}

export default App;
