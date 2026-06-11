import { apiClient } from './client.js';

export const authApi = {
  login: async (payload) => (await apiClient.post('/api/auth/login', payload)).data,
  register: async (payload) => (await apiClient.post('/api/auth/register', payload)).data,
  logout: async (refreshToken) => (await apiClient.post('/api/auth/logout', { refreshToken })).data,
  profile: async () => (await apiClient.get('/api/profile')).data
};


