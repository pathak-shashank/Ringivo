import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { missedCallsApi } from '../api/missedCalls.js';

export function useMissedCalls(filters) {
  return useQuery({
    queryKey: ['missed-calls', filters],
    queryFn: () => missedCallsApi.list(filters)
  });
}

export function useMissedCallEvents(id) {
  return useQuery({
    queryKey: ['missed-call-events', id],
    queryFn: () => missedCallsApi.events(id),
    enabled: Boolean(id)
  });
}

export function useRecoverMissedCall() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: missedCallsApi.recover,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['missed-calls'] });
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
    }
  });
}

export function useSimulateCallback() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: missedCallsApi.simulateCallback,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['missed-calls'] });
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
    }
  });
}
