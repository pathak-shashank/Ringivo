import { useMemo, useState } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { useSnackbar } from 'notistack';
import {
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Grid2,
  LinearProgress,
  MenuItem,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  TextField,
  Typography
} from '@mui/material';
import { Add, ChevronLeft, ChevronRight, Search } from '@mui/icons-material';
import { useAppointmentMutations, useAppointments } from '../hooks/useAppointments.js';
import { formatDateTime, statusColor, toOffsetDateTime } from '../utils/format.js';

const statuses = ['', 'BOOKED', 'CONFIRMED', 'CANCELLED', 'COMPLETED', 'NO_SHOW'];

export default function Appointments() {
  const [page, setPage] = useState(0);
  const [filters, setFilters] = useState({ size: 10, sort: 'startAt,asc' });
  const [dialogOpen, setDialogOpen] = useState(false);
  const { data, isLoading, isError, error } = useAppointments({ ...filters, page });
  const { create } = useAppointmentMutations();
  const { enqueueSnackbar } = useSnackbar();
  const { register, handleSubmit, reset } = useForm({
    defaultValues: {
      patientName: '',
      patientMobile: '',
      patientEmail: '',
      date: new Date().toISOString().slice(0, 10),
      time: '10:00',
      durationMinutes: 30,
      reason: '',
      notes: ''
    }
  });

  const rows = data?.content || [];
  const canGoNext = useMemo(() => data && !data.last, [data]);

  const onFilter = (event) => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    setPage(0);
    setFilters({
      size: 10,
      sort: 'startAt,asc',
      date: form.get('date') || undefined,
      patient: form.get('patient') || undefined,
      status: form.get('status') || undefined
    });
  };

  const onCreate = async (values) => {
    try {
      await create.mutateAsync({
        patientName: values.patientName,
        patientMobile: values.patientMobile,
        patientEmail: values.patientEmail,
        startAt: toOffsetDateTime(values.date, values.time),
        durationMinutes: Number(values.durationMinutes),
        reason: values.reason,
        notes: values.notes
      });
      enqueueSnackbar('Appointment created', { variant: 'success' });
      reset();
      setDialogOpen(false);
    } catch (err) {
      enqueueSnackbar(err.response?.data?.message || 'Unable to create appointment', { variant: 'error' });
    }
  };

  return (
    <Stack spacing={3}>
      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} justifyContent="space-between">
        <Box>
          <Typography variant="h4">Appointments</Typography>
          <Typography color="text.secondary">Search, create, reschedule, and cancel visits.</Typography>
        </Box>
        <Button startIcon={<Add />} variant="contained" onClick={() => setDialogOpen(true)}>New Appointment</Button>
      </Stack>

      <Card>
        <CardContent>
          <Box component="form" onSubmit={onFilter}>
            <Grid2 container spacing={2}>
              <Grid2 size={{ xs: 12, md: 3 }}>
                <TextField fullWidth name="date" type="date" label="Date" InputLabelProps={{ shrink: true }} />
              </Grid2>
              <Grid2 size={{ xs: 12, md: 4 }}>
                <TextField fullWidth name="patient" label="Patient or mobile" />
              </Grid2>
              <Grid2 size={{ xs: 12, md: 3 }}>
                <TextField fullWidth select name="status" label="Status" defaultValue="">
                  {statuses.map((status) => <MenuItem key={status || 'all'} value={status}>{status || 'All'}</MenuItem>)}
                </TextField>
              </Grid2>
              <Grid2 size={{ xs: 12, md: 2 }}>
                <Button fullWidth type="submit" variant="outlined" startIcon={<Search />} sx={{ height: '100%' }}>Apply</Button>
              </Grid2>
            </Grid2>
          </Box>
        </CardContent>
      </Card>

      <Card>
        <CardContent>
          {isLoading && <LinearProgress sx={{ mb: 2 }} />}
          {isError && <Typography color="error">{error.response?.data?.message || 'Unable to load appointments'}</Typography>}
          <Box className="table-scroll">
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Patient</TableCell>
                  <TableCell>Mobile</TableCell>
                  <TableCell>Start</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell>Reason</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {rows.map((appointment) => (
                  <TableRow key={appointment.id} hover component={RouterLink} to={`/appointments/${appointment.id}`} sx={{ cursor: 'pointer' }}>
                    <TableCell>{appointment.patientName}</TableCell>
                    <TableCell>{appointment.patientMobile}</TableCell>
                    <TableCell>{formatDateTime(appointment.startAt)}</TableCell>
                    <TableCell><Chip size="small" label={appointment.status} color={statusColor(appointment.status)} /></TableCell>
                    <TableCell>{appointment.reason || '-'}</TableCell>
                  </TableRow>
                ))}
                {rows.length === 0 && (
                  <TableRow><TableCell colSpan={5}>No appointments found.</TableCell></TableRow>
                )}
              </TableBody>
            </Table>
          </Box>
          <Stack direction="row" justifyContent="flex-end" spacing={1} sx={{ mt: 2 }}>
            <Button startIcon={<ChevronLeft />} disabled={page === 0} onClick={() => setPage((value) => value - 1)}>Previous</Button>
            <Button endIcon={<ChevronRight />} disabled={!canGoNext} onClick={() => setPage((value) => value + 1)}>Next</Button>
          </Stack>
        </CardContent>
      </Card>

      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <Box component="form" onSubmit={handleSubmit(onCreate)}>
          <DialogTitle>New Appointment</DialogTitle>
          <DialogContent>
            <Grid2 container spacing={2} sx={{ mt: 0.5 }}>
              <Grid2 size={{ xs: 12, sm: 6 }}><TextField fullWidth label="Patient name" {...register('patientName', { required: true })} /></Grid2>
              <Grid2 size={{ xs: 12, sm: 6 }}><TextField fullWidth label="Mobile" {...register('patientMobile', { required: true })} /></Grid2>
              <Grid2 size={{ xs: 12 }}><TextField fullWidth label="Email" type="email" {...register('patientEmail')} /></Grid2>
              <Grid2 size={{ xs: 12, sm: 4 }}><TextField fullWidth type="date" label="Date" InputLabelProps={{ shrink: true }} {...register('date', { required: true })} /></Grid2>
              <Grid2 size={{ xs: 12, sm: 4 }}><TextField fullWidth type="time" label="Time" InputLabelProps={{ shrink: true }} {...register('time', { required: true })} /></Grid2>
              <Grid2 size={{ xs: 12, sm: 4 }}><TextField fullWidth type="number" label="Minutes" {...register('durationMinutes', { required: true })} /></Grid2>
              <Grid2 size={{ xs: 12 }}><TextField fullWidth label="Reason" {...register('reason')} /></Grid2>
              <Grid2 size={{ xs: 12 }}><TextField fullWidth multiline minRows={3} label="Notes" {...register('notes')} /></Grid2>
            </Grid2>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setDialogOpen(false)}>Close</Button>
            <Button type="submit" variant="contained" disabled={create.isPending}>Create</Button>
          </DialogActions>
        </Box>
      </Dialog>
    </Stack>
  );
}
