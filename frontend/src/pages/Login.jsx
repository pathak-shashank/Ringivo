import { useState } from 'react';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { Box, Button, Container, Paper, Stack, TextField, Typography } from '@mui/material';
import { useAuth } from '../context/AuthContext.jsx';

export default function Login() {
  const { login, isAuthenticated } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [serverError, setServerError] = useState('');
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm({
    defaultValues: {
      email: 'admin@ringivo.local',
      password: 'Ringivo@12345'
    }
  });

  if (isAuthenticated) {
    return <Navigate to="/dashboard" replace />;
  }

  const onSubmit = async (values) => {
    setServerError('');
    try {
      await login(values);
      navigate(location.state?.from?.pathname || '/dashboard', { replace: true });
    } catch (error) {
      setServerError(error.response?.data?.message || 'Unable to sign in');
    }
  };

  return (
    <Box sx={{ minHeight: '100vh', display: 'grid', placeItems: 'center', bgcolor: 'background.default', p: 2 }}>
      <Container maxWidth="xs">
        <Paper component="form" onSubmit={handleSubmit(onSubmit)} sx={{ p: 4, border: '1px solid', borderColor: 'divider' }}>
          <Stack spacing={2.5}>
            <Box>
              <Box component="img" src="/logo.png" alt="Ringivo" sx={{ height: 38, mb: 1, cursor: 'pointer' }} onClick={() => navigate('/')} />
              <Typography color="text.secondary">Clinic automation console</Typography>
            </Box>
            <TextField
              label="Email"
              type="email"
              autoComplete="email"
              error={Boolean(errors.email)}
              helperText={errors.email?.message}
              {...register('email', { required: 'Email is required' })}
            />
            <TextField
              label="Password"
              type="password"
              autoComplete="current-password"
              error={Boolean(errors.password)}
              helperText={errors.password?.message}
              {...register('password', { required: 'Password is required' })}
            />
            {serverError && <Typography color="error" variant="body2">{serverError}</Typography>}
            <Button type="submit" variant="contained" disabled={isSubmitting} fullWidth>
              {isSubmitting ? 'Signing in...' : 'Sign in'}
            </Button>
            <Box sx={{ textAlign: 'center', pt: 2, borderTop: '1px solid', borderColor: 'divider' }}>
              <Typography variant="body2" color="text.secondary" gutterBottom>
                Don't have an account?
              </Typography>
              <Button
                variant="text"
                onClick={() => navigate('/register')}
                sx={{ textTransform: 'none', fontSize: '1rem' }}
              >
                Start your free trial →
              </Button>
            </Box>
            <Typography variant="caption" color="text.secondary">
              Demo admin: admin@ringivo.local / Ringivo@12345
            </Typography>
          </Stack>
        </Paper>
      </Container>
    </Box>
  );
}
