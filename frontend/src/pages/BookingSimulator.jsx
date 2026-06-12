import { useMemo, useState } from 'react';
import { useForm } from 'react-hook-form';
import { useSnackbar } from 'notistack';
import {
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  Grid2,
  Paper,
  Stack,
  Step,
  StepLabel,
  Stepper,
  TextField,
  Typography
} from '@mui/material';
import { CheckCircle, EventAvailable, Send } from '@mui/icons-material';
import { useAppointmentMutations } from '../hooks/useAppointments.js';
import { toOffsetDateTime } from '../utils/format.js';

const steps = ['Choose Date', 'Choose Slot', 'Confirm Booking', 'Success'];
const slots = ['09:00', '09:30', '10:00', '10:30', '11:00', '11:30', '15:00', '15:30', '16:00', '16:30'];

export default function BookingSimulator() {
  const [activeStep, setActiveStep] = useState(0);
  const [date, setDate] = useState(() => {
    const d = new Date();
    // If it's already late in the day (after 16:30), default to tomorrow
    if (d.getHours() >= 16 && d.getMinutes() >= 30) {
      d.setDate(d.getDate() + 1);
    }
    return d.toISOString().slice(0, 10);
  });
  const [slot, setSlot] = useState('');
  const { create } = useAppointmentMutations();
  const { enqueueSnackbar } = useSnackbar();
  const { register, handleSubmit } = useForm({
    defaultValues: {
      patientName: 'WhatsApp Guest',
      patientMobile: '+919810000222'
    }
  });

  const canContinue = useMemo(() => {
    if (activeStep === 0) return Boolean(date);
    if (activeStep === 1) return Boolean(slot);
    return true;
  }, [activeStep, date, slot]);

  const confirm = async (values) => {
    if (activeStep !== 2) return;
    try {
      await create.mutateAsync({
        patientName: values.patientName,
        patientMobile: values.patientMobile,
        startAt: toOffsetDateTime(date, slot),
        durationMinutes: 30,
        reason: 'WhatsApp booking'
      });
      setActiveStep(3);
      enqueueSnackbar('Booking confirmed', { variant: 'success' });
    } catch (error) {
      const apiError = error.response?.data;
      let message = apiError?.message || 'Unable to confirm booking';
      
      if (apiError?.fieldErrors && apiError.fieldErrors.length > 0) {
        const details = apiError.fieldErrors.map(fe => `${fe.field}: ${fe.message}`).join(', ');
        message = `Validation failed - ${details}`;
      }
      
      enqueueSnackbar(message, { variant: 'error' });
    }
  };

  return (
    <Stack spacing={3}>
      <Box>
        <Typography variant="h4">Booking Simulator</Typography>
        <Typography color="text.secondary">WhatsApp-style appointment booking flow.</Typography>
      </Box>

      <Card>
        <CardContent>
          <Stepper activeStep={activeStep} alternativeLabel sx={{ mb: 3, display: { xs: 'none', sm: 'flex' } }}>
            {steps.map((label) => <Step key={label}><StepLabel>{label}</StepLabel></Step>)}
          </Stepper>

          <Paper sx={{ p: 2, bgcolor: '#eef7f4', border: '1px solid', borderColor: 'divider', maxWidth: 720 }}>
            <Stack spacing={2}>
              <Box sx={{ alignSelf: 'flex-start', bgcolor: 'white', p: 1.5, borderRadius: 2, maxWidth: 560 }}>
                <Typography fontWeight={700}>Ringivo Clinic</Typography>
                <Typography variant="body2">Sorry we missed your call.</Typography>
              </Box>

              {activeStep === 0 && (
                <Box sx={{ alignSelf: 'flex-end', bgcolor: 'primary.main', color: 'white', p: 2, borderRadius: 2, width: '100%', maxWidth: 460 }}>
                  <Stack spacing={2}>
                    <Typography fontWeight={700}>Book Appointment</Typography>
                    <TextField
                      type="date"
                      label="Date"
                      value={date}
                      onChange={(event) => setDate(event.target.value)}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter') {
                          e.preventDefault();
                          if (canContinue) setActiveStep(1);
                        }
                      }}
                      InputLabelProps={{ shrink: true }}
                      sx={{ bgcolor: 'white', borderRadius: 1 }}
                    />
                  </Stack>
                </Box>
              )}

              {activeStep === 1 && (
                <Box sx={{ alignSelf: 'flex-end', bgcolor: 'primary.main', color: 'white', p: 2, borderRadius: 2, width: '100%', maxWidth: 520 }}>
                  <Typography fontWeight={700} sx={{ mb: 1.5 }}>Available slots</Typography>
                  <Grid2 container spacing={1}>
                    {slots.map((item) => {
                      const isPast = new Date() > new Date(`${date}T${item}:00`);
                      return (
                        <Grid2 key={item} size={{ xs: 6, sm: 4 }}>
                          <Chip
                            clickable={!isPast}
                            disabled={isPast}
                            icon={<EventAvailable />}
                            label={item}
                            color={slot === item ? 'secondary' : 'default'}
                            onClick={() => {
                              if (!isPast) {
                                setSlot(item);
                                setActiveStep(2);
                              }
                            }}
                            sx={{ width: '100%', justifyContent: 'center', bgcolor: slot === item ? undefined : 'white' }}
                          />
                        </Grid2>
                      );
                    })}
                  </Grid2>
                </Box>
              )}

              {activeStep === 2 && (
                <Box
                  component="form"
                  id="confirm-booking"
                  onSubmit={handleSubmit(confirm)}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter') {
                      e.preventDefault();
                    }
                  }}
                  sx={{ alignSelf: 'flex-end', bgcolor: 'primary.main', color: 'white', p: 2, borderRadius: 2, width: '100%', maxWidth: 520 }}
                >
                  <Stack spacing={2}>
                    <Typography fontWeight={700}>Confirm {date} at {slot}</Typography>
                    <TextField
                      label="Name"
                      sx={{ bgcolor: 'white', borderRadius: 1 }}
                      {...register('patientName', { required: true })}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter') {
                          e.preventDefault();
                        }
                      }}
                    />
                    <TextField
                      label="Mobile"
                      sx={{ bgcolor: 'white', borderRadius: 1 }}
                      {...register('patientMobile', { required: true })}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter') {
                          e.preventDefault();
                        }
                      }}
                    />
                  </Stack>
                </Box>
              )}

              {activeStep === 3 && (
                <Box sx={{ alignSelf: 'flex-start', bgcolor: 'white', p: 2, borderRadius: 2, maxWidth: 520 }}>
                  <Stack direction="row" spacing={1} alignItems="center">
                    <CheckCircle color="success" />
                    <Typography fontWeight={700}>Appointment booked successfully.</Typography>
                  </Stack>
                  <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>{date} at {slot}</Typography>
                </Box>
              )}
            </Stack>
          </Paper>

          {activeStep < 3 && (
            <Stack direction="row" spacing={1.5} sx={{ mt: 3 }}>
              <Button disabled={activeStep === 0} onClick={() => setActiveStep((value) => value - 1)}>Back</Button>
              {activeStep === 2 ? (
                <Button type="submit" form="confirm-booking" variant="contained" startIcon={<Send />} disabled={create.isPending}>Confirm</Button>
              ) : (
                <Button variant="contained" disabled={!canContinue} onClick={() => setActiveStep((value) => value + 1)}>Continue</Button>
              )}
            </Stack>
          )}
        </CardContent>
      </Card>
    </Stack>
  );
}
