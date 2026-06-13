import { apiClient } from './client.js';

export const settingsApi = {
  clinic: async () => (await apiClient.get('/api/settings/clinic')).data,
  get: async () => (await apiClient.get('/api/settings')).data,
  update: async (payload) => (await apiClient.put('/api/settings', payload)).data,
  whatsapp: async () => (await apiClient.get('/api/settings/whatsapp')).data,
  updateWhatsapp: async (payload) => (await apiClient.put('/api/settings/whatsapp', payload)).data
};
