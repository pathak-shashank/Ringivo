import { apiClient as client } from './client.js';

export const adminApi = {
  getStats: () => client.get('/api/admin/clinics/stats').then(r => r.data),
  getRevenue: () => client.get('/api/admin/clinics/revenue').then(r => r.data),
  getExpiringTrials: (days) => client.get(`/api/admin/clinics/expiring-trials?days=${days}`).then(r => r.data),
  
  listClinics: (params) => client.get('/api/admin/clinics', { params }).then(r => r.data),
  getClinic: (id) => client.get(`/api/admin/clinics/${id}`).then(r => r.data),
  activateClinic: (id) => client.post(`/api/admin/clinics/${id}/activate`).then(r => r.data),
  disableClinic: (id) => client.post(`/api/admin/clinics/${id}/disable`).then(r => r.data),
  impersonate: (id) => client.post(`/api/admin/clinics/${id}/impersonate`).then(r => r.data),
  
  listSubscriptions: () => client.get('/api/admin/subscriptions').then(r => r.data),
  updateSubscription: (clinicId, params) => client.put(`/api/admin/subscriptions/${clinicId}`, null, { params }).then(r => r.data),
  extendTrial: (clinicId, additionalDays) => client.post(`/api/admin/subscriptions/${clinicId}/extend-trial`, null, { params: { additionalDays } }).then(r => r.data),
  upgradeSubscription: (clinicId, params) => client.post(`/api/admin/subscriptions/${clinicId}/upgrade`, null, { params }).then(r => r.data),
  downgradeSubscription: (clinicId, params) => client.post(`/api/admin/subscriptions/${clinicId}/downgrade`, null, { params }).then(r => r.data),

  getClinicProfile: () => client.get('/api/clinic/profile').then(r => r.data),
  updateClinicProfile: (data) => client.put('/api/clinic/profile', data).then(r => r.data),
};
