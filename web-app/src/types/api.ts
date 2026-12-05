export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T | null;
}

export interface ApiError {
  status: number;
  message: string;
  errors?: Record<string, string[]> | null;
  isNetworkError: boolean;
  isTimeout: boolean;
  isCanceled?: boolean;
}
