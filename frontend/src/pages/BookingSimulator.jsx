import { useMemo, useState, useEffect, useRef } from 'react';
import { useForm } from 'react-hook-form';
import { useSnackbar } from 'notistack';
import {
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  Grid2,
  Stack,
  TextField,
  Typography,
  Avatar,
  IconButton,
  ToggleButton,
  ToggleButtonGroup,
  Paper
} from '@mui/material';
import { 
  CheckCircle, 
  Send, 
  MoreVert, 
  Call, 
  Videocam, 
  ArrowBack,
  InsertEmoticon,
  AttachFile,
  Mic
} from '@mui/icons-material';
import { useAppointmentMutations, useAvailableSlots } from '../hooks/useAppointments.js';
import { useSimulateCallback } from '../hooks/useMissedCalls.js';
import { toOffsetDateTime } from '../utils/format.js';

export default function BookingSimulator() {
  const [flow, setFlow] = useState('missed_call'); // 'missed_call' or 'direct_whatsapp'
  const [activeStep, setActiveStep] = useState(0);
  const [date, setDate] = useState(() => {
    const d = new Date();
    if (d.getHours() >= 16 && d.getMinutes() >= 30) {
      d.setDate(d.getDate() + 1);
    }
    return d.toISOString().slice(0, 10);
  });
  const [slot, setSlot] = useState('');
  const [extraFlow, setExtraFlow] = useState(null); // 'receptionist' or 'timings'
  const [receptionistStep, setReceptionistStep] = useState(0); // 0: options, 1: details, 2: confirmed
  const chatEndRef = useRef(null);
  
  const { create } = useAppointmentMutations();
  const simulateCallback = useSimulateCallback();
  const { data: availableSlotsData = [] } = useAvailableSlots(date);
  const slots = availableSlotsData.map(s => typeof s === 'string' ? s.slice(0, 5) : s);
  
  const { enqueueSnackbar } = useSnackbar();
  const { register, handleSubmit, reset, watch } = useForm({
    defaultValues: {
      patientName: 'WhatsApp Guest',
      patientMobile: '+919810000222'
    }
  });

  const patientName = watch('patientName');
  const patientMobile = watch('patientMobile');

  // Auto-scroll to bottom of chat
  useEffect(() => {
    chatEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [activeStep, flow, extraFlow, receptionistStep]);

  // Reset simulator when flow changes
  useEffect(() => {
    setActiveStep(0);
    setSlot('');
    setExtraFlow(null);
    setReceptionistStep(0);
    reset({
      patientName: 'WhatsApp Guest',
      patientMobile: flow === 'missed_call' ? '+919810000222' : '+919810000111'
    });
  }, [flow, reset]);

  const confirm = async (values) => {
    try {
      await create.mutateAsync({
        patientName: values.patientName,
        patientMobile: values.patientMobile,
        startAt: toOffsetDateTime(date, slot),
        durationMinutes: 30,
        reason: flow === 'missed_call' ? 'WhatsApp booking (Missed Call)' : 'WhatsApp booking (Direct)',
        source: 'booking_simulator'
      });
      setActiveStep(4);
      enqueueSnackbar('Booking confirmed', { variant: 'success' });
    } catch (error) {
      console.error('Booking error:', error);
      const apiError = error.response?.data;
      let message = apiError?.message || error.message || 'Unable to confirm booking';
      
      if (apiError?.fieldErrors && apiError.fieldErrors.length > 0) {
        const details = apiError.fieldErrors.map(fe => `${fe.field}: ${fe.message}`).join(', ');
        message = `Validation failed - ${details}`;
      }
      
      enqueueSnackbar(message, { variant: 'error' });
    }
  };

  const getTime = () => new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });

  return (
    <Stack spacing={3} sx={{ pb: 5 }}>
      <Box sx={{ display: 'flex', flexDirection: { xs: 'column', sm: 'row' }, justifyContent: 'space-between', alignItems: { xs: 'flex-start', sm: 'center' }, gap: 2 }}>
        <Box>
          <Typography variant="h4" fontWeight="bold">Booking Simulator</Typography>
          <Typography color="text.secondary">Test the WhatsApp booking experience.</Typography>
        </Box>
        <ToggleButtonGroup
          value={flow}
          exclusive
          onChange={(e, val) => val && setFlow(val)}
          size="small"
          color="primary"
          sx={{ bgcolor: 'white' }}
        >
          <ToggleButton value="missed_call" sx={{ textTransform: 'none', px: 2 }}>Missed Call Flow</ToggleButton>
          <ToggleButton value="direct_whatsapp" sx={{ textTransform: 'none', px: 2 }}>Direct WhatsApp Flow</ToggleButton>
        </ToggleButtonGroup>
      </Box>

      <Paper sx={{ 
        maxWidth: 450, 
        mx: 'auto', 
        borderRadius: 3, 
        overflow: 'hidden', 
        boxShadow: '0 12px 28px 0 rgba(0, 0, 0, 0.2), 0 2px 4px 0 rgba(0, 0, 0, 0.1)',
        height: '80vh',
        display: 'flex',
        flexDirection: 'column'
      }}>
        {/* WhatsApp Header */}
        <Box sx={{ bgcolor: '#075e54', color: 'white', p: 1, display: 'flex', alignItems: 'center', gap: 1 }}>
          <IconButton size="small" sx={{ color: 'white' }}><ArrowBack /></IconButton>
          <Avatar sx={{ bgcolor: '#128c7e', width: 38, height: 38 }}>R</Avatar>
          <Box sx={{ flexGrow: 1, ml: 0.5 }}>
            <Typography variant="subtitle1" fontWeight="bold" sx={{ lineHeight: 1.2, fontSize: '0.95rem' }}>Ringivo Clinic</Typography>
            <Typography variant="caption" sx={{ opacity: 0.8, fontSize: '0.75rem' }}>online</Typography>
          </Box>
          <Stack direction="row" spacing={0}>
            <IconButton size="small" sx={{ color: 'white' }}><Videocam fontSize="small" /></IconButton>
            <IconButton size="small" sx={{ color: 'white' }}><Call fontSize="small" /></IconButton>
            <IconButton size="small" sx={{ color: 'white' }}><MoreVert fontSize="small" /></IconButton>
          </Stack>
        </Box>

        {/* Chat Background */}
        <Box sx={{ 
          flexGrow: 1,
          bgcolor: '#efeae2', 
          backgroundImage: 'url("https://user-images.githubusercontent.com/15075759/28719144-86dc0f70-73b1-11e7-911d-60d70fcded21.png")',
          backgroundRepeat: 'repeat',
          p: 2,
          display: 'flex',
          flexDirection: 'column',
          overflowY: 'auto',
          '&::-webkit-scrollbar': { width: '6px' },
          '&::-webkit-scrollbar-thumb': { bgcolor: 'rgba(0,0,0,0.2)', borderRadius: '3px' }
        }}>
          <Stack spacing={1.5}>
            <Box sx={{ alignSelf: 'center', bgcolor: '#d1f4ff', px: 1.5, py: 0.5, borderRadius: 1.5, boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)', mb: 1 }}>
              <Typography variant="caption" sx={{ color: '#54656f', fontWeight: 500, textTransform: 'uppercase', fontSize: '0.7rem' }}>Today</Typography>
            </Box>

            {/* --- INITIAL MESSAGE --- */}
            {flow === 'missed_call' ? (
              <Box sx={{ alignSelf: 'flex-start', bgcolor: 'white', p: 1, borderRadius: '0 8px 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)', position: 'relative' }}>
                <Typography variant="body2" sx={{ fontSize: '0.9rem', pr: 4 }}>
                  Sorry we missed your call from <b>{patientMobile}</b>. We are here to help you.
                </Typography>
                <Typography variant="caption" sx={{ position: 'absolute', bottom: 4, right: 8, fontSize: '0.65rem', color: 'text.secondary' }}>{getTime()}</Typography>
              </Box>
            ) : (
              <>
                <Box sx={{ alignSelf: 'flex-end', bgcolor: '#dcf8c6', p: 1, borderRadius: '8px 0 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)', position: 'relative' }}>
                  <Typography variant="body2" sx={{ fontSize: '0.9rem', pr: 4 }}>Hi</Typography>
                  <Typography variant="caption" sx={{ position: 'absolute', bottom: 4, right: 8, fontSize: '0.65rem', color: 'text.secondary' }}>{getTime()}</Typography>
                </Box>
                <Box sx={{ alignSelf: 'flex-start', bgcolor: 'white', p: 1, borderRadius: '0 8px 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)', position: 'relative' }}>
                  <Typography variant="body2" sx={{ fontSize: '0.9rem', pr: 4 }}>
                    Welcome to Ringivo Clinic! How can we help you today?
                  </Typography>
                  <Typography variant="caption" sx={{ position: 'absolute', bottom: 4, right: 8, fontSize: '0.65rem', color: 'text.secondary' }}>{getTime()}</Typography>
                </Box>
              </>
            )}

            {/* --- ACTION BUTTONS (Options) --- */}
            <Box sx={{ alignSelf: 'flex-start', width: '100%', maxWidth: '85%' }}>
              <Stack spacing={1}>
                <Button 
                  variant="outlined" 
                  fullWidth 
                  onClick={() => setActiveStep(Math.max(activeStep, 1))}
                  sx={{ 
                    bgcolor: 'white', 
                    color: '#06cf9c', 
                    borderColor: '#e9edef',
                    '&:hover': { bgcolor: '#f8f9fa', borderColor: '#e9edef' }, 
                    textTransform: 'none', 
                    fontWeight: 600,
                    borderRadius: 2, 
                    py: 1,
                    boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)' 
                  }}
                >
                  Book Appointment
                </Button>
                <Button 
                  variant="outlined" 
                  fullWidth 
                  onClick={() => setExtraFlow('receptionist')}
                  sx={{ 
                    bgcolor: 'white', 
                    color: '#06cf9c', 
                    borderColor: '#e9edef',
                    '&:hover': { bgcolor: '#f8f9fa', borderColor: '#e9edef' }, 
                    textTransform: 'none', 
                    fontWeight: 600,
                    borderRadius: 2, 
                    py: 1,
                    boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)' 
                  }}
                >
                  Talk To Receptionist
                </Button>
                <Button 
                  variant="outlined" 
                  fullWidth 
                  onClick={() => setExtraFlow('timings')}
                  sx={{ 
                    bgcolor: 'white', 
                    color: '#06cf9c', 
                    borderColor: '#e9edef',
                    '&:hover': { bgcolor: '#f8f9fa', borderColor: '#e9edef' }, 
                    textTransform: 'none', 
                    fontWeight: 600,
                    borderRadius: 2, 
                    py: 1,
                    boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)' 
                  }}
                >
                  Clinic Timings
                </Button>
              </Stack>
            </Box>

            {/* --- RECEPTIONIST FLOW --- */}
            {extraFlow === 'receptionist' && (
              <>
                <Box sx={{ alignSelf: 'flex-end', bgcolor: '#dcf8c6', p: 1, borderRadius: '8px 0 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)', position: 'relative' }}>
                  <Typography variant="body2" sx={{ fontSize: '0.9rem', pr: 4 }}>Talk To Receptionist</Typography>
                  <Typography variant="caption" sx={{ position: 'absolute', bottom: 4, right: 8, fontSize: '0.65rem', color: 'text.secondary' }}>{getTime()}</Typography>
                </Box>
                <Box sx={{ alignSelf: 'flex-start', bgcolor: 'white', p: 1, borderRadius: '0 8px 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)', position: 'relative' }}>
                  <Typography variant="body2" sx={{ fontSize: '0.9rem', pr: 4 }}>
                    Please provide your name and number so our receptionist can call you back.
                  </Typography>
                  <Typography variant="caption" sx={{ position: 'absolute', bottom: 4, right: 8, fontSize: '0.65rem', color: 'text.secondary' }}>{getTime()}</Typography>
                </Box>
                {receptionistStep === 0 && (
                  <Box sx={{ alignSelf: 'flex-start', bgcolor: 'white', p: 1.5, borderRadius: '0 8px 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)' }}>
                    <Stack spacing={1.5}>
                      <TextField
                        label="Your Name"
                        fullWidth
                        size="small"
                        {...register('patientName', { required: true })}
                      />
                      <TextField
                        label="Mobile Number"
                        fullWidth
                        size="small"
                        {...register('patientMobile', { required: true })}
                      />
                      <Button 
                        fullWidth 
                        variant="contained" 
                        size="small"
                        onClick={async () => {
                          try {
                            await simulateCallback.mutateAsync({ patientName, patientMobile });
                            setReceptionistStep(1);
                          } catch (err) {
                            enqueueSnackbar('Failed to request callback', { variant: 'error' });
                          }
                        }}
                        sx={{ bgcolor: '#00a884', '&:hover': { bgcolor: '#008f6f' }, textTransform: 'none' }}
                      >
                        Request Callback
                      </Button>
                    </Stack>
                  </Box>
                )}
                {receptionistStep === 1 && (
                  <>
                    <Box sx={{ alignSelf: 'flex-end', bgcolor: '#dcf8c6', p: 1, borderRadius: '8px 0 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)', position: 'relative' }}>
                      <Typography variant="body2" sx={{ fontSize: '0.9rem', pr: 4 }}>{patientName}, {patientMobile}</Typography>
                      <Typography variant="caption" sx={{ position: 'absolute', bottom: 4, right: 8, fontSize: '0.65rem', color: 'text.secondary' }}>{getTime()}</Typography>
                    </Box>
                    <Box sx={{ alignSelf: 'flex-start', bgcolor: 'white', p: 1, borderRadius: '0 8px 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)', position: 'relative' }}>
                      <Typography variant="body2" sx={{ fontSize: '0.9rem', pr: 4 }}>
                        Our receptionist will call you back shortly (usually within 15 minutes).
                      </Typography>
                      <Typography variant="caption" sx={{ position: 'absolute', bottom: 4, right: 8, fontSize: '0.65rem', color: 'text.secondary' }}>{getTime()}</Typography>
                    </Box>
                  </>
                )}
              </>
            )}

            {/* --- CLINIC TIMINGS FLOW --- */}
            {extraFlow === 'timings' && (
              <>
                <Box sx={{ alignSelf: 'flex-end', bgcolor: '#dcf8c6', p: 1, borderRadius: '8px 0 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)', position: 'relative' }}>
                  <Typography variant="body2" sx={{ fontSize: '0.9rem', pr: 4 }}>Clinic Timings</Typography>
                  <Typography variant="caption" sx={{ position: 'absolute', bottom: 4, right: 8, fontSize: '0.65rem', color: 'text.secondary' }}>{getTime()}</Typography>
                </Box>
                <Box sx={{ alignSelf: 'flex-start', bgcolor: 'white', p: 1, borderRadius: '0 8px 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)', position: 'relative' }}>
                  <Typography variant="body2" sx={{ fontSize: '0.9rem', pr: 4 }}>
                    Our clinic timings are 9:00 AM to 6:00 PM (Monday to Saturday).
                  </Typography>
                  <Typography variant="caption" sx={{ position: 'absolute', bottom: 4, right: 8, fontSize: '0.65rem', color: 'text.secondary' }}>{getTime()}</Typography>
                </Box>
              </>
            )}

            {/* --- STEP 1: DATE --- */}
            {activeStep >= 1 && (
              <>
                <Box sx={{ alignSelf: 'flex-end', bgcolor: '#dcf8c6', p: 1, borderRadius: '8px 0 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)', position: 'relative' }}>
                  <Typography variant="body2" sx={{ fontSize: '0.9rem', pr: 4 }}>Book Appointment</Typography>
                  <Typography variant="caption" sx={{ position: 'absolute', bottom: 4, right: 8, fontSize: '0.65rem', color: 'text.secondary' }}>{getTime()}</Typography>
                </Box>
                <Box sx={{ alignSelf: 'flex-start', bgcolor: 'white', p: 1.5, borderRadius: '0 8px 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)' }}>
                  <Typography variant="body2" sx={{ fontSize: '0.9rem', mb: 1.5 }}>Please select a date for your appointment:</Typography>
                  <TextField
                    type="date"
                    fullWidth
                    size="small"
                    value={date}
                    onChange={(e) => setDate(e.target.value)}
                    InputLabelProps={{ shrink: true }}
                    sx={{ mb: 1.5 }}
                  />
                  <Button 
                    fullWidth 
                    variant="contained" 
                    size="small"
                    onClick={() => setActiveStep(Math.max(activeStep, 2))}
                    sx={{ bgcolor: '#00a884', '&:hover': { bgcolor: '#008f6f' }, textTransform: 'none' }}
                  >
                    Confirm Date
                  </Button>
                </Box>
              </>
            )}

            {/* --- STEP 2: SLOT --- */}
            {activeStep >= 2 && (
              <>
                <Box sx={{ alignSelf: 'flex-end', bgcolor: '#dcf8c6', p: 1, borderRadius: '8px 0 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)', position: 'relative' }}>
                  <Typography variant="body2" sx={{ fontSize: '0.9rem', pr: 4 }}>{date}</Typography>
                  <Typography variant="caption" sx={{ position: 'absolute', bottom: 4, right: 8, fontSize: '0.65rem', color: 'text.secondary' }}>{getTime()}</Typography>
                </Box>
                <Box sx={{ alignSelf: 'flex-start', bgcolor: 'white', p: 1.5, borderRadius: '0 8px 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)' }}>
                  <Typography variant="body2" sx={{ fontSize: '0.9rem', mb: 1.5 }}>Great! Now choose a time slot for {date}:</Typography>
                  {slots.length > 0 ? (
                    <Grid2 container spacing={1}>
                      {slots.map((s) => {
                        const isPast = new Date() > new Date(`${date}T${s}:00`);
                        return (
                          <Grid2 key={s} size={4}>
                            <Chip
                              label={s}
                              disabled={isPast}
                              onClick={() => {
                                if (!isPast) {
                                  setSlot(s);
                                  setActiveStep(Math.max(activeStep, 3));
                                }
                              }}
                              color={slot === s ? 'primary' : 'default'}
                              variant={slot === s ? 'filled' : 'outlined'}
                              sx={{ width: '100%', borderRadius: 1.5, fontSize: '0.75rem' }}
                            />
                          </Grid2>
                        );
                      })}
                    </Grid2>
                  ) : (
                    <Typography variant="body2" color="error">No slots available for this date. Please try another day or contact the clinic.</Typography>
                  )}
                </Box>
              </>
            )}

            {/* --- STEP 3: CONFIRM --- */}
            {activeStep >= 3 && (
              <>
                <Box sx={{ alignSelf: 'flex-end', bgcolor: '#dcf8c6', p: 1, borderRadius: '8px 0 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)', position: 'relative' }}>
                  <Typography variant="body2" sx={{ fontSize: '0.9rem', pr: 4 }}>{slot}</Typography>
                  <Typography variant="caption" sx={{ position: 'absolute', bottom: 4, right: 8, fontSize: '0.65rem', color: 'text.secondary' }}>{getTime()}</Typography>
                </Box>
                <Box sx={{ alignSelf: 'flex-start', bgcolor: 'white', p: 1.5, borderRadius: '0 8px 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)' }}>
                  <Typography variant="body2" sx={{ fontSize: '0.9rem', mb: 1.5 }}>Please provide your details to confirm booking:</Typography>
                  <form onSubmit={handleSubmit(confirm)}>
                    <Stack spacing={1.5}>
                      <TextField
                        label="Patient Name"
                        fullWidth
                        size="small"
                        {...register('patientName', { required: true })}
                      />
                      <TextField
                        label="Mobile"
                        fullWidth
                        size="small"
                        {...register('patientMobile', { required: true })}
                      />
                      <Button 
                        type="submit"
                        fullWidth 
                        variant="contained" 
                        disabled={create.isPending}
                        sx={{ bgcolor: '#00a884', '&:hover': { bgcolor: '#008f6f' }, textTransform: 'none' }}
                      >
                        Confirm Booking
                      </Button>
                    </Stack>
                  </form>
                </Box>
              </>
            )}

            {/* --- STEP 4: SUCCESS --- */}
            {activeStep >= 4 && (
              <Box sx={{ alignSelf: 'flex-start', bgcolor: 'white', p: 1.5, borderRadius: '0 8px 8px 8px', maxWidth: '85%', boxShadow: '0 1px 0.5px rgba(0,0,0,0.13)' }}>
                <Stack direction="row" spacing={1} alignItems="center">
                  <CheckCircle color="success" fontSize="small" />
                  <Typography variant="body2" fontWeight="bold" sx={{ fontSize: '0.9rem' }}>Appointment Booked!</Typography>
                </Stack>
                <Typography variant="body2" sx={{ mt: 1, fontSize: '0.85rem' }}>
                  Your appointment is confirmed for <b>{date}</b> at <b>{slot}</b>. See you then!
                </Typography>
                <Typography variant="caption" sx={{ display: 'block', textAlign: 'right', mt: 0.5, color: 'text.secondary', fontSize: '0.65rem' }}>{getTime()}</Typography>
              </Box>
            )}
            
            <div ref={chatEndRef} />
          </Stack>
        </Box>

        {/* WhatsApp Footer */}
        <Box sx={{ p: 1, bgcolor: '#f0f2f5', display: 'flex', alignItems: 'center', gap: 1 }}>
          <IconButton size="small"><InsertEmoticon sx={{ color: '#54656f' }} /></IconButton>
          <IconButton size="small"><AttachFile sx={{ color: '#54656f', transform: 'rotate(45deg)' }} /></IconButton>
          <Box sx={{ 
            flexGrow: 1, 
            bgcolor: 'white', 
            borderRadius: 2, 
            px: 1.5, 
            py: 0.8, 
            display: 'flex', 
            alignItems: 'center',
            boxShadow: '0 1px 1px rgba(0,0,0,0.1)'
          }}>
            <Typography variant="body2" color="text.secondary" sx={{ fontSize: '0.9rem' }}>Type a message</Typography>
          </Box>
          <Avatar sx={{ bgcolor: '#00a884', width: 42, height: 42, cursor: 'pointer', '&:hover': { bgcolor: '#008f6f' } }}>
            {activeStep < 4 ? <Mic sx={{ color: 'white' }} /> : <Send sx={{ color: 'white' }} />}
          </Avatar>
        </Box>
      </Paper>

      <Box sx={{ textAlign: 'center' }}>
        <Button onClick={() => setActiveStep(0)} variant="text" color="primary" sx={{ textTransform: 'none' }}>Restart Simulator</Button>
      </Box>
    </Stack>
  );
}
