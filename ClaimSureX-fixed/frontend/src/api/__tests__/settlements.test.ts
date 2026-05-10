import {
  getAllSettlements, getSettlementById, getSettlementsByClaimId,
  createSettlement, updateSettlement, deleteSettlement,
} from '../settlements';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const fakeSettlement = {
  settlementId: 1, claimId: 8, adjudicationId: 3,
  amount: 15000, settlementDate: '2026-04-20', status: 'APPROVED' as any,
};

describe('settlements API', () => {
  beforeEach(() => jest.clearAllMocks());

  it('getAllSettlements — returns array', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeSettlement] });
    const result = await getAllSettlements();
    expect(mockApi.get).toHaveBeenCalledWith('/api/settlements');
    expect(result).toHaveLength(1);
  });

  it('getAllSettlements — handles settlements-wrapped response', async () => {
    mockApi.get.mockResolvedValueOnce({ data: { settlements: [fakeSettlement] } });
    const result = await getAllSettlements();
    expect(result).toHaveLength(1);
  });

  it('getSettlementById — GETs by id', async () => {
    mockApi.get.mockResolvedValueOnce({ data: fakeSettlement });
    const result = await getSettlementById(1);
    expect(mockApi.get).toHaveBeenCalledWith('/api/settlements/1');
    expect(result.settlementId).toBe(1);
  });

  it('getSettlementsByClaimId — GETs by claimId', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeSettlement] });
    const result = await getSettlementsByClaimId(8);
    expect(mockApi.get).toHaveBeenCalledWith('/api/settlements/claim/8');
    expect(result).toHaveLength(1);
  });

  it('createSettlement — POSTs payload', async () => {
    mockApi.post.mockResolvedValueOnce({ data: fakeSettlement });
    const result = await createSettlement({ claimId: 8, adjudicationId: 3, amount: 15000, settlementDate: '2026-04-20', status: 'PENDING' as any });
    expect(mockApi.post).toHaveBeenCalledWith('/api/settlements', expect.any(Object));
    expect(result.settlementId).toBe(1);
  });

  it('updateSettlement — PUTs update', async () => {
    const updated = { ...fakeSettlement, amount: 20000 };
    mockApi.put.mockResolvedValueOnce({ data: updated });
    const result = await updateSettlement(1, updated);
    expect(mockApi.put).toHaveBeenCalledWith('/api/settlements/1', updated);
    expect(result.amount).toBe(20000);
  });

  it('deleteSettlement — DELETEs by id', async () => {
    mockApi.delete.mockResolvedValueOnce({ data: 'Deleted' });
    const result = await deleteSettlement(1);
    expect(mockApi.delete).toHaveBeenCalledWith('/api/settlements/1');
    expect(result).toBe('Deleted');
  });

  it('propagates errors', async () => {
    mockApi.post.mockRejectedValueOnce({ response: { status: 422 } });
    await expect(createSettlement({} as any)).rejects.toMatchObject({ response: { status: 422 } });
  });
});
