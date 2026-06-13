import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import * as conversationsApi from '../api/conversations.js';

export function useConversations(filters) {
  return useQuery({
    queryKey: ['conversations', filters],
    queryFn: () => conversationsApi.getConversations(filters)
  });
}

export function useConversation(id) {
  return useQuery({
    queryKey: ['conversation', id],
    queryFn: () => conversationsApi.getConversation(id),
    enabled: !!id
  });
}

export function usePatientConversationHistory(patientId) {
  return useQuery({
    queryKey: ['patient-conversation-history', patientId],
    queryFn: () => conversationsApi.getPatientConversationHistory(patientId),
    enabled: !!patientId
  });
}

export function usePatientTimeline(patientId) {
  return useQuery({
    queryKey: ['patient-timeline', patientId],
    queryFn: () => conversationsApi.getPatientTimeline(patientId),
    enabled: !!patientId
  });
}

export function useMessages(id, filters) {
  return useQuery({
    queryKey: ['messages', id, filters],
    queryFn: () => conversationsApi.getMessages(id, filters),
    enabled: !!id
  });
}

export function useConversationSummary() {
  return useQuery({
    queryKey: ['conversation-summary'],
    queryFn: () => conversationsApi.getSummary(),
    refetchInterval: 30000 // Refetch every 30 seconds
  });
}

export function useConversationMutations() {
  const queryClient = useQueryClient();
  const invalidate = (id) => {
    queryClient.invalidateQueries({ queryKey: ['conversations'] });
    if (id) {
      queryClient.invalidateQueries({ queryKey: ['conversation', id] });
      queryClient.invalidateQueries({ queryKey: ['messages', id] });
    }
  };

  return {
    sendMessage: useMutation({
      mutationFn: ({ id, message }) => conversationsApi.sendMessage(id, message),
      onSuccess: (_, variables) => invalidate(variables.id)
    }),
    sendSystemMessage: useMutation({
      mutationFn: ({ id, message }) => conversationsApi.sendSystemMessage(id, message),
      onSuccess: (_, variables) => invalidate(variables.id)
    }),
    openByPatient: useMutation({
      mutationFn: ({ patientId, type = 'WHATSAPP', source = 'patient_page' }) =>
        conversationsApi.getOrCreateConversationByPatient(patientId, { type, source }),
      onSuccess: (conversation) => invalidate(conversation.id)
    }),
    assign: useMutation({
      mutationFn: ({ id, userId }) => conversationsApi.assignConversation(id, userId),
      onSuccess: (_, variables) => invalidate(variables.id)
    }),
    close: useMutation({
      mutationFn: (id) => conversationsApi.closeConversation(id),
      onSuccess: (_, id) => invalidate(id)
    }),
    reopen: useMutation({
      mutationFn: (id) => conversationsApi.reopenConversation(id),
      onSuccess: (_, id) => invalidate(id)
    }),
    markAsRead: useMutation({
      mutationFn: (id) => conversationsApi.markAsRead(id),
      onSuccess: (_, id) => invalidate(id)
    })
  };
}
