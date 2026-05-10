/**
 * Tests for the fraudChecks API client (src/api/fraudChecks.ts).
 * We mock axiosConfig so no real HTTP calls are made.
 */
import {
  getAllFraudChecks,
  getFraudCheckById,
  getFraudChecksByClaimId,
  createFraudCheck,
  updateFraudCheck,
  deleteFraudCheck,
} from '../fraudChecks';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const fakeFraudCheck = {
  fraudId: 1,
  claimId: 202,
  ruleTriggered: 'DUPLICATE_CLAIM',
  severity: 'HIGH' as const,
  flaggedDate: '2026-03-15',
  status: 'OPEN' as const,
};

const fakeFraudCheck2 = {
  fraudId: 2,
  claimId: 202,
  ruleTriggered: 'UNUSUAL_AMOUNT',
  severity: 'MEDIUM' as const,
  flaggedDate: '2026-03-20',
  status: 'UNDER_REVIEW' as const,
};

describe('fraudChecks API client', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  // ── getAllFraudChecks ─────────────────────────────────────────────────────────

  describe('getAllFraudChecks()', () => {
    it('GETs /api/fraud-checks and returns a flat array', async () => {
      mockApi.get.mockResolvedValueOnce({ data: [fakeFraudCheck, fakeFraudCheck2] });
      const result = await getAllFraudChecks();
      expect(mockApi.get).toHaveBeenCalledWith('/api/fraud-checks');
      expect(result).toHaveLength(2);
      expect(result[0].fraudId).toBe(1);
    });

    it('unwraps Spring Page { content: [...] } shape', async () => {
      mockApi.get.mockResolvedValueOnce({ data: { content: [fakeFraudCheck] } });
      const result = await getAllFraudChecks();
      expect(result).toHaveLength(1);
      expect(result[0].ruleTriggered).toBe('DUPLICATE_CLAIM');
    });

    it('unwraps { fraudChecks: [...] } shape', async () => {
      mockApi.get.mockResolvedValueOnce({ data: { fraudChecks: [fakeFraudCheck2] } });
      const result = await getAllFraudChecks();
      expect(result).toHaveLength(1);
      expect(result[0].severity).toBe('MEDIUM');
    });

    it('returns empty array when API returns null', async () => {
      mockApi.get.mockResolvedValueOnce({ data: null });
      const result = await getAllFraudChecks();
      expect(result).toEqual([]);
    });

    it('returns empty array when API returns undefined', async () => {
      mockApi.get.mockResolvedValueOnce({ data: undefined });
      const result = await getAllFraudChecks();
      expect(result).toEqual([]);
    });
  });

  // ── getFraudCheckById ─────────────────────────────────────────────────────────

  describe('getFraudCheckById()', () => {
    it('GETs /api/fraud-checks/{id} and returns the fraud check', async () => {
      mockApi.get.mockResolvedValueOnce({ data: fakeFraudCheck });
      const result = await getFraudCheckById(1);
      expect(mockApi.get).toHaveBeenCalledWith('/api/fraud-checks/1');
      expect(result.fraudId).toBe(1);
      expect(result.severity).toBe('HIGH');
    });

    it('propagates 404 when fraud check is not found', async () => {
      mockApi.get.mockRejectedValueOnce({
        response: { status: 404, data: { message: 'Fraud check not found' } },
      });
      await expect(getFraudCheckById(999)).rejects.toMatchObject({
        response: { status: 404 },
      });
    });
  });

  // ── getFraudChecksByClaimId ───────────────────────────────────────────────────

  describe('getFraudChecksByClaimId()', () => {
    it('GETs /api/fraud-checks/claim/{claimId}', async () => {
      mockApi.get.mockResolvedValueOnce({ data: [fakeFraudCheck, fakeFraudCheck2] });
      const result = await getFraudChecksByClaimId(202);
      expect(mockApi.get).toHaveBeenCalledWith('/api/fraud-checks/claim/202');
      expect(result).toHaveLength(2);
      expect(result.every((f) => f.claimId === 202)).toBe(true);
    });

    it('returns empty array when no fraud checks exist for a claim', async () => {
      mockApi.get.mockResolvedValueOnce({ data: [] });
      const result = await getFraudChecksByClaimId(999);
      expect(result).toEqual([]);
    });
  });

  // ── createFraudCheck ─────────────────────────────────────────────────────────

  describe('createFraudCheck()', () => {
    it('POSTs to /api/fraud-checks with the request body', async () => {
      const request = {
        claimId: 202,
        ruleTriggered: 'RAPID_REPEAT_CLAIM',
        severity: 'CRITICAL' as const,
        flaggedDate: '2026-04-01',
        status: 'OPEN' as const,
      };
      mockApi.post.mockResolvedValueOnce({ data: { ...request, fraudId: 10 } });
      const result = await createFraudCheck(request);
      expect(mockApi.post).toHaveBeenCalledWith('/api/fraud-checks', request);
      expect(result.fraudId).toBe(10);
      expect(result.severity).toBe('CRITICAL');
    });

    it('propagates 400 validation errors', async () => {
      const badRequest = {
        claimId: 0,
        ruleTriggered: '',
        severity: 'LOW' as const,
        flaggedDate: '',
        status: 'OPEN' as const,
      };
      mockApi.post.mockRejectedValueOnce({
        response: { status: 400, data: { message: 'Claim ID is required' } },
      });
      await expect(createFraudCheck(badRequest)).rejects.toMatchObject({
        response: { status: 400 },
      });
    });

    it('propagates 401 Unauthorized errors', async () => {
      const request = {
        claimId: 202,
        ruleTriggered: 'ANOMALY',
        severity: 'MEDIUM' as const,
        flaggedDate: '2026-04-01',
        status: 'OPEN' as const,
      };
      mockApi.post.mockRejectedValueOnce({
        response: { status: 401, data: { message: 'Unauthorized' } },
      });
      await expect(createFraudCheck(request)).rejects.toMatchObject({
        response: { status: 401 },
      });
    });
  });

  // ── updateFraudCheck ─────────────────────────────────────────────────────────

  describe('updateFraudCheck()', () => {
    it('PUTs to /api/fraud-checks/{id} with the updated body', async () => {
      const updates = {
        claimId: 202,
        ruleTriggered: 'DUPLICATE_CLAIM',
        severity: 'HIGH' as const,
        flaggedDate: '2026-03-15',
        status: 'RESOLVED' as const,
      };
      mockApi.put.mockResolvedValueOnce({ data: { ...updates, fraudId: 1 } });
      const result = await updateFraudCheck(1, updates);
      expect(mockApi.put).toHaveBeenCalledWith('/api/fraud-checks/1', updates);
      expect(result.status).toBe('RESOLVED');
    });

    it('propagates 404 when fraud check does not exist', async () => {
      const updates = {
        claimId: 202,
        ruleTriggered: 'DUPLICATE_CLAIM',
        severity: 'LOW' as const,
        flaggedDate: '2026-03-15',
        status: 'ESCALATED' as const,
      };
      mockApi.put.mockRejectedValueOnce({
        response: { status: 404, data: { message: 'Fraud check not found' } },
      });
      await expect(updateFraudCheck(999, updates)).rejects.toMatchObject({
        response: { status: 404 },
      });
    });
  });

  // ── deleteFraudCheck ─────────────────────────────────────────────────────────

  describe('deleteFraudCheck()', () => {
    it('DELETEs /api/fraud-checks/{id}', async () => {
      mockApi.delete.mockResolvedValueOnce({ data: 'Deleted successfully' });
      const result = await deleteFraudCheck(1);
      expect(mockApi.delete).toHaveBeenCalledWith('/api/fraud-checks/1');
      expect(result).toBe('Deleted successfully');
    });

    it('propagates 404 when fraud check to delete does not exist', async () => {
      mockApi.delete.mockRejectedValueOnce({
        response: { status: 404, data: { message: 'Fraud check not found' } },
      });
      await expect(deleteFraudCheck(999)).rejects.toMatchObject({
        response: { status: 404 },
      });
    });
  });
});
