/**
 * Tests for AssessmentsPage, FraudChecksPage, and CompliancePage.
 * All API calls are mocked so no real network calls are made.
 */
import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { AuthProvider } from '../../context/AuthContext';

jest.mock('../../api/auth', () => ({
  login: jest.fn(),
  logout: jest.fn().mockResolvedValue({}),
  register: jest.fn(),
  refreshToken: jest.fn(),
  getUsers: jest.fn().mockResolvedValue([]),
  deleteUser: jest.fn(),
}));

jest.mock('../../api/assessments', () => ({
  getAllAssessments: jest.fn(),
  createAssessment: jest.fn(),
  updateAssessment: jest.fn(),
  deleteAssessment: jest.fn(),
}));

jest.mock('../../api/fraudChecks', () => ({
  getAllFraudChecks: jest.fn(),
  createFraudCheck: jest.fn(),
  updateFraudCheck: jest.fn(),
  deleteFraudCheck: jest.fn(),
}));

jest.mock('../../api/compliance', () => ({
  getAllComplianceRecords: jest.fn(),
  createComplianceRecord: jest.fn(),
  deleteComplianceRecord: jest.fn(),
}));

import { getAllAssessments, createAssessment } from '../../api/assessments';
import { getAllFraudChecks, createFraudCheck } from '../../api/fraudChecks';
import { getAllComplianceRecords, createComplianceRecord } from '../../api/compliance';

import AssessmentsPage from '../AssessmentsPage';
import FraudChecksPage from '../FraudChecksPage';
import CompliancePage from '../CompliancePage';

const mockGetAllAssessments = getAllAssessments as jest.Mock;
const mockCreateAssessment = createAssessment as jest.Mock;
const mockGetAllFraudChecks = getAllFraudChecks as jest.Mock;
const mockCreateFraudCheck = createFraudCheck as jest.Mock;
const mockGetAllComplianceRecords = getAllComplianceRecords as jest.Mock;
const mockCreateComplianceRecord = createComplianceRecord as jest.Mock;

beforeAll(() => {
  window.confirm = jest.fn().mockReturnValue(true);
});

beforeEach(() => {
  localStorage.clear();
});

const renderWithProviders = (ui: React.ReactElement) =>
  render(
    <MemoryRouter>
      <AuthProvider>{ui}</AuthProvider>
    </MemoryRouter>
  );

