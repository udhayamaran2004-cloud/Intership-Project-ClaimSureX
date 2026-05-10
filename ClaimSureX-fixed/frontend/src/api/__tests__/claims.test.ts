import {
  getAllClaims, getClaimById, getClaimsByPolicy, getClaimsByUser,
  getClaimsByStatus, fileClaim, updateClaimStatus, deleteClaim,
} from '../claims';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const fakeClaim = {
  claimId: 1, policyId: 10, userId: 3,
  incidentDate: '2026-03-01', description: 'Car accident',
  status: 'PENDING' as any, filedDate: '2026-03-02',
};

describe('claims API', () => {
  beforeEach(() => jest.clearAllMocks());

  it('getAllClaims — returns array', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeClaim] });
    const result = await getAllClaims();
    expect(mockApi.get).toHaveBeenCalledWith('/api/fnol/claims');
    expect(result).toHaveLength(1);
  });

  it('getAllClaims — handles claims-wrapped response', async () => {
    mockApi.get.mockResolvedValueOnce({ data: { claims: [fakeClaim] } });
    const result = await getAllClaims();
    expect(result).toHaveLength(1);
  });

  it('getClaimById — GETs by id', async () => {
    mockApi.get.mockResolvedValueOnce({ data: fakeClaim });
    const result = await getClaimById(1);
    expect(mockApi.get).toHaveBeenCalledWith('/api/fnol/claims/1');
    expect(result.claimId).toBe(1);
  });

  it('getClaimsByPolicy — GETs by policyId', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeClaim] });
    const result = await getClaimsByPolicy(10);
    expect(mockApi.get).toHaveBeenCalledWith('/api/fnol/claims/policy/10');
    expect(result).toHaveLength(1);
  });

  it('getClaimsByUser — GETs by userId', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeClaim] });
    const result = await getClaimsByUser(3);
    expect(mockApi.get).toHaveBeenCalledWith('/api/fnol/claims/user/3');
    expect(result).toHaveLength(1);
  });

  it('getClaimsByStatus — GETs by status', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeClaim] });
    const result = await getClaimsByStatus('PENDING');
    expect(mockApi.get).toHaveBeenCalledWith('/api/fnol/claims/status/PENDING');
    expect(result).toHaveLength(1);
  });

  it('fileClaim — POSTs new claim', async () => {
    mockApi.post.mockResolvedValueOnce({ data: fakeClaim });
    const result = await fileClaim({ policyId: 10, userId: 3, incidentDate: '2026-03-01', description: 'Accident' } as any);
    expect(mockApi.post).toHaveBeenCalledWith('/api/fnol/claims', expect.any(Object));
    expect(result.claimId).toBe(1);
  });

  it('updateClaimStatus — PATCHes status', async () => {
    mockApi.patch.mockResolvedValueOnce({ data: { ...fakeClaim, status: 'APPROVED' } });
    const result = await updateClaimStatus(1, 'APPROVED');
    expect(mockApi.patch).toHaveBeenCalledWith('/api/fnol/claims/1/status?status=APPROVED');
    expect(result.status).toBe('APPROVED');
  });

  it('deleteClaim — DELETEs by id', async () => {
    mockApi.delete.mockResolvedValueOnce({ data: undefined });
    await deleteClaim(1);
    expect(mockApi.delete).toHaveBeenCalledWith('/api/fnol/claims/1');
  });

  it('propagates errors', async () => {
    mockApi.get.mockRejectedValueOnce({ response: { status: 404 } });
    await expect(getClaimById(999)).rejects.toMatchObject({ response: { status: 404 } });
  });
});
