import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { ClipboardCheck, ShieldAlert } from 'lucide-react';
import { featureService } from '../api';
import {
  Button,
  Card,
  ErrorAlert,
  Input,
  LoadingSpinner,
  SectionCard,
  useToast,
} from '../components/ui';
import { PageHeader } from '../components/ui/PageHeader';
import type { EligibilityProfileDto } from '../types';

export function EligibilityPage() {
  const { showToast } = useToast();

  const [profile, setProfile] = useState<EligibilityProfileDto | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const [age, setAge] = useState('');
  const [weightKg, setWeightKg] = useState('');
  const [lastDonationDate, setLastDonationDate] = useState('');
  const [feelingWellToday, setFeelingWellToday] = useState(true);
  const [recentIllness, setRecentIllness] = useState(false);
  const [recentMedication, setRecentMedication] = useState(false);
  const [medicationDetails, setMedicationDetails] = useState('');
  const [tattooInLast6Months, setTattooInLast6Months] = useState(false);
  const [recentSurgery, setRecentSurgery] = useState(false);
  const [isPregnant, setIsPregnant] = useState(false);
  const [chronicIllness, setChronicIllness] = useState(false);

  const loadEligibility = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const data = await featureService.getEligibility();
      setProfile(data);
      if (data.age) setAge(String(data.age));
      if (data.weightKg) setWeightKg(String(data.weightKg));
      if (data.lastDonationDate) setLastDonationDate(data.lastDonationDate);
      if (data.feelingWellToday !== null && data.feelingWellToday !== undefined) {
        setFeelingWellToday(data.feelingWellToday);
      }
      if (data.recentIllness !== null && data.recentIllness !== undefined) {
        setRecentIllness(data.recentIllness);
      }
      if (data.recentMedication !== null && data.recentMedication !== undefined) {
        setRecentMedication(data.recentMedication);
      }
      if (data.medicationDetails) setMedicationDetails(data.medicationDetails);
      if (data.tattooInLast6Months !== null && data.tattooInLast6Months !== undefined) {
        setTattooInLast6Months(data.tattooInLast6Months);
      }
      if (data.recentSurgery !== null && data.recentSurgery !== undefined) {
        setRecentSurgery(data.recentSurgery);
      }
      if (data.isPregnant !== null && data.isPregnant !== undefined) {
        setIsPregnant(data.isPregnant);
      }
      if (data.chronicIllness !== null && data.chronicIllness !== undefined) {
        setChronicIllness(data.chronicIllness);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load eligibility profile.');
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadEligibility();
  }, [loadEligibility]);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (isSubmitting) return;
    setIsSubmitting(true);
    setError(null);
    try {
      const res = await featureService.checkEligibility({
        age: age ? Number(age) : undefined,
        weight_kg: weightKg ? Number(weightKg) : undefined,
        last_donation_date: lastDonationDate || undefined,
        feeling_well_today: feelingWellToday,
        recent_illness: recentIllness,
        recent_medication: recentMedication,
        medication_details: medicationDetails.trim() || undefined,
        tattoo_in_last_6_months: tattooInLast6Months,
        recent_surgery: recentSurgery,
        is_pregnant: isPregnant,
        chronic_illness: chronicIllness,
      });
      setProfile(res);
      showToast('Eligibility assessment updated.', 'success');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to submit eligibility assessment.');
    } finally {
      setIsSubmitting(false);
    }
  };

  if (isLoading) return <LoadingSpinner label="Loading eligibility profile..." fullHeight />;

  return (
    <div className="max-w-3xl space-y-6">
      <PageHeader
        title="Donor Eligibility Checker"
        description="Self-assessment backed by /me/eligibility and /me/eligibility-check."
        breadcrumbs={[{ label: 'Dashboard', to: '/' }, { label: 'Eligibility' }]}
      />

      {error && <ErrorAlert title="Eligibility Error" message={error} onRetry={() => void loadEligibility()} />}

      {profile && (
        <Card className="border-rose-200 bg-[#FFF8F9] space-y-2">
          <div className="flex items-center gap-2">
            <ClipboardCheck className="w-5 h-5 text-[#D32F2F]" />
            <span className="text-sm font-bold text-slate-900">
              Status: {profile.assessmentStatus}
            </span>
          </div>
          <p className="text-sm text-slate-700">{profile.assessmentMessage}</p>
          {profile.disclaimer && (
            <p className="text-xs text-slate-500 flex items-start gap-1.5 pt-1">
              <ShieldAlert className="w-4 h-4 text-amber-600 shrink-0 mt-0.5" />
              <span>{profile.disclaimer}</span>
            </p>
          )}
        </Card>
      )}

      <SectionCard title="Health & Donation Questionnaire">
        <form onSubmit={(e) => void handleSubmit(e)} className="space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <Input
              label="Age (years)"
              type="number"
              min={18}
              max={65}
              value={age}
              onChange={(e) => setAge(e.target.value)}
            />
            <Input
              label="Weight (kg)"
              type="number"
              min={30}
              max={200}
              value={weightKg}
              onChange={(e) => setWeightKg(e.target.value)}
            />
            <Input
              label="Last Donation Date"
              type="date"
              value={lastDonationDate}
              onChange={(e) => setLastDonationDate(e.target.value)}
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-sm">
            {[
              ['Feeling well today', feelingWellToday, setFeelingWellToday],
              ['Recent fever or illness', recentIllness, setRecentIllness],
              ['Taking recent medication', recentMedication, setRecentMedication],
              ['Tattoo or piercing in last 6 months', tattooInLast6Months, setTattooInLast6Months],
              ['Recent surgery', recentSurgery, setRecentSurgery],
              ['Currently pregnant', isPregnant, setIsPregnant],
              ['Chronic illness', chronicIllness, setChronicIllness],
            ].map(([label, checked, setter]) => (
              <label
                key={label as string}
                className="flex items-center gap-2.5 rounded-xl border border-slate-200 px-3.5 py-2.5 cursor-pointer"
              >
                <input
                  type="checkbox"
                  checked={checked as boolean}
                  onChange={(e) => (setter as (v: boolean) => void)(e.target.checked)}
                  className="w-4 h-4 accent-[#D32F2F]"
                />
                <span className="text-slate-700">{label as string}</span>
              </label>
            ))}
          </div>

          {recentMedication && (
            <Input
              label="Medication Details"
              placeholder="Specify medication name"
              value={medicationDetails}
              onChange={(e) => setMedicationDetails(e.target.value)}
            />
          )}

          <Button type="submit" variant="primary" fullWidth isLoading={isSubmitting}>
            Save & Assess Eligibility
          </Button>
        </form>
      </SectionCard>
    </div>
  );
}
