import { useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  AppBar,
  Avatar,
  Badge,
  Box,
  Divider,
  Drawer,
  IconButton,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Stack,
  Toolbar,
  Tooltip,
  Typography,
  useMediaQuery
} from '@mui/material';
import {
  AdminPanelSettings,
  Business,
  CalendarMonth,
  CallMissed,
  Chat,
  Dashboard,
  HelpOutline,
  Logout,
  Menu,
  MonetizationOn,
  People,
  PhoneInTalk,
  Settings,
  SmartToy,
  Subscriptions as SubscriptionsIcon,
  SupportAgent,
  SwitchAccount
} from '@mui/icons-material';
import { useTheme } from '@mui/material/styles';
import { useAuth } from '../../context/AuthContext.jsx';
import { useConversationSummary } from '../../hooks/useConversations.js';

const drawerWidth = 260;

const clinicNavItems = [
  { label: 'Dashboard', path: '/dashboard', icon: <Dashboard /> },
  { label: 'Appointments', path: '/appointments', icon: <CalendarMonth /> },
  { label: 'Patients', path: '/patients', icon: <People /> },
  { label: 'Conversations', path: '/conversations', icon: <Chat /> },
  { label: 'Missed Calls', path: '/missed-calls', icon: <CallMissed /> },
  { label: 'Pending Callbacks', path: '/pending-callbacks', icon: <SupportAgent /> },
  { label: 'IVR Logs', path: '/ivr-logs', icon: <PhoneInTalk /> },
  { label: 'Doctor Schedule', path: '/doctor-schedule', icon: <CalendarMonth /> },
  { label: 'Booking Simulator', path: '/booking-simulator', icon: <SmartToy /> },
  { label: 'Clinic Profile', path: '/clinic-profile', icon: <Business /> },
  { label: 'Settings', path: '/settings', icon: <Settings /> },
  { label: 'Support', path: '/support', icon: <SupportAgent /> }
];

const adminNavItems = [
  { label: 'Admin Dashboard', path: '/admin', icon: <AdminPanelSettings /> },
  { label: 'Clinics', path: '/admin/clinics', icon: <Business /> },
  { label: 'Subscriptions', path: '/admin/subscriptions', icon: <SubscriptionsIcon /> },
  { label: 'Revenue', path: '/admin/revenue', icon: <MonetizationOn /> }
];

