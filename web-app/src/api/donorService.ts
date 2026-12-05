import { apiClient, unwrapApiResponse } from './client';
import type { ApiResponse } from '../types/api';
import type {
  DonorAlertSettingsDto,
  DonorDto,
  DonorSearchParams,
  DonorSearchResponse,
} from '../types/donor';

export const donorService = {
  async searchDonors(
    params: DonorSearchParams,
    signal?: AbortSignal
  ): Promise<DonorSearchResponse> {
    const res = await apiClient.get<ApiResponse<DonorSearchResponse>>('/donors/search', {
      params,
      signal,
    });
    return unwrapApiResponse(res);
  },

  async getDonorProfile(id: string): Promise<DonorDto> {
    const res = await apiClient.get<ApiResponse<DonorDto>>(`/donors/${encodeURIComponent(id)}`);
    return unwrapApiResponse(res);
  },

  async getAlertSettings(): Promise<DonorAlertSettingsDto> {
    const res = await apiClient.get<ApiResponse<DonorAlertSettingsDto>>('/me/alert-settings');
    return unwrapApiResponse(res);
  },

  async updateAlertSettings(settings: DonorAlertSettingsDto): Promise<DonorAlertSettingsDto> {
    const res = await apiClient.put<ApiResponse<DonorAlertSettingsDto>>(
      '/me/alert-settings',
      settings
    );
    return unwrapApiResponse(res);
  },
};
