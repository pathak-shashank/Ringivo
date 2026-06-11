import { apiClient, pageParams } from './client.js';

export const patientsApi = {
  list: async ({ query, page, size, sort } = {}) =>
    (await apiClient.get('/api/patients', {
      params: { ...pageParams({ page, size, sort }), ...(query ? { query } : {}) }
    })).data,
  get: async (id) => (await apiClient.get(`/api/patients/${id}`)).data,
  create: async (payload) => (await apiClient.post('/api/patients', payload)).data,
  update: async (id, payload) => (await apiClient.put(`/api/patients/${id}`, payload)).data,
  remove: async (id) => (await apiClient.delete(`/api/patients/${id}`)).data
};
