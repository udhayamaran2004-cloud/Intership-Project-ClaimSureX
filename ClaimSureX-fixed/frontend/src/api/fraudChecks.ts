import api from './axiosConfig';
import { FraudCheckRequest, FraudCheckResponse } from '../types';

const toArr = (data: any): any[] =>
  Array.isArray(data) ? data : (data?.content ?? data?.data ?? data?.fraudChecks ?? []);

export const getAllFraudChecks = (): Promise<FraudCheckResponse[]> =>
  api.get('/api/fraud-checks').then((r) => toArr(r.data));

export const getFraudCheckById = (id: number): Promise<FraudCheckResponse> =>
  api.get(`/api/fraud-checks/${id}`).then((r) => r.data);

export const getFraudChecksByClaimId = (claimId: number): Promise<FraudCheckResponse[]> =>
  api.get(`/api/fraud-checks/claim/${claimId}`).then((r) => toArr(r.data));

export const createFraudCheck = (data: FraudCheckRequest): Promise<FraudCheckResponse> =>
  api.post('/api/fraud-checks', data).then((r) => r.data);

export const updateFraudCheck = (id: number, data: FraudCheckRequest): Promise<FraudCheckResponse> =>
  api.put(`/api/fraud-checks/${id}`, data).then((r) => r.data);

export const deleteFraudCheck = (id: number): Promise<string> =>
  api.delete(`/api/fraud-checks/${id}`).then((r) => r.data);
