import { apiClient } from './client.js';

export const doctorAwayTimesApi = {
  list: async () => (await apiClient.get('/api/doctor-away-times')).data,
  create: async (payload) => (await apiClient.post('/api/doctor-away-times', payload)).data,
  delete: async (id) => (await apiClient.delete(`/api/doctor-away-times/${id}`)).data
};
