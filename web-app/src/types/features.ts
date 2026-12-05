export interface EligibilityProfileDto {
  age?: number | null;
  dateOfBirth?: string | null;
  weightKg?: number | null;
  lastDonationDate?: string | null;
  daysSinceLastDonation?: number | null;
  feelingWellToday?: boolean | null;
  recentIllness?: boolean | null;
  recentMedication?: boolean | null;
  medicationDetails?: string | null;
  tattooInLast6Months?: boolean | null;
  recentSurgery?: boolean | null;
  isPregnant?: boolean | null;
  chronicIllness?: boolean | null;
  eligibilityAssessedAt?: string | null;
  assessmentStatus: 'INCOMPLETE' | 'NEEDS_REVIEW' | 'COMPLETED' | string;
  assessmentMessage: string;
  disclaimer?: string | null;
}

export interface EligibilityCheckRequestDto {
  date_of_birth?: string;
  age?: number;
  weight_kg?: number;
  feeling_well_today?: boolean;
  recent_illness?: boolean;
  recent_medication?: boolean;
  medication_details?: string;
  tattoo_in_last_6_months?: boolean;
  recent_surgery?: boolean;
  is_pregnant?: boolean;
  chronic_illness?: boolean;
  last_donation_date?: string;
}

export interface DonationRecordDto {
  id: string;
  date: string;
  facilityName: string;
  type: string;
  units: number;
  sourceTag: string;
}

export interface DonationListResponse {
  totalCount: number;
  history: DonationRecordDto[];
}

export interface HospitalFacilityDto {
  id: string;
  name: string;
  distanceKm: number;
  type: string;
  openHours: string;
  phone: string;
  address?: string | null;
  lat: number;
  lng: number;
  category: string;
}

export interface FacilityListResponse {
  count: number;
  hospitals: HospitalFacilityDto[];
}

export interface CompatibilityItemDto {
  donor_group?: string;
  recipient_group?: string;
  is_compatible: number;
  compatibility_score: number;
  notes?: string | null;
}

export interface CompatibilityMatrixDto {
  selectedGroup: string;
  canReceiveFrom: CompatibilityItemDto[];
  cannotReceiveFrom: CompatibilityItemDto[];
  canGiveTo: CompatibilityItemDto[];
  cannotGiveTo: CompatibilityItemDto[];
}

export interface TrackingSessionDto {
  sessionId: number;
  requestId?: number | null;
  status: string;
  isLiveTrackingActive: boolean;
  donorId: number;
  donorName?: string | null;
  donorPhone?: string | null;
  donorBloodGroup?: string | null;
  donorArea?: string | null;
  donorAvailable: boolean;
  donorLat?: number | null;
  donorLng?: number | null;
  donorAccuracy?: number | null;
  distanceKm?: number | null;
  lastLocationUpdate?: string | null;
  recipientLat?: number | null;
  recipientLng?: number | null;
  recipientLocationName?: string | null;
}

export interface GeofenceItemDto {
  id: string;
  type: string;
  title: string;
  lat: number;
  lng: number;
  radius_m: number;
  request_id?: number | null;
}

export interface GeofenceListResponse {
  count: number;
  geofences: GeofenceItemDto[];
}
