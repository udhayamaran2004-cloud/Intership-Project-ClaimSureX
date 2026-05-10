import api from './axiosConfig';
import { AdjudicationRequest, AdjudicationResponse } from '../types';

const toArr = (data: any): any[] =>
  Array.isArray(data) ? data : (data?.content ?? data?.data ?? data?.adjudications ?? []);

export const getAllAdjudications = (): Promise<AdjudicationResponse[]> =>
  api.get('/api/adjudications').then((r) => toArr(r.data));

export const getAdjudicationById = (id: number): Promise<AdjudicationResponse> =>
  api.get(`/api/adjudications/${id}`).then((r) => r.data);

export const getAdjudicationsByClaimId = (claimId: number): Promise<AdjudicationResponse[]> =>
  api.get(`/api/adjudications/claim/${claimId}`).then((r) => toArr(r.data));

export const createAdjudication = (data: AdjudicationRequest): Promise<AdjudicationResponse> =>
  api.post('/api/adjudications', data).then((r) => r.data);

export const updateAdjudication = (id: number, data: AdjudicationRequest): Promise<AdjudicationResponse> =>
  api.put(`/api/adjudications/${id}`, data).then((r) => r.data);

export const deleteAdjudication = (id: number): Promise<string> =>
  api.delete(`/api/adjudications/${id}`).then((r) => r.data);
