import {
  Box,
  Card,
  CardContent,
  Chip,
  LinearProgress,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  Typography
} from '@mui/material';
import { useIvrLogs } from '../hooks/useIvrLogs.js';
import { formatDateTime } from '../utils/format.js';

const actionColors = {
  BOOK_APPOINTMENT: 'info',
  EMERGENCY: 'error',
  TALK_TO_RECEPTIONIST: 'success',
  UNKNOWN: 'default'
};

export default function IvrLogs() {
  const { data, isLoading, isError, error } = useIvrLogs({ size: 20, sort: 'selectedAt,desc' });

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h4">IVR Logs</Typography>
        <Typography color="text.secondary">Incoming call selections and routed actions.</Typography>
      </Box>

      <Card>
        <CardContent>
          {isLoading && <LinearProgress sx={{ mb: 2 }} />}
          {isError && <Typography color="error">{error.response?.data?.message || 'Unable to load IVR logs'}</Typography>}
          <Box className="table-scroll">
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Caller</TableCell>
                  <TableCell>Call SID</TableCell>
                  <TableCell>Selection</TableCell>
                  <TableCell>Action</TableCell>
                  <TableCell>Time</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {(data?.content || []).map((log) => (
                  <TableRow key={log.id} hover>
                    <TableCell>{log.callerNumber}</TableCell>
                    <TableCell>{log.callSid}</TableCell>
                    <TableCell>{log.selection}</TableCell>
                    <TableCell><Chip size="small" label={log.action} color={actionColors[log.action] || 'default'} /></TableCell>
                    <TableCell>{formatDateTime(log.selectedAt)}</TableCell>
                  </TableRow>
                ))}
                {data?.content?.length === 0 && <TableRow><TableCell colSpan={5}>No IVR logs found.</TableCell></TableRow>}
              </TableBody>
            </Table>
          </Box>
        </CardContent>
      </Card>
    </Stack>
  );
}
