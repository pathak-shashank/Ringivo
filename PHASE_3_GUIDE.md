# Phase 3: Public Registration - Implementation Guide

## Objective
Create public signup flow that automatically creates clinic, admin user, and 7-day trial.

---

## Registration Flow

```
User visits /register
    ↓
Fills form (clinic + admin info)
    ↓
POST /api/auth/register
    ↓
Backend:
  1. Validate input
  2. Check email uniqueness
  3. Create Clinic (TRIAL, ACTIVE, today+7days)
  4. Create ClinicSettings (with defaults)
  5. Create UserAccount (CLINIC_ADMIN, active)
  6. Send verification email (optional)
  7. Return auth token
    ↓
Redirect to dashboard
```

---

## New DTOs

### RegisterRequest.java
```java
public record RegisterRequest(
    // Clinic info
    @NotBlank @Size(max = 160) String clinicName,
    @NotBlank @Size(max = 500) String address,
    @NotBlank @Size(max = 80) String timezone,
    @NotBlank @Size(max = 30) String phone,
    @NotBlank @Size(max = 30) String whatsappNumber,
    
    // Admin info
    @NotBlank @Size(max = 140) String ownerName,
    @NotBlank @Email @Size(max = 180) String email,
    @NotBlank @Size(min = 8, max = 100) String password,
    
    // Optional
    String specialization,
    Integer numberOfDoctors
) {}
```

### RegisterResponse.java
```java
public record RegisterResponse(
    UUID clinicId,
    UUID userId,
    String clinicName,
    String accessToken,
    String refreshToken,
    long accessTokenExpiresIn
) {}
```

---

## New Service: RegistrationService

```java
@Service
@RequiredArgsConstructor
public class RegistrationService {
    private final ClinicRepository clinicRepository;
    private final ClinicSettingsRepository clinicSettingsRepository;
    private final UserAccountRepository userAccountRepository;
    private final SubscriptionService subscriptionService;
    private final ClinicDefaultsProperties defaults;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    
    @Transactional
    public Clinic registerClinic(RegisterRequest request) {
        // Validate email uniqueness
        if (userAccountRepository.findByEmailIgnoreCase(request.email()).isPresent()) {
            throw new BadRequestException("Email already registered");
        }
        
        // 1. Create clinic
        Clinic clinic = new Clinic();
        clinic.setName(request.clinicName());
        clinic.setAddress(request.address());
        clinic.setTimezone(request.timezone());
        clinic.setPhone(request.phone());
        clinic.setWhatsappNumber(request.whatsappNumber());
        clinic.setActive(true);
        clinic.setSubscriptionPlan(SubscriptionPlan.TRIAL);
        clinic.setStatus(ClinicStatus.ACTIVE);
        
        Clinic saved = clinicRepository.save(clinic);
        
        // 2. Initialize trial
        subscriptionService.startTrial(saved);
        
        // 3. Create clinic settings with defaults
        ClinicSettings settings = new ClinicSettings();
        settings.setClinic(saved);
        settings.setWorkingHoursStart(defaults.workingHoursStart());
        settings.setWorkingHoursEnd(defaults.workingHoursEnd());
        settings.setSlotDurationMinutes(defaults.slotDurationMinutes());
        settings.setDailyAppointmentLimit(defaults.dailyAppointmentLimit());
        settings.setConcurrentAppointmentLimit(defaults.concurrentAppointmentLimit());
        settings.setGoogleReviewLink(defaults.googleReviewLink());
        clinicSettingsRepository.save(settings);
        
        // 4. Create admin user
        UserAccount admin = new UserAccount();
        admin.setClinic(saved);
        admin.setName(request.ownerName());
        admin.setEmail(request.email());
        admin.setPasswordHash(passwordEncoder.encode(request.password()));
        admin.setRole(Role.CLINIC_ADMIN);
        admin.setActive(true);
        userAccountRepository.save(admin);
        
        // 5. Send welcome email
        try {
            emailService.sendWelcomeEmail(request.email(), request.ownerName(), saved.getName());
        } catch (Exception e) {
            // Log but don't fail registration
            log.warn("Failed to send welcome email", e);
        }
        
        return saved;
    }
}
```