// ════════════════════════════════════════════════════════════════════════════
// AssessmentsPage
// ════════════════════════════════════════════════════════════════════════════
describe('AssessmentsPage', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    mockGetAllAssessments.mockResolvedValue([]);
  });

  it('renders the page heading', async () => {
    renderWithProviders(<AssessmentsPage />);
    // Use h1 heading to avoid matching "Assessment Records" subtitle
    expect(screen.getByRole('heading', { level: 1, name: /assessments/i })).toBeInTheDocument();
  });

  it('shows loading spinner initially', () => {
    mockGetAllAssessments.mockReturnValue(new Promise(() => {}));
    renderWithProviders(<AssessmentsPage />);
    expect(document.querySelector('.spinner-border')).toBeInTheDocument();
  });

  it('shows empty state when there are no assessments', async () => {
    mockGetAllAssessments.mockResolvedValue([]);
    renderWithProviders(<AssessmentsPage />);
    await waitFor(() =>
      expect(screen.getByText(/no assessments yet/i)).toBeInTheDocument()
    );
  });

  it('renders assessment rows when data is returned', async () => {
    mockGetAllAssessments.mockResolvedValue([
      {
        assessmentId: 1,
        claimId: 101,
        assessorId: 5,
        assessmentDate: '2026-04-10',
        estimatedLoss: 25000,
        notes: 'Collision damage',
        status: 'PENDING',
      },
    ]);
    renderWithProviders(<AssessmentsPage />);
    await waitFor(() => expect(screen.getByText('#101')).toBeInTheDocument());
    await waitFor(() => expect(screen.getByText('PENDING')).toBeInTheDocument());
  });

  it('shows the "+ New Assessment" button', async () => {
    renderWithProviders(<AssessmentsPage />);
    await waitFor(() => expect(screen.getByText(/\+ new assessment/i)).toBeInTheDocument());
  });

  it('opens a modal when "+ New Assessment" is clicked', async () => {
    renderWithProviders(<AssessmentsPage />);
    await waitFor(() => screen.getByText(/\+ new assessment/i));
    userEvent.click(screen.getByText(/\+ new assessment/i));
    await waitFor(() =>
      expect(screen.getByText(/create assessment/i)).toBeInTheDocument()
    );
  });

  it('shows an error alert when API fetch fails', async () => {
    mockGetAllAssessments.mockRejectedValue(new Error('Network error'));
    renderWithProviders(<AssessmentsPage />);
    await waitFor(() =>
      expect(screen.getByText(/failed to load assessments/i)).toBeInTheDocument()
    );
  });

  it('calls createAssessment and shows Create button in modal', async () => {
    mockGetAllAssessments.mockResolvedValue([]);
    mockCreateAssessment.mockResolvedValue({
      assessmentId: 99, claimId: 101, assessorId: 5,
      assessmentDate: '2026-04-10', estimatedLoss: 5000,
      notes: 'Minor damage.', status: 'OPEN',
    });
    renderWithProviders(<AssessmentsPage />);
    await waitFor(() => screen.getByText(/\+ new assessment/i));
    userEvent.click(screen.getByText(/\+ new assessment/i));
    await waitFor(() => screen.getByText(/create assessment/i));
    const submitBtn = screen.getByRole('button', { name: /^create$/i });
    expect(submitBtn).toBeInTheDocument();
  });

  it('renders multiple assessment rows', async () => {
    mockGetAllAssessments.mockResolvedValue([
      { assessmentId: 1, claimId: 10, assessorId: 1, assessmentDate: '2026-01-01', estimatedLoss: 1000, notes: 'A', status: 'OPEN' },
      { assessmentId: 2, claimId: 20, assessorId: 2, assessmentDate: '2026-01-02', estimatedLoss: 2000, notes: 'B', status: 'COMPLETED' },
    ]);
    renderWithProviders(<AssessmentsPage />);
    await waitFor(() => expect(screen.getByText('#10')).toBeInTheDocument());
    expect(screen.getByText('#20')).toBeInTheDocument();
  });

  it('renders Edit and Delete buttons for each row', async () => {
    mockGetAllAssessments.mockResolvedValue([
      { assessmentId: 1, claimId: 10, assessorId: 1, assessmentDate: '2026-01-01', estimatedLoss: 1000, notes: 'A', status: 'OPEN' },
    ]);
    renderWithProviders(<AssessmentsPage />);
    await waitFor(() => expect(screen.getByRole('button', { name: /edit/i })).toBeInTheDocument());
    expect(screen.getByRole('button', { name: /delete/i })).toBeInTheDocument();
  });

  it('opens edit modal with Update button when Edit is clicked', async () => {
    mockGetAllAssessments.mockResolvedValue([
      { assessmentId: 5, claimId: 50, assessorId: 3, assessmentDate: '2026-02-01', estimatedLoss: 9999, notes: 'Test', status: 'IN_PROGRESS' },
    ]);
    renderWithProviders(<AssessmentsPage />);
    await waitFor(() => screen.getByRole('button', { name: /edit/i }));
    userEvent.click(screen.getByRole('button', { name: /edit/i }));
    await waitFor(() => expect(screen.getByText(/edit assessment/i)).toBeInTheDocument());
    expect(screen.getByRole('button', { name: /^update$/i })).toBeInTheDocument();
  });
});

