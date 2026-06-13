import { useQuery } from '@tanstack/react-query';
import {
  Box,
  Card,
  CardContent,
  Grid2,
  LinearProgress,
  Stack,
  Typography,
  useTheme
} from '@mui/material';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip as RechartsTooltip,
  XAxis,
  YAxis
} from 'recharts';
import { adminApi } from '../../api/admin.js';

export default function AdminDashboard() {
  const theme = useTheme();
  const stats = useQuery({ queryKey: ['admin', 'stats'], queryFn: adminApi.getStats });
  const revenue = useQuery({ queryKey: ['admin', 'revenue'], queryFn: adminApi.getRevenue });

  if (stats.isLoading || revenue.isLoading) return <LinearProgress />;

  const s = stats.data;
  const r = revenue.data;

  const summaryCards = [
    { label: 'Total Clinics', value: (s?.activeClinics || 0) + (s?.suspendedClinics || 0) + (s?.expiredTrialClinics || 0) },
    { label: 'Active Clinics', value: s?.activeClinics || 0, color: 'success.main' },
    { label: 'Trial Clinics', value: s?.activeTrialClinics || 0, color: 'info.main' },
    { label: 'Expired Trials', value: s?.expiredTrialClinics || 0, color: 'error.main' },
    { label: 'Paid Clinics', value: s?.paidActiveClinics || 0, color: 'secondary.main' },
    { label: 'Monthly Revenue', value: `$${(r?.estimatedMRR || 0).toLocaleString()}`, color: 'primary.main' },
    { label: 'Appointments', value: (s?.totalAppointments || 0).toLocaleString() },
    { label: 'Recovered Calls', value: (s?.recoveredCalls || 0).toLocaleString(), color: 'success.main' }
  ];

  const pieData = r?.revenueByPlan?.map(item => ({
    name: item.plan,
    value: item.clinicCount
  })) || [];

  const COLORS = [theme.palette.primary.main, theme.palette.secondary.main, theme.palette.info.main];

  const barData = r?.revenueByPlan?.map(item => ({
    name: item.plan,
    revenue: item.estimatedMonthlyRevenue
  })) || [];

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h4">SaaS Admin Dashboard</Typography>
        <Typography color="text.secondary">Comprehensive overview of clinics and revenue.</Typography>
      </Box>

      <Grid2 container spacing={2}>
        {summaryCards.map((card) => (
          <Grid2 key={card.label} size={{ xs: 12, sm: 6, md: 3 }}>
            <Card sx={{ height: '100%' }}>
              <CardContent>
                <Typography variant="overline" color="text.secondary" sx={{ fontWeight: 700 }}>{card.label}</Typography>
                <Typography variant="h4" sx={{ color: card.color || 'text.primary', mt: 1 }}>{card.value}</Typography>
              </CardContent>
            </Card>
          </Grid2>
        ))}
      </Grid2>

      <Grid2 container spacing={2}>
        <Grid2 size={{ xs: 12, md: 6 }}>
          <Card sx={{ p: 2 }}>
            <Typography variant="h6" sx={{ mb: 2 }}>Subscription Distribution</Typography>
            <Box sx={{ height: 300 }}>
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={pieData}
                    cx="50%"
                    cy="50%"
                    innerRadius={60}
                    outerRadius={80}
                    paddingAngle={5}
                    dataKey="value"
                  >
                    {pieData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                    ))}
                  </Pie>
                  <RechartsTooltip />
                  <Legend />
                </PieChart>
              </ResponsiveContainer>
            </Box>
          </Card>
        </Grid2>
        <Grid2 size={{ xs: 12, md: 6 }}>
          <Card sx={{ p: 2 }}>
            <Typography variant="h6" sx={{ mb: 2 }}>Monthly Revenue by Plan</Typography>
            <Box sx={{ height: 300 }}>
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={barData}>
                  <CartesianGrid strokeDasharray="3 3" vertical={false} />
                  <XAxis dataKey="name" />
                  <YAxis />
                  <RechartsTooltip />
                  <Bar dataKey="revenue" fill={theme.palette.primary.main} radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </Box>
          </Card>
        </Grid2>
      </Grid2>
    </Stack>
  );
}
