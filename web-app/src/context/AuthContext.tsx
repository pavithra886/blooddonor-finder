import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useState,
  type ReactNode,
} from 'react';
import { ApiClientError, authService, tokenStorage, userService } from '../api';
import type {
  AuthResponseData,
  EmailLoginRequest,
  EmailRegisterRequest,
  SendOtpResponseData,
  UserProfileDto,
  UserRole,
  VerifyOtpRequest,
} from '../types';

interface AuthContextValue {
  user: UserProfileDto | null;
  isAuthenticated: boolean;
  isInitializing: boolean;
  isRoleSwitching: boolean;
  profileError: string | null;
  loginWithEmail: (payload: EmailLoginRequest) => Promise<AuthResponseData>;
  registerWithEmail: (payload: EmailRegisterRequest) => Promise<AuthResponseData>;
  sendOtp: (phone: string) => Promise<SendOtpResponseData>;
  verifyOtp: (payload: VerifyOtpRequest) => Promise<AuthResponseData>;
  refreshProfile: () => Promise<void>;
  switchRole: (role: UserRole) => Promise<UserProfileDto>;
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserProfileDto | null>(null);
  const [isInitializing, setIsInitializing] = useState<boolean>(() => Boolean(tokenStorage.getToken()));
  const [isRoleSwitching, setIsRoleSwitching] = useState(false);
  const [profileError, setProfileError] = useState<string | null>(null);

  const refreshProfile = useCallback(async () => {
    const token = tokenStorage.getToken();
    if (!token) {
      setUser(null);
      setProfileError(null);
      setIsInitializing(false);
      return;
    }

    setProfileError(null);
    try {
      const profile = await userService.getProfile();
      setUser(profile);
    } catch (err) {
      if (err instanceof ApiClientError && err.status === 401) {
        tokenStorage.clearToken();
        setUser(null);
        setProfileError(null);
      } else {
        const msg =
          err instanceof Error ? err.message : 'Unable to load your profile from the server.';
        setProfileError(msg);
      }
    } finally {
      setIsInitializing(false);
    }
  }, []);

  useEffect(() => {
    void refreshProfile();
  }, [refreshProfile]);

  const loginWithEmail = useCallback(async (payload: EmailLoginRequest) => {
    const data = await authService.emailLogin(payload);
    setUser(data.user);
    setProfileError(null);
    return data;
  }, []);

  const registerWithEmail = useCallback(async (payload: EmailRegisterRequest) => {
    const data = await authService.emailRegister(payload);
    setUser(data.user);
    setProfileError(null);
    return data;
  }, []);

  const sendOtp = useCallback(async (phone: string) => {
    return authService.sendOtp({ phone });
  }, []);

  const verifyOtp = useCallback(async (payload: VerifyOtpRequest) => {
    const data = await authService.verifyOtp(payload);
    setUser(data.user);
    setProfileError(null);
    return data;
  }, []);

  const switchRole = useCallback(async (role: UserRole) => {
    setIsRoleSwitching(true);
    try {
      const updated = await userService.updateRole(role);
      setUser(updated);
      return updated;
    } finally {
      setIsRoleSwitching(false);
    }
  }, []);

  const logout = useCallback(async () => {
    await authService.logout();
    setUser(null);
    setProfileError(null);
  }, []);

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: Boolean(user && tokenStorage.getToken()),
        isInitializing,
        isRoleSwitching,
        profileError,
        loginWithEmail,
        registerWithEmail,
        sendOtp,
        verifyOtp,
        refreshProfile,
        switchRole,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return ctx;
}