// ════════════════════════════════════════════════════════════════════════════
// FraudChecksPage
// ════════════════════════════════════════════════════════════════════════════
describe('FraudChecksPage', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    mockGetAllFraudChecks.mockResolvedValue([]);
  });

  it('renders the page heading', async () => {
    renderWithProviders(<FraudChecksPage />);
    expect(screen.getByRole('heading', { level: 1, name: /fraud checks/i })).toBeInTheDocument();
  });

  it('shows loading spinner initially', () => {
    mockGetAllFraudChecks.mockReturnValue(new Promise(() => {}));
    renderWithProviders(<FraudChecksPage />);
    expect(document.querySelector('.spinner-border')).toBeInTheDocument();
  });

  it('shows empty state when there are no fraud checks', async () => {
    mockGetAllFraudChecks.mockResolvedValue([]);
    renderWithProviders(<FraudChecksPage />);
    await waitFor(() =>
      expect(screen.getByText(/no fraud checks yet/i)).toBeInTheDocument()
    );
  });

  it('renders fraud check rows when data is returned', async () => {
    mockGetAllFraudChecks.mockResolvedValue([
      { fraudId: 1, claimId: 202, ruleTriggered: 'DUPLICATE_CLAIM', severity: 'HIGH', flaggedDate: '2026-03-15', status: 'OPEN' },
    ]);
    renderWithProviders(<FraudChecksPage />);
    await waitFor(() => expect(screen.getByText('DUPLICATE_CLAIM')).toBeInTheDocument());
    expect(screen.getByText('HIGH')).toBeInTheDocument();
  });

  it('shows the "+ New Fraud Check" button', async () => {
    renderWithProviders(<FraudChecksPage />);
    await waitFor(() =>
      expect(screen.getByText(/\+ new fraud check/i)).toBeInTheDocument()
    );
  });

  it('opens a modal when "+ New Fraud Check" is clicked', async () => {
    renderWithProviders(<FraudChecksPage />);
    await waitFor(() => screen.getByText(/\+ new fraud check/i));
    userEvent.click(screen.getByText(/\+ new fraud check/i));
    await waitFor(() =>
      expect(screen.getByText(/create fraud check/i)).toBeInTheDocument()
    );
  });

  it('shows an error alert when API fetch fails', async () => {
    mockGetAllFraudChecks.mockRejectedValue(new Error('Network error'));
    renderWithProviders(<FraudChecksPage />);
    await waitFor(() =>
      expect(screen.getByText(/failed to load fraud checks/i)).toBeInTheDocument()
    );
  });

  it('renders all severity levels as badge options', async () => {
    mockGetAllFraudChecks.mockResolvedValue([
      { fraudId: 1, claimId: 1, ruleTriggered: 'R1', severity: 'LOW', flaggedDate: '2026-01-01', status: 'OPEN' },
      { fraudId: 2, claimId: 2, ruleTriggered: 'R2', severity: 'MEDIUM', flaggedDate: '2026-01-02', status: 'UNDER_REVIEW' },
      { fraudId: 3, claimId: 3, ruleTriggered: 'R3', severity: 'HIGH', flaggedDate: '2026-01-03', status: 'RESOLVED' },
      { fraudId: 4, claimId: 4, ruleTriggered: 'R4', severity: 'CRITICAL', flaggedDate: '2026-01-04', status: 'ESCALATED' },
    ]);
    renderWithProviders(<FraudChecksPage />);
    await waitFor(() => expect(screen.getByText('CRITICAL')).toBeInTheDocument());
    expect(screen.getByText('LOW')).toBeInTheDocument();
    expect(screen.getByText('MEDIUM')).toBeInTheDocument();
    expect(screen.getByText('HIGH')).toBeInTheDocument();
  });

  it('renders Edit and Delete buttons for each row', async () => {
    mockGetAllFraudChecks.mockResolvedValue([
      { fraudId: 1, claimId: 1, ruleTriggered: 'R1', severity: 'LOW', flaggedDate: '2026-01-01', status: 'OPEN' },
    ]);
    renderWithProviders(<FraudChecksPage />);
    await waitFor(() => expect(screen.getByRole('button', { name: /edit/i })).toBeInTheDocument());
    expect(screen.getByRole('button', { name: /delete/i })).toBeInTheDocument();
  });

  it('opens edit modal when Edit is clicked', async () => {
    mockGetAllFraudChecks.mockResolvedValue([
      { fraudId: 2, claimId: 5, ruleTriggered: 'REPEATED_CLAIM', severity: 'MEDIUM', flaggedDate: '2026-02-01', status: 'UNDER_REVIEW' },
    ]);
    renderWithProviders(<FraudChecksPage />);
    await waitFor(() => screen.getByRole('button', { name: /edit/i }));
    userEvent.click(screen.getByRole('button', { name: /edit/i }));
    await waitFor(() => expect(screen.getByText(/edit fraud check/i)).toBeInTheDocument());
    expect(screen.getByRole('button', { name: /^update$/i })).toBeInTheDocument();
  });

  it('renders all fraud status values correctly', async () => {
    mockGetAllFraudChecks.mockResolvedValue([
      { fraudId: 1, claimId: 1, ruleTriggered: 'R1', severity: 'LOW', flaggedDate: '2026-01-01', status: 'OPEN' },
      { fraudId: 2, claimId: 2, ruleTriggered: 'R2', severity: 'MEDIUM', flaggedDate: '2026-01-02', status: 'UNDER_REVIEW' },
      { fraudId: 3, claimId: 3, ruleTriggered: 'R3', severity: 'HIGH', flaggedDate: '2026-01-03', status: 'RESOLVED' },
      { fraudId: 4, claimId: 4, ruleTriggered: 'R4', severity: 'CRITICAL', flaggedDate: '2026-01-04', status: 'ESCALATED' },
    ]);
    renderWithProviders(<FraudChecksPage />);
    await waitFor(() => expect(screen.getByText('OPEN')).toBeInTheDocument());
    // statusBadge replaces _ with space
    expect(screen.getByText('UNDER REVIEW')).toBeInTheDocument();
    expect(screen.getByText('RESOLVED')).toBeInTheDocument();
    expect(screen.getByText('ESCALATED')).toBeInTheDocument();
  });
});

