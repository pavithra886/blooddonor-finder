import axios, { AxiosError, type AxiosResponse } from 'axios';
import type { ApiError, ApiResponse } from '../types/api';

const TOKEN_STORAGE_KEY = 'bdf_auth_token';

export const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL?.replace(/\/+$/, '') ||
  'http://localhost/blooddonorfinder3/backend/public';

export const tokenStorage = {
  getToken(): string | null {
    return localStorage.getItem(TOKEN_STORAGE_KEY);
  },
  setToken(token: string): void {
    localStorage.setItem(TOKEN_STORAGE_KEY, token);
  },
  clearToken(): void {
    localStorage.removeItem(TOKEN_STORAGE_KEY);
  },
};

export class ApiClientError extends Error implements ApiError {
  status: number;
  errors?: Record<string, string[]> | null;
  isNetworkError: boolean;
  isTimeout: boolean;
  isCanceled?: boolean;

  constructor(err: ApiError) {
    super(err.message);
    this.name = 'ApiClientError';
    this.status = err.status;
    this.errors = err.errors;
    this.isNetworkError = err.isNetworkError;
    this.isTimeout = err.isTimeout;
    this.isCanceled = err.isCanceled;
  }
}

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
    Accept: 'application/json',
  },
  timeout: 15000,
});

apiClient.interceptors.request.use((config) => {
  const token = tokenStorage.getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

function toApiClientError(error: AxiosError<ApiResponse<unknown>>): ApiClientError {
  const isCanceled = axios.isCancel(error) || error.code === 'ERR_CANCELED';
  const isTimeout = !isCanceled && error.code === 'ECONNABORTED';
  const isNetworkError = !isCanceled && !error.response && !isTimeout;
  const status = error.response?.status ?? 0;
  const serverMessage = error.response?.data?.message;
  const rawErrors = error.response?.data?.data;
  const errors =
    rawErrors && typeof rawErrors === 'object' && !Array.isArray(rawErrors)
      ? (rawErrors as Record<string, string[]>)
      : null;

  if (status === 401 && !error.config?.url?.includes('/auth/')) {
    tokenStorage.clearToken();
  }

  let message = serverMessage || error.message || 'An unexpected error occurred.';
  if (isTimeout) {
    message = 'Request timed out. Please check your connection and try again.';
  } else if (isNetworkError) {
    message = 'Cannot reach the server. Please verify Apache/network connectivity.';
  } else if (!serverMessage) {
    if (status === 401) message = 'Session expired or unauthorized. Please sign in again.';
    else if (status === 403) message = 'You do not have permission to perform this action.';
    else if (status === 404) message = 'Requested resource was not found.';
    else if (status === 422) message = 'Validation failed. Please check your input.';
    else if (status >= 500) message = 'Server error occurred while processing the request.';
  }

  return new ApiClientError({
    status,
    message: isCanceled ? 'Request cancelled.' : message,
    errors,
    isNetworkError,
    isTimeout,
    isCanceled,
  });
}

apiClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ApiResponse<unknown>>) => Promise.reject(toApiClientError(error))
);

export function unwrapApiResponse<T>(response: AxiosResponse<ApiResponse<T>>): T {
  const body = response.data;
  if (!body || !body.success) {
    throw new ApiClientError({
      status: response.status,
      message: body?.message || 'Request failed.',
      isNetworkError: false,
      isTimeout: false,
    });
  }
  return body.data as T;
}
