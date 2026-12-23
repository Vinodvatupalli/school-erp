import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { CssBaseline, ThemeProvider, createTheme } from '@mui/material';
import { AuthProvider } from '../auth/AuthProvider';
import { Layout } from './Layout';
import { SchoolsPage } from '../features/schools/SchoolsPage';
import { StudentsPage } from '../features/students/StudentsPage';
import { AdmissionsPage } from '../features/admissions/AdmissionsPage';
import { AttendancePage } from '../features/attendance/AttendancePage';
import { FeesPage } from '../features/fees/FeesPage';
import { ExamsPage } from '../features/exams/ExamsPage';
import { TransportPage } from '../features/transport/TransportPage';
import { HrPage } from '../features/hr/HrPage';
import { LibraryPage } from '../features/library/LibraryPage';
import { ReportsPage } from '../features/reports/ReportsPage';

const queryClient = new QueryClient();
const theme = createTheme({
  palette: {
    background: {
      default: '#F8FAFC',
      paper: '#FFFFFF',
    },
    primary: { main: '#1E3A8A' },
    secondary: { main: '#0F766E' },
    divider: '#E2E8F0',
    text: {
      primary: '#0F172A',
      secondary: '#64748B',
    },
  },
  typography: {
    fontFamily: '"Plus Jakarta Sans", -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif',
    h5: { fontWeight: 700, letterSpacing: '-0.02em' },
    button: { textTransform: 'none', fontWeight: 600 },
  },
  shape: {
    borderRadius: 10,
  },
  components: {
    MuiCard: {
      defaultProps: { elevation: 0 },
      styleOverrides: {
        root: {
          border: '1px solid #E2E8F0',
          boxShadow: '0 1px 2px rgba(15, 23, 42, 0.04)',
        },
      },
    },
    MuiTableCell: {
      styleOverrides: {
        head: {
          fontWeight: 600,
          fontSize: '0.75rem',
          textTransform: 'uppercase',
          letterSpacing: '0.04em',
          color: '#64748B',
          backgroundColor: '#F8FAFC',
        },
      },
    },
  },
});

export const App: React.FC = () => (
  <ThemeProvider theme={theme}>
    <CssBaseline />
    <QueryClientProvider client={queryClient}>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            <Route element={<Layout />}>
              <Route path="/" element={<Navigate to="/schools" replace />} />
              <Route path="/schools" element={<SchoolsPage />} />
              <Route path="/admissions" element={<AdmissionsPage />} />
              <Route path="/students" element={<StudentsPage />} />
              <Route path="/attendance" element={<AttendancePage />} />
              <Route path="/fees" element={<FeesPage />} />
              <Route path="/exams" element={<ExamsPage />} />
              <Route path="/transport" element={<TransportPage />} />
              <Route path="/hr" element={<HrPage />} />
              <Route path="/library" element={<LibraryPage />} />
              <Route path="/reports" element={<ReportsPage />} />
            </Route>
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </QueryClientProvider>
  </ThemeProvider>
);
