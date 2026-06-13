import { useQuery } from '@tanstack/react-query';
import {
  Box,
  Card,
  CardContent,
  Grid2,
  LinearProgress,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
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

export default function RevenueDashboard() {
  const theme = useTheme();
  const revenue = useQuery({ queryKey: ['admin', 'revenue'], queryFn: adminApi.getRevenue });

  if (revenue.isLoading) return <LinearProgress />;

  const r = revenue.data;

  const pieData = r?.revenueByPlan?.map(item => ({
    name: item.plan,
    value: item.estimatedMonthlyRevenue
  })) || [];

  const COLORS = [theme.palette.primary.main, theme.palette.secondary.main, theme.palette.info.main];

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h4">Revenue Dashboard</Typography>
        <Typography color="text.secondary">Financial metrics and subscription breakdown.</Typography>
      </Box>

      <Grid2 container spacing={2}>
        <Grid2 size={{ xs: 12, md: 6 }}>
          <Card>
            <CardContent>
              <Typography variant="overline" color="text.secondary">Estimated MRR</Typography>
              <Typography variant="h3" color="primary.main">${r?.estimatedMRR?.toLocaleString()}</Typography>
            </CardContent>
          </Card>
        </Grid2>
        <Grid2 size={{ xs: 12, md: 6 }}>
          <Card>
            <CardContent>
              <Typography variant="overline" color="text.secondary">Estimated ARR</Typography>
              <Typography variant="h3" color="secondary.main">${r?.estimatedARR?.toLocaleString()}</Typography>
            </CardContent>
          </Card>
        </Grid2>
      </Grid2>

      <Grid2 container spacing={2}>
        <Grid2 size={{ xs: 12, md: 7 }}>
          <Card sx={{ p: 2 }}>
            <Typography variant="h6" sx={{ mb: 2 }}>Revenue by Plan</Typography>
            <TableContainer>
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell>Plan</TableCell>
                    <TableCell align="right">Clinics</TableCell>
                    <TableCell align="right">Monthly Revenue</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {r?.revenueByPlan?.map((item) => (
                    <TableRow key={item.plan}>
                      <TableCell>{item.plan}</TableCell>
                      <TableCell align="right">{item.clinicCount}</TableCell>
                      <TableCell align="right">${item.estimatedMonthlyRevenue?.toLocaleString()}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          </Card>
        </Grid2>
        <Grid2 size={{ xs: 12, md: 5 }}>
          <Card sx={{ p: 2 }}>
            <Typography variant="h6" sx={{ mb: 2 }}>Revenue Distribution</Typography>
            <Box sx={{ height: 250 }}>
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={pieData}
                    cx="50%"
                    cy="50%"
                    outerRadius={80}
                    dataKey="value"
                    label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                  >
                    {pieData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                    ))}
                  </Pie>
                  <RechartsTooltip />
                </PieChart>
              </ResponsiveContainer>
            </Box>
          </Card>
        </Grid2>
      </Grid2>
    </Stack>
  );
}
