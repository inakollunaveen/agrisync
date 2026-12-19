import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react';
import { apiClient, extractApiError, registerUnauthorizedHandler, setAuthToken } from '../lib/apiClient';
import type { ApiEnvelope, AuthResponse, RoleName, UserProfile } from '../types/api';

interface RegisterPayload {
  email: string;
  password: string;
  role: Exclude<RoleName, 'ADMIN'>;
  fullName: string;
  phone: string;
  villageId?: number;
  addressLine?: string;
  organizationName?: string;
}

export interface HealthResult {
  status: 'UP' | 'DOWN';
  db: 'UP' | 'DOWN' | 'UNKNOWN';
  time?: string;
  latencyMs: number;
  lastCheckedAt: string;
  error?: string;
}

interface AuthContextValue {
  user: UserProfile | null;
  isAuthenticated: boolean;
  backendStatus: 'checking' | 'connected' | 'disconnected';
  healthResult: HealthResult | null;
  sessionNotice: string | null;
  clearSessionNotice: () => void;
  checkBackend: () => Promise<HealthResult>;
  login: (email: string, password: string) => Promise<UserProfile>;
  register: (payload: RegisterPayload) => Promise<UserProfile>;
  logout: () => Promise<void>;
  refreshUser: () => Promise<void>;
  updateSessionToken: (token: string, profile: UserProfile) => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

function parseHealthPayload(raw: unknown): { status: 'UP' | 'DOWN'; db: 'UP' | 'DOWN' | 'UNKNOWN'; time?: string } {
  if (raw && typeof raw === 'object') {
    const obj = raw as Record<string, unknown>;
    const nested = obj.data && typeof obj.data === 'object' ? (obj.data as Record<string, unknown>) : obj;
    const status = String(nested.status || '').toUpperCase() === 'UP' ? 'UP' : 'DOWN';
    const rawDb = String(nested.db || '').toUpperCase();
    const db = rawDb === 'UP' || rawDb === 'DOWN' ? rawDb : 'UNKNOWN';
    const time = typeof nested.time === 'string'
      ? nested.time
      : typeof nested.timestamp === 'string'
        ? nested.timestamp
        : undefined;
    return { status, db, time };
  }
  return { status: 'DOWN', db: 'UNKNOWN' };
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserProfile | null>(null);
  const [backendStatus, setBackendStatus] = useState<'checking' | 'connected' | 'disconnected'>('checking');
  const [healthResult, setHealthResult] = useState<HealthResult | null>(null);
  const [sessionNotice, setSessionNotice] = useState<string | null>(null);

  const checkBackend = useCallback(async (): Promise<HealthResult> => {
    setBackendStatus('checking');
    const started = typeof performance !== 'undefined' ? performance.now() : Date.now();
    try {
      const res = await apiClient.get('/health', { timeout: 5000 });
      const elapsed = Math.round((typeof performance !== 'undefined' ? performance.now() : Date.now()) - started);
      const parsed = parseHealthPayload(res.data);
      const result: HealthResult = {
        status: parsed.status,
        db: parsed.db,
        time: parsed.time,
        latencyMs: elapsed,
        lastCheckedAt: new Date().toISOString(),
      };
      setHealthResult(result);
      setBackendStatus(parsed.status === 'UP' ? 'connected' : 'disconnected');
      return result;
    } catch (err) {
      const elapsed = Math.round((typeof performance !== 'undefined' ? performance.now() : Date.now()) - started);
      const parsedErr = extractApiError(err);
      const result: HealthResult = {
        status: 'DOWN',
        db: 'UNKNOWN',
        latencyMs: elapsed,
        lastCheckedAt: new Date().toISOString(),
        error: parsedErr.message,
      };
      setHealthResult(result);
      setBackendStatus('disconnected');
      return result;
    }
  }, []);

  useEffect(() => {
    void checkBackend();
  }, [checkBackend]);

  useEffect(() => {
    registerUnauthorizedHandler(() => {
      setUser(null);
      setAuthToken(null);
      setSessionNotice('Your session expired. Please sign in again.');
    });
  }, []);

  const login = useCallback(async (email: string, password: string) => {
    const res = await apiClient.post<ApiEnvelope<AuthResponse>>('/auth/login', { email, password });
    setAuthToken(res.data.data.token);
    setUser(res.data.data.user);
    setBackendStatus('connected');
    setSessionNotice(null);
    return res.data.data.user;
  }, []);

  const register = useCallback(async (payload: RegisterPayload) => {
    const res = await apiClient.post<ApiEnvelope<AuthResponse>>('/auth/register', payload);
    setAuthToken(res.data.data.token);
    setUser(res.data.data.user);
    setBackendStatus('connected');
    setSessionNotice(null);
    return res.data.data.user;
  }, []);

  const logout = useCallback(async () => {
    try {
      await apiClient.post('/auth/logout');
    } catch {
      // Clear local session even if token already expired or server unreachable
    } finally {
      setAuthToken(null);
      setUser(null);
    }
  }, []);

  const refreshUser = useCallback(async () => {
    try {
      const res = await apiClient.get<ApiEnvelope<UserProfile>>('/auth/me');
      setUser(res.data.data);
    } catch (err) {
      const parsed = extractApiError(err);
      if (parsed.networkError) {
        setBackendStatus('disconnected');
      }
    }
  }, []);

  const updateSessionToken = useCallback((token: string, profile: UserProfile) => {
    setAuthToken(token);
    setUser(profile);
  }, []);

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: Boolean(user),
        backendStatus,
        healthResult,
        sessionNotice,
        clearSessionNotice: () => setSessionNotice(null),
        checkBackend,
        login,
        register,
        logout,
        refreshUser,
        updateSessionToken,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