---

## Update AuthController

```java
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final RegistrationService registrationService;
    
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        Clinic clinic = registrationService.registerClinic(request);
        
        // Auto-login (create JWT tokens)
        UserAccount user = userAccountRepository.findByEmailIgnoreCase(request.email()).get();
        AuthResponse authResponse = authService.login(new LoginRequest(request.email(), request.password()));
        
        return new RegisterResponse(
            clinic.getId(),
            user.getId(),
            clinic.getName(),
            authResponse.accessToken(),
            authResponse.refreshToken(),
            authResponse.accessTokenExpiresIn()
        );
    }
    
    // Existing endpoints...
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) { ... }
    
    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) { ... }
}
```

---

## Frontend: Registration Page Component

```jsx
// pages/Register.jsx
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Container, TextField, Button, Box, Stepper, Step, StepLabel } from '@mui/material';
import { authApi } from '../api/auth.js';
import { tokenStore } from '../api/tokenStore.js';

export default function Register() {
  const navigate = useNavigate();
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

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const response = await authApi.register({
        clinicName: formData.clinicName,
        address: formData.address,
        timezone: formData.timezone,
        phone: formData.phone,
        whatsappNumber: formData.whatsappNumber,
        ownerName: formData.ownerName,
        email: formData.email,
        password: formData.password,
        specialization: formData.specialization,
        numberOfDoctors: formData.numberOfDoctors ? parseInt(formData.numberOfDoctors) : null
      });

      tokenStore.setSession(response);
      navigate('/dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed');
    } finally {
      setLoading(false);
    }
  };

  const steps = ['Clinic Info', 'Admin Info', 'Review & Register'];

  return (
    <Container maxWidth="sm">
      <Box sx={{ py: 4 }}>
        <h1>Start Your Free Trial</h1>
        <p>7 days free. No credit card required.</p>

        <Stepper activeStep={activeStep} sx={{ my: 4 }}>
          {steps.map((label) => (
            <Step key={label}>
              <StepLabel>{label}</StepLabel>
            </Step>
          ))}
        </Stepper>

        <form onSubmit={handleSubmit}>
          {activeStep === 0 && (
            <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
              <TextField
                label="Clinic Name"
                name="clinicName"
                value={formData.clinicName}
                onChange={handleChange}
                required
                fullWidth
              />
              <TextField
                label="Address"
                name="address"
                value={formData.address}
                onChange={handleChange}
                required
                fullWidth
                multiline
                rows={3}
              />
              <TextField
                label="Phone"
                name="phone"
                value={formData.phone}
                onChange={handleChange}
                required
                fullWidth
              />
              <TextField
                label="WhatsApp Number"
                name="whatsappNumber"
                value={formData.whatsappNumber}
                onChange={handleChange}
                required
                fullWidth
              />
            </Box>
          )}

          {activeStep === 1 && (
            <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
              <TextField
                label="Owner Name"
                name="ownerName"
                value={formData.ownerName}
                onChange={handleChange}
                required
                fullWidth
              />
              <TextField
                label="Email"
                type="email"
                name="email"
                value={formData.email}
                onChange={handleChange}
                required
                fullWidth
              />
              <TextField
                label="Password"
                type="password"
                name="password"
                value={formData.password}
                onChange={handleChange}
                required
                fullWidth
              />
              <TextField
                label="Confirm Password"
                type="password"
                name="confirmPassword"
                value={formData.confirmPassword}
                onChange={handleChange}
                required
                fullWidth
              />
            </Box>
          )}

          {activeStep === 2 && (
            <Box sx={{ p: 2, border: '1px solid #e0e0e0', borderRadius: 1 }}>
              <h3>Clinic Details</h3>
              <p><strong>Clinic:</strong> {formData.clinicName}</p>
              <p><strong>Owner:</strong> {formData.ownerName}</p>
              <p><strong>Email:</strong> {formData.email}</p>
              <h3 style={{ marginTop: '20px' }}>Trial</h3>
              <p>✅ 7 days free trial (no credit card required)</p>
              <p>✅ Full access to all features</p>
              <p>✅ Upgrade anytime</p>
            </Box>
          )}

          {error && <Box sx={{ color: 'error.main', mb: 2 }}>{error}</Box>}

          <Box sx={{ display: 'flex', justifyContent: 'space-between', mt: 4, gap: 2 }}>
            <Button
              disabled={activeStep === 0}
              onClick={() => setActiveStep(prev => prev - 1)}
            >
              Back
            </Button>
            <Button
              variant="contained"
              onClick={() => {
                if (activeStep === steps.length - 1) {
                  handleSubmit({ preventDefault: () => {} });
                } else {
                  setActiveStep(prev => prev + 1);
                }
              }}
              disabled={loading}
            >
              {activeStep === steps.length - 1 ? 'Create Account' : 'Next'}
            </Button>
          </Box>
        </form>
      </Box>
    </Container>
  );
}
```

