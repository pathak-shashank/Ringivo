import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  FormControlLabel,
  Grid2,
  LinearProgress,
  MenuItem,
  Stack,
  Switch,
  TextField,
  Typography
} from '@mui/material';
import { Save } from '@mui/icons-material';
import { settingsApi } from '../api/settings.js';

export default function Settings() {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const clinic = useQuery({ queryKey: ['clinic'], queryFn: settingsApi.clinic });
  const settings = useQuery({ queryKey: ['settings'], queryFn: settingsApi.get });
  const whatsapp = useQuery({ queryKey: ['whatsapp-settings'], queryFn: settingsApi.whatsapp });
  const update = useMutation({
    mutationFn: settingsApi.update,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['settings'] });
      enqueueSnackbar('Settings updated', { variant: 'success' });
    },
    onError: (error) => enqueueSnackbar(error.response?.data?.message || 'Unable to update settings', { variant: 'error' })
  });
  const updateWhatsapp = useMutation({
    mutationFn: settingsApi.updateWhatsapp,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['whatsapp-settings'] });
      enqueueSnackbar('WhatsApp settings updated', { variant: 'success' });
    },
    onError: (error) => enqueueSnackbar(error.response?.data?.message || 'Unable to update WhatsApp settings', { variant: 'error' })
  });
  const { register, handleSubmit, reset } = useForm();
  const {
    register: registerWhatsapp,
    handleSubmit: handleWhatsappSubmit,
    reset: resetWhatsapp,
    watch: watchWhatsapp
  } = useForm();

  useEffect(() => {
    if (settings.data) {
      reset(settings.data);
    }
  }, [reset, settings.data]);

  useEffect(() => {
    if (whatsapp.data) {
      resetWhatsapp({
        phoneNumber: whatsapp.data.phoneNumber || clinic.data?.whatsappNumber || '',
        phoneNumberId: whatsapp.data.phoneNumberId || '',
        businessAccountId: whatsapp.data.businessAccountId || '',
        accessToken: '',
        status: whatsapp.data.status || 'NOT_CONNECTED',
        enabled: Boolean(whatsapp.data.enabled)
      });
    }
  }, [clinic.data?.whatsappNumber, resetWhatsapp, whatsapp.data]);

  const whatsappEnabled = watchWhatsapp('enabled');

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h4">Settings</Typography>
        <Typography color="text.secondary">Clinic profile, working hours, slots, and booking limits.</Typography>
      </Box>

      {(clinic.isLoading || settings.isLoading || whatsapp.isLoading) && <LinearProgress />}

      <Card>
        <CardContent>
          <Typography variant="h6" sx={{ mb: 2 }}>Clinic</Typography>
          <Grid2 container spacing={2}>
            <Grid2 size={{ xs: 12, md: 6 }}><TextField fullWidth label="Name" value={clinic.data?.name || ''} InputProps={{ readOnly: true }} /></Grid2>
            <Grid2 size={{ xs: 12, md: 6 }}><TextField fullWidth label="Timezone" value={clinic.data?.timezone || ''} InputProps={{ readOnly: true }} /></Grid2>
            <Grid2 size={{ xs: 12, md: 6 }}><TextField fullWidth label="Phone" value={clinic.data?.phone || ''} InputProps={{ readOnly: true }} /></Grid2>
            <Grid2 size={{ xs: 12, md: 6 }}><TextField fullWidth label="WhatsApp" value={clinic.data?.whatsappNumber || ''} InputProps={{ readOnly: true }} /></Grid2>
            <Grid2 size={{ xs: 12 }}><TextField fullWidth label="Address" value={clinic.data?.address || ''} InputProps={{ readOnly: true }} /></Grid2>
          </Grid2>
        </CardContent>
      </Card>

      <Card>
        <CardContent>
          <Box component="form" onSubmit={handleWhatsappSubmit((values) => updateWhatsapp.mutate({
            ...values,
            enabled: Boolean(values.enabled)
          }))}>
            <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" spacing={2} sx={{ mb: 2 }}>
              <Box>
                <Typography variant="h6">WhatsApp Cloud API</Typography>
                <Typography variant="body2" color="text.secondary">
                  Connect this clinic's own WhatsApp Business Platform number. Leave disabled to use local/demo simulation.
                </Typography>
              </Box>
              <Stack direction="row" spacing={1} alignItems="center">
                <Chip
                  label={whatsapp.data?.status || 'NOT_CONNECTED'}
                  color={whatsapp.data?.status === 'CONNECTED' ? 'success' : 'default'}
                  variant="outlined"
                />
                {whatsapp.data?.usingGlobalFallback && <Chip label="Global demo fallback" color="info" variant="outlined" />}
              </Stack>
            </Stack>

            <Alert severity="info" sx={{ mb: 2 }}>
              For production, each clinic needs its own Phone Number ID and access token from Meta. The token is write-only here; saved tokens are not displayed again.
            </Alert>

            <Grid2 container spacing={2}>
              <Grid2 size={{ xs: 12, md: 6 }}>
                <TextField fullWidth label="WhatsApp Number" InputLabelProps={{ shrink: true }} {...registerWhatsapp('phoneNumber')} />
              </Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}>
                <TextField fullWidth label="Phone Number ID" InputLabelProps={{ shrink: true }} {...registerWhatsapp('phoneNumberId')} />
              </Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}>
                <TextField fullWidth label="Business Account ID" InputLabelProps={{ shrink: true }} {...registerWhatsapp('businessAccountId')} />
              </Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}>
                <TextField
                  fullWidth
                  type="password"
                  label={whatsapp.data?.accessTokenConfigured ? 'Access Token (saved - enter only to replace)' : 'Access Token'}
                  InputLabelProps={{ shrink: true }}
                  {...registerWhatsapp('accessToken')}
                />
              </Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}>
                <TextField select fullWidth label="Connection Status" InputLabelProps={{ shrink: true }} {...registerWhatsapp('status')}>
                  <MenuItem value="NOT_CONNECTED">Not Connected</MenuItem>
                  <MenuItem value="PENDING">Pending</MenuItem>
                  <MenuItem value="CONNECTED">Connected</MenuItem>
                  <MenuItem value="FAILED">Failed</MenuItem>
                </TextField>
              </Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}>
                <FormControlLabel
                  control={<Switch checked={Boolean(whatsappEnabled)} {...registerWhatsapp('enabled')} />}
                  label="Enable clinic-specific WhatsApp sending"
                />
              </Grid2>
              <Grid2 size={{ xs: 12 }}>
                <Button type="submit" startIcon={<Save />} variant="contained" disabled={updateWhatsapp.isPending}>
                  Save WhatsApp Settings
                </Button>
              </Grid2>
            </Grid2>
          </Box>
        </CardContent>
      </Card>

      <Card>
        <CardContent>
          <Box component="form" onSubmit={handleSubmit((values) => update.mutate({
            ...values,
            slotDurationMinutes: Number(values.slotDurationMinutes),
            dailyAppointmentLimit: Number(values.dailyAppointmentLimit),
            concurrentAppointmentLimit: Number(values.concurrentAppointmentLimit)
          }))}>
            <Typography variant="h6" sx={{ mb: 2 }}>Booking Rules</Typography>
            <Grid2 container spacing={2}>
              <Grid2 size={{ xs: 12, sm: 6, md: 3 }}>
                <TextField fullWidth type="time" label="Opens" InputLabelProps={{ shrink: true }} {...register('workingHoursStart', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12, sm: 6, md: 3 }}>
                <TextField fullWidth type="time" label="Closes" InputLabelProps={{ shrink: true }} {...register('workingHoursEnd', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12, sm: 6, md: 3 }}>
                <TextField fullWidth type="number" label="Slot minutes" InputLabelProps={{ shrink: true }} {...register('slotDurationMinutes', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12, sm: 6, md: 3 }}>
                <TextField fullWidth type="number" label="Daily limit" InputLabelProps={{ shrink: true }} {...register('dailyAppointmentLimit', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12, sm: 6, md: 3 }}>
                <TextField fullWidth type="number" label="Concurrent limit" InputLabelProps={{ shrink: true }} {...register('concurrentAppointmentLimit', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12, md: 9 }}>
                <TextField fullWidth label="Google review link" InputLabelProps={{ shrink: true }} {...register('googleReviewLink', { required: true })} />
              </Grid2>
              <Grid2 size={{ xs: 12 }}>
                <Button type="submit" startIcon={<Save />} variant="contained" disabled={update.isPending}>Save Settings</Button>
              </Grid2>
            </Grid2>
          </Box>
        </CardContent>
      </Card>
    </Stack>
  );
}
