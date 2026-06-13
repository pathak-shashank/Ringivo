import { apiClient, pageParams } from './client.js';

export const appointmentsApi = {
  list: async ({ date, patient, status, page, size, sort } = {}) =>
    (await apiClient.get('/api/appointments', {
      params: {
        ...pageParams({ page, size, sort }),
        ...(date ? { date } : {}),
        ...(patient ? { patient } : {}),
        ...(status ? { status } : {})
      }
    })).data,
  get: async (id) => (await apiClient.get(`/api/appointments/${id}`)).data,
  availableSlots: async (date) => (await apiClient.get('/api/appointments/available-slots', { params: { date } })).data,
  create: async (payload) => (await apiClient.post('/api/appointments', payload)).data,
  update: async (id, payload) => (await apiClient.put(`/api/appointments/${id}`, payload)).data,
  reschedule: async (id, payload) => (await apiClient.patch(`/api/appointments/${id}/reschedule`, payload)).data,
  cancel: async (id) => (await apiClient.patch(`/api/appointments/${id}/cancel`)).data
};
