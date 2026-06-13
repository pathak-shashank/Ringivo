import React from 'react';
import { 
  Box, 
  Button, 
  Container, 
  Typography, 
  Stack, 
  Grid, 
  Card, 
  CardContent,
  AppBar,
  Toolbar,
  useTheme,
  useMediaQuery
} from '@mui/material';
import { 
  WhatsApp, 
  PhoneInTalk, 
  CalendarMonth, 
  AutoGraph,
  SmartToy,
  VerifiedUser
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

const FeatureCard = ({ icon, title, description }) => (
  <Card sx={{ height: '100%', display: 'flex', flexDirection: 'column', transition: '0.3s', '&:hover': { transform: 'translateY(-5px)', boxShadow: 6 } }}>
    <CardContent sx={{ flexGrow: 1, textAlign: 'center' }}>
      <Box sx={{ mb: 2, color: 'primary.main', display: 'flex', justifyContent: 'center' }}>
        {icon}
      </Box>
      <Typography gutterBottom variant="h5" component="h2" sx={{ fontWeight: 600 }}>
        {title}
      </Typography>
      <Typography color="text.secondary">
        {description}
      </Typography>
    </CardContent>
  </Card>
);

export default function LandingPage() {
  const { isAuthenticated } = useAuth();
  const navigate = useNavigate();
  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('md'));

  const handleCTA = () => {
    if (isAuthenticated) {
      navigate('/dashboard');
    } else {
      navigate('/register');
    }
  };

  return (
    <Box sx={{ flexGrow: 1, bgcolor: 'background.paper' }}>
      {/* Navigation */}
      <AppBar position="static" color="transparent" elevation={0} sx={{ borderBottom: '1px solid', borderColor: 'divider' }}>
        <Container maxWidth="lg">
          <Toolbar disableGutters sx={{ justifyContent: 'space-between' }}>
            <Box component="img" src="/logo.png" alt="Ringivo" sx={{ height: 38, cursor: 'pointer' }} onClick={() => navigate('/')} />
            <Stack direction="row" spacing={2}>
              {isAuthenticated ? (
                <Button variant="contained" onClick={() => navigate('/dashboard')}>Dashboard</Button>
              ) : (
                <>
                  <Button variant="text" onClick={() => navigate('/login')}>Login</Button>
                  <Button variant="contained" onClick={() => navigate('/register')}>Get Started</Button>
                </>
              )}
            </Stack>
          </Toolbar>
        </Container>
      </AppBar>

      {/* Hero Section */}
      <Box sx={{ 
        pt: 12, 
        pb: 10, 
        background: 'linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%)',
        textAlign: 'center'
      }}>
        <Container maxWidth="md">
          <Typography variant="h2" component="h1" gutterBottom sx={{ fontWeight: 800, fontSize: { xs: '2.5rem', md: '4rem' } }}>
            Automate Your Clinic's <span style={{ color: '#00a884' }}>WhatsApp</span> Growth
          </Typography>
          <Typography variant="h5" color="text.secondary" paragraph sx={{ mb: 6, fontSize: { xs: '1.1rem', md: '1.4rem' } }}>
            Never miss a patient again. Convert missed calls into WhatsApp bookings automatically. 
            Streamline your clinic with Ringivo.
          </Typography>
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={3} justifyContent="center">
            <Button variant="contained" size="large" onClick={handleCTA} sx={{ px: 6, py: 1.5, fontSize: '1.1rem', borderRadius: 8 }}>
              Start Free Trial
            </Button>
            <Button variant="outlined" size="large" onClick={() => navigate('/booking-simulator')} sx={{ px: 6, py: 1.5, fontSize: '1.1rem', borderRadius: 8 }}>
              Live Demo
            </Button>
          </Stack>
        </Container>
      </Box>

      {/* Features Section */}
      <Container sx={{ py: 12 }} maxWidth="lg">
        <Typography variant="h3" textAlign="center" gutterBottom sx={{ fontWeight: 700, mb: 8 }}>
          Why Choose Ringivo?
        </Typography>
        <Grid container spacing={4}>
          <Grid item xs={12} sm={6} md={4}>
            <FeatureCard 
              icon={<WhatsApp sx={{ fontSize: 50 }} />}
              title="WhatsApp Automation"
              description="Automatic follow-ups on WhatsApp for every missed call. Keep the conversation going even when you're busy."
            />
          </Grid>
          <Grid item xs={12} sm={6} md={4}>
            <FeatureCard 
              icon={<SmartToy sx={{ fontSize: 50 }} />}
              title="AI Booking Bot"
              description="Let our intelligent bot handle appointment bookings 24/7 via WhatsApp. No human intervention needed."
            />
          </Grid>
          <Grid item xs={12} sm={6} md={4}>
            <FeatureCard 
              icon={<PhoneInTalk sx={{ fontSize: 50 }} />}
              title="Smart IVR"
              description="Professional IVR greetings for your clinic. Route calls efficiently and track every interaction."
            />
          </Grid>
          <Grid item xs={12} sm={6} md={4}>
            <FeatureCard 
              icon={<CalendarMonth sx={{ fontSize: 50 }} />}
              title="Doctor Schedule"
              description="Manage doctor availability, away times, and concurrent booking limits with ease."
            />
          </Grid>
          <Grid item xs={12} sm={6} md={4}>
            <FeatureCard 
              icon={<AutoGraph sx={{ fontSize: 50 }} />}
              title="Growth Analytics"
              description="Track missed call recovery rates and booking trends. Data-driven insights to grow your practice."
            />
          </Grid>
          <Grid item xs={12} sm={6} md={4}>
            <FeatureCard 
              icon={<VerifiedUser sx={{ fontSize: 50 }} />}
              title="HIPAA Compliant"
              description="Secure and private handling of patient data. Your trust and patient privacy are our top priorities."
            />
          </Grid>
        </Grid>
      </Container>

      {/* Footer */}
      <Box sx={{ bgcolor: 'grey.900', color: 'white', py: 6 }}>
        <Container maxWidth="lg">
          <Grid container spacing={4} justifyContent="space-between">
            <Grid item xs={12} md={4}>
              <Box sx={{ bgcolor: 'white', p: 1, borderRadius: 1, display: 'inline-block', mb: 2 }}>
                <Box component="img" src="/logo.png" alt="Ringivo" sx={{ height: 38, display: 'block' }} />
              </Box>
              <Typography variant="body2" sx={{ opacity: 0.7 }}>
                The ultimate communication platform for modern clinics. 
                Convert every missed opportunity into a happy patient.
              </Typography>
            </Grid>
            <Grid item xs={12} md={4} sx={{ textAlign: { md: 'right' } }}>
              <Typography variant="h6" sx={{ fontWeight: 700, mb: 2 }}>Contact Us</Typography>
              <Typography variant="body2" sx={{ opacity: 0.7 }}>
                support@ringivo.local<br />
                +91 98100 00111
              </Typography>
            </Grid>
          </Grid>
          <Box sx={{ mt: 6, pt: 3, borderTop: '1px solid rgba(255,255,255,0.1)', textAlign: 'center' }}>
            <Typography variant="body2" sx={{ opacity: 0.5 }}>
              © {new Date().getFullYear()} Ringivo. All rights reserved.
            </Typography>
          </Box>
        </Container>
      </Box>
    </Box>
  );
}
