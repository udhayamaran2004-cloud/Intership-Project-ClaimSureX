import React, { useEffect, useMemo, useState } from 'react';
import { Activity, User, Users, Shield, AlertTriangle, RefreshCw } from 'lucide-react';
import {
  getAuditLogs,
  getAuditLogsByAction,
  getAuditLogsByUser,
} from '../api/audit';
import { AuditLog } from '../types';

/**
 * Admin-only page.
 *
 * The new API gateway intentionally removed the /auth/users CRUD endpoints
 * (they relied on a forgeable X-User-Role header). What it exposes instead is
 * /api/audit/logs - a richer, JWT-authenticated audit trail of every login,
 * registration, and API call. This page surfaces that.
 *
 * Layout:
 *   1. KPI strip      - total events, distinct users, logins today, registrations
 *   2. Registered Users - derived from action='REGISTER' audit entries
 *   3. Audit Log Table - filterable by action and username
 */

const ACTION_FILTERS = ['ALL', 'LOGIN_SUCCESS', 'LOGIN_FAILED', 'REGISTER', 'API_ACCESS', 'SYSTEM_INIT'] as const;
type ActionFilter = typeof ACTION_FILTERS[number];

const actionBadge: Record<string, string> = {
  LOGIN_SUCCESS: 'badge-completed',
  LOGIN_FAILED:  'badge-denied',
  REGISTER:      'badge-active',
  API_ACCESS:    'badge-open',
  SYSTEM_INIT:   'badge-partial',
};

const roleBadge: Record<string, string> = {
  ADMIN:        'badge-denied',
  MANAGER:      'badge-partial',
  ADJUSTER:     'badge-open',
  INVESTIGATOR: 'badge-filed',
  AGENT:        'badge-active',
  CUSTOMER:     'badge-completed',
};

