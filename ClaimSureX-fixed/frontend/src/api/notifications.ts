import api from './axiosConfig';
import { NotificationRequest, NotificationResponse } from '../types';

const toArray = (data: any): NotificationResponse[] =>
  Array.isArray(data) ? data : (data?.content ?? data?.notifications ?? data?.data ?? []);

export const getNotificationsByUserId = (userId: number): Promise<NotificationResponse[]> =>
  api.get(`/api/notifications/user/${userId}`).then((r) => toArray(r.data));

export const getUnreadByUserId = (userId: number): Promise<NotificationResponse[]> =>
  api.get(`/api/notifications/user/${userId}/unread`).then((r) => toArray(r.data));

export const createNotification = (data: NotificationRequest): Promise<NotificationResponse> =>
  api.post('/api/notifications', data).then((r) => r.data);

export const updateNotificationStatus = (id: number, status: string): Promise<NotificationResponse> =>
  api.patch(`/api/notifications/${id}/status?status=${status}`).then((r) => r.data);

export const deleteNotification = (id: number): Promise<void> =>
  api.delete(`/api/notifications/${id}`).then((r) => r.data);
