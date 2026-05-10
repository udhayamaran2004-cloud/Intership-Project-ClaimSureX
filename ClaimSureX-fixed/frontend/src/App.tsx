import React from 'react';
import { BrowserRouter as Router, Switch, Route, Redirect } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import PrivateRoute from './components/PrivateRoute';
import RoleGuard from './components/RoleGuard';
import Layout from './components/Layout';

import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import DashboardPage from './pages/DashboardPage';
import PoliciesPage from './pages/PoliciesPage';
import ClaimsPage from './pages/ClaimsPage';
import ClaimDetailPage from './pages/ClaimDetailPage';
import FileClaimPage from './pages/FileClaimPage';
import AssessmentsPage from './pages/AssessmentsPage';
import FraudChecksPage from './pages/FraudChecksPage';
import AdjudicationsPage from './pages/AdjudicationsPage';
import SettlementsPage from './pages/SettlementsPage';
import NotificationsPage from './pages/NotificationsPage';
import UsersPage from './pages/UsersPage';
import AdjusterTasksPage from './pages/AdjusterTasksPage';
import InvestigationsPage from './pages/InvestigationsPage';
import PaymentsPage from './pages/PaymentsPage';
import RecoveriesPage from './pages/RecoveriesPage';
import AnalyticsPage from './pages/AnalyticsPage';
import CompliancePage from './pages/CompliancePage';

import 'bootstrap/dist/css/bootstrap.min.css';
import './index.css';

const CLAIMS_ROLES = ['ADMIN', 'MANAGER', 'AGENT', 'ADJUSTER', 'CUSTOMER'] as const;
const ADJUSTER_ROLES = ['ADMIN', 'MANAGER', 'ADJUSTER'] as const;
const INVESTIGATOR_ROLES = ['ADMIN', 'MANAGER', 'INVESTIGATOR'] as const;
const ALL_ROLES = ['ADMIN', 'MANAGER', 'ADJUSTER', 'INVESTIGATOR', 'AGENT', 'CUSTOMER'] as const;

const App: React.FC = () => {
  return (
    <AuthProvider>
      <Router>
        <Switch>
          {/* Public routes */}
          <Route path="/login" component={LoginPage} />
          <Route path="/register" component={RegisterPage} />

          {/* Dashboard — all authenticated users */}
          <PrivateRoute path="/" exact>
            <Layout><DashboardPage /></Layout>
          </PrivateRoute>

          {/* Claims — detail & file BEFORE the list route */}
          <RoleGuard path="/claims/new" allowedRoles={['ADMIN', 'MANAGER', 'AGENT', 'CUSTOMER']}>
            <Layout><FileClaimPage /></Layout>
          </RoleGuard>

          <RoleGuard path="/claims/:id" allowedRoles={[...CLAIMS_ROLES, 'INVESTIGATOR']}>
            <Layout><ClaimDetailPage /></Layout>
          </RoleGuard>

          <RoleGuard path="/claims" allowedRoles={[...CLAIMS_ROLES, 'INVESTIGATOR']}>
            <Layout><ClaimsPage /></Layout>
          </RoleGuard>

          {/* Policies */}
          <RoleGuard path="/policies" allowedRoles={['ADMIN', 'MANAGER', 'AGENT', 'CUSTOMER']}>
            <Layout><PoliciesPage /></Layout>
          </RoleGuard>

          {/* Adjuster workflow */}
          <RoleGuard path="/assessments" allowedRoles={['ADMIN', 'MANAGER', 'ADJUSTER', 'INVESTIGATOR']}>
            <Layout><AssessmentsPage /></Layout>
          </RoleGuard>

          <RoleGuard path="/adjuster-tasks" allowedRoles={[...ADJUSTER_ROLES]}>
            <Layout><AdjusterTasksPage /></Layout>
          </RoleGuard>

          <RoleGuard path="/adjudications" allowedRoles={[...ADJUSTER_ROLES]}>
            <Layout><AdjudicationsPage /></Layout>
          </RoleGuard>

          <RoleGuard path="/settlements" allowedRoles={[...ADJUSTER_ROLES]}>
            <Layout><SettlementsPage /></Layout>
          </RoleGuard>

          {/* Investigator */}
          <RoleGuard path="/fraud-checks" allowedRoles={[...INVESTIGATOR_ROLES]}>
            <Layout><FraudChecksPage /></Layout>
          </RoleGuard>

          <RoleGuard path="/investigations" allowedRoles={[...INVESTIGATOR_ROLES]}>
            <Layout><InvestigationsPage /></Layout>
          </RoleGuard>

          {/* Manager / Admin */}
          <RoleGuard path="/payments" allowedRoles={['ADMIN', 'MANAGER']}>
            <Layout><PaymentsPage /></Layout>
          </RoleGuard>

          <RoleGuard path="/recoveries" allowedRoles={['ADMIN', 'MANAGER']}>
            <Layout><RecoveriesPage /></Layout>
          </RoleGuard>

          <RoleGuard path="/analytics" allowedRoles={['ADMIN', 'MANAGER']}>
            <Layout><AnalyticsPage /></Layout>
          </RoleGuard>

          <RoleGuard path="/compliance" allowedRoles={['ADMIN', 'MANAGER', 'INVESTIGATOR']}>
            <Layout><CompliancePage /></Layout>
          </RoleGuard>

          {/* Notifications — all roles */}
          <RoleGuard path="/notifications" allowedRoles={[...ALL_ROLES]}>
            <Layout><NotificationsPage /></Layout>
          </RoleGuard>

          {/* Admin only */}
          <RoleGuard path="/users" allowedRoles={['ADMIN']}>
            <Layout><UsersPage /></Layout>
          </RoleGuard>

          <Redirect to="/" />
        </Switch>
      </Router>
    </AuthProvider>
  );
};

export default App;
