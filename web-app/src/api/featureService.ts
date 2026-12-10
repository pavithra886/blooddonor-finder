import { apiClient, unwrapApiResponse } from './client';
import type { ApiResponse } from '../types/api';
import type {
  CompatibilityMatrixDto,
  DonationListResponse,
  DonationRecordDto,
  DonorFeedbackStatsDto,
  EligibilityCheckRequestDto,
  EligibilityProfileDto,
  FacilityListResponse,
  GeofenceListResponse,
  TrackingSessionDto,
} from '../types/features';

export const featureService = {
  // Eligibility
  async getEligibility(): Promise<EligibilityProfileDto> {
    const res = await apiClient.get<ApiResponse<EligibilityProfileDto>>('/me/eligibility');
    return unwrapApiResponse(res);
  },

  async checkEligibility(payload: EligibilityCheckRequestDto): Promise<EligibilityProfileDto> {
    const res = await apiClient.post<ApiResponse<EligibilityProfileDto>>(
      '/me/eligibility-check',
      payload
    );
    return unwrapApiResponse(res);
  },

  // Donations
  async getDonations(): Promise<DonationListResponse> {
    const res = await apiClient.get<ApiResponse<DonationListResponse>>('/me/donations');
    return unwrapApiResponse(res);
  },

  async createDonation(payload: {
    facilityName: string;
    date?: string;
    type?: string;
    units?: number;
  }): Promise<DonationRecordDto> {
    const res = await apiClient.post<ApiResponse<DonationRecordDto>>('/me/donations', payload);
    return unwrapApiResponse(res);
  },

  // Feedback
  async submitFeedback(
    donationIdOrCode: string | number,
    rating: number,
    comment: string
  ): Promise<{ feedback: unknown; donorStats: DonorFeedbackStatsDto }> {
    const res = await apiClient.post<
      ApiResponse<{ feedback: unknown; donorStats: DonorFeedbackStatsDto }>
    >(`/donations/${encodeURIComponent(String(donationIdOrCode))}/feedback`, {
      rating,
      comment,
    });
    return unwrapApiResponse(res);
  },

  async getMyFeedback(): Promise<DonorFeedbackStatsDto> {
    const res = await apiClient.get<ApiResponse<DonorFeedbackStatsDto>>('/me/feedback');
    return unwrapApiResponse(res);
  },

  async getDonorFeedback(donorId: number | string): Promise<DonorFeedbackStatsDto> {
    const res = await apiClient.get<ApiResponse<DonorFeedbackStatsDto>>(
      `/donors/${encodeURIComponent(String(donorId))}/feedback`
    );
    return unwrapApiResponse(res);
  },

  // Facilities & Compatibility
  async getFacilities(params?: {
    lat?: number;
    lng?: number;
    q?: string;
    category?: string;
  }): Promise<FacilityListResponse> {
    const res = await apiClient.get<ApiResponse<FacilityListResponse>>('/blood-banks', { params });
    return unwrapApiResponse(res);
  },

  async getCompatibility(group: string): Promise<CompatibilityMatrixDto> {
    const res = await apiClient.get<ApiResponse<CompatibilityMatrixDto>>(
      `/compatibility/${encodeURIComponent(group)}`
    );
    return unwrapApiResponse(res);
  },

  // Geofences & Live Tracking
  async getGeofences(): Promise<GeofenceListResponse> {
    const res = await apiClient.get<ApiResponse<GeofenceListResponse>>('/me/geofences');
    return unwrapApiResponse(res);
  },

  async requestTracking(donorId: number, requestId?: string): Promise<TrackingSessionDto> {
    const res = await apiClient.post<ApiResponse<TrackingSessionDto>>('/tracking/request', {
      donor_id: donorId,
      request_id: requestId ?? null,
    });
    return unwrapApiResponse(res);
  },

  async getActiveTracking(params?: {
    request_id?: string;
    donor_id?: number;
  }): Promise<TrackingSessionDto> {
    const res = await apiClient.get<ApiResponse<TrackingSessionDto>>('/tracking/active', {
      params,
    });
    return unwrapApiResponse(res);
  },

  async stopTracking(sessionId: number): Promise<void> {
    const res = await apiClient.post<ApiResponse<unknown>>(
      `/tracking/${encodeURIComponent(String(sessionId))}/stop`
    );
    unwrapApiResponse(res);
  },
};
