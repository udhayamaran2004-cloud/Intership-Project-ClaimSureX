import api from './axiosConfig';
import { ClaimRequest, ClaimResponse } from '../types';

const toArr = (data: any): any[] =>
  Array.isArray(data) ? data : (data?.content ?? data?.claims ?? data?.data ?? []);

export const getAllClaims = (): Promise<ClaimResponse[]> =>
  api.get('/api/fnol/claims').then((r) => toArr(r.data));

export const getClaimById = (id: number): Promise<ClaimResponse> =>
  api.get(`/api/fnol/claims/${id}`).then((r) => r.data);

export const getClaimsByPolicy = (policyId: number): Promise<ClaimResponse[]> =>
  api.get(`/api/fnol/claims/policy/${policyId}`).then((r) => toArr(r.data));

export const getClaimsByUser = (userId: number): Promise<ClaimResponse[]> =>
  api.get(`/api/fnol/claims/user/${userId}`).then((r) => toArr(r.data));

export const getClaimsByStatus = (status: string): Promise<ClaimResponse[]> =>
  api.get(`/api/fnol/claims/status/${status}`).then((r) => toArr(r.data));

export const fileClaim = (data: ClaimRequest): Promise<ClaimResponse> =>
  api.post('/api/fnol/claims', data).then((r) => r.data);

export const updateClaimStatus = (id: number, status: string): Promise<ClaimResponse> =>
  api.patch(`/api/fnol/claims/${id}/status?status=${status}`).then((r) => r.data);

export const deleteClaim = (id: number): Promise<void> =>
  api.delete(`/api/fnol/claims/${id}`).then((r) => r.data);
