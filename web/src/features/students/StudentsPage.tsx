import React, { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import {
  Alert, Avatar, Box, Button, Card, CircularProgress,
  Dialog, DialogActions, DialogContent, DialogTitle, InputAdornment,
  Table, TableBody, TableCell, TableHead, TableRow, TextField, Typography,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import SearchIcon from '@mui/icons-material/Search';
import { api } from '../../api/client';
import { PageHeader } from '../../components/PageHeader';
import { StatusChip } from '../../components/StatusChip';

interface Student {
  id: string;
  schoolId: string;
  admissionNo: string;
  firstName: string;
  lastName?: string;
  dateOfBirth: string;
  status: string;
}

const schema = z.object({
  schoolId: z.string().uuid('Valid School UUID required'),
  admissionNo: z.string().min(2, 'Admission number required'),
  firstName: z.string().min(1, 'First name required'),
  lastName: z.string().optional(),
  dateOfBirth: z.string().min(8, 'Date of birth required (YYYY-MM-DD)'),
});

type FormValues = z.infer<typeof schema>;

export const StudentsPage: React.FC = () => {
  const qc = useQueryClient();
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState('');

  const { data, isLoading, error } = useQuery({
    queryKey: ['students'],
    queryFn: () => api<Student[]>('/api/v1/students'),
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { schoolId: '22222222-2222-2222-2222-222222222222' },
  });

  const createStudent = useMutation({
    mutationFn: (values: FormValues) =>
      api<Student>('/api/v1/students', { method: 'POST', body: JSON.stringify(values) }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['students'] });
      reset();
      setOpen(false);
    },
  });

  const filtered = (data ?? []).filter((s) =>
    `${s.firstName} ${s.lastName ?? ''} ${s.admissionNo}`.toLowerCase().includes(query.toLowerCase())
  );

  return (
    <Box>
      <PageHeader
        title="Students"
        subtitle="Student profiles, guardians, and enrolment status"
        action={
          <Button variant="contained" startIcon={<AddIcon />} onClick={() => setOpen(true)}>
            Add Student
          </Button>
        }
      />

      <Box mb={2.5}>
        <TextField
          size="small"
          placeholder="Search by student name or admission no..."
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          sx={{ width: { xs: '100%', sm: 340 }, bgcolor: 'background.paper' }}
          InputProps={{
            startAdornment: (
              <InputAdornment position="start">
                <SearchIcon fontSize="small" color="action" />
              </InputAdornment>
            ),
          }}
        />
      </Box>

      {isLoading && <CircularProgress />}
      {error && <Alert severity="error">{(error as Error).message}</Alert>}

      {data && (
        <Card sx={{ overflow: 'hidden' }}>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Student</TableCell>
                <TableCell>Admission No</TableCell>
                <TableCell>Date of Birth</TableCell>
                <TableCell>Status</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {filtered.map((s) => {
                const fullName = `${s.firstName} ${s.lastName ?? ''}`.trim();
                const initials = `${s.firstName[0] ?? ''}${s.lastName?.[0] ?? ''}`.toUpperCase();
                return (
                  <TableRow key={s.id} hover>
                    <TableCell>
                      <Box display="flex" alignItems="center" gap={1.5}>
                        <Avatar sx={{ width: 30, height: 30, fontSize: '0.75rem', bgcolor: 'rgba(30,58,138,0.1)', color: 'primary.main', fontWeight: 700 }}>
                          {initials}
                        </Avatar>
                        <Typography variant="body2" fontWeight={600}>{fullName}</Typography>
                      </Box>
                    </TableCell>
                    <TableCell sx={{ fontFamily: 'monospace' }}>{s.admissionNo}</TableCell>
                    <TableCell>{s.dateOfBirth}</TableCell>
                    <TableCell><StatusChip status={s.status} /></TableCell>
                  </TableRow>
                );
              })}
            </TableBody>
          </Table>
        </Card>
      )}

      <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="sm">
        <DialogTitle>Enroll Student</DialogTitle>
        <form onSubmit={handleSubmit((v) => createStudent.mutate(v))}>
          <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
            <TextField label="School ID" {...register('schoolId')} error={!!errors.schoolId} helperText={errors.schoolId?.message} />
            <TextField label="Admission No" {...register('admissionNo')} error={!!errors.admissionNo} helperText={errors.admissionNo?.message} />
            <TextField label="First Name" {...register('firstName')} error={!!errors.firstName} helperText={errors.firstName?.message} />
            <TextField label="Last Name" {...register('lastName')} />
            <TextField label="Date of Birth" type="date" InputLabelProps={{ shrink: true }} {...register('dateOfBirth')} error={!!errors.dateOfBirth} helperText={errors.dateOfBirth?.message} />
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setOpen(false)}>Cancel</Button>
            <Button type="submit" variant="contained" disabled={createStudent.isPending}>
              Save
            </Button>
          </DialogActions>
        </form>
      </Dialog>
    </Box>
  );
};
