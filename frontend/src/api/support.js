import { apiClient } from './client.js';

export const supportApi = {
  submit: async (payload) => (await apiClient.post('/api/support', payload)).data
};
