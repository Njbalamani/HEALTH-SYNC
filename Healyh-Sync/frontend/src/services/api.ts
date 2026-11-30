import axios, {
  AxiosError,
  type AxiosRequestConfig,
  type AxiosResponse,
  type InternalAxiosRequestConfig
} from 'axios';
import type {
  ApiEnvelope,
  AuthSession,
  AuthUser,
  LoginRequest,
  RefreshRequest
} from '../types';

export const AUTH_CHANGE_EVENT = 'healthsync:auth-change';
export const DEMO_ACCESS_TOKEN = 'healthsync-demo-session';

const STORAGE_KEYS = {
  accessToken: 'healthsync.accessToken',
  refreshToken: 'healthsync.refreshToken',
  tokenType: 'healthsync.tokenType',
  expiresIn: 'healthsync.expiresIn',
  user: 'healthsync.user'
} as const;

const DEFAULT_API_URL = 'http://localhost:8080/api/v1';

export class ApiClientError extends Error {
  status: number;
  fieldErrors: Record<string, string>;

  constructor(message: string, status = 0, fieldErrors: Record<string, string> = {}) {
    super(message);
    this.name = 'ApiClientError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

type RetryableConfig = InternalAxiosRequestConfig & { _retry?: boolean };

function readStorage(key: string): string | null {
  try {
    return window.localStorage.getItem(key);
  } catch {
    return null;
  }
}

function writeStorage(key: string, value: string): void {
  try {
    window.localStorage.setItem(key, value);
  } catch {
    return;
  }
}

function removeStorage(key: string): void {
  try {
    window.localStorage.removeItem(key);
  } catch {
    return;
  }
}

function emitAuthChange(user: AuthUser | null): void {
  window.dispatchEvent(new CustomEvent<AuthUser | null>(AUTH_CHANGE_EVENT, { detail: user }));
}

export function getAccessToken(): string | null {
  return readStorage(STORAGE_KEYS.accessToken);
}

export function getRefreshToken(): string | null {
  return readStorage(STORAGE_KEYS.refreshToken);
}

export function getStoredUser(): AuthUser | null {
  const raw = readStorage(STORAGE_KEYS.user);
  if (!raw) {
    return null;
  }

  try {
    const parsed = JSON.parse(raw) as Partial<AuthUser>;
    if (!parsed.id || !parsed.name || !parsed.email || !Array.isArray(parsed.roles)) {
      return null;
    }

    return parsed as AuthUser;
  } catch {
    return null;
  }
}

export function setStoredUser(user: AuthUser | null): void {
  if (user) {
    writeStorage(STORAGE_KEYS.user, JSON.stringify(user));
  } else {
    removeStorage(STORAGE_KEYS.user);
  }
  emitAuthChange(user);
}

export function setStoredSession(session: AuthSession): void {
  writeStorage(STORAGE_KEYS.accessToken, session.accessToken);
  writeStorage(STORAGE_KEYS.refreshToken, session.refreshToken);
  writeStorage(STORAGE_KEYS.tokenType, session.tokenType || 'Bearer');
  writeStorage(STORAGE_KEYS.expiresIn, String(session.expiresIn ?? 0));
  if (session.user) {
    setStoredUser(session.user);
  }
}

export function clearStoredSession(): void {
  Object.values(STORAGE_KEYS).forEach(removeStorage);
  emitAuthChange(null);
}

export function getApiBaseUrl(): string {
  return import.meta.env.VITE_API_URL || DEFAULT_API_URL;
}

const apiClient = axios.create({
  baseURL: getApiBaseUrl(),
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
    Accept: 'application/json'
  }
});

const refreshClient = axios.create({
  baseURL: getApiBaseUrl(),
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
    Accept: 'application/json'
  }
});

let refreshPromise: Promise<string | null> | null = null;

function isAuthEndpoint(url: string): boolean {
  return url.includes('/auth/login') || url.includes('/auth/refresh') || url.includes('/auth/logout');
}

function normalizeError(error: unknown): ApiClientError {
  if (error instanceof ApiClientError) {
    return error;
  }

  if (error instanceof AxiosError) {
    const envelope = error.response?.data as ApiEnvelope<unknown> | undefined;
    const message = envelope?.message || error.message || 'Request failed';
    return new ApiClientError(message, error.response?.status ?? 0, envelope?.errors ?? {});
  }

  return new ApiClientError(error instanceof Error ? error.message : 'Request failed');
}

