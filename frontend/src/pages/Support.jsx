import { useForm } from 'react-hook-form';
import { useSnackbar } from 'notistack';
import { Box, Button, Card, CardContent, Grid2, Stack, TextField, Typography } from '@mui/material';
import { Send } from '@mui/icons-material';
import { supportApi } from '../api/support.js';
import { useAuth } from '../context/AuthContext.jsx';

export default function Support() {
  const { user } = useAuth();
  const { enqueueSnackbar } = useSnackbar();
  const { register, handleSubmit, reset, formState: { isSubmitting } } = useForm({
    defaultValues: {
      name: user?.name || '',
      email: user?.email || '',
      subject: '',
      message: ''
    }
  });

  const onSubmit = async (values) => {
    try {
      const response = await supportApi.submit(values);
      enqueueSnackbar(response.message, { variant: 'success' });
      reset({ name: user?.name || '', email: user?.email || '', subject: '', message: '' });
    } catch (error) {
      enqueueSnackbar(error.response?.data?.message || 'Unable to submit support request', { variant: 'error' });
    }
  };

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h4">Support</Typography>
        <Typography color="text.secondary">Send implementation or operations requests.</Typography>
      </Box>
      <Card>
        <CardContent>
          <Box component="form" onSubmit={handleSubmit(onSubmit)}>
            <Grid2 container spacing={2}>
              <Grid2 size={{ xs: 12, md: 6 }}><TextField fullWidth label="Name" {...register('name', { required: true })} /></Grid2>
              <Grid2 size={{ xs: 12, md: 6 }}><TextField fullWidth type="email" label="Email" {...register('email', { required: true })} /></Grid2>
              <Grid2 size={{ xs: 12 }}><TextField fullWidth label="Subject" {...register('subject', { required: true })} /></Grid2>
              <Grid2 size={{ xs: 12 }}><TextField fullWidth multiline minRows={6} label="Message" {...register('message', { required: true })} /></Grid2>
              <Grid2 size={{ xs: 12 }}><Button type="submit" variant="contained" startIcon={<Send />} disabled={isSubmitting}>Submit</Button></Grid2>
            </Grid2>
          </Box>
        </CardContent>
      </Card>
    </Stack>
  );
}