export default function AppLayout() {
  const [open, setOpen] = useState(false);
  const theme = useTheme();
  const isDesktop = useMediaQuery(theme.breakpoints.up('lg'));
  const { user, logout } = useAuth();
  const { data: convSummary } = useConversationSummary();
  const navigate = useNavigate();

  const isImpersonating = localStorage.getItem('ringivo.adminToken') !== null;

  const handleStopImpersonation = () => {
    const adminToken = localStorage.getItem('ringivo.adminToken');
    const adminRefreshToken = localStorage.getItem('ringivo.adminRefreshToken');
    const adminUser = localStorage.getItem('ringivo.adminUser');
    if (adminToken && adminUser) {
      localStorage.setItem('ringivo.accessToken', adminToken);
      if (adminRefreshToken) localStorage.setItem('ringivo.refreshToken', adminRefreshToken);
      localStorage.setItem('ringivo.user', adminUser);
      localStorage.removeItem('ringivo.adminToken');
      localStorage.removeItem('ringivo.adminRefreshToken');
      localStorage.removeItem('ringivo.adminUser');
      window.location.href = '/admin';
    }
  };

  const navItems = user?.role === 'SUPER_ADMIN' ? adminNavItems : clinicNavItems;

  const drawer = (
    <Box sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
      <Box sx={{ px: 3, py: 2.5, textAlign: 'center' }}>
        <Box component="img" src="/logo.png" alt="Ringivo" sx={{ height: 30, mb: 1, cursor: 'pointer' }} onClick={() => navigate('/')} />
        <Typography variant="body2" color="text.secondary" noWrap>{user?.clinicName || user?.role}</Typography>
      </Box>
      <Divider />
      <List sx={{ px: 1.25, py: 1.5, flex: 1 }}>
        {navItems.map((item) => (
          <ListItemButton
            key={item.path}
            component={NavLink}
            to={item.path}
            onClick={() => setOpen(false)}
            sx={{
              my: 0.25,
              borderRadius: 1,
              '&.active': {
                bgcolor: 'primary.main',
                color: 'primary.contrastText',
                '& .MuiListItemIcon-root': { color: 'primary.contrastText' }
              }
            }}
          >
            <ListItemIcon sx={{ minWidth: 40 }}>
              {item.path === '/conversations' && (convSummary?.unreadCount > 0 || convSummary?.aiEscalatedCount > 0) ? (
                <Badge badgeContent={convSummary?.unreadCount} color="error" overlap="circular" variant={convSummary?.unreadCount > 0 ? 'standard' : 'dot'}>
                  {item.icon}
                </Badge>
              ) : item.icon}
            </ListItemIcon>
            <ListItemText primary={item.label} />
          </ListItemButton>
        ))}
      </List>
      <Divider />
      <List sx={{ px: 1.25, py: 1.5 }}>
        <ListItemButton component={NavLink} to="/profile" onClick={() => setOpen(false)} sx={{ borderRadius: 1 }}>
          <ListItemIcon sx={{ minWidth: 40 }}><HelpOutline /></ListItemIcon>
          <ListItemText primary="Profile" />
        </ListItemButton>
      </List>
    </Box>
  );

  const handleLogout = async () => {
    await logout();
    navigate('/', { replace: true });
  };

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: 'background.default' }}>
      <AppBar
        position="fixed"
        color="inherit"
        elevation={0}
        sx={{
          borderBottom: '1px solid',
          borderColor: 'divider',
          width: { lg: `calc(100% - ${drawerWidth}px)` },
          ml: { lg: `${drawerWidth}px` }
        }}
      >
        <Toolbar sx={{ gap: 2 }}>
          {!isDesktop && (
            <IconButton edge="start" onClick={() => setOpen(true)} aria-label="Open navigation">
              <Menu />
            </IconButton>
          )}
          <Box sx={{ flex: 1 }} />
          <Stack direction="row" alignItems="center" spacing={1.5}>
            <Avatar sx={{ width: 34, height: 34, bgcolor: 'secondary.main' }}>
              {user?.name?.charAt(0) || 'R'}
            </Avatar>
            <Box sx={{ display: { xs: 'none', sm: 'block' } }}>
              <Typography variant="body2" fontWeight={700}>{user?.name}</Typography>
              <Typography variant="caption" color="text.secondary">{user?.email}</Typography>
            </Box>
            <Tooltip title="Sign out">
              <IconButton onClick={handleLogout} aria-label="Sign out">
                <Logout />
              </IconButton>
            </Tooltip>
          </Stack>
        </Toolbar>
      </AppBar>

      <Box component="nav" sx={{ width: { lg: drawerWidth }, flexShrink: { lg: 0 } }}>
        <Drawer
          variant={isDesktop ? 'permanent' : 'temporary'}
          open={isDesktop || open}
          onClose={() => setOpen(false)}
          ModalProps={{ keepMounted: true }}
          sx={{
            '& .MuiDrawer-paper': {
              width: drawerWidth,
              boxSizing: 'border-box',
              borderRight: '1px solid',
              borderColor: 'divider'
            }
          }}
        >
          {drawer}
        </Drawer>
      </Box>

      <Box component="main" sx={{ flexGrow: 1, width: { lg: `calc(100% - ${drawerWidth}px)` } }}>
        <Toolbar />
        {isImpersonating && (
          <Box sx={{ bgcolor: 'warning.main', color: 'warning.contrastText', px: 3, py: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 2 }}>
            <Typography variant="body2" fontWeight={700}>
              You are currently impersonating {user?.clinicName}
            </Typography>
            <IconButton size="small" color="inherit" onClick={handleStopImpersonation} title="Return to Admin session">
              <SwitchAccount />
            </IconButton>
          </Box>
        )}
        <Box sx={{ p: { xs: 2, md: 3 }, maxWidth: 1440, mx: 'auto' }}>
          <Outlet />
        </Box>
      </Box>
    </Box>
  );
}
