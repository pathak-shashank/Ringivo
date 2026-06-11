import { useState } from 'react';
import { useSnackbar } from 'notistack';
import {
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  Dialog,
  DialogContent,
  DialogTitle,
  LinearProgress,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  Typography
} from '@mui/material';
import { CheckCircle, History } from '@mui/icons-material';
import { useMissedCallEvents, useMissedCalls, useRecoverMissedCall } from '../hooks/useMissedCalls.js';
import { formatDateTime, statusColor } from '../utils/format.js';

export default function MissedCalls() {
  const [selected, setSelected] = useState(null);
  const { data, isLoading, isError, error } = useMissedCalls({ size: 20, sort: 'receivedAt,desc' });
  const events = useMissedCallEvents(selected?.id);
  const recover = useRecoverMissedCall();
  const { enqueueSnackbar } = useSnackbar();

  const onRecover = async (id) => {
    try {
      await recover.mutateAsync(id);
      enqueueSnackbar('Missed call marked recovered', { variant: 'success' });
    } catch (err) {
      enqueueSnackbar(err.response?.data?.message || 'Unable to recover missed call', { variant: 'error' });
    }
  };

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h4">Missed Calls</Typography>
        <Typography color="text.secondary">Track recovery workflow and WhatsApp follow-ups.</Typography>
      </Box>

      <Card>
        <CardContent>
          {isLoading && <LinearProgress sx={{ mb: 2 }} />}
          {isError && <Typography color="error">{error.response?.data?.message || 'Unable to load missed calls'}</Typography>}
          <Box className="table-scroll">
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Caller</TableCell>
                  <TableCell>Mobile</TableCell>
                  <TableCell>Received</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {(data?.content || []).map((call) => (
                  <TableRow key={call.id} hover>
                    <TableCell>{call.patientName || '-'}</TableCell>
                    <TableCell>{call.patientMobile}</TableCell>
                    <TableCell>{formatDateTime(call.receivedAt)}</TableCell>
                    <TableCell><Chip size="small" label={call.status} color={statusColor(call.status)} /></TableCell>
                    <TableCell align="right">
                      <Button size="small" startIcon={<History />} onClick={() => setSelected(call)}>Events</Button>
                      <Button size="small" startIcon={<CheckCircle />} disabled={call.recovered} onClick={() => onRecover(call.id)}>
                        Recover
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}
                {data?.content?.length === 0 && <TableRow><TableCell colSpan={5}>No missed calls found.</TableCell></TableRow>}
              </TableBody>
            </Table>
          </Box>
        </CardContent>
      </Card>

      <Dialog open={Boolean(selected)} onClose={() => setSelected(null)} maxWidth="md" fullWidth>
        <DialogTitle>Missed Call Events</DialogTitle>
        <DialogContent>
          {events.isLoading && <LinearProgress />}
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Event</TableCell>
                <TableCell>Time</TableCell>
                <TableCell>Payload</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {(events.data || []).map((event) => (
                <TableRow key={event.id}>
                  <TableCell>{event.eventType}</TableCell>
                  <TableCell>{formatDateTime(event.eventAt)}</TableCell>
                  <TableCell sx={{ maxWidth: 360, wordBreak: 'break-word' }}>{event.payload}</TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </DialogContent>
      </Dialog>
    </Stack>
  );
}
