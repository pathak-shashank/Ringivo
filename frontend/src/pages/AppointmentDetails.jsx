import { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { useSnackbar } from 'notistack';
import {
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  Grid2,
  LinearProgress,
  Stack,
  TextField,
  Typography
} from '@mui/material';
import { ArrowBack, CalendarMonth, Cancel } from '@mui/icons-material';
import { useAppointment, useAppointmentMutations } from '../hooks/useAppointments.js';
import { formatDateTime, statusColor, toOffsetDateTime } from '../utils/format.js';

export default function AppointmentDetails() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { enqueueSnackbar } = useSnackbar();
  const { data, isLoading, isError, error } = useAppointment(id);
  const { reschedule, cancel } = useAppointmentMutations();
  const [editing, setEditing] = useState(false);
  const { register, handleSubmit } = useForm({
    defaultValues: {
      date: new Date().toISOString().slice(0, 10),
      time: '10:00',
      durationMinutes: 30
    }
  });

  const onCancel = async () => {
    try {
      await cancel.mutateAsync(id);
      enqueueSnackbar('Appointment cancelled', { variant: 'success' });
    } catch (err) {
      enqueueSnackbar(err.response?.data?.message || 'Unable to cancel appointment', { variant: 'error' });
    }
  };

  const onReschedule = async (values) => {
    try {
      await reschedule.mutateAsync({
        id,
        payload: {
          startAt: toOffsetDateTime(values.date, values.time),
          durationMinutes: Number(values.durationMinutes)
        }
      });
      enqueueSnackbar('Appointment rescheduled', { variant: 'success' });
      setEditing(false);
    } catch (err) {
      enqueueSnackbar(err.response?.data?.message || 'Unable to reschedule appointment', { variant: 'error' });
    }
  };

  return (
    <Stack spacing={3}>
      <Stack direction="row" spacing={1} alignItems="center">
        <Button startIcon={<ArrowBack />} onClick={() => navigate('/appointments')}>Back</Button>
      </Stack>
      {isLoading && <LinearProgress />}
      {isError && <Typography color="error">{error.response?.data?.message || 'Unable to load appointment'}</Typography>}
      {data && (
        <Card>
          <CardContent>
            <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" spacing={2}>
              <Box>
                <Typography variant="h4">{data.patientName}</Typography>
                <Typography color="text.secondary">{data.patientMobile}</Typography>
              </Box>
              <Chip label={data.status} color={statusColor(data.status)} />
            </Stack>
            <Grid2 container spacing={2} sx={{ mt: 2 }}>
              <Grid2 size={{ xs: 12, md: 6 }}><Typography><strong>Start:</strong> {formatDateTime(data.startAt)}</Typography></Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}><Typography><strong>End:</strong> {formatDateTime(data.endAt)}</Typography></Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}><Typography><strong>Reason:</strong> {data.reason || '-'}</Typography></Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}><Typography><strong>Google Event:</strong> {data.googleEventId || '-'}</Typography></Grid2>
              <Grid2 size={{ xs: 12 }}><Typography><strong>Notes:</strong> {data.notes || '-'}</Typography></Grid2>
            </Grid2>
            <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5} sx={{ mt: 3 }}>
              <Button startIcon={<CalendarMonth />} variant="outlined" onClick={() => setEditing((value) => !value)}>Reschedule</Button>
              <Button startIcon={<Cancel />} color="error" variant="outlined" onClick={onCancel} disabled={data.status === 'CANCELLED'}>Cancel</Button>
            </Stack>
            {editing && (
              <Box component="form" onSubmit={handleSubmit(onReschedule)} sx={{ mt: 3 }}>
                <Grid2 container spacing={2}>
                  <Grid2 size={{ xs: 12, sm: 4 }}><TextField fullWidth type="date" label="Date" InputLabelProps={{ shrink: true }} {...register('date', { required: true })} /></Grid2>
                  <Grid2 size={{ xs: 12, sm: 4 }}><TextField fullWidth type="time" label="Time" InputLabelProps={{ shrink: true }} {...register('time', { required: true })} /></Grid2>
                  <Grid2 size={{ xs: 12, sm: 4 }}><TextField fullWidth type="number" label="Minutes" {...register('durationMinutes', { required: true })} /></Grid2>
                  <Grid2 size={{ xs: 12 }}><Button type="submit" variant="contained" disabled={reschedule.isPending}>Save Schedule</Button></Grid2>
                </Grid2>
              </Box>
            )}
          </CardContent>
        </Card>
      )}
    </Stack>
  );
}
