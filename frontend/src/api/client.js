import axios from 'axios';
import { tokenStore } from './tokenStore.js';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
});

apiClient.interceptors.request.use((config) => {
  console.log(`[DEBUG_LOG] API Request: ${config.method.toUpperCase()} ${config.url}`, config);
  const token = tokenStore.getAccessToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    console.error('[DEBUG_LOG] API Error:', error);
    if (!error.response) {
      // Network error (no response received)
      console.error('[DEBUG_LOG] Network Error Details:', {
        message: error.message,
        code: error.code,
        config: error.config
      });
      return Promise.reject({
        ...error,
        message: `Network error: Please check if the backend is running and reachable at ${error.config?.baseURL}. Error: ${error.message}`
      });
    }
    const originalRequest = error.config;
    if (error.response?.status === 401 && !originalRequest?._retry && tokenStore.getRefreshToken()) {
      originalRequest._retry = true;
      try {
        const response = await axios.post(`${API_BASE_URL}/api/auth/refresh`, {
          refreshToken: tokenStore.getRefreshToken()
        });
        tokenStore.setSession(response.data);
        originalRequest.headers.Authorization = `Bearer ${response.data.accessToken}`;
        return apiClient(originalRequest);
      } catch (refreshError) {
        tokenStore.clear();
        window.location.assign('/login');
        return Promise.reject(refreshError);
      }
    }
    return Promise.reject(error);
  }
);

export function pageParams({ page = 0, size = 10, sort } = {}) {
  return { page, size, ...(sort ? { sort } : {}) };
}
