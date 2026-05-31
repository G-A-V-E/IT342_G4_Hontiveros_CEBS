import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import api, {
  clearAuthStorage,
  getAuthToken,
  getStoredAuthUser,
  getStoredRefreshToken,
  logoutAuth,
  normalizeApiError,
  refreshAuth,
  setAuthToken,
} from '../services/api';

const AuthContext = createContext(null);

function unwrapAuthPayload(payload) {
  if (!payload) return {};

  const data = payload?.data && typeof payload.data === 'object' ? payload.data : payload;

  return {
    accessToken: data?.accessToken || data?.token || payload?.accessToken || payload?.token || null,
    refreshToken: data?.refreshToken || payload?.refreshToken || null,
    user: data?.user || payload?.user || data?.account || payload?.account || null,
  };
}

function normalizeRole(role) {
  if (!role) return '';
  return String(role).replace(/^ROLE_/, '').toUpperCase();
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => getStoredAuthUser());
  const [accessToken, setAccessTokenState] = useState(() => getAuthToken());
  const [authReady, setAuthReady] = useState(false);
  const [authError, setAuthError] = useState('');

  useEffect(() => {
    let cancelled = false;

    async function bootstrapAuth() {
      const storedUser = getStoredAuthUser();
      const storedToken = getAuthToken();

      if (storedUser && storedToken) {
        setUser(storedUser);
        setAccessTokenState(storedToken);
        setAuthToken(storedToken, storedUser, getStoredRefreshToken());
        if (!cancelled) {
          setAuthReady(true);
        }
        return;
      }

      if (storedUser && !storedToken) {
        const storedRefreshToken = getStoredRefreshToken();

        if (!storedRefreshToken) {
          clearAuthStorage();
          setUser(null);
          setAccessTokenState(null);

          if (!cancelled) {
            setAuthReady(true);
          }

          return;
        }

        setUser(storedUser);

        try {
          const response = await refreshAuth(storedRefreshToken);
          const session = unwrapAuthPayload(response?.data);
          const nextToken = session.accessToken || null;
          const nextRefreshToken = session.refreshToken || storedRefreshToken || null;
          const nextUser = session.user || storedUser;

          if (nextToken) {
            setAccessTokenState(nextToken);
            setAuthToken(nextToken, nextUser, nextRefreshToken);
          } else {
            clearAuthStorage();
            setUser(null);
            setAccessTokenState(null);
          }
        } catch {
          clearAuthStorage();
          setUser(null);
          setAccessTokenState(null);
        } finally {
          if (!cancelled) {
            setAuthReady(true);
          }
        }

        return;
      }

      clearAuthStorage();
      setUser(null);
      setAccessTokenState(null);

      if (!cancelled) {
        setAuthReady(true);
      }
    }

    bootstrapAuth();

    return () => {
      cancelled = true;
    };
  }, []);

  const applySession = useCallback((session, fallbackUser = null) => {
    const nextUser = session?.user ?? fallbackUser ?? null;
    const nextToken = session?.accessToken ?? null;
    const nextRefreshToken = session?.refreshToken ?? null;

    setUser(nextUser);
    setAccessTokenState(nextToken);
    setAuthToken(nextToken, nextUser, nextRefreshToken);
    setAuthError('');

    return { accessToken: nextToken, refreshToken: nextRefreshToken, user: nextUser };
  }, []);

  const login = useCallback(
    async (credentials) => {
      const response = await api.post('/auth/login', credentials, { skipAuthRefresh: true });
      const session = unwrapAuthPayload(response?.data);
      return applySession(session);
    },
    [applySession]
  );

  const register = useCallback(
    async (payload) => {
      const response = await api.post('/auth/register', payload, { skipAuthRefresh: true });
      const session = unwrapAuthPayload(response?.data);

      if (session.accessToken || session.user || session.refreshToken) {
        applySession(session);
      }

      return response?.data;
    },
    [applySession]
  );

  const refreshSession = useCallback(async () => {
    try {
      const storedRefreshToken = getStoredRefreshToken();

      if (!storedRefreshToken) {
        clearAuthStorage();
        setUser(null);
        setAccessTokenState(null);
        return null;
      }

      const response = await refreshAuth(storedRefreshToken);
      const session = unwrapAuthPayload(response?.data);
      const nextUser = session.user || user || getStoredAuthUser();
      const nextRefreshToken = session.refreshToken || storedRefreshToken || null;

      if (session.accessToken || session.user || session.refreshToken) {
        applySession(
          {
            accessToken: session.accessToken || accessToken || null,
            refreshToken: nextRefreshToken,
            user: nextUser,
          },
          nextUser
        );
      } else {
        clearAuthStorage();
        setUser(null);
        setAccessTokenState(null);
      }

      return response?.data;
    } catch (error) {
      clearAuthStorage();
      setUser(null);
      setAccessTokenState(null);
      throw new Error(normalizeApiError(error));
    }
  }, [accessToken, applySession, user]);

  const logout = useCallback(async () => {
    try {
      await logoutAuth();
    } catch {
      // Best effort logout. Always clear client state.
    } finally {
      clearAuthStorage();
      setUser(null);
      setAccessTokenState(null);
      setAuthError('');
    }
  }, []);

  const updateUser = useCallback(
    (nextUser) => {
      setUser(nextUser);
      setAuthToken(accessToken, nextUser);
    },
    [accessToken]
  );

  const value = useMemo(() => {
    const role = normalizeRole(user?.role);
    const isAuthenticated = Boolean(user && accessToken);

    return {
      user,
      accessToken,
      role,
      isAuthenticated,
      isAdmin: role === 'ADMIN',
      isUser: role === 'USER' || role === '',
      authReady,
      authError,
      setAuthError,
      clearAuthError: () => setAuthError(''),
      login,
      register,
      logout,
      refreshSession,
      updateUser,
      setUser,
      setAccessTokenState,
      handleAuthError: (error) => {
        const message = normalizeApiError(error);
        setAuthError(message);
        return message;
      },
    };
  }, [accessToken, authError, authReady, login, logout, refreshSession, register, updateUser, user]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }

  return context;
}

export default AuthContext;
