import api from './axiosConfig';
import { AssessmentRequest, AssessmentResponse } from '../types';

const toArr = (data: any): any[] =>
  Array.isArray(data) ? data : (data?.content ?? data?.data ?? data?.assessments ?? []);

export const getAllAssessments = (): Promise<AssessmentResponse[]> =>
  api.get('/api/assessments').then((r) => toArr(r.data));

export const getAssessmentById = (id: number): Promise<AssessmentResponse> =>
  api.get(`/api/assessments/${id}`).then((r) => r.data);

export const getAssessmentsByClaimId = (claimId: number): Promise<AssessmentResponse[]> =>
  api.get(`/api/assessments/claim/${claimId}`).then((r) => toArr(r.data));

export const createAssessment = (data: AssessmentRequest): Promise<AssessmentResponse> =>
  api.post('/api/assessments', data).then((r) => r.data);

export const updateAssessment = (id: number, data: AssessmentRequest): Promise<AssessmentResponse> =>
  api.put(`/api/assessments/${id}`, data).then((r) => r.data);

export const deleteAssessment = (id: number): Promise<string> =>
  api.delete(`/api/assessments/${id}`).then((r) => r.data);
