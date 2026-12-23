import React, { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import {
  Alert, Box, Button, Card, CardContent, CircularProgress,
  Dialog, DialogActions, DialogContent, DialogTitle, Grid2,
  Table, TableBody, TableCell, TableHead, TableRow, TextField, Typography,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import { api } from '../../api/client';
import { PageHeader } from '../../components/PageHeader';
import { StatusChip } from '../../components/StatusChip';

interface School {
  id: string;
  name: string;
  code: string;
  board?: string;
  timezone: string;
  status: string;
}

const schema = z.object({
  name: z.string().min(2, 'School name is required'),
  code: z.string().min(2, 'Code is required'),
  board: z.string().optional(),
  timezone: z.string().default('Asia/Kolkata'),
});

type FormValues = z.infer<typeof schema>;

export const SchoolsPage: React.FC = () => {
  const qc = useQueryClient();
  const [open, setOpen] = useState(false);

  const { data, isLoading, error } = useQuery({
    queryKey: ['schools'],
    queryFn: () => api<School[]>('/api/v1/schools'),
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { timezone: 'Asia/Kolkata' },
  });

  const createSchool = useMutation({
    mutationFn: (values: FormValues) =>
      api<School>('/api/v1/schools', { method: 'POST', body: JSON.stringify(values) }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['schools'] });
      reset();
      setOpen(false);
    },
  });

  return (
    <Box>
      <PageHeader
        title="Schools & Campuses"
        subtitle="Manage multi-campus institutions for this tenant"
        action={
          <Button variant="contained" startIcon={<AddIcon />} onClick={() => setOpen(true)}>
            Add School
          </Button>
        }
      />

      {data && (
        <Grid2 container spacing={2} mb={3}>
          <Grid2 size={{ xs: 12, sm: 4 }}>
            <Card>
              <CardContent>
                <Typography variant="caption" color="text.secondary">Total Campuses</Typography>
                <Typography variant="h5" mt={0.5}>{data.length}</Typography>
              </CardContent>
            </Card>
          </Grid2>
          <Grid2 size={{ xs: 12, sm: 4 }}>
            <Card>
              <CardContent>
                <Typography variant="caption" color="text.secondary">Active Status</Typography>
                <Typography variant="h5" mt={0.5}>{data.filter((s) => s.status === 'ACTIVE').length}</Typography>
              </CardContent>
            </Card>
          </Grid2>
          <Grid2 size={{ xs: 12, sm: 4 }}>
            <Card>
              <CardContent>
                <Typography variant="caption" color="text.secondary">Primary Region</Typography>
                <Typography variant="h5" mt={0.5}>Asia/Kolkata</Typography>
              </CardContent>
            </Card>
          </Grid2>
        </Grid2>
      )}

      {isLoading && <CircularProgress />}
      {error && <Alert severity="error">{(error as Error).message}</Alert>}

      {data && (
        <Card sx={{ overflow: 'hidden' }}>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Name</TableCell>
                <TableCell>Code</TableCell>
                <TableCell>Board</TableCell>
                <TableCell>Timezone</TableCell>
                <TableCell>Status</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {data.map((s) => (
                <TableRow key={s.id} hover>
                  <TableCell sx={{ fontWeight: 600 }}>{s.name}</TableCell>
                  <TableCell sx={{ fontFamily: 'monospace' }}>{s.code}</TableCell>
                  <TableCell>{s.board || '—'}</TableCell>
                  <TableCell>{s.timezone}</TableCell>
                  <TableCell><StatusChip status={s.status} /></TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </Card>
      )}

      <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="sm">
        <DialogTitle>Register School</DialogTitle>
        <form onSubmit={handleSubmit((v) => createSchool.mutate(v))}>
          <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
            <TextField label="School Name" {...register('name')} error={!!errors.name} helperText={errors.name?.message} />
            <TextField label="Code" {...register('code')} error={!!errors.code} helperText={errors.code?.message} />
            <TextField label="Board (CBSE / ICSE / IB)" {...register('board')} />
            <TextField label="Timezone" {...register('timezone')} />
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setOpen(false)}>Cancel</Button>
            <Button type="submit" variant="contained" disabled={createSchool.isPending}>
              Save
            </Button>
          </DialogActions>
        </form>
      </Dialog>
    </Box>
  );
};
