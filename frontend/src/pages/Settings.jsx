import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import {
  Box,
  Button,
  Card,
  CardContent,
  Grid2,
  LinearProgress,
  Stack,
  TextField,
  Typography
} from '@mui/material';
import { Save } from '@mui/icons-material';
import { settingsApi } from '../api/settings.js';

export default function Settings() {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const clinic = useQuery({ queryKey: ['clinic'], queryFn: settingsApi.clinic });
  const settings = useQuery({ queryKey: ['settings'], queryFn: settingsApi.get });
  const update = useMutation({
    mutationFn: settingsApi.update,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['settings'] });
      enqueueSnackbar('Settings updated', { variant: 'success' });
    },
    onError: (error) => enqueueSnackbar(error.response?.data?.message || 'Unable to update settings', { variant: 'error' })
  });
  const { register, handleSubmit, reset } = useForm();

  useEffect(() => {
    if (settings.data) {
      reset(settings.data);
    }
  }, [reset, settings.data]);

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h4">Settings</Typography>
        <Typography color="text.secondary">Clinic profile, working hours, slots, and booking limits.</Typography>
      </Box>

      {(clinic.isLoading || settings.isLoading) && <LinearProgress />}

      <Card>
        <CardContent>
          <Typography variant="h6" sx={{ mb: 2 }}>Clinic</Typography>
          <Grid2 container spacing={2}>
            <Grid2 size={{ xs: 12, md: 6 }}><TextField fullWidth label="Name" value={clinic.data?.name || ''} InputProps={{ readOnly: true }} /></Grid2>
            <Grid2 size={{ xs: 12, md: 6 }}><TextField fullWidth label="Timezone" value={clinic.data?.timezone || ''} InputProps={{ readOnly: true }} /></Grid2>
            <Grid2 size={{ xs: 12, md: 6 }}><TextField fullWidth label="Phone" value={clinic.data?.phone || ''} InputProps={{ readOnly: true }} /></Grid2>
            <Grid2 size={{ xs: 12, md: 6 }}><TextField fullWidth label="WhatsApp" value={clinic.data?.whatsappNumber || ''} InputProps={{ readOnly: true }} /></Grid2>
            <Grid2 size={{ xs: 12 }}><TextField fullWidth label="Address" value={clinic.data?.address || ''} InputProps={{ readOnly: true }} /></Grid2>
          </Grid2>
        </CardContent>
      </Card>

      <Card>
        <CardContent>
          <Box component="form" onSubmit={handleSubmit((values) => update.mutate({
            ...values,
            slotDurationMinutes: Number(values.slotDurationMinutes),
            dailyAppointmentLimit: Number(values.dailyAppointmentLimit),
            concurrentAppointmentLimit: Number(values.concurrentAppointmentLimit)
          }))}>
            <Typography variant="h6" sx={{ mb: 2 }}>Booking Rules</Typography>
            <Grid2 container spacing={2}>
              <Grid2 size={{ xs: 12, sm: 6, md: 3 }}>
                <TextField fullWidth type="time" label="Opens" InputLabelProps={{ shrink: true }} {...register('workingHoursStart', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12, sm: 6, md: 3 }}>
                <TextField fullWidth type="time" label="Closes" InputLabelProps={{ shrink: true }} {...register('workingHoursEnd', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12, sm: 6, md: 3 }}>
                <TextField fullWidth type="number" label="Slot minutes" InputLabelProps={{ shrink: true }} {...register('slotDurationMinutes', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12, sm: 6, md: 3 }}>
                <TextField fullWidth type="number" label="Daily limit" InputLabelProps={{ shrink: true }} {...register('dailyAppointmentLimit', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12, sm: 6, md: 3 }}>
                <TextField fullWidth type="number" label="Concurrent limit" InputLabelProps={{ shrink: true }} {...register('concurrentAppointmentLimit', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12, md: 9 }}>
                <TextField fullWidth label="Google review link" InputLabelProps={{ shrink: true }} {...register('googleReviewLink', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12 }}>
                <Button type="submit" startIcon={<Save />} variant="contained" disabled={update.isPending}>Save Settings</Button>
              </Grid2>
            </Grid2>
          </Box>
        </CardContent>
      </Card>
    </Stack>
  );
}
