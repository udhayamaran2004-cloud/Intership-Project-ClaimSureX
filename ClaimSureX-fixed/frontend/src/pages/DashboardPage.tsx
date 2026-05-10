import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Shield, ClipboardList, Search, ShieldAlert, Scale, Banknote,
  Bell, Users, FilePlus, CheckSquare, Eye, ShieldCheck,
  BarChart2, CreditCard, RefreshCw, Zap, Lock, ArrowRight,
  Inbox, LucideIcon,
} from 'lucide-react';
import { getAllClaims, getClaimsByUser } from '../api/claims';
import { getPoliciesByCustomer } from '../api/policies';
import { getNetworkSummary } from '../api/analytics';
import { useAuth } from '../context/AuthContext';
import { canAccess, UserRole } from '../config/roles';

const ROLE_MATRIX = [
  { module: 'Policies',      desc: 'Insurance policy management',     ADMIN: 'Full CRUD', MANAGER: 'Full CRUD', AGENT: 'Full CRUD', ADJUSTER: '—',         INVESTIGATOR: '—',         CUSTOMER: 'View own' },
  { module: 'Claims (FNOL)', desc: 'First notice of loss intake',      ADMIN: 'Full CRUD', MANAGER: 'Full CRUD', AGENT: 'Full CRUD', ADJUSTER: 'Full CRUD', INVESTIGATOR: '—',         CUSTOMER: 'File & view' },
  { module: 'Assessments',   desc: 'Damage & loss assessment',         ADMIN: 'Full CRUD', MANAGER: 'Full CRUD', AGENT: '—',         ADJUSTER: 'Full CRUD', INVESTIGATOR: 'Full CRUD', CUSTOMER: '—' },
  { module: 'Fraud Checks',  desc: 'Fraud detection & investigation',  ADMIN: 'Full CRUD', MANAGER: 'Full CRUD', AGENT: '—',         ADJUSTER: '—',         INVESTIGATOR: 'Full CRUD', CUSTOMER: '—' },
  { module: 'Adjudications', desc: 'Claim decision & ruling',          ADMIN: 'Full CRUD', MANAGER: 'Full CRUD', AGENT: '—',         ADJUSTER: 'Full CRUD', INVESTIGATOR: '—',         CUSTOMER: '—' },
  { module: 'Settlements',   desc: 'Payment & settlement processing',  ADMIN: 'Full CRUD', MANAGER: 'Full CRUD', AGENT: '—',         ADJUSTER: 'Full CRUD', INVESTIGATOR: '—',         CUSTOMER: '—' },
  { module: 'Notifications', desc: 'System alerts & messages',         ADMIN: 'View all',  MANAGER: 'View all',  AGENT: 'View own',  ADJUSTER: 'View own',  INVESTIGATOR: 'View own',  CUSTOMER: 'View own' },
  { module: 'Users',         desc: 'User account management',          ADMIN: 'Full CRUD', MANAGER: '—',         AGENT: '—',         ADJUSTER: '—',         INVESTIGATOR: '—',         CUSTOMER: '—' },
];

const ROLES_LIST = ['ADMIN', 'MANAGER', 'AGENT', 'ADJUSTER', 'INVESTIGATOR', 'CUSTOMER'];

const roleChipStyle: Record<string, { bg: string; color: string }> = {
  ADMIN:       { bg: '#fee2e2', color: '#991b1b' },
  MANAGER:     { bg: '#ffedd5', color: '#9a3412' },
  AGENT:       { bg: '#d1fae5', color: '#065f46' },
  ADJUSTER:    { bg: '#dbeafe', color: '#1e40af' },
  INVESTIGATOR:{ bg: '#ede9fe', color: '#5b21b6' },
  CUSTOMER:    { bg: '#f0fdf4', color: '#166534' },
};

interface StatCard {
  title: string; count: number | string; icon: LucideIcon;
  color: string; bg: string; link: string; roles: UserRole[];
}

