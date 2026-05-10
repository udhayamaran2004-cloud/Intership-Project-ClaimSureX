import {
  getAllInvestigations, getInvestigationById,
  createInvestigation, updateInvestigation, deleteInvestigation,
} from '../investigations';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const fakeInv = {
  investigationId: 1, claimId: 5, investigatorId: 2,
  startDate: '2026-03-01', endDate: '2026-03-15',
  findings: 'No fraud found.', status: 'COMPLETED' as any,
};

describe('investigations API', () => {
  beforeEach(() => jest.clearAllMocks());

  it('getAllInvestigations — returns array', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeInv] });
    const result = await getAllInvestigations();
    expect(mockApi.get).toHaveBeenCalledWith('/api/investigations');
    expect(result).toHaveLength(1);
  });

  it('getInvestigationById — GETs by id', async () => {
    mockApi.get.mockResolvedValueOnce({ data: fakeInv });
    const result = await getInvestigationById(1);
    expect(mockApi.get).toHaveBeenCalledWith('/api/investigations/1');
    expect(result.investigationId).toBe(1);
  });

  it('createInvestigation — POSTs payload', async () => {
    mockApi.post.mockResolvedValueOnce({ data: fakeInv });
    const result = await createInvestigation({ claimId: 5, investigatorId: 2, startDate: '2026-03-01', findings: '' } as any);
    expect(mockApi.post).toHaveBeenCalledWith('/api/investigations', expect.any(Object));
    expect(result.investigationId).toBe(1);
  });

  it('updateInvestigation — PUTs partial update', async () => {
    const updated = { ...fakeInv, findings: 'Fraud confirmed.' };
    mockApi.put.mockResolvedValueOnce({ data: updated });
    const result = await updateInvestigation(1, { findings: 'Fraud confirmed.' });
    expect(mockApi.put).toHaveBeenCalledWith('/api/investigations/1', { findings: 'Fraud confirmed.' });
    expect(result.findings).toBe('Fraud confirmed.');
  });

  it('deleteInvestigation — DELETEs by id', async () => {
    mockApi.delete.mockResolvedValueOnce({ data: undefined });
    await expect(deleteInvestigation(1)).resolves.toBeUndefined();
    expect(mockApi.delete).toHaveBeenCalledWith('/api/investigations/1');
  });

  it('propagates errors', async () => {
    mockApi.get.mockRejectedValueOnce({ response: { status: 500 } });
    await expect(getAllInvestigations()).rejects.toMatchObject({ response: { status: 500 } });
  });
});
