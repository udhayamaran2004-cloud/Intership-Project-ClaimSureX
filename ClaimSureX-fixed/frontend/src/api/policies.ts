import api from './axiosConfig';
import { PolicyRequest, PolicyResponse, CoverageRequest, CoverageResponse } from '../types';

const toArr = (data: any): any[] =>
  Array.isArray(data) ? data : (data?.content ?? data?.data ?? data?.policies ?? data?.coverages ?? []);

// ── Policies ──────────────────────────────────────────────────────────────────
export const getAllPolicies = (): Promise<PolicyResponse[]> =>
  api.get('/api/policies').then((r) => toArr(r.data));

export const getPolicyById = (id: number): Promise<PolicyResponse> =>
  api.get(`/api/policies/${id}`).then((r) => r.data);

export const getPoliciesByCustomer = (customerId: number): Promise<PolicyResponse[]> =>
  api.get(`/api/policies/customer/${customerId}`).then((r) => toArr(r.data));

export const createPolicy = (data: PolicyRequest): Promise<PolicyResponse> =>
  api.post('/api/policies', data).then((r) => r.data);

export const updatePolicy = (id: number, data: PolicyRequest): Promise<PolicyResponse> =>
  api.put(`/api/policies/${id}`, data).then((r) => r.data);

export const updatePolicyStatus = (id: number, status: string): Promise<PolicyResponse> =>
  api.patch(`/api/policies/${id}/status`, { status }).then((r) => r.data);

export const deletePolicy = (id: number): Promise<void> =>
  api.delete(`/api/policies/${id}`).then((r) => r.data);

// ── Coverages ─────────────────────────────────────────────────────────────────
export const getAllCoverages = (): Promise<CoverageResponse[]> =>
  api.get('/api/coverages').then((r) => toArr(r.data));

export const getCoveragesByPolicy = (policyId: number): Promise<CoverageResponse[]> =>
  api.get(`/api/coverages/policy/${policyId}`).then((r) => toArr(r.data));

export const createCoverage = (data: CoverageRequest): Promise<CoverageResponse> =>
  api.post('/api/coverages', data).then((r) => r.data);

export const updateCoverage = (id: number, data: CoverageRequest): Promise<CoverageResponse> =>
  api.put(`/api/coverages/${id}`, data).then((r) => r.data);

export const deleteCoverage = (id: number): Promise<void> =>
  api.delete(`/api/coverages/${id}`).then((r) => r.data);
