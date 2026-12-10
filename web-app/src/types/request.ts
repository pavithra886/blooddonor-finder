export interface BloodRequestDto {
  id: string;
  numericId?: number | null;
  recipientName: string;
  bloodGroup: string;
  units: number;
  hospitalName: string;
  hospitalAddress?: string | null;
  lat: number;
  lng: number;
  neededByTime: string;
  urgency: string;
  status: string;
  alertRadiusKm: number;
  notifiedCount: number;
  createdAt: string;
  contactPhone: string;
  selectedDonorId?: number | null;
  acceptedDonorId?: number | null;
  recipientId?: number | null;
  acceptedDonorName?: string | null;
  acceptedDonorPhone?: string | null;
  donorArrivedAt?: string | null;
  donationCompletedAt?: string | null;
  recipientConfirmedAt?: string | null;
  disputedAt?: string | null;
  disputeReason?: string | null;
  donationId?: number | null;
  donationCode?: string | null;
  hasFeedback?: boolean;
  feedbackRating?: number | null;
  feedbackSentiment?: 'POSITIVE' | 'NEGATIVE' | 'NEUTRAL' | string | null;
  feedbackComment?: string | null;
  request_type?: string | null;
  patient_name?: string | null;
}

export interface CreateBloodRequestPayload {
  blood_group: string;
  units: number;
  hospital_name: string;
  hospital_address?: string;
  hospital_id?: number;
  lat?: number;
  lng?: number;
  needed_by: string;
  urgency: string;
  contact_phone: string;
  alert_radius_km?: number;
  request_type?: 'EMERGENCY' | 'NORMAL' | string;
  patient_name?: string;
}

export interface RequestStatsDto {
  pending: number;
  accepted: number;
  fulfilled: number;
  has_donor_activity: boolean;
  registered_donors_count: number;
}

export interface RequestListResponse {
  count: number;
  requests: BloodRequestDto[];
  stats?: RequestStatsDto | null;
}

export interface MatchedDonorDto {
  donorId: number;
  fullName: string;
  bloodGroup: string;
  phone: string;
  areaName: string;
  lat: number;
  lng: number;
  distanceKm: number;
  score: number;
  status: string;
  transitStatus: string;
  isDemo: boolean;
  reason: string;
}

export interface RequestMatchesResponse {
  request: BloodRequestDto;
  matches: MatchedDonorDto[];
}

export interface TimelineItemDto {
  id: number;
  request_id: number;
  stage: string;
  title: string;
  description?: string | null;
  actor_name?: string | null;
  created_at: string;
}
