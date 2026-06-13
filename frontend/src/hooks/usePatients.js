import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { patientsApi } from '../api/patients.js';

export function usePatients(filters) {
  return useQuery({
    queryKey: ['patients', filters],
    queryFn: () => patientsApi.list(filters)
  });
}

export function usePatient(id) {
  return useQuery({
    queryKey: ['patient', id],
    queryFn: () => patientsApi.get(id),
    enabled: !!id
  });
}

export function usePatientMutations() {
  const queryClient = useQueryClient();
  const invalidate = () => queryClient.invalidateQueries({ queryKey: ['patients'] });
  return {
    create: useMutation({ mutationFn: patientsApi.create, onSuccess: invalidate }),
    update: useMutation({ mutationFn: ({ id, payload }) => patientsApi.update(id, payload), onSuccess: invalidate }),
    remove: useMutation({ mutationFn: patientsApi.remove, onSuccess: invalidate })
  };
}
