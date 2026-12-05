import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { History, Plus } from 'lucide-react';
import { featureService } from '../api';
import {
  Button,
  Card,
  EmptyState,
  ErrorAlert,
  Input,
  LoadingSpinner,
  Modal,
  useToast,
} from '../components/ui';
import { PageHeader } from '../components/ui/PageHeader';
import type { DonationRecordDto } from '../types';

export function DonationHistoryPage() {
  const { showToast } = useToast();
  const [history, setHistory] = useState<DonationRecordDto[]>([]);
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
      const res = await featureService.getDonations();
      setHistory(res?.history || []);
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
      showToast('Donation record added.', 'success');
      await loadDonations();
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to log donation.', 'error');
    } finally {
      setIsSaving(false);
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Donation History"
        description="Your recorded blood donations from /me/donations."
        breadcrumbs={[{ label: 'Dashboard', to: '/' }, { label: 'Donation History' }]}
        actions={
          <Button variant="primary" size="sm" leftIcon={<Plus className="w-4 h-4" />} onClick={() => setAddOpen(true)}>
            Log Donation
          </Button>
        }
      />

      {isLoading ? (
        <LoadingSpinner label="Loading donation history..." fullHeight />
      ) : error ? (
        <ErrorAlert title="Donation History Unavailable" message={error} onRetry={() => void loadDonations()} />
      ) : history.length === 0 ? (
        <EmptyState
          icon={<History className="w-6 h-6" />}
          title="No donations recorded yet"
          description="Your verified and self-reported blood donations will appear here."
          action={
            <Button variant="outline" size="sm" onClick={() => setAddOpen(true)}>
              Log a Donation
            </Button>
          }
        />
      ) : (
        <div className="space-y-3">
          {history.map((item) => (
            <Card key={item.id} className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
              <div>
                <h3 className="text-sm font-bold text-slate-900">{item.facilityName}</h3>
                <p className="text-xs text-slate-500 mt-0.5">
                  {item.date} · {item.type} · {item.units} unit(s)
                </p>
              </div>
              <span className="self-start sm:self-center px-2.5 py-1 rounded-full text-xs font-semibold bg-[#EFF6FF] text-[#2563EB]">
                {item.sourceTag}
              </span>
            </Card>
          ))}
        </div>
      )}

      <Modal
        open={addOpen}
        onClose={() => setAddOpen(false)}
        title="Log Blood Donation"
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setAddOpen(false)}>
              Cancel
            </Button>
            <Button type="submit" form="log-donation-form" variant="primary" size="sm" isLoading={isSaving}>
              Save Record
            </Button>
          </>
        }
      >
        <form id="log-donation-form" onSubmit={(e) => void handleAdd(e)} className="space-y-4">
          <Input
            label="Hospital / Blood Bank Name"
            placeholder="e.g., Rajiv Gandhi Government Hospital"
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
            max={2}
            value={units}
            onChange={(e) => setUnits(e.target.value)}
          />
        </form>
      </Modal>
    </div>
  );
}
