import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { doctorAwayTimesApi } from '../api/doctorAwayTimes.js';

export function useDoctorAwayTimes() {
  return useQuery({
    queryKey: ['doctorAwayTimes'],
    queryFn: doctorAwayTimesApi.list
  });
}

export function useDoctorAwayTimeMutations() {
  const queryClient = useQueryClient();
  const invalidate = () => {
    queryClient.invalidateQueries({ queryKey: ['doctorAwayTimes'] });
    queryClient.invalidateQueries({ queryKey: ['availableSlots'] });
  };
  return {
    create: useMutation({ mutationFn: doctorAwayTimesApi.create, onSuccess: invalidate }),
    delete: useMutation({ mutationFn: doctorAwayTimesApi.delete, onSuccess: invalidate })
  };
}
