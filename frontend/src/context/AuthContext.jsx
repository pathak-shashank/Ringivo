import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { useSnackbar } from 'notistack';
import { authApi } from '../api/auth.js';
import { tokenStore } from '../api/tokenStore.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => tokenStore.getUser());
  const [initializing, setInitializing] = useState(Boolean(tokenStore.getAccessToken()));
  const { enqueueSnackbar } = useSnackbar();

  useEffect(() => {
    let mounted = true;
    if (!tokenStore.getAccessToken()) {
      setInitializing(false);
      return;
    }
    authApi.profile()
      .then((profile) => {
        if (mounted) {
          localStorage.setItem('ringivo.user', JSON.stringify(profile));
          setUser(profile);
        }
      })
      .catch(() => {
        tokenStore.clear();
        if (mounted) {
          setUser(null);
        }
      })
      .finally(() => mounted && setInitializing(false));
    return () => {
      mounted = false;
    };
  }, []);

  const value = useMemo(() => ({
    user,
    initializing,
    isAuthenticated: Boolean(user && tokenStore.getAccessToken()),
    login: async (payload) => {
      const session = await authApi.login(payload);
      tokenStore.setSession(session);
      setUser(session.user);
      enqueueSnackbar('Signed in', { variant: 'success' });
      return session;
    },
    register: async (payload) => {
      const session = await authApi.register(payload);
      tokenStore.setSession(session);
      setUser(session.user);
      return session;
    },
    logout: async () => {
      const refreshToken = tokenStore.getRefreshToken();
      try {
        if (refreshToken) {
          await authApi.logout(refreshToken);
        }
      } finally {
        tokenStore.clear();
        setUser(null);
      }
    }
  }), [enqueueSnackbar, initializing, user]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return context;
}
