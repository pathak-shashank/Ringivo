import { useState, useEffect } from 'react';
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

export default function MissedCalls({ defaultFilter = 'ALL', title = 'Missed Calls', hideFilters = false }) {
  const [selected, setSelected] = useState(null);
  const [filter, setFilter] = useState(defaultFilter);
  const { data, isLoading, isError, error } = useMissedCalls({ size: 20, sort: 'receivedAt,desc' });

  // Sync filter with prop when it changes
  useEffect(() => {
    setFilter(defaultFilter);
  }, [defaultFilter]);
  const events = useMissedCallEvents(selected?.id);
  const recover = useRecoverMissedCall();
  const { enqueueSnackbar } = useSnackbar();

  const filteredData = (data?.content || []).filter(call => {
    if (filter === 'CALLBACK_REQUESTED') return call.status === 'CALLBACK_REQUESTED';
    if (filter === 'ALL_EXCEPT_CALLBACKS') return call.status !== 'CALLBACK_REQUESTED';
    return true; // ALL
  });

  const onRecover = async (id) => {
    try {
      await recover.mutateAsync(id);
      enqueueSnackbar(filter === 'CALLBACK_REQUESTED' ? 'Callback marked as handled' : 'Missed call marked recovered', { variant: 'success' });
    } catch (err) {
      enqueueSnackbar(err.response?.data?.message || 'Unable to update status', { variant: 'error' });
    }
  };

  return (
    <Stack spacing={3}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Box>
          <Typography variant="h4">{title}</Typography>
          <Typography color="text.secondary">
            {filter === 'CALLBACK_REQUESTED' 
              ? 'Handle patients who requested to speak with a receptionist.' 
              : 'Track recovery workflow and WhatsApp follow-ups.'}
          </Typography>
        </Box>
        {!hideFilters && (
          <Stack direction="row" spacing={1}>
            <Button 
              variant={filter === 'ALL' ? 'contained' : 'outlined'} 
              onClick={() => setFilter('ALL')}
              size="small"
            >
              All
            </Button>
            <Button 
              variant={filter === 'CALLBACK_REQUESTED' ? 'contained' : 'outlined'} 
              onClick={() => setFilter('CALLBACK_REQUESTED')}
              color="warning"
              size="small"
            >
              Callbacks
            </Button>
          </Stack>
        )}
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
                {filteredData.map((call) => (
                  <TableRow key={call.id} hover>
                    <TableCell>{call.patientName || '-'}</TableCell>
                    <TableCell>{call.patientMobile}</TableCell>
                    <TableCell>{formatDateTime(call.receivedAt)}</TableCell>
                    <TableCell><Chip size="small" label={call.status} color={statusColor(call.status)} /></TableCell>
                    <TableCell align="right">
                      <Button size="small" startIcon={<History />} onClick={() => setSelected(call)}>Events</Button>
                      <Button 
                        size="small" 
                        startIcon={<CheckCircle />} 
                        disabled={call.recovered} 
                        onClick={() => onRecover(call.id)}
                        color={call.status === 'CALLBACK_REQUESTED' ? 'warning' : 'primary'}
                      >
                        {call.status === 'CALLBACK_REQUESTED' ? 'Mark as Called' : 'Recover'}
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}
                {filteredData.length === 0 && <TableRow><TableCell colSpan={5}>No missed calls found.</TableCell></TableRow>}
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
