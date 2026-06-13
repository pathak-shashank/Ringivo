import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import {
  Box,
  Button,
  Card,
  Chip,
  IconButton,
  LinearProgress,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Typography,
  TablePagination,
  MenuItem
} from '@mui/material';
import {
  Block,
  CheckCircle,
  Visibility,
  Login as LoginIcon,
  FilterList
} from '@mui/icons-material';
import { adminApi } from '../../api/admin.js';

export default function Clinics() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [statusFilter, setStatusFilter] = useState('');
  const [planFilter, setPlanFilter] = useState('');

  const clinics = useQuery({
    queryKey: ['admin', 'clinics', page, rowsPerPage, statusFilter, planFilter],
    queryFn: () => adminApi.listClinics({
      page,
      size: rowsPerPage,
      status: statusFilter || undefined,
      plan: planFilter || undefined
    })
  });

  const activate = useMutation({
    mutationFn: adminApi.activateClinic,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'clinics'] });
      enqueueSnackbar('Clinic activated', { variant: 'success' });
    }
  });

  const disable = useMutation({
    mutationFn: adminApi.disableClinic,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'clinics'] });
      enqueueSnackbar('Clinic disabled', { variant: 'warning' });
    }
  });

  const impersonate = useMutation({
    mutationFn: adminApi.impersonate,
    onSuccess: (data) => {
      // Store current admin tokens and user info to allow return
      localStorage.setItem('ringivo.adminToken', localStorage.getItem('ringivo.accessToken'));
      localStorage.setItem('ringivo.adminRefreshToken', localStorage.getItem('ringivo.refreshToken'));
      localStorage.setItem('ringivo.adminUser', localStorage.getItem('ringivo.user'));
      
      // Set clinic tokens and user info
      localStorage.setItem('ringivo.accessToken', data.accessToken);
      localStorage.setItem('ringivo.refreshToken', data.refreshToken);
      localStorage.setItem('ringivo.user', JSON.stringify(data.user));
      
      enqueueSnackbar(`Impersonating ${data.user.clinicName}`, { variant: 'info' });
      window.location.href = '/';
    }
  });

  if (clinics.isLoading) return <LinearProgress />;

  const getStatusChip = (status) => {
    switch (status) {
      case 'ACTIVE': return <Chip label="Active" color="success" size="small" />;
      case 'SUSPENDED': return <Chip label="Suspended" color="error" size="small" />;
      case 'EXPIRED_TRIAL': return <Chip label="Expired Trial" color="warning" size="small" />;
      default: return <Chip label={status} size="small" />;
    }
  };

  return (
    <Stack spacing={3}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Box>
          <Typography variant="h4">Clinics</Typography>
          <Typography color="text.secondary">Manage all registered clinics.</Typography>
        </Box>
      </Box>

      <Card sx={{ p: 2 }}>
        <Stack direction="row" spacing={2} sx={{ mb: 2 }}>
          <TextField
            select
            label="Status"
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            size="small"
            sx={{ minWidth: 150 }}
          >
            <MenuItem value="">All Statuses</MenuItem>
            <MenuItem value="ACTIVE">Active</MenuItem>
            <MenuItem value="SUSPENDED">Suspended</MenuItem>
            <MenuItem value="EXPIRED_TRIAL">Expired Trial</MenuItem>
          </TextField>
          <TextField
            select
            label="Plan"
            value={planFilter}
            onChange={(e) => setPlanFilter(e.target.value)}
            size="small"
            sx={{ minWidth: 150 }}
          >
            <MenuItem value="">All Plans</MenuItem>
            <MenuItem value="TRIAL">Trial</MenuItem>
            <MenuItem value="STARTER">Starter</MenuItem>
            <MenuItem value="PROFESSIONAL">Professional</MenuItem>
            <MenuItem value="ENTERPRISE">Enterprise</MenuItem>
          </TextField>
        </Stack>

        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Clinic Name</TableCell>
                <TableCell>Owner</TableCell>
                <TableCell>Email</TableCell>
                <TableCell>Status</TableCell>
                <TableCell>Plan</TableCell>
                <TableCell>Trial End</TableCell>
                <TableCell align="right">Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {clinics.data?.content?.map((clinic) => (
                <TableRow key={clinic.id}>
                  <TableCell fontWeight={500}>{clinic.name}</TableCell>
                  <TableCell>{clinic.ownerName}</TableCell>
                  <TableCell>{clinic.email}</TableCell>
                  <TableCell>{getStatusChip(clinic.status)}</TableCell>
                  <TableCell><Chip label={clinic.plan || clinic.subscriptionPlan} variant="outlined" size="small" /></TableCell>
                  <TableCell>{clinic.trialEndDate || 'N/A'}</TableCell>
                  <TableCell align="right">
                    <Stack direction="row" spacing={0.5} justifyContent="flex-end">
                      <IconButton onClick={() => navigate(`/admin/clinics/${clinic.id}`)} title="View Details" size="small">
                        <Visibility fontSize="small" />
                      </IconButton>
                      {clinic.status === 'ACTIVE' ? (
                        <IconButton onClick={() => disable.mutate(clinic.id)} title="Disable" size="small" color="error">
                          <Block fontSize="small" />
                        </IconButton>
                      ) : (
                        <IconButton onClick={() => activate.mutate(clinic.id)} title="Activate" size="small" color="success">
                          <CheckCircle fontSize="small" />
                        </IconButton>
                      )}
                      <IconButton onClick={() => impersonate.mutate(clinic.id)} title="Login As Clinic" size="small" color="primary">
                        <LoginIcon fontSize="small" />
                      </IconButton>
                    </Stack>
                  </TableCell>
                </TableRow>
              ))}
              {clinics.data?.content?.length === 0 && (
                <TableRow>
                  <TableCell colSpan={7} align="center">No clinics found</TableCell>
                </TableRow>
              )}
            </TableBody>
          </Table>
        </TableContainer>
        <TablePagination
          component="div"
          count={clinics.data?.totalElements || 0}
          rowsPerPage={rowsPerPage}
          page={page}
          onPageChange={(e, newPage) => setPage(newPage)}
          onRowsPerPageChange={(e) => {
            setRowsPerPage(parseInt(e.target.value, 10));
            setPage(0);
          }}
        />
      </Card>
    </Stack>
  );
}
