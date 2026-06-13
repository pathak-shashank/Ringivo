import { useState, useEffect, useRef } from 'react';
import { useSearchParams } from 'react-router-dom';
import {
  Avatar,
  Badge,
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  CircularProgress,
  Divider,
  Grid2,
  IconButton,
  InputBase,
  List,
  ListItemAvatar,
  ListItemButton,
  ListItemText,
  Paper,
  Stack,
  Tab,
  Tabs,
  TextField,
  Typography,
  useTheme
} from '@mui/material';
import {
  Done,
  History,
  Info,
  Person,
  Search,
  Send,
  SmartToy,
  Warning
} from '@mui/icons-material';
import { useSnackbar } from 'notistack';
import { formatDateTime, formatRelativeTime } from '../utils/format.js';
import {
  useConversation,
  useConversationMutations,
  useConversations,
  useMessages,
  usePatientConversationHistory,
  usePatientTimeline
} from '../hooks/useConversations.js';
import { useAppointments } from '../hooks/useAppointments.js';
import { useMissedCalls } from '../hooks/useMissedCalls.js';

const FILTERS = [
  { label: 'All', params: {} },
  { label: 'WhatsApp', params: { conversationType: 'WHATSAPP' } },
  { label: 'Missed Call', params: { conversationType: 'MISSED_CALL' } },
  { label: 'Booking', params: { conversationType: 'BOOKING_SIMULATOR' } },
  { label: 'Open', params: { status: 'OPEN' } },
  { label: 'Closed', params: { status: 'CLOSED' } }
];

export default function Conversations() {
  const [searchParams] = useSearchParams();
  const [activeTab, setActiveTab] = useState(0);
  const [search, setSearch] = useState('');
  const [selectedId, setSelectedId] = useState(searchParams.get('conversationId'));
  const { openByPatient } = useConversationMutations();
  const patientId = searchParams.get('patientId');
  const { data: conversationsData, isLoading: loadingList } = useConversations({
    ...FILTERS[activeTab].params,
    search: search || undefined
  });

  useEffect(() => {
    const conversationId = searchParams.get('conversationId');
    if (conversationId) {
      setSelectedId(conversationId);
      return;
    }
    if (patientId) {
      openByPatient.mutate({ patientId, type: 'WHATSAPP', source: 'conversation_deeplink' }, {
        onSuccess: (conversation) => setSelectedId(conversation.id)
      });
    }
  }, [searchParams, patientId]);

  return (
    <Box sx={{ height: 'calc(100vh - 120px)', display: 'flex' }}>
      <Grid2 container sx={{ flex: 1, height: '100%' }}>
        {/* Left Panel: Conversation List */}
        <Grid2 size={{ xs: 12, md: 3 }} sx={{ height: '100%', display: 'flex', flexDirection: 'column', borderRight: 1, borderColor: 'divider' }}>
          <Box sx={{ p: 2 }}>
            <Typography variant="h5" sx={{ mb: 2 }}>Conversations</Typography>
            <TextField
              fullWidth
              size="small"
              placeholder="Search patients..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              slotProps={{
                input: {
                  startAdornment: <Search fontSize="small" sx={{ color: 'text.secondary', mr: 1 }} />
                }
              }}
            />
          </Box>
          <Tabs
            value={activeTab}
            onChange={(_, v) => setActiveTab(v)}
            variant="scrollable"
            scrollButtons="auto"
            sx={{ px: 2, borderBottom: 1, borderColor: 'divider' }}
          >
            {FILTERS.map((f) => <Tab key={f.label} label={f.label} />)}
          </Tabs>
          <Box sx={{ flex: 1, overflowY: 'auto' }}>
            {loadingList ? (
              <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}><CircularProgress size={24} /></Box>
            ) : (
              <List sx={{ p: 0 }}>
                {(conversationsData?.content || []).map((conv) => (
                  <ConversationItem
                    key={conv.id}
                    conversation={conv}
                    active={selectedId === conv.id}
                    onClick={() => setSelectedId(conv.id)}
                  />
                ))}
                {conversationsData?.content?.length === 0 && (
                  <Typography variant="body2" sx={{ p: 4, textAlign: 'center', color: 'text.secondary' }}>
                    No conversations found.
                  </Typography>
                )}
              </List>
            )}
          </Box>
        </Grid2>

        {/* Center Panel: Chat Window */}
        <Grid2 size={{ xs: 12, md: 6 }} sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
          {selectedId ? (
            <ChatWindow conversationId={selectedId} />
          ) : (
            <Box sx={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', bgcolor: 'grey.50' }}>
              <Stack alignItems="center" spacing={1} sx={{ color: 'text.secondary' }}>
                <SmartToy sx={{ fontSize: 48, opacity: 0.2 }} />
                <Typography variant="body1">Select a conversation to start chatting</Typography>
              </Stack>
            </Box>
          )}
        </Grid2>

        {/* Right Panel: Patient Context */}
        <Grid2 size={{ xs: 12, md: 3 }} sx={{ height: '100%', borderLeft: 1, borderColor: 'divider', bgcolor: 'grey.50', overflowY: 'auto' }}>
          {selectedId && <PatientContextPanel conversationId={selectedId} />}
        </Grid2>
      </Grid2>
    </Box>
  );
}

