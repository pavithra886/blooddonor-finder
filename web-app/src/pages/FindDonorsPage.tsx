import { useCallback, useEffect, useState } from 'react';
import { LocateFixed, Map as MapIcon, MessageCircle, Phone, Search, List } from 'lucide-react';
import { ApiClientError, donorService, featureService } from '../api';
import { MapLibreDonorMap } from '../components/map/MapLibreDonorMap';
import {
  Button,
  Card,
  EmptyState,
  ErrorAlert,
  LoadingSpinner,
  SectionCard,
  Select,
  useToast,
} from '../components/ui';
import { PageHeader } from '../components/ui/PageHeader';
import { useAuth } from '../context/AuthContext';
import type { DonorDto, TrackingSessionDto } from '../types';

const BLOOD_GROUPS = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];
const RADIUS_OPTIONS = [5, 10, 25, 50];

export function FindDonorsPage() {
  const { user } = useAuth();
  const { showToast } = useToast();

  const [bloodGroup, setBloodGroup] = useState(user?.blood_group || 'O+');
  const [radiusKm, setRadiusKm] = useState<number>(10);
  const [includeCompatible, setIncludeCompatible] = useState(true);
  const [sort, setSort] = useState<'best' | 'nearest'>('best');
  const [viewMode, setViewMode] = useState<'list' | 'map'>('list');

  const [lat, setLat] = useState<number | null>(null);
  const [lng, setLng] = useState<number | null>(null);
  const [gpsStatus, setGpsStatus] = useState<string | null>(null);

  const [donors, setDonors] = useState<DonorDto[]>([]);
  const [selectedDonor, setSelectedDonor] = useState<DonorDto | null>(null);
  const [trackingSession, setTrackingSession] = useState<TrackingSessionDto | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const acquireGps = useCallback(() => {
    if (!navigator.geolocation) {
      setGpsStatus('Browser geolocation is not supported.');
      return;
    }
    setGpsStatus('Acquiring GPS...');
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setLat(pos.coords.latitude);
        setLng(pos.coords.longitude);
        setGpsStatus(
          `GPS active (${pos.coords.latitude.toFixed(4)}, ${pos.coords.longitude.toFixed(4)})`
        );
      },
      () => {
        setGpsStatus('Location permission denied or unavailable.');
      },
      { enableHighAccuracy: true, timeout: 10000 }
    );
  }, []);

  const search = useCallback(
    async (signal?: AbortSignal) => {
      setIsLoading(true);
      setError(null);
      try {
        const res = await donorService.searchDonors(
          {
            blood_group: bloodGroup,
            radius_km: radiusKm,
            include_compatible: includeCompatible,
            lat: lat ?? undefined,
            lng: lng ?? undefined,
            sort,
          },
          signal
        );
        setDonors(res?.donors || []);
      } catch (err) {
        if (err instanceof ApiClientError && err.isCanceled) return;
        setError(err instanceof Error ? err.message : 'Failed to search donors.');
        setDonors([]);
      } finally {
        if (!signal?.aborted) {
          setIsLoading(false);
        }
      }
    },
    [bloodGroup, radiusKm, includeCompatible, lat, lng, sort]
  );

  useEffect(() => {
    acquireGps();
  }, [acquireGps]);

  useEffect(() => {
    const controller = new AbortController();
    void search(controller.signal);
    return () => controller.abort();
  }, [search]);

  const handleRequestTracking = async (donor: DonorDto) => {
    if (!donor.user_id) return;
    try {
      const session = await featureService.requestTracking(donor.user_id);
      setTrackingSession(session);
      showToast(`Live tracking requested from ${donor.name}.`, 'success');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to request live tracking.', 'error');
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Find Donors"
        description="Search registered, available blood donors compatible with your required blood group."
        breadcrumbs={[{ label: 'Dashboard', to: '/' }, { label: 'Find Donors' }]}
        actions={
          <div className="inline-flex rounded-xl border border-slate-200 bg-white p-1 gap-1">
            <Button
              variant={viewMode === 'list' ? 'primary' : 'ghost'}
              size="sm"
              leftIcon={<List className="w-4 h-4" />}
              onClick={() => setViewMode('list')}
            >
              List
            </Button>
            <Button
              variant={viewMode === 'map' ? 'secondary' : 'ghost'}
              size="sm"
              leftIcon={<MapIcon className="w-4 h-4" />}
              onClick={() => setViewMode('map')}
            >
              Map
            </Button>
          </div>
        }
      />

      {/* Search Filters */}
      <SectionCard title="Search Filters" subtitle={gpsStatus || 'Ready to search'}>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 items-end">
          <Select
            label="Required Blood Group"
            value={bloodGroup}
            onChange={(e) => setBloodGroup(e.target.value)}
            options={BLOOD_GROUPS.map((bg) => ({ label: bg, value: bg }))}
          />
          <Select
            label="Search Radius"
            value={String(radiusKm)}
            onChange={(e) => setRadiusKm(Number(e.target.value))}
            options={RADIUS_OPTIONS.map((r) => ({ label: `Within ${r} km`, value: String(r) }))}
          />
          <Select
            label="Sort By"
            value={sort}
            onChange={(e) => setSort(e.target.value as 'best' | 'nearest')}
            options={[
              { label: 'Best Match', value: 'best' },
              { label: 'Nearest Distance', value: 'nearest' },
            ]}
          />
          <div className="flex flex-wrap gap-2">
            <Button
              variant="outline"
              size="md"
              leftIcon={<LocateFixed className="w-4 h-4 text-[#2563EB]" />}
              onClick={acquireGps}
            >
              GPS
            </Button>
            <Button
              variant="primary"
              size="md"
              leftIcon={<Search className="w-4 h-4" />}
              onClick={() => void search()}
              isLoading={isLoading}
              className="flex-1"
            >
              Search
            </Button>
          </div>
        </div>

        <label className="mt-4 inline-flex items-center gap-2 text-sm text-slate-700 cursor-pointer">
          <input
            type="checkbox"
            checked={includeCompatible}
            onChange={(e) => setIncludeCompatible(e.target.checked)}
            className="w-4 h-4 accent-[#D32F2F]"
          />
          <span>Include compatible blood groups (WHO/NBTC cross-match rules)</span>
        </label>
      </SectionCard>

      {/* Results */}
      {isLoading ? (
        <LoadingSpinner label="Searching registered available donors..." fullHeight />
      ) : error ? (
        <ErrorAlert title="Donor Search Failed" message={error} onRetry={() => void search()} />
      ) : viewMode === 'map' ? (
        <MapLibreDonorMap
          donors={donors}
          recipientLat={lat}
          recipientLng={lng}
          radiusKm={radiusKm}
          selectedDonor={selectedDonor}
          onSelectDonor={setSelectedDonor}
          trackingSession={trackingSession}
          onRequestTracking={(d) => void handleRequestTracking(d)}
          onRefreshLocation={acquireGps}
        />
      ) : donors.length === 0 ? (
        <EmptyState
          icon={<Search className="w-6 h-6" />}
          title="No registered donors available"
          description={`No registered available donors matched ${bloodGroup} within ${radiusKm} km. Try expanding the search radius or enabling compatible groups.`}
          action={
            <Button variant="outline" onClick={() => setRadiusKm(50)}>
              Expand to 50 km
            </Button>
          }
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {donors.map((donor) => (
            <Card key={donor.id} className="space-y-3">
              <div className="flex items-start justify-between gap-3">
                <div className="min-w-0">
                  <div className="flex items-center gap-2">
                    <span className="px-2.5 py-0.5 rounded-lg text-xs font-bold bg-[#D32F2F] text-white">
                      {donor.bloodGroup}
                    </span>
                    <h3 className="text-base font-bold text-slate-900 truncate">
                      {donor.name}
                      {donor.age > 0 ? `, ${donor.age} yrs` : ''}
                    </h3>
                  </div>
                  <p className="mt-1 text-xs text-slate-500">
                    {donor.hasDistance
                      ? `${donor.distanceKm.toFixed(1)} km away · `
                      : ''}
                    {donor.location}
                  </p>
                </div>
                <span className="text-xs font-bold text-[#D32F2F] shrink-0">
                  {donor.score}/100
                </span>
              </div>

              <div className="flex flex-wrap items-center justify-between gap-2 text-xs pt-2 border-t border-slate-100">
                <span
                  className={`font-semibold ${
                    donor.isExactMatch ? 'text-emerald-700' : 'text-[#2563EB]'
                  }`}
                >
                  {donor.matchType} · {donor.isAvailable ? 'Available' : 'Unavailable'}
                </span>
                <span className="text-slate-500">Last donation: {donor.lastDonation}</span>
              </div>

              <div className="flex flex-wrap gap-2 pt-1">
                {donor.canContact !== false && donor.phone ? (
                  <>
                    <a href={`tel:${donor.phone.replace(/[^\d+]/g, '')}`} className="flex-1 min-w-[100px]">
                      <Button
                        variant="outline"
                        size="sm"
                        fullWidth
                        leftIcon={<Phone className="w-3.5 h-3.5 text-[#D32F2F]" />}
                      >
                        Call
                      </Button>
                    </a>
                    <a
                      href={`https://wa.me/${donor.phone.replace(/\D/g, '')}`}
                      target="_blank"
                      rel="noreferrer"
                      className="flex-1 min-w-[110px]"
                    >
                      <Button
                        variant="outline"
                        size="sm"
                        fullWidth
                        leftIcon={<MessageCircle className="w-3.5 h-3.5 text-emerald-600" />}
                      >
                        WhatsApp
                      </Button>
                    </a>
                  </>
                ) : (
                  <p className="text-xs text-slate-500 py-1.5">Contact hidden by donor</p>
                )}

                {donor.lat && donor.lng ? (
                  <Button
                    variant="secondary"
                    size="sm"
                    leftIcon={<MapIcon className="w-3.5 h-3.5" />}
                    onClick={() => {
                      setSelectedDonor(donor);
                      setViewMode('map');
                    }}
                  >
                    Map
                  </Button>
                ) : null}
              </div>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}
