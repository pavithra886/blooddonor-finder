import { useCallback, useEffect, useState } from 'react';
import { Activity } from 'lucide-react';
import { featureService } from '../api';
import { ErrorAlert, LoadingSpinner, SectionCard, Select } from '../components/ui';
import { PageHeader } from '../components/ui/PageHeader';
import { useAuth } from '../context/AuthContext';
import type { CompatibilityMatrixDto } from '../types';

const BLOOD_GROUPS = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];

export function CompatibilityPage() {
  const { user } = useAuth();
  const [group, setGroup] = useState(user?.blood_group || 'O+');
  const [matrix, setMatrix] = useState<CompatibilityMatrixDto | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadMatrix = useCallback(async (bg: string) => {
    setIsLoading(true);
    setError(null);
    try {
      const data = await featureService.getCompatibility(bg);
      setMatrix(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load compatibility matrix.');
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadMatrix(group);
  }, [group, loadMatrix]);

  return (
    <div className="space-y-6">
      <PageHeader
        title="Blood Compatibility"
        description="ABO and Rh red blood cell compatibility chart from /compatibility/{group}."
        breadcrumbs={[{ label: 'Dashboard', to: '/' }, { label: 'Blood Compatibility' }]}
      />

      <div className="max-w-xs">
        <Select
          label="Select Blood Group"
          value={group}
          onChange={(e) => setGroup(e.target.value)}
          options={BLOOD_GROUPS.map((bg) => ({ label: bg, value: bg }))}
        />
      </div>

      {isLoading ? (
        <LoadingSpinner label="Loading compatibility rules..." fullHeight />
      ) : error ? (
        <ErrorAlert title="Compatibility Unavailable" message={error} onRetry={() => void loadMatrix(group)} />
      ) : matrix ? (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <SectionCard
            title={`Can Receive From (${matrix.selectedGroup} Recipient)`}
            subtitle="Compatible donor blood groups"
          >
            <div className="flex flex-wrap gap-2">
              {matrix.canReceiveFrom.map((item, idx) => (
                <span
                  key={`${item.donor_group}-${idx}`}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-emerald-50 text-emerald-800 border border-emerald-200 text-sm font-bold"
                >
                  <Activity className="w-3.5 h-3.5" />
                  <span>{item.donor_group}</span>
                </span>
              ))}
            </div>
          </SectionCard>

          <SectionCard
            title={`Can Donate To (${matrix.selectedGroup} Donor)`}
            subtitle="Compatible recipient blood groups"
          >
            <div className="flex flex-wrap gap-2">
              {matrix.canGiveTo.map((item, idx) => (
                <span
                  key={`${item.recipient_group}-${idx}`}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-[#FFEBEE] text-[#D32F2F] border border-rose-200 text-sm font-bold"
                >
                  <Activity className="w-3.5 h-3.5" />
                  <span>{item.recipient_group}</span>
                </span>
              ))}
            </div>
          </SectionCard>
        </div>
      ) : null}
    </div>
  );
}
