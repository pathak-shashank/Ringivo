import { useNavigate, useParams } from 'react-router-dom';
import {
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  CircularProgress,
  Grid2,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  Typography
} from '@mui/material';
import { ArrowBack, WhatsApp } from '@mui/icons-material';
import { useSnackbar } from 'notistack';
import { useAppointments } from '../hooks/useAppointments.js';
import { useConversationMutations, usePatientConversationHistory, usePatientTimeline } from '../hooks/useConversations.js';
import { usePatient } from '../hooks/usePatients.js';
import { formatDateTime, formatRelativeTime } from '../utils/format.js';

export default function PatientDetails() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { enqueueSnackbar } = useSnackbar();
  const { data: patient, isLoading } = usePatient(id);
  const { data: appointments } = useAppointments({ patient: id, size: 10, sort: 'startAt,desc' });
  const { data: history } = usePatientConversationHistory(id);
  const { data: timeline = [] } = usePatientTimeline(id);
  const { openByPatient } = useConversationMutations();

  const openConversation = async () => {
    try {
      const conversation = await openByPatient.mutateAsync({ patientId: id, type: 'WHATSAPP', source: 'patient_details' });
      navigate(`/conversations?conversationId=${conversation.id}&patientId=${id}`);
    } catch (err) {
      enqueueSnackbar(err.response?.data?.message || 'Unable to open conversation', { variant: 'error' });
    }
  };

  if (isLoading) {
    return <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}><CircularProgress /></Box>;
  }

  if (!patient) {
    return <Typography color="error">Patient not found.</Typography>;
  }

  return (
    <Stack spacing={3}>
      <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" spacing={2}>
        <Stack direction="row" spacing={2} alignItems="center">
          <Button startIcon={<ArrowBack />} onClick={() => navigate('/patients')}>Back</Button>
          <Box>
            <Typography variant="h4">{patient.name}</Typography>
            <Typography color="text.secondary">{patient.mobile} · {patient.email || 'No email'}</Typography>
          </Box>
        </Stack>
        <Button startIcon={<WhatsApp />} variant="contained" color="success" onClick={openConversation}>
          WhatsApp
        </Button>
      </Stack>

      <Grid2 container spacing={2}>
        <Grid2 size={{ xs: 12, md: 4 }}>
          <Card>
            <CardContent>
              <Typography variant="subtitle2" color="text.secondary">Conversation History</Typography>
              <Typography variant="h5">{history?.totalConversations || 0}</Typography>
              <Typography variant="body2">{history?.lastMessage || 'No messages yet'}</Typography>
              <Stack direction="row" spacing={1} sx={{ mt: 1 }}>
                {history?.conversationStatus && <Chip size="small" label={history.conversationStatus} />}
                {history?.lastConversationDate && <Chip size="small" variant="outlined" label={formatRelativeTime(history.lastConversationDate)} />}
              </Stack>
            </CardContent>
          </Card>
        </Grid2>
        <Grid2 size={{ xs: 12, md: 8 }}>
          <Card>
            <CardContent>
              <Typography variant="subtitle2" color="text.secondary" gutterBottom>Notes</Typography>
              <Typography>{patient.notes || 'No patient notes.'}</Typography>
            </CardContent>
          </Card>
        </Grid2>
      </Grid2>

      <Card>
        <CardContent>
          <Typography variant="h6" gutterBottom>Appointments</Typography>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Date</TableCell>
                <TableCell>Status</TableCell>
                <TableCell>Reason</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {(appointments?.content || []).map((appointment) => (
                <TableRow key={appointment.id}>
                  <TableCell>{formatDateTime(appointment.startAt)}</TableCell>
                  <TableCell><Chip size="small" label={appointment.status} /></TableCell>
                  <TableCell>{appointment.reason || '-'}</TableCell>
                </TableRow>
              ))}
              {appointments?.content?.length === 0 && <TableRow><TableCell colSpan={3}>No appointments found.</TableCell></TableRow>}
            </TableBody>
          </Table>
        </CardContent>
      </Card>

      <Card>
        <CardContent>
          <Typography variant="h6" gutterBottom>Unified Timeline</Typography>
          <Stack spacing={1.5}>
            {timeline.map((item, index) => (
              <Box key={`${item.type}-${item.occurredAt}-${index}`} sx={{ borderLeft: 2, borderColor: 'primary.light', pl: 2 }}>
                <Stack direction="row" spacing={1} alignItems="center">
                  <Chip size="small" label={item.type.replaceAll('_', ' ')} />
                  <Typography variant="caption" color="text.secondary">{formatDateTime(item.occurredAt)}</Typography>
                </Stack>
                <Typography variant="subtitle2" sx={{ mt: 0.5 }}>{item.title}</Typography>
                {item.description && <Typography variant="body2" color="text.secondary">{item.description}</Typography>}
              </Box>
            ))}
            {timeline.length === 0 && <Typography color="text.secondary">No activity yet.</Typography>}
          </Stack>
        </CardContent>
      </Card>
    </Stack>
  );
}