const QUICK_ACTIONS: Record<string, { icon: LucideIcon; label: string; desc: string; to: string; color: string }[]> = {
  CUSTOMER: [
    { icon: FilePlus,    label: 'File a Claim',     desc: 'Report a new loss or incident',     to: '/claims/new',    color: '#8b5cf6' },
    { icon: ClipboardList, label: 'My Claims',      desc: 'Track your submitted claims',        to: '/claims',        color: '#3b82f6' },
    { icon: Shield,      label: 'My Policies',      desc: 'View your active insurance policies',to: '/policies',      color: '#10b981' },
    { icon: Bell,        label: 'Notifications',    desc: 'View alerts & claim updates',        to: '/notifications', color: '#f59e0b' },
  ],
  AGENT: [
    { icon: Shield,      label: 'Manage Policies',  desc: 'Create & update customer policies',  to: '/policies',      color: '#10b981' },
    { icon: FilePlus,    label: 'File a Claim',     desc: 'Submit FNOL on behalf of customer',  to: '/claims/new',    color: '#8b5cf6' },
    { icon: ClipboardList, label: 'All Claims',     desc: 'View and manage filed claims',        to: '/claims',        color: '#3b82f6' },
    { icon: Bell,        label: 'Notifications',    desc: 'Stay up to date with alerts',         to: '/notifications', color: '#f59e0b' },
  ],
  ADJUSTER: [
    { icon: CheckSquare, label: 'My Tasks',         desc: 'View assigned adjuster tasks',        to: '/adjuster-tasks',color: '#3b82f6' },
    { icon: Search,      label: 'Assessments',      desc: 'Record damage & loss assessments',    to: '/assessments',   color: '#06b6d4' },
    { icon: Scale,       label: 'Adjudications',    desc: 'Issue rulings on claims',             to: '/adjudications', color: '#f59e0b' },
    { icon: Banknote,    label: 'Settlements',      desc: 'Process approved settlements',        to: '/settlements',   color: '#10b981' },
    { icon: ClipboardList, label: 'Claims',         desc: 'Review all active claims',            to: '/claims',        color: '#8b5cf6' },
  ],
  INVESTIGATOR: [
    { icon: Eye,         label: 'Investigations',   desc: 'Manage open investigations',          to: '/investigations',color: '#8b5cf6' },
    { icon: ShieldAlert, label: 'Fraud Checks',     desc: 'Run & review fraud detection',        to: '/fraud-checks',  color: '#ef4444' },
    { icon: ShieldCheck, label: 'Compliance',       desc: 'KYC / AML compliance records',        to: '/compliance',    color: '#06b6d4' },
    { icon: Search,      label: 'Assessments',      desc: 'Support assessment reviews',          to: '/assessments',   color: '#10b981' },
  ],
  MANAGER: [
    { icon: BarChart2,   label: 'Analytics',        desc: 'Business performance overview',       to: '/analytics',     color: '#3b82f6' },
    { icon: CreditCard,  label: 'Payments',         desc: 'Oversee all payment processing',      to: '/payments',      color: '#10b981' },
    { icon: RefreshCw,   label: 'Recoveries',       desc: 'Track subrogation & salvage',         to: '/recoveries',    color: '#f59e0b' },
    { icon: ShieldCheck, label: 'Compliance',       desc: 'Regulatory compliance oversight',     to: '/compliance',    color: '#06b6d4' },
  ],
  ADMIN: [
    { icon: Users,       label: 'User Management',  desc: 'Manage all user accounts & roles',   to: '/users',         color: '#ef4444' },
    { icon: BarChart2,   label: 'Analytics',        desc: 'System-wide performance metrics',    to: '/analytics',     color: '#3b82f6' },
    { icon: ShieldCheck, label: 'Compliance',       desc: 'Full regulatory oversight',          to: '/compliance',    color: '#06b6d4' },
    { icon: CreditCard,  label: 'Payments',         desc: 'All payment transactions',           to: '/payments',      color: '#10b981' },
  ],
};

