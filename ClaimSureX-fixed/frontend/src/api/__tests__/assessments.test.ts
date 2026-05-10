/**
 * Tests for the assessments API client (src/api/assessments.ts).
 * We mock axiosConfig so no real HTTP calls are made.
 */
import {
  getAllAssessments,
  getAssessmentById,
  getAssessmentsByClaimId,
  createAssessment,
  updateAssessment,
  deleteAssessment,
} from '../assessments';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const fakeAssessment = {
  assessmentId: 1,
  claimId: 101,
  assessorId: 5,
  assessmentDate: '2026-04-10',
  estimatedLoss: 25000,
  notes: 'Vehicle total loss after collision.',
  status: 'PENDING' as const,
};

const fakeAssessment2 = {
  assessmentId: 2,
  claimId: 101,
  assessorId: 6,
  assessmentDate: '2026-04-15',
  estimatedLoss: 12000,
  notes: 'Partial damage assessment.',
  status: 'COMPLETED' as const,
};

describe('assessments API client', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  // ── getAllAssessments ────────────────────────────────────────────────────────

  describe('getAllAssessments()', () => {
    it('GETs /api/assessments and returns a flat array when response is an array', async () => {
      mockApi.get.mockResolvedValueOnce({ data: [fakeAssessment, fakeAssessment2] });
      const result = await getAllAssessments();
      expect(mockApi.get).toHaveBeenCalledWith('/api/assessments');
      expect(result).toHaveLength(2);
      expect(result[0].assessmentId).toBe(1);
    });

    it('unwraps Spring Page { content: [...] } shape', async () => {
      mockApi.get.mockResolvedValueOnce({ data: { content: [fakeAssessment] } });
      const result = await getAllAssessments();
      expect(result).toHaveLength(1);
      expect(result[0].claimId).toBe(101);
    });

    it('unwraps { assessments: [...] } shape', async () => {
      mockApi.get.mockResolvedValueOnce({ data: { assessments: [fakeAssessment2] } });
      const result = await getAllAssessments();
      expect(result).toHaveLength(1);
      expect(result[0].assessmentId).toBe(2);
    });

    it('returns empty array when API returns null', async () => {
      mockApi.get.mockResolvedValueOnce({ data: null });
      const result = await getAllAssessments();
      expect(result).toEqual([]);
    });

    it('returns empty array when API returns undefined', async () => {
      mockApi.get.mockResolvedValueOnce({ data: undefined });
      const result = await getAllAssessments();
      expect(result).toEqual([]);
    });
  });

  // ── getAssessmentById ────────────────────────────────────────────────────────

  describe('getAssessmentById()', () => {
    it('GETs /api/assessments/{id} and returns the assessment object', async () => {
      mockApi.get.mockResolvedValueOnce({ data: fakeAssessment });
      const result = await getAssessmentById(1);
      expect(mockApi.get).toHaveBeenCalledWith('/api/assessments/1');
      expect(result.assessmentId).toBe(1);
      expect(result.status).toBe('PENDING');
    });

    it('propagates 404 errors from the server', async () => {
      mockApi.get.mockRejectedValueOnce({
        response: { status: 404, data: { message: 'Assessment not found' } },
      });
      await expect(getAssessmentById(999)).rejects.toMatchObject({
        response: { status: 404 },
      });
    });
  });

  // ── getAssessmentsByClaimId ──────────────────────────────────────────────────

  describe('getAssessmentsByClaimId()', () => {
    it('GETs /api/assessments/claim/{claimId}', async () => {
      mockApi.get.mockResolvedValueOnce({ data: [fakeAssessment, fakeAssessment2] });
      const result = await getAssessmentsByClaimId(101);
      expect(mockApi.get).toHaveBeenCalledWith('/api/assessments/claim/101');
      expect(result).toHaveLength(2);
      expect(result.every((a) => a.claimId === 101)).toBe(true);
    });

    it('returns empty array when no assessments exist for a claim', async () => {
      mockApi.get.mockResolvedValueOnce({ data: [] });
      const result = await getAssessmentsByClaimId(999);
      expect(result).toEqual([]);
    });
  });

  // ── createAssessment ─────────────────────────────────────────────────────────

  describe('createAssessment()', () => {
    it('POSTs to /api/assessments with the request body', async () => {
      const request = {
        claimId: 101,
        assessorId: 5,
        assessmentDate: '2026-04-10',
        estimatedLoss: 25000,
        notes: 'Vehicle total loss after collision.',
        status: 'PENDING' as const,
      };
      mockApi.post.mockResolvedValueOnce({ data: { ...request, assessmentId: 10 } });
      const result = await createAssessment(request);
      expect(mockApi.post).toHaveBeenCalledWith('/api/assessments', request);
      expect(result.assessmentId).toBe(10);
    });

    it('propagates 400 validation errors from the server', async () => {
      const badRequest = {
        claimId: 0,
        assessorId: 0,
        assessmentDate: '',
        estimatedLoss: -1,
        notes: '',
        status: 'PENDING' as const,
      };
      mockApi.post.mockRejectedValueOnce({
        response: { status: 400, data: { message: 'Claim ID is required' } },
      });
      await expect(createAssessment(badRequest)).rejects.toMatchObject({
        response: { status: 400 },
      });
    });

    it('propagates 401 Unauthorized when no token is present', async () => {
      mockApi.post.mockRejectedValueOnce({
        response: { status: 401, data: { message: 'Unauthorized' } },
      });
      const request = {
        claimId: 101,
        assessorId: 5,
        assessmentDate: '2026-04-10',
        estimatedLoss: 25000,
        notes: 'Test note for auth check.',
        status: 'OPEN' as const,
      };
      await expect(createAssessment(request)).rejects.toMatchObject({
        response: { status: 401 },
      });
    });
  });

  // ── updateAssessment ─────────────────────────────────────────────────────────

  describe('updateAssessment()', () => {
    it('PUTs to /api/assessments/{id} with the updated body', async () => {
      const updates = {
        claimId: 101,
        assessorId: 5,
        assessmentDate: '2026-04-20',
        estimatedLoss: 30000,
        notes: 'Revised after supplemental inspection.',
        status: 'IN_PROGRESS' as const,
      };
      mockApi.put.mockResolvedValueOnce({ data: { ...updates, assessmentId: 1 } });
      const result = await updateAssessment(1, updates);
      expect(mockApi.put).toHaveBeenCalledWith('/api/assessments/1', updates);
      expect(result.status).toBe('IN_PROGRESS');
    });

    it('propagates 404 when assessment does not exist', async () => {
      const updates = {
        claimId: 101,
        assessorId: 5,
        assessmentDate: '2026-04-20',
        estimatedLoss: 30000,
        notes: 'Update for missing record.',
        status: 'COMPLETED' as const,
      };
      mockApi.put.mockRejectedValueOnce({
        response: { status: 404, data: { message: 'Assessment not found' } },
      });
      await expect(updateAssessment(999, updates)).rejects.toMatchObject({
        response: { status: 404 },
      });
    });
  });

  // ── deleteAssessment ─────────────────────────────────────────────────────────

  describe('deleteAssessment()', () => {
    it('DELETEs /api/assessments/{id}', async () => {
      mockApi.delete.mockResolvedValueOnce({ data: 'Deleted successfully' });
      const result = await deleteAssessment(1);
      expect(mockApi.delete).toHaveBeenCalledWith('/api/assessments/1');
      expect(result).toBe('Deleted successfully');
    });

    it('propagates 404 when assessment to delete does not exist', async () => {
      mockApi.delete.mockRejectedValueOnce({
        response: { status: 404, data: { message: 'Assessment not found' } },
      });
      await expect(deleteAssessment(999)).rejects.toMatchObject({
        response: { status: 404 },
      });
    });
  });
});
