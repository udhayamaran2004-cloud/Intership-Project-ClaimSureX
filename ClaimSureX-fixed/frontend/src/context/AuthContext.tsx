import React, { createContext, useContext, useState } from 'react';
import { login as apiLogin, logout as apiLogout } from '../api/auth';
import { AuthRequest } from '../types';

interface AuthContextType {
  isAuthenticated: boolean;
  username: string | null;
  role: string | null;
  userId: number | null;
  doLogin: (data: AuthRequest) => Promise<void>;
  doLogout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType>({} as AuthContextType);

// Decode a JWT payload without verifying the signature.
// Used only to read non-sensitive claims (userId, role) the gateway already vouched for.
function decodeJwt(token: string): Record<string, any> {
  try {
    const payload = token.split('.')[1];
    if (!payload) return {};
    // Base64URL → Base64
    const padded = payload.replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(padded));
  } catch {
    return {};
  }
}

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [isAuthenticated, setIsAuthenticated] = useState(!!localStorage.getItem('accessToken'));
  const [username, setUsername] = useState<string | null>(localStorage.getItem('username'));
  const [role, setRole] = useState<string | null>(localStorage.getItem('role'));
  const [userId, setUserId] = useState<number | null>(
    localStorage.getItem('userId') ? Number(localStorage.getItem('userId')) : null
  );

  const doLogin = async (data: AuthRequest) => {
    const res = await apiLogin(data);
    localStorage.setItem('accessToken', res.accessToken);
    localStorage.setItem('username', res.username);

    // Prefer values from the response body when present; fall back to JWT claims.
    const claims = decodeJwt(res.accessToken);

    // role on response body is "ROLE_ADMIN" — strip the prefix for UI checks.
    let userRole = (res.role || claims.role || 'ROLE_CUSTOMER') as string;
    userRole = String(userRole).replace(/^ROLE_/, '');

    // userId is carried in the JWT "userId" claim
    const numericUserId = Number(claims.userId ?? 0) || 0;

    localStorage.setItem('role', userRole);
    localStorage.setItem('userId', String(numericUserId));

    setIsAuthenticated(true);
    setUsername(res.username);
    setRole(userRole);
    setUserId(numericUserId);
  };

  const doLogout = async () => {
    const token = localStorage.getItem('accessToken');
    localStorage.clear();
    setIsAuthenticated(false);
    setUsername(null);
    setRole(null);
    setUserId(null);
    // New gateway has no logout endpoint - pure client-side clear.
    if (token) {
      apiLogout(token).catch(() => {});
    }
  };

  return (
    <AuthContext.Provider value={{ isAuthenticated, username, role, userId, doLogin, doLogout }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
