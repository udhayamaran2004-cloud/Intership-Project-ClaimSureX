import React from 'react';
import { useHistory, useLocation } from 'react-router-dom';
import { LogOut, LayoutDashboard } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { NAV_ITEMS } from '../config/roles';

const roleColors: Record<string, string> = {
  ADMIN: '#ef4444', MANAGER: '#f97316', ADJUSTER: '#3b82f6',
  INVESTIGATOR: '#8b5cf6', AGENT: '#10b981', CUSTOMER: '#22c55e',
};

const Navbar: React.FC = () => {
  const { isAuthenticated, username, role, doLogout } = useAuth();
  const history = useHistory();
  const location = useLocation();

  const handleLogout = () => {
    doLogout();
    history.push('/login');
  };

  const currentNav = NAV_ITEMS.find((item) =>
    item.to === '/' ? location.pathname === '/' : location.pathname.startsWith(item.to)
  );
  const pageTitle = currentNav?.label || 'Dashboard';
  const PageIcon = currentNav?.icon || LayoutDashboard;

  const initials = username ? username.slice(0, 2).toUpperCase() : '??';
  const avatarColor = role ? (roleColors[role] || '#64748b') : '#64748b';

  if (!isAuthenticated) return null;

  return (
    <header className="topbar">
      <div>
        <div className="topbar-title">
          <span className="topbar-page-icon"><PageIcon size={18} strokeWidth={2} /></span>
          {pageTitle}
        </div>
        <div className="topbar-breadcrumb">ClaimSureX / {pageTitle}</div>
      </div>

      <div className="topbar-right">
        <div className="topbar-user-info">
          <span className="topbar-username">{username}</span>
          <span className="topbar-role-text">{role}</span>
        </div>

        <div
          className="topbar-avatar"
          style={{ background: avatarColor }}
          title={username || ''}
        >
          {initials}
        </div>

        <button className="topbar-logout-btn" onClick={handleLogout}>
          <LogOut size={14} /> Logout
        </button>
      </div>
    </header>
  );
};

export default Navbar;
