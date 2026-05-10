import axiosInstance from './axiosConfig';
import { RecoveryRequest, RecoveryResponse } from '../types';

export const getAllRecoveries = (): Promise<RecoveryResponse[]> =>
  axiosInstance.get<RecoveryResponse[]>('/api/recoveries').then(r => r.data);

export const getRecoveryById = (id: number): Promise<RecoveryResponse> =>
  axiosInstance.get<RecoveryResponse>(`/api/recoveries/${id}`).then(r => r.data);

export const createRecovery = (dto: RecoveryRequest): Promise<RecoveryResponse> =>
  axiosInstance.post<RecoveryResponse>('/api/recoveries', dto).then(r => r.data);

export const updateRecovery = (id: number, dto: Partial<RecoveryRequest>): Promise<RecoveryResponse> =>
  axiosInstance.put<RecoveryResponse>(`/api/recoveries/${id}`, dto).then(r => r.data);

export const deleteRecovery = (id: number): Promise<void> =>
  axiosInstance.delete(`/api/recoveries/${id}`).then(() => {});
