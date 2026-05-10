import axiosInstance from './axiosConfig';
import { ComplianceRecordRequest, ComplianceRecordResponse } from '../types';

export const getAllComplianceRecords = (): Promise<ComplianceRecordResponse[]> =>
  axiosInstance.get<ComplianceRecordResponse[]>('/api/compliance-records').then(r => r.data);

export const getComplianceRecordById = (id: number): Promise<ComplianceRecordResponse> =>
  axiosInstance.get<ComplianceRecordResponse>(`/api/compliance-records/${id}`).then(r => r.data);

export const createComplianceRecord = (dto: ComplianceRecordRequest): Promise<ComplianceRecordResponse> =>
  axiosInstance.post<ComplianceRecordResponse>('/api/compliance-records', dto).then(r => r.data);

export const deleteComplianceRecord = (id: number): Promise<void> =>
  axiosInstance.delete(`/api/compliance-records/${id}`).then(() => {});
