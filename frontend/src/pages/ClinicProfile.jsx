import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import {
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  Divider,
  Grid2,
  LinearProgress,
  Stack,
  TextField,
  Typography
} from '@mui/material';
import { Save } from '@mui/icons-material';
import { adminApi } from '../api/admin.js';

export default function ClinicProfile() {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  
  const profile = useQuery({ 
    queryKey: ['clinic', 'profile'], 
    queryFn: adminApi.getClinicProfile 
  });

  const update = useMutation({
    mutationFn: adminApi.updateClinicProfile,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['clinic', 'profile'] });
      enqueueSnackbar('Clinic profile updated', { variant: 'success' });
    },
    onError: (error) => enqueueSnackbar(error.response?.data?.message || 'Unable to update profile', { variant: 'error' })
  });

  const { register, handleSubmit, reset } = useForm();

  useEffect(() => {
    if (profile.data) {
      reset(profile.data);
    }
  }, [reset, profile.data]);

  if (profile.isLoading) return <LinearProgress />;

  const p = profile.data;

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h4">Clinic Profile</Typography>
        <Typography color="text.secondary">Manage your clinic details and contact information.</Typography>
      </Box>

      <Card>
        <CardContent>
          <Box component="form" onSubmit={handleSubmit((values) => update.mutate(values))}>
            <Typography variant="h6" sx={{ mb: 2 }}>General Information</Typography>
            <Grid2 container spacing={2}>
              <Grid2 size={{ xs: 12, md: 6 }}>
                <TextField fullWidth label="Clinic Name" {...register('name', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}>
                <TextField fullWidth label="Owner Name" {...register('ownerName')} />
              </Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}>
                <TextField fullWidth label="Email" {...register('email', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}>
                <TextField fullWidth label="Mobile" {...register('phone', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}>
                <TextField fullWidth label="WhatsApp Number" {...register('whatsappNumber', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}>
                <TextField fullWidth label="Specialization" {...register('specialization')} />
              </Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}>
                <TextField fullWidth type="number" label="Number of Doctors" {...register('numberOfDoctors')} />
              </Grid2>
              <Grid2 size={{ xs: 12 }}>
                <TextField fullWidth multiline rows={2} label="Address" {...register('address', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12 }}>
                <Button type="submit" startIcon={<Save />} variant="contained" disabled={update.isPending}>
                  Save Profile
                </Button>
              </Grid2>
            </Grid2>
          </Box>
        </CardContent>
      </Card>

      <Card>
        <CardContent>
          <Typography variant="h6" sx={{ mb: 2 }}>Subscription Details (Read-only)</Typography>
          <Grid2 container spacing={2}>
            <Grid2 size={{ xs: 12, sm: 4 }}>
              <Typography variant="caption" color="text.secondary">Current Plan</Typography>
              <Box sx={{ mt: 0.5 }}>
                <Chip label={p?.subscriptionPlan} color="primary" variant="outlined" />
              </Box>
            </Grid2>
            <Grid2 size={{ xs: 12, sm: 4 }}>
              <Typography variant="caption" color="text.secondary">Status</Typography>
              <Box sx={{ mt: 0.5 }}>
                <Chip label={p?.status} color={p?.status === 'ACTIVE' ? 'success' : 'error'} />
              </Box>
            </Grid2>
            <Grid2 size={{ xs: 12, sm: 4 }}>
              <Typography variant="caption" color="text.secondary">Trial End Date</Typography>
              <Typography variant="body1" fontWeight={500}>{p?.trialEndDate || 'N/A'}</Typography>
            </Grid2>
          </Grid2>
        </CardContent>
      </Card>
    </Stack>
  );
}
