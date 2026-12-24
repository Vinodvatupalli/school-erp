import React, { createContext, useContext, useEffect, useState } from 'react';
import { Box, CircularProgress, Typography, Button, Stack } from '@mui/material';
import { keycloak } from './keycloak';
import { setDemoMode } from '../api/client';

export type AppRole =
  | 'PLATFORM_ADMIN'
  | 'SCHOOL_ADMIN'
  | 'PRINCIPAL'
  | 'TEACHER'
  | 'STUDENT'
  | 'PARENT'
  | 'ACCOUNTANT'
  | 'DRIVER'
  | 'LIBRARIAN'
  | 'HR';

interface AuthState {
  authenticated: boolean;
  username: string;
  roles: AppRole[];
  demo: boolean;
  hasAnyRole: (...roles: AppRole[]) => boolean;
  logout: () => void;
}

const AuthContext = createContext<AuthState>({
  authenticated: false,
  username: '',
  roles: [],
  demo: false,
  hasAnyRole: () => false,
  logout: () => {},
});

export const useAuth = () => useContext(AuthContext);

const ALL_DEMO_ROLES: AppRole[] = [
  'PLATFORM_ADMIN',
  'SCHOOL_ADMIN',
  'PRINCIPAL',
  'TEACHER',
  'ACCOUNTANT',
  'DRIVER',
  'LIBRARIAN',
  'HR',
];

let keycloakInitPromise: Promise<boolean> | null = null;

function initKeycloakOnce(): Promise<boolean> {
  if (!keycloakInitPromise) {
    keycloakInitPromise = keycloak.init({
      onLoad: 'login-required',
      pkceMethod: 'S256',
      checkLoginIframe: false,
    });
  }
  return keycloakInitPromise;
}

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [ready, setReady] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [roles, setRoles] = useState<AppRole[]>([]);
  const [username, setUsername] = useState('');
  const [demo, setDemo] = useState(false);

  const enterDemo = () => {
    setDemoMode(true);
    setDemo(true);
    setRoles(ALL_DEMO_ROLES);
    setUsername('admin@demo.edu (Demo)');
    setError(null);
    setReady(true);
  };

  useEffect(() => {
    if (import.meta.env.VITE_DEMO_MODE === 'true') {
      enterDemo();
      return;
    }
    initKeycloakOnce()
      .then((auth) => {
        if (auth && keycloak.tokenParsed) {
          const realmRoles = (keycloak.tokenParsed.realm_access?.roles ?? []) as AppRole[];
          setRoles(realmRoles);
          setUsername(String(keycloak.tokenParsed.preferred_username ?? 'User'));
        }
        setReady(true);
      })
      .catch((err) => {
        const msg = err instanceof Error ? err.message : 'Unable to reach Keycloak at ' + (import.meta.env.VITE_KEYCLOAK_URL || 'http://localhost:8180');
        setError(msg);
        setReady(true);
      });
  }, []);

  if (!ready) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="100vh">
        <CircularProgress />
      </Box>
    );
  }

  if (error && !demo) {
    return (
      <Box display="flex" flexDirection="column" justifyContent="center" alignItems="center" minHeight="100vh" gap={2} p={3}>
        <Typography variant="h6">Authentication Unavailable</Typography>
        <Typography color="text.secondary">{error}</Typography>
        <Stack direction="row" spacing={2}>
          <Button variant="contained" onClick={enterDemo}>
            Continue in Demo Mode
          </Button>
          <Button variant="outlined" onClick={() => window.location.reload()}>
            Retry Keycloak
          </Button>
        </Stack>
      </Box>
    );
  }

  const hasAnyRole = (...required: AppRole[]) => required.some((r) => roles.includes(r));

  return (
    <AuthContext.Provider
      value={{
        authenticated: demo || Boolean(keycloak.authenticated),
        username,
        roles,
        demo,
        hasAnyRole,
        logout: () => {
          if (demo) {
            setDemoMode(false);
            setDemo(false);
            window.location.reload();
          } else {
            keycloak.logout();
          }
        },
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};