function ConversationItem({ conversation, active, onClick }) {
  return (
    <ListItemButton selected={active} onClick={onClick} sx={{ borderBottom: 1, borderColor: 'divider', py: 2 }}>
      <ListItemAvatar>
        <Badge
          overlap="circular"
          anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
          badgeContent={conversation.unreadCount > 0 ? (
            <Box sx={{ width: 12, height: 12, borderRadius: '50%', bgcolor: 'primary.main', border: '2px solid white' }} />
          ) : null}
        >
          <Avatar sx={{ bgcolor: conversation.aiEscalated ? 'warning.light' : 'primary.light' }}>
            <Person />
          </Avatar>
        </Badge>
      </ListItemAvatar>
      <ListItemText
        primary={
          <Stack direction="row" justifyContent="space-between" alignItems="center">
            <Typography variant="subtitle2" noWrap sx={{ fontWeight: conversation.unreadCount > 0 ? 'bold' : 'medium' }}>
              {conversation.patient.name}
            </Typography>
            <Typography variant="caption" color="text.secondary">
              {conversation.lastMessageAt ? formatRelativeTime(conversation.lastMessageAt) : ''}
            </Typography>
          </Stack>
        }
        secondary={
          <Stack spacing={0.5}>
            <Typography variant="body2" noWrap color={conversation.unreadCount > 0 ? 'text.primary' : 'text.secondary'} sx={{ fontSize: '0.8rem' }}>
              {conversation.lastMessage || 'No messages yet'}
            </Typography>
            <Stack direction="row" spacing={0.5}>
              {conversation.aiEscalated && (
                <Chip size="small" label="AI Escalated" color="warning" variant="outlined" sx={{ height: 20, fontSize: '0.65rem' }} />
              )}
              {conversation.status === 'ASSIGNED' && (
                <Chip size="small" label={`Assigned: ${conversation.assignedUserName}`} variant="outlined" sx={{ height: 20, fontSize: '0.65rem' }} />
              )}
              <Chip size="small" label={(conversation.conversationType || 'WHATSAPP').replace('_', ' ')} variant="outlined" sx={{ height: 20, fontSize: '0.65rem' }} />
              {conversation.unreadCount > 0 && (
                <Chip size="small" label={conversation.unreadCount} color="primary" sx={{ height: 20, fontSize: '0.65rem' }} />
              )}
            </Stack>
          </Stack>
        }
      />
    </ListItemButton>
  );
}

