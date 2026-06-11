import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { useSnackbar } from 'notistack';
import {
  Box,
  Button,
  Card,
  CardContent,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Grid2,
  IconButton,
  LinearProgress,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  TextField,
  Tooltip,
  Typography
} from '@mui/material';
import { Add, Delete, Edit, Search } from '@mui/icons-material';
import { usePatientMutations, usePatients } from '../hooks/usePatients.js';

export default function Patients() {
  const [query, setQuery] = useState('');
  const [editing, setEditing] = useState(null);
  const [dialogOpen, setDialogOpen] = useState(false);
  const { data, isLoading, isError, error } = usePatients({ query, size: 20, sort: 'name,asc' });
  const mutations = usePatientMutations();
  const { enqueueSnackbar } = useSnackbar();
  const { register, handleSubmit, reset } = useForm({
    defaultValues: { name: '', mobile: '', email: '', notes: '' }
  });

  const openCreate = () => {
    setEditing(null);
    reset({ name: '', mobile: '', email: '', notes: '' });
    setDialogOpen(true);
  };

  const openEdit = (patient) => {
    setEditing(patient);
    reset(patient);
    setDialogOpen(true);
  };

  const onSubmit = async (values) => {
    try {
      if (editing) {
        await mutations.update.mutateAsync({ id: editing.id, payload: values });
        enqueueSnackbar('Patient updated', { variant: 'success' });
      } else {
        await mutations.create.mutateAsync(values);
        enqueueSnackbar('Patient created', { variant: 'success' });
      }
      setDialogOpen(false);
    } catch (err) {
      enqueueSnackbar(err.response?.data?.message || 'Unable to save patient', { variant: 'error' });
    }
  };

  const onDelete = async (id) => {
    try {
      await mutations.remove.mutateAsync(id);
      enqueueSnackbar('Patient deleted', { variant: 'success' });
    } catch (err) {
      enqueueSnackbar(err.response?.data?.message || 'Unable to delete patient', { variant: 'error' });
    }
  };

  return (
    <Stack spacing={3}>
      <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" spacing={2}>
        <Box>
          <Typography variant="h4">Patients</Typography>
          <Typography color="text.secondary">Maintain patient contact details and notes.</Typography>
        </Box>
        <Button startIcon={<Add />} variant="contained" onClick={openCreate}>New Patient</Button>
      </Stack>

      <Card>
        <CardContent>
          <Grid2 container spacing={2}>
            <Grid2 size={{ xs: 12, md: 10 }}>
              <TextField fullWidth label="Search patients" value={query} onChange={(event) => setQuery(event.target.value)} />
            </Grid2>
            <Grid2 size={{ xs: 12, md: 2 }}>
              <Button fullWidth variant="outlined" startIcon={<Search />} sx={{ height: '100%' }}>Search</Button>
            </Grid2>
          </Grid2>
        </CardContent>
      </Card>

      <Card>
        <CardContent>
          {isLoading && <LinearProgress sx={{ mb: 2 }} />}
          {isError && <Typography color="error">{error.response?.data?.message || 'Unable to load patients'}</Typography>}
          <Box className="table-scroll">
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Name</TableCell>
                  <TableCell>Mobile</TableCell>
                  <TableCell>Email</TableCell>
                  <TableCell>Notes</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {(data?.content || []).map((patient) => (
                  <TableRow key={patient.id} hover>
                    <TableCell>{patient.name}</TableCell>
                    <TableCell>{patient.mobile}</TableCell>
                    <TableCell>{patient.email || '-'}</TableCell>
                    <TableCell>{patient.notes || '-'}</TableCell>
                    <TableCell align="right">
                      <Tooltip title="Edit patient">
                        <IconButton onClick={() => openEdit(patient)}><Edit /></IconButton>
                      </Tooltip>
                      <Tooltip title="Delete patient">
                        <IconButton color="error" onClick={() => onDelete(patient.id)}><Delete /></IconButton>
                      </Tooltip>
                    </TableCell>
                  </TableRow>
                ))}
                {data?.content?.length === 0 && <TableRow><TableCell colSpan={5}>No patients found.</TableCell></TableRow>}
              </TableBody>
            </Table>
          </Box>
        </CardContent>
      </Card>

      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <Box component="form" onSubmit={handleSubmit(onSubmit)}>
          <DialogTitle>{editing ? 'Edit Patient' : 'New Patient'}</DialogTitle>
          <DialogContent>
            <Grid2 container spacing={2} sx={{ mt: 0.5 }}>
              <Grid2 size={{ xs: 12, sm: 6 }}><TextField fullWidth label="Name" {...register('name', { required: true })} /></Grid2>
              <Grid2 size={{ xs: 12, sm: 6 }}><TextField fullWidth label="Mobile" {...register('mobile', { required: true })} /></Grid2>
              <Grid2 size={{ xs: 12 }}><TextField fullWidth type="email" label="Email" {...register('email')} /></Grid2>
              <Grid2 size={{ xs: 12 }}><TextField fullWidth multiline minRows={3} label="Notes" {...register('notes')} /></Grid2>
            </Grid2>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setDialogOpen(false)}>Close</Button>
            <Button type="submit" variant="contained" disabled={mutations.create.isPending || mutations.update.isPending}>Save</Button>
          </DialogActions>
        </Box>
      </Dialog>
    </Stack>
  );
}
