import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import {
  Box,
  Button,
  Card,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  IconButton,
  LinearProgress,
  MenuItem,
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
import { Edit, Extension } from '@mui/icons-material';
import { adminApi } from '../../api/admin.js';

export default function Subscriptions() {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const [selectedClinic, setSelectedClinic] = useState(null);
  const [editDialogOpen, setEditDialogOpen] = useState(false);
  const [extendDialogOpen, setExtendDialogOpen] = useState(false);
  
  const [editData, setEditData] = useState({ plan: '', status: '', endDate: '' });
  const [extendDays, setExtendDays] = useState(7);

  const subscriptions = useQuery({
    queryKey: ['admin', 'subscriptions'],
    queryFn: adminApi.listSubscriptions
  });

  const clinics = useQuery({
    queryKey: ['admin', 'clinics', 'all'],
    queryFn: () => adminApi.listClinics({ size: 1000 })
  });

  const updateSub = useMutation({
    mutationFn: (data) => adminApi.updateSubscription(data.clinicId, data.params),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'subscriptions'] });
      setEditDialogOpen(false);
      enqueueSnackbar('Subscription updated', { variant: 'success' });
    }
  });

  const extendTrial = useMutation({
    mutationFn: (data) => adminApi.extendTrial(data.clinicId, data.days),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'subscriptions'] });
      setExtendDialogOpen(false);
      enqueueSnackbar('Trial extended', { variant: 'success' });
    }
  });

  if (subscriptions.isLoading || clinics.isLoading) return <LinearProgress />;

  const handleEdit = (sub) => {
    setSelectedClinic(sub.clinicId);
    setEditData({ plan: sub.plan, status: sub.status, endDate: sub.endDate || '' });
    setEditDialogOpen(true);
  };

  const handleExtend = (sub) => {
    setSelectedClinic(sub.clinicId);
    setExtendDialogOpen(true);
  };

  const getClinicName = (id) => clinics.data?.content?.find(c => c.id === id)?.name || id;

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h4">Subscription Management</Typography>
        <Typography color="text.secondary">Manage plans and expiry dates for all clinics.</Typography>
      </Box>

      <Card>
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Clinic</TableCell>
                <TableCell>Plan</TableCell>
                <TableCell>Status</TableCell>
                <TableCell>Start Date</TableCell>
                <TableCell>End Date</TableCell>
                <TableCell align="right">Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {subscriptions.data?.map((sub) => (
                <TableRow key={sub.id}>
                  <TableCell fontWeight={500}>{getClinicName(sub.clinicId)}</TableCell>
                  <TableCell><Chip label={sub.plan} size="small" color="primary" variant="outlined" /></TableCell>
                  <TableCell>
                    <Chip 
                      label={sub.status} 
                      size="small" 
                      color={sub.status === 'ACTIVE' ? 'success' : 'default'} 
                    />
                  </TableCell>
                  <TableCell>{sub.startDate || 'N/A'}</TableCell>
                  <TableCell>{sub.endDate || 'N/A'}</TableCell>
                  <TableCell align="right">
                    <Stack direction="row" spacing={1} justifyContent="flex-end">
                      {sub.plan === 'TRIAL' && (
                        <Button 
                          size="small" 
                          startIcon={<Extension />} 
                          onClick={() => handleExtend(sub)}
                        >
                          Extend
                        </Button>
                      )}
                      <IconButton size="small" onClick={() => handleEdit(sub)}>
                        <Edit fontSize="small" />
                      </IconButton>
                    </Stack>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      </Card>

      {/* Edit Dialog */}
      <Dialog open={editDialogOpen} onClose={() => setEditDialogOpen(false)} fullWidth maxWidth="xs">
        <DialogTitle>Update Subscription</DialogTitle>
        <DialogContent>
          <Stack spacing={3} sx={{ mt: 1 }}>
            <TextField
              select
              fullWidth
              label="Plan"
              value={editData.plan}
              onChange={(e) => setEditData({ ...editData, plan: e.target.value })}
            >
              <MenuItem value="TRIAL">Trial</MenuItem>
              <MenuItem value="STARTER">Starter</MenuItem>
              <MenuItem value="PROFESSIONAL">Professional</MenuItem>
              <MenuItem value="ENTERPRISE">Enterprise</MenuItem>
            </TextField>
            <TextField
              select
              fullWidth
              label="Status"
              value={editData.status}
              onChange={(e) => setEditData({ ...editData, status: e.target.value })}
            >
              <MenuItem value="ACTIVE">Active</MenuItem>
              <MenuItem value="SUSPENDED">Suspended</MenuItem>
              <MenuItem value="EXPIRED_TRIAL">Expired Trial</MenuItem>
              <MenuItem value="INACTIVE">Inactive</MenuItem>
            </TextField>
            <TextField
              type="date"
              fullWidth
              label="End Date"
              value={editData.endDate}
              onChange={(e) => setEditData({ ...editData, endDate: e.target.value })}
              InputLabelProps={{ shrink: true }}
            />
          </Stack>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setEditDialogOpen(false)}>Cancel</Button>
          <Button 
            variant="contained" 
            onClick={() => updateSub.mutate({ clinicId: selectedClinic, params: editData })}
            disabled={updateSub.isPending}
          >
            Save Changes
          </Button>
        </DialogActions>
      </Dialog>

      {/* Extend Trial Dialog */}
      <Dialog open={extendDialogOpen} onClose={() => setExtendDialogOpen(false)}>
        <DialogTitle>Extend Trial</DialogTitle>
        <DialogContent>
          <Typography variant="body2" sx={{ mb: 2 }}>
            Extend trial for {getClinicName(selectedClinic)}
          </Typography>
          <TextField
            type="number"
            fullWidth
            label="Additional Days"
            value={extendDays}
            onChange={(e) => setExtendDays(e.target.value)}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setExtendDialogOpen(false)}>Cancel</Button>
          <Button 
            variant="contained" 
            onClick={() => extendTrial.mutate({ clinicId: selectedClinic, days: extendDays })}
            disabled={extendTrial.isPending}
          >
            Extend Trial
          </Button>
        </DialogActions>
      </Dialog>
    </Stack>
  );
}
