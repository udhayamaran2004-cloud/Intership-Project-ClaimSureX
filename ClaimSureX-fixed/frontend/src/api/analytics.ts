import api from './axiosConfig';
import { ReportRequest, ReportResponse, NetworkSummaryResponse } from '../types';

const toArr = (data: any): any[] =>
  Array.isArray(data) ? data : (data?.content ?? data?.data ?? data?.reports ?? []);

export const getAllReports = (): Promise<ReportResponse[]> =>
  api.get('/api/analytics/reports').then((r) => toArr(r.data));

export const getReportById = (id: number): Promise<ReportResponse> =>
  api.get(`/api/analytics/reports/${id}`).then((r) => r.data);

export const createReport = (data: ReportRequest): Promise<ReportResponse> =>
  api.post('/api/analytics/reports', data).then((r) => r.data);

export const deleteReport = (id: number): Promise<void> =>
  api.delete(`/api/analytics/reports/${id}`).then((r) => r.data);

export const getNetworkSummary = (): Promise<NetworkSummaryResponse> =>
  api.get('/api/analytics/network/summary').then((r) => r.data);
