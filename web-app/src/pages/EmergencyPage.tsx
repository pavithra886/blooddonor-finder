import { useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { LocateFixed, Siren } from 'lucide-react';
import { requestService } from '../api';
import { Button, ErrorAlert, Input, SectionCard, Select, useToast } from '../components/ui';
import { PageHeader } from '../components/ui/PageHeader';
import { useAuth } from '../context/AuthContext';

const BLOOD_GROUPS = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];

export function EmergencyPage() {
  const { user } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [bloodGroup, setBloodGroup] = useState(user?.blood_group || 'O+');
  const [units, setUnits] = useState('1');
  const [hospitalName, setHospitalName] = useState('');
  const [hospitalAddress, setHospitalAddress] = useState('');
  const [patientName, setPatientName] = useState('');
  const [urgency, setUrgency] = useState('CRITICAL');
  const [neededBy, setNeededBy] = useState('Immediate / Within 2 hours');
  const [contactPhone, setContactPhone] = useState(user?.phone || '');
  const [alertRadiusKm, setAlertRadiusKm] = useState('10');
  const [lat, setLat] = useState<number | undefined>();
  const [lng, setLng] = useState<number | undefined>();
  const [gpsLabel, setGpsLabel] = useState<string | null>(null);

  const [errors, setErrors] = useState<Record<string, string>>({});
  const [serverError, setServerError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const attachGps = () => {
    if (!navigator.geolocation) {
      setGpsLabel('Geolocation not supported.');
      return;
    }
    setGpsLabel('Acquiring GPS...');
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setLat(pos.coords.latitude);
        setLng(pos.coords.longitude);
        setGpsLabel(`GPS attached (${pos.coords.latitude.toFixed(4)}, ${pos.coords.longitude.toFixed(4)})`);
      },
      () => setGpsLabel('Unable to acquire GPS permission.'),
      { enableHighAccuracy: true, timeout: 10000 }
    );
  };

  const validate = () => {
    const next: Record<string, string> = {};
    const parsedUnits = Number(units);
    if (!hospitalName.trim()) next.hospitalName = 'Hospital name is required.';
    if (!neededBy.trim()) next.neededBy = 'Required date/time is required.';
    if (!Number.isInteger(parsedUnits) || parsedUnits < 1 || parsedUnits > 10) {
      next.units = 'Units must be a whole number between 1 and 10.';
    }
    const phoneDigits = contactPhone.replace(/\D/g, '');
    if (phoneDigits.length < 10) {
      next.contactPhone = 'Enter a valid contact number (at least 10 digits).';
    }
    setErrors(next);
    return Object.keys(next).length === 0;
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (isSubmitting || !validate()) return;

    setIsSubmitting(true);
    setServerError(null);
    try {
      await requestService.createRequest({
        blood_group: bloodGroup,
        units: Number(units),
        hospital_name: hospitalName.trim(),
        hospital_address: hospitalAddress.trim() || undefined,
        patient_name: patientName.trim() || undefined,
        urgency,
        needed_by: neededBy.trim(),
        contact_phone: contactPhone.trim(),
        alert_radius_km: Number(alertRadiusKm),
        request_type: urgency === 'CRITICAL' ? 'EMERGENCY' : 'NORMAL',
        lat,
        lng,
      });
      showToast('Blood request submitted to nearby compatible donors.', 'success');
      navigate('/requests');
    } catch (err) {
      setServerError(err instanceof Error ? err.message : 'Failed to create blood request.');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="max-w-3xl space-y-6">
      <PageHeader
        title="Emergency Blood Request"
        description="Submit a real blood request to notify compatible registered donors within your selected radius."
        breadcrumbs={[{ label: 'Dashboard', to: '/' }, { label: 'Emergency' }]}
      />

      {serverError && <ErrorAlert title="Request Failed" message={serverError} />}

      <SectionCard title="Request Details" subtitle="All fields are validated and persisted via POST /requests">
        <form onSubmit={(e) => void handleSubmit(e)} className="space-y-4" noValidate>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Select
              label="Required Blood Group"
              value={bloodGroup}
              onChange={(e) => setBloodGroup(e.target.value)}
              options={BLOOD_GROUPS.map((bg) => ({ label: bg, value: bg }))}
            />
            <Input
              label="Units Needed (1 - 10)"
              type="number"
              min={1}
              max={10}
              value={units}
              onChange={(e) => setUnits(e.target.value)}
              error={errors.units}
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Input
              label="Hospital Name"
              placeholder="e.g., Apollo Hospital, Greams Road"
              value={hospitalName}
              onChange={(e) => setHospitalName(e.target.value)}
              error={errors.hospitalName}
            />
            <Input
              label="Hospital Address (Optional)"
              placeholder="Street, Area, City"
              value={hospitalAddress}
              onChange={(e) => setHospitalAddress(e.target.value)}
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Select
              label="Urgency Level"
              value={urgency}
              onChange={(e) => setUrgency(e.target.value)}
              options={[
                { label: 'CRITICAL (Emergency)', value: 'CRITICAL' },
                { label: 'URGENT', value: 'URGENT' },
                { label: 'ROUTINE', value: 'ROUTINE' },
              ]}
            />
            <Select
              label="Alert Radius"
              value={alertRadiusKm}
              onChange={(e) => setAlertRadiusKm(e.target.value)}
              options={[
                { label: '5 km', value: '5' },
                { label: '10 km', value: '10' },
                { label: '25 km', value: '25' },
                { label: '50 km', value: '50' },
              ]}
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Input
              label="Needed By (Date / Time)"
              placeholder="e.g., Today 4:00 PM"
              value={neededBy}
              onChange={(e) => setNeededBy(e.target.value)}
              error={errors.neededBy}
            />
            <Input
              label="Contact Phone"
              type="tel"
              placeholder="+91 98401 23456"
              value={contactPhone}
              onChange={(e) => setContactPhone(e.target.value)}
              error={errors.contactPhone}
            />
          </div>

          <Input
            label="Patient Name (Optional)"
            placeholder="Patient reference name"
            value={patientName}
            onChange={(e) => setPatientName(e.target.value)}
          />

          <div className="flex flex-wrap items-center justify-between gap-3 rounded-xl bg-slate-50 border border-slate-200 px-4 py-3">
            <div className="text-xs text-slate-600">
              {gpsLabel || 'Attach your GPS coordinates for accurate donor distance matching.'}
            </div>
            <Button
              type="button"
              variant="outline"
              size="sm"
              leftIcon={<LocateFixed className="w-4 h-4 text-[#2563EB]" />}
              onClick={attachGps}
            >
              Attach GPS
            </Button>
          </div>

          <Button
            type="submit"
            variant="primary"
            fullWidth
            isLoading={isSubmitting}
            leftIcon={<Siren className="w-4 h-4" />}
          >
            Submit Blood Request
          </Button>
        </form>
      </SectionCard>
    </div>
  );
}
