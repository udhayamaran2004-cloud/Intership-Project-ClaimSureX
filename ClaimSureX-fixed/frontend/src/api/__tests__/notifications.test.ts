import {
  getNotificationsByUserId, getUnreadByUserId,
  createNotification, updateNotificationStatus, deleteNotification,
} from '../notifications';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const fakeNote = {
  notificationId: 1, userId: 3, message: 'Claim approved',
  category: 'CLAIM', status: 'UNREAD', createdAt: '2026-04-01T10:00:00',
};

describe('notifications API', () => {
  beforeEach(() => jest.clearAllMocks());

  it('getNotificationsByUserId — GETs by userId', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeNote] });
    const result = await getNotificationsByUserId(3);
    expect(mockApi.get).toHaveBeenCalledWith('/api/notifications/user/3');
    expect(result).toHaveLength(1);
  });

  it('getNotificationsByUserId — handles notifications-wrapped response', async () => {
    mockApi.get.mockResolvedValueOnce({ data: { notifications: [fakeNote, fakeNote] } });
    const result = await getNotificationsByUserId(3);
    expect(result).toHaveLength(2);
  });

  it('getUnreadByUserId — GETs unread', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeNote] });
    const result = await getUnreadByUserId(3);
    expect(mockApi.get).toHaveBeenCalledWith('/api/notifications/user/3/unread');
    expect(result).toHaveLength(1);
  });

  it('createNotification — POSTs payload', async () => {
    mockApi.post.mockResolvedValueOnce({ data: fakeNote });
    const result = await createNotification({ userId: 3, message: 'Claim approved', category: 'CLAIM' as any });
    expect(mockApi.post).toHaveBeenCalledWith('/api/notifications', expect.any(Object));
    expect(result.notificationId).toBe(1);
  });

  it('updateNotificationStatus — PATCHes status', async () => {
    mockApi.patch.mockResolvedValueOnce({ data: { ...fakeNote, status: 'READ' } });
    const result = await updateNotificationStatus(1, 'READ');
    expect(mockApi.patch).toHaveBeenCalledWith('/api/notifications/1/status?status=READ');
    expect(result.status).toBe('READ');
  });

  it('deleteNotification — DELETEs by id', async () => {
    mockApi.delete.mockResolvedValueOnce({ data: undefined });
    await deleteNotification(1);
    expect(mockApi.delete).toHaveBeenCalledWith('/api/notifications/1');
  });

  it('propagates errors', async () => {
    mockApi.get.mockRejectedValueOnce({ response: { status: 403 } });
    await expect(getNotificationsByUserId(99)).rejects.toMatchObject({ response: { status: 403 } });
  });
});
