import {
  getAllReports, getReportById, createReport, deleteReport, getNetworkSummary,
} from '../analytics';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const fakeReport = {
  reportId: 1, reportType: 'MONTHLY', generatedDate: '2026-04-01',
  totalClaims: 50, totalSettlements: 30, totalFraudChecks: 10,
  totalPolicies: 100, totalSettlements2: 30,
};

describe('analytics API', () => {
  beforeEach(() => jest.clearAllMocks());

  it('getAllReports — returns array', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeReport] });
    const result = await getAllReports();
    expect(mockApi.get).toHaveBeenCalledWith('/api/analytics/reports');
    expect(result).toHaveLength(1);
  });

  it('getAllReports — handles content-wrapped response', async () => {
    mockApi.get.mockResolvedValueOnce({ data: { reports: [fakeReport, fakeReport] } });
    const result = await getAllReports();
    expect(result).toHaveLength(2);
  });

  it('getReportById — GETs by id', async () => {
    mockApi.get.mockResolvedValueOnce({ data: fakeReport });
    const result = await getReportById(1);
    expect(mockApi.get).toHaveBeenCalledWith('/api/analytics/reports/1');
    expect(result.reportId).toBe(1);
  });

  it('createReport — POSTs and returns report', async () => {
    mockApi.post.mockResolvedValueOnce({ data: fakeReport });
    const result = await createReport({ reportType: 'MONTHLY' } as any);
    expect(mockApi.post).toHaveBeenCalledWith('/api/analytics/reports', expect.any(Object));
    expect(result.reportId).toBe(1);
  });

  it('deleteReport — DELETEs by id', async () => {
    mockApi.delete.mockResolvedValueOnce({ data: undefined });
    await expect(deleteReport(1)).resolves.toBeUndefined();
    expect(mockApi.delete).toHaveBeenCalledWith('/api/analytics/reports/1');
  });

  it('getNetworkSummary — returns summary object', async () => {
    const summary = { totalClaims: 100, totalPolicies: 200 };
    mockApi.get.mockResolvedValueOnce({ data: summary });
    const result = await getNetworkSummary();
    expect(mockApi.get).toHaveBeenCalledWith('/api/analytics/network/summary');
    expect(result).toEqual(summary);
  });

  it('propagates errors', async () => {
    mockApi.get.mockRejectedValueOnce({ response: { status: 500 } });
    await expect(getAllReports()).rejects.toMatchObject({ response: { status: 500 } });
  });
});
