import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import AssessmentsPage from '../pages/AssessmentsPage';
import * as assessmentApi from '../api/assessments';

jest.mock('../api/assessments');

describe('AssessmentsPage - New Assessment Creation', () => {
  const mockAssessments = [
    {
      assessmentId: 1,
      claimId: 101,
      assessorId: 201,
      assessmentDate: '2026-05-01',
      estimatedLoss: 5000,
      notes: 'Initial assessment',
      status: 'PENDING' as const,
    },
  ];

  beforeEach(() => {
    jest.clearAllMocks();
    (assessmentApi.getAllAssessments as jest.Mock).mockResolvedValue(mockAssessments);
  });

  test('should render New Assessment button', async () => {
    render(<AssessmentsPage />);
    
    await waitFor(() => {
      expect(screen.getByRole('button', { name: /new assessment/i })).toBeInTheDocument();
    });
  });

  test('should open modal when New Assessment button is clicked', async () => {
    render(<AssessmentsPage />);
    
    await waitFor(() => {
      expect(screen.getByRole('button', { name: /new assessment/i })).toBeInTheDocument();
    });

    fireEvent.click(screen.getByRole('button', { name: /new assessment/i }));

    await waitFor(() => {
      expect(screen.getByText('Create Assessment')).toBeInTheDocument();
    });
  });

  test('should submit new assessment with proper data', async () => {
    const mockCreate = jest.fn().mockResolvedValue({ assessmentId: 2 });
    (assessmentApi.createAssessment as jest.Mock) = mockCreate;
    (assessmentApi.getAllAssessments as jest.Mock).mockResolvedValue([...mockAssessments, { assessmentId: 2 }]);

    render(<AssessmentsPage />);

    await waitFor(() => {
      expect(screen.getByRole('button', { name: /new assessment/i })).toBeInTheDocument();
    });

    fireEvent.click(screen.getByRole('button', { name: /new assessment/i }));

    await waitFor(() => {
      expect(screen.getByText('Create Assessment')).toBeInTheDocument();
    });

    // Fill in the form
    const claimIdInput = screen.getByLabelText(/claim id/i);
    const assessorIdInput = screen.getByLabelText(/assessor id/i);
    const assessmentDateInput = screen.getByLabelText(/assessment date/i);
    const estimatedLossInput = screen.getByLabelText(/estimated loss/i);

    fireEvent.change(claimIdInput, { target: { value: '102' } });
    fireEvent.change(assessorIdInput, { target: { value: '202' } });
    fireEvent.change(assessmentDateInput, { target: { value: '2026-05-10' } });
    fireEvent.change(estimatedLossInput, { target: { value: '7500' } });

    // Submit the form
    const submitButton = screen.getByRole('button', { name: /create/i });
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(mockCreate).toHaveBeenCalled();
    });

    // Verify the submitted data
    const callArgs = mockCreate.mock.calls[0][0];
    expect(callArgs).toEqual({
      claimId: 102,
      assessorId: 202,
      assessmentDate: '2026-05-10',
      estimatedLoss: 7500,
      status: 'PENDING',
    });
  });

  test('should not send notes field if empty', async () => {
    const mockCreate = jest.fn().mockResolvedValue({ assessmentId: 2 });
    (assessmentApi.createAssessment as jest.Mock) = mockCreate;
    (assessmentApi.getAllAssessments as jest.Mock).mockResolvedValue([...mockAssessments, { assessmentId: 2 }]);

    render(<AssessmentsPage />);

    await waitFor(() => {
      expect(screen.getByRole('button', { name: /new assessment/i })).toBeInTheDocument();
    });

    fireEvent.click(screen.getByRole('button', { name: /new assessment/i }));

    await waitFor(() => {
      expect(screen.getByText('Create Assessment')).toBeInTheDocument();
    });

    // Fill in required fields only
    const claimIdInput = screen.getByLabelText(/claim id/i);
    const assessorIdInput = screen.getByLabelText(/assessor id/i);
    const assessmentDateInput = screen.getByLabelText(/assessment date/i);
    const estimatedLossInput = screen.getByLabelText(/estimated loss/i);

    fireEvent.change(claimIdInput, { target: { value: '102' } });
    fireEvent.change(assessorIdInput, { target: { value: '202' } });
    fireEvent.change(assessmentDateInput, { target: { value: '2026-05-10' } });
    fireEvent.change(estimatedLossInput, { target: { value: '7500' } });

    // Leave notes empty and submit
    const submitButton = screen.getByRole('button', { name: /create/i });
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(mockCreate).toHaveBeenCalled();
    });

    const callArgs = mockCreate.mock.calls[0][0];
    // The notes property should not exist in the sent data
    expect(callArgs.notes).toBeUndefined();
  });

  test('should display success message on successful creation', async () => {
    (assessmentApi.createAssessment as jest.Mock).mockResolvedValue({ assessmentId: 2 });
    (assessmentApi.getAllAssessments as jest.Mock).mockResolvedValue([...mockAssessments, { assessmentId: 2 }]);

    render(<AssessmentsPage />);

    await waitFor(() => {
      expect(screen.getByRole('button', { name: /new assessment/i })).toBeInTheDocument();
    });

    fireEvent.click(screen.getByRole('button', { name: /new assessment/i }));

    await waitFor(() => {
      expect(screen.getByText('Create Assessment')).toBeInTheDocument();
    });

    // Fill in the form
    fireEvent.change(screen.getByLabelText(/claim id/i), { target: { value: '102' } });
    fireEvent.change(screen.getByLabelText(/assessor id/i), { target: { value: '202' } });
    fireEvent.change(screen.getByLabelText(/assessment date/i), { target: { value: '2026-05-10' } });
    fireEvent.change(screen.getByLabelText(/estimated loss/i), { target: { value: '7500' } });

    fireEvent.click(screen.getByRole('button', { name: /create/i }));

    await waitFor(() => {
      expect(screen.getByText('Assessment created.')).toBeInTheDocument();
    });
  });

  test('should display error message on creation failure', async () => {
    const errorMessage = 'Validation failed';
    (assessmentApi.createAssessment as jest.Mock).mockRejectedValue({
      response: { data: { message: errorMessage } },
    });

    render(<AssessmentsPage />);

    await waitFor(() => {
      expect(screen.getByRole('button', { name: /new assessment/i })).toBeInTheDocument();
    });

    fireEvent.click(screen.getByRole('button', { name: /new assessment/i }));

    await waitFor(() => {
      expect(screen.getByText('Create Assessment')).toBeInTheDocument();
    });

    // Fill in the form
    fireEvent.change(screen.getByLabelText(/claim id/i), { target: { value: '102' } });
    fireEvent.change(screen.getByLabelText(/assessor id/i), { target: { value: '202' } });
    fireEvent.change(screen.getByLabelText(/assessment date/i), { target: { value: '2026-05-10' } });
    fireEvent.change(screen.getByLabelText(/estimated loss/i), { target: { value: '7500' } });

    fireEvent.click(screen.getByRole('button', { name: /create/i }));

    await waitFor(() => {
      expect(screen.getByText(errorMessage)).toBeInTheDocument();
    });
  });
});
