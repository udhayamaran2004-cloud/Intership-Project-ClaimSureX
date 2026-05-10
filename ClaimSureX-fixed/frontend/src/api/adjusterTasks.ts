import axiosInstance from './axiosConfig';
import { AdjusterTaskRequest, AdjusterTaskResponse } from '../types';

export const getAllAdjusterTasks = (): Promise<AdjusterTaskResponse[]> =>
  axiosInstance.get<AdjusterTaskResponse[]>('/api/adjuster-tasks').then(r => r.data);

export const getAdjusterTaskById = (id: number): Promise<AdjusterTaskResponse> =>
  axiosInstance.get<AdjusterTaskResponse>(`/api/adjuster-tasks/${id}`).then(r => r.data);

export const createAdjusterTask = (dto: AdjusterTaskRequest): Promise<AdjusterTaskResponse> =>
  axiosInstance.post<AdjusterTaskResponse>('/api/adjuster-tasks', dto).then(r => r.data);

export const updateAdjusterTask = (id: number, dto: Partial<AdjusterTaskRequest>): Promise<AdjusterTaskResponse> =>
  axiosInstance.put<AdjusterTaskResponse>(`/api/adjuster-tasks/${id}`, dto).then(r => r.data);

export const deleteAdjusterTask = (id: number): Promise<void> =>
  axiosInstance.delete(`/api/adjuster-tasks/${id}`).then(() => {});