const workflowSteps = {
  INVESTIGATOR: [
    { icon: ClipboardList, label: 'Claim Received',     color: '#3b82f6', desc: 'Flagged for investigation' },
    { icon: ShieldAlert,   label: 'Fraud Assessment',   color: '#ef4444', desc: 'Initial fraud check' },
    { icon: Eye,           label: 'Investigation Open', color: '#8b5cf6', desc: 'Assigned to investigator' },
    { icon: Search,        label: 'Findings Recorded',  color: '#06b6d4', desc: 'Risk scored & documented' },
    { icon: ShieldCheck,   label: 'Compliance Check',   color: '#f59e0b', desc: 'KYC / AML verification' },
    { icon: CheckSquare,   label: 'Report Submitted',   color: '#10b981', desc: 'Handed to adjuster' },
  ],
  DEFAULT: [
    { icon: Shield,        label: 'Policy Created',     color: '#3b82f6', desc: 'Agent / Manager' },
    { icon: ClipboardList, label: 'FNOL Filed',         color: '#8b5cf6', desc: 'Customer / Agent' },
    { icon: ShieldAlert,   label: 'Fraud Detection',    color: '#ef4444', desc: 'Investigator' },
    { icon: Search,        label: 'Assessment',         color: '#06b6d4', desc: 'Adjuster / Investigator' },
    { icon: Scale,         label: 'Adjudication',       color: '#f59e0b', desc: 'Adjuster / Manager' },
    { icon: Banknote,      label: 'Settlement',         color: '#10b981', desc: 'Adjuster / Manager' },
  ],
};

