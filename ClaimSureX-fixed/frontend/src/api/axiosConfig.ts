import axios from 'axios';

// In development, setupProxy.js proxies /auth and /api to http://localhost:9999
// In production build, REACT_APP_API_BASE_URL should be set to the gateway URL
const BASE_URL = process.env.NODE_ENV === 'production'
  ? (process.env.REACT_APP_API_BASE_URL || 'http://localhost:9999')
  : '';

const api = axios.create({
  baseURL: BASE_URL,
  headers: {
    // Prevents browser from showing native Basic-Auth popup on 401 responses
    'X-Requested-With': 'XMLHttpRequest',
    // Ensure Spring Boot can deserialize JSON bodies on POST/PUT
    'Content-Type': 'application/json',
  },
});

// Attach JWT token to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken');
  if (token && config.headers) {
    config.headers['Authorization'] = `Bearer ${token}`;
  }
  return config;
});

// Handle 401 → redirect to login (but NOT for auth endpoints themselves)
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const requestUrl: string = error.config?.url || '';
    const isAuthEndpoint =
      requestUrl.includes('/auth/login') ||
      requestUrl.includes('/auth/register') ||
      requestUrl.includes('/auth/refresh') ||
      requestUrl.includes('/auth/logout');

    if (error.response && error.response.status === 401 && !isAuthEndpoint) {
      localStorage.clear();
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default api;
