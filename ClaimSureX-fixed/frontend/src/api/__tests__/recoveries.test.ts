import {
  getAllRecoveries, getRecoveryById, createRecovery, updateRecovery, deleteRecovery,
} from '../recoveries';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const fakeRecovery = {
  recoveryId: 1, claimId: 7, amount: 3000,
  recoveryDate: '2026-04-15', source: 'SUBROGATION', status: 'COMPLETED' as any,
};

describe('recoveries API', () => {
  beforeEach(() => jest.clearAllMocks());

  it('getAllRecoveries — returns array', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeRecovery] });
    const result = await getAllRecoveries();
    expect(mockApi.get).toHaveBeenCalledWith('/api/recoveries');
    expect(result).toHaveLength(1);
  });

  it('getRecoveryById — GETs by id', async () => {
    mockApi.get.mockResolvedValueOnce({ data: fakeRecovery });
    const result = await getRecoveryById(1);
    expect(mockApi.get).toHaveBeenCalledWith('/api/recoveries/1');
    expect(result.recoveryId).toBe(1);
  });

  it('createRecovery — POSTs payload', async () => {
    mockApi.post.mockResolvedValueOnce({ data: fakeRecovery });
    const result = await createRecovery({ claimId: 7, amount: 3000, recoveryDate: '2026-04-15', source: 'SUBROGATION', status: 'PENDING' as any });
    expect(mockApi.post).toHaveBeenCalledWith('/api/recoveries', expect.any(Object));
    expect(result.recoveryId).toBe(1);
  });

  it('updateRecovery — PUTs partial update', async () => {
    mockApi.put.mockResolvedValueOnce({ data: { ...fakeRecovery, amount: 4000 } });
    const result = await updateRecovery(1, { amount: 4000 });
    expect(mockApi.put).toHaveBeenCalledWith('/api/recoveries/1', { amount: 4000 });
    expect(result.amount).toBe(4000);
  });

  it('deleteRecovery — DELETEs by id', async () => {
    mockApi.delete.mockResolvedValueOnce({ data: undefined });
    await expect(deleteRecovery(1)).resolves.toBeUndefined();
    expect(mockApi.delete).toHaveBeenCalledWith('/api/recoveries/1');
  });

  it('propagates errors', async () => {
    mockApi.get.mockRejectedValueOnce({ response: { status: 404 } });
    await expect(getRecoveryById(999)).rejects.toMatchObject({ response: { status: 404 } });
  });
});
