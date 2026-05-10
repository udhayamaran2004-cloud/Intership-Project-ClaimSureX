import React from 'react';
import { NavLink, Link } from 'react-router-dom';
import { ShieldCheck } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { NAV_ITEMS, canAccess } from '../config/roles';

const roleStyle: Record<string, { bg: string; color: string }> = {
  ADMIN:       { bg: '#fee2e2', color: '#991b1b' },
  MANAGER:     { bg: '#ffedd5', color: '#9a3412' },
  ADJUSTER:    { bg: '#dbeafe', color: '#1e40af' },
  INVESTIGATOR:{ bg: '#ede9fe', color: '#5b21b6' },
  AGENT:       { bg: '#d1fae5', color: '#065f46' },
  CUSTOMER:    { bg: '#f0fdf4', color: '#166534' },
};

const Sidebar: React.FC = () => {
  const { role, username } = useAuth();
  const visibleItems = NAV_ITEMS.filter((item) => canAccess(role, item.roles));
  const rs = role ? (roleStyle[role] || { bg: '#f1f5f9', color: '#475569' }) : { bg: '#f1f5f9', color: '#475569' };
  const initials = username ? username.slice(0, 2).toUpperCase() : '??';

  return (
    <aside className="sidebar">
      {/* Brand */}
      <Link to="/" className="sidebar-brand">
        <div className="sidebar-brand-icon"><ShieldCheck size={20} strokeWidth={2.5} /></div>
        <div className="sidebar-brand-name">
          <span>Claim</span>SureX
        </div>
      </Link>

      {/* User mini-profile */}
      <div style={{
        margin: '14px 12px',
        padding: '12px 14px',
        background: 'rgba(255,255,255,.05)',
        borderRadius: 10,
        display: 'flex',
        alignItems: 'center',
        gap: 10,
      }}>
        <div style={{
          width: 36, height: 36, borderRadius: '50%',
          background: 'linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%)',
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          fontSize: '0.8rem', fontWeight: 700, color: '#fff', flexShrink: 0,
        }}>
          {initials}
        </div>
        <div style={{ overflow: 'hidden' }}>
          <div style={{
            fontSize: '0.82rem', fontWeight: 600, color: '#fff',
            whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis',
          }}>
            {username}
          </div>
          {role && (
            <div style={{
              display: 'inline-block', fontSize: '0.67rem', fontWeight: 700,
              padding: '1px 8px', borderRadius: 99,
              background: rs.bg, color: rs.color, marginTop: 2, letterSpacing: '.3px',
            }}>
              {role}
            </div>
          )}
        </div>
      </div>

      {/* Nav section label */}
      <div className="sidebar-section-label">Navigation</div>

      {/* Nav links */}
      <nav className="sidebar-nav">
        {visibleItems.map((item) => (
          <NavLink
            key={item.to}
            exact={item.to === '/'}
            to={item.to}
            className="sidebar-nav-item"
            activeClassName="active"
          >
            <span className="sidebar-nav-icon"><item.icon size={16} strokeWidth={2} /></span>
            {item.label}
          </NavLink>
        ))}
      </nav>

      {/* Footer */}
      <div className="sidebar-footer">
        <div className="sidebar-footer-version">ClaimSureX v2.0 · © 2026</div>
      </div>
    </aside>
  );
};

export default Sidebar;
