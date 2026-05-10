import {
  getAllAdjudications, getAdjudicationById, getAdjudicationsByClaimId,
  createAdjudication, updateAdjudication, deleteAdjudication,
} from '../adjudications';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const fakeAdj = {
  adjudicationId: 1, claimId: 10, adjudicatorId: 2,
  decision: 'APPROVED', adjudicationDate: '2026-03-01',
  comments: 'All checks passed.', settlementAmount: 5000,
};

describe('adjudications API', () => {
  beforeEach(() => jest.clearAllMocks());

  it('getAllAdjudications — returns array from data', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeAdj] });
    const result = await getAllAdjudications();
    expect(mockApi.get).toHaveBeenCalledWith('/api/adjudications');
    expect(result).toHaveLength(1);
  });

  it('getAllAdjudications — handles content-wrapped response', async () => {
    mockApi.get.mockResolvedValueOnce({ data: { content: [fakeAdj, fakeAdj] } });
    const result = await getAllAdjudications();
    expect(result).toHaveLength(2);
  });

  it('getAdjudicationById — GETs by id', async () => {
    mockApi.get.mockResolvedValueOnce({ data: fakeAdj });
    const result = await getAdjudicationById(1);
    expect(mockApi.get).toHaveBeenCalledWith('/api/adjudications/1');
    expect(result.adjudicationId).toBe(1);
  });

  it('getAdjudicationsByClaimId — GETs by claimId', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeAdj] });
    const result = await getAdjudicationsByClaimId(10);
    expect(mockApi.get).toHaveBeenCalledWith('/api/adjudications/claim/10');
    expect(result).toHaveLength(1);
  });

  it('createAdjudication — POSTs and returns created record', async () => {
    mockApi.post.mockResolvedValueOnce({ data: fakeAdj });
    const payload = { claimId: 10, adjudicatorId: 2, decision: 'APPROVED' as any, adjudicationDate: '2026-03-01', comments: '', settlementAmount: 5000 };
    const result = await createAdjudication(payload);
    expect(mockApi.post).toHaveBeenCalledWith('/api/adjudications', payload);
    expect(result.decision).toBe('APPROVED');
  });

  it('updateAdjudication — PUTs and returns updated record', async () => {
    const updated = { ...fakeAdj, decision: 'DENIED' as any };
    mockApi.put.mockResolvedValueOnce({ data: updated });
    const result = await updateAdjudication(1, updated);
    expect(mockApi.put).toHaveBeenCalledWith('/api/adjudications/1', updated);
    expect(result.decision).toBe('DENIED');
  });

  it('deleteAdjudication — DELETEs by id', async () => {
    mockApi.delete.mockResolvedValueOnce({ data: 'Deleted' });
    const result = await deleteAdjudication(1);
    expect(mockApi.delete).toHaveBeenCalledWith('/api/adjudications/1');
    expect(result).toBe('Deleted');
  });

  it('getAllAdjudications — propagates errors', async () => {
    mockApi.get.mockRejectedValueOnce({ response: { status: 500 } });
    await expect(getAllAdjudications()).rejects.toMatchObject({ response: { status: 500 } });
  });
});
