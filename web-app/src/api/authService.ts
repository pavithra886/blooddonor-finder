import { apiClient, tokenStorage, unwrapApiResponse } from './client';
import type { ApiResponse } from '../types/api';
import type {
  AuthResponseData,
  EmailLoginRequest,
  EmailRegisterRequest,
  SendOtpRequest,
  SendOtpResponseData,
  VerifyOtpRequest,
} from '../types/auth';

export const authService = {
  async emailLogin(payload: EmailLoginRequest): Promise<AuthResponseData> {
    const res = await apiClient.post<ApiResponse<AuthResponseData>>('/auth/email-login', payload);
    const data = unwrapApiResponse(res);
    if (data?.token) {
      tokenStorage.setToken(data.token);
    }
    return data;
  },

  async emailRegister(payload: EmailRegisterRequest): Promise<AuthResponseData> {
    const res = await apiClient.post<ApiResponse<AuthResponseData>>('/auth/email-register', payload);
    const data = unwrapApiResponse(res);
    if (data?.token) {
      tokenStorage.setToken(data.token);
    }
    return data;
  },

  async sendOtp(payload: SendOtpRequest): Promise<SendOtpResponseData> {
    const res = await apiClient.post<ApiResponse<SendOtpResponseData>>('/auth/send-otp', payload);
    return unwrapApiResponse(res);
  },

  async verifyOtp(payload: VerifyOtpRequest): Promise<AuthResponseData> {
    const res = await apiClient.post<ApiResponse<AuthResponseData>>('/auth/verify-otp', payload);
    const data = unwrapApiResponse(res);
    if (data?.token) {
      tokenStorage.setToken(data.token);
    }
    return data;
  },

  async logout(): Promise<void> {
    try {
      await apiClient.post<ApiResponse<null>>('/auth/logout');
    } finally {
      tokenStorage.clearToken();
    }
  },
};
