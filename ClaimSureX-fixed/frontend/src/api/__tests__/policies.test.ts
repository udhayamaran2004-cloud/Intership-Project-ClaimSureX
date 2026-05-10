import {
  getAllPolicies,
  getPolicyById,
  getPoliciesByCustomer,
  createPolicy,
  updatePolicy,
  deletePolicy,
  getCoveragesByPolicy,
} from '../policies';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const fakePolicies = [
  { policyId: 1, policyNumber: 'POL-AUTO-001', customerId: 6, productType: 'AUTO', effectiveDate: '2026-01-01', expiryDate: '2027-12-31', status: 'ACTIVE', coverages: [] },
  { policyId: 2, policyNumber: 'POL-HOME-001', customerId: 6, productType: 'HOME', effectiveDate: '2025-08-01', expiryDate: '2027-07-31', status: 'ACTIVE', coverages: [] },
];

describe('policies API client', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('getAllPolicies hits /api/policies and unwraps array data', async () => {
    mockApi.get.mockResolvedValueOnce({ data: fakePolicies });
    const result = await getAllPolicies();
    expect(mockApi.get).toHaveBeenCalledWith('/api/policies');
    expect(result).toHaveLength(2);
    expect(result[0].policyNumber).toBe('POL-AUTO-001');
  });

  it('getAllPolicies handles paginated/wrapped response shape', async () => {
    // Backend may sometimes return { content: [...] } from Spring Page
    mockApi.get.mockResolvedValueOnce({ data: { content: fakePolicies } });
    const result = await getAllPolicies();
    expect(result).toHaveLength(2);
  });

  it('getAllPolicies returns empty array when API returns null/undefined', async () => {
    mockApi.get.mockResolvedValueOnce({ data: null });
    const result = await getAllPolicies();
    expect(result).toEqual([]);
  });

  it('getPolicyById hits /api/policies/{id}', async () => {
    mockApi.get.mockResolvedValueOnce({ data: fakePolicies[0] });
    const result = await getPolicyById(1);
    expect(mockApi.get).toHaveBeenCalledWith('/api/policies/1');
    expect(result.policyId).toBe(1);
  });

  it('getPoliciesByCustomer hits /api/policies/customer/{customerId}', async () => {
    mockApi.get.mockResolvedValueOnce({ data: fakePolicies });
    const result = await getPoliciesByCustomer(6);
    expect(mockApi.get).toHaveBeenCalledWith('/api/policies/customer/6');
    expect(result).toHaveLength(2);
    expect(result.every((p) => p.customerId === 6)).toBe(true);
  });

  it('createPolicy POSTs to /api/policies with the request body', async () => {
    const newPolicy = { policyNumber: 'POL-X', customerId: 7, productType: 'AUTO' as const, effectiveDate: '2026-01-01', expiryDate: '2027-01-01', status: 'ACTIVE' as const };
    mockApi.post.mockResolvedValueOnce({ data: { ...newPolicy, policyId: 99 } });
    const result = await createPolicy(newPolicy);
    expect(mockApi.post).toHaveBeenCalledWith('/api/policies', newPolicy);
    expect(result.policyId).toBe(99);
  });

  it('updatePolicy PUTs to /api/policies/{id}', async () => {
    const updates = { policyNumber: 'POL-X', customerId: 7, productType: 'AUTO' as const, effectiveDate: '2026-01-01', expiryDate: '2028-01-01', status: 'ACTIVE' as const };
    mockApi.put.mockResolvedValueOnce({ data: { ...updates, policyId: 99 } });
    await updatePolicy(99, updates);
    expect(mockApi.put).toHaveBeenCalledWith('/api/policies/99', updates);
  });

  it('deletePolicy DELETEs to /api/policies/{id}', async () => {
    mockApi.delete.mockResolvedValueOnce({ data: undefined });
    await deletePolicy(99);
    expect(mockApi.delete).toHaveBeenCalledWith('/api/policies/99');
  });

  it('getCoveragesByPolicy hits /api/coverages/policy/{policyId}', async () => {
    const coverages = [{ coverageId: 1, policyId: 1, coverageType: 'Comprehensive', limitAmount: 500000, deductible: 10000, exclusionsJson: '{}' }];
    mockApi.get.mockResolvedValueOnce({ data: coverages });
    const result = await getCoveragesByPolicy(1);
    expect(mockApi.get).toHaveBeenCalledWith('/api/coverages/policy/1');
    expect(result).toHaveLength(1);
  });
});
