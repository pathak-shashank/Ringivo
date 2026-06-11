import { apiClient } from './client.js';

export const dashboardApi = {
  get: async () => (await apiClient.get('/api/dashboard')).data
};
