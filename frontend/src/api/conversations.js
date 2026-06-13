import { apiClient as client } from './client.js';

export const getConversations = async (params) => {
  const response = await client.get('/api/conversations', { params });
  return response.data;
};

export const getConversation = async (id) => {
  const response = await client.get(`/api/conversations/${id}`);
  return response.data;
};

export const getOrCreateConversationByPatient = async (patientId, params) => {
  const response = await client.get(`/api/conversations/patient/${patientId}`, { params });
  return response.data;
};

export const getPatientConversationHistory = async (patientId) => {
  const response = await client.get(`/api/conversations/patient/${patientId}/history`);
  return response.data;
};

export const getPatientTimeline = async (patientId) => {
  const response = await client.get(`/api/conversations/patient/${patientId}/timeline`);
  return response.data;
};

export const getMessages = async (id, params) => {
  const response = await client.get(`/api/conversations/${id}/messages`, { params });
  return response.data;
};

export const sendMessage = async (id, message) => {
  const response = await client.post(`/api/conversations/${id}/messages`, { message });
  return response.data;
};

export const sendSystemMessage = async (id, message) => {
  const response = await client.post(`/api/conversations/${id}/system-messages`, { message });
  return response.data;
};

export const assignConversation = async (id, userId) => {
  await client.post(`/api/conversations/${id}/assign`, { userId });
};

export const closeConversation = async (id) => {
  await client.post(`/api/conversations/${id}/close`);
};

export const reopenConversation = async (id) => {
  await client.post(`/api/conversations/${id}/reopen`);
};

export const markAsRead = async (id) => {
  await client.post(`/api/conversations/${id}/read`);
};

export const getSummary = async () => {
  const response = await client.get('/api/conversations/summary');
  return response.data;
};
