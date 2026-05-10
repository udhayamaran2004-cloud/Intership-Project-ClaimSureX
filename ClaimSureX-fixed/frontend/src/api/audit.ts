import api from './axiosConfig';
import { AuditLogPage } from '../types';

// New gateway exposes /api/audit/* (ROLE_ADMIN only).
// Spring Data returns a Page<AuditLog> shape: { content, totalElements, totalPages, size, number }.

export const getAuditLogs = (page = 0, size = 50): Promise<AuditLogPage> =>
  api.get(`/api/audit/logs?page=${page}&size=${size}`).then((r) => r.data);

export const getAuditLogsByUser = (username: string, page = 0, size = 50): Promise<AuditLogPage> =>
  api.get(`/api/audit/logs/user/${encodeURIComponent(username)}?page=${page}&size=${size}`).then((r) => r.data);

export const getAuditLogsByAction = (action: string, page = 0, size = 50): Promise<AuditLogPage> =>
  api.get(`/api/audit/logs/action/${encodeURIComponent(action)}?page=${page}&size=${size}`).then((r) => r.data);

export const getAuditLogsByDateRange = (
  fromIso: string,
  toIso: string,
  page = 0,
  size = 50
): Promise<AuditLogPage> =>
  api
    .get(
      `/api/audit/logs/range?from=${encodeURIComponent(fromIso)}&to=${encodeURIComponent(toIso)}&page=${page}&size=${size}`
    )
    .then((r) => r.data);
