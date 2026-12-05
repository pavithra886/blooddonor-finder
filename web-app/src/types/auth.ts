import type { UserProfileDto } from './user';

export interface EmailLoginRequest {
  email: string;
  password: string;
}

export interface EmailRegisterRequest {
  full_name: string;
  email: string;
  password: string;
  current_role?: 'Recipient' | 'Donor';
}

export interface SendOtpRequest {
  phone: string;
}

export interface SendOtpResponseData {
  phone: string;
  masked_phone?: string | null;
  expires_in: number;
  cooldown: number;
  sms_sent: boolean;
}

export interface VerifyOtpRequest {
  phone?: string;
  code?: string;
  otp?: string;
}

export interface AuthResponseData {
  user: UserProfileDto;
  token: string;
  refresh_token: string;
  expires_at: string;
  is_new_user: boolean;
}
