import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { appointmentsApi } from '../api/appointments.js';

export function useAppointments(filters) {
  return useQuery({
    queryKey: ['appointments', filters],
    queryFn: () => appointmentsApi.list(filters)
  });
}

export function useAppointment(id) {
  return useQuery({
    queryKey: ['appointment', id],
    queryFn: () => appointmentsApi.get(id),
    enabled: Boolean(id)
  });
}

export function useAvailableSlots(date) {
  return useQuery({
    queryKey: ['availableSlots', date],
    queryFn: () => appointmentsApi.availableSlots(date),
    enabled: Boolean(date)
  });
}

export function useAppointmentMutations() {
  const queryClient = useQueryClient();
  const invalidate = () => {
    queryClient.invalidateQueries({ queryKey: ['appointments'] });
    queryClient.invalidateQueries({ queryKey: ['dashboard'] });
    queryClient.invalidateQueries({ queryKey: ['conversations'] });
  };
  return {
    create: useMutation({ mutationFn: appointmentsApi.create, onSuccess: invalidate }),
    update: useMutation({ mutationFn: ({ id, payload }) => appointmentsApi.update(id, payload), onSuccess: invalidate }),
    reschedule: useMutation({ mutationFn: ({ id, payload }) => appointmentsApi.reschedule(id, payload), onSuccess: invalidate }),
    cancel: useMutation({ mutationFn: appointmentsApi.cancel, onSuccess: invalidate })
  };
}
