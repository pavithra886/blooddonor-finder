import { useCallback, useEffect, useState } from 'react';
import { Building2, Phone, Search } from 'lucide-react';
import { featureService } from '../api';
import { Button, Card, EmptyState, ErrorAlert, Input, LoadingSpinner } from '../components/ui';
import { PageHeader } from '../components/ui/PageHeader';
import type { HospitalFacilityDto } from '../types';

export function FacilitiesPage() {
  const [facilities, setFacilities] = useState<HospitalFacilityDto[]>([]);
  const [query, setQuery] = useState('');
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadFacilities = useCallback(async (q?: string) => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await featureService.getFacilities({ q: q?.trim() || undefined });
      setFacilities(res?.hospitals || []);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load blood banks and hospitals.');
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadFacilities();
  }, [loadFacilities]);

  return (
    <div className="space-y-6">
      <PageHeader
        title="Blood Banks & Hospitals"
        description="Verified blood banks and medical facilities from /blood-banks."
        breadcrumbs={[{ label: 'Dashboard', to: '/' }, { label: 'Facilities' }]}
      />

      <div className="flex gap-2 max-w-md">
        <Input
          placeholder="Search facility name or area..."
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          leftIcon={<Search className="w-4 h-4" />}
        />
        <Button variant="primary" onClick={() => void loadFacilities(query)}>
          Search
        </Button>
      </div>

      {isLoading ? (
        <LoadingSpinner label="Loading facilities..." fullHeight />
      ) : error ? (
        <ErrorAlert title="Facilities Unavailable" message={error} onRetry={() => void loadFacilities(query)} />
      ) : facilities.length === 0 ? (
        <EmptyState
          icon={<Building2 className="w-6 h-6" />}
          title="No facilities found"
          description="Try clearing your search filter or retry once the backend database is running."
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {facilities.map((f) => (
            <Card key={f.id} className="space-y-2.5">
              <div className="flex items-start justify-between gap-2">
                <div>
                  <h3 className="text-base font-bold text-slate-900">{f.name}</h3>
                  <p className="text-xs text-slate-500 mt-0.5">{f.address || f.type}</p>
                </div>
                <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-[#FFEBEE] text-[#D32F2F] shrink-0">
                  {f.category}
                </span>
              </div>
              <p className="text-xs text-slate-600">Hours: {f.openHours}</p>
              {f.phone && (
                <a href={`tel:${f.phone}`} className="inline-block">
                  <Button variant="outline" size="sm" leftIcon={<Phone className="w-3.5 h-3.5 text-[#D32F2F]" />}>
                    {f.phone}
                  </Button>
                </a>
              )}
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}
