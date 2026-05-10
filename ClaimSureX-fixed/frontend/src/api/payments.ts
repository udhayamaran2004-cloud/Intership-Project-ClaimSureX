import axiosInstance from './axiosConfig';
import { PaymentRequest, PaymentResponse } from '../types';

export const getAllPayments = (): Promise<PaymentResponse[]> =>
  axiosInstance.get<PaymentResponse[]>('/api/payments').then(r => r.data);

export const getPaymentById = (id: number): Promise<PaymentResponse> =>
  axiosInstance.get<PaymentResponse>(`/api/payments/${id}`).then(r => r.data);

export const createPayment = (dto: PaymentRequest): Promise<PaymentResponse> =>
  axiosInstance.post<PaymentResponse>('/api/payments', dto).then(r => r.data);

export const updatePayment = (id: number, dto: Partial<PaymentRequest>): Promise<PaymentResponse> =>
  axiosInstance.put<PaymentResponse>(`/api/payments/${id}`, dto).then(r => r.data);

export const deletePayment = (id: number): Promise<void> =>
  axiosInstance.delete(`/api/payments/${id}`).then(() => {});