const DashboardPage: React.FC = () => {
  const { username, role, userId } = useAuth();
  const [stats, setStats] = useState({ policies: 0, claims: 0, assessments: 0, fraudChecks: 0, adjudications: 0, settlements: 0 });
  const [loading, setLoading] = useState(true);
  const [recentClaims, setRecentClaims] = useState<any[]>([]);

  const isCustomer    = role === 'CUSTOMER';
  const isInvestigator= role === 'INVESTIGATOR';
  const isManagerPlus = role === 'MANAGER' || role === 'ADMIN';

  useEffect(() => {
    const fetchAll = async () => {
      try {
        if (isCustomer) {
          const [policies, claims] = await Promise.allSettled([
            userId ? getPoliciesByCustomer(userId) : Promise.resolve([]),
            userId ? getClaimsByUser(userId) : Promise.resolve([]),
          ]);
          setStats(s => ({
            ...s,
            policies: policies.status === 'fulfilled' ? policies.value.length : 0,
            claims:   claims.status   === 'fulfilled' ? claims.value.length   : 0,
          }));
          if (claims.status === 'fulfilled') setRecentClaims(claims.value.slice(0, 5));
        } else {
          const [summary, claims] = await Promise.allSettled([
            getNetworkSummary(),
            getAllClaims(),
          ]);
          if (summary.status === 'fulfilled') {
            const s = summary.value;
            setStats({
              policies:      s.totalPolicies      ?? 0,
              claims:        s.totalClaims        ?? 0,
              assessments:   s.totalAssessments   ?? 0,
              fraudChecks:   s.totalFraudChecks   ?? 0,
              adjudications: s.totalAdjudications ?? 0,
              settlements:   s.totalSettlements   ?? 0,
            });
          }
          if (claims.status === 'fulfilled') setRecentClaims(claims.value.slice(0, 5));
        }
      } catch {}
      setLoading(false);
    };
    fetchAll();
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const allStatCards: StatCard[] = [
    { title: 'Policies',      count: stats.policies,      icon: Shield,        color: '#3b82f6', bg: '#dbeafe', link: '/policies',      roles: ['ADMIN','MANAGER','AGENT','CUSTOMER'] as UserRole[] },
    { title: isCustomer ? 'My Claims' : 'Claims', count: stats.claims, icon: ClipboardList, color: '#8b5cf6', bg: '#ede9fe', link: '/claims', roles: ['ADMIN','MANAGER','AGENT','ADJUSTER','CUSTOMER'] as UserRole[] },
    { title: 'Assessments',   count: stats.assessments,   icon: Search,        color: '#06b6d4', bg: '#cffafe', link: '/assessments',   roles: ['ADMIN','MANAGER','ADJUSTER','INVESTIGATOR'] as UserRole[] },
    { title: 'Fraud Checks',  count: stats.fraudChecks,   icon: ShieldAlert,   color: '#ef4444', bg: '#fee2e2', link: '/fraud-checks',  roles: ['ADMIN','MANAGER','INVESTIGATOR'] as UserRole[] },
    { title: 'Adjudications', count: stats.adjudications, icon: Scale,         color: '#f59e0b', bg: '#fef3c7', link: '/adjudications', roles: ['ADMIN','MANAGER','ADJUSTER'] as UserRole[] },
    { title: 'Settlements',   count: stats.settlements,   icon: Banknote,      color: '#10b981', bg: '#d1fae5', link: '/settlements',   roles: ['ADMIN','MANAGER','ADJUSTER'] as UserRole[] },
  ].filter((c) => canAccess(role, c.roles));

  const statusClass = (s: string) => {
    const map: Record<string, string> = {
      active: 'active', pending: 'pending', expired: 'expired', cancelled: 'cancelled',
      approved: 'approved', denied: 'denied', filed: 'filed', under_review: 'under_review',
      open: 'open', flagged: 'flagged', cleared: 'cleared', settled: 'settled',
    };
    return `csx-badge badge-${map[(s || '').toLowerCase()] || 'inactive'}`;
  };

  const quickActions = QUICK_ACTIONS[role || ''] || [];
  const steps = isInvestigator ? workflowSteps.INVESTIGATOR : workflowSteps.DEFAULT;

  const roleTagline: Record<string, string> = {
    CUSTOMER:    'Track your claims, view your policies, and get real-time updates.',
    AGENT:       'Manage customer policies and file claims on their behalf.',
    ADJUSTER:    'Review assigned tasks, complete assessments, and issue adjudications.',
    INVESTIGATOR:'Run fraud checks, conduct investigations, and ensure compliance.',
    MANAGER:     'Oversee operations, monitor analytics, and approve settlements.',
    ADMIN:       'Full system access — manage users, data, and platform configuration.',
  };

  return (
    <div className="fade-in">
      {/* Welcome banner */}
      <div className="welcome-banner" style={{ marginBottom: 24 }}>
        <div style={{ position: 'relative', zIndex: 1, display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: 12 }}>
          <div>
            <p style={{ margin: '0 0 4px', fontSize: '0.75rem', color: 'rgba(255,255,255,.45)', fontWeight: 600, letterSpacing: '.6px', textTransform: 'uppercase' }}>
              Welcome back
            </p>
            <h2 style={{ fontSize: '1.55rem', fontWeight: 800, margin: '0 0 6px', letterSpacing: '-.3px', color: '#fff' }}>
              {username}
            </h2>
            <p style={{ fontSize: '0.875rem', color: 'rgba(255,255,255,.6)', margin: 0 }}>
              {roleTagline[role || ''] || 'ClaimSureX Insurance Claims Management'}
            </p>
          </div>
          <div style={{
            background: 'rgba(255,255,255,.08)', borderRadius: 12, padding: '12px 20px',
            backdropFilter: 'blur(12px)', border: '1px solid rgba(255,255,255,.1)',
            textAlign: 'center',
          }}>
            <div style={{ fontSize: '0.65rem', color: 'rgba(255,255,255,.4)', textTransform: 'uppercase', letterSpacing: '.7px', marginBottom: 4 }}>Signed in as</div>
            <div style={{ fontSize: '1.2rem', fontWeight: 800, color: '#f59e0b', letterSpacing: '.3px' }}>{role}</div>
          </div>
        </div>
      </div>

      {/* KPI cards */}
      {loading ? (
        <div className="kpi-grid" style={{ marginBottom: 24 }}>
          {[1,2,3,4].map((i) => (
            <div key={i} style={{ background: '#fff', borderRadius: 14, padding: 20, border: '1px solid #e1e8f0' }}>
              <div className="skeleton" style={{ height: 44, width: 44, borderRadius: 11, marginBottom: 14 }} />
              <div className="skeleton" style={{ height: 30, width: '50%', marginBottom: 8 }} />
              <div className="skeleton" style={{ height: 11, width: '65%' }} />
            </div>
          ))}
        </div>
      ) : allStatCards.length > 0 ? (
        <div className="kpi-grid" style={{ marginBottom: 24 }}>
          {allStatCards.map((card) => {
            const Icon = card.icon;
            return (
              <Link key={card.title} to={card.link} className="kpi-card" style={{ color: card.color }}>
                <div className="kpi-icon-wrap" style={{ background: card.bg }}>
                  <Icon size={22} strokeWidth={2} />
                </div>
                <div className="kpi-value" style={{ color: card.color }}>{card.count}</div>
                <div className="kpi-label">{card.title}</div>
              </Link>
            );
          })}
        </div>
      ) : null}

      {/* Quick Actions */}
      {quickActions.length > 0 && (
        <div className="csx-card" style={{ marginBottom: 24 }}>
          <div className="csx-card-header">
            <span className="csx-card-header-title">
              <span className="csx-card-header-icon"><Zap size={15} /></span>
              Quick Actions
            </span>
          </div>
          <div className="csx-card-body">
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(200px, 1fr))', gap: 12 }}>
              {quickActions.map((a) => {
                const Icon = a.icon;
                return (
                  <Link key={a.to} to={a.to} style={{ textDecoration: 'none' }}>
                    <div style={{
                      border: `1.5px solid ${a.color}20`,
                      borderRadius: 12, padding: '16px 18px',
                      background: a.color + '08',
                      transition: 'all .18s',
                      cursor: 'pointer',
                    }}
                      onMouseEnter={e => {
                        (e.currentTarget as HTMLDivElement).style.background = a.color + '16';
                        (e.currentTarget as HTMLDivElement).style.borderColor = a.color + '45';
                      }}
                      onMouseLeave={e => {
                        (e.currentTarget as HTMLDivElement).style.background = a.color + '08';
                        (e.currentTarget as HTMLDivElement).style.borderColor = a.color + '20';
                      }}
                    >
                      <div style={{
                        width: 36, height: 36, borderRadius: 9,
                        background: a.color + '18', color: a.color,
                        display: 'flex', alignItems: 'center', justifyContent: 'center',
                        marginBottom: 10,
                      }}>
                        <Icon size={18} strokeWidth={2} />
                      </div>
                      <div style={{ fontWeight: 700, fontSize: '0.875rem', color: '#0f172a', marginBottom: 3 }}>{a.label}</div>
                      <div style={{ fontSize: '0.75rem', color: '#94a3b8', lineHeight: 1.4 }}>{a.desc}</div>
                    </div>
                  </Link>
                );
              })}
            </div>
          </div>
        </div>
      )}

      {/* Bottom section */}
      <div style={{ display: 'grid', gridTemplateColumns: canAccess(role, ['ADMIN','MANAGER','AGENT','ADJUSTER','CUSTOMER'] as UserRole[]) ? '3fr 2fr' : '1fr', gap: 20, marginBottom: 24 }}>

        {canAccess(role, ['ADMIN','MANAGER','AGENT','ADJUSTER','CUSTOMER'] as UserRole[]) && (
          <div className="csx-card">
            <div className="csx-card-header">
              <span className="csx-card-header-title">
                <span className="csx-card-header-icon"><ClipboardList size={15} /></span>
                {isCustomer ? 'My Recent Claims' : 'Recent Claims'}
              </span>
              <Link to="/claims" className="btn-csx btn-csx-outline btn-csx-sm">View All</Link>
            </div>
            <div className="csx-table-wrap">
              {recentClaims.length === 0 ? (
                <div className="empty-state">
                  <div className="empty-state-icon"><Inbox size={28} /></div>
                  <div className="empty-state-title">{isCustomer ? 'No claims filed yet' : 'No claims yet'}</div>
                  <div className="empty-state-sub">
                    {isCustomer ? 'Use "File a Claim" to report an incident.' : 'Claims will appear here once filed.'}
                  </div>
                </div>
              ) : (
                <table className="csx-table">
                  <thead>
                    <tr><th>Claim ID</th><th>Policy</th><th>Loss Type</th><th>Status</th><th>Date</th></tr>
                  </thead>
                  <tbody>
                    {recentClaims.map((c) => (
                      <tr key={c.claimId}>
                        <td>
                          <Link to={`/claims/${c.claimId}`} style={{ fontWeight: 700, color: '#3b82f6' }}>#{c.claimId}</Link>
                        </td>
                        <td style={{ color: '#64748b' }}>{c.policyId}</td>
                        <td>{c.lossType}</td>
                        <td><span className={statusClass(c.status)}>{c.status}</span></td>
                        <td style={{ color: '#94a3b8', fontSize: '0.8rem' }}>{c.lossDate || '—'}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>
          </div>
        )}

        {/* Workflow panel */}
        <div className="csx-card">
          <div className="csx-card-header">
            <span className="csx-card-header-title">
              <span className="csx-card-header-icon"><ArrowRight size={15} /></span>
              {isInvestigator ? 'Investigation Workflow' : 'Claim Lifecycle'}
            </span>
          </div>
          <div className="csx-card-body">
            <p style={{ fontSize: '0.8rem', color: '#64748b', marginBottom: 14 }}>
              {isInvestigator ? 'Steps in the investigation process.' : 'Every claim flows through these stages.'}
            </p>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
              {steps.map((step, i) => {
                const Icon = step.icon;
                return (
                  <div key={i} style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                    <div style={{
                      width: 34, height: 34, borderRadius: 9, flexShrink: 0,
                      background: step.color + '16',
                      display: 'flex', alignItems: 'center', justifyContent: 'center',
                      color: step.color,
                    }}>
                      <Icon size={16} strokeWidth={2} />
                    </div>
                    <div style={{ flex: 1 }}>
                      <div style={{ fontSize: '0.84rem', fontWeight: 700, color: '#0f172a' }}>{step.label}</div>
                      <div style={{ fontSize: '0.72rem', color: '#94a3b8' }}>{step.desc}</div>
                    </div>
                    <div style={{ width: 7, height: 7, borderRadius: '50%', background: step.color, flexShrink: 0, opacity: .6 }} />
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      </div>

      {/* Role Permissions Matrix — ADMIN & MANAGER only */}
      {isManagerPlus && (
        <div className="csx-card">
          <div className="csx-card-header">
            <span className="csx-card-header-title">
              <span className="csx-card-header-icon"><Lock size={15} /></span>
              Role Permissions Matrix
            </span>
            <span style={{ fontSize: '0.75rem', color: '#94a3b8' }}>What each role can do across all modules</span>
          </div>
          <div className="csx-table-wrap">
            <table className="csx-table">
              <thead>
                <tr>
                  <th>Module</th>
                  {ROLES_LIST.map((r) => {
                    const rs = roleChipStyle[r] || { bg: '#f1f5f9', color: '#475569' };
                    return (
                      <th key={r} style={{ textAlign: 'center' }}>
                        <span style={{
                          display: 'inline-block', padding: '3px 10px', borderRadius: 99,
                          fontSize: '0.67rem', fontWeight: 700, letterSpacing: '.4px',
                          background: rs.bg, color: rs.color,
                        }}>
                          {r}
                        </span>
                      </th>
                    );
                  })}
                </tr>
              </thead>
              <tbody>
                {ROLE_MATRIX.map((row) => (
                  <tr key={row.module}>
                    <td>
                      <div style={{ fontWeight: 600, color: '#0f172a', fontSize: '0.875rem' }}>{row.module}</div>
                      <div style={{ fontSize: '0.72rem', color: '#94a3b8', marginTop: 2 }}>{row.desc}</div>
                    </td>
                    {ROLES_LIST.map((r) => {
                      const val = (row as any)[r] as string;
                      const isDash = val === '—';
                      return (
                        <td key={r} style={{ textAlign: 'center' }}>
                          <span style={{ fontSize: '0.8rem', fontWeight: isDash ? 400 : 600, color: isDash ? '#cbd5e1' : '#0f172a' }}>
                            {val}
                          </span>
                        </td>
                      );
                    })}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
};

export default DashboardPage;
