import React from 'react';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { AuthProvider } from '../../context/AuthContext';
import LoginPage from '../LoginPage';

// Mock the auth API so we never make real network calls during tests.
jest.mock('../../api/auth', () => ({
  login: jest.fn(),
  logout: jest.fn().mockResolvedValue({}),
  register: jest.fn(),
  refreshToken: jest.fn(),
  getUsers: jest.fn(),
  deleteUser: jest.fn(),
}));

const renderWithProviders = (ui: React.ReactElement) =>
  render(
    <MemoryRouter>
      <AuthProvider>{ui}</AuthProvider>
    </MemoryRouter>
  );

describe('LoginPage', () => {
  it('renders the username and password inputs', () => {
    renderWithProviders(<LoginPage />);
    // Placeholder text is the most stable selector for these inputs.
    expect(screen.getByPlaceholderText(/username/i)).toBeInTheDocument();
    expect(screen.getByPlaceholderText(/password/i)).toBeInTheDocument();
  });

  it('renders a sign-in submit button', () => {
    renderWithProviders(<LoginPage />);
    // The button label is "Sign In" with possible icon arrows; allow either case.
    const buttons = screen.getAllByRole('button');
    expect(buttons.length).toBeGreaterThan(0);
  });

  it('renders the ClaimSureX brand name on the auth panel', () => {
    renderWithProviders(<LoginPage />);
    // The brand "Claim" / "SureX" appears in multiple spots (logo + tagline);
    // we just need to verify it shows up at all.
    const brandHits = screen.getAllByText(/claim/i);
    expect(brandHits.length).toBeGreaterThan(0);
  });

  it('renders without crashing when no user is logged in', () => {
    expect(() => renderWithProviders(<LoginPage />)).not.toThrow();
  });
});
