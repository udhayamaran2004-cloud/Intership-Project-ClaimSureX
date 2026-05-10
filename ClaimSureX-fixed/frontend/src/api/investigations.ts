import axiosInstance from './axiosConfig';
import { InvestigationRequest, InvestigationResponse } from '../types';

export const getAllInvestigations = (): Promise<InvestigationResponse[]> =>
  axiosInstance.get<InvestigationResponse[]>('/api/investigations').then(r => r.data);

export const getInvestigationById = (id: number): Promise<InvestigationResponse> =>
  axiosInstance.get<InvestigationResponse>(`/api/investigations/${id}`).then(r => r.data);

export const createInvestigation = (dto: InvestigationRequest): Promise<InvestigationResponse> =>
  axiosInstance.post<InvestigationResponse>('/api/investigations', dto).then(r => r.data);

export const updateInvestigation = (id: number, dto: Partial<InvestigationRequest>): Promise<InvestigationResponse> =>
  axiosInstance.put<InvestigationResponse>(`/api/investigations/${id}`, dto).then(r => r.data);

export const deleteInvestigation = (id: number): Promise<void> =>
  axiosInstance.delete(`/api/investigations/${id}`).then(() => {});
