import { useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  Box,
  Card,
  CardContent,
  Chip,
  Divider,
  Grid2,
  LinearProgress,
  Stack,
  Typography
} from '@mui/material';
import { adminApi } from '../../api/admin.js';

export default function ClinicDetails() {
  const { id } = useParams();
  const clinic = useQuery({
    queryKey: ['admin', 'clinics', id],
    queryFn: () => adminApi.getClinic(id)
  });

  if (clinic.isLoading) return <LinearProgress />;

  const c = clinic.data;

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h4">{c?.name}</Typography>
        <Typography color="text.secondary">Clinic ID: {id}</Typography>
      </Box>

      <Grid2 container spacing={3}>
        <Grid2 size={{ xs: 12, md: 8 }}>
          <Card>
            <CardContent>
              <Typography variant="h6" sx={{ mb: 2 }}>Clinic Information</Typography>
              <Grid2 container spacing={2}>
                <Grid2 size={{ xs: 12, sm: 6 }}>
                  <Typography variant="caption" color="text.secondary">Clinic Name</Typography>
                  <Typography variant="body1" fontWeight={500}>{c?.name}</Typography>
                </Grid2>
                <Grid2 size={{ xs: 12, sm: 6 }}>
                  <Typography variant="caption" color="text.secondary">Owner Name</Typography>
                  <Typography variant="body1" fontWeight={500}>{c?.ownerName}</Typography>
                </Grid2>
                <Grid2 size={{ xs: 12, sm: 6 }}>
                  <Typography variant="caption" color="text.secondary">Email Address</Typography>
                  <Typography variant="body1" fontWeight={500}>{c?.email}</Typography>
                </Grid2>
                <Grid2 size={{ xs: 12, sm: 6 }}>
                  <Typography variant="caption" color="text.secondary">Mobile Number</Typography>
                  <Typography variant="body1" fontWeight={500}>{c?.phone}</Typography>
                </Grid2>
                <Grid2 size={{ xs: 12, sm: 6 }}>
                  <Typography variant="caption" color="text.secondary">WhatsApp Number</Typography>
                  <Typography variant="body1" fontWeight={500}>{c?.whatsappNumber}</Typography>
                </Grid2>
                <Grid2 size={{ xs: 12, sm: 6 }}>
                  <Typography variant="caption" color="text.secondary">Specialization</Typography>
                  <Typography variant="body1" fontWeight={500}>{c?.specialization || 'Not specified'}</Typography>
                </Grid2>
                <Grid2 size={{ xs: 12, sm: 6 }}>
                  <Typography variant="caption" color="text.secondary">Number of Doctors</Typography>
                  <Typography variant="body1" fontWeight={500}>{c?.numberOfDoctors || 0}</Typography>
                </Grid2>
                <Grid2 size={{ xs: 12 }}>
                  <Typography variant="caption" color="text.secondary">Address</Typography>
                  <Typography variant="body1" fontWeight={500}>{c?.address}</Typography>
                </Grid2>
              </Grid2>
            </CardContent>
          </Card>
        </Grid2>

        <Grid2 size={{ xs: 12, md: 4 }}>
          <Stack spacing={3}>
            <Card>
              <CardContent>
                <Typography variant="h6" sx={{ mb: 2 }}>Subscription</Typography>
                <Stack spacing={2}>
                  <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
                    <Typography color="text.secondary">Plan</Typography>
                    <Chip label={c?.subscriptionPlan} color="primary" size="small" />
                  </Box>
                  <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
                    <Typography color="text.secondary">Status</Typography>
                    <Chip label={c?.status} color={c?.status === 'ACTIVE' ? 'success' : 'error'} size="small" />
                  </Box>
                  <Divider />
                  <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
                    <Typography color="text.secondary">Start Date</Typography>
                    <Typography variant="body2">{c?.subscriptionStartDate || c?.trialStartDate || 'N/A'}</Typography>
                  </Box>
                  <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
                    <Typography color="text.secondary">End Date</Typography>
                    <Typography variant="body2">{c?.subscriptionEndDate || c?.trialEndDate || 'N/A'}</Typography>
                  </Box>
                  {c?.subscriptionPlan === 'TRIAL' && (
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', bgcolor: 'info.light', p: 1, borderRadius: 1 }}>
                      <Typography variant="body2" color="info.contrastText">Trial Days Remaining</Typography>
                      <Typography variant="body2" fontWeight={700} color="info.contrastText">
                        {Math.max(0, Math.ceil((new Date(c?.trialEndDate) - new Date()) / (1000 * 60 * 60 * 24)))}
                      </Typography>
                    </Box>
                  )}
                </Stack>
              </CardContent>
            </Card>

            <Card>
              <CardContent>
                <Typography variant="h6" sx={{ mb: 2 }}>Quick Stats</Typography>
                <Stack spacing={1}>
                  <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
                    <Typography variant="body2" color="text.secondary">Total Patients</Typography>
                    <Typography variant="body2" fontWeight={700}>Coming Soon</Typography>
                  </Box>
                  <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
                    <Typography variant="body2" color="text.secondary">Appointments</Typography>
                    <Typography variant="body2" fontWeight={700}>Coming Soon</Typography>
                  </Box>
                  <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
                    <Typography variant="body2" color="text.secondary">Missed Calls</Typography>
                    <Typography variant="body2" fontWeight={700}>Coming Soon</Typography>
                  </Box>
                </Stack>
              </CardContent>
            </Card>
          </Stack>
        </Grid2>
      </Grid2>
    </Stack>
  );
}
