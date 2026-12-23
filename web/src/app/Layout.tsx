import React from 'react';
import { Link, Outlet, useLocation } from 'react-router-dom';
import {
  AppBar, Avatar, Box, Button, Chip, Divider, Drawer, List, ListItemButton,
  ListItemIcon, ListItemText, Toolbar, Typography,
} from '@mui/material';
import SchoolIcon from '@mui/icons-material/School';
import HowToRegIcon from '@mui/icons-material/HowToReg';
import PeopleIcon from '@mui/icons-material/People';
import EventAvailableIcon from '@mui/icons-material/EventAvailable';
import PaymentsIcon from '@mui/icons-material/Payments';
import QuizIcon from '@mui/icons-material/Quiz';
import DirectionsBusIcon from '@mui/icons-material/DirectionsBus';
import BadgeIcon from '@mui/icons-material/Badge';
import MenuBookIcon from '@mui/icons-material/MenuBook';
import AssessmentIcon from '@mui/icons-material/Assessment';
import LogoutIcon from '@mui/icons-material/Logout';
import { AppRole, useAuth } from '../auth/AuthProvider';

const drawerWidth = 256;

interface NavItem {
  label: string;
  path: string;
  icon: React.ReactNode;
  roles?: AppRole[];
}

const NAV_ITEMS: NavItem[] = [
  { label: 'Schools', path: '/schools', icon: <SchoolIcon fontSize="small" />, roles: ['PLATFORM_ADMIN', 'SCHOOL_ADMIN'] },
  { label: 'Admissions', path: '/admissions', icon: <HowToRegIcon fontSize="small" />, roles: ['PLATFORM_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'PARENT'] },
  { label: 'Students', path: '/students', icon: <PeopleIcon fontSize="small" />, roles: ['PLATFORM_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'ACCOUNTANT'] },
  { label: 'Attendance', path: '/attendance', icon: <EventAvailableIcon fontSize="small" />, roles: ['PLATFORM_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT'] },
  { label: 'Fees & Payments', path: '/fees', icon: <PaymentsIcon fontSize="small" />, roles: ['PLATFORM_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT', 'PARENT', 'STUDENT'] },
  { label: 'Exams', path: '/exams', icon: <QuizIcon fontSize="small" />, roles: ['PLATFORM_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER', 'PARENT', 'STUDENT'] },
  { label: 'Transport', path: '/transport', icon: <DirectionsBusIcon fontSize="small" />, roles: ['PLATFORM_ADMIN', 'SCHOOL_ADMIN', 'DRIVER', 'PARENT', 'STUDENT'] },
  { label: 'HR & Payroll', path: '/hr', icon: <BadgeIcon fontSize="small" />, roles: ['PLATFORM_ADMIN', 'SCHOOL_ADMIN', 'HR'] },
  { label: 'Library', path: '/library', icon: <MenuBookIcon fontSize="small" />, roles: ['PLATFORM_ADMIN', 'SCHOOL_ADMIN', 'LIBRARIAN', 'TEACHER', 'STUDENT'] },
  { label: 'Reports', path: '/reports', icon: <AssessmentIcon fontSize="small" />, roles: ['PLATFORM_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'ACCOUNTANT'] },
];

export const Layout: React.FC = () => {
  const { username, roles, hasAnyRole, logout } = useAuth();
  const location = useLocation();

  const visibleItems = NAV_ITEMS.filter(
    (item) => !item.roles || roles.length === 0 || hasAnyRole(...item.roles)
  );
  const current = visibleItems.find((i) => i.path === location.pathname);

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: 'background.default' }}>
      <AppBar
        position="fixed"
        elevation={0}
        sx={{
          width: { sm: `calc(100% - ${drawerWidth}px)` },
          ml: { sm: `${drawerWidth}px` },
          bgcolor: 'rgba(255, 255, 255, 0.88)',
          backdropFilter: 'blur(8px)',
          borderBottom: '1px solid',
          borderColor: 'divider',
          color: 'text.primary',
        }}
      >
        <Toolbar sx={{ justifyContent: 'space-between' }}>
          <Box display="flex" alignItems="center" gap={1.5}>
            <Typography variant="subtitle1" fontWeight={600}>
              {current?.label ?? 'Workspace'}
            </Typography>
            <Chip label="Tenant: Greenwood" size="small" variant="outlined" sx={{ fontSize: '0.72rem' }} />
          </Box>
          <Box display="flex" alignItems="center" gap={1.5}>
            <Avatar sx={{ width: 30, height: 30, bgcolor: 'primary.main', fontSize: '0.8rem', fontWeight: 700 }}>
              {username.slice(0, 2).toUpperCase()}
            </Avatar>
            <Typography variant="body2" fontWeight={500}>
              {username}
            </Typography>
            <Button
              size="small"
              color="inherit"
              startIcon={<LogoutIcon fontSize="small" />}
              onClick={logout}
              sx={{ color: 'text.secondary' }}
            >
              Logout
            </Button>
          </Box>
        </Toolbar>
      </AppBar>

      <Drawer
        variant="permanent"
        sx={{
          width: drawerWidth,
          flexShrink: 0,
          '& .MuiDrawer-paper': {
            width: drawerWidth,
            boxSizing: 'border-box',
            bgcolor: '#FFFFFF',
            borderRight: '1px solid',
            borderColor: 'divider',
          },
        }}
      >
        <Box sx={{ px: 2.5, py: 2.2, display: 'flex', alignItems: 'center', gap: 1.5 }}>
          <Box
            sx={{
              width: 34,
              height: 34,
              borderRadius: '10px',
              bgcolor: 'primary.main',
              color: '#fff',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              fontWeight: 700,
              fontSize: '0.9rem',
            }}
          >
            SE
          </Box>
          <Box>
            <Typography variant="subtitle2" fontWeight={700} lineHeight={1.2}>
              School ERP
            </Typography>
            <Typography variant="caption" color="text.secondary">
              Academic Suite
            </Typography>
          </Box>
        </Box>
        <Divider />
        <List sx={{ px: 1.5, py: 1.5, display: 'flex', flexDirection: 'column', gap: 0.5 }}>
          {visibleItems.map((item) => {
            const selected = location.pathname === item.path;
            return (
              <ListItemButton
                key={item.path}
                component={Link}
                to={item.path}
                selected={selected}
                sx={{
                  borderRadius: '8px',
                  py: 0.9,
                  px: 1.5,
                  '&.Mui-selected': {
                    bgcolor: 'rgba(30, 58, 138, 0.08)',
                    color: 'primary.main',
                    '& .MuiListItemIcon-root': { color: 'primary.main' },
                    '&:hover': { bgcolor: 'rgba(30, 58, 138, 0.12)' },
                  },
                }}
              >
                <ListItemIcon sx={{ minWidth: 34, color: 'text.secondary' }}>
                  {item.icon}
                </ListItemIcon>
                <ListItemText
                  primary={item.label}
                  primaryTypographyProps={{ fontSize: '0.86rem', fontWeight: selected ? 600 : 500 }}
                />
              </ListItemButton>
            );
          })}
        </List>
      </Drawer>

      <Box component="main" sx={{ flexGrow: 1, p: { xs: 2, md: 3.5 }, maxWidth: 1360 }}>
        <Toolbar />
        <Outlet />
      </Box>
    </Box>
  );
};
