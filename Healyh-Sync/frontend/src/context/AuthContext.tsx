import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode
} from 'react';
import {
  AUTH_CHANGE_EVENT,
  DEMO_ACCESS_TOKEN,
  authService,
  clearStoredSession,
  getAccessToken,
  getStoredUser,
  setStoredSession
} from '../services/api';
import type { AuthUser, Role } from '../types';

interface AuthContextValue {
  user: AuthUser | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (email: string, password: string) => Promise<AuthUser>;
  logout: () => Promise<void>;
  startDemoSession: (role: Role) => void;
  refreshSession: () => Promise<void>;
  hasRole: (...roles: Role[]) => boolean;
  canAccess: (allowedRoles?: Role[]) => boolean;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(() => getStoredUser());
  const [isLoading, setIsLoading] = useState(() => Boolean(getAccessToken()));

  useEffect(() => {
    const handleAuthChange = (event: Event) => {
      setUser((event as CustomEvent<AuthUser | null>).detail);
    };

    window.addEventListener(AUTH_CHANGE_EVENT, handleAuthChange);
    return () => window.removeEventListener(AUTH_CHANGE_EVENT, handleAuthChange);
  }, []);

  useEffect(() => {
    let active = true;
    const token = getAccessToken();

    async function hydrate() {
      if (!token) {
        setIsLoading(false);
        return;
      }

      if (token === DEMO_ACCESS_TOKEN) {
        setIsLoading(false);
        return;
      }

      try {
        const currentUser = await authService.me();
        if (active) {
          setUser(currentUser);
        }
      } catch {
        clearStoredSession();
        if (active) {
          setUser(null);
        }
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    }

    void hydrate();
    return () => {
      active = false;
    };
  }, []);

  const login = useCallback(async (email: string, password: string) => {
    const authenticatedUser = await authService.login({ email, password });
    setUser(authenticatedUser);
    return authenticatedUser;
  }, []);

  const logout = useCallback(async () => {
    await authService.logout();
    setUser(null);
  }, []);

  const startDemoSession = useCallback((role: Role) => {
    setStoredSession({
      accessToken: DEMO_ACCESS_TOKEN,
      refreshToken: DEMO_ACCESS_TOKEN,
      tokenType: 'Bearer',
      expiresIn: 3600,
      user: {
        id: 'demo-user',
        name: 'Demo Workspace',
        email: 'demo@healthsync.local',
        roles: [role]
      }
    });
    setUser(getStoredUser());
    setIsLoading(false);
  }, []);

  const refreshSession = useCallback(async () => {
    const refreshedUser = await authService.refresh();
    if (refreshedUser) {
      setUser(refreshedUser);
    }
  }, []);

  const hasRole = useCallback(
    (...roles: Role[]) => roles.some((role) => user?.roles.includes(role)),
    [user]
  );

  const canAccess = useCallback(
    (allowedRoles?: Role[]) => {
      if (!allowedRoles || allowedRoles.length === 0) {
        return true;
      }
      if (user?.roles.includes('SUPER_ADMIN')) {
        return true;
      }
      return hasRole(...allowedRoles);
    },
    [hasRole, user]
  );

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      isAuthenticated: Boolean(user && getAccessToken()),
      isLoading,
      login,
      logout,
      startDemoSession,
      refreshSession,
      hasRole,
      canAccess
    }),
    [canAccess, hasRole, isLoading, login, logout, refreshSession, startDemoSession, user]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return context;
}
