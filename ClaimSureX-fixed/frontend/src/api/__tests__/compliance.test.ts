/**
 * Tests for the compliance API client (src/api/compliance.ts).
 * We mock axiosConfig so no real HTTP calls are made.
 */
import {
  getAllComplianceRecords,
  getComplianceRecordById,
  createComplianceRecord,
  deleteComplianceRecord,
} from '../compliance';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const fakeRecord = {
  complianceId: 1,
  claimId: 303,
  checkType: 'KYC' as const,
  result: 'PASS' as const,
  checkedDate: '2026-04-01',
  notes: 'Identity documents verified.',
};

const fakeRecord2 = {
  complianceId: 2,
  claimId: 303,
  checkType: 'AML' as const,
  result: 'FAIL' as const,
  checkedDate: '2026-04-05',
  notes: 'Suspicious transaction pattern detected.',
};

describe('compliance API client', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  // ── getAllComplianceRecords ───────────────────────────────────────────────────

  describe('getAllComplianceRecords()', () => {
    it('GETs /api/compliance-records and returns the array', async () => {
      mockApi.get.mockResolvedValueOnce({ data: [fakeRecord, fakeRecord2] });
      const result = await getAllComplianceRecords();
      expect(mockApi.get).toHaveBeenCalledWith('/api/compliance-records');
      expect(result).toHaveLength(2);
      expect(result[0].complianceId).toBe(1);
    });

    it('returns an empty array when no records exist', async () => {
      mockApi.get.mockResolvedValueOnce({ data: [] });
      const result = await getAllComplianceRecords();
      expect(result).toEqual([]);
    });

    it('propagates errors from the server', async () => {
      mockApi.get.mockRejectedValueOnce({
        response: { status: 500, data: { message: 'Internal server error' } },
      });
      await expect(getAllComplianceRecords()).rejects.toMatchObject({
        response: { status: 500 },
      });
    });

    it('contains correct fields in each returned record', async () => {
      mockApi.get.mockResolvedValueOnce({ data: [fakeRecord] });
      const result = await getAllComplianceRecords();
      const record = result[0];
      expect(record.checkType).toBe('KYC');
      expect(record.result).toBe('PASS');
      expect(record.claimId).toBe(303);
    });
  });

  // ── getComplianceRecordById ───────────────────────────────────────────────────

  describe('getComplianceRecordById()', () => {
    it('GETs /api/compliance-records/{id} and returns the record', async () => {
      mockApi.get.mockResolvedValueOnce({ data: fakeRecord });
      const result = await getComplianceRecordById(1);
      expect(mockApi.get).toHaveBeenCalledWith('/api/compliance-records/1');
      expect(result.complianceId).toBe(1);
      expect(result.checkType).toBe('KYC');
    });

    it('propagates 404 when record is not found', async () => {
      mockApi.get.mockRejectedValueOnce({
        response: { status: 404, data: { message: 'Compliance record not found' } },
      });
      await expect(getComplianceRecordById(999)).rejects.toMatchObject({
        response: { status: 404 },
      });
    });

    it('returns the correct result for a FAIL record', async () => {
      mockApi.get.mockResolvedValueOnce({ data: fakeRecord2 });
      const result = await getComplianceRecordById(2);
      expect(result.result).toBe('FAIL');
      expect(result.checkType).toBe('AML');
    });
  });

  // ── createComplianceRecord ────────────────────────────────────────────────────

  describe('createComplianceRecord()', () => {
    it('POSTs to /api/compliance-records with the request body', async () => {
      const request = {
        claimId: 303,
        checkType: 'REGULATORY' as const,
        result: 'PASS' as const,
        checkedDate: '2026-04-10',
        notes: 'Regulatory compliance confirmed.',
      };
      mockApi.post.mockResolvedValueOnce({ data: { ...request, complianceId: 10 } });
      const result = await createComplianceRecord(request);
      expect(mockApi.post).toHaveBeenCalledWith('/api/compliance-records', request);
      expect(result.complianceId).toBe(10);
      expect(result.checkType).toBe('REGULATORY');
    });

    it('propagates 400 when required fields are missing', async () => {
      const badRequest = {
        claimId: 0,
        checkType: 'KYC' as const,
        result: 'PASS' as const,
        checkedDate: '',
        notes: '',
      };
      mockApi.post.mockRejectedValueOnce({
        response: { status: 400, data: { message: 'Claim ID is required' } },
      });
      await expect(createComplianceRecord(badRequest)).rejects.toMatchObject({
        response: { status: 400 },
      });
    });

    it('propagates 401 Unauthorized', async () => {
      const request = {
        claimId: 303,
        checkType: 'AML' as const,
        result: 'FAIL' as const,
        checkedDate: '2026-04-10',
        notes: 'Failed AML check.',
      };
      mockApi.post.mockRejectedValueOnce({
        response: { status: 401, data: { message: 'Unauthorized' } },
      });
      await expect(createComplianceRecord(request)).rejects.toMatchObject({
        response: { status: 401 },
      });
    });

    it('creates a FAIL result record correctly', async () => {
      const failRequest = {
        claimId: 404,
        checkType: 'AML' as const,
        result: 'FAIL' as const,
        checkedDate: '2026-04-12',
        notes: 'Transaction anomaly detected during AML screening.',
      };
      mockApi.post.mockResolvedValueOnce({ data: { ...failRequest, complianceId: 11 } });
      const result = await createComplianceRecord(failRequest);
      expect(result.result).toBe('FAIL');
      expect(result.claimId).toBe(404);
    });
  });

  // ── deleteComplianceRecord ────────────────────────────────────────────────────

  describe('deleteComplianceRecord()', () => {
    it('DELETEs /api/compliance-records/{id}', async () => {
      mockApi.delete.mockResolvedValueOnce({ data: undefined });
      await deleteComplianceRecord(1);
      expect(mockApi.delete).toHaveBeenCalledWith('/api/compliance-records/1');
    });

    it('resolves to void on success', async () => {
      mockApi.delete.mockResolvedValueOnce({ data: undefined });
      await expect(deleteComplianceRecord(1)).resolves.toBeUndefined();
    });

    it('propagates 404 when record to delete does not exist', async () => {
      mockApi.delete.mockRejectedValueOnce({
        response: { status: 404, data: { message: 'Compliance record not found' } },
      });
      await expect(deleteComplianceRecord(999)).rejects.toMatchObject({
        response: { status: 404 },
      });
    });
  });

  // ── Cross-cutting concerns ────────────────────────────────────────────────────

  describe('check types coverage', () => {
    it('handles all three check types: KYC, AML, REGULATORY', async () => {
      const types = ['KYC', 'AML', 'REGULATORY'] as const;
      for (const checkType of types) {
        const req = { claimId: 1, checkType, result: 'PASS' as const, checkedDate: '2026-04-01', notes: 'Ok.' };
        mockApi.post.mockResolvedValueOnce({ data: { ...req, complianceId: 99 } });
        const result = await createComplianceRecord(req);
        expect(result.checkType).toBe(checkType);
      }
    });

    it('handles both results: PASS and FAIL', async () => {
      const results = ['PASS', 'FAIL'] as const;
      for (const res of results) {
        const req = { claimId: 1, checkType: 'KYC' as const, result: res, checkedDate: '2026-04-01', notes: 'Test.' };
        mockApi.post.mockResolvedValueOnce({ data: { ...req, complianceId: 99 } });
        const record = await createComplianceRecord(req);
        expect(record.result).toBe(res);
      }
    });
  });
});
