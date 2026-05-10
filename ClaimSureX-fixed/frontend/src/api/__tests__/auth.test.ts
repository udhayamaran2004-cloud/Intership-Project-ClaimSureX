import { login, register, logout, refreshToken, getUsers, deleteUser } from '../auth';
import api from '../axiosConfig';

jest.mock('../axiosConfig');

const mockApi = api as jest.Mocked<typeof api>;

describe('auth API client', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  describe('login()', () => {
    it('POSTs to /api/auth/login with username and password', async () => {
      mockApi.post.mockResolvedValueOnce({
        data: {
          accessToken: 'eyJabc.def.ghi',
          tokenType: 'Bearer',
          expiresIn: 86400,
          username: 'admin',
          name: 'System Administrator',
          role: 'ROLE_ADMIN',
        },
      });

      const result = await login({ username: 'admin', password: 'Admin@123' });

      expect(mockApi.post).toHaveBeenCalledWith('/api/auth/login', {
        username: 'admin',
        password: 'Admin@123',
      });
      expect(result.accessToken).toBe('eyJabc.def.ghi');
      expect(result.username).toBe('admin');
    });

    it('propagates errors from the server', async () => {
      mockApi.post.mockRejectedValueOnce({
        response: { status: 401, data: { message: 'Invalid credentials' } },
      });
      await expect(
        login({ username: 'admin', password: 'wrong' })
      ).rejects.toMatchObject({ response: { status: 401 } });
    });
  });

  describe('register()', () => {
    it('POSTs to /api/auth/register with the full payload including email', async () => {
      mockApi.post.mockResolvedValueOnce({
        data: {
          accessToken: 'eyJ.new.user',
          username: 'newuser',
          role: 'ROLE_CUSTOMER',
        },
      });

      const payload = {
        username: 'newuser',
        password: 'Pass@123',
        email: 'new@user.test',
        name: 'New User',
        phone: '+1 555 0099',
        role: 'ROLE_CUSTOMER',
      };
      const result = await register(payload);

      expect(mockApi.post).toHaveBeenCalledWith('/api/auth/register', payload);
      expect(result.username).toBe('newuser');
    });
  });

  describe('logout() — client-side stub', () => {
    it('resolves without making any HTTP call', async () => {
      const result = await logout('any-token');
      expect(mockApi.post).not.toHaveBeenCalled();
      expect(result).toMatchObject({ message: expect.any(String) });
    });
  });

  describe('refreshToken() — stub', () => {
    it('rejects since the gateway has no refresh endpoint', async () => {
      await expect(refreshToken('any-token')).rejects.toThrow(
        /Refresh not supported/i
      );
    });
  });

  describe('getUsers() — stub', () => {
    it('returns an empty array (gateway removed /auth/users)', async () => {
      const result = await getUsers();
      expect(Array.isArray(result)).toBe(true);
      expect(result).toHaveLength(0);
      expect(mockApi.get).not.toHaveBeenCalled();
    });
  });

  describe('deleteUser() — stub', () => {
    it('rejects since the gateway has no user-delete endpoint', async () => {
      await expect(deleteUser('someuser')).rejects.toThrow(
        /not supported/i
      );
    });
  });
});
