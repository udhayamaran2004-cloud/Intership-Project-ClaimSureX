import {
  getAuditLogs,
  getAuditLogsByUser,
  getAuditLogsByAction,
  getAuditLogsByDateRange,
} from '../audit';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const samplePage = {
  content: [
    { auditId: 1, userId: 1, username: 'admin', action: 'LOGIN_SUCCESS', resource: '/api/auth/login', timestamp: '2026-04-25T09:00:00', metadata: null },
  ],
  totalElements: 1,
  totalPages: 1,
  size: 50,
  number: 0,
  numberOfElements: 1,
};

describe('audit API client', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('getAuditLogs uses default page=0 and size=50', async () => {
    mockApi.get.mockResolvedValueOnce({ data: samplePage });
    await getAuditLogs();
    expect(mockApi.get).toHaveBeenCalledWith('/api/audit/logs?page=0&size=50');
  });

  it('getAuditLogs honours custom pagination', async () => {
    mockApi.get.mockResolvedValueOnce({ data: samplePage });
    await getAuditLogs(2, 25);
    expect(mockApi.get).toHaveBeenCalledWith('/api/audit/logs?page=2&size=25');
  });

  it('getAuditLogsByUser URL-encodes the username', async () => {
    mockApi.get.mockResolvedValueOnce({ data: samplePage });
    await getAuditLogsByUser('user with spaces');
    expect(mockApi.get).toHaveBeenCalledWith(
      '/api/audit/logs/user/user%20with%20spaces?page=0&size=50'
    );
  });

  it('getAuditLogsByAction targets the action endpoint', async () => {
    mockApi.get.mockResolvedValueOnce({ data: samplePage });
    await getAuditLogsByAction('LOGIN_SUCCESS', 0, 100);
    expect(mockApi.get).toHaveBeenCalledWith(
      '/api/audit/logs/action/LOGIN_SUCCESS?page=0&size=100'
    );
  });

  it('getAuditLogsByDateRange URL-encodes from/to and includes pagination', async () => {
    mockApi.get.mockResolvedValueOnce({ data: samplePage });
    await getAuditLogsByDateRange('2026-01-01T00:00:00', '2026-12-31T23:59:59');
    const call = mockApi.get.mock.calls[0][0];
    expect(call).toContain('/api/audit/logs/range');
    expect(call).toContain('from=2026-01-01T00%3A00%3A00');
    expect(call).toContain('to=2026-12-31T23%3A59%3A59');
    expect(call).toContain('page=0');
    expect(call).toContain('size=50');
  });

  it('all functions return the parsed page object verbatim', async () => {
    mockApi.get.mockResolvedValue({ data: samplePage });
    const a = await getAuditLogs();
    expect(a.content).toHaveLength(1);
    expect(a.totalElements).toBe(1);
    expect(a.content[0].action).toBe('LOGIN_SUCCESS');
  });
});
