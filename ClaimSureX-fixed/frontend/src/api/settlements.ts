import api from './axiosConfig';
import { SettlementRequest, SettlementResponse } from '../types';

const toArr = (data: any): any[] =>
  Array.isArray(data) ? data : (data?.content ?? data?.data ?? data?.settlements ?? []);

export const getAllSettlements = (): Promise<SettlementResponse[]> =>
  api.get('/api/settlements').then((r) => toArr(r.data));

export const getSettlementById = (id: number): Promise<SettlementResponse> =>
  api.get(`/api/settlements/${id}`).then((r) => r.data);

export const getSettlementsByClaimId = (claimId: number): Promise<SettlementResponse[]> =>
  api.get(`/api/settlements/claim/${claimId}`).then((r) => toArr(r.data));

export const createSettlement = (data: SettlementRequest): Promise<SettlementResponse> =>
  api.post('/api/settlements', data).then((r) => r.data);

export const updateSettlement = (id: number, data: SettlementRequest): Promise<SettlementResponse> =>
  api.put(`/api/settlements/${id}`, data).then((r) => r.data);

export const deleteSettlement = (id: number): Promise<string> =>
  api.delete(`/api/settlements/${id}`).then((r) => r.data);
