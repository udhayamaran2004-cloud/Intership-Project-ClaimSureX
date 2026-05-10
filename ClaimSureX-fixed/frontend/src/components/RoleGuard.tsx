import React from 'react';
import { Route, Redirect, RouteProps } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { UserRole, canAccess } from '../config/roles';

interface RoleGuardProps extends RouteProps {
  allowedRoles: UserRole[];
  children: React.ReactNode;
}

const AccessDenied: React.FC = () => (
  <div className="d-flex flex-column align-items-center justify-content-center" style={{ minHeight: '60vh' }}>
    <div style={{ fontSize: '4rem' }}>🚫</div>
    <h3 className="mt-3 font-weight-bold text-danger">Access Denied</h3>
    <p className="text-muted">You don't have permission to view this page.</p>
    <a href="/" className="btn btn-primary mt-2">← Back to Dashboard</a>
  </div>
);

const RoleGuard: React.FC<RoleGuardProps> = ({ children, allowedRoles, ...rest }) => {
  const { isAuthenticated, role } = useAuth();

  return (
    <Route
      {...rest}
      render={({ location }) => {
        if (!isAuthenticated) {
          return <Redirect to={{ pathname: '/login', state: { from: location } }} />;
        }
        if (!canAccess(role, allowedRoles)) {
          return <AccessDenied />;
        }
        return children;
      }}
    />
  );
};

export default RoleGuard;
