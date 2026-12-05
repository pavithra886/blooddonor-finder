import { apiClient, unwrapApiResponse } from './client';
import type { ApiResponse } from '../types/api';
import type {
  DonorDashboardDto,
  LocationPayload,
  RegisterProfileRequest,
  UpdateProfileRequest,
  UserProfileDto,
  UserRole,
} from '../types/user';

export const userService = {
  async getProfile(): Promise<UserProfileDto> {
    const res = await apiClient.get<ApiResponse<UserProfileDto>>('/me');
    return unwrapApiResponse(res);
  },

  async getDonorDashboard(): Promise<DonorDashboardDto> {
    const res = await apiClient.get<ApiResponse<DonorDashboardDto>>('/me/dashboard');
    return unwrapApiResponse(res);
  },

  async updateProfile(payload: UpdateProfileRequest): Promise<UserProfileDto> {
    const res = await apiClient.put<ApiResponse<UserProfileDto>>('/me', payload);
    return unwrapApiResponse(res);
  },

  async registerProfile(payload: RegisterProfileRequest): Promise<UserProfileDto> {
    const res = await apiClient.post<ApiResponse<UserProfileDto>>('/me/register-profile', payload);
    return unwrapApiResponse(res);
  },

  async updateRole(current_role: UserRole): Promise<UserProfileDto> {
    const res = await apiClient.post<ApiResponse<UserProfileDto>>('/me/role', { current_role });
    return unwrapApiResponse(res);
  },

  async updateAvailability(is_available: boolean): Promise<void> {
    const res = await apiClient.put<ApiResponse<unknown>>('/me/availability', { is_available });
    unwrapApiResponse(res);
  },

  async updateLocation(payload: LocationPayload): Promise<void> {
    const res = await apiClient.put<ApiResponse<unknown>>('/me/location', payload);
    unwrapApiResponse(res);
  },
};
