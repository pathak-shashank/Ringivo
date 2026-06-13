import { apiClient, pageParams } from './client.js';

export const missedCallsApi = {
  list: async ({ patientMobile, page, size, sort } = {}) =>
    (await apiClient.get('/api/missed-calls', {
      params: {
        ...pageParams({ page, size, sort }),
        ...(patientMobile ? { patientMobile } : {})
      }
    })).data,
  events: async (id) => (await apiClient.get(`/api/missed-calls/${id}/events`)).data,
  recover: async (id) => (await apiClient.patch(`/api/missed-calls/${id}/recover`)).data,
  simulateCallback: async (data) => (await apiClient.post('/api/missed-calls/simulate-callback', data)).data
};
