import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { LocateFixed, RefreshCw, Save } from 'lucide-react';
import { donorService, userService } from '../api';
import { Button, Card, ErrorAlert, Input, SectionCard, Select, useToast } from '../components/ui';
import { PageHeader } from '../components/ui/PageHeader';
import { useAuth } from '../context/AuthContext';
import type { DonorAlertSettingsDto, UserRole } from '../types';
import { acquireRealGps } from '../utils/geolocation';

const BLOOD_GROUPS = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];

export function SettingsPage() {
  const { user, refreshProfile, switchRole, isRoleSwitching } = useAuth();
  const { showToast } = useToast();

  const [fullName, setFullName] = useState(user?.full_name || '');
  const [phone, setPhone] = useState(user?.phone || '');
  const [bloodGroup, setBloodGroup] = useState(user?.blood_group || 'O+');
  const [age, setAge] = useState(user?.age ? String(user.age) : '');
  const [gender, setGender] = useState(user?.gender || 'Other');
  const [areaName, setAreaName] = useState(user?.area_name || '');
  const [isSavingProfile, setIsSavingProfile] = useState(false);
  const [profileError, setProfileError] = useState<string | null>(null);

  const isDonor = (user?.current_role || 'Recipient').toLowerCase() === 'donor';
  const [alertSettings, setAlertSettings] = useState<DonorAlertSettingsDto | null>(null);
  const [isSavingAlerts, setIsSavingAlerts] = useState(false);
  const [isUpdatingLocation, setIsUpdatingLocation] = useState(false);
  const [gpsStatus, setGpsStatus] = useState<string | null>(null);

  useEffect(() => {
    if (!user) return;
    setFullName(user.full_name || '');
    setPhone(user.phone || '');
    setBloodGroup(user.blood_group || 'O+');
    setAge(user.age ? String(user.age) : '');
    setGender(user.gender || 'Other');
    setAreaName(user.area_name || '');
  }, [user]);

  const loadAlertSettings = useCallback(async () => {
    if (!isDonor) return;
    try {
      const s = await donorService.getAlertSettings();
      setAlertSettings(s);
    } catch {
      // Optional donor settings
    }
  }, [isDonor]);

  useEffect(() => {
    void loadAlertSettings();
  }, [loadAlertSettings]);

  const handleSaveProfile = async (e: FormEvent) => {
    e.preventDefault();
    if (isSavingProfile) return;

    const cleanPhone = phone.trim();
    if (cleanPhone && cleanPhone.replace(/\D/g, '').length < 10) {
      setProfileError('Mobile number must contain at least 10 digits.');
      return;
    }

    const parsedAge = age ? Number(age) : undefined;
    const minAge = isDonor ? 18 : 1;
    const maxAge = isDonor ? 65 : 120;
    if (parsedAge !== undefined && (!Number.isInteger(parsedAge) || parsedAge < minAge || parsedAge > maxAge)) {
      setProfileError(`Age must be between ${minAge} and ${maxAge}.`);
      return;
    }

    setIsSavingProfile(true);
    setProfileError(null);
    try {
      await userService.updateProfile({
        full_name: fullName.trim() || undefined,
        phone: cleanPhone || undefined,
        blood_group: bloodGroup,
        age: parsedAge,
        gender,
        area_name: areaName.trim() || undefined,
      });
      await refreshProfile();
      showToast('Profile saved successfully.', 'success');
    } catch (err) {
      setProfileError(err instanceof Error ? err.message : 'Failed to save profile.');
    } finally {
      setIsSavingProfile(false);
    }
  };

  const handleSaveAlerts = async () => {
    if (!alertSettings || isSavingAlerts) return;
    setIsSavingAlerts(true);
    try {
      const updated = await donorService.updateAlertSettings(alertSettings);
      setAlertSettings(updated);
      showToast('Donor alert settings saved.', 'success');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to save alert settings.', 'error');
    } finally {
      setIsSavingAlerts(false);
    }
  };

  const nextRole: UserRole = isDonor ? 'Recipient' : 'Donor';

  const handleRoleSwitch = async () => {
    try {
      await switchRole(nextRole);
      showToast(`Switched to ${nextRole}`, 'success');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to switch role.', 'error');
    }
  };

  const handleEnableLocation = async () => {
    if (isUpdatingLocation) return;
    setIsUpdatingLocation(true);
    setGpsStatus('Acquiring GPS...');
    try {
      const { gps, errorMessage } = await acquireRealGps(null);
      if (!gps) {
        const msg = errorMessage || 'Unable to acquire browser GPS.';
        setGpsStatus(msg);
        showToast(msg, 'error');
        return;
      }
      await userService.updateLocation({
        lat: gps.lat,
        lng: gps.lng,
        timestamp: Date.now(),
      });
      await refreshProfile();
      setGpsStatus(gps.label);
      showToast('Location enabled and synced to your profile.', 'success');
    } catch (err) {
      const msg = err instanceof Error ? err.message : 'Failed to save location.';
      setGpsStatus(msg);
      showToast(msg, 'error');
    } finally {
      setIsUpdatingLocation(false);
    }
  };

  return (
    <div className="max-w-3xl space-y-6">
      <PageHeader
        title="Settings & Profile"
        description="Manage your authenticated profile, active role, and donor alert preferences."
        breadcrumbs={[{ label: 'Dashboard', to: '/' }, { label: 'Settings' }]}
      />

      {profileError && <ErrorAlert title="Profile Update Failed" message={profileError} />}

      <SectionCard title="Profile Details" subtitle="Saved directly to MySQL via PUT /me">
        <form onSubmit={(e) => void handleSaveProfile(e)} className="space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Input
              label="Full Name"
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
            />
            <Input
              label="Mobile Phone Number"
              type="tel"
              placeholder="+91 98401 23456"
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <Select
              label="Blood Group"
              value={bloodGroup}
              onChange={(e) => setBloodGroup(e.target.value)}
              options={BLOOD_GROUPS.map((bg) => ({ label: bg, value: bg }))}
            />
            <Input
              label="Age"
              type="number"
              value={age}
              onChange={(e) => setAge(e.target.value)}
            />
            <Select
              label="Gender"
              value={gender}
              onChange={(e) => setGender(e.target.value)}
              options={[
                { label: 'Male', value: 'Male' },
                { label: 'Female', value: 'Female' },
                { label: 'Other', value: 'Other' },
              ]}
            />
          </div>

          <Input
            label="Area / City"
            value={areaName}
            onChange={(e) => setAreaName(e.target.value)}
          />

          <Button type="submit" variant="primary" isLoading={isSavingProfile} leftIcon={<Save className="w-4 h-4" />}>
            Save Profile
          </Button>
        </form>
      </SectionCard>

      <SectionCard title="Active Role" subtitle={`Current role: ${user?.current_role || 'Recipient'}`}>
        <div className="flex flex-wrap items-center justify-between gap-3">
          <p className="text-sm text-slate-600">
            Switch between Blood Recipient and Blood Donor portals at any time.
          </p>
          <Button
            variant="secondary"
            size="sm"
            isLoading={isRoleSwitching}
            leftIcon={<RefreshCw className="w-4 h-4" />}
            onClick={() => void handleRoleSwitch()}
          >
            Switch to {nextRole}
          </Button>
        </div>
      </SectionCard>

      <SectionCard
        title="Location & GPS"
        subtitle="Enable browser GPS to sync your real coordinates via PUT /me/location"
      >
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div className="space-y-1 text-sm">
            <p className="font-semibold text-slate-800">
              {user?.lat && user?.lng
                ? `Saved GPS: ${Number(user.lat).toFixed(4)}, ${Number(user.lng).toFixed(4)}`
                : 'Location not enabled yet'}
            </p>
            <p className="text-xs text-slate-500">
              {gpsStatus ||
                'Used for accurate distance calculations, donor discovery, and nearby emergency alerts.'}
            </p>
          </div>
          <Button
            variant="outline"
            size="sm"
            isLoading={isUpdatingLocation}
            leftIcon={<LocateFixed className="w-4 h-4 text-[#D32F2F]" />}
            onClick={() => void handleEnableLocation()}
          >
            {user?.lat && user?.lng ? 'Update Location' : 'Enable Location'}
          </Button>
        </div>
      </SectionCard>

      {isDonor && alertSettings && (
        <SectionCard title="Donor Alert Radius & Geofencing" subtitle="Configured via /me/alert-settings">
          <div className="space-y-4">
            <Select
              label="Alert Radius"
              value={String(alertSettings.alertRadiusKm)}
              onChange={(e) =>
                setAlertSettings({ ...alertSettings, alertRadiusKm: Number(e.target.value) })
              }
              options={[
                { label: '3 km', value: '3' },
                { label: '5 km', value: '5' },
                { label: '10 km', value: '10' },
                { label: '25 km', value: '25' },
              ]}
            />
            <label className="flex items-center gap-2.5 text-sm text-slate-700 cursor-pointer">
              <input
                type="checkbox"
                checked={alertSettings.geofenceEnabled}
                onChange={(e) =>
                  setAlertSettings({ ...alertSettings, geofenceEnabled: e.target.checked })
                }
                className="w-4 h-4 accent-[#D32F2F]"
              />
              <span>Enable geofence emergency alerts</span>
            </label>
            <Button variant="outline" size="sm" isLoading={isSavingAlerts} onClick={() => void handleSaveAlerts()}>
              Save Alert Settings
            </Button>
          </div>
        </SectionCard>
      )}

      <Card className="flex items-center gap-4">
        <img src="/app_logo.png" alt="Blood Donor Finder" className="w-12 h-12 rounded-xl object-contain shrink-0" />
        <div>
          <h3 className="text-sm font-bold text-[#D32F2F]">Blood Donor Finder</h3>
          <p className="text-xs text-slate-600">Find. Connect. Save Lives. · Emergency helpline: 112 / 108</p>
        </div>
      </Card>
    </div>
  );
}
