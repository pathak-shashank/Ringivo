import { apiClient, pageParams } from './client.js';

export const ivrApi = {
  list: async ({ page, size, sort } = {}) =>
    (await apiClient.get('/api/ivr-logs', { params: pageParams({ page, size, sort }) })).data
};