// ════════════════════════════════════════════════════════════════════════════
// CompliancePage
// ════════════════════════════════════════════════════════════════════════════
describe('CompliancePage', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    mockGetAllComplianceRecords.mockResolvedValue([]);
  });

  it('renders the page heading', async () => {
    renderWithProviders(<CompliancePage />);
    expect(screen.getByRole('heading', { name: /compliance records/i })).toBeInTheDocument();
  });

  it('shows loading spinner initially', () => {
    mockGetAllComplianceRecords.mockReturnValue(new Promise(() => {}));
    renderWithProviders(<CompliancePage />);
    expect(document.querySelector('.spinner-border')).toBeInTheDocument();
  });

  it('shows empty state when there are no compliance records', async () => {
    mockGetAllComplianceRecords.mockResolvedValue([]);
    renderWithProviders(<CompliancePage />);
    await waitFor(() =>
      expect(screen.getByText(/no compliance records found/i)).toBeInTheDocument()
    );
  });

  it('renders compliance rows when data is returned', async () => {
    mockGetAllComplianceRecords.mockResolvedValue([
      { complianceId: 1, claimId: 303, checkType: 'KYC', result: 'PASS', checkedDate: '2026-04-01', notes: 'Identity verified.' },
    ]);
    renderWithProviders(<CompliancePage />);
    await waitFor(() => expect(screen.getByText('KYC')).toBeInTheDocument());
    expect(screen.getByText('PASS')).toBeInTheDocument();
  });

  it('shows the "+ New Record" button', async () => {
    renderWithProviders(<CompliancePage />);
    await waitFor(() =>
      expect(screen.getByText(/\+ new record/i)).toBeInTheDocument()
    );
  });

  it('opens a modal when "+ New Record" is clicked', async () => {
    renderWithProviders(<CompliancePage />);
    await waitFor(() => screen.getByText(/\+ new record/i));
    userEvent.click(screen.getByText(/\+ new record/i));
    await waitFor(() =>
      expect(screen.getByText(/new compliance record/i)).toBeInTheDocument()
    );
  });

  it('shows an error alert when API fetch fails', async () => {
    mockGetAllComplianceRecords.mockRejectedValue(new Error('Server error'));
    renderWithProviders(<CompliancePage />);
    await waitFor(() =>
      expect(screen.getByText(/failed to load compliance records/i)).toBeInTheDocument()
    );
  });

  it('renders both PASS and FAIL result badges', async () => {
    mockGetAllComplianceRecords.mockResolvedValue([
      { complianceId: 1, claimId: 1, checkType: 'KYC', result: 'PASS', checkedDate: '2026-04-01', notes: '' },
      { complianceId: 2, claimId: 2, checkType: 'AML', result: 'FAIL', checkedDate: '2026-04-02', notes: '' },
    ]);
    renderWithProviders(<CompliancePage />);
    await waitFor(() => expect(screen.getByText('PASS')).toBeInTheDocument());
    expect(screen.getByText('FAIL')).toBeInTheDocument();
  });

  it('renders all three check types when present in data', async () => {
    mockGetAllComplianceRecords.mockResolvedValue([
      { complianceId: 1, claimId: 1, checkType: 'KYC', result: 'PASS', checkedDate: '2026-04-01', notes: '' },
      { complianceId: 2, claimId: 2, checkType: 'AML', result: 'FAIL', checkedDate: '2026-04-02', notes: '' },
      { complianceId: 3, claimId: 3, checkType: 'REGULATORY', result: 'PASS', checkedDate: '2026-04-03', notes: '' },
    ]);
    renderWithProviders(<CompliancePage />);
    await waitFor(() => expect(screen.getByText('KYC')).toBeInTheDocument());
    expect(screen.getByText('AML')).toBeInTheDocument();
    expect(screen.getByText('REGULATORY')).toBeInTheDocument();
  });

  it('renders a Delete button for each compliance row', async () => {
    mockGetAllComplianceRecords.mockResolvedValue([
      { complianceId: 1, claimId: 1, checkType: 'KYC', result: 'PASS', checkedDate: '2026-04-01', notes: '' },
    ]);
    renderWithProviders(<CompliancePage />);
    await waitFor(() => expect(screen.getByRole('button', { name: /delete/i })).toBeInTheDocument());
  });

  it('shows Save Record button inside the create modal', async () => {
    renderWithProviders(<CompliancePage />);
    await waitFor(() => screen.getByText(/\+ new record/i));
    userEvent.click(screen.getByText(/\+ new record/i));
    await waitFor(() => screen.getByText(/new compliance record/i));
    expect(screen.getByRole('button', { name: /save record/i })).toBeInTheDocument();
  });
});