const UsersPage: React.FC = () => {
  const [logs, setLogs] = useState<AuditLog[]>([]);
  const [registrations, setRegistrations] = useState<AuditLog[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [actionFilter, setActionFilter] = useState<ActionFilter>('ALL');
  const [usernameFilter, setUsernameFilter] = useState('');
  const [searchTerm, setSearchTerm] = useState('');
  const [totalCount, setTotalCount] = useState(0);

  const loadData = async () => {
    setLoading(true);
    setError('');
    try {
      // Run main fetch + registrations in parallel
      const [main, regs] = await Promise.all([
        actionFilter !== 'ALL'
          ? getAuditLogsByAction(actionFilter, 0, 100)
          : usernameFilter.trim()
          ? getAuditLogsByUser(usernameFilter.trim(), 0, 100)
          : getAuditLogs(0, 100),
        getAuditLogsByAction('REGISTER', 0, 50),
      ]);
      setLogs(main.content || []);
      setTotalCount(main.totalElements || 0);
      setRegistrations(regs.content || []);
    } catch (err: any) {
      const status = err?.response?.status;
      if (status === 403) {
        setError('Access denied. Audit logs are restricted to ROLE_ADMIN.');
      } else if (status === 401) {
        setError('Not authenticated. Please login as admin.');
      } else {
        setError(err?.response?.data?.message || 'Failed to load audit logs.');
      }
      setLogs([]);
      setRegistrations([]);
    }
    setLoading(false);
  };

  // Initial load
  useEffect(() => {
    loadData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // Re-fetch when filter changes
  useEffect(() => {
    loadData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [actionFilter]);

  // Derive uniqueness stats
  const stats = useMemo(() => {
    const uniqueUsers = new Set(logs.map((l) => l.username).filter(Boolean));
    const today = new Date().toISOString().slice(0, 10);
    const loginsToday = logs.filter(
      (l) => l.action === 'LOGIN_SUCCESS' && (l.timestamp || '').startsWith(today)
    ).length;
    const failedLogins = logs.filter((l) => l.action === 'LOGIN_FAILED').length;
    return {
      total: totalCount,
      uniqueUsers: uniqueUsers.size,
      loginsToday,
      failedLogins,
      registrations: registrations.length,
    };
  }, [logs, registrations, totalCount]);

  // Build a unique-by-username list of registered users from REGISTER audits
  const usersFromAudit = useMemo(() => {
    const seen = new Map<string, { username: string; firstSeen: string; metadata?: string | null }>();
    registrations.forEach((r) => {
      if (r.username && !seen.has(r.username)) {
        seen.set(r.username, {
          username: r.username,
          firstSeen: r.timestamp,
          metadata: r.metadata,
        });
      }
    });
    return Array.from(seen.values()).sort((a, b) => b.firstSeen.localeCompare(a.firstSeen));
  }, [registrations]);

  const visibleLogs = useMemo(() => {
    if (!searchTerm.trim()) return logs;
    const t = searchTerm.toLowerCase();
    return logs.filter(
      (l) =>
        (l.username || '').toLowerCase().includes(t) ||
        (l.action || '').toLowerCase().includes(t) ||
        (l.resource || '').toLowerCase().includes(t)
    );
  }, [logs, searchTerm]);

  const formatTime = (iso: string) =>
    iso ? new Date(iso).toLocaleString() : '—';

  const extractRoleFromMetadata = (meta?: string | null): string => {
    if (!meta) return '';
    try {
      const obj = JSON.parse(meta);
      const role = obj.role || obj.roles || '';
      return String(role).replace(/^ROLE_/, '');
    } catch {
      return '';
    }
  };

  return (
    <div className="fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-header-title">Audit &amp; Users</h1>
          <p className="page-header-sub">Gateway audit log and registered users (live data)</p>
        </div>
        <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
          <span className="csx-badge badge-denied" style={{ padding: '6px 14px', fontSize: '0.8rem' }}>
            🔐 ADMIN ONLY
          </span>
          <button className="btn-csx btn-csx-outline btn-csx-sm" onClick={loadData} disabled={loading}>
            <RefreshCw size={14} style={{ marginRight: 4 }} /> Refresh
          </button>
        </div>
      </div>

      {error && <div className="csx-alert csx-alert-danger" style={{ marginBottom: 16 }}>{error}</div>}

      {/* KPI strip */}
      <div className="kpi-grid" style={{ marginBottom: 20 }}>
        <div className="kpi-card" style={{ color: '#1e40af' }}>
          <div className="kpi-icon-wrap" style={{ background: '#dbeafe', color: '#1e40af' }}>
            <Activity size={20} strokeWidth={2} />
          </div>
          <div className="kpi-value">{stats.total}</div>
          <div className="kpi-label">Total Audit Events</div>
        </div>
        <div className="kpi-card" style={{ color: '#065f46' }}>
          <div className="kpi-icon-wrap" style={{ background: '#d1fae5', color: '#065f46' }}>
            <Users size={20} strokeWidth={2} />
          </div>
          <div className="kpi-value">{stats.uniqueUsers}</div>
          <div className="kpi-label">Distinct Users</div>
        </div>
        <div className="kpi-card" style={{ color: '#5b21b6' }}>
          <div className="kpi-icon-wrap" style={{ background: '#ede9fe', color: '#5b21b6' }}>
            <Shield size={20} strokeWidth={2} />
          </div>
          <div className="kpi-value">{stats.loginsToday}</div>
          <div className="kpi-label">Logins Today</div>
        </div>
        <div className="kpi-card" style={{ color: '#9a3412' }}>
          <div className="kpi-icon-wrap" style={{ background: '#ffedd5', color: '#9a3412' }}>
            <User size={20} strokeWidth={2} />
          </div>
          <div className="kpi-value">{stats.registrations}</div>
          <div className="kpi-label">Registrations</div>
        </div>
        <div className="kpi-card" style={{ color: '#991b1b' }}>
          <div className="kpi-icon-wrap" style={{ background: '#fee2e2', color: '#991b1b' }}>
            <AlertTriangle size={20} strokeWidth={2} />
          </div>
          <div className="kpi-value">{stats.failedLogins}</div>
          <div className="kpi-label">Failed Logins</div>
        </div>
      </div>

      {/* Registered users (derived from REGISTER actions) */}
      <div className="csx-card" style={{ marginBottom: 24 }}>
        <div className="csx-card-header">
          <span className="csx-card-header-title">Registered Users</span>
          <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
            {usersFromAudit.length} user{usersFromAudit.length !== 1 ? 's' : ''}
          </span>
        </div>
        <div className="csx-table-wrap">
          {loading ? (
            <div style={{ padding: '32px 0', textAlign: 'center' }}>
              <div className="spinner-border text-primary" />
            </div>
          ) : usersFromAudit.length === 0 ? (
            <div className="empty-state">
              <div className="empty-state-icon" style={{ fontSize: '2rem' }}>—</div>
              <div className="empty-state-title">No registration audits yet</div>
              <div className="empty-state-sub">
                Users seeded directly in data.sql do not generate REGISTER audit entries.
                New registrations through /api/auth/register will appear here.
              </div>
            </div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Username</th>
                  <th>Role</th>
                  <th>Registered At</th>
                </tr>
              </thead>
              <tbody>
                {usersFromAudit.map((u, idx) => {
                  const role = extractRoleFromMetadata(u.metadata);
                  const badge = roleBadge[role] || 'badge-inactive';
                  return (
                    <tr key={u.username}>
                      <td style={{ color: 'var(--text-muted)', fontSize: '0.82rem' }}>{idx + 1}</td>
                      <td><strong>👤 {u.username}</strong></td>
                      <td>{role ? <span className={`csx-badge ${badge}`}>{role}</span> : <span style={{ color: 'var(--text-muted)' }}>—</span>}</td>
                      <td style={{ fontSize: '0.82rem', color: 'var(--text-secondary)' }}>{formatTime(u.firstSeen)}</td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          )}
        </div>
      </div>

      {/* Filter toolbar */}
      <div className="csx-toolbar" style={{ marginBottom: 12 }}>
        <div className="csx-search">
          <span className="csx-search-icon">🔍</span>
          <input
            placeholder="Search by username, action, or resource..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
        </div>
        <select
          className="csx-input"
          style={{ maxWidth: 180 }}
          value={actionFilter}
          onChange={(e) => setActionFilter(e.target.value as ActionFilter)}
        >
          {ACTION_FILTERS.map((a) => (
            <option key={a} value={a}>{a === 'ALL' ? 'All Actions' : a}</option>
          ))}
        </select>
        <input
          className="csx-input"
          style={{ maxWidth: 200 }}
          placeholder="Filter by username..."
          value={usernameFilter}
          onChange={(e) => setUsernameFilter(e.target.value)}
          onKeyPress={(e) => e.key === 'Enter' && loadData()}
        />
        <button className="btn-csx btn-csx-outline btn-csx-sm" onClick={loadData}>
          Apply
        </button>
      </div>

      {/* Audit log table */}
      <div className="csx-card">
        <div className="csx-card-header">
          <span className="csx-card-header-title">Audit Log</span>
          <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
            {visibleLogs.length} of {logs.length} loaded · {stats.total} total in DB
          </span>
        </div>
        <div className="csx-table-wrap">
          {loading ? (
            <div style={{ padding: '48px 0', textAlign: 'center' }}>
              <div className="spinner-border text-primary" />
            </div>
          ) : visibleLogs.length === 0 ? (
            <div className="empty-state">
              <div className="empty-state-icon" style={{ fontSize: '2rem' }}>—</div>
              <div className="empty-state-title">No audit events match the current filters</div>
              <div className="empty-state-sub">Try clearing filters or refresh.</div>
            </div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Timestamp</th>
                  <th>User</th>
                  <th>Action</th>
                  <th>Resource</th>
                  <th>Metadata</th>
                </tr>
              </thead>
              <tbody>
                {visibleLogs.map((l) => (
                  <tr key={l.auditId}>
                    <td style={{ color: 'var(--text-muted)', fontSize: '0.82rem' }}>{l.auditId}</td>
                    <td style={{ fontSize: '0.82rem', color: 'var(--text-secondary)' }}>{formatTime(l.timestamp)}</td>
                    <td><strong>{l.username || <span style={{ color: 'var(--text-muted)' }}>anon</span>}</strong></td>
                    <td>
                      <span className={`csx-badge ${actionBadge[l.action] || 'badge-inactive'}`}>{l.action}</span>
                    </td>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.78rem', color: 'var(--text-secondary)' }}>{l.resource}</td>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.72rem', color: 'var(--text-muted)', maxWidth: 240, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }} title={l.metadata || ''}>
                      {l.metadata || '—'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  );
};

export default UsersPage;
