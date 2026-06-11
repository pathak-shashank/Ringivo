import { Box, Card, CardContent, Chip, Grid2, Stack, TextField, Typography } from '@mui/material';
import { useAuth } from '../context/AuthContext.jsx';

export default function Profile() {
  const { user } = useAuth();

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h4">Profile</Typography>
        <Typography color="text.secondary">Signed-in account and tenant context.</Typography>
      </Box>
      <Card>
        <CardContent>
          <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" spacing={2} sx={{ mb: 2 }}>
            <Box>
              <Typography variant="h6">{user?.name}</Typography>
              <Typography color="text.secondary">{user?.email}</Typography>
            </Box>
            <Chip label={user?.role} color="primary" />
          </Stack>
          <Grid2 container spacing={2}>
            <Grid2 size={{ xs: 12, md: 6 }}><TextField fullWidth label="Clinic" value={user?.clinicName || '-'} InputProps={{ readOnly: true }} /></Grid2>
            <Grid2 size={{ xs: 12, md: 6 }}><TextField fullWidth label="Clinic ID" value={user?.clinicId || '-'} InputProps={{ readOnly: true }} /></Grid2>
            <Grid2 size={{ xs: 12, md: 6 }}><TextField fullWidth label="User ID" value={user?.id || '-'} InputProps={{ readOnly: true }} /></Grid2>
            <Grid2 size={{ xs: 12, md: 6 }}><TextField fullWidth label="Role" value={user?.role || '-'} InputProps={{ readOnly: true }} /></Grid2>
          </Grid2>
        </CardContent>
      </Card>
    </Stack>
  );
}
