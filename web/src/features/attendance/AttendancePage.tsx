import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Alert, Box, Card, CardContent, CircularProgress, Table, TableBody, TableCell, TableHead, TableRow, TextField } from '@mui/material';
import { api } from '../../api/client';
import { PageHeader } from '../../components/PageHeader';

interface AttendanceRecord {
  id: string;
  studentId: string;
  attDate: string;
  status: string;
}

export const AttendancePage: React.FC = () => {
  const [sectionId, setSectionId] = useState('33333333-3333-3333-3333-333333333333');
  const [date, setDate] = useState(new Date().toISOString().slice(0, 10));

  const { data, isLoading, error } = useQuery({
    queryKey: ['attendance', sectionId, date],
    queryFn: () => api<AttendanceRecord[]>(`/api/v1/attendance/sections/${sectionId}/${date}`),
    enabled: Boolean(sectionId && date),
  });

  return (
    <Box>
      <PageHeader title="Attendance" subtitle="Daily and period section attendance" />
      <Box display="flex" gap={2} mb={2}>
        <TextField label="Section ID" value={sectionId} onChange={(e) => setSectionId(e.target.value)} size="small" sx={{ width: 320 }} />
        <TextField label="Date" type="date" value={date} onChange={(e) => setDate(e.target.value)} size="small" InputLabelProps={{ shrink: true }} />
      </Box>
      {isLoading && <CircularProgress />}
      {error && <Alert severity="error">{(error as Error).message}</Alert>}
      {data && (
        <Card>
          <CardContent>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Student ID</TableCell>
                  <TableCell>Date</TableCell>
                  <TableCell>Status</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {data.map((r) => (
                  <TableRow key={r.id}>
                    <TableCell>{r.studentId}</TableCell>
                    <TableCell>{r.attDate}</TableCell>
                    <TableCell>{r.status}</TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      )}
    </Box>
  );
};
