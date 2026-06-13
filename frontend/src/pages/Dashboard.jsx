import {
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  Grid2,
  LinearProgress,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  Typography
} from '@mui/material';
import { useDashboard } from '../hooks/useDashboard.js';
import { useRecoverMissedCall } from '../hooks/useMissedCalls.js';
import { formatDateTime, statusColor } from '../utils/format.js';
import { useSnackbar } from 'notistack';
import { CheckCircle } from '@mui/icons-material';

const metrics = [
  ['appointmentsToday', 'Appointments Today'],
  ['missedCallsToday', 'Missed Calls Today'],
  ['recoveredCalls', 'Recovered Calls'],
  ['pendingBookings', 'Pending Bookings'],
  ['pendingCallbacks', 'Pending Callbacks']
];

export default function Dashboard() {
  const { data, isLoading, isError, error } = useDashboard();
  const recover = useRecoverMissedCall();
  const { enqueueSnackbar } = useSnackbar();

  const onRecover = async (id) => {
    try {
      await recover.mutateAsync(id);
      enqueueSnackbar('Callback request marked as handled', { variant: 'success' });
    } catch (err) {
      enqueueSnackbar(err.response?.data?.message || 'Unable to update status', { variant: 'error' });
    }
  };

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h4">Dashboard</Typography>
        <Typography color="text.secondary">Today's clinic operations at a glance.</Typography>
      </Box>

      {isLoading && <LinearProgress />}
      {isError && <Typography color="error">{error.response?.data?.message || 'Unable to load dashboard'}</Typography>}

      <Grid2 container spacing={2}>
        {metrics.map(([key, label]) => (
          <Grid2 key={key} size={{ xs: 12, sm: 6, lg: 3 }}>
            <Card>
              <CardContent>
                <Typography color="text.secondary" variant="body2">{label}</Typography>
                <Typography variant="h4" sx={{ mt: 1 }}>{data?.[key] ?? 0}</Typography>
              </CardContent>
            </Card>
          </Grid2>
        ))}
      </Grid2>
      
      {data?.pendingCallbacksList?.length > 0 && (
        <Card sx={{ borderLeft: 6, borderColor: 'warning.main' }}>
          <CardContent>
            <Box sx={{ mb: 2 }}>
              <Typography variant="h6" color="warning.main">Pending Callbacks</Typography>
              <Typography variant="body2" color="text.secondary">Patients who requested to speak with a receptionist.</Typography>
            </Box>
            <Box className="table-scroll">
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell>Patient</TableCell>
                    <TableCell>Mobile</TableCell>
                    <TableCell>Requested At</TableCell>
                    <TableCell align="right">Action</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {data.pendingCallbacksList.map((call) => (
                    <TableRow key={call.id} hover>
                      <TableCell>{call.patientName || 'New Patient'}</TableCell>
                      <TableCell>{call.patientMobile}</TableCell>
                      <TableCell>{formatDateTime(call.receivedAt)}</TableCell>
                      <TableCell align="right">
                        <Button 
                          size="small" 
                          variant="contained" 
                          color="warning" 
                          startIcon={<CheckCircle />}
                          onClick={() => onRecover(call.id)}
                        >
                          Mark as Called
                        </Button>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </Box>
          </CardContent>
        </Card>
      )}

      <Card>
        <CardContent>
          <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" spacing={1} sx={{ mb: 2 }}>
            <Box>
              <Typography variant="h6">Upcoming Appointments</Typography>
              <Typography variant="body2" color="text.secondary">Next confirmed or booked visits.</Typography>
            </Box>
          </Stack>
          <Box className="table-scroll">
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Patient</TableCell>
                  <TableCell>Mobile</TableCell>
                  <TableCell>Time</TableCell>
                  <TableCell>Status</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {(data?.upcomingAppointments || []).map((appointment) => (
                  <TableRow key={appointment.id} hover>
                    <TableCell>{appointment.patientName}</TableCell>
                    <TableCell>{appointment.patientMobile}</TableCell>
                    <TableCell>{formatDateTime(appointment.startAt)}</TableCell>
                    <TableCell><Chip size="small" label={appointment.status} color={statusColor(appointment.status)} /></TableCell>
                  </TableRow>
                ))}
                {data?.upcomingAppointments?.length === 0 && (
                  <TableRow>
                    <TableCell colSpan={4}>No upcoming appointments.</TableCell>
                  </TableRow>
                )}
              </TableBody>
            </Table>
          </Box>
        </CardContent>
      </Card>
    </Stack>
  );
}
