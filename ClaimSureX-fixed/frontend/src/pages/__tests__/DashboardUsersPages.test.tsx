/**
 * Tests for DashboardPage, UsersPage, and other pages.
 * All API calls are mocked so no real network calls are made.
 */
import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { AuthProvider } from '../../context/AuthContext';

jest.mock('../../api/claims', () => ({
  getAllClaims: jest.fn(),
  getClaimsByUser: jest.fn(),
}));

jest.mock('../../api/policies', () => ({
  getPoliciesByCustomer: jest.fn(),
}));

jest.mock('../../api/analytics', () => ({
  getNetworkSummary: jest.fn(),
}));

jest.mock('../../api/audit', () => ({
  getAuditLogs: jest.fn(),
  getAuditLogsByAction: jest.fn(),
  getAuditLogsByUser: jest.fn(),
}));

import { getAllClaims, getClaimsByUser } from '../../api/claims';
import { getPoliciesByCustomer } from '../../api/policies';
import { getNetworkSummary } from '../../api/analytics';
import { getAuditLogs } from '../../api/audit';

import DashboardPage from '../DashboardPage';
import UsersPage from '../UsersPage';

const mockGetAllClaims = getAllClaims as jest.Mock;
const mockGetClaimsByUser = getClaimsByUser as jest.Mock;
const mockGetPoliciesByCustomer = getPoliciesByCustomer as jest.Mock;
const mockGetNetworkSummary = getNetworkSummary as jest.Mock;
const mockGetAuditLogs = getAuditLogs as jest.Mock;

const renderWithProviders = (component: React.ReactElement) => {
  return render(
    <MemoryRouter>
      <AuthProvider>
        {component}
      </AuthProvider>
    </MemoryRouter>
  );
};

describe('DashboardPage', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    localStorage.setItem('role', 'ADMIN');
    localStorage.setItem('userId', '1');
    mockGetAllClaims.mockResolvedValue([]);
    mockGetPoliciesByCustomer.mockResolvedValue([]);
    mockGetNetworkSummary.mockResolvedValue({ totalClaims: 10, totalPolicies: 5 });
  });

  afterEach(() => {
    localStorage.clear();
  });

  it('renders dashboard', async () => {
    renderWithProviders(<DashboardPage />);
    await waitFor(() => expect(mockGetNetworkSummary).toHaveBeenCalled());
    expect(screen.getByText('Full system access — manage users, data, and platform configuration.')).toBeInTheDocument();
  });
});

describe('UsersPage', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    localStorage.setItem('role', 'ADMIN');
    mockGetAuditLogs.mockResolvedValue([
      { id: 1, username: 'admin', action: 'LOGIN_SUCCESS', timestamp: '2023-01-01T00:00:00Z' },
    ]);
  });

  afterEach(() => {
    localStorage.clear();
  });

  it('renders users', async () => {
    renderWithProviders(<UsersPage />);
    await waitFor(() => expect(mockGetAuditLogs).toHaveBeenCalled());
    expect(screen.getByText('Audit & Users')).toBeInTheDocument();
  });
});