async function refreshAccessToken(): Promise<string | null> {
  const token = getRefreshToken();
  if (!token) {
    return null;
  }

  if (!refreshPromise) {
    refreshPromise = refreshClient
      .post<ApiEnvelope<AuthSession>>('/auth/refresh', { refreshToken: token } satisfies RefreshRequest)
      .then((response) => {
        const session = response.data.data;
        if (!response.data.success || !session?.accessToken) {
          return null;
        }

        setStoredSession({
          accessToken: session.accessToken,
          refreshToken: session.refreshToken || token,
          tokenType: session.tokenType || 'Bearer',
          expiresIn: session.expiresIn ?? 0,
          user: session.user || getStoredUser() || undefined
        });
        return session.accessToken;
      })
      .catch(() => null)
      .finally(() => {
        refreshPromise = null;
      });
  }

  return refreshPromise;
}

apiClient.interceptors.request.use((config) => {
  const token = getAccessToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  async (error: AxiosError<ApiEnvelope<unknown>>) => {
    const original = error.config as RetryableConfig | undefined;
    if (!original || error.response?.status !== 401 || original._retry || isAuthEndpoint(original.url || '')) {
      return Promise.reject(normalizeError(error));
    }

    original._retry = true;
    const token = await refreshAccessToken();
    if (!token) {
      clearStoredSession();
      return Promise.reject(normalizeError(error));
    }

    original.headers = original.headers ?? {};
    original.headers.Authorization = `Bearer ${token}`;
    return apiClient.request(original);
  }
);

async function request<T>(config: AxiosRequestConfig): Promise<T> {
  if (getAccessToken() === DEMO_ACCESS_TOKEN) {
    throw new ApiClientError('Demo workspace uses local data');
  }

  const response: AxiosResponse<ApiEnvelope<T>> = await apiClient.request<ApiEnvelope<T>>(config);
  const envelope = response.data;

  if (!envelope || typeof envelope.success !== 'boolean') {
    throw new ApiClientError('Unexpected server response', response.status);
  }

  if (!envelope.success) {
    throw new ApiClientError(envelope.message || 'Request failed', response.status, envelope.errors ?? {});
  }

  return envelope.data;
}

export const api = {
  get: <T>(url: string, config: AxiosRequestConfig = {}) =>
    request<T>({ ...config, url, method: 'GET' }),
  post: <T>(url: string, data?: unknown, config: AxiosRequestConfig = {}) =>
    request<T>({ ...config, url, data, method: 'POST' }),
  patch: <T>(url: string, data?: unknown, config: AxiosRequestConfig = {}) =>
    request<T>({ ...config, url, data, method: 'PATCH' }),
  put: <T>(url: string, data?: unknown, config: AxiosRequestConfig = {}) =>
    request<T>({ ...config, url, data, method: 'PUT' }),
  delete: <T>(url: string, config: AxiosRequestConfig = {}) =>
    request<T>({ ...config, url, method: 'DELETE' })
};

export const authService = {
  login: async (credentials: LoginRequest): Promise<AuthUser> => {
    const session = await api.post<AuthSession>('/auth/login', credentials);
    setStoredSession(session);
    if (session.user) {
      return session.user;
    }

    return {
      id: 'authenticated-user',
      name: credentials.email.split('@')[0] || 'User',
      email: credentials.email,
      roles: ['PATIENT']
    };
  },
  refresh: async (): Promise<AuthUser | null> => {
    const token = await refreshAccessToken();
    return token ? getStoredUser() : null;
  },
  logout: async (): Promise<void> => {
    try {
      await api.post('/auth/logout');
    } catch {
      return;
    } finally {
      clearStoredSession();
    }
  },
  me: async (): Promise<AuthUser> => {
    const user = await api.get<AuthUser>('/auth/me');
    setStoredUser(user);
    return user;
  }
};

export function getErrorMessage(error: unknown): string {
  if (error instanceof ApiClientError) {
    return error.message;
  }
  if (error instanceof AxiosError) {
    return error.message;
  }
  return error instanceof Error ? error.message : 'Something went wrong';
}

export function getFieldErrors(error: unknown): Record<string, string> {
  return error instanceof ApiClientError ? error.fieldErrors : {};
}
