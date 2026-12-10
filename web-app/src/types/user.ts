export type UserRole = 'Recipient' | 'Donor';

export interface UserProfileDto {
  id: number;
  full_name: string;
  email?: string | null;
  phone?: string | null;
  blood_group: string;
  age: number;
  gender: 'Male' | 'Female' | 'Other' | string;
  area_name: string;
  current_role: UserRole | string;
  is_available: boolean | number | string;
  last_donation_date?: string | null;
  avatar_url?: string | null;
  lat?: number | null;
  lng?: number | null;
}

export interface UpdateProfileRequest {
  full_name?: string;
  phone?: string;
  blood_group?: string;
  age?: number;
  date_of_birth?: string;
  gender?: string;
  area_name?: string;
  current_role?: UserRole | string;
}

export interface RegisterProfileRequest {
  full_name: string;
  phone?: string;
  age: number;
  gender: string;
  blood_group: string;
  area_name: string;
  current_role: UserRole | string;
  last_donation_date?: string | null;
}

export interface LocationPayload {
  lat: number;
  lng: number;
  accuracy?: number;
  timestamp: number;
}

export interface DonorDashboardDto {
  donorName: string;
  donorBloodGroup: string;
  isAvailable: boolean;
  geofenceActive: boolean;
  alertRadiusKm: number;
  daysRested: number | null;
  donationReadinessScore: number;
  totalDonations: number;
  acceptedRequest: Record<string, unknown> | null;
}

