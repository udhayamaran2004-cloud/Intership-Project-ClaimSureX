import {
  getAllPayments, getPaymentById, createPayment, updatePayment, deletePayment,
} from '../payments';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const fakePayment = {
  paymentId: 1, settlementId: 5, amount: 10000,
  paymentDate: '2026-04-10', method: 'BANK_TRANSFER', status: 'COMPLETED' as any,
};

describe('payments API', () => {
  beforeEach(() => jest.clearAllMocks());

  it('getAllPayments — returns array', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakePayment] });
    const result = await getAllPayments();
    expect(mockApi.get).toHaveBeenCalledWith('/api/payments');
    expect(result).toHaveLength(1);
  });

  it('getPaymentById — GETs by id', async () => {
    mockApi.get.mockResolvedValueOnce({ data: fakePayment });
    const result = await getPaymentById(1);
    expect(mockApi.get).toHaveBeenCalledWith('/api/payments/1');
    expect(result.paymentId).toBe(1);
  });

  it('createPayment — POSTs payload', async () => {
    mockApi.post.mockResolvedValueOnce({ data: fakePayment });
    const result = await createPayment({ settlementId: 5, amount: 10000, paymentDate: '2026-04-10', method: 'BANK_TRANSFER', status: 'PENDING' as any });
    expect(mockApi.post).toHaveBeenCalledWith('/api/payments', expect.any(Object));
    expect(result.paymentId).toBe(1);
  });

  it('updatePayment — PUTs partial update', async () => {
    mockApi.put.mockResolvedValueOnce({ data: { ...fakePayment, status: 'FAILED' as any } });
    const result = await updatePayment(1, { status: 'FAILED' as any });
    expect(mockApi.put).toHaveBeenCalledWith('/api/payments/1', { status: 'FAILED' });
    expect(result.status).toBe('FAILED');
  });

  it('deletePayment — DELETEs by id', async () => {
    mockApi.delete.mockResolvedValueOnce({ data: undefined });
    await expect(deletePayment(1)).resolves.toBeUndefined();
    expect(mockApi.delete).toHaveBeenCalledWith('/api/payments/1');
  });

  it('propagates errors', async () => {
    mockApi.post.mockRejectedValueOnce({ response: { status: 400 } });
    await expect(createPayment({} as any)).rejects.toMatchObject({ response: { status: 400 } });
  });
});
