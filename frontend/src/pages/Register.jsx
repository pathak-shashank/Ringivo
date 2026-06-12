import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Container,
  TextField,
  Button,
  Box,
  Stepper,
  Step,
  StepLabel,
  Alert,
  CircularProgress,
  Paper,
  Typography,
  Grid
} from '@mui/material';
import { useSnackbar } from 'notistack';
import { useAuth } from '../context/AuthContext.jsx';

export default function Register() {
  const navigate = useNavigate();
  const { register } = useAuth();
  const { enqueueSnackbar } = useSnackbar();
  const [activeStep, setActiveStep] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const [formData, setFormData] = useState({
    // Clinic info
    clinicName: '',
    address: '',
    timezone: 'Asia/Kolkata',
    phone: '',
    whatsappNumber: '',

    // Admin info
    ownerName: '',
    email: '',
    password: '',
    confirmPassword: '',

    // Optional
    specialization: '',
    numberOfDoctors: ''
  });

  const [formErrors, setFormErrors] = useState({});

  const steps = [
    'Clinic Information',
    'Admin Information',
    'Review & Register'
  ];

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
    // Clear field error when user starts typing
    if (formErrors[name]) {
      setFormErrors(prev => {
        const newErrors = { ...prev };
        delete newErrors[name];
        return newErrors;
      });
    }
  };

  const validateStep = () => {
    const errors = {};

    if (activeStep === 0) {
      // Clinic info validation
      if (!formData.clinicName.trim()) errors.clinicName = 'Clinic name is required';
      if (!formData.address.trim()) errors.address = 'Address is required';
      if (!formData.phone.trim()) errors.phone = 'Phone is required';
      if (!formData.whatsappNumber.trim()) errors.whatsappNumber = 'WhatsApp number is required';
    }

    if (activeStep === 1) {
      // Admin info validation
      if (!formData.ownerName.trim()) errors.ownerName = 'Owner name is required';
      if (!formData.email.trim()) errors.email = 'Email is required';
      if (!formData.email.includes('@')) errors.email = 'Email must be valid';
      if (formData.password.length < 8) errors.password = 'Password must be at least 8 characters';
      if (formData.password !== formData.confirmPassword) {
        errors.confirmPassword = 'Passwords do not match';
      }
    }

    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleNext = () => {
    if (validateStep()) {
      setActiveStep(prev => prev + 1);
    }
  };

  const handleBack = () => {
    setActiveStep(prev => prev - 1);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (activeStep < steps.length - 1) {
      handleNext();
      return;
    }

    if (!validateStep()) {
      return;
    }

    setLoading(true);
    setError('');

    try {
      await register({
        clinicName: formData.clinicName,
        address: formData.address,
        timezone: formData.timezone,
        phone: formData.phone,
        whatsappNumber: formData.whatsappNumber,
        ownerName: formData.ownerName,
        email: formData.email,
        password: formData.password,
        specialization: formData.specialization || null,
        numberOfDoctors: formData.numberOfDoctors ? parseInt(formData.numberOfDoctors) : null
      });

      enqueueSnackbar('Welcome to Ringivo', { variant: 'success' });

      navigate('/', { replace: true });
    } catch (err) {
      const message = err.response?.data?.message || err.message || 'Registration failed';
      setError(message);
      enqueueSnackbar(message, { variant: 'error' });
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box
      sx={{
        minHeight: '100vh',
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        display: 'flex',
        alignItems: 'center',
        py: 4
      }}
    >
      <Container maxWidth="sm">
        <Paper elevation={3} sx={{ p: 4 }}>
          <Box sx={{ mb: 4, textAlign: 'center' }}>
            <Typography variant="h4" component="h1" gutterBottom sx={{ fontWeight: 'bold', color: '#667eea' }}>
              Ringivo
            </Typography>
            <Typography variant="body1" color="textSecondary" gutterBottom>
              Start your free 7-day trial
            </Typography>
            <Typography variant="caption" color="textSecondary">
              No credit card required
            </Typography>
          </Box>

          <Stepper activeStep={activeStep} sx={{ mb: 4 }}>
            {steps.map((label) => (
              <Step key={label}>
                <StepLabel>{label}</StepLabel>
              </Step>
            ))}
          </Stepper>

          {error && (
            <Alert severity="error" sx={{ mb: 2 }}>
              {error}
            </Alert>
          )}

          <form onSubmit={handleSubmit} onKeyDown={(e) => e.key === 'Enter' && activeStep === steps.length - 1 && e.preventDefault()}>
            {/* Step 0: Clinic Information */}
            {activeStep === 0 && (
              <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
                <Typography variant="h6" gutterBottom>
                  Tell us about your clinic
                </Typography>

                <TextField
                  label="Clinic Name"
                  name="clinicName"
                  value={formData.clinicName}
                  onChange={handleChange}
                  fullWidth
                  placeholder="e.g., ABC Dental Clinic"
                  error={!!formErrors.clinicName}
                  helperText={formErrors.clinicName}
                />

                <TextField
                  label="Address"
                  name="address"
                  value={formData.address}
                  onChange={handleChange}
                  fullWidth
                  multiline
                  rows={3}
                  placeholder="Complete clinic address"
                  error={!!formErrors.address}
                  helperText={formErrors.address}
                />

                <Grid container spacing={2}>
                  <Grid item xs={12} sm={6}>
                    <TextField
                      label="Phone"
                      name="phone"
                      value={formData.phone}
                      onChange={handleChange}
                      fullWidth
                      placeholder="+911234567890"
                      error={!!formErrors.phone}
                      helperText={formErrors.phone}
                    />
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <TextField
                      label="WhatsApp Number"
                      name="whatsappNumber"
                      value={formData.whatsappNumber}
                      onChange={handleChange}
                      fullWidth
                      placeholder="+911234567890"
                      error={!!formErrors.whatsappNumber}
                      helperText={formErrors.whatsappNumber}
                    />
                  </Grid>
                </Grid>

                <TextField
                  select
                  label="Timezone"
                  name="timezone"
                  value={formData.timezone}
                  onChange={handleChange}
                  fullWidth
                  SelectProps={{
                    native: true,
                  }}
                >
                  <option value="Asia/Kolkata">Asia/Kolkata (IST)</option>
                  <option value="Asia/Dubai">Asia/Dubai (GST)</option>
                  <option value="Europe/London">Europe/London (GMT)</option>
                  <option value="US/Eastern">US/Eastern (EST)</option>
                  <option value="US/Pacific">US/Pacific (PST)</option>
                </TextField>
              </Box>
            )}

            {/* Step 1: Admin Information */}
            {activeStep === 1 && (
              <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
                <Typography variant="h6" gutterBottom>
                  Create your admin account
                </Typography>

                <TextField
                  label="Owner Name"
                  name="ownerName"
                  value={formData.ownerName}
                  onChange={handleChange}
                  fullWidth
                  placeholder="e.g., Dr. John Doe"
                  error={!!formErrors.ownerName}
                  helperText={formErrors.ownerName}
                />

                <TextField
                  label="Email"
                  type="email"
                  name="email"
                  value={formData.email}
                  onChange={handleChange}
                  fullWidth
                  placeholder="admin@yourclinic.com"
                  error={!!formErrors.email}
                  helperText={formErrors.email}
                />

                <TextField
                  label="Password"
                  type="password"
                  name="password"
                  value={formData.password}
                  onChange={handleChange}
                  fullWidth
                  placeholder="Minimum 8 characters"
                  error={!!formErrors.password}
                  helperText={formErrors.password}
                />

                <TextField
                  label="Confirm Password"
                  type="password"
                  name="confirmPassword"
                  value={formData.confirmPassword}
                  onChange={handleChange}
                  fullWidth
                  placeholder="Re-enter your password"
                  error={!!formErrors.confirmPassword}
                  helperText={formErrors.confirmPassword}
                />

                <Typography variant="caption" color="textSecondary">
                  Optional: You can add more users later
                </Typography>
              </Box>
            )}

            {/* Step 2: Review & Confirm */}
            {activeStep === 2 && (
              <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
                <Typography variant="h6" gutterBottom>
                  Review your information
                </Typography>

                <Paper variant="outlined" sx={{ p: 2 }}>
                  <Typography variant="subtitle2" gutterBottom sx={{ fontWeight: 'bold' }}>
                    Clinic Details
                  </Typography>
                  <Typography variant="body2">
                    <strong>Clinic:</strong> {formData.clinicName}
                  </Typography>
                  <Typography variant="body2">
                    <strong>Address:</strong> {formData.address}
                  </Typography>
                  <Typography variant="body2">
                    <strong>Phone:</strong> {formData.phone}
                  </Typography>
                </Paper>

                <Paper variant="outlined" sx={{ p: 2 }}>
                  <Typography variant="subtitle2" gutterBottom sx={{ fontWeight: 'bold' }}>
                    Admin Account
                  </Typography>
                  <Typography variant="body2">
                    <strong>Name:</strong> {formData.ownerName}
                  </Typography>
                  <Typography variant="body2">
                    <strong>Email:</strong> {formData.email}
                  </Typography>
                </Paper>

                <Paper variant="outlined" sx={{ p: 2, backgroundColor: '#f0f7ff' }}>
                  <Typography variant="subtitle2" gutterBottom sx={{ fontWeight: 'bold', color: '#667eea' }}>
                    ✨ Your Free Trial
                  </Typography>
                  <Typography variant="body2">
                    <strong>Duration:</strong> 7 days (no credit card required)
                  </Typography>
                  <Typography variant="body2">
                    <strong>Features:</strong> Full access to all Ringivo features
                  </Typography>
                  <Typography variant="body2">
                    <strong>Next Step:</strong> Upgrade anytime to a paid plan
                  </Typography>
                </Paper>

                <Alert severity="info">
                  By registering, you agree to our Terms of Service and Privacy Policy
                </Alert>
              </Box>
            )}

            {/* Navigation Buttons */}
            <Box sx={{ display: 'flex', justifyContent: 'space-between', mt: 4, gap: 2 }}>
              <Button
                type="button"
                disabled={activeStep === 0 || loading}
                onClick={handleBack}
                variant="outlined"
              >
                Back
              </Button>

              {activeStep === steps.length - 1 ? (
                <Button
                  type="submit"
                  variant="contained"
                  disabled={loading}
                  sx={{ flex: 1 }}
                >
                  {loading ? <CircularProgress size={24} /> : 'Create Account & Start Trial'}
                </Button>
              ) : (
                <Button
                  type="submit"
                  variant="contained"
                  sx={{ flex: 1 }}
                >
                  Next
                </Button>
              )}
            </Box>

            {/* Already have account link */}
            <Box sx={{ textAlign: 'center', mt: 3 }}>
              <Typography variant="body2">
                Already have an account?{' '}
                <Button
                  size="small"
                  variant="text"
                  onClick={() => navigate('/login')}
                  sx={{ textTransform: 'none' }}
                >
                  Sign in here
                </Button>
              </Typography>
            </Box>
          </form>
        </Paper>
      </Container>
    </Box>
  );
}
