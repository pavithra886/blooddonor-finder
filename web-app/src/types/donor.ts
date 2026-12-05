export interface DonorDto {
  id: string;
  donor_id?: number;
  user_id?: number;
  name: string;
  initials: string;
  age: number;
  location: string;
  distanceKm: number;
  bloodGroup: string;
  score: number;
  lastDonation: string;
  phone: string;
  bio: string;
  isAvailable: boolean;
  daysRested: number;
  lat?: number | null;
  lng?: number | null;
  isExactMatch: boolean;
  matchType: string;
  hasDistance: boolean;
  area: string;
  city: string;
  availability_status: string;
  locationUpdatedAt?: string | null;
  canContact?: boolean | null;
  accuracy?: number | null;
  isLocationStale: boolean;
  isLive: boolean;
}

export interface DonorSearchParams {
  blood_group: string;
  radius_km?: number;
  include_compatible?: boolean;
  lat?: number;
  lng?: number;
  sort?: 'best' | 'nearest';
}

export interface DonorSearchResponse {
  count: number;
  blood_group?: string;
  donors: DonorDto[];
}

export interface DonorAlertSettingsDto {
  userId?: number | null;
  nearbyRequestsAlert: boolean;
  urgentAlerts: boolean;
  soundVibration: boolean;
  alertRadiusKm: number;
  geofenceEnabled: boolean;
}