function ChatWindow({ conversationId }) {
  const [message, setMessage] = useState('');
  const scrollRef = useRef();
  const { data: conversation, isLoading: loadingConv } = useConversation(conversationId);
  const { data: messagesData, isLoading: loadingMessages } = useMessages(conversationId, { size: 100 });
  const { sendMessage, markAsRead } = useConversationMutations();
  const { enqueueSnackbar } = useSnackbar();

  useEffect(() => {
    if (conversation?.unreadCount > 0) {
      markAsRead.mutate(conversationId);
    }
  }, [conversationId, conversation?.unreadCount]);

  useEffect(() => {
    if (scrollRef.current) {
      scrollRef.current.scrollTop = scrollRef.current.scrollHeight;
    }
  }, [messagesData]);

  const handleSend = async () => {
    if (!message.trim()) return;
    try {
      await sendMessage.mutateAsync({ id: conversationId, message });
      setMessage('');
    } catch (err) {
      enqueueSnackbar('Failed to send message', { variant: 'error' });
    }
  };

  if (loadingConv) return <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}><CircularProgress /></Box>;
  if (!conversation) return null;

  const messages = [...(messagesData?.content || [])].reverse();

  return (
    <>
      {/* Chat Header */}
      <Box sx={{ p: 2, borderBottom: 1, borderColor: 'divider', display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        <Stack direction="row" spacing={2} alignItems="center">
          <Avatar sx={{ bgcolor: 'primary.main' }}><Person /></Avatar>
          <Box>
            <Typography variant="subtitle1" fontWeight="bold">{conversation.patient.name}</Typography>
            <Typography variant="caption" color="text.secondary">{conversation.patient.mobile}</Typography>
          </Box>
        </Stack>
        <Stack direction="row" spacing={1}>
          {conversation.status === 'CLOSED' ? (
             <Chip label="CLOSED" size="small" />
          ) : (
             <Chip label={conversation.status} color="success" size="small" variant="outlined" />
          )}
          <Chip label={(conversation.conversationType || 'WHATSAPP').replace('_', ' ')} size="small" variant="outlined" />
        </Stack>
      </Box>

      {/* Message Area */}
      <Box ref={scrollRef} sx={{ flex: 1, overflowY: 'auto', p: 3, bgcolor: '#f0f2f5', display: 'flex', flexDirection: 'column', gap: 1 }}>
        {messages.map((msg) => (
          <Box
            key={msg.id}
            sx={{
              alignSelf: msg.senderType === 'USER' ? 'flex-end' : (msg.senderType === 'SYSTEM' ? 'center' : 'flex-start'),
              maxWidth: msg.senderType === 'SYSTEM' ? '90%' : '70%'
            }}
          >
            {msg.senderType === 'SYSTEM' ? (
              <Chip label={msg.message} size="small" variant="outlined" sx={{ my: 1, bgcolor: 'background.paper' }} />
            ) : (
              <Paper
                elevation={1}
                sx={{
                  p: 1.5,
                  bgcolor: msg.senderType === 'USER' ? 'primary.main' : 'white',
                  color: msg.senderType === 'USER' ? 'white' : 'text.primary',
                  borderRadius: msg.senderType === 'USER' ? '12px 12px 0 12px' : '0 12px 12px 12px',
                  position: 'relative'
                }}
              >
                <Typography variant="body2">{msg.message}</Typography>
                <Typography variant="caption" sx={{ display: 'block', textAlign: 'right', mt: 0.5, opacity: 0.7, fontSize: '0.65rem' }}>
                  {formatRelativeTime(msg.createdAt)}
                </Typography>
              </Paper>
            )}
          </Box>
        ))}
      </Box>

      {/* Input Area */}
      <Box sx={{ p: 2, borderTop: 1, borderColor: 'divider' }}>
        <Stack direction="row" spacing={1}>
          <TextField
            fullWidth
            size="small"
            placeholder="Type a message..."
            value={message}
            onChange={(e) => setMessage(e.target.value)}
            onKeyPress={(e) => e.key === 'Enter' && handleSend()}
            disabled={sendMessage.isPending || conversation.status === 'CLOSED'}
          />
          <IconButton color="primary" onClick={handleSend} disabled={!message.trim() || sendMessage.isPending || conversation.status === 'CLOSED'}>
            <Send />
          </IconButton>
        </Stack>
      </Box>
    </>
  );
}

function PatientContextPanel({ conversationId }) {
  const { data: conversation } = useConversation(conversationId);
  const { close, reopen } = useConversationMutations();
  const { data: apptsData } = useAppointments({ patient: conversation?.patient?.id, size: 5, sort: 'startAt,desc' });
  const { data: callsData } = useMissedCalls({ patientMobile: conversation?.patient?.mobile, size: 5, sort: 'receivedAt,desc' });
  const { data: history } = usePatientConversationHistory(conversation?.patient?.id);
  const { data: timeline = [] } = usePatientTimeline(conversation?.patient?.id);

  if (!conversation) return null;

  const upcomingAppt = (apptsData?.content || []).find(a => new Date(a.startAt) > new Date());
  const lastAppt = (apptsData?.content || []).find(a => new Date(a.startAt) <= new Date());
  const lastCall = callsData?.content?.[0];

  return (
    <Box sx={{ p: 2 }}>
      <Stack spacing={3}>
        <Box>
          <Typography variant="subtitle2" color="primary" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            <Info fontSize="small" /> Patient Details
          </Typography>
          <Card variant="outlined">
            <CardContent sx={{ p: 2, '&:last-child': { pb: 2 } }}>
              <Typography variant="subtitle1" fontWeight="bold">{conversation.patient.name}</Typography>
              <Typography variant="body2" color="text.secondary">{conversation.patient.mobile}</Typography>
              <Typography variant="body2" color="text.secondary">{conversation.patient.email || 'No email'}</Typography>
              <Typography variant="body2" color="text.secondary">{conversation.patient.notes || 'No notes'}</Typography>
              <Chip size="small" sx={{ mt: 1 }} label={`Subscription: ${conversation.patient.subscriptionStatus || 'N/A'}`} variant="outlined" />
            </CardContent>
          </Card>
        </Box>

        <Box>
          <Typography variant="subtitle2" color="primary" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            <History fontSize="small" /> Conversation History
          </Typography>
          <Card variant="outlined">
            <CardContent sx={{ p: 1.5, '&:last-child': { pb: 1.5 } }}>
              <Typography variant="body2">Total: {history?.totalConversations || 0}</Typography>
              <Typography variant="body2" color="text.secondary" noWrap>{history?.lastMessage || 'No messages yet'}</Typography>
              {history?.conversationStatus && <Chip label={history.conversationStatus} size="small" variant="outlined" sx={{ mt: 1 }} />}
            </CardContent>
          </Card>
        </Box>

        <Box>
          <Typography variant="subtitle2" color="primary" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            <History fontSize="small" /> Appointments
          </Typography>
          <Stack spacing={1}>
            <Card variant="outlined">
              <CardContent sx={{ p: 1.5, '&:last-child': { pb: 1.5 } }}>
                <Typography variant="caption" color="text.secondary" sx={{ display: 'block' }}>Upcoming</Typography>
                {upcomingAppt ? (
                  <Typography variant="body2">{formatDateTime(upcomingAppt.startAt)} ({upcomingAppt.status})</Typography>
                ) : (
                  <Typography variant="body2" color="text.secondary">None</Typography>
                )}
                <Divider sx={{ my: 1 }} />
                <Typography variant="caption" color="text.secondary" sx={{ display: 'block' }}>Last</Typography>
                {lastAppt ? (
                  <Typography variant="body2">{formatDateTime(lastAppt.startAt)} ({lastAppt.status})</Typography>
                ) : (
                  <Typography variant="body2" color="text.secondary">None</Typography>
                )}
              </CardContent>
            </Card>
          </Stack>
        </Box>

        <Box>
          <Typography variant="subtitle2" color="primary" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            <History fontSize="small" /> Missed Calls
          </Typography>
          <Card variant="outlined">
            <CardContent sx={{ p: 1.5, '&:last-child': { pb: 1.5 } }}>
              {lastCall ? (
                <>
                  <Typography variant="body2">{formatDateTime(lastCall.receivedAt)}</Typography>
                  <Chip label={lastCall.status} size="small" variant="outlined" sx={{ mt: 1 }} />
                </>
              ) : (
                <Typography variant="body2" color="text.secondary">None</Typography>
              )}
            </CardContent>
          </Card>
        </Box>

        <Box>
          <Typography variant="subtitle2" color="primary" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
             Actions
          </Typography>
          <Stack spacing={1}>
            {conversation.status === 'CLOSED' ? (
              <Button fullWidth variant="outlined" onClick={() => reopen.mutate(conversationId)}>Reopen Conversation</Button>
            ) : (
              <Button fullWidth variant="outlined" color="error" onClick={() => close.mutate(conversationId)}>Close Conversation</Button>
            )}
          </Stack>
        </Box>

        <Box>
          <Typography variant="subtitle2" color="primary" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            <History fontSize="small" /> Timeline
          </Typography>
          <Stack spacing={1}>
            {timeline.slice(0, 6).map((item, index) => (
              <Card key={`${item.type}-${item.occurredAt}-${index}`} variant="outlined">
                <CardContent sx={{ p: 1.25, '&:last-child': { pb: 1.25 } }}>
                  <Stack direction="row" spacing={1} alignItems="center">
                    <Chip size="small" label={item.type.replaceAll('_', ' ')} />
                    <Typography variant="caption" color="text.secondary">{formatRelativeTime(item.occurredAt)}</Typography>
                  </Stack>
                  <Typography variant="body2" sx={{ mt: 0.5 }}>{item.title}</Typography>
                </CardContent>
              </Card>
            ))}
            {timeline.length === 0 && <Typography variant="body2" color="text.secondary">No activity yet.</Typography>}
          </Stack>
        </Box>

        {conversation.aiEscalated && (
          <Paper sx={{ p: 2, bgcolor: 'warning.light', color: 'warning.contrastText' }}>
            <Stack direction="row" spacing={1} alignItems="center">
              <Warning fontSize="small" />
              <Typography variant="subtitle2">AI Escalated</Typography>
            </Stack>
            <Typography variant="caption">The AI was unsure how to respond to this patient.</Typography>
          </Paper>
        )}
      </Stack>
    </Box>
  );
}
