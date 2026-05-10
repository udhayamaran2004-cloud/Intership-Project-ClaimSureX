import api from './axiosConfig';
import { AuthRequest, AuthResponse, RegisterRequest } from '../types';

// New gateway uses /api/auth/* (was /auth/*)
export const login = (data: AuthRequest): Promise<AuthResponse> =>
  api.post('/api/auth/login', data).then((r) => r.data);

export const register = (data: RegisterRequest): Promise<AuthResponse> =>
  api.post('/api/auth/register', data).then((r) => r.data);

// Logout / refresh / change-password / user-management endpoints are not part of
// the new gateway. They are stubbed here so existing pages continue to compile.
// Logout is now a pure client-side action: just clear localStorage.
export const logout = async (_token: string) => {
  return Promise.resolve({ message: 'logged out (client-side only)' });
};

export const refreshToken = async (_token: string) => {
  return Promise.reject(new Error('Refresh not supported by current gateway'));
};

export const getUsers = async () => {
  // No /api/auth/users endpoint on the new gateway. Return empty list so the
  // Users page renders without crashing; admin user management can be re-added
  // later if the gateway grows that endpoint.
  return [] as Array<{ username: string; roles: string }>;
};

export const deleteUser = async (_username: string) => {
  return Promise.reject(new Error('User deletion not supported by current gateway'));
};