---

## Update API Client

```javascript
// frontend/src/api/auth.js
export const authApi = {
  login: (data) => apiClient.post('/api/auth/login', data).then(r => r.data),
  
  register: (data) => apiClient.post('/api/auth/register', data).then(r => r.data),
  
  refresh: (data) => apiClient.post('/api/auth/refresh', data).then(r => r.data),
  
  logout: (refreshToken) => apiClient.post('/api/auth/logout', { refreshToken }).then(r => r.data),
  
  profile: () => apiClient.get('/api/auth/profile').then(r => r.data)
};
```

---

## Update SecurityConfig

```java
@Override
protected void securityFilterChain(HttpSecurity http) {
    http.authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/auth/login", "/api/auth/register", "/api/auth/refresh")
            .permitAll()  // Public endpoints
        .requestMatchers("/api/webhooks/**")
            .permitAll()  // Webhooks
        .requestMatchers(HttpMethod.GET, "/actuator/health/**")
            .permitAll()
        .anyRequest().authenticated()
    );
}
```

---

## V3 Flyway Migration (Optional: Add clinic_code for tracking)

```sql
-- V3__add_clinic_code.sql
ALTER TABLE clinics ADD COLUMN clinic_code VARCHAR(20) UNIQUE;

-- Can be used for analytics, referral links, etc.
-- Example: ringivo.com/register?ref=CLINIC_001
```

---

## Email Template (Welcome Email)

```html
Subject: Welcome to Ringivo! Your 7-Day Free Trial Starts Now

Dear {{ownerName}},

Welcome to Ringivo! Your clinic {{clinicName}} is now live and ready to go.

Your 7-day free trial includes:
✅ Unlimited appointments
✅ Missed call recovery
✅ WhatsApp integration
✅ Patient management
✅ IVR routing
✅ Support

Get Started:
1. Log in to your dashboard: {{dashboardUrl}}
2. Configure your clinic settings
3. Add your team members
4. Start managing appointments

Questions? Contact us at support@ringivo.com

Best regards,
The Ringivo Team
```

---

## Testing Phase 3

### Test Case 1: Register New Clinic
```bash
POST http://localhost:8080/api/auth/register
{
  "clinicName": "Test Dental Clinic",
  "address": "123 Main St",
  "timezone": "Asia/Kolkata",
  "phone": "+911234567890",
  "whatsappNumber": "+911234567890",
  "ownerName": "Dr. John",
  "email": "john@testclinic.com",
  "password": "SecurePass123!"
}

# Expected: 201 Created with clinic + tokens
```

### Test Case 2: Verify Clinic Created with Trial
```bash
GET http://localhost:8080/api/subscriptions/{clinicId}/status

# Expected: status=ACTIVE, plan=TRIAL, trialEndDate=today+7days
```

### Test Case 3: Auto-login After Registration
```bash
# Token from registration should be valid immediately
GET http://localhost:8080/api/auth/profile
Authorization: Bearer {accessToken}

# Expected: 200 OK with user profile
```

---

## Implementation Order

1. Create RegistrationService
2. Create RegisterRequest/Response DTOs
3. Update AuthController with /register endpoint
4. Create frontend Register.jsx page
5. Update API client
6. Test with database
7. Create email template
8. Test end-to-end flow

---

## Estimated Timeline: 2-3 hours


