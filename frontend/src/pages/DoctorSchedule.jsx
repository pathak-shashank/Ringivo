import { useState } from 'react';
import {
  Box,
  Button,
  Card,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  IconButton,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Typography
} from '@mui/material';
import { Delete, Add } from '@mui/icons-material';
import { useSnackbar } from 'notistack';
import { useDoctorAwayTimes, useDoctorAwayTimeMutations } from '../hooks/useDoctorAwayTimes.js';
import { formatDateTime } from '../utils/format.js';

export default function DoctorSchedule() {
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({
    startAt: '',
    endAt: '',
    reason: ''
  });

  const { data: awayTimes = [], isLoading } = useDoctorAwayTimes();
  const { create, delete: remove } = useDoctorAwayTimeMutations();
  const { enqueueSnackbar } = useSnackbar();

  const handleCreate = async () => {
    try {
      // Convert local datetime to ISO with timezone
      const start = new Date(form.startAt).toISOString();
      const end = new Date(form.endAt).toISOString();
      
      await create.mutateAsync({
        startAt: start,
        endAt: end,
        reason: form.reason
      });
      setOpen(false);
      setForm({ startAt: '', endAt: '', reason: '' });
      enqueueSnackbar('Away time added', { variant: 'success' });
    } catch (error) {
      enqueueSnackbar('Failed to add away time', { variant: 'error' });
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this away time?')) {
      try {
        await remove.mutateAsync(id);
        enqueueSnackbar('Away time deleted', { variant: 'success' });
      } catch (error) {
        enqueueSnackbar('Failed to delete away time', { variant: 'error' });
      }
    }
  };

  return (
    <Stack spacing={3}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Box>
          <Typography variant="h4">Doctor Schedule</Typography>
          <Typography color="text.secondary">Manage periods when the doctor is off or away.</Typography>
        </Box>
        <Button variant="contained" startIcon={<Add />} onClick={() => setOpen(true)}>
          Add Away Time
        </Button>
      </Box>

      <Card>
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Start Time</TableCell>
                <TableCell>End Time</TableCell>
                <TableCell>Reason</TableCell>
                <TableCell align="right">Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {awayTimes.map((item) => (
                <TableRow key={item.id}>
                  <TableCell>{formatDateTime(item.startAt)}</TableCell>
                  <TableCell>{formatDateTime(item.endAt)}</TableCell>
                  <TableCell>{item.reason || '-'}</TableCell>
                  <TableCell align="right">
                    <IconButton color="error" onClick={() => handleDelete(item.id)}>
                      <Delete />
                    </IconButton>
                  </TableCell>
                </TableRow>
              ))}
              {awayTimes.length === 0 && !isLoading && (
                <TableRow>
                  <TableCell colSpan={4} align="center">No away times scheduled.</TableCell>
                </TableRow>
              )}
            </TableBody>
          </Table>
        </TableContainer>
      </Card>

      <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="xs">
        <DialogTitle>Add Doctor Away Time</DialogTitle>
        <DialogContent>
          <Stack spacing={2} sx={{ mt: 1 }}>
            <TextField
              label="Start At"
              type="datetime-local"
              fullWidth
              InputLabelProps={{ shrink: true }}
              value={form.startAt}
              onChange={(e) => setForm({ ...form, startAt: e.target.value })}
            />
            <TextField
              label="End At"
              type="datetime-local"
              fullWidth
              InputLabelProps={{ shrink: true }}
              value={form.endAt}
              onChange={(e) => setForm({ ...form, endAt: e.target.value })}
            />
            <TextField
              label="Reason (optional)"
              fullWidth
              value={form.reason}
              onChange={(e) => setForm({ ...form, reason: e.target.value })}
            />
          </Stack>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleCreate}>Add</Button>
        </DialogActions>
      </Dialog>
    </Stack>
  );
}
