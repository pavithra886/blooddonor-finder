import { apiClient, unwrapApiResponse } from './client';
import type { ApiResponse } from '../types/api';
import type {
  BloodRequestDto,
  CreateBloodRequestPayload,
  RequestListResponse,
  RequestMatchesResponse,
  RequestStatsDto,
  TimelineItemDto,
} from '../types/request';

export const requestService = {
  async createRequest(payload: CreateBloodRequestPayload): Promise<BloodRequestDto> {
    const res = await apiClient.post<ApiResponse<BloodRequestDto>>('/requests', payload);
    return unwrapApiResponse(res);
  },

  async getRequests(params?: { status?: string; type?: string }): Promise<RequestListResponse> {
    const res = await apiClient.get<ApiResponse<RequestListResponse>>('/requests', { params });
    return unwrapApiResponse(res);
  },

  async getRequestStats(): Promise<RequestStatsDto> {
    const res = await apiClient.get<ApiResponse<RequestStatsDto>>('/requests/stats');
    return unwrapApiResponse(res);
  },

  async getRequestById(id: string): Promise<BloodRequestDto> {
    const res = await apiClient.get<ApiResponse<BloodRequestDto>>(
      `/requests/${encodeURIComponent(id)}`
    );
    return unwrapApiResponse(res);
  },

  async getRequestMatches(id: string): Promise<RequestMatchesResponse> {
    const res = await apiClient.get<ApiResponse<RequestMatchesResponse>>(
      `/requests/${encodeURIComponent(id)}/matches`
    );
    return unwrapApiResponse(res);
  },

  async selectDonor(requestId: string, donorId: number): Promise<void> {
    const res = await apiClient.post<ApiResponse<unknown>>(
      `/requests/${encodeURIComponent(requestId)}/select-donor`,
      { donor_id: donorId }
    );
    unwrapApiResponse(res);
  },

  async respondToRequest(requestId: string, action: 'accept' | 'reject'): Promise<BloodRequestDto> {
    const res = await apiClient.post<ApiResponse<BloodRequestDto>>(
      `/requests/${encodeURIComponent(requestId)}/respond`,
      { action }
    );
    return unwrapApiResponse(res);
  },

  async cancelRequest(requestId: string): Promise<void> {
    const res = await apiClient.post<ApiResponse<unknown>>(
      `/requests/${encodeURIComponent(requestId)}/cancel`
    );
    unwrapApiResponse(res);
  },

  async fulfillRequest(requestId: string): Promise<void> {
    const res = await apiClient.post<ApiResponse<unknown>>(
      `/requests/${encodeURIComponent(requestId)}/fulfill`
    );
    unwrapApiResponse(res);
  },

  async donorReached(requestId: string): Promise<BloodRequestDto> {
    const res = await apiClient.post<ApiResponse<BloodRequestDto>>(
      `/requests/${encodeURIComponent(requestId)}/donor-reached`
    );
    return unwrapApiResponse(res);
  },

  async donorComplete(requestId: string): Promise<BloodRequestDto> {
    const res = await apiClient.post<ApiResponse<BloodRequestDto>>(
      `/requests/${encodeURIComponent(requestId)}/donor-complete`
    );
    return unwrapApiResponse(res);
  },

  async recipientConfirm(
    requestId: string,
    action: 'confirm' | 'dispute',
    reason?: string
  ): Promise<{ verified: boolean; request: BloodRequestDto }> {
    const res = await apiClient.post<ApiResponse<{ verified: boolean; request: BloodRequestDto }>>(
      `/requests/${encodeURIComponent(requestId)}/recipient-confirm`,
      { action, reason }
    );
    return unwrapApiResponse(res);
  },

  async getTimeline(requestId: string): Promise<TimelineItemDto[]> {
    const res = await apiClient.get<ApiResponse<TimelineItemDto[]>>(
      `/requests/${encodeURIComponent(requestId)}/timeline`
    );
    return unwrapApiResponse(res);
  },

  async getRequestLiveTracking(requestId: string): Promise<{
    can_view: boolean;
    request_status: string;
    is_sharing?: boolean;
    tracking: {
      session_id: number;
      request_id: number;
      donor_id: number;
      donor_name: string;
      donor_lat: number | null;
      donor_lng: number | null;
      availability_status: string;
      travel_status: string;
      eta_text: string;
      status_message: string;
      last_location_update: string;
      hospital_name: string;
      hospital_lat: number | null;
      hospital_lng: number | null;
    } | null;
  }> {
    const res = await apiClient.get<ApiResponse<any>>(
      `/tracking/request/${encodeURIComponent(requestId)}`
    );
    return unwrapApiResponse(res);
  },

  async updateRequestLiveInfo(payload: {
    request_id: number;
    lat?: number | null;
    lng?: number | null;
    availability_status?: string;
    travel_status?: string;
    eta_text?: string;
    status_message?: string;
    is_sharing?: boolean;
  }): Promise<{ is_sharing: boolean }> {
    const res = await apiClient.post<ApiResponse<{ is_sharing: boolean }>>(
      '/tracking/live-update',
      payload
    );
    return unwrapApiResponse(res);
  },
};
