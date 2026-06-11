import { useQuery } from '@tanstack/react-query';
import { ivrApi } from '../api/ivr.js';

export function useIvrLogs(filters) {
  return useQuery({
    queryKey: ['ivr-logs', filters],
    queryFn: () => ivrApi.list(filters)
  });
}